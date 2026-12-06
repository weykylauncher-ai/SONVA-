# SONVA --- Source Files

This document contains the complete contents of the supplied source
files. Kotlin source is preserved inside fenced code blocks; README
content is included as Markdown.

## README.md

# SONVA Audio UI (Kotlin / Jetpack Compose)

واجهة تفاعلية قابلة للتخصيص بالكامل بدون أي منطق تشغيل صوتي، مصممة بـ
Jetpack Compose.

## الملفات المضمنة

-   `SonvaTheme.kt`: الألوان المعدنية الداكنة واللمسات الزرقاء و
    `Modifier.sonvaBevelCard`.
-   `SonvaUiState.kt`: نموذج الحالة التفاعلية للواجهة (`SonvaUiState`)
    والتبويبات والقائمة الجانبية.
-   `SonvaComponents.kt`: الشريط العلوي، التبويبات، المفاتيح، الطيف
    الترددي، أشرطة الإيكولايزر، المقابض الدوارة، والقائمة المنزلقة.
-   `SonvaScreens.kt`: محتوى تبويب `Equalizer` وتبويب `Knobs` وشريط
    المسار السفلي.
-   `SonvaAudioUi.kt`: المكون الجاهز للدمج مباشرة في أي تطبيق.

## SonvaUiState.kt

``` kotlin
package com.example.sonva.ui

import androidx.compose.runtime.Immutable

enum class SonvaTab { EQUALIZER, KNOBS }

enum class TopFilterTab(val label: String) {
    TOP("Top"),
    MODE_1("Mode"),
    MODE_2("Mode"),
    SKILLE("Skille")
}

enum class DrawerItem(val title: String) {
    PROFILES("Profiles"),
    PEGEL_AUDIO_SETTINGS("Pegel Audio Settings"),
    BACKUP_RESTORE("Backup & Restore"),
    APPLICATION_SETTINGS("Application Settings"),
    HELP_ABOUT("Help & About")
}

@Immutable
data class SonvaUiState(
    val isDrawerOpen: Boolean = false,
    val selectedDrawerItem: DrawerItem = DrawerItem.PEGEL_AUDIO_SETTINGS,
    val activeTab: SonvaTab = SonvaTab.EQUALIZER,
    val activeTopFilter: TopFilterTab = TopFilterTab.TOP,
    val frequencies: List<String> = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "16k"),
    val bandGains: List<Float> = listOf(1f, 2f, 3f, 2f, 1f, 0f, -1f, 1f, -2f),
    val equalizerEnabled: Boolean = true,
    val selectedBottomSlot: Int = 2,
    val bassBoostPercent: Float = 30f,
    val loudnessPercent: Float = 15f,
    val virtualizerPercent: Float = 45f,
    val balanceCenterToRight: Float = 0f,
    val masterVolumePercent: Float = 70f,
    val reverbEnabled: Boolean = true,
    val reverbPresetName: String = "MEDIUM_ROOM",
    val selectedReverbNumber: Int = 2,
    val trackTitle: String = "Song Dan't Reves You",
    val trackSubtitle: String = "Song, Genva",
    val isPlayingUiState: Boolean = false
)
```

## SonvaTheme.kt

``` kotlin
package com.example.sonva.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class SonvaThemeColors(
    val backgroundDark: Color = Color(0xFF14181D),
    val metalLight: Color = Color(0xFF5D6772),
    val metalMid: Color = Color(0xFF3A414A),
    val metalDark: Color = Color(0xFF23282F),
    val panelDark: Color = Color(0xFF1B2026),
    val slotTrackDark: Color = Color(0xFF0E1115),
    val accentCyan: Color = Color(0xFF67D8FF),
    val accentCyanGlow: Color = Color(0xFF2FA4D8),
    val textPrimary: Color = Color(0xFFEAF0F6),
    val textSecondary: Color = Color(0xFF9AA5B1),
    val borderHighlight: Color = Color(0xFF7B8794),
    val borderLowlight: Color = Color(0xFF101317)
) {
    val brushedMetalHorizontal: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(metalDark, metalMid, metalLight, metalMid, metalDark)
        )

    val brushedMetalVertical: Brush
        get() = Brush.verticalGradient(
            colors = listOf(metalLight.copy(alpha = 0.65f), metalMid, metalDark)
        )

    val brushedMetalDiagonal: Brush
        get() = Brush.linearGradient(
            colors = listOf(metalLight.copy(alpha = 0.55f), metalMid, metalDark)
        )
}

fun Modifier.sonvaBevelCard(
    colors: SonvaThemeColors,
    shape: Shape = RoundedCornerShape(16.dp),
    brush: Brush = colors.brushedMetalDiagonal,
    elevation: Dp = 6.dp
): Modifier = this
    .shadow(elevation = elevation, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
    .clip(shape)
    .background(brush)
    .border(
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(colors.borderHighlight.copy(alpha = 0.7f), colors.borderLowlight)
            )
        ),
        shape = shape
    )
```

## SonvaScreens.kt

``` kotlin
package com.example.sonva.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun EqualizerTabContent(
    state: SonvaUiState,
    colors: SonvaThemeColors,
    onToggleEqualizer: (Boolean) -> Unit,
    onBandChange: (index: Int, value: Float) -> Unit,
    onSelectBottomSlot: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .sonvaBevelCard(colors = colors, shape = RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Equalizer",
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            SonvaMetalSwitch(
                checked = state.equalizerEnabled,
                colors = colors,
                onCheckedChange = onToggleEqualizer
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .height(175.dp)
                    .padding(end = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text("+12", color = colors.textSecondary, fontSize = 11.sp)
                Text("0", color = colors.textSecondary, fontSize = 11.sp)
                Text("-12", color = colors.textSecondary, fontSize = 11.sp)
            }

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.frequencies.forEachIndexed { index, freq ->
                    val gain = state.bandGains.getOrElse(index) { 0f }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        VerticalFaderSlider(
                            value = gain,
                            enabled = state.equalizerEnabled,
                            colors = colors,
                            onValueChange = { newVal -> onBandChange(index, newVal) }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = freq,
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (slot in 0..6) {
                val isSelected = slot == state.selectedBottomSlot
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) Brush.verticalGradient(
                                listOf(colors.accentCyan.copy(alpha = 0.85f), colors.metalLight)
                            ) else Brush.verticalGradient(
                                listOf(colors.panelDark, colors.slotTrackDark)
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) colors.accentCyan else colors.borderLowlight,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectBottomSlot(slot) },
                    contentAlignment = Alignment.Center
                ) {
                    if (slot == 4) {
                        Icon(
                            imageVector = Icons.Filled.Equalizer,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(3.dp)
                                .background(
                                    if (isSelected) Color.White else colors.textSecondary.copy(alpha = 0.6f),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KnobsTabContent(
    state: SonvaUiState,
    colors: SonvaThemeColors,
    onBassBoostChange: (Float) -> Unit,
    onLoudnessChange: (Float) -> Unit,
    onVirtualizerChange: (Float) -> Unit,
    onBalanceChange: (Float) -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onToggleReverb: (Boolean) -> Unit,
    onSelectReverbNumber: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sonvaBevelCard(colors = colors, shape = RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KnobSubCard(
                    title = "Bass Boost",
                    valueText = "${state.bassBoostPercent.roundToInt()}%",
                    value = state.bassBoostPercent,
                    minValue = 0f,
                    maxValue = 100f,
                    colors = colors,
                    onValueChange = onBassBoostChange,
                    modifier = Modifier.weight(1f)
                )
                KnobSubCard(
                    title = "Loudness",
                    valueText = "${state.loudnessPercent.roundToInt()}%",
                    value = state.loudnessPercent,
                    minValue = 0f,
                    maxValue = 100f,
                    colors = colors,
                    onValueChange = onLoudnessChange,
                    modifier = Modifier.weight(1f)
                )
                KnobSubCard(
                    title = "Virtualizer",
                    valueText = "${state.virtualizerPercent.roundToInt()}%",
                    value = state.virtualizerPercent,
                    minValue = 0f,
                    maxValue = 100f,
                    colors = colors,
                    onValueChange = onVirtualizerChange,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.brushedMetalDiagonal)
                        .border(1.dp, colors.borderLowlight, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Balance",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SonvaRotaryKnob(
                        value = state.balanceCenterToRight,
                        minValue = -1f,
                        maxValue = 1f,
                        colors = colors,
                        onValueChange = onBalanceChange,
                        knobSize = 92.dp,
                        startAngleDeg = -135f,
                        sweepAngleDeg = 90f
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("L/R", color = colors.textSecondary, fontSize = 12.sp)
                        Text("L/R", color = colors.textSecondary, fontSize = 12.sp)
                    }
                    val balanceLabel = when {
                        state.balanceCenterToRight < -0.15f -> "LEFT ${(state.balanceCenterToRight * -100).roundToInt()}%"
                        state.balanceCenterToRight > 0.15f -> "RIGHT ${(state.balanceCenterToRight * 100).roundToInt()}%"
                        else -> "CENTER"
                    }
                    Text(
                        text = balanceLabel,
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.brushedMetalDiagonal)
                        .border(1.dp, colors.borderLowlight, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Master Volume",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SonvaRotaryKnob(
                        value = state.masterVolumePercent,
                        minValue = 0f,
                        maxValue = 100f,
                        colors = colors,
                        onValueChange = onMasterVolumeChange,
                        knobSize = 92.dp
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                    Text(
                        text = "${state.masterVolumePercent.roundToInt()}%",
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .sonvaBevelCard(colors = colors, shape = RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "REVERB",
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = state.reverbPresetName,
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SonvaMetalSwitch(
                    checked = state.reverbEnabled,
                    colors = colors,
                    onCheckedChange = onToggleReverb
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (num in 1..6) {
                    val selected = num == state.selectedReverbNumber
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (selected) colors.brushedMetalDiagonal
                                else Brush.verticalGradient(listOf(colors.panelDark, colors.slotTrackDark))
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) colors.accentCyan.copy(alpha = 0.65f) else colors.borderLowlight,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectReverbNumber(num) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = num.toString(),
                            color = if (selected) colors.textPrimary else colors.textSecondary,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnobSubCard(
    title: String,
    valueText: String,
    value: Float,
    minValue: Float,
    maxValue: Float,
    colors: SonvaThemeColors,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.brushedMetalDiagonal)
            .border(1.dp, colors.borderLowlight, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        SonvaRotaryKnob(
            value = value,
            minValue = minValue,
            maxValue = maxValue,
            colors = colors,
            onValueChange = onValueChange,
            knobSize = 66.dp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = valueText,
            color = colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun SonvaBottomTrackBar(
    title: String,
    subtitle: String,
    isPlaying: Boolean,
    colors: SonvaThemeColors,
    onPrevClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .sonvaBevelCard(colors = colors, shape = RoundedCornerShape(16.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(colors.metalDark, colors.slotTrackDark)))
                .border(1.dp, colors.borderLowlight, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.MusicNote,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = colors.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.SkipPrevious,
                contentDescription = "Previous",
                tint = colors.textPrimary,
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onPrevClick)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.brushedMetalDiagonal)
                    .border(BorderStroke(1.dp, colors.borderLowlight), RoundedCornerShape(10.dp))
                    .clickable(onClick = onPlayPauseClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Icon(
                imageVector = Icons.Filled.SkipNext,
                contentDescription = "Next",
                tint = colors.textPrimary,
                modifier = Modifier
                    .size(26.dp)
                    .clickable(onClick = onNextClick)
            )
        }
    }
}
```

## SonvaComponents.kt

``` kotlin
package com.example.sonva.ui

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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2

@Composable
fun SonvaTopBar(
    colors: SonvaThemeColors,
    onLogoClick: () -> Unit,
    onSettingsIconClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.brushedMetalHorizontal)
            .border(BorderStroke(1.dp, colors.borderLowlight))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onLogoClick)
                .padding(vertical = 2.dp, horizontal = 4.dp)
        ) {
            SonvaLogoBadge(colors = colors, size = 34.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "SONVA",
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onSettingsIconClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = "Menu",
                tint = colors.textPrimary.copy(alpha = 0.9f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun SonvaLogoBadge(
    colors: SonvaThemeColors,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(colors.metalLight, colors.metalMid, colors.metalDark)
                )
            )
            .border(1.5.dp, colors.borderHighlight.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "S",
            color = colors.textPrimary,
            fontSize = (size.value * 0.52f).sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun SonvaMainTabs(
    activeTab: SonvaTab,
    colors: SonvaThemeColors,
    onTabSelected: (SonvaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.backgroundDark)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SonvaTab.entries.forEach { tab ->
            val selected = tab == activeTab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) colors.brushedMetalDiagonal
                        else Brush.verticalGradient(listOf(colors.panelDark, colors.slotTrackDark))
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) colors.accentCyan.copy(alpha = 0.55f) else colors.borderLowlight,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onTabSelected(tab) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (tab == SonvaTab.EQUALIZER) "Equalizer" else "Knobs",
                    color = if (selected) colors.textPrimary else colors.textSecondary,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(0.75f)
                            .height(2.5.dp)
                            .background(colors.accentCyan, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun SonvaMetalSwitch(
    checked: Boolean,
    colors: SonvaThemeColors,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackWidth = 64.dp
    val trackHeight = 30.dp
    val thumbSize = 24.dp

    Box(
        modifier = modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(RoundedCornerShape(50))
            .background(
                if (checked) Brush.horizontalGradient(listOf(colors.metalMid, colors.metalLight.copy(alpha = 0.6f)))
                else Brush.horizontalGradient(listOf(colors.slotTrackDark, colors.panelDark))
            )
            .border(1.dp, colors.borderLowlight, RoundedCornerShape(50))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (checked) {
            Text(
                text = "ON",
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 7.dp)
            )
        } else {
            Text(
                text = "OFF",
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 7.dp)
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
                        listOf(Color.White.copy(alpha = 0.9f), colors.metalLight, colors.metalDark)
                    )
                )
                .border(0.5.dp, colors.borderHighlight, CircleShape)
        )
    }
}

@Composable
fun SonvaSpectrumCard(
    activeFilter: TopFilterTab,
    bandGains: List<Float>,
    colors: SonvaThemeColors,
    onFilterSelected: (TopFilterTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val barHeights = remember(activeFilter, bandGains) {
        val base = listOf(
            0.22f, 0.35f, 0.85f, 0.45f, 0.68f, 0.38f, 0.55f, 0.30f, 0.62f, 0.48f,
            0.74f, 0.42f, 0.58f, 0.36f, 0.65f, 0.40f, 0.50f, 0.33f, 0.78f, 0.46f,
            0.35f, 0.52f, 0.28f, 0.20f
        )
        val filterOffset = when (activeFilter) {
            TopFilterTab.TOP -> 0f
            TopFilterTab.MODE_1 -> 0.12f
            TopFilterTab.MODE_2 -> -0.08f
            TopFilterTab.SKILLE -> 0.18f
        }
        base.mapIndexed { idx, h ->
            val gainBoost = (bandGains.getOrElse(idx % bandGains.size) { 0f } / 12f) * 0.22f
            (h + filterOffset + gainBoost).coerceIn(0.12f, 0.96f)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .sonvaBevelCard(colors = colors, shape = RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopFilterTab.entries.forEachIndexed { index, filter ->
                val selected = filter == activeFilter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) Brush.verticalGradient(listOf(colors.accentCyan.copy(alpha = 0.85f), colors.accentCyanGlow))
                            else Brush.verticalGradient(listOf(colors.panelDark.copy(alpha = 0.7f), colors.slotTrackDark.copy(alpha = 0.7f)))
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) colors.accentCyan else colors.borderLowlight,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onFilterSelected(filter) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = filter.label,
                        color = if (selected) Color(0xFF0A1620) else colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index < TopFilterTab.entries.lastIndex) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(1.dp)
                            .height(18.dp)
                            .background(colors.textSecondary.copy(alpha = 0.25f))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 4.dp)
        ) {
            val count = barHeights.size
            val gap = 4.dp.toPx()
            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(3.dp.toPx())
            val baselineY = size.height - 6.dp.toPx()

            barHeights.forEachIndexed { i, factor ->
                val x = i * (barWidth + gap)
                val barH = factor * (baselineY - 4.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.textPrimary.copy(alpha = 0.95f),
                            colors.metalLight.copy(alpha = 0.7f)
                        ),
                        startY = baselineY - barH,
                        endY = baselineY
                    ),
                    topLeft = Offset(x, baselineY - barH),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }

            drawLine(
                color = colors.borderHighlight.copy(alpha = 0.35f),
                start = Offset(0f, baselineY + 3.dp.toPx()),
                end = Offset(size.width, baselineY + 3.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

@Composable
fun VerticalFaderSlider(
    value: Float,
    minValue: Float = -12f,
    maxValue: Float = 12f,
    enabled: Boolean,
    colors: SonvaThemeColors,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var trackHeightPx by remember { mutableFloatStateOf(1f) }
    val normalized = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)

    fun updateFromOffsetY(y: Float) {
        if (!enabled || trackHeightPx <= 1f) return
        val clampedY = y.coerceIn(0f, trackHeightPx)
        val newNorm = 1f - (clampedY / trackHeightPx)
        val raw = minValue + newNorm * (maxValue - minValue)
        onValueChange(raw.coerceIn(minValue, maxValue))
    }

    Box(
        modifier = modifier
            .width(30.dp)
            .height(175.dp)
            .pointerInput(enabled) {
                detectTapGestures { offset -> updateFromOffsetY(offset.y) }
            }
            .pointerInput(enabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    updateFromOffsetY(change.position.y)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            trackHeightPx = size.height - 24.dp.toPx()
            val topPad = 12.dp.toPx()
            val trackW = 5.dp.toPx()
            val centerX = size.width / 2f
            val thumbY = topPad + (1f - normalized) * trackHeightPx

            drawRoundRect(
                color = colors.slotTrackDark,
                topLeft = Offset(centerX - trackW / 2f, topPad),
                size = Size(trackW, (thumbY - topPad).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
            )

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(colors.accentCyan, colors.accentCyanGlow)
                ),
                topLeft = Offset(centerX - trackW / 2f, thumbY),
                size = Size(trackW, (topPad + trackHeightPx - thumbY).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
            )

            val capW = 24.dp.toPx()
            val capH = 22.dp.toPx()
            val capTop = thumbY - capH / 2f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(colors.metalLight, Color(0xFF8C97A4), colors.metalDark)
                ),
                topLeft = Offset(centerX - capW / 2f, capTop),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = colors.borderHighlight.copy(alpha = 0.8f),
                topLeft = Offset(centerX - capW / 2f, capTop),
                size = Size(capW, capH),
                style = Stroke(width = 1.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            for (r in -1..1) {
                val lineY = thumbY + r * 5.dp.toPx()
                drawLine(
                    color = colors.slotTrackDark.copy(alpha = 0.7f),
                    start = Offset(centerX - 7.dp.toPx(), lineY),
                    end = Offset(centerX + 7.dp.toPx(), lineY),
                    strokeWidth = 1.5.dp.toPx()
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
    colors: SonvaThemeColors,
    onValueChange: (Float) -> Unit,
    knobSize: Dp = 74.dp,
    startAngleDeg: Float = 135f,
    sweepAngleDeg: Float = 270f,
    modifier: Modifier = Modifier
) {
    val fraction = ((value - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
    val currentAngle = startAngleDeg + fraction * sweepAngleDeg

    Box(
        modifier = modifier
            .size(knobSize + 14.dp)
            .pointerInput(minValue, maxValue) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = (dragAmount.x - dragAmount.y) / 140f
                    val next = (fraction + delta).coerceIn(0f, 1f)
                    onValueChange(minValue + next * (maxValue - minValue))
                }
            }
            .pointerInput(minValue, maxValue) {
                detectTapGestures { offset ->
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val dx = offset.x - center.x
                    val dy = offset.y - center.y
                    var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                    if (deg < 0f) deg += 360f
                    val diff = ((deg - startAngleDeg + 360f) % 360f)
                    if (diff <= sweepAngleDeg) {
                        val f = (diff / sweepAngleDeg).coerceIn(0f, 1f)
                        onValueChange(minValue + f * (maxValue - minValue))
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arcStroke = 4.dp.toPx()
            val arcInset = 4.dp.toPx()
            val arcSize = Size(size.width - arcInset * 2, size.height - arcInset * 2)

            drawArc(
                color = colors.slotTrackDark,
                startAngle = startAngleDeg,
                sweepAngle = sweepAngleDeg,
                useCenter = false,
                topLeft = Offset(arcInset, arcInset),
                size = arcSize,
                style = Stroke(width = arcStroke, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(colors.accentCyanGlow, colors.accentCyan)
                ),
                startAngle = startAngleDeg,
                sweepAngle = sweepAngleDeg * fraction,
                useCenter = false,
                topLeft = Offset(arcInset, arcInset),
                size = arcSize,
                style = Stroke(width = arcStroke, cap = StrokeCap.Round)
            )

            val radius = knobSize.toPx() / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.metalLight.copy(alpha = 0.9f),
                        colors.metalMid,
                        colors.metalDark
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            drawCircle(
                color = colors.borderHighlight.copy(alpha = 0.65f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )

            rotate(degrees = currentAngle, pivot = center) {
                drawLine(
                    color = colors.accentCyan,
                    start = Offset(center.x + radius * 0.35f, center.y),
                    end = Offset(center.x + radius * 0.85f, center.y),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun SonvaSlideDrawerOverlay(
    isOpen: Boolean,
    selectedItem: DrawerItem,
    colors: SonvaThemeColors,
    onDismiss: () -> Unit,
    onItemSelected: (DrawerItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (isOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onDismiss)
            )
        }

        AnimatedVisibility(
            visible = isOpen,
            enter = slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .fillMaxWidth(0.76f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(16.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.metalLight.copy(alpha = 0.85f),
                                colors.metalMid,
                                colors.metalDark
                            )
                        )
                    )
                    .border(BorderStroke(1.dp, colors.borderHighlight.copy(alpha = 0.5f)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 34.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SonvaLogoBadge(colors = colors, size = 54.dp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "SONVA",
                        color = colors.textPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )
                }

                DrawerItem.entries.forEach { item ->
                    val isSelected = item == selectedItem
                    val icon: ImageVector = when (item) {
                        DrawerItem.PROFILES -> Icons.Outlined.AccountCircle
                        DrawerItem.PEGEL_AUDIO_SETTINGS -> Icons.Outlined.Tune
                        DrawerItem.BACKUP_RESTORE -> Icons.Outlined.Storage
                        DrawerItem.APPLICATION_SETTINGS -> Icons.Outlined.Settings
                        DrawerItem.HELP_ABOUT -> Icons.Outlined.Info
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .background(
                                if (isSelected) Brush.horizontalGradient(
                                    listOf(
                                        colors.accentCyan.copy(alpha = 0.25f),
                                        colors.metalLight.copy(alpha = 0.45f),
                                        colors.metalMid.copy(alpha = 0.3f)
                                    )
                                ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { onItemSelected(item) }
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = item.title,
                            tint = colors.textPrimary.copy(alpha = if (isSelected) 1f else 0.85f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = item.title,
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.borderLowlight.copy(alpha = 0.55f))
                    )
                }
            }
        }
    }
}
```

## SonvaAudioUi.kt

``` kotlin
package com.example.sonva.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SonvaAudioUi(
    modifier: Modifier = Modifier,
    colors: SonvaThemeColors = SonvaThemeColors(),
    initialState: SonvaUiState = SonvaUiState(),
    onStateChanged: (SonvaUiState) -> Unit = {}
) {
    var state by remember { mutableStateOf(initialState) }

    fun updateState(transform: (SonvaUiState) -> SonvaUiState) {
        val next = transform(state)
        state = next
        onStateChanged(next)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundDark)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SonvaTopBar(
                colors = colors,
                onLogoClick = { updateState { it.copy(isDrawerOpen = !it.isDrawerOpen) } },
                onSettingsIconClick = { updateState { it.copy(isDrawerOpen = !it.isDrawerOpen) } }
            )

            SonvaMainTabs(
                activeTab = state.activeTab,
                colors = colors,
                onTabSelected = { tab -> updateState { it.copy(activeTab = tab) } }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.activeTab == SonvaTab.EQUALIZER) {
                    SonvaSpectrumCard(
                        activeFilter = state.activeTopFilter,
                        bandGains = state.bandGains,
                        colors = colors,
                        onFilterSelected = { filter ->
                            updateState { it.copy(activeTopFilter = filter) }
                        }
                    )

                    EqualizerTabContent(
                        state = state,
                        colors = colors,
                        onToggleEqualizer = { enabled ->
                            updateState { it.copy(equalizerEnabled = enabled) }
                        },
                        onBandChange = { idx, newVal ->
                            updateState { current ->
                                val updated = current.bandGains.toMutableList().apply {
                                    if (idx in indices) this[idx] = newVal
                                }
                                current.copy(bandGains = updated)
                            }
                        },
                        onSelectBottomSlot = { slot ->
                            updateState { it.copy(selectedBottomSlot = slot) }
                        }
                    )
                } else {
                    KnobsTabContent(
                        state = state,
                        colors = colors,
                        onBassBoostChange = { v -> updateState { it.copy(bassBoostPercent = v) } },
                        onLoudnessChange = { v -> updateState { it.copy(loudnessPercent = v) } },
                        onVirtualizerChange = { v -> updateState { it.copy(virtualizerPercent = v) } },
                        onBalanceChange = { v -> updateState { it.copy(balanceCenterToRight = v) } },
                        onMasterVolumeChange = { v -> updateState { it.copy(masterVolumePercent = v) } },
                        onToggleReverb = { en -> updateState { it.copy(reverbEnabled = en) } },
                        onSelectReverbNumber = { num ->
                            val presets = mapOf(
                                1 to "SMALL_ROOM",
                                2 to "MEDIUM_ROOM",
                                3 to "LARGE_ROOM",
                                4 to "MEDIUM_HALL",
                                5 to "LARGE_HALL",
                                6 to "PLATE"
                            )
                            updateState {
                                it.copy(
                                    selectedReverbNumber = num,
                                    reverbPresetName = presets[num] ?: "MEDIUM_ROOM"
                                )
                            }
                        }
                    )
                }

                SonvaBottomTrackBar(
                    title = state.trackTitle,
                    subtitle = state.trackSubtitle,
                    isPlaying = state.isPlayingUiState,
                    colors = colors,
                    onPrevClick = {},
                    onPlayPauseClick = {
                        updateState { it.copy(isPlayingUiState = !it.isPlayingUiState) }
                    },
                    onNextClick = {}
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        SonvaSlideDrawerOverlay(
            isOpen = state.isDrawerOpen,
            selectedItem = state.selectedDrawerItem,
            colors = colors,
            onDismiss = { updateState { it.copy(isDrawerOpen = false) } },
            onItemSelected = { item ->
                updateState {
                    it.copy(
                        selectedDrawerItem = item,
                        isDrawerOpen = false
                    )
                }
            }
        )
    }
}
```
