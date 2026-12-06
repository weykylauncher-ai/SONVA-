package com.example.ui.sonva

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.PlaybackSnapshot
import com.example.data.model.VisualizerFrame
import com.example.data.model.VisualizerStyle
import com.example.data.pegel.PegelNameError
import com.example.playback.MediaEngineHolder
import com.example.playback.pegel.SoundState
import com.example.ui.components.MiniPlayer
import com.example.ui.pegel.LocalPegelMetallicStyle
import com.example.ui.pegel.LocalPegelStrings
import com.example.ui.pegel.PegelExpressiveShapes
import com.example.ui.pegel.PegelNameDialog
import com.example.ui.pegel.PegelSectionCard
import com.example.ui.pegel.pegelStringsFor
import com.example.ui.pegel.profiles.PegelProfilesScreen
import com.example.ui.pegel.profiles.PegelProfilesViewModel
import com.example.ui.pegel.settings.PegelAboutLinks
import com.example.ui.pegel.settings.PegelBackupSection
import com.example.ui.pegel.settings.PegelSettingsScreen
import com.example.ui.pegel.settings.openPegelUrl
import com.example.ui.pegel.sound.PegelSoundUi
import com.example.ui.pegel.sound.PegelSoundViewModel
import com.example.ui.viewmodel.SonvaPlayerViewModel
import kotlinx.coroutines.launch

@Composable
fun SonvaAudioScreen(
  language: AppLanguage,
  onSetLanguage: (AppLanguage) -> Unit,
  playerVm: SonvaPlayerViewModel,
  onOpenAppSettings: () -> Unit,
  onOpenFullPlayer: () -> Unit,
  onBack: () -> Unit,
  soundViewModel: PegelSoundViewModel? = null,
  profilesViewModel: PegelProfilesViewModel? = null,
) {
  val context = LocalContext.current
  val app = context.applicationContext as Application
  val repository = remember(context) { MediaEngineHolder.ensurePegelRepository(context) }

  val soundVm = soundViewModel ?: viewModel(factory = PegelSoundViewModel.factory(app))
  val profilesVm = profilesViewModel ?: viewModel(factory = PegelProfilesViewModel.factory(app))

  val soundUi by soundVm.ui.collectAsStateWithLifecycle()
  val playbackState by playerVm.playbackState.collectAsStateWithLifecycle()
  val visualizerFrame by playerVm.visualizerFrame.collectAsStateWithLifecycle()
  val visualizerNeedsMic by playerVm.visualizerNeedsMic.collectAsStateWithLifecycle()
  val eqPrefsState by playerVm.equalizerState.collectAsStateWithLifecycle()
  val dynamicColor by repository.store.dynamicColorFlow.collectAsStateWithLifecycle(initialValue = false)

  var micGranted by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED,
    )
  }
  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    micGranted = granted
    if (granted) {
      playerVm.setVisualizerActive(true)
    }
  }

  DisposableEffect(playerVm) {
    playerVm.setVisualizerActive(true)
    onDispose {
      playerVm.setVisualizerActive(false)
    }
  }

  SonvaAudioScreenContent(
    language = language,
    onSetLanguage = onSetLanguage,
    soundUi = soundUi,
    playbackState = playbackState,
    visualizerFrame = visualizerFrame,
    visualizerNeedsMic = visualizerNeedsMic,
    visualizerStyle = eqPrefsState.visualizerStyle,
    micGranted = micGranted,
    dynamicColor = dynamicColor,
    profilesVm = profilesVm,
    onBack = onBack,
    onOpenAppSettings = onOpenAppSettings,
    onOpenFullPlayer = onOpenFullPlayer,
    onMiniPlayPause = playerVm::togglePlayPause,
    onMiniNext = playerVm::next,
    onMiniPrevious = playerVm::previous,
    onSelectVisualizerStyle = { style ->
      playerVm.setVisualizerStyle(style)
    },
    onRequestMicPermission = {
      micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    },
    onSetPegelEnabled = soundVm::setEnabled,
    onToggleEq = { checked ->
      if (checked && !soundUi.enabled) soundVm.setEnabled(true)
      soundVm.mutate { it.copy(eqOn = checked) }
    },
    onBandGainChange = { band, db ->
      if (!soundUi.enabled) soundVm.setEnabled(true)
      soundVm.setGain(band, db)
    },
    onSelectPreset = { id ->
      if (!soundUi.enabled) soundVm.setEnabled(true)
      soundVm.selectPreset(id)
    },
    onResetEqualizer = {
      if (!soundUi.enabled) soundVm.setEnabled(true)
      soundVm.resetEqualizer()
    },
    onSaveCustomPreset = { name ->
      if (!soundUi.enabled) soundVm.setEnabled(true)
      soundVm.saveAsPreset(name)
    },
    onDeletePreset = soundVm::deletePreset,
    onMutateSound = { transform ->
      if (!soundUi.enabled) soundVm.setEnabled(true)
      soundVm.mutate(transform)
    },
    onMasterVolumeChange = soundVm::setMasterVolumePercent,
  )
}

@Composable
fun SonvaAudioScreenContent(
  language: AppLanguage,
  onSetLanguage: (AppLanguage) -> Unit,
  soundUi: PegelSoundUi,
  playbackState: PlaybackSnapshot,
  visualizerFrame: VisualizerFrame,
  visualizerNeedsMic: Boolean,
  visualizerStyle: VisualizerStyle,
  micGranted: Boolean,
  @Suppress("UNUSED_PARAMETER")
  dynamicColor: Boolean,
  profilesVm: PegelProfilesViewModel,
  onBack: () -> Unit,
  @Suppress("UNUSED_PARAMETER")
  onOpenAppSettings: () -> Unit,
  onOpenFullPlayer: () -> Unit,
  onMiniPlayPause: () -> Unit,
  onMiniNext: () -> Unit,
  onMiniPrevious: () -> Unit,
  onSelectVisualizerStyle: (VisualizerStyle) -> Unit,
  onRequestMicPermission: () -> Unit,
  onSetPegelEnabled: (Boolean) -> Unit,
  onToggleEq: (Boolean) -> Unit,
  onBandGainChange: (Int, Float) -> Unit,
  onSelectPreset: (String) -> Unit,
  onResetEqualizer: () -> Unit,
  onSaveCustomPreset: suspend (String) -> PegelNameError?,
  onDeletePreset: (String) -> Unit,
  onMutateSound: ((SoundState) -> SoundState) -> Unit,
  onMasterVolumeChange: (Int) -> Unit,
) {
  val palette = rememberSonvaAudioPalette()
  val pegelStrings = remember(language) { pegelStringsFor(language) }
  val audioStrings = remember(language) { sonvaAudioStringsFor(language) }
  val naturalLayoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

  var activeTab by rememberSaveable { mutableStateOf(SonvaMainTab.EQUALIZER) }
  var isDrawerOpen by rememberSaveable { mutableStateOf(false) }
  var selectedDrawerItem by rememberSaveable { mutableStateOf(SonvaDrawerItem.PROFILES) }
  var activeDrawerSubPanel by rememberSaveable { mutableStateOf<SonvaDrawerItem?>(null) }
  var showPresetsSheet by rememberSaveable { mutableStateOf(false) }
  var askPresetName by rememberSaveable { mutableStateOf(false) }

  BackHandler(enabled = activeDrawerSubPanel != null || isDrawerOpen) {
    when {
      activeDrawerSubPanel != null -> activeDrawerSubPanel = null
      isDrawerOpen -> isDrawerOpen = false
    }
  }

  fun ensurePegelEnabled() {
    if (!soundUi.enabled) {
      onSetPegelEnabled(true)
    }
  }

  CompositionLocalProvider(
    LocalPegelStrings provides pegelStrings,
    LocalSonvaAudioStrings provides audioStrings,
  ) {
    // Opaque screen root blocks AppBackgroundLayer (e.g., COLORFUL mode custom gallery photo).
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(palette.screenBackground)
        .testTag("sonva_audio_screen_root"),
    ) {
      // Lock the hardware EQ/Knobs/Right-Drawer shell to LTR so knobs/sliders/drawers stay symmetric.
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(modifier = Modifier.fillMaxSize()) {
          Column(modifier = Modifier.fillMaxSize()) {
            SonvaTopBar(
              palette = palette,
              onBackClick = onBack,
              onMenuClick = { isDrawerOpen = true },
            )

            SonvaMainTabs(
              activeTab = activeTab,
              palette = palette,
              onTabSelected = { activeTab = it },
            )

            BoxWithConstraints(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            ) {
              val viewportHeight = maxHeight
              val remainingForEqVisuals = (viewportHeight - 266.dp).coerceAtLeast(252.dp)
              val eqCanvasHeight = (remainingForEqVisuals * 0.27f).coerceIn(74.dp, 132.dp)
              val eqSliderHeight = (remainingForEqVisuals - eqCanvasHeight).coerceIn(178.dp, 340.dp)

              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = viewportHeight)
                  .verticalScroll(rememberScrollState())
                  .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                when (activeTab) {
                  SonvaMainTab.EQUALIZER -> {
                    SonvaSpectrumCard(
                      frame = visualizerFrame,
                      style = visualizerStyle,
                      dspEnabled = soundUi.enabled,
                      isPlaying = playbackState.playing,
                      micGranted = micGranted,
                      visualizerNeedsMic = visualizerNeedsMic,
                      palette = palette,
                      onSelectStyle = onSelectVisualizerStyle,
                      onRequestMicPermission = onRequestMicPermission,
                      canvasHeight = eqCanvasHeight,
                    )

                    EqualizerTabContent(
                      state = soundUi.state,
                      presets = soundUi.presets,
                      eqEnabled = soundUi.enabled && soundUi.state.eqOn,
                      palette = palette,
                      onToggleEq = onToggleEq,
                      onBandGainChange = onBandGainChange,
                      onSelectPreset = onSelectPreset,
                      onOpenAllPresets = { showPresetsSheet = true },
                      onSaveCustomPreset = { askPresetName = true },
                      onResetEqualizer = onResetEqualizer,
                      sliderHeight = eqSliderHeight,
                    )
                  }

                  SonvaMainTab.KNOBS -> {
                    KnobsTabContent(
                      soundUi = soundUi,
                      palette = palette,
                      availableHeight = viewportHeight,
                      onBassChange = { pct ->
                        ensurePegelEnabled()
                        onMutateSound {
                          it.copy(
                            bassOn = pct > 0.5f,
                            bassStrength = (pct / 100f).coerceIn(0f, 1f),
                          )
                        }
                      },
                      onLoudnessChange = { pct ->
                        ensurePegelEnabled()
                        onMutateSound {
                          it.copy(
                            loudnessOn = pct > 0.5f,
                            loudnessStrength = (pct / 100f).coerceIn(0f, 1f),
                          )
                        }
                      },
                      onVirtualizerChange = { pct ->
                        ensurePegelEnabled()
                        onMutateSound {
                          it.copy(
                            virtualizerOn = pct > 0.5f,
                            virtualizerStrength = (pct / 100f).coerceIn(0f, 1f),
                          )
                        }
                      },
                      onBalanceChange = { balance ->
                        ensurePegelEnabled()
                        onMutateSound { it.copy(balance = balance.coerceIn(-1f, 1f)) }
                      },
                      onMasterVolumeChange = onMasterVolumeChange,
                      onSelectReverb = { room ->
                        ensurePegelEnabled()
                        onMutateSound { it.copy(reverb = room) }
                      },
                    )
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))
              }
            }

            if (playbackState.currentTrack != null) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .navigationBarsPadding()
                  .padding(horizontal = 12.dp, vertical = 6.dp),
              ) {
                MiniPlayer(
                  playbackState = playbackState,
                  onOpenPlayer = onOpenFullPlayer,
                  onPlayPause = onMiniPlayPause,
                  onNext = onMiniNext,
                  onPrevious = onMiniPrevious,
                )
              }
            } else {
              Spacer(
                modifier = Modifier
                  .fillMaxWidth()
                  .navigationBarsPadding()
                  .height(4.dp),
              )
            }
          }

          SonvaSlideDrawerOverlay(
            isOpen = isDrawerOpen,
            selectedItem = selectedDrawerItem,
            palette = palette,
            onDismiss = { isDrawerOpen = false },
            onItemSelected = { item ->
              selectedDrawerItem = item
              isDrawerOpen = false
              activeDrawerSubPanel = item
            },
          )
        }
      }

      activeDrawerSubPanel?.let { subItem ->
        MaterialTheme(
          colorScheme = sonvaMetallicSubPanelColorScheme(palette),
          shapes = PegelExpressiveShapes,
        ) {
          CompositionLocalProvider(
            LocalLayoutDirection provides naturalLayoutDirection,
            LocalPegelMetallicStyle provides sonvaMetallicSubPanelStyle(palette),
          ) {
            SonvaDrawerSubPanel(
              item = subItem,
              palette = palette,
              language = language,
              onSetLanguage = onSetLanguage,
              profilesVm = profilesVm,
              onOpenHelp = { activeDrawerSubPanel = SonvaDrawerItem.HELP_ABOUT },
              onBack = { activeDrawerSubPanel = null },
            )
          }
        }
      }

      if (showPresetsSheet) {
        CompositionLocalProvider(LocalLayoutDirection provides naturalLayoutDirection) {
          SonvaMetallicPresetSheet(
            presets = soundUi.presets,
            selectedId = soundUi.state.presetId,
            palette = palette,
            onSelect = { presetId ->
              onSelectPreset(presetId)
              showPresetsSheet = false
            },
            onDelete = onDeletePreset,
            onDismiss = { showPresetsSheet = false },
          )
        }
      }

      if (askPresetName) {
        MaterialTheme(
          colorScheme = sonvaMetallicSubPanelColorScheme(palette),
          shapes = PegelExpressiveShapes,
        ) {
          CompositionLocalProvider(LocalLayoutDirection provides naturalLayoutDirection) {
            PegelNameDialog(
              title = pegelStrings.eqPresetDialogTitle,
              onDismiss = { askPresetName = false },
              onConfirm = onSaveCustomPreset,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SonvaDrawerSubPanel(
  item: SonvaDrawerItem,
  palette: SonvaAudioPalette,
  language: AppLanguage,
  onSetLanguage: (AppLanguage) -> Unit,
  profilesVm: PegelProfilesViewModel,
  onOpenHelp: () -> Unit,
  onBack: () -> Unit,
) {
  val audioStrings = LocalSonvaAudioStrings.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .sonvaBrushedSilverSurface(palette)
      .testTag("sonva_subpanel_${item.tagSuffix}"),
  ) {
    Scaffold(
      containerColor = Color.Transparent,
      contentColor = palette.drawerText,
      topBar = {
        Column {
          TopAppBar(
            title = {
              Text(
                text = audioStrings.drawerLabel(item),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            navigationIcon = {
              IconButton(
                onClick = onBack,
                modifier = Modifier
                  .size(48.dp)
                  .testTag("sonva_subpanel_back_btn"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                  contentDescription = audioStrings.backContentDescription,
                  modifier = Modifier.size(28.dp),
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = Color.Transparent,
              titleContentColor = palette.drawerText,
              navigationIconContentColor = palette.drawerText,
            ),
          )
          SonvaMetallicEngravedDivider()
        }
      },
      snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        when (item) {
          SonvaDrawerItem.PROFILES -> PegelProfilesScreen(vm = profilesVm)

          SonvaDrawerItem.PEGEL_AUDIO_SETTINGS -> PegelSettingsScreen(
            activeLanguage = language,
            onSetLanguage = onSetLanguage,
            onOpenHelp = onOpenHelp,
            showStandaloneExtras = false,
          )

          SonvaDrawerItem.BACKUP_RESTORE -> Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            PegelBackupSection(
              index = 0,
              notify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            )
          }

          SonvaDrawerItem.HELP_ABOUT -> SonvaHelpAndAboutBody(
            notify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
          )
        }
      }
    }
  }
}

@Composable
private fun SonvaHelpAndAboutBody(
  notify: (String) -> Unit,
) {
  val context = LocalContext.current
  val strings = LocalPegelStrings.current

  fun openUrl(url: String) {
    if (!context.openPegelUrl(url)) notify(strings.openFailed)
  }

  val helpTopics = listOf(
    Triple(Icons.Rounded.Cable, strings.helpHowTitle, strings.helpHowText),
    Triple(Icons.Rounded.VolumeOff, strings.helpNothingTitle, strings.helpNothingText),
    Triple(Icons.Rounded.LinkOff, strings.helpStuckTitle, strings.helpStuckText),
    Triple(Icons.Rounded.MusicNote, strings.helpPlayersTitle, strings.helpPlayersText),
    Triple(Icons.Rounded.HelpOutline, strings.helpUnsupportedTitle, strings.helpUnsupportedText),
    Triple(Icons.Rounded.BluetoothAudio, strings.helpBluetoothTitle, strings.helpBluetoothText),
    Triple(Icons.Rounded.AutoAwesome, strings.helpSuggestTitle, strings.helpSuggestText),
    Triple(Icons.Rounded.Layers, strings.helpSamsungTitle, strings.helpSamsungText),
    Triple(Icons.Rounded.BatteryAlert, strings.helpStopsTitle, strings.helpStopsText),
    Triple(Icons.Rounded.GraphicEq, strings.helpDistortionTitle, strings.helpDistortionText),
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    PegelSectionCard(
      title = strings.settingsAbout,
      icon = Icons.Rounded.Info,
      index = 0,
    ) {
      Text(
        text = strings.aboutVersion(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
      )
      Text(
        text = strings.aboutMadeBy(PegelAboutLinks.AUTHOR),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = strings.aboutTaglineLong,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      SonvaAboutLink(PegelAboutLinks.SITE_LABEL) { openUrl(PegelAboutLinks.SITE_URL) }
      SonvaAboutLink("${strings.aboutLinkSource} (${PegelAboutLinks.REPO_LABEL})") {
        openUrl(PegelAboutLinks.REPO_URL)
      }
      SonvaAboutLink(strings.aboutLinkChangelog) { openUrl(PegelAboutLinks.CHANGELOG_URL) }
      HorizontalDivider(
        modifier = Modifier.padding(vertical = 4.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
      )
      Text(
        text = strings.aboutAutoEq,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      SonvaAboutLink(PegelAboutLinks.AUTOEQ_LABEL) { openUrl(PegelAboutLinks.AUTOEQ_URL) }
      SonvaAboutLink(strings.aboutLicense(PegelAboutLinks.LICENSE_NAME)) {
        openUrl(PegelAboutLinks.LICENSE_URL)
      }
      HorizontalDivider(
        modifier = Modifier.padding(vertical = 4.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { openUrl(PegelAboutLinks.DONATE_URL) }
          .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Favorite,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
          Text(strings.aboutDonate, style = MaterialTheme.typography.bodyLarge)
          Text(
            text = strings.aboutDonateHint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    helpTopics.forEachIndexed { idx, (icon, title, body) ->
      PegelSectionCard(
        title = title,
        icon = icon,
        index = idx + 1,
      ) {
        Text(
          text = body,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun SonvaAboutLink(
  label: String,
  onClick: () -> Unit,
) {
  Text(
    text = label,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.primary,
    textDecoration = TextDecoration.Underline,
    modifier = Modifier
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp),
  )
}
