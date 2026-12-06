package com.example.ui.sonva

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.pegel.PegelSettings
import com.example.playback.pegel.BAND_CENTERS_HZ
import com.example.playback.pegel.BAND_COUNT
import com.example.playback.pegel.Preset
import com.example.playback.pegel.ReverbRoom
import com.example.playback.pegel.SoundState
import com.example.ui.pegel.LocalPegelStrings
import com.example.ui.pegel.bandLabel
import com.example.ui.pegel.gainLabel
import com.example.ui.pegel.sound.PegelSoundUi
import kotlin.math.abs
import kotlin.math.roundToInt

private val SONVA_REVERB_ROOMS = listOf(
  ReverbRoom.SMALL_ROOM,
  ReverbRoom.MEDIUM_ROOM,
  ReverbRoom.LARGE_ROOM,
  ReverbRoom.MEDIUM_HALL,
  ReverbRoom.LARGE_HALL,
  ReverbRoom.PLATE,
)

@Composable
fun EqualizerTabContent(
  state: SoundState,
  presets: List<Preset>,
  eqEnabled: Boolean,
  palette: SonvaAudioPalette,
  onToggleEq: (Boolean) -> Unit,
  onBandGainChange: (Int, Float) -> Unit,
  onSelectPreset: (String) -> Unit,
  onOpenAllPresets: () -> Unit,
  onSaveCustomPreset: () -> Unit,
  onResetEqualizer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  val pegelStrings = LocalPegelStrings.current

  val quickPresets = listOf(
    "flat" to strings.presetFlatShort,
    "bass" to strings.presetBassShort,
    "rock" to strings.presetRockShort,
    "pop" to strings.presetPopShort,
    "vocal" to strings.presetVocalShort,
  )
  val quickPresetIds = quickPresets.map { it.first }.toSet()
  val activePreset = presets.firstOrNull { it.id == state.presetId }
  val isNonQuickPresetSelected = activePreset != null && activePreset.id !in quickPresetIds

  Column(
    modifier = modifier
      .fillMaxWidth()
      .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(18.dp))
      .padding(horizontal = 12.dp, vertical = 12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.equalizerTitle,
          color = palette.textOnSteelTop,
          fontSize = 18.sp,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = activePreset?.let { pegelStrings.presetName(it) } ?: pegelStrings.eqPresetCustom,
          color = palette.textOnSteelTop.copy(alpha = 0.72f),
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      SonvaMetalSwitch(
        checked = eqEnabled,
        palette = palette,
        contentDescriptionText = strings.equalizerTitle,
        onCheckedChange = onToggleEq,
        modifier = Modifier.testTag("sonva_eq_switch"),
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.Top,
    ) {
      Column(
        modifier = Modifier
          .height(178.dp)
          .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End,
      ) {
        Text(
          text = "+12",
          color = palette.textOnSteelBottom,
          fontSize = 10.sp,
          style = TextStyle(fontFeatureSettings = "tnum"),
          maxLines = 1,
        )
        Text(
          text = "0",
          color = palette.textOnSteelBottom,
          fontSize = 10.sp,
          style = TextStyle(fontFeatureSettings = "tnum"),
          maxLines = 1,
        )
        Text(
          text = "-12",
          color = palette.textOnSteelBottom,
          fontSize = 10.sp,
          style = TextStyle(fontFeatureSettings = "tnum"),
          maxLines = 1,
        )
      }

      Spacer(modifier = Modifier.width(4.dp))

      Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        for (bandIndex in 0 until BAND_COUNT) {
          val freqText = bandLabel(BAND_CENTERS_HZ[bandIndex])
          val db = state.gainsDb.getOrElse(bandIndex) { 0f }
          val gainText = gainLabel(db)
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            VerticalFaderSlider(
              value = db,
              enabled = eqEnabled,
              bandDescription = pegelStrings.eqBandDescription(freqText),
              gainStateText = pegelStrings.eqGainState(gainText),
              palette = palette,
              onValueChange = { newValue -> onBandGainChange(bandIndex, newValue) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("sonva_eq_band_$bandIndex"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = freqText,
              color = palette.textOnSteelBottom,
              fontSize = 10.sp,
              fontWeight = FontWeight.Medium,
              style = TextStyle(fontFeatureSettings = "tnum"),
              maxLines = 1,
              softWrap = false,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("sonva_eq_freq_$bandIndex"),
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      quickPresets.forEach { (presetId, label) ->
        val isSelected = state.presetId == presetId
        SonvaBottomSlotButton(
          palette = palette,
          isSelected = isSelected,
          text = label,
          onClick = { onSelectPreset(presetId) },
          modifier = Modifier
            .weight(1f)
            .testTag("sonva_quick_preset_$presetId"),
        )
      }

      SonvaBottomIconSlotButton(
        palette = palette,
        isSelected = isNonQuickPresetSelected,
        icon = Icons.Rounded.Equalizer,
        contentDescriptionText = strings.presetsOpenAll,
        onClick = onOpenAllPresets,
        modifier = Modifier
          .weight(1f)
          .testTag("sonva_presets_sheet_btn"),
      )

      val canSaveCustom = activePreset == null
      val canReset = activePreset != null && activePreset.id != "flat"
      SonvaBottomIconSlotButton(
        palette = palette,
        isSelected = false,
        enabled = canSaveCustom || canReset,
        icon = if (canSaveCustom) Icons.Rounded.BookmarkAdd else Icons.Rounded.RestartAlt,
        contentDescriptionText = if (canSaveCustom) strings.saveCustomPreset else strings.resetEqualizer,
        onClick = {
          if (canSaveCustom) onSaveCustomPreset() else onResetEqualizer()
        },
        modifier = Modifier
          .weight(1f)
          .testTag("sonva_save_or_reset_btn"),
      )
    }
  }
}

@Composable
private fun SonvaBottomSlotButton(
  palette: SonvaAudioPalette,
  isSelected: Boolean,
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(9.dp), spotColor = if (isSelected) palette.accentIce else Color.Black)
      .clip(RoundedCornerShape(9.dp))
      .background(
        if (isSelected) {
          Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), palette.accentIce, palette.accent))
        } else {
          Brush.verticalGradient(listOf(palette.metalMid, palette.panelDark, palette.slotTrackDark))
        },
      )
      .border(
        width = 1.dp,
        color = if (isSelected) Color.White.copy(alpha = 0.8f) else palette.borderLowlight,
        shape = RoundedCornerShape(9.dp),
      )
      .semantics { selected = isSelected }
      .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      color = if (isSelected) Color(0xFF0E161E) else palette.textPrimary,
      fontSize = 10.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 3.dp),
    )
  }
}

@Composable
private fun SonvaBottomIconSlotButton(
  palette: SonvaAudioPalette,
  isSelected: Boolean,
  icon: ImageVector,
  contentDescriptionText: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .alpha(if (enabled) 1f else 0.45f)
      .shadow(if (isSelected) 6.dp else 2.dp, RoundedCornerShape(9.dp))
      .clip(RoundedCornerShape(9.dp))
      .background(
        if (isSelected) {
          Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), palette.accentIce, palette.accent))
        } else {
          Brush.verticalGradient(listOf(palette.metalMid, palette.panelDark, palette.slotTrackDark))
        },
      )
      .border(
        width = 1.dp,
        color = if (isSelected) Color.White.copy(alpha = 0.8f) else palette.borderLowlight,
        shape = RoundedCornerShape(9.dp),
      )
      .semantics {
        contentDescription = contentDescriptionText
        selected = isSelected
      }
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescriptionText,
      tint = if (isSelected) Color(0xFF0E161E) else palette.textPrimary,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
fun KnobsTabContent(
  soundUi: PegelSoundUi,
  palette: SonvaAudioPalette,
  onBassChange: (Float) -> Unit,
  onLoudnessChange: (Float) -> Unit,
  onVirtualizerChange: (Float) -> Unit,
  onBalanceChange: (Float) -> Unit,
  onMasterVolumeChange: (Int) -> Unit,
  onSelectReverb: (ReverbRoom) -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalSonvaAudioStrings.current
  val pegelStrings = LocalPegelStrings.current
  val state = soundUi.state

  var lastSelectedRoom by rememberSaveable { mutableStateOf(ReverbRoom.MEDIUM_ROOM) }
  LaunchedEffect(state.reverb) {
    if (state.reverb != ReverbRoom.NONE) {
      lastSelectedRoom = state.reverb
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Outer metallic frame holding the 3 + 2 individual recessed sub-cards (Image 2)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(20.dp))
        .padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
      ) {
        val bassPct = if (state.bassOn) (state.bassStrength * 100f).roundToInt() else 0
        SonvaKnobSubCard(
          title = strings.knobBassBoost,
          value = if (state.bassOn) state.bassStrength * 100f else 0f,
          minValue = 0f,
          maxValue = 100f,
          valueLabel = "$bassPct%",
          knobSize = 64.dp,
          palette = palette,
          onValueChange = { onBassChange(it.coerceIn(0f, 100f)) },
          onDoubleTapReset = { onBassChange(0f) },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          knobTag = "sonva_knob_bass",
        )

        val loudPct = if (state.loudnessOn) (state.loudnessStrength * 100f).roundToInt() else 0
        SonvaKnobSubCard(
          title = strings.knobLoudness,
          value = if (state.loudnessOn) state.loudnessStrength * 100f else 0f,
          minValue = 0f,
          maxValue = 100f,
          valueLabel = "$loudPct%",
          knobSize = 64.dp,
          palette = palette,
          onValueChange = { onLoudnessChange(it.coerceIn(0f, 100f)) },
          onDoubleTapReset = { onLoudnessChange(0f) },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          knobTag = "sonva_knob_loudness",
        )

        val virtPct = if (state.virtualizerOn) (state.virtualizerStrength * 100f).roundToInt() else 0
        SonvaKnobSubCard(
          title = strings.knobVirtualizer,
          value = if (state.virtualizerOn) state.virtualizerStrength * 100f else 0f,
          minValue = 0f,
          maxValue = 100f,
          valueLabel = if (soundUi.virtualizerAvailable) "$virtPct%" else strings.effectUnavailableShort,
          knobSize = 64.dp,
          enabled = soundUi.virtualizerAvailable,
          palette = palette,
          onValueChange = { onVirtualizerChange(it.coerceIn(0f, 100f)) },
          onDoubleTapReset = { onVirtualizerChange(0f) },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          knobTag = "sonva_knob_virtualizer",
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
      ) {
        val balancePct = (abs(state.balance) * 100f).roundToInt()
        val balanceText = when {
          abs(state.balance) < 0.04f -> strings.balanceCenter
          state.balance < 0f -> strings.balanceLeftPct(balancePct)
          else -> strings.balanceRightPct(balancePct)
        }
        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(14.dp), elevation = 4.dp)
            .padding(horizontal = 8.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = strings.knobBalance,
            color = palette.textOnSteelTop,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = strings.balanceLeftShort,
              color = palette.textOnSteelBottom,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(bottom = 4.dp),
            )
            Spacer(modifier = Modifier.width(2.dp))
            SonvaRotaryKnob(
              value = state.balance,
              minValue = -1f,
              maxValue = 1f,
              palette = palette,
              contentDescriptionText = strings.knobBalance,
              valueStateText = balanceText,
              startAngleDeg = -135f,
              sweepAngleDeg = 90f,
              bipolarFromCenter = true,
              knobSize = 78.dp,
              onDoubleTapReset = { onBalanceChange(0f) },
              onValueChange = { raw ->
                val snapped = if (abs(raw) < 0.04f) 0f else raw.coerceIn(-1f, 1f)
                onBalanceChange(snapped)
              },
              modifier = Modifier.testTag("sonva_knob_balance"),
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = strings.balanceRightShort,
              color = palette.textOnSteelBottom,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(bottom = 4.dp),
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = balanceText,
            color = palette.textOnSteelBottom,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
          )
        }

        val masterPct = soundUi.masterVolumePercent
        val isOver100 = soundUi.isOverMaxSafeVolume
        SonvaKnobSubCard(
          title = strings.knobMasterVolume,
          value = masterPct.toFloat(),
          minValue = PegelSettings.MASTER_VOLUME_MIN_PERCENT.toFloat(),
          maxValue = PegelSettings.MASTER_VOLUME_MAX_PERCENT.toFloat(),
          valueLabel = "$masterPct%",
          knobSize = 78.dp,
          valueColor = if (isOver100) palette.warningAccent else palette.textOnSteelBottom,
          indicatorColor = if (isOver100) palette.warningAccent else palette.accentIce,
          arcEndColor = if (isOver100) palette.warningAccent.copy(alpha = 0.72f) else palette.accent,
          badgeText = if (isOver100) strings.masterVolumeOver100Badge(masterPct) else null,
          palette = palette,
          onDoubleTapReset = {
            onMasterVolumeChange(PegelSettings.MASTER_VOLUME_DEFAULT_PERCENT)
          },
          onValueChange = { raw ->
            val snapped = if (abs(raw - 100f) <= 2f) {
              PegelSettings.MASTER_VOLUME_DEFAULT_PERCENT
            } else {
              raw.roundToInt().coerceIn(
                PegelSettings.MASTER_VOLUME_MIN_PERCENT,
                PegelSettings.MASTER_VOLUME_MAX_PERCENT,
              )
            }
            onMasterVolumeChange(snapped)
          },
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
          knobTag = "sonva_knob_master_volume",
        )
      }
    }

    val reverbOn = state.reverb != ReverbRoom.NONE
    val effectiveRoom = if (reverbOn) state.reverb else lastSelectedRoom

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(18.dp))
        .padding(vertical = 10.dp)
        .testTag("sonva_reverb_card"),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = strings.reverbTitle,
            color = palette.textOnSteelTop,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.6.sp,
            maxLines = 1,
          )
          Spacer(modifier = Modifier.width(14.dp))
          Text(
            text = pegelStrings.reverbName(effectiveRoom),
            color = palette.textOnSteelTop,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("sonva_reverb_room_label"),
          )
        }

        SonvaMetalSwitch(
          checked = reverbOn,
          palette = palette,
          contentDescriptionText = strings.reverbTitle,
          onCheckedChange = { checked ->
            onSelectReverb(if (checked) lastSelectedRoom else ReverbRoom.NONE)
          },
          modifier = Modifier.testTag("sonva_reverb_switch"),
        )
      }

      if (!soundUi.reverbAvailable) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = pegelStrings.reverbGlobalHint,
          color = palette.warningAccent,
          fontSize = 11.sp,
          modifier = Modifier
            .padding(horizontal = 14.dp)
            .testTag("sonva_reverb_unavailable_hint"),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))
      // Engraved horizontal seam divider (Image 2)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(palette.borderLowlight.copy(alpha = 0.7f)),
      )
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(palette.borderHighlight.copy(alpha = 0.35f)),
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SONVA_REVERB_ROOMS.forEachIndexed { idx, room ->
          val number = idx + 1
          val isSelected = reverbOn && state.reverb == room
          val isRemembered = !reverbOn && lastSelectedRoom == room
          Box(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .shadow(
                elevation = if (isSelected) 8.dp else 3.dp,
                shape = RoundedCornerShape(9.dp),
                ambientColor = if (isSelected) palette.accentIce else Color.Black,
                spotColor = if (isSelected) palette.accentIce else Color.Black,
              )
              .clip(RoundedCornerShape(9.dp))
              .background(
                if (isSelected) {
                  Brush.radialGradient(
                    colors = listOf(palette.accentIce.copy(alpha = 0.72f), palette.metalMid, palette.panelDark),
                  )
                } else {
                  Brush.verticalGradient(listOf(palette.metalMid, palette.panelDark, palette.slotTrackDark))
                },
              )
              .border(
                width = if (isSelected) 1.2.dp else 1.dp,
                color = when {
                  isSelected -> palette.accentIce
                  isRemembered -> palette.borderHighlight.copy(alpha = 0.55f)
                  else -> palette.borderLowlight
                },
                shape = RoundedCornerShape(9.dp),
              )
              .semantics {
                contentDescription = "${strings.reverbTitle} $number: ${pegelStrings.reverbName(room)}"
                selected = isSelected
              }
              .clickable(role = Role.Button) {
                lastSelectedRoom = room
                onSelectReverb(room)
              }
              .testTag("sonva_reverb_btn_$number"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = number.toString(),
              color = if (isSelected) Color.White else palette.textPrimary.copy(alpha = 0.85f),
              fontSize = 15.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              style = TextStyle(fontFeatureSettings = "tnum"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SonvaKnobSubCard(
  title: String,
  value: Float,
  minValue: Float,
  maxValue: Float,
  valueLabel: String,
  knobSize: Dp,
  palette: SonvaAudioPalette,
  onValueChange: (Float) -> Unit,
  onDoubleTapReset: () -> Unit,
  knobTag: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  valueColor: Color = palette.textOnSteelBottom,
  indicatorColor: Color = palette.accentIce,
  arcEndColor: Color = palette.accent,
  badgeText: String? = null,
) {
  Column(
    modifier = modifier
      .sonvaBevelCard(palette = palette, shape = RoundedCornerShape(14.dp), elevation = 4.dp)
      .padding(horizontal = 6.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = title,
      color = palette.textOnSteelTop,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(6.dp))
    SonvaRotaryKnob(
      value = value,
      minValue = minValue,
      maxValue = maxValue,
      palette = palette,
      contentDescriptionText = title,
      valueStateText = valueLabel,
      knobSize = knobSize,
      enabled = enabled,
      indicatorColor = indicatorColor,
      arcEndColor = arcEndColor,
      onDoubleTapReset = onDoubleTapReset,
      onValueChange = onValueChange,
      modifier = Modifier.testTag(knobTag),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = valueLabel,
      color = if (enabled) valueColor else palette.textSecondary,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      style = TextStyle(fontFeatureSettings = "tnum"),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.testTag("${knobTag}_label"),
    )
    if (badgeText != null) {
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = badgeText,
        color = palette.warningAccent,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag("${knobTag}_warning"),
      )
    }
  }
}
