package com.echoes.music.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.echoes.music.AppContainer
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.ThemePreferences
import com.echoes.music.ui.components.MiniPlayerBar
import com.echoes.music.ui.library.LibraryScreen
import com.echoes.music.ui.library.LibraryViewModel
import com.echoes.music.ui.nowplaying.NowPlayingScreen
import com.echoes.music.ui.nowplaying.QueueBottomSheet
import com.echoes.music.ui.permissions.AudioPermissionHelper
import com.echoes.music.ui.permissions.AudioPermissionScreen
import com.echoes.music.ui.settings.LauncherIconSwitcher
import com.echoes.music.ui.settings.SettingsSupporterScreen
import com.echoes.music.ui.settings.SettingsViewModel
import com.echoes.music.ui.theme.EchoesTheme
import com.echoes.music.ui.theme.rememberDynamicAlbumAccent
import kotlin.random.Random

@Composable
fun EchoesApp(appContainer: AppContainer) {
    val context = LocalContext.current
    val activity = context as? Activity

    val themePrefs by appContainer.preferencesRepository.themePreferences
        .collectAsState(initial = ThemePreferences())
    val supporterState by appContainer.supporterManager.state.collectAsState()
    val playbackState by appContainer.playerController.playbackState.collectAsState()

    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.factory(
            audioLibraryRepository = appContainer.audioLibraryRepository,
            preferencesRepository = appContainer.preferencesRepository
        )
    )
    val libraryUiState by libraryViewModel.uiState.collectAsState()

    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.factory(
            preferencesRepository = appContainer.preferencesRepository,
            supporterManager = appContainer.supporterManager,
            onApplyLauncherIcon = { variant ->
                LauncherIconSwitcher.applyIconVariant(context, variant)
            }
        )
    )
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    var hasAudioPermission by remember {
        mutableStateOf(AudioPermissionHelper.hasAudioPermission(context))
    }
    var wasPermissionDenied by rememberSaveable { mutableStateOf(false) }
    var showSettingsFallback by rememberSaveable { mutableStateOf(false) }

    var isNowPlayingExpanded by rememberSaveable { mutableStateOf(false) }
    var isQueueSheetOpen by rememberSaveable { mutableStateOf(false) }
    var isSettingsOpen by rememberSaveable { mutableStateOf(false) }

    val dynamicAlbumAccent = rememberDynamicAlbumAccent(
        albumArtUri = playbackState.currentTrack?.albumArtUri
    )

    // Enforce cosmetic unlock gating cleanly at the root theme level
    val activePureBlack = supporterState.isSupporter && themePrefs.pureBlackAmoled
    val activePalette = if (supporterState.isSupporter || !themePrefs.accentPalette.requiresSupporter) {
        themePrefs.accentPalette
    } else {
        AccentPalette.DYNAMIC_ALBUM
    }
    val activeNowPlayingStyle = if (supporterState.isSupporter || !themePrefs.nowPlayingStyle.requiresSupporter) {
        themePrefs.nowPlayingStyle
    } else {
        NowPlayingStyle.ATMOSPHERIC_CLASSIC
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (!granted) {
            wasPermissionDenied = true
            showSettingsFallback = activity?.let { !AudioPermissionHelper.shouldShowRationale(it) } ?: true
        } else {
            wasPermissionDenied = false
            showSettingsFallback = false
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val currentlyGranted = AudioPermissionHelper.hasAudioPermission(context)
        if (currentlyGranted != hasAudioPermission) {
            hasAudioPermission = currentlyGranted
        }
    }

    LaunchedEffect(Unit) {
        appContainer.playerController.connect()
    }

    LaunchedEffect(hasAudioPermission) {
        if (hasAudioPermission) {
            appContainer.audioLibraryRepository.refreshLibrary()
        }
    }

    LaunchedEffect(playbackState.currentTrack) {
        if (playbackState.currentTrack == null) {
            isNowPlayingExpanded = false
            isQueueSheetOpen = false
        }
    }

    EchoesTheme(
        pureBlackAmoled = activePureBlack,
        accentPalette = activePalette,
        dynamicAlbumAccent = dynamicAlbumAccent
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                        .padding(innerPadding)
                ) {
                    Crossfade(
                        targetState = hasAudioPermission,
                        label = "permissionGateCrossfade"
                    ) { granted ->
                        if (!granted) {
                            AudioPermissionScreen(
                                wasDenied = wasPermissionDenied,
                                showSettingsFallback = showSettingsFallback,
                                onRequestPermission = {
                                    permissionLauncher.launch(AudioPermissionHelper.requiredPermission())
                                },
                                onOpenSettings = {
                                    AudioPermissionHelper.openAppSettings(context)
                                }
                            )
                        } else {
                            LibraryScreen(
                                uiState = libraryUiState,
                                currentTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                bottomContentPadding = if (playbackState.hasActiveTrack) 88.dp else 0.dp,
                                onSelectTab = libraryViewModel::selectTab,
                                onToggleSearch = libraryViewModel::toggleSearchVisibility,
                                onSearchQueryChange = libraryViewModel::onSearchQueryChange,
                                onClearSearch = libraryViewModel::clearSearch,
                                onToggleSortOrder = libraryViewModel::toggleSortOrder,
                                onRefreshLibrary = libraryViewModel::refreshLibrary,
                                onPlayTracks = { tracks, startIndex, shuffle ->
                                    if (tracks.isNotEmpty()) {
                                        if (shuffle) {
                                            if (!playbackState.shuffleEnabled) {
                                                appContainer.playerController.toggleShuffle()
                                            }
                                            val randomStart = Random.nextInt(tracks.size)
                                            appContainer.playerController.playTracks(tracks, randomStart)
                                        } else {
                                            appContainer.playerController.playTracks(tracks, startIndex)
                                        }
                                    }
                                },
                                onOpenAlbum = libraryViewModel::openAlbum,
                                onOpenArtist = libraryViewModel::openArtist,
                                onOpenFolder = libraryViewModel::openFolder,
                                onCloseCollection = libraryViewModel::closeCollection,
                                onOpenSettings = { isSettingsOpen = true }
                            )
                        }
                    }

                    // Persistent bottom Mini Player
                    val activeTrack = playbackState.currentTrack
                    AnimatedVisibility(
                        visible = hasAudioPermission &&
                            activeTrack != null &&
                            !isNowPlayingExpanded &&
                            !isSettingsOpen,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(280)
                        ) + fadeIn(tween(220)),
                        exit = slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(220)
                        ) + fadeOut(tween(180)),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        if (activeTrack != null) {
                            MiniPlayerBar(
                                track = activeTrack,
                                isPlaying = playbackState.isPlaying,
                                progressFraction = playbackState.progressFraction,
                                onExpand = { isNowPlayingExpanded = true },
                                onTogglePlayPause = appContainer.playerController::togglePlayPause,
                                onSkipNext = appContainer.playerController::skipToNext
                            )
                        }
                    }
                }
            }

            // Settings & Support Echoes Screen
            AnimatedVisibility(
                visible = isSettingsOpen,
                enter = slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(durationMillis = 300)
                ) + fadeIn(animationSpec = tween(durationMillis = 220)),
                exit = slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth },
                    animationSpec = tween(durationMillis = 260)
                ) + fadeOut(animationSpec = tween(durationMillis = 180))
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background
                ) { settingsPadding ->
                    SettingsSupporterScreen(
                        uiState = settingsUiState,
                        dynamicAlbumAccent = dynamicAlbumAccent,
                        onBack = {
                            settingsViewModel.resetLockedPreview()
                            isSettingsOpen = false
                        },
                        onSupportClick = {
                            if (activity != null) {
                                settingsViewModel.launchSupportPurchase(activity)
                            }
                        },
                        onRestorePurchases = settingsViewModel::restorePurchases,
                        onDismissMessage = settingsViewModel::dismissStatusMessage,
                        onSelectAmoled = settingsViewModel::selectPureBlackAmoled,
                        onSelectPalette = settingsViewModel::selectAccentPalette,
                        onSelectNowPlayingStyle = settingsViewModel::selectNowPlayingStyle,
                        onSelectAppIcon = settingsViewModel::selectAppIconVariant,
                        onResetLockedPreview = settingsViewModel::resetLockedPreview,
                        modifier = Modifier.padding(settingsPadding)
                    )
                }
            }

            // Full-screen Now Playing overlay expanding smoothly from the bottom
            val currentTrack = playbackState.currentTrack
            AnimatedVisibility(
                visible = isNowPlayingExpanded && currentTrack != null,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 340)
                ) + fadeIn(animationSpec = tween(durationMillis = 240)),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> fullHeight },
                    animationSpec = tween(durationMillis = 280)
                ) + fadeOut(animationSpec = tween(durationMillis = 200))
            ) {
                if (currentTrack != null) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background
                    ) { overlayPadding ->
                        NowPlayingScreen(
                            playbackState = playbackState,
                            track = currentTrack,
                            layoutStyle = activeNowPlayingStyle,
                            onCollapse = { isNowPlayingExpanded = false },
                            onOpenQueue = { isQueueSheetOpen = true },
                            onTogglePlayPause = appContainer.playerController::togglePlayPause,
                            onSkipPrevious = appContainer.playerController::skipToPrevious,
                            onSkipNext = appContainer.playerController::skipToNext,
                            onSeekTo = appContainer.playerController::seekTo,
                            onToggleShuffle = appContainer.playerController::toggleShuffle,
                            onCycleRepeat = appContainer.playerController::cycleRepeatMode,
                            modifier = Modifier.padding(overlayPadding)
                        )
                    }
                }
            }

            // Playback Queue ModalBottomSheet
            if (isQueueSheetOpen) {
                QueueBottomSheet(
                    queue = playbackState.queue,
                    currentQueueIndex = playbackState.currentQueueIndex,
                    onDismiss = { isQueueSheetOpen = false },
                    onSelectQueueIndex = { index ->
                        appContainer.playerController.skipToQueueIndex(index)
                    },
                    onRemoveFromQueue = { index ->
                        appContainer.playerController.removeFromQueue(index)
                    }
                )
            }
        }
    }
}
