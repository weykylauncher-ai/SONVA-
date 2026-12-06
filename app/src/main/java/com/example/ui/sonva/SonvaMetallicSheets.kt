package com.example.ui.sonva

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playback.pegel.Preset
import com.example.playback.pegel.presetGroup
import com.example.ui.pegel.LocalPegelStrings
import com.example.ui.pegel.PegelMetallicStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonvaMetallicPresetSheet(
  presets: List<Preset>,
  selectedId: String?,
  palette: SonvaAudioPalette,
  onSelect: (String) -> Unit,
  onDelete: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val strings = LocalPegelStrings.current
  val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
  val groupLabelColor = lerp(palette.accent, Color(0xFF0E1822), 0.42f)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    shape = sheetShape,
    containerColor = Color.Transparent,
    scrimColor = Color.Black.copy(alpha = 0.56f),
    dragHandle = null,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 580.dp)
        .shadow(20.dp, sheetShape)
        .clip(sheetShape)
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
          shape = sheetShape,
        )
        .navigationBarsPadding()
        .testTag("sonva_metallic_preset_sheet"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 12.dp, bottom = 14.dp, start = 20.dp, end = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Machined recessed drag handle pill
        Box(
          modifier = Modifier
            .width(44.dp)
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(
              Brush.verticalGradient(
                listOf(Color(0xFF424B54), Color(0xFF7B8692)),
              ),
            )
            .border(0.6.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50)),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Start,
        ) {
          Text(
            text = strings.presetsTitle,
            color = palette.drawerText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      SonvaMetallicEngravedDivider()

      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
      ) {
        presets.groupBy { presetGroup(it) }.toSortedMap().forEach { (group, inGroup) ->
          item(key = "group:$group") {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF28323C).copy(alpha = 0.10f))
                .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
              Text(
                text = strings.presetGroupName(group),
                color = groupLabelColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            SonvaMetallicEngravedDivider()
          }

          items(inGroup, key = { it.id }) { preset ->
            val label = strings.presetName(preset)
            val isSelected = preset.id == selectedId
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .background(
                  if (isSelected) {
                    Brush.horizontalGradient(
                      listOf(
                        palette.accentIce.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.44f),
                        palette.accentIce.copy(alpha = 0.22f),
                      ),
                    )
                  } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                  },
                )
                .then(
                  if (isSelected) {
                    Modifier.border(BorderStroke(1.dp, Color.White.copy(alpha = 0.72f)))
                  } else {
                    Modifier
                  },
                )
                .semantics { selected = isSelected }
                .clickable(role = Role.Button) { onSelect(preset.id) }
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .testTag("pegel_preset_item_${preset.id}"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(30.dp)
                  .shadow(2.dp, CircleShape)
                  .clip(CircleShape)
                  .background(
                    if (isSelected) {
                      Brush.radialGradient(
                        listOf(Color.White, palette.accentIce, palette.accent),
                      )
                    } else {
                      Brush.radialGradient(
                        listOf(Color(0xFFF6F9FC), Color(0xFFB7C2CD), Color(0xFF7D8894)),
                      )
                    },
                  )
                  .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (isSelected) Icons.Rounded.Check else Icons.Rounded.GraphicEq,
                  contentDescription = null,
                  tint = if (isSelected) Color(0xFF0C141C) else Color(0xFF3E4852),
                  modifier = Modifier.size(16.dp),
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Text(
                text = label,
                color = palette.drawerText,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )

              if (!preset.builtIn) {
                IconButton(
                  onClick = { onDelete(preset.id) },
                  modifier = Modifier.testTag("pegel_delete_preset_${preset.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.presetsDelete(label),
                    tint = Color(0xFF2B343E),
                  )
                }
              }
            }

            SonvaMetallicEngravedDivider()
          }
        }
      }
    }
  }
}

@Composable
internal fun SonvaMetallicEngravedDivider() {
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

internal fun Modifier.sonvaBrushedSilverSurface(palette: SonvaAudioPalette): Modifier = this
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

internal fun sonvaMetallicSubPanelStyle(palette: SonvaAudioPalette): PegelMetallicStyle =
  PegelMetallicStyle(
    cardTop = lerp(palette.drawerTop, Color.White, 0.36f),
    cardMid = lerp(palette.drawerMid, palette.drawerTop, 0.48f),
    cardBottom = lerp(palette.drawerBottom, palette.drawerMid, 0.52f),
    highlight = Color.White.copy(alpha = 0.92f),
    lowlight = Color(0xFF535D67),
  )

internal fun sonvaMetallicSubPanelColorScheme(palette: SonvaAudioPalette): ColorScheme {
  val deepAccent = lerp(palette.accent, Color(0xFF0B2239), 0.34f)
  return lightColorScheme(
    primary = deepAccent,
    onPrimary = Color.White,
    primaryContainer = lerp(palette.accentIce, Color.White, 0.25f),
    onPrimaryContainer = Color(0xFF0A1724),
    inversePrimary = palette.accentIce,
    secondary = Color(0xFF3E4A56),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E3ED),
    onSecondaryContainer = palette.drawerText,
    tertiary = Color(0xFF8A4F00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE0B2),
    onTertiaryContainer = Color(0xFF3A2000),
    background = Color.Transparent,
    onBackground = palette.drawerText,
    surface = Color(0xFFD5DDE5),
    onSurface = palette.drawerText,
    surfaceVariant = Color(0xFFC0CAD4),
    onSurfaceVariant = Color(0xFF313B46),
    surfaceContainerLowest = Color(0xFFF0F4F8),
    surfaceContainerLow = Color(0xFFE0E7EE),
    surfaceContainer = Color(0xFFD3DCE5),
    surfaceContainerHigh = Color(0xFFC4CED8),
    surfaceContainerHighest = Color(0xFF98A4B1),
    outline = Color(0xFF49535E),
    outlineVariant = Color(0xFF5D6772).copy(alpha = 0.42f),
    inverseSurface = Color(0xFF20272F),
    inverseOnSurface = Color(0xFFEDF2F7),
  )
}
