package com.example.ui.sonva

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.VisualizerStyle

enum class SonvaMainTab {
  EQUALIZER,
  KNOBS,
}

enum class SonvaDrawerItem(val tagSuffix: String) {
  PROFILES("profiles"),
  PEGEL_AUDIO_SETTINGS("pegel_audio_settings"),
  BACKUP_RESTORE("backup_restore"),
  APPLICATION_SETTINGS("application_settings"),
  HELP_ABOUT("help_about"),
}

@Immutable
data class SonvaAudioStrings(
  val appBrandTitle: String,
  val backContentDescription: String,
  val menuContentDescription: String,
  val tabEqualizer: String,
  val tabKnobs: String,
  val drawerProfiles: String,
  val drawerPegelAudioSettings: String,
  val drawerBackupRestore: String,
  val drawerApplicationSettings: String,
  val drawerHelpAbout: String,
  val equalizerTitle: String,
  val switchOn: String,
  val switchOff: String,
  val vizMatrix: String,
  val vizBars: String,
  val vizWave: String,
  val vizRadial: String,
  val vizMirror: String,
  val vizGrantMic: String,
  val vizMicHint: String,
  val vizStandbyDspOff: String,
  val vizStandbyPaused: String,
  val presetFlatShort: String,
  val presetBassShort: String,
  val presetRockShort: String,
  val presetPopShort: String,
  val presetVocalShort: String,
  val presetsOpenAll: String,
  val saveCustomPreset: String,
  val resetEqualizer: String,
  val knobBassBoost: String,
  val knobLoudness: String,
  val knobVirtualizer: String,
  val knobBalance: String,
  val knobMasterVolume: String,
  val balanceLeftShort: String,
  val balanceRightShort: String,
  val balanceLeftPct: (Int) -> String,
  val balanceRightPct: (Int) -> String,
  val balanceCenter: String,
  val masterVolumeOver100Badge: (Int) -> String,
  val reverbTitle: String,
  val effectUnavailableShort: String,
  val helpAndAboutTitle: String,
) {
  fun drawerLabel(item: SonvaDrawerItem): String = when (item) {
    SonvaDrawerItem.PROFILES -> drawerProfiles
    SonvaDrawerItem.PEGEL_AUDIO_SETTINGS -> drawerPegelAudioSettings
    SonvaDrawerItem.BACKUP_RESTORE -> drawerBackupRestore
    SonvaDrawerItem.APPLICATION_SETTINGS -> drawerApplicationSettings
    SonvaDrawerItem.HELP_ABOUT -> drawerHelpAbout
  }

  fun vizStyleLabel(style: VisualizerStyle): String = when (style) {
    VisualizerStyle.LED_MATRIX -> vizMatrix
    VisualizerStyle.SPECTRUM_BARS -> vizBars
    VisualizerStyle.AUDIO_WAVE -> vizWave
    VisualizerStyle.RADIAL_PULSE -> vizRadial
    VisualizerStyle.MIRROR_SYMMETRY -> vizMirror
  }
}

val ArabicSonvaAudioStrings = SonvaAudioStrings(
  appBrandTitle = "SONVA",
  backContentDescription = "رجوع",
  menuContentDescription = "القائمة",
  tabEqualizer = "المعادل",
  tabKnobs = "المقابض",
  drawerProfiles = "البروفايلات",
  drawerPegelAudioSettings = "إعدادات صوت Pegel",
  drawerBackupRestore = "النسخ الاحتياطي والاستعادة",
  drawerApplicationSettings = "إعدادات التطبيق",
  drawerHelpAbout = "المساعدة وحول",
  equalizerTitle = "المعادل",
  switchOn = "ON",
  switchOff = "OFF",
  vizMatrix = "LED",
  vizBars = "أعمدة",
  vizWave = "موجة",
  vizRadial = "نبض",
  vizMirror = "مرآة",
  vizGrantMic = "منح الإذن",
  vizMicHint = "امنح إذن الميكروفون لعرض الطيف الحي.",
  vizStandbyDspOff = "محرك الصوت متوقف",
  vizStandbyPaused = "متوقف مؤقتاً",
  presetFlatShort = "Flat",
  presetBassShort = "جهير",
  presetRockShort = "روك",
  presetPopShort = "بوب",
  presetVocalShort = "صوت",
  presetsOpenAll = "الأنماط",
  saveCustomPreset = "حفظ النمط",
  resetEqualizer = "إعادة ضبط",
  knobBassBoost = "تضخيم الجهير",
  knobLoudness = "الجهارة",
  knobVirtualizer = "المحيطي",
  knobBalance = "التوازن",
  knobMasterVolume = "الصوت الرئيسي",
  balanceLeftShort = "يسار",
  balanceRightShort = "يمين",
  balanceLeftPct = { pct -> "يسار $pct%" },
  balanceRightPct = { pct -> "يمين $pct%" },
  balanceCenter = "متوازن",
  masterVolumeOver100Badge = { pct -> "+${pct - 100}% تعزيز" },
  reverbTitle = "الصدى",
  effectUnavailableShort = "غير متاح",
  helpAndAboutTitle = "المساعدة وحول التطبيق",
)

val EnglishSonvaAudioStrings = SonvaAudioStrings(
  appBrandTitle = "SONVA",
  backContentDescription = "Back",
  menuContentDescription = "Menu",
  tabEqualizer = "Equalizer",
  tabKnobs = "Knobs",
  drawerProfiles = "Profiles",
  drawerPegelAudioSettings = "Pegel Audio Settings",
  drawerBackupRestore = "Backup & Restore",
  drawerApplicationSettings = "Application Settings",
  drawerHelpAbout = "Help & About",
  equalizerTitle = "Equalizer",
  switchOn = "ON",
  switchOff = "OFF",
  vizMatrix = "LED",
  vizBars = "Bars",
  vizWave = "Wave",
  vizRadial = "Radial",
  vizMirror = "Mirror",
  vizGrantMic = "Grant Access",
  vizMicHint = "Grant mic access for real-time spectrum analysis.",
  vizStandbyDspOff = "Audio Engine OFF",
  vizStandbyPaused = "Paused",
  presetFlatShort = "Flat",
  presetBassShort = "Bass",
  presetRockShort = "Rock",
  presetPopShort = "Pop",
  presetVocalShort = "Vocal",
  presetsOpenAll = "Presets",
  saveCustomPreset = "Save Preset",
  resetEqualizer = "Reset",
  knobBassBoost = "Bass Boost",
  knobLoudness = "Loudness",
  knobVirtualizer = "Virtualizer",
  knobBalance = "Balance",
  knobMasterVolume = "Master Volume",
  balanceLeftShort = "L",
  balanceRightShort = "R",
  balanceLeftPct = { pct -> "LEFT $pct%" },
  balanceRightPct = { pct -> "RIGHT $pct%" },
  balanceCenter = "CENTER",
  masterVolumeOver100Badge = { pct -> "+${pct - 100}% Boost" },
  reverbTitle = "REVERB",
  effectUnavailableShort = "Unavailable",
  helpAndAboutTitle = "Help & About",
)

val FrenchSonvaAudioStrings = SonvaAudioStrings(
  appBrandTitle = "SONVA",
  backContentDescription = "Retour",
  menuContentDescription = "Menu",
  tabEqualizer = "Égaliseur",
  tabKnobs = "Potentiomètres",
  drawerProfiles = "Profils",
  drawerPegelAudioSettings = "Paramètres audio Pegel",
  drawerBackupRestore = "Sauvegarde et restauration",
  drawerApplicationSettings = "Paramètres de l’application",
  drawerHelpAbout = "Aide et à propos",
  equalizerTitle = "Égaliseur",
  switchOn = "ON",
  switchOff = "OFF",
  vizMatrix = "LED",
  vizBars = "Barres",
  vizWave = "Onde",
  vizRadial = "Radial",
  vizMirror = "Miroir",
  vizGrantMic = "Autoriser",
  vizMicHint = "Autorisez le micro pour l’analyse spectrale en direct.",
  vizStandbyDspOff = "Moteur audio coupé",
  vizStandbyPaused = "En pause",
  presetFlatShort = "Neutre",
  presetBassShort = "Basses",
  presetRockShort = "Rock",
  presetPopShort = "Pop",
  presetVocalShort = "Voix",
  presetsOpenAll = "Préréglages",
  saveCustomPreset = "Enregistrer",
  resetEqualizer = "Réinit.",
  knobBassBoost = "Basses",
  knobLoudness = "Sonie",
  knobVirtualizer = "Virtualiseur",
  knobBalance = "Balance",
  knobMasterVolume = "Volume principal",
  balanceLeftShort = "G",
  balanceRightShort = "D",
  balanceLeftPct = { pct -> "GAUCHE $pct%" },
  balanceRightPct = { pct -> "DROITE $pct%" },
  balanceCenter = "CENTRÉ",
  masterVolumeOver100Badge = { pct -> "+${pct - 100}% Boost" },
  reverbTitle = "RÉVERB",
  effectUnavailableShort = "Indisponible",
  helpAndAboutTitle = "Aide et à propos",
)

fun sonvaAudioStringsFor(language: AppLanguage): SonvaAudioStrings = when (language) {
  AppLanguage.AR -> ArabicSonvaAudioStrings
  AppLanguage.EN -> EnglishSonvaAudioStrings
  AppLanguage.FR -> FrenchSonvaAudioStrings
}

val LocalSonvaAudioStrings = staticCompositionLocalOf { EnglishSonvaAudioStrings }
