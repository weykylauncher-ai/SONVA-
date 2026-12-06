package com.example.ui.sonva

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalSonvaGlass

@Immutable
data class SonvaAudioPalette(
  val isLight: Boolean,
  val screenBackground: Color,
  val metalLight: Color,
  val metalMid: Color,
  val metalDark: Color,
  val panelDark: Color,
  val slotTrackDark: Color,
  val accent: Color,
  val accentGlow: Color,
  val warningAccent: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val borderHighlight: Color,
  val borderLowlight: Color,
  val knobCapHighlight: Color,
) {
  val brushedMetalHorizontal: Brush
    get() = Brush.horizontalGradient(
      colors = listOf(metalDark, metalMid, metalLight, metalMid, metalDark),
    )

  val brushedMetalVertical: Brush
    get() = Brush.verticalGradient(
      colors = listOf(metalLight.copy(alpha = if (isLight) 0.92f else 0.65f), metalMid, metalDark),
    )

  val brushedMetalDiagonal: Brush
    get() = Brush.linearGradient(
      colors = listOf(metalLight.copy(alpha = if (isLight) 0.95f else 0.55f), metalMid, metalDark),
    )

  val onAccent: Color
    get() = if (accent.luminance() > 0.55f) Color(0xFF0A141D) else Color.White
}

@Composable
fun rememberSonvaAudioPalette(): SonvaAudioPalette {
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  return remember(glass.isLight, accent) {
    val accentGlow = lerp(accent, Color.Black, 0.28f)
    val warning = Color(0xFFFFA726)
    if (glass.isLight) {
      SonvaAudioPalette(
        isLight = true,
        screenBackground = Color(0xFFE5EAF1),
        metalLight = Color(0xFFF6F9FC),
        metalMid = Color(0xFFD5DEE8),
        metalDark = Color(0xFFB8C3D0),
        panelDark = Color(0xFFDDE4ED),
        slotTrackDark = Color(0xFF98A4B5),
        accent = accent,
        accentGlow = accentGlow,
        warningAccent = Color(0xFFE65100),
        textPrimary = Color(0xFF121923),
        textSecondary = Color(0xFF475569),
        borderHighlight = Color(0xFFFFFFFF),
        borderLowlight = Color(0xFF9AA6B6),
        knobCapHighlight = Color(0xFFFFFFFF),
      )
    } else {
      SonvaAudioPalette(
        isLight = false,
        screenBackground = Color(0xFF14181D),
        metalLight = Color(0xFF5D6772),
        metalMid = Color(0xFF3A414A),
        metalDark = Color(0xFF23282F),
        panelDark = Color(0xFF1B2026),
        slotTrackDark = Color(0xFF0E1115),
        accent = accent,
        accentGlow = accentGlow,
        warningAccent = warning,
        textPrimary = Color(0xFFEAF0F6),
        textSecondary = Color(0xFF9AA5B1),
        borderHighlight = Color(0xFF7B8794),
        borderLowlight = Color(0xFF101317),
        knobCapHighlight = Color(0xFF8C97A4),
      )
    }
  }
}

fun Modifier.sonvaBevelCard(
  palette: SonvaAudioPalette,
  shape: Shape = RoundedCornerShape(16.dp),
  brush: Brush = palette.brushedMetalDiagonal,
  elevation: Dp = 6.dp,
): Modifier = this
  .shadow(elevation = elevation, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
  .clip(shape)
  .background(brush)
  .border(
    border = BorderStroke(
      width = 1.dp,
      brush = Brush.verticalGradient(
        listOf(palette.borderHighlight.copy(alpha = 0.72f), palette.borderLowlight),
      ),
    ),
    shape = shape,
  )
