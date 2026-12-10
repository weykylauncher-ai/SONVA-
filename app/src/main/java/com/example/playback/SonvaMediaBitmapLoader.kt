package com.example.playback

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.annotation.VisibleForTesting
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSourceBitmapLoader
import com.example.data.media.MediaStoreRepository
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.ListeningExecutorService
import com.google.common.util.concurrent.MoreExecutors
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Unified Media3 [BitmapLoader] for Sonva audio and video sessions.
 *
 * Ensures crisp album art and video thumbnails populate [MediaSession] metadata and notifications
 * across Samsung One UI, Android 13+ System Media Controls, and older Android notification shades:
 * - Resolves `sonva-art://track/<id>` via [MediaStoreRepository.resolveTrackArtworkFile]
 * - Falls back to embedded ID3 artwork if MediaStore `albumart` URI lookup fails
 * - Resolves `sonva-video://video/<id>` via ContentResolver thumbnail or video frame extraction
 * - Scales bitmaps safely to <= 512px to prevent Binder TransactionTooLargeException
 * - Bounded in-memory LruCache + waiter-safe in-flight request deduplication
 */
@UnstableApi
class SonvaMediaBitmapLoader(
  context: Context,
) : BitmapLoader {

  private val appContext = context.applicationContext
  private val delegate = DataSourceBitmapLoader(
    sharedExecutor,
    androidx.media3.datasource.DefaultDataSource.Factory(appContext),
  )

  private class InFlightBitmapLoad(
    val future: SettableFuture<Bitmap> = SettableFuture.create(),
    val waiters: AtomicInteger = AtomicInteger(0),
  )

  override fun supportsMimeType(mimeType: String): Boolean =
    delegate.supportsMimeType(mimeType)

  override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> =
    sharedExecutor.submit<Bitmap> {
      decodeBoundedByteArray(data) ?: run {
        val raw = delegate.decodeBitmap(data).get()
        scaleDownIfNeeded(raw, recycleSourceIfScaled = true)
      }
    }

  override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> {
    val cacheKey = buildCacheKey(uri)
    getCachedBitmap(cacheKey)?.let { cached ->
      memoryCacheHits.incrementAndGet()
      return Futures.immediateFuture(cached)
    }

    val entry = acquireOrJoinInFlightLoad(cacheKey, uri)
    val callerFuture = SettableFuture.create<Bitmap>()
    val released = AtomicInteger(0)

    callerFuture.addListener(
      {
        if (callerFuture.isCancelled && released.compareAndSet(0, 1)) {
          val remaining = entry.waiters.decrementAndGet()
          if (remaining <= 0 && !entry.future.isDone) {
            inFlightLoads.remove(cacheKey, entry)
            entry.future.cancel(true)
          }
        }
      },
      MoreExecutors.directExecutor(),
    )

    entry.future.addListener(
      {
        if (!callerFuture.isCancelled) {
          try {
            callerFuture.set(entry.future.get())
          } catch (t: Throwable) {
            callerFuture.setException(t.cause ?: t)
          } finally {
            if (released.compareAndSet(0, 1)) {
              entry.waiters.decrementAndGet()
            }
          }
        }
      },
      MoreExecutors.directExecutor(),
    )
    return callerFuture
  }

  private fun acquireOrJoinInFlightLoad(cacheKey: String, uri: Uri): InFlightBitmapLoad {
    while (true) {
      val existing = inFlightLoads[cacheKey]
      if (existing != null) {
        if (existing.future.isCancelled) {
          inFlightLoads.remove(cacheKey, existing)
          continue
        }
        existing.waiters.incrementAndGet()
        return existing
      }

      val created = InFlightBitmapLoad(waiters = AtomicInteger(1))
      val raced = inFlightLoads.putIfAbsent(cacheKey, created)
      if (raced != null) continue

      sharedExecutor.execute {
        try {
          val cachedNow = getCachedBitmap(cacheKey)
          if (cachedNow != null) {
            created.future.set(cachedNow)
            return@execute
          }
          val loaded = loadBitmapInternal(uri)
          putCachedBitmap(cacheKey, loaded)
          created.future.set(loaded)
        } catch (t: Throwable) {
          created.future.setException(t)
        } finally {
          inFlightLoads.remove(cacheKey, created)
        }
      }
      return created
    }
  }

  private fun loadBitmapInternal(uri: Uri): Bitmap {
    return when (uri.scheme) {
      SCHEME_TRACK_ART -> {
        val trackId = uri.lastPathSegment.orEmpty()
        loadTrackArtworkBitmap(trackId)
          ?: throw IllegalStateException("No artwork available for track $trackId")
      }
      SCHEME_VIDEO_THUMB -> {
        val videoId = uri.lastPathSegment.orEmpty()
        loadVideoThumbnailBitmap(videoId)
          ?: throw IllegalStateException("No thumbnail available for video $videoId")
      }
      "file" -> {
        val file = File(uri.path.orEmpty())
        val decoded = if (file.exists() && file.length() > 0L) decodeBoundedBitmap(file) else null
        if (decoded != null) {
          scaleDownIfNeeded(decoded, recycleSourceIfScaled = true)
        } else {
          val primary = runCatching { delegate.loadBitmap(uri).get() }.getOrNull()
            ?: throw IllegalStateException("Failed to load artwork from $uri")
          scaleDownIfNeeded(primary, recycleSourceIfScaled = true)
        }
      }
      else -> {
        val primary = runCatching { delegate.loadBitmap(uri).get() }.getOrNull()
        if (primary != null) {
          scaleDownIfNeeded(primary, recycleSourceIfScaled = true)
        } else {
          val currentTrack = MediaEngineHolder.playbackState.value.currentTrack
          val fallback = currentTrack?.let { loadTrackArtworkBitmap(it.id) }
          fallback ?: throw IllegalStateException("Failed to load artwork from $uri")
        }
      }
    }
  }

  private fun buildCacheKey(uri: Uri): String {
    return when (uri.scheme) {
      SCHEME_TRACK_ART -> {
        val id = uri.lastPathSegment.orEmpty()
        val track = MediaEngineHolder.findTrackById(id)
        if (track != null) "track:$id:${track.sizeBytes}:${track.dateAddedSec}" else uri.toString()
      }
      SCHEME_VIDEO_THUMB -> {
        val id = uri.lastPathSegment.orEmpty()
        val video = VideoPlaybackEngine.findVideoById(id)
        if (video != null) "video:$id:${video.sizeBytes}:${video.dateModifiedSec}" else uri.toString()
      }
      "file" -> {
        val f = File(uri.path.orEmpty())
        "file:${f.absolutePath}:${f.length()}:${f.lastModified()}"
      }
      else -> uri.toString()
    }
  }

  private fun loadTrackArtworkBitmap(trackId: String): Bitmap? {
    if (trackId.isBlank()) return null
    val track = MediaEngineHolder.findTrackById(trackId) ?: return null
    val artFile = runBlocking {
      MediaStoreRepository.resolveTrackArtworkFile(appContext, track)
    } ?: return null
    val decoded = decodeBoundedBitmap(artFile) ?: return null
    return scaleDownIfNeeded(decoded, recycleSourceIfScaled = true)
  }

  private fun loadVideoThumbnailBitmap(videoId: String): Bitmap? {
    if (videoId.isBlank()) return null
    val video = VideoPlaybackEngine.findVideoById(videoId) ?: return null
    val thumbFile = runBlocking {
      MediaStoreRepository.resolveVideoThumbnailFile(appContext, video)
    }
    if (thumbFile != null && thumbFile.exists() && thumbFile.length() > 0L) {
      decodeBoundedBitmap(thumbFile)?.let {
        return scaleDownIfNeeded(it, recycleSourceIfScaled = true)
      }
    }
    val thumbUri = video.thumbnailUri.takeIf { it.isNotBlank() }?.let(Uri::parse)
    if (thumbUri != null) {
      runCatching { delegate.loadBitmap(thumbUri).get() }.getOrNull()?.let {
        return scaleDownIfNeeded(it, recycleSourceIfScaled = true)
      }
    }
    val contentUri = video.uri.takeIf { it.isNotBlank() }?.let(Uri::parse)
    if (contentUri != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      runCatching {
        appContext.contentResolver.loadThumbnail(contentUri, Size(MAX_ART_DIMENSION_PX, MAX_ART_DIMENSION_PX), null)
      }.getOrNull()?.let {
        return scaleDownIfNeeded(it, recycleSourceIfScaled = true)
      }
    }
    val mmr = MediaMetadataRetriever()
    val frame = runCatching {
      val path = video.path?.takeIf { it.isNotBlank() && File(it).exists() }
      if (path != null) mmr.setDataSource(path)
      else if (contentUri != null) mmr.setDataSource(appContext, contentUri)
      mmr.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        ?: mmr.frameAtTime
    }.getOrNull()
    runCatching { mmr.release() }
    return frame?.let { scaleDownIfNeeded(it, recycleSourceIfScaled = true) }
  }

  private fun decodeBoundedByteArray(data: ByteArray): Bitmap? {
    if (data.isEmpty()) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (
      bounds.outWidth / sampleSize > MAX_ART_DIMENSION_PX * 2 ||
      bounds.outHeight / sampleSize > MAX_ART_DIMENSION_PX * 2
    ) {
      sampleSize *= 2
    }
    val opts = BitmapFactory.Options().apply {
      inSampleSize = sampleSize.coerceAtLeast(1)
    }
    val decoded = BitmapFactory.decodeByteArray(data, 0, data.size, opts) ?: return null
    return scaleDownIfNeeded(decoded, recycleSourceIfScaled = true)
  }

  private fun decodeBoundedBitmap(file: File): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sampleSize = 1
    while (
      bounds.outWidth / sampleSize > MAX_ART_DIMENSION_PX * 2 ||
      bounds.outHeight / sampleSize > MAX_ART_DIMENSION_PX * 2
    ) {
      sampleSize *= 2
    }
    val opts = BitmapFactory.Options().apply {
      inSampleSize = sampleSize.coerceAtLeast(1)
    }
    return BitmapFactory.decodeFile(file.absolutePath, opts)
  }

  private fun scaleDownIfNeeded(bitmap: Bitmap, recycleSourceIfScaled: Boolean = false): Bitmap {
    val maxDim = maxOf(bitmap.width, bitmap.height)
    if (maxDim <= MAX_ART_DIMENSION_PX) return bitmap
    val scale = MAX_ART_DIMENSION_PX.toFloat() / maxDim.toFloat()
    val targetW = (bitmap.width * scale).toInt().coerceAtLeast(1)
    val targetH = (bitmap.height * scale).toInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    if (recycleSourceIfScaled && scaled !== bitmap && !bitmap.isRecycled) {
      bitmap.recycle()
    }
    return scaled
  }

  companion object {
    const val SCHEME_TRACK_ART = "sonva-art"
    const val SCHEME_VIDEO_THUMB = "sonva-video"
    private const val MAX_ART_DIMENSION_PX = 512

    private val memoryCacheBytes: Int = (Runtime.getRuntime().maxMemory() / 16L)
      .toInt()
      .coerceIn(2 * 1024 * 1024, 8 * 1024 * 1024)

    private val bitmapMemoryCache = object : LruCache<String, Bitmap>(memoryCacheBytes) {
      override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount.coerceAtLeast(1)
    }

    private val inFlightLoads = ConcurrentHashMap<String, InFlightBitmapLoad>()
    private val memoryCacheHits = AtomicInteger(0)

    private fun getCachedBitmap(key: String): Bitmap? {
      val bmp = bitmapMemoryCache.get(key) ?: return null
      if (bmp.isRecycled) {
        bitmapMemoryCache.remove(key)
        return null
      }
      return bmp
    }

    private fun putCachedBitmap(key: String, bitmap: Bitmap) {
      if (!bitmap.isRecycled && bitmap.allocationByteCount <= memoryCacheBytes / 2) {
        bitmapMemoryCache.put(key, bitmap)
      }
    }

    @VisibleForTesting
    internal fun clearMemoryCacheForTesting() {
      bitmapMemoryCache.evictAll()
      inFlightLoads.clear()
      memoryCacheHits.set(0)
    }

    @VisibleForTesting
    internal fun memoryCacheHitCountForTesting(): Int = memoryCacheHits.get()

    private val sharedExecutor: ListeningExecutorService =
      MoreExecutors.listeningDecorator(Executors.newFixedThreadPool(2))

    fun trackArtworkUri(context: Context?, trackId: String, albumArtUri: String): Uri {
      if (context != null) {
        val cached = File(File(context.cacheDir, "album_art"), "audio_art_$trackId.jpg")
        if (cached.exists() && cached.length() > 0L) {
          return Uri.fromFile(cached)
        }
      }
      if (albumArtUri.isNotBlank()) {
        return Uri.parse(albumArtUri)
      }
      return Uri.Builder()
        .scheme(SCHEME_TRACK_ART)
        .authority("track")
        .appendPath(trackId)
        .build()
    }

    fun videoArtworkUri(videoId: String, thumbnailUri: String): Uri {
      if (thumbnailUri.isNotBlank()) {
        return Uri.parse(thumbnailUri)
      }
      return Uri.Builder()
        .scheme(SCHEME_VIDEO_THUMB)
        .authority("video")
        .appendPath(videoId)
        .build()
    }
  }
}
