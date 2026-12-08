package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.view.LayoutInflater
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.SonvaThemeMode
import com.example.data.model.VideoItem
import com.example.playback.VideoPlaybackEngine
import com.example.playback.VideoPlaybackSnapshot
import com.example.ui.components.SonvaConcavePlayPauseButton
import com.example.ui.components.formatDurationMs
import com.example.ui.i18n.LocalSonvaStrings
import com.example.ui.theme.LocalSonvaGlass
import com.example.ui.theme.SonvaGlassTokens
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private enum class VideoResizeOption(val resizeMode: Int) {
  FIT(AspectRatioFrameLayout.RESIZE_MODE_FIT),
  FILL(AspectRatioFrameLayout.RESIZE_MODE_FILL),
  ZOOM(AspectRatioFrameLayout.RESIZE_MODE_ZOOM);

  fun next(): VideoResizeOption = when (this) {
    FIT -> FILL
    FILL -> ZOOM
    ZOOM -> FIT
  }
}

private data class VideoChromePalette(
  val panelFill: Color,
  val pillFill: Color,
  val border: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val menuFill: Color,
  val topScrim: Color,
  val bottomScrim: Color,
)

private fun resolveVideoChromePalette(glass: SonvaGlassTokens, accent: Color): VideoChromePalette {
  return when (glass.themeMode) {
    SonvaThemeMode.LIGHT -> VideoChromePalette(
      panelFill = Color(0xFFF8FAFC).copy(alpha = 0.90f),
      pillFill = Color(0xFFFFFFFF).copy(alpha = 0.88f),
      border = Color(0xFF0F172A).copy(alpha = 0.14f),
      textPrimary = Color(0xFF0F172A),
      textSecondary = Color(0xFF475569),
      menuFill = Color(0xFFFDFEFF),
      topScrim = Color.Black.copy(alpha = 0.34f),
      bottomScrim = Color.Black.copy(alpha = 0.42f),
    )
    SonvaThemeMode.DARK -> VideoChromePalette(
      panelFill = Color(0xFF0B0C10).copy(alpha = 0.88f),
      pillFill = Color(0xFF14151B).copy(alpha = 0.84f),
      border = Color.White.copy(alpha = 0.15f),
      textPrimary = Color(0xFFF6F8FC),
      textSecondary = Color(0xFFA9B4C7),
      menuFill = Color(0xFF111216),
      topScrim = Color.Black.copy(alpha = 0.52f),
      bottomScrim = Color.Black.copy(alpha = 0.62f),
    )
    SonvaThemeMode.COLORFUL -> VideoChromePalette(
      panelFill = Color(0xFF11192A).copy(alpha = 0.78f),
      pillFill = Color(0xFF182238).copy(alpha = 0.74f),
      border = accent.copy(alpha = 0.36f),
      textPrimary = Color.White,
      textSecondary = Color(0xFFD5E0F5),
      menuFill = Color(0xFF141D2F),
      topScrim = accent.copy(alpha = 0.22f),
      bottomScrim = Color(0xFF080D18).copy(alpha = 0.62f),
    )
  }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
  video: VideoItem?,
  videoState: VideoPlaybackSnapshot,
  onStartVideo: (VideoItem) -> Unit,
  onTogglePlayPause: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onSeekBy: (Long) -> Unit,
  onSetSpeed: (Float) -> Unit,
  onToggleRepeat: () -> Unit,
  onBack: () -> Unit,
  fromHiddenVault: Boolean = false,
  manageFlagSecureLocally: Boolean = true,
  defaultResizeIndex: Int = 0,
  autoRotateFullscreen: Boolean = false,
) {
  val context = LocalContext.current
  val activity = context as? Activity
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val chrome = remember(glass.themeMode, accent) { resolveVideoChromePalette(glass, accent) }
  val activePlayer by VideoPlaybackEngine.playerFlow.collectAsStateWithLifecycle()

  if (manageFlagSecureLocally && fromHiddenVault) {
    FlagSecureEffect(enabled = true, manageStandalone = true)
  }

  var showControls by remember { mutableStateOf(true) }
  var isLocked by remember { mutableStateOf(false) }
  var showUnlockPill by remember { mutableStateOf(false) }
  var isLandscape by remember { mutableStateOf(autoRotateFullscreen) }
  var showSpeedMenu by remember { mutableStateOf(false) }
  var resizeOption by remember(defaultResizeIndex) {
    mutableStateOf(VideoResizeOption.entries.getOrElse(defaultResizeIndex) { VideoResizeOption.FIT })
  }
  var isMuted by remember { mutableStateOf(false) }

  // Gesture HUDs
  var seekHudLabel by remember { mutableStateOf<String?>(null) }
  var seekHudCounter by remember { mutableIntStateOf(0) }
  var infoBannerLabel by remember { mutableStateOf<String?>(null) }
  var infoBannerCounter by remember { mutableIntStateOf(0) }

  val audioManager = remember(context) {
    context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  }
  val maxVolume = remember(audioManager) {
    (audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15).coerceAtLeast(1)
  }
  var gestureVolumeFrac by remember {
    mutableFloatStateOf(
      ((audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: maxVolume).toFloat() / maxVolume.toFloat())
        .coerceIn(0f, 1f),
    )
  }
  val initialWindowBrightness = remember(activity) {
    val cur = activity?.window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    if (cur in 0f..1f) cur else 0.55f
  }
  var gestureBrightnessFrac by remember { mutableFloatStateOf(initialWindowBrightness) }
  var activeHudKind by remember { mutableStateOf<String?>(null) } // "brightness" | "volume" | null

  BackHandler {
    if (isLocked) {
      isLocked = false
      showControls = true
    } else {
      onBack()
    }
  }

  LaunchedEffect(video?.id) {
    if (video != null && (videoState.currentVideo?.id != video.id || activePlayer == null)) {
      onStartVideo(video)
    }
  }

  LaunchedEffect(autoRotateFullscreen, video?.id) {
    if (autoRotateFullscreen && video != null) {
      isLandscape = true
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
  }

  LaunchedEffect(activePlayer, isMuted) {
    activePlayer?.volume = if (isMuted) 0f else 1f
  }

  LaunchedEffect(showControls, videoState.playing, showSpeedMenu, isLocked) {
    if (showControls && videoState.playing && !showSpeedMenu && !isLocked) {
      delay(3800L)
      showControls = false
    }
  }

  LaunchedEffect(showUnlockPill, isLocked) {
    if (showUnlockPill && isLocked) {
      delay(2400L)
      showUnlockPill = false
    }
  }

  LaunchedEffect(seekHudCounter) {
    if (seekHudCounter > 0) {
      delay(900L)
      seekHudLabel = null
    }
  }

  LaunchedEffect(infoBannerCounter) {
    if (infoBannerCounter > 0) {
      delay(1200L)
      infoBannerLabel = null
    }
  }

  DisposableEffect(Unit) {
    val prevBrightness = activity?.window?.attributes?.screenBrightness
    onDispose {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
      if (activity != null && prevBrightness != null) {
        runCatching {
          val lp = activity.window.attributes
          lp.screenBrightness = prevBrightness
          activity.window.attributes = lp
        }
      }
      activePlayer?.volume = 1f
    }
  }

  if (video == null) {
    // Respect AppBackgroundLayer in all 3 modes when no video is authorized/selected
    Box(
      modifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()
        .padding(20.dp)
        .testTag("video_empty_state"),
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .align(Alignment.TopStart)
          .size(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(glass.pillFill)
          .testTag("video_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = stringResource(R.string.cd_back),
          tint = glass.textPrimary,
          modifier = Modifier.size(28.dp),
        )
      }

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = glass.cardFill,
        border = BorderStroke(1.dp, glass.cardBorder),
        modifier = Modifier
          .align(Alignment.Center)
          .fillMaxWidth(),
      ) {
        Text(
          text = strings.noVideosFound,
          style = MaterialTheme.typography.titleMedium,
          color = glass.textPrimary,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(24.dp),
        )
      }
    }
    return
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black)
      .testTag("video_player_root")
      .pointerInput(isLocked) {
        detectTapGestures(
          onTap = {
            if (isLocked) {
              showUnlockPill = !showUnlockPill
            } else {
              showControls = !showControls
            }
          },
          onDoubleTap = { offset ->
            if (isLocked) return@detectTapGestures
            val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f))
            when {
              frac < 0.38f -> {
                onSeekBy(-10_000L)
                seekHudLabel = "-10s"
                seekHudCounter++
              }
              frac > 0.62f -> {
                onSeekBy(10_000L)
                seekHudLabel = "+10s"
                seekHudCounter++
              }
              else -> {
                onTogglePlayPause()
              }
            }
          },
        )
      }
      .pointerInput(isLocked, maxVolume) {
        if (isLocked) return@pointerInput
        var dragSideLeft = true
        var accumFrac = 0f
        detectVerticalDragGestures(
          onDragStart = { start ->
            dragSideLeft = start.x < size.width * 0.5f
            accumFrac = if (dragSideLeft) gestureBrightnessFrac else gestureVolumeFrac
            activeHudKind = if (dragSideLeft) "brightness" else "volume"
          },
          onDragEnd = { activeHudKind = null },
          onDragCancel = { activeHudKind = null },
          onVerticalDrag = { change, dragAmount ->
            change.consume()
            val delta = -dragAmount / size.height.toFloat().coerceAtLeast(200f) * 1.4f
            accumFrac = (accumFrac + delta).coerceIn(0.02f, 1f)
            if (dragSideLeft) {
              gestureBrightnessFrac = accumFrac
              activity?.window?.let { win ->
                val lp = win.attributes
                lp.screenBrightness = accumFrac.coerceIn(0.05f, 1f)
                win.attributes = lp
              }
            } else {
              gestureVolumeFrac = accumFrac
              val targetVol = (accumFrac * maxVolume).roundToInt().coerceIn(0, maxVolume)
              runCatching { audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0) }
              if (targetVol > 0 && isMuted) isMuted = false
            }
          },
        )
      },
  ) {
    AndroidView(
      factory = { ctx ->
        val inflated = runCatching {
          LayoutInflater.from(ctx).inflate(R.layout.view_sonva_player, FrameLayout(ctx), false) as PlayerView
        }.getOrElse {
          PlayerView(ctx)
        }
        inflated.apply {
          useController = false
          keepScreenOn = true
          this.resizeMode = resizeOption.resizeMode
          player = activePlayer
        }
      },
      update = { view ->
        if (view.player !== activePlayer) {
          view.player = activePlayer
        }
        if (view.resizeMode != resizeOption.resizeMode) {
          view.resizeMode = resizeOption.resizeMode
        }
      },
      onRelease = { view ->
        view.player = null
      },
      modifier = Modifier.fillMaxSize(),
    )

    if (videoState.isBuffering && videoState.errorMessage == null) {
      CircularProgressIndicator(
        color = accent,
        modifier = Modifier
          .align(Alignment.Center)
          .size(46.dp),
      )
    }

    // Gesture HUD: Brightness / Volume
    AnimatedVisibility(
      visible = activeHudKind != null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.Center),
    ) {
      val isBrightness = activeHudKind == "brightness"
      val pct = ((if (isBrightness) gestureBrightnessFrac else gestureVolumeFrac) * 100f)
        .roundToInt()
        .coerceIn(0, 100)
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = chrome.panelFill,
        border = BorderStroke(1.dp, chrome.border),
        modifier = Modifier.testTag("video_gesture_hud"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = if (isBrightness) Icons.Rounded.BrightnessHigh else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = "${if (isBrightness) strings.videoBrightnessLabel else strings.videoVolumeLabel}  $pct%",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = chrome.textPrimary,
          )
        }
      }
    }

    // Double-Tap / Mode Feedback Badge
    val hudText = seekHudLabel ?: infoBannerLabel
    AnimatedVisibility(
      visible = hudText != null && activeHudKind == null,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .safeDrawingPadding()
        .padding(top = 74.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = chrome.panelFill,
        border = BorderStroke(1.dp, chrome.border),
      ) {
        Text(
          text = hudText.orEmpty(),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = accent,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }
    }

    // Error Card (3-mode themed)
    if (videoState.errorMessage != null) {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = chrome.panelFill,
        border = BorderStroke(1.dp, chrome.border),
        modifier = Modifier
          .align(Alignment.Center)
          .padding(24.dp),
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = strings.videoErrorMsg,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = chrome.textPrimary,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(6.dp))
          Text(
            text = videoState.errorMessage.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = chrome.textSecondary,
            textAlign = TextAlign.Center,
          )
          Spacer(Modifier.height(14.dp))
          Button(
            onClick = { onStartVideo(video) },
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            modifier = Modifier.height(48.dp),
          ) {
            Text(
              strings.retryBtn,
              color = if (accent.luminance() > 0.45f) Color(0xFF0A0D14) else Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    // Locked screen unlock pill
    AnimatedVisibility(
      visible = isLocked && showUnlockPill,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .safeDrawingPadding()
        .padding(bottom = 28.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = chrome.panelFill,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        onClick = {
          isLocked = false
          showUnlockPill = false
          showControls = true
        },
        modifier = Modifier.testTag("video_unlock_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Rounded.LockOpen, contentDescription = strings.videoTapToUnlock, tint = accent, modifier = Modifier.size(20.dp))
          Text(
            text = "${strings.videoScreenLocked} • ${strings.videoTapToUnlock}",
            style = MaterialTheme.typography.labelLarge,
            color = chrome.textPrimary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    // Full Interactive Overlay Controls
    AnimatedVisibility(
      visible = showControls && !isLocked,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.fillMaxSize(),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        // Subtle top & bottom gradient scrims keeping the middle of the video clear
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .align(Alignment.TopCenter)
            .background(
              Brush.verticalGradient(listOf(chrome.topScrim, Color.Transparent))
            ),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .align(Alignment.BottomCenter)
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, chrome.bottomScrim))
            ),
        )

        Box(
          modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(14.dp),
        ) {
          // Top Header Glass Bar
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = chrome.panelFill,
            border = BorderStroke(1.dp, chrome.border),
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.TopCenter),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = onBack,
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .testTag("video_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                  contentDescription = stringResource(R.string.cd_back),
                  tint = chrome.textPrimary,
                  modifier = Modifier.size(28.dp),
                )
              }

              Column(
                modifier = Modifier
                  .weight(1f)
                  .padding(horizontal = 6.dp),
              ) {
                Text(
                  text = (videoState.currentVideo ?: video).displayTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = chrome.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                val meta = (videoState.currentVideo ?: video).resolutionLabel
                if (meta.isNotBlank()) {
                  Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = chrome.textSecondary,
                  )
                }
              }

              // Playback Speed Pill + Menu
              Box {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = chrome.pillFill,
                  border = BorderStroke(1.dp, chrome.border),
                  modifier = Modifier
                    .clickable { showSpeedMenu = true }
                    .testTag("video_speed_button"),
                ) {
                  Text(
                    text = "${videoState.speed}x",
                    color = chrome.textPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  )
                }
                DropdownMenu(
                  expanded = showSpeedMenu,
                  onDismissRequest = { showSpeedMenu = false },
                  containerColor = chrome.menuFill,
                ) {
                  listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          "${spd}x",
                          color = if (spd == videoState.speed) accent else chrome.textPrimary,
                          fontWeight = if (spd == videoState.speed) FontWeight.Bold else FontWeight.Normal,
                        )
                      },
                      onClick = {
                        onSetSpeed(spd)
                        showSpeedMenu = false
                      },
                    )
                  }
                }
              }

              Spacer(Modifier.width(4.dp))

              IconButton(
                onClick = onToggleRepeat,
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .testTag("video_repeat_button"),
              ) {
                Icon(
                  imageVector = if (videoState.repeatOne) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                  contentDescription = strings.repeatOne,
                  tint = if (videoState.repeatOne) accent else chrome.textPrimary,
                )
              }

              IconButton(
                onClick = {
                  isLandscape = !isLandscape
                  activity?.requestedOrientation = if (isLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                  } else {
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                  }
                },
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .testTag("video_fullscreen_button"),
              ) {
                Icon(
                  imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                  contentDescription = null,
                  tint = chrome.textPrimary,
                )
              }
            }
          }

          // Center Transport Controls
          if (videoState.errorMessage == null) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Row(
                modifier = Modifier.align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = CircleShape,
                  color = chrome.panelFill,
                  border = BorderStroke(1.dp, chrome.border),
                  onClick = { onSeekBy(-10_000L) },
                  modifier = Modifier
                    .size(56.dp)
                    .testTag("video_replay_10"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      Icons.Rounded.Replay10,
                      contentDescription = "-10s",
                      tint = chrome.textPrimary,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }

                SonvaConcavePlayPauseButton(
                  playing = videoState.playing,
                  onClick = onTogglePlayPause,
                  size = 74.dp,
                  iconSize = 36.dp,
                  accent = accent,
                  testTag = "video_play_pause_button",
                )

                Surface(
                  shape = CircleShape,
                  color = chrome.panelFill,
                  border = BorderStroke(1.dp, chrome.border),
                  onClick = { onSeekBy(10_000L) },
                  modifier = Modifier
                    .size(56.dp)
                    .testTag("video_forward_10"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      Icons.Rounded.Forward10,
                      contentDescription = "+10s",
                      tint = chrome.textPrimary,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }
              }
            }
          }

          // Bottom Timeline & Pro Utility Card
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = chrome.panelFill,
            border = BorderStroke(1.dp, chrome.border),
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.BottomCenter),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
              val dur = videoState.durationMs.coerceAtLeast(1L)
              val pos = videoState.positionMs.coerceIn(0L, dur)
              val bufFrac = (videoState.bufferedPositionMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)

              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                VideoBufferedSeekBar(
                  progress = pos.toFloat() / dur.toFloat(),
                  bufferedFraction = bufFrac,
                  accent = accent,
                  inactiveTrackColor = chrome.textSecondary.copy(alpha = 0.25f),
                  onSeekFraction = { frac -> onSeekTo((frac * dur).toLong()) },
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_seek_slider"),
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = formatDurationMs(pos),
                  style = MaterialTheme.typography.labelMedium,
                  color = chrome.textPrimary,
                  fontWeight = FontWeight.SemiBold,
                )

                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  // Mute Toggle
                  IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier
                      .size(48.dp)
                      .testTag("video_mute_button"),
                  ) {
                    Icon(
                      imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                      contentDescription = strings.videoVolumeLabel,
                      tint = if (isMuted) accent else chrome.textPrimary,
                      modifier = Modifier.size(20.dp),
                    )
                  }

                  // Resize / Aspect Ratio Cycle (Fit / Fill / Zoom)
                  val resizeLabel = when (resizeOption) {
                    VideoResizeOption.FIT -> strings.videoResizeFit
                    VideoResizeOption.FILL -> strings.videoResizeFill
                    VideoResizeOption.ZOOM -> strings.videoResizeZoom
                  }
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = chrome.pillFill,
                    border = BorderStroke(1.dp, chrome.border),
                    onClick = {
                      resizeOption = resizeOption.next()
                      infoBannerLabel = when (resizeOption) {
                        VideoResizeOption.FIT -> strings.videoResizeFit
                        VideoResizeOption.FILL -> strings.videoResizeFill
                        VideoResizeOption.ZOOM -> strings.videoResizeZoom
                      }
                      infoBannerCounter++
                    },
                    modifier = Modifier.testTag("video_resize_button"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.AspectRatio,
                        contentDescription = resizeLabel,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = resizeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = chrome.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }

                  // Screen Lock Button
                  IconButton(
                    onClick = {
                      isLocked = true
                      showControls = false
                      showUnlockPill = true
                    },
                    modifier = Modifier
                      .size(48.dp)
                      .testTag("video_lock_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Lock,
                      contentDescription = strings.videoScreenLocked,
                      tint = chrome.textPrimary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }

                Text(
                  text = formatDurationMs(dur),
                  style = MaterialTheme.typography.labelMedium,
                  color = chrome.textSecondary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoBufferedSeekBar(
  progress: Float,
  bufferedFraction: Float,
  accent: Color,
  inactiveTrackColor: Color,
  onSeekFraction: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Slider(
    value = progress.coerceIn(0f, 1f),
    onValueChange = onSeekFraction,
    colors = SliderDefaults.colors(
      thumbColor = accent,
      activeTrackColor = accent,
      inactiveTrackColor = inactiveTrackColor,
    ),
    track = { sliderState ->
      val rangeSpan = sliderState.valueRange.endInclusive - sliderState.valueRange.start
      val activeFraction = if (rangeSpan > 0f) {
        ((sliderState.value - sliderState.valueRange.start) / rangeSpan).coerceIn(0f, 1f)
      } else 0f

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp),
      ) {
        val trackH = size.height
        val corner = CornerRadius(trackH / 2f, trackH / 2f)
        drawRoundRect(
          color = inactiveTrackColor,
          topLeft = Offset.Zero,
          size = Size(size.width, trackH),
          cornerRadius = corner,
        )
        val bufW = (size.width * bufferedFraction.coerceIn(0f, 1f))
        if (bufW > 0f) {
          drawRoundRect(
            color = accent.copy(alpha = 0.30f),
            topLeft = Offset.Zero,
            size = Size(bufW, trackH),
            cornerRadius = corner,
          )
        }
        val activeW = (size.width * activeFraction).coerceIn(0f, size.width)
        if (activeW > 0f) {
          drawRoundRect(
            color = accent,
            topLeft = Offset.Zero,
            size = Size(activeW, trackH),
            cornerRadius = corner,
          )
        }
      }
    },
    modifier = modifier,
  )
}
