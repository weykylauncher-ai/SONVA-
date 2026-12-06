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
import androidx.compose.ui.draw.drawWithCache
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
import androidx.compose.ui.graphics.lerp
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
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onBackClick,
        modifier = Modifier
          .size(40.dp)
          .testTag("sonva_audio_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = strings.backContentDescription,
          tint = palette.textPrimary.copy(alpha = 0.9f),
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.width(2.dp))
      SonvaLogoBadge(palette = palette, size = 34.dp)
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = strings.appBrandTitle,
        color = palette.textPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp,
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
  lightEmboss: Boolean = false,
) {
  Box(
    modifier = modifier
      .size(size)
      .shadow(if (lightEmboss) 6.dp else 4.dp, CircleShape)
      .clip(CircleShape)
      .background(
        if (lightEmboss) {
          Brush.radialGradient(
            colors = listOf(Color(0xFFF3F7FA), Color(0xFFBDC7D1), Color(0xFF7B8692)),
          )
        } else {
          Brush.radialGradient(
            colors = listOf(palette.metalLight, palette.metalMid, palette.panelDark),
          )
        },
      )
      .border(
        width = 2.dp,
        brush = Brush.verticalGradient(
          listOf(Color.White.copy(alpha = 0.85f), palette.borderLowlight.copy(alpha = 0.8f)),
        ),
        shape = CircleShape,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "S",
      color = if (lightEmboss) Color(0xFF45505C) else palette.textPrimary,
      fontSize = (size.value * 0.54f).sp,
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
  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(palette.screenBackground)
      .padding(horizontal = 14.dp, vertical = 8.dp),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(palette.slotTrackDark)
        .border(1.dp, palette.metalDark.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
        .padding(3.dp),
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      SonvaMainTab.entries.forEach { tab ->
        val isSelected = tab == activeTab
        val label = if (tab == SonvaMainTab.EQUALIZER) strings.tabEqualizer else strings.tabKnobs
        val tag = if (tab == SonvaMainTab.EQUALIZER) "sonva_tab_equalizer" else "sonva_tab_knobs"
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
              if (isSelected) {
                Brush.verticalGradient(
                  listOf(palette.metalMid, palette.metalDark, palette.panelDark),
                )
              } else {
                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
              },
            )
            .border(
              width = if (isSelected) 1.dp else 0.dp,
              color = if (isSelected) palette.borderHighlight.copy(alpha = 0.45f) else Color.Transparent,
              shape = RoundedCornerShape(11.dp),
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
            color = if (isSelected) palette.accentIce else palette.textSecondary.copy(alpha = 0.75f),
            fontSize = 15.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (isSelected) {
            Box(
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.76f)
                .height(2.5.dp)
                .background(
                  Brush.horizontalGradient(
                    listOf(Color.Transparent, palette.accentIce, palette.accentIce, Color.Transparent),
                  ),
                ),
            )
          }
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
  val trackWidth = 66.dp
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
          Brush.verticalGradient(listOf(palette.slotTrackDark, palette.panelDark)),
        )
        .border(
          1.dp,
          if (checked) palette.borderHighlight.copy(alpha = 0.55f) else palette.borderLowlight,
          RoundedCornerShape(50),
        )
        .padding(horizontal = 3.dp),
      contentAlignment = Alignment.CenterStart,
    ) {
      if (checked) {
        Text(
          text = strings.switchOn,
          color = palette.accentIce,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(start = 8.dp),
        )
      } else {
        Text(
          text = strings.switchOff,
          color = palette.textSecondary.copy(alpha = 0.72f),
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 7.dp),
        )
      }

      Box(
        modifier = Modifier
          .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
          .size(thumbSize)
          .shadow(4.dp, CircleShape)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              listOf(Color.White, palette.knobCapHighlight, palette.metalMid, palette.metalDark),
            ),
          )
          .border(0.8.dp, Color.White.copy(alpha = 0.8f), CircleShape),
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

  val bandCount = 26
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
      .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(18.dp))
      .padding(horizontal = 12.dp, vertical = 10.dp)
      .testTag("sonva_spectrum_card"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(palette.slotTrackDark)
        .border(1.dp, palette.borderLowlight, RoundedCornerShape(12.dp))
        .padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      VisualizerStyle.entries.forEachIndexed { index, option ->
        val isSelected = option == style
        Box(
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
              if (isSelected) {
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), palette.accentIce, palette.accent))
              } else {
                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
              },
            )
            .border(
              width = if (isSelected) 1.dp else 0.dp,
              color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color.Transparent,
              shape = RoundedCornerShape(9.dp),
            )
            .semantics { selected = isSelected }
            .clickable { onSelectStyle(option) }
            .testTag("sonva_viz_style_${option.name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = strings.vizStyleLabel(option),
            color = if (isSelected) Color(0xFF101820) else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (index < VisualizerStyle.entries.lastIndex) {
          Box(
            modifier = Modifier
              .padding(horizontal = 2.dp)
              .width(1.dp)
              .height(18.dp)
              .background(palette.borderHighlight.copy(alpha = 0.25f)),
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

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
          color = palette.textOnSteelBottom,
          fontSize = 12.sp,
          modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(8.dp))
        Button(
          onClick = onRequestMicPermission,
          colors = ButtonDefaults.buttonColors(containerColor = palette.accentIce, contentColor = palette.onAccent),
          modifier = Modifier.testTag("sonva_viz_grant_mic"),
        ) {
          Text(strings.vizGrantMic, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(74.dp)
          .padding(horizontal = 4.dp),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          @Suppress("UNUSED_VARIABLE")
          val tick = renderTick
          val baselineY = size.height - 4.dp.toPx()
          val maxBarHeight = (baselineY - 4.dp.toPx()).coerceAtLeast(4f)

          when (style) {
            VisualizerStyle.SPECTRUM_BARS,
            VisualizerStyle.LED_MATRIX,
            -> {
              val gap = 3.5.dp.toPx()
              val barWidth = ((size.width - gap * (bandCount - 1)) / bandCount).coerceAtLeast(2.5.dp.toPx())
              for (i in 0 until bandCount) {
                val x = i * (barWidth + gap)
                val v = animBins[i].coerceIn(0f, 1f)
                val barH = max(3.dp.toPx(), v * maxBarHeight)
                if (style == VisualizerStyle.LED_MATRIX) {
                  val segments = 9
                  val segGap = 1.8.dp.toPx()
                  val segH = ((maxBarHeight - segGap * (segments - 1)) / segments).coerceAtLeast(2f)
                  val activeSegs = max(1, (v * segments).roundToInt())
                  for (s in 0 until segments) {
                    val sy = baselineY - (s + 1) * segH - s * segGap
                    val lit = if (latestPlaying && dspEnabled) s < activeSegs else s == 0
                    drawRoundRect(
                      color = if (lit) {
                        if (s >= segments - 3) palette.accentIce else Color(0xFFD5DEE6).copy(alpha = 0.88f)
                      } else {
                        palette.slotTrackDark.copy(alpha = 0.45f)
                      },
                      topLeft = Offset(x, sy),
                      size = Size(barWidth, segH),
                      cornerRadius = CornerRadius(1.dp.toPx()),
                    )
                  }
                } else {
                  drawRoundRect(
                    brush = Brush.verticalGradient(
                      colors = listOf(palette.accentIce, Color(0xFFDCE4EC), palette.metalDark),
                      startY = baselineY - barH,
                      endY = baselineY,
                    ),
                    topLeft = Offset(x, baselineY - barH),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(1.5.dp.toPx()),
                  )
                  val peakY = (baselineY - animPeaks[i] * maxBarHeight).coerceIn(2f, baselineY - 2f)
                  if (animPeaks[i] > 0.04f) {
                    drawRoundRect(
                      color = palette.accentIce,
                      topLeft = Offset(x, peakY - 2.dp.toPx()),
                      size = Size(barWidth, 2.dp.toPx()),
                      cornerRadius = CornerRadius(1.dp.toPx()),
                    )
                  }
                }
              }
            }

            VisualizerStyle.MIRROR_SYMMETRY -> {
              val gap = 3.5.dp.toPx()
              val barWidth = ((size.width - gap * (bandCount - 1)) / bandCount).coerceAtLeast(2.5.dp.toPx())
              val centerY = size.height / 2f
              for (i in 0 until bandCount) {
                val x = i * (barWidth + gap)
                val halfH = max(2.dp.toPx(), animBins[i] * (centerY - 4.dp.toPx()))
                drawRoundRect(
                  brush = Brush.verticalGradient(
                    colors = listOf(palette.accentIce, Color.White.copy(alpha = 0.9f), palette.accentIce),
                  ),
                  topLeft = Offset(x, centerY - halfH),
                  size = Size(barWidth, halfH * 2f),
                  cornerRadius = CornerRadius(1.5.dp.toPx()),
                )
              }
            }

            VisualizerStyle.AUDIO_WAVE -> {
              val midY = size.height / 2f
              val amp = size.height * 0.42f
              wavePath.reset()
              for (i in 0 until waveCount) {
                val x = (i.toFloat() / (waveCount - 1)) * size.width
                val y = midY + animWave[i] * amp
                if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
              }
              drawPath(
                path = wavePath,
                color = palette.accentIce,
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
                  color = if (r % 2 == 0) palette.accentIce else Color.White.copy(alpha = 0.85f),
                  start = Offset(cx + cos(angle) * r0, cy + sin(angle) * r0),
                  end = Offset(cx + cos(angle) * r1, cy + sin(angle) * r1),
                  strokeWidth = 2.5.dp.toPx(),
                  cap = StrokeCap.Round,
                )
              }
            }
          }
        }

        if (!dspEnabled || !isPlaying) {
          Text(
            text = if (!dspEnabled) strings.vizStandbyDspOff else strings.vizStandbyPaused,
            color = palette.textOnSteelBottom.copy(alpha = 0.82f),
            fontSize = 10.sp,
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
      .height(178.dp)
      .alpha(if (enabled) 1f else 0.52f)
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
      val trackW = 6.5.dp.toPx()
      val centerX = size.width / 2f
      val bottomY = topPad + trackHeightPx
      val zeroY = topPad + trackHeightPx * 0.5f
      val thumbY = topPad + (1f - normalized) * trackHeightPx

      // Full recessed dark black fader slot
      drawRoundRect(
        color = palette.slotTrackDark,
        topLeft = Offset(centerX - trackW / 2f, topPad),
        size = Size(trackW, trackHeightPx),
        cornerRadius = CornerRadius(trackW / 2f),
      )

      // Subtle outer rim around the dark fader slot
      drawRoundRect(
        color = palette.borderHighlight.copy(alpha = 0.18f),
        topLeft = Offset(centerX - trackW / 2f, topPad),
        size = Size(trackW, trackHeightPx),
        style = Stroke(width = 0.8.dp.toPx()),
        cornerRadius = CornerRadius(trackW / 2f),
      )

      // Center 0 dB tick mark
      drawLine(
        color = palette.borderHighlight.copy(alpha = 0.45f),
        start = Offset(centerX - 7.dp.toPx(), zeroY),
        end = Offset(centerX + 7.dp.toPx(), zeroY),
        strokeWidth = 1.dp.toPx(),
      )

      // Glowing icy accent bar filling from bottom (-12 dB) up to the fader cap (as in reference image)
      val glowH = (bottomY - thumbY).coerceAtLeast(0f)
      if (glowH > 1f) {
        drawRoundRect(
          brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.92f), palette.accentIce, palette.accent),
            startY = thumbY,
            endY = bottomY,
          ),
          topLeft = Offset(centerX - (trackW * 0.72f) / 2f, thumbY),
          size = Size(trackW * 0.72f, glowH),
          cornerRadius = CornerRadius(trackW / 2f),
        )
      }

      // Beveled chrome metallic fader cap with 3 dark horizontal grip grooves
      val capW = 22.dp.toPx()
      val capH = 24.dp.toPx()
      val capTop = thumbY - capH / 2f
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(centerX - capW / 2f, capTop + 2.dp.toPx()),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(3.5.dp.toPx()),
      )
      drawRoundRect(
        brush = Brush.verticalGradient(
          0.0f to Color(0xFFF1F5F8),
          0.25f to Color(0xFFC5CFD9),
          0.65f to Color(0xFF919CA8),
          1.0f to Color(0xFF5D6772),
        ),
        topLeft = Offset(centerX - capW / 2f, capTop),
        size = Size(capW, capH),
        cornerRadius = CornerRadius(3.5.dp.toPx()),
      )
      drawRoundRect(
        brush = Brush.verticalGradient(
          listOf(Color.White.copy(alpha = 0.9f), palette.borderLowlight.copy(alpha = 0.85f)),
        ),
        topLeft = Offset(centerX - capW / 2f, capTop),
        size = Size(capW, capH),
        style = Stroke(width = 1.dp.toPx()),
        cornerRadius = CornerRadius(3.5.dp.toPx()),
      )

      for (r in -1..1) {
        val lineY = thumbY + r * 4.5.dp.toPx()
        drawLine(
          color = Color(0xFF2B323A),
          start = Offset(centerX - 6.5.dp.toPx(), lineY),
          end = Offset(centerX + 6.5.dp.toPx(), lineY),
          strokeWidth = 1.5.dp.toPx(),
        )
        drawLine(
          color = Color.White.copy(alpha = 0.45f),
          start = Offset(centerX - 6.5.dp.toPx(), lineY + 1.2.dp.toPx()),
          end = Offset(centerX + 6.5.dp.toPx(), lineY + 1.2.dp.toPx()),
          strokeWidth = 0.7.dp.toPx(),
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
  indicatorColor: Color = palette.accentIce,
  arcEndColor: Color = palette.accent,
  onDoubleTapReset: (() -> Unit)? = null,
) {
  val onChangeNow by rememberUpdatedState(onValueChange)
  val latestValue by rememberUpdatedState(value)
  val fraction = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
  val currentAngle = startAngleDeg + fraction * sweepAngleDeg

  Box(
    modifier = modifier
      .size(knobSize + 18.dp)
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
      val radius = knobSize.toPx() / 2f
      val center = Offset(size.width / 2f, size.height / 2f)
      val arcStroke = 4.dp.toPx()
      val arcInset = 4.5.dp.toPx()
      val arcSize = Size(size.width - arcInset * 2, size.height - arcInset * 2)

      // Dark circular recessed well behind the metallic dial (visible in Image 1 & 2)
      drawCircle(
        color = palette.slotTrackDark,
        radius = radius + 6.dp.toPx(),
        center = center,
      )
      drawCircle(
        color = palette.borderHighlight.copy(alpha = 0.28f),
        radius = radius + 6.5.dp.toPx(),
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Unlit circular track inside well
      drawArc(
        color = Color(0xFF1A2026),
        startAngle = startAngleDeg,
        sweepAngle = sweepAngleDeg,
        useCenter = false,
        topLeft = Offset(arcInset, arcInset),
        size = arcSize,
        style = Stroke(width = arcStroke, cap = StrokeCap.Round),
      )

      // Glowing outer arc with soft aura
      if (bipolarFromCenter) {
        val midAngle = startAngleDeg + sweepAngleDeg * 0.5f
        val signedSweep = (fraction - 0.5f) * sweepAngleDeg
        if (abs(signedSweep) > 0.5f) {
          drawArc(
            color = indicatorColor.copy(alpha = 0.32f),
            startAngle = midAngle,
            sweepAngle = signedSweep,
            useCenter = false,
            topLeft = Offset(arcInset, arcInset),
            size = arcSize,
            style = Stroke(width = arcStroke * 2.1f, cap = StrokeCap.Round),
          )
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
          color = indicatorColor.copy(alpha = 0.30f),
          startAngle = startAngleDeg,
          sweepAngle = sweepAngleDeg * fraction,
          useCenter = false,
          topLeft = Offset(arcInset, arcInset),
          size = arcSize,
          style = Stroke(width = arcStroke * 2.1f, cap = StrokeCap.Round),
        )
        drawArc(
          brush = Brush.sweepGradient(colors = listOf(arcEndColor, indicatorColor, Color.White)),
          startAngle = startAngleDeg,
          sweepAngle = sweepAngleDeg * fraction,
          useCenter = false,
          topLeft = Offset(arcInset, arcInset),
          size = arcSize,
          style = Stroke(width = arcStroke, cap = StrokeCap.Round),
        )
      }

      // Drop shadow under machined knob
      drawCircle(
        color = Color.Black.copy(alpha = 0.55f),
        radius = radius + 1.dp.toPx(),
        center = Offset(center.x, center.y + 2.dp.toPx()),
      )

      // Conical brushed-aluminum face (classic 4-quadrant lathe shine seen in Image 1 & 2)
      drawCircle(
        brush = Brush.sweepGradient(
          colorStops = arrayOf(
            0.00f to Color(0xFF6B7682),
            0.12f to Color(0xFFDCE4EC),
            0.25f to Color(0xFF8C97A3),
            0.38f to Color(0xFF535D67),
            0.50f to Color(0xFF6A7581),
            0.62f to Color(0xFFE7EEF4),
            0.75f to Color(0xFF9AA5B1),
            0.88f to Color(0xFF525B65),
            1.00f to Color(0xFF6B7682),
          ),
          center = center,
        ),
        radius = radius,
        center = center,
      )

      // Subtle inner circular sheen
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.18f)),
          center = center,
          radius = radius,
        ),
        radius = radius,
        center = center,
      )

      // Machined chrome edge bevel
      drawCircle(
        brush = Brush.verticalGradient(
          listOf(Color.White.copy(alpha = 0.92f), Color(0xFF3A424B)),
        ),
        radius = radius - 0.6.dp.toPx(),
        center = center,
        style = Stroke(width = 1.6.dp.toPx()),
      )

      // Glowing indicator slot near rim with soft halo + bright center core
      rotate(degrees = currentAngle, pivot = center) {
        val start = Offset(center.x + radius * 0.42f, center.y)
        val end = Offset(center.x + radius * 0.84f, center.y)
        drawLine(
          color = indicatorColor.copy(alpha = 0.45f),
          start = start,
          end = end,
          strokeWidth = 6.5.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = lerp(indicatorColor, Color.White, 0.45f),
          start = start,
          end = end,
          strokeWidth = 3.2.dp.toPx(),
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
  val drawerShape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)

  Box(modifier = modifier.fillMaxSize()) {
    if (isOpen) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.56f))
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
          .shadow(20.dp, drawerShape)
          .clip(drawerShape)
          .background(
            Brush.verticalGradient(
              0.0f to palette.drawerTop,
              0.42f to palette.drawerMid,
              1.0f to palette.drawerBottom,
            ),
          )
          .drawWithCache {
            val l1 = Color.White.copy(alpha = 0.07f)
            val l2 = Color.Black.copy(alpha = 0.04f)
            onDrawBehind {
              val step = 2.5.dp.toPx()
              var y = 0f
              var i = 0
              while (y < size.height) {
                drawLine(if (i % 2 == 0) l1 else l2, Offset(0f, y), Offset(size.width, y), 1f)
                y += step
                i++
              }
            }
          }
          .border(
            BorderStroke(
              1.5.dp,
              Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), Color(0xFF535D67))),
            ),
            shape = drawerShape,
          )
          .statusBarsPadding()
          .navigationBarsPadding()
          .testTag("sonva_drawer_panel"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 34.dp, bottom = 30.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SonvaLogoBadge(palette = palette, size = 48.dp, lightEmboss = true)
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = strings.appBrandTitle,
            color = Color(0xFF45505C),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.5.sp,
          )
        }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFF5D6772).copy(alpha = 0.55f)),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.45f)),
        )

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
              .heightIn(min = 62.dp)
              .background(
                if (isSelected) {
                  Brush.horizontalGradient(
                    listOf(
                      palette.accentIce.copy(alpha = 0.28f),
                      Color.White.copy(alpha = 0.42f),
                      palette.accentIce.copy(alpha = 0.22f),
                    ),
                  )
                } else {
                  Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                },
              )
              .then(
                if (isSelected) {
                  Modifier.border(
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.68f)),
                  )
                } else {
                  Modifier
                },
              )
              .clickable { onItemSelected(item) }
              .padding(horizontal = 20.dp)
              .testTag("sonva_drawer_${item.tagSuffix}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(
                    listOf(Color(0xFFF6F9FC), Color(0xFFB7C2CD), Color(0xFF7D8894)),
                  ),
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF2B343E),
                modifier = Modifier.size(19.dp),
              )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
              text = label,
              color = palette.drawerText,
              fontSize = 16.sp,
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(Color(0xFF5D6772).copy(alpha = 0.55f)),
          )
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(1.dp)
              .background(Color.White.copy(alpha = 0.42f)),
          )
        }
      }
    }
  }
}
