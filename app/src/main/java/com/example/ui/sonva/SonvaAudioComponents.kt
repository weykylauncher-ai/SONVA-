package com.example.ui.sonva

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VisualizerFrame
import com.example.data.model.VisualizerStyle
import com.example.playback.pegel.GAIN_LIMIT_DB
import com.example.playback.pegel.GAIN_STEP_DB
import com.example.playback.pegel.SoundState
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SonvaTopBar(
  palette: SonvaAudioPalette,
  onBackClick: () -> Unit,
  onMenuClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(palette.brushedMetalHorizontal)
      .border(BorderStroke(1.dp, palette.borderLowlight))
      .statusBarsPadding()
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onBackClick,
        modifier = Modifier.testTag("sonva_audio_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = strings.backContentDescription,
          tint = palette.textPrimary,
        )
      }
      Spacer(modifier = Modifier.width(2.dp))
      SonvaLogoBadge(palette = palette, size = 34.dp)
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = strings.appBrandTitle,
        color = palette.textPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        maxLines = 1,
      )
    }

    IconButton(
      onClick = onMenuClick,
      modifier = Modifier.testTag("sonva_drawer_menu_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Tune,
        contentDescription = strings.menuContentDescription,
        tint = palette.textPrimary.copy(alpha = 0.92f),
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
fun SonvaLogoBadge(
  palette: SonvaAudioPalette,
  size: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .shadow(4.dp, CircleShape)
      .clip(CircleShape)
      .background(
        Brush.radialGradient(
          colors = listOf(palette.metalLight, palette.metalMid, palette.metalDark),
        ),
      )
      .border(1.5.dp, palette.borderHighlight.copy(alpha = 0.85f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "S",
      color = palette.textPrimary,
      fontSize = (size.value * 0.52f).sp,
      fontWeight = FontWeight.ExtraBold,
    )
  }
}

@Composable
fun SonvaMainTabs(
  activeTab: SonvaMainTab,
  palette: SonvaAudioPalette,
  onTabSelected: (SonvaMainTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .background(palette.screenBackground)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    SonvaMainTab.entries.forEach { tab ->
      val isSelected = tab == activeTab
      val label = if (tab == SonvaMainTab.EQUALIZER) strings.tabEqualizer else strings.tabKnobs
      val tag = if (tab == SonvaMainTab.EQUALIZER) "sonva_tab_equalizer" else "sonva_tab_knobs"
      Box(
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(
            if (isSelected) palette.brushedMetalDiagonal
            else Brush.verticalGradient(listOf(palette.panelDark, palette.slotTrackDark.copy(alpha = 0.78f))),
          )
          .border(
            width = 1.dp,
            color = if (isSelected) palette.accent.copy(alpha = 0.65f) else palette.borderLowlight,
            shape = RoundedCornerShape(10.dp),
          )
          .semantics {
            selected = isSelected
          }
          .clickable(role = Role.Tab) { onTabSelected(tab) }
          .testTag(tag),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          color = if (isSelected) palette.textPrimary else palette.textSecondary,
          fontSize = 15.sp,
          fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (isSelected) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth(0.75f)
              .height(2.5.dp)
              .background(palette.accent, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)),
          )
        }
      }
    }
  }
}

@Composable
fun SonvaMetalSwitch(
  checked: Boolean,
  palette: SonvaAudioPalette,
  contentDescriptionText: String,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  val trackWidth = 64.dp
  val trackHeight = 30.dp
  val thumbSize = 24.dp

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(role = Role.Switch) { onCheckedChange(!checked) }
      .semantics {
        contentDescription = contentDescriptionText
        toggleableState = if (checked) ToggleableState.On else ToggleableState.Off
      },
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .width(trackWidth)
        .height(trackHeight)
        .clip(RoundedCornerShape(50))
        .background(
          if (checked) Brush.horizontalGradient(listOf(palette.metalMid, palette.accent.copy(alpha = 0.45f)))
          else Brush.horizontalGradient(listOf(palette.slotTrackDark, palette.panelDark)),
        )
        .border(
          1.dp,
          if (checked) palette.accent.copy(alpha = 0.7f) else palette.borderLowlight,
          RoundedCornerShape(50),
        )
        .padding(horizontal = 3.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (checked) {
        Text(
          text = strings.switchOn,
          color = palette.textPrimary,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(start = 7.dp),
        )
      } else {
        Text(
          text = strings.switchOff,
          color = palette.textSecondary,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 6.dp),
        )
      }

      Box(
        modifier = Modifier
          .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
          .size(thumbSize)
          .shadow(3.dp, CircleShape)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              listOf(Color.White.copy(alpha = 0.94f), palette.metalLight, palette.metalDark),
            ),
          )
          .border(0.6.dp, palette.borderHighlight, CircleShape),
      )
    }
  }
}

@Composable
fun SonvaSpectrumCard(
  frame: VisualizerFrame,
  style: VisualizerStyle,
  dspEnabled: Boolean,
  isPlaying: Boolean,
  micGranted: Boolean,
  visualizerNeedsMic: Boolean,
  palette: SonvaAudioPalette,
  onSelectStyle: (VisualizerStyle) -> Unit,
  onRequestMicPermission: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  val latestFrame by rememberUpdatedState(frame)
  val latestPlaying by rememberUpdatedState(isPlaying)
  val hasSignalAccess = micGranted || !visualizerNeedsMic

  val bandCount = 24
  val waveCount = 48
  val animBins = remember { FloatArray(bandCount) }
  val animPeaks = remember { FloatArray(bandCount) }
  val animWave = remember { FloatArray(waveCount) }
  val wavePath = remember { Path() }
  var renderTick by remember { mutableIntStateOf(0) }

  LaunchedEffect(dspEnabled, isPlaying, hasSignalAccess, frame) {
    if (!dspEnabled || !hasSignalAccess) {
      animBins.fill(0f)
      animPeaks.fill(0f)
      animWave.fill(0f)
      renderTick++
      return@LaunchedEffect
    }
    var lastNanos = 0L
    while (isActive) {
      var settled = false
      withFrameNanos { now ->
        val dtSec = if (lastNanos == 0L) 0.016f else ((now - lastNanos) / 1_000_000_000f).coerceIn(0.004f, 0.05f)
        lastNanos = now
        val f = latestFrame
        val decayRate = dtSec * 3.8f
        val peakDrop = dtSec * 0.7f
        var maxDelta = 0f

        for (i in 0 until bandCount) {
          val target = if (latestPlaying && f.bins.isNotEmpty()) {
            val srcIdx = ((i.toFloat() / bandCount) * f.bins.size).toInt().coerceIn(0, f.bins.lastIndex)
            f.bins[srcIdx].coerceIn(0f, 1f)
          } else {
            0f
          }
          val cur = animBins[i]
          val next = if (target >= cur) {
            cur + (target - cur) * minOf(1f, dtSec * 28f)
          } else {
            (cur - decayRate).coerceAtLeast(target)
          }
          animBins[i] = next
          maxDelta = max(maxDelta, abs(target - next))

          val prevPeak = animPeaks[i]
          val nextPeak = if (next > prevPeak) {
            next
          } else {
            max(next, (prevPeak - peakDrop).coerceAtLeast(0f))
          }
          animPeaks[i] = nextPeak
          maxDelta = max(maxDelta, abs(nextPeak - next))
        }
        for (i in 0 until waveCount) {
          val target = if (latestPlaying && f.waveform.isNotEmpty()) {
            val srcIdx = ((i.toFloat() / waveCount) * f.waveform.size).toInt().coerceIn(0, f.waveform.lastIndex)
            f.waveform[srcIdx].coerceIn(-1f, 1f)
          } else {
            0f
          }
          val nextW = animWave[i] + (target - animWave[i]) * minOf(1f, dtSec * 22f)
          animWave[i] = nextW
          maxDelta = max(maxDelta, abs(target - nextW))
        }
        renderTick++
        settled = maxDelta < 0.003f
      }
      if (settled) break
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(16.dp))
      .padding(12.dp)
      .testTag("sonva_spectrum_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      VisualizerStyle.entries.forEachIndexed { index, option ->
        val isSelected = option == style
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
              if (isSelected) Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.88f), palette.accentGlow))
              else Brush.verticalGradient(listOf(palette.panelDark.copy(alpha = 0.78f), palette.slotTrackDark.copy(alpha = 0.78f))),
            )
            .border(
              width = 1.dp,
              color = if (isSelected) palette.accent else palette.borderLowlight,
              shape = RoundedCornerShape(8.dp),
            )
            .semantics { selected = isSelected }
            .clickable { onSelectStyle(option) }
            .testTag("sonva_viz_style_${option.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = strings.vizStyleLabel(option),
            color = if (isSelected) palette.onAccent else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (index < VisualizerStyle.entries.lastIndex) {
          Box(
            modifier = Modifier
              .padding(horizontal = 3.dp)
              .width(1.dp)
              .height(18.dp)
              .background(palette.textSecondary.copy(alpha = 0.25f)),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    if (visualizerNeedsMic && !micGranted && dspEnabled) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(68.dp)
          .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = strings.vizMicHint,
          color = palette.textSecondary,
          fontSize = 12.sp,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Button(
          onClick = onRequestMicPermission,
          colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
          modifier = Modifier.testTag("sonva_viz_grant_mic"),
        ) {
          Text(strings.vizGrantMic, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(72.dp)
          .padding(horizontal = 4.dp),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          @Suppress("UNUSED_VARIABLE")
          val tick = renderTick
          val baselineY = size.height - 6.dp.toPx()
          val maxBarHeight = (baselineY - 4.dp.toPx()).coerceAtLeast(4f)

          when (style) {
            VisualizerStyle.SPECTRUM_BARS,
            VisualizerStyle.LED_MATRIX,
            -> {
              val gap = 4.dp.toPx()
              val barWidth = ((size.width - gap * (bandCount - 1)) / bandCount).coerceAtLeast(3.dp.toPx())
              for (i in 0 until bandCount) {
                val x = i * (barWidth + gap)
                val v = animBins[i].coerceIn(0f, 1f)
                val barH = max(2.dp.toPx(), v * maxBarHeight)
                if (style == VisualizerStyle.LED_MATRIX) {
                  val segments = 8
                  val segGap = 2.dp.toPx()
                  val segH = ((maxBarHeight - segGap * (segments - 1)) / segments).coerceAtLeast(2f)
                  val activeSegs = (v * segments).roundToInt()
                  for (s in 0 until segments) {
                    val sy = baselineY - (s + 1) * segH - s * segGap
                    val lit = s < activeSegs
                    drawRoundRect(
                      color = if (lit) {
                        if (s >= segments - 2) palette.accent else palette.textPrimary.copy(alpha = 0.85f)
                      } else {
                        palette.slotTrackDark.copy(alpha = 0.6f)
                      },
                      topLeft = Offset(x, sy),
                      size = Size(barWidth, segH),
                      cornerRadius = CornerRadius(1.5.dp.toPx()),
                    )
                  }
                } else {
                  drawRoundRect(
                    brush = Brush.verticalGradient(
                      colors = listOf(palette.accent, palette.textPrimary.copy(alpha = 0.85f), palette.metalLight.copy(alpha = 0.7f)),
                      startY = baselineY - barH,
                      endY = baselineY,
                    ),
                    topLeft = Offset(x, baselineY - barH),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                  )
                  val peakY = (baselineY - animPeaks[i] * maxBarHeight).coerceIn(2f, baselineY - 2f)
                  if (animPeaks[i] > 0.04f) {
                    drawRoundRect(
                      color = palette.accent,
                      topLeft = Offset(x, peakY - 2.dp.toPx()),
                      size = Size(barWidth, 2.dp.toPx()),
                      cornerRadius = CornerRadius(1.dp.toPx()),
                    )
                  }
                }
              }
            }

            VisualizerStyle.MIRROR_SYMMETRY -> {
              val gap = 4.dp.toPx()
              val barWidth = ((size.width - gap * (bandCount - 1)) / bandCount).coerceAtLeast(3.dp.toPx())
              val centerY = size.height / 2f
              for (i in 0 until bandCount) {
                val x = i * (barWidth + gap)
                val halfH = max(1.5.dp.toPx(), animBins[i] * (centerY - 4.dp.toPx()))
                drawRoundRect(
                  brush = Brush.verticalGradient(
                    colors = listOf(palette.accent, palette.textPrimary.copy(alpha = 0.9f), palette.accent),
                  ),
                  topLeft = Offset(x, centerY - halfH),
                  size = Size(barWidth, halfH * 2f),
                  cornerRadius = CornerRadius(2.dp.toPx()),
                )
              }
            }

            VisualizerStyle.AUDIO_WAVE -> {
              val midY = size.height / 2f
              val amp = (size.height * 0.42f)
              wavePath.reset()
              for (i in 0 until waveCount) {
                val x = (i.toFloat() / (waveCount - 1)) * size.width
                val y = midY + animWave[i] * amp
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
              }
              drawPath(
                path = wavePath,
                color = palette.accent,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
              )
            }

            VisualizerStyle.RADIAL_PULSE -> {
              val cx = size.width / 2f
              val cy = size.height / 2f
              val maxR = minOf(size.width, size.height) * 0.46f
              drawCircle(
                color = palette.slotTrackDark,
                radius = maxR * 0.45f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx()),
              )
              val rays = 24
              for (r in 0 until rays) {
                val angle = (r.toFloat() / rays) * (2f * PI.toFloat())
                val len = animBins[r % bandCount] * maxR * 0.55f
                val r0 = maxR * 0.42f
                val r1 = r0 + max(2.dp.toPx(), len)
                drawLine(
                  color = if (r % 2 == 0) palette.accent else palette.textPrimary.copy(alpha = 0.85f),
                  start = Offset(cx + cos(angle) * r0, cy + sin(angle) * r0),
                  end = Offset(cx + cos(angle) * r1, cy + sin(angle) * r1),
                  strokeWidth = 2.5.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
          }

          drawLine(
            color = palette.borderHighlight.copy(alpha = 0.35f),
            start = Offset(0f, baselineY + 3.dp.toPx()),
            end = Offset(size.width, baselineY + 3.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
          )
        }

        if (!dspEnabled || !isPlaying) {
          Text(
            text = if (!dspEnabled) strings.vizStandbyDspOff else strings.vizStandbyPaused,
            color = palette.textSecondary.copy(alpha = 0.78f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(top = 2.dp, end = 4.dp)
              .testTag("sonva_viz_standby_label"),
          )
        }
      }
    }
  }
}

@Composable
fun VerticalFaderSlider(
  value: Float,
  minValue: Float = -GAIN_LIMIT_DB,
  maxValue: Float = GAIN_LIMIT_DB,
  enabled: Boolean,
  bandDescription: String,
  gainStateText: String,
  palette: SonvaAudioPalette,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val onChangeNow by rememberUpdatedState(onValueChange)
  var trackHeightPx by remember { mutableFloatStateOf(1f) }
  val normalized = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
  val steps = ((maxValue - minValue) / GAIN_STEP_DB).toInt() - 1

  fun updateFromOffsetY(y: Float) {
    if (!enabled || trackHeightPx <= 1f) return
    val clampedY = y.coerceIn(0f, trackHeightPx)
    val newNorm = 1f - (clampedY / trackHeightPx)
    val raw = minValue + newNorm * (maxValue - minValue)
    onChangeNow(SoundState.snapGain(raw.coerceIn(minValue, maxValue)))
  }

  Box(
    modifier = modifier
      .width(28.dp)
      .height(175.dp)
      .alpha(if (enabled) 1f else 0.55f)
      .semantics {
        contentDescription = bandDescription
        stateDescription = gainStateText
        progressBarRangeInfo = ProgressBarRangeInfo(value, minValue..maxValue, steps)
        if (enabled) {
          setProgress { target ->
            onChangeNow(SoundState.snapGain(target.coerceIn(minValue, maxValue)))
            true
          }
        } else {
          disabled()
        }
      }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        detectTapGestures { offset -> updateFromOffsetY(offset.y - 12.dp.toPx()) }
      }
      .pointerInput(enabled) {
        if (!enabled) return@pointerInput
        detectVerticalDragGestures(
          onDragStart = { offset -> updateFromOffsetY(offset.y - 12.dp.toPx()) },
        ) { change, _ ->
          change.consume()
          updateFromOffsetY(change.position.y - 12.dp.toPx())
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val topPad = 12.dp.toPx()
      trackHeightPx = (size.height - 2f * topPad).coerceAtLeast(1f)
      val trackW = 5.dp.toPx()
      val centerX = size.width / 2f
      val zeroY = topPad + trackHeightPx * 0.5f
      val thumbY = topPad + (1f - normalized) * trackHeightPx

      // Full recessed dark track
      drawRoundRect(
        color = palette.slotTrackDark,
        topLeft = Offset(centerX - trackW / 2f, topPad),
        size = Size(trackW, trackHeightPx),
        cornerRadius = CornerRadius(trackW / 2f),
      )

      // Active glowing track segment between 0 dB center and thumb
      val activeTop = minOf(zeroY, thumbY)
      val activeH = abs(thumbY - zeroY)
      if (activeH > 0.5f) {
        drawRoundRect(
          brush = Brush.verticalGradient(colors = listOf(palette.accent, palette.accentGlow)),
          topLeft = Offset(centerX - trackW / 2f, activeTop),
          size = Size(trackW, activeH),
          cornerRadius = CornerRadius(trackW / 2f),
        )
      }

      // Subtle center 0 dB tick
      drawLine(
        color = palette.borderHighlight.copy(alpha = 0.45f),
        start = Offset(centerX - 8.dp.toPx(), zeroY),
        end = Offset(centerX + 8.dp.toPx(), zeroY),
        strokeWidth = 1.dp.toPx(),
      )

      // Brushed metallic fader cap with 3 recessed lines
      val capW = 22.dp.toPx()
      val capH = 22.dp.toPx()
      val capTop = thumbY - capH / 2f
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(palette.metalLight, palette.knobCapHighlight, palette.metalDark),
        ),
        topLeft = Offset(centerX - capW / 2f, capTop),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(4.dp.toPx()),
      )
      drawRoundRect(
        color = palette.borderHighlight.copy(alpha = 0.85f),
        topLeft = Offset(centerX - capW / 2f, capTop),
        size = Size(capW, capH),
        style = Stroke(width = 1.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx()),
      )

      for (r in -1..1) {
        val lineY = thumbY + r * 4.5.dp.toPx()
        drawLine(
          color = palette.slotTrackDark.copy(alpha = 0.75f),
          start = Offset(centerX - 6.dp.toPx(), lineY),
          end = Offset(centerX + 6.dp.toPx(), lineY),
          strokeWidth = 1.4.dp.toPx(),
        )
      }
    }
  }
}

@Composable
fun SonvaRotaryKnob(
  value: Float,
  minValue: Float,
  maxValue: Float,
  palette: SonvaAudioPalette,
  contentDescriptionText: String,
  valueStateText: String,
  onValueChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
  knobSize: Dp = 74.dp,
  startAngleDeg: Float = 135f,
  sweepAngleDeg: Float = 270f,
  bipolarFromCenter: Boolean = false,
  enabled: Boolean = true,
  indicatorColor: Color = palette.accent,
  arcEndColor: Color = palette.accentGlow,
  onDoubleTapReset: (() -> Unit)? = null,
) {
  val onChangeNow by rememberUpdatedState(onValueChange)
  val latestValue by rememberUpdatedState(value)
  val fraction = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
  val currentAngle = startAngleDeg + fraction * sweepAngleDeg

  Box(
    modifier = modifier
      .size(knobSize + 14.dp)
      .alpha(if (enabled) 1f else 0.45f)
      .semantics {
        contentDescription = contentDescriptionText
        stateDescription = valueStateText
        progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(minValue, maxValue), minValue..maxValue)
        if (enabled) {
          setProgress { target ->
            onChangeNow(target.coerceIn(minValue, maxValue))
            true
          }
        } else {
          disabled()
        }
      }
      .pointerInput(enabled, minValue, maxValue) {
        if (!enabled) return@pointerInput
        detectDragGestures { change, dragAmount ->
          change.consume()
          val currentFrac = ((latestValue - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
          val delta = (dragAmount.x - dragAmount.y) / 140f
          val next = (currentFrac + delta).coerceIn(0f, 1f)
          onChangeNow(minValue + next * (maxValue - minValue))
        }
      }
      .pointerInput(enabled, minValue, maxValue, onDoubleTapReset) {
        if (!enabled) return@pointerInput
        detectTapGestures(
          onDoubleTap = { onDoubleTapReset?.invoke() },
          onTap = { offset ->
            val center = Offset(size.width / 2f, size.height / 2f)
            val dx = offset.x - center.x
            val dy = offset.y - center.y
            var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
            if (deg < 0f) deg += 360f
            val normalizedStart = ((startAngleDeg % 360f) + 360f) % 360f
            val diff = (deg - normalizedStart + 360f) % 360f
            if (diff <= sweepAngleDeg) {
              val f = (diff / sweepAngleDeg).coerceIn(0f, 1f)
              onChangeNow(minValue + f * (maxValue - minValue))
            }
          },
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val arcStroke = 4.dp.toPx()
      val arcInset = 4.dp.toPx()
      val arcSize = Size(size.width - arcInset * 2, size.height - arcInset * 2)

      // Dark unlit arc track
      drawArc(
        color = palette.slotTrackDark,
        startAngle = startAngleDeg,
        sweepAngle = sweepAngleDeg,
        useCenter = false,
        topLeft = Offset(arcInset, arcInset),
        size = arcSize,
        style = Stroke(width = arcStroke, cap = StrokeCap.Round),
      )

      // Lit progress arc using active accent
      if (bipolarFromCenter) {
        val midAngle = startAngleDeg + sweepAngleDeg * 0.5f
        val signedSweep = (fraction - 0.5f) * sweepAngleDeg
        if (abs(signedSweep) > 0.5f) {
          drawArc(
            color = indicatorColor,
            startAngle = midAngle,
            sweepAngle = signedSweep,
            useCenter = false,
            topLeft = Offset(arcInset, arcInset),
            size = arcSize,
            style = Stroke(width = arcStroke, cap = StrokeCap.Round),
          )
        }
      } else if (fraction > 0.005f) {
        drawArc(
          brush = Brush.sweepGradient(colors = listOf(arcEndColor, indicatorColor)),
          startAngle = startAngleDeg,
          sweepAngle = sweepAngleDeg * fraction,
          useCenter = false,
          topLeft = Offset(arcInset, arcInset),
          size = arcSize,
          style = Stroke(width = arcStroke, cap = StrokeCap.Round),
        )
      }

      // Flat brushed-metal face with bevel border
      val radius = knobSize.toPx() / 2f
      val center = Offset(size.width / 2f, size.height / 2f)

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            palette.metalLight.copy(alpha = 0.92f),
            palette.metalMid,
            palette.metalDark,
          ),
          center = center,
          radius = radius,
        ),
        radius = radius,
        center = center,
      )
      drawCircle(
        color = palette.borderLowlight.copy(alpha = 0.55f),
        radius = radius,
        center = center,
        style = Stroke(width = 1.2.dp.toPx()),
      )
      drawCircle(
        color = palette.borderHighlight.copy(alpha = 0.65f),
        radius = (radius - 1.2.dp.toPx()).coerceAtLeast(1f),
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Illuminated pointer line on flat knob face
      rotate(degrees = currentAngle, pivot = center) {
        drawLine(
          color = indicatorColor,
          start = Offset(center.x + radius * 0.34f, center.y),
          end = Offset(center.x + radius * 0.84f, center.y),
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
    }
  }
}

@Composable
fun SonvaSlideDrawerOverlay(
  isOpen: Boolean,
  selectedItem: SonvaDrawerItem,
  palette: SonvaAudioPalette,
  onDismiss: () -> Unit,
  onItemSelected: (SonvaDrawerItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  Box(modifier = modifier.fillMaxSize()) {
    if (isOpen) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.55f))
          .clickable(onClick = onDismiss)
          .testTag("sonva_drawer_backdrop"),
      )
    }

    AnimatedVisibility(
      visible = isOpen,
      enter = slideInHorizontally(
        initialOffsetX = { fullWidth -> fullWidth },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      ),
      exit = slideOutHorizontally(
        targetOffsetX = { fullWidth -> fullWidth },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
      ),
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .fillMaxHeight()
        .fillMaxWidth(0.78f),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .shadow(16.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(
                palette.metalLight.copy(alpha = 0.92f),
                palette.metalMid,
                palette.metalDark,
              ),
            ),
          )
          .border(BorderStroke(1.dp, palette.borderHighlight.copy(alpha = 0.5f)))
          .statusBarsPadding()
          .navigationBarsPadding()
          .testTag("sonva_drawer_panel"),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 26.dp, bottom = 22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          SonvaLogoBadge(palette = palette, size = 54.dp)
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = strings.appBrandTitle,
            color = palette.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
          )
        }

        SonvaDrawerItem.entries.forEach { item ->
          val isSelected = item == selectedItem
          val icon: ImageVector = when (item) {
            SonvaDrawerItem.PROFILES -> Icons.Outlined.AccountCircle
            SonvaDrawerItem.PEGEL_AUDIO_SETTINGS -> Icons.Outlined.Tune
            SonvaDrawerItem.BACKUP_RESTORE -> Icons.Outlined.Storage
            SonvaDrawerItem.APPLICATION_SETTINGS -> Icons.Outlined.Settings
            SonvaDrawerItem.HELP_ABOUT -> Icons.Outlined.Info
          }
          val label = strings.drawerLabel(item)

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 58.dp)
              .background(
                if (isSelected) Brush.horizontalGradient(
                  listOf(
                    palette.accent.copy(alpha = 0.25f),
                    palette.metalLight.copy(alpha = 0.45f),
                    palette.metalMid.copy(alpha = 0.3f),
                  ),
                ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent)),
              )
              .clickable { onItemSelected(item) }
              .padding(horizontal = 20.dp)
              .testTag("sonva_drawer_${item.tagSuffix}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = label,
              tint = palette.textPrimary.copy(alpha = if (isSelected) 1f else 0.85f),
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
              text = label,
              color = palette.textPrimary,
              fontSize = 15.sp,
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(palette.borderLowlight.copy(alpha = 0.55f)),
          )
        }
      }
    }
  }
}
