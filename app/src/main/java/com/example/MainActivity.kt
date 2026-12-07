package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PlayerState
import com.example.ui.components.CustomUrlDialog
import com.example.ui.components.InstallAppDialog
import com.example.ui.components.MiniPlayer
import com.example.ui.components.PixContributionDialog
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.Mp3PlayerScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.RequestsScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RecOrangeDark
import com.example.ui.theme.RecOrangePrimary
import com.example.viewmodel.AiAssistantViewModel
import com.example.viewmodel.RadioViewModel

sealed class Screen(val title: String, val icon: ImageVector, val tag: String) {
    object Player : Screen("Rádio", Icons.Default.Radio, "tab_player")
    object Mp3Player : Screen("Meus MP3", Icons.Default.LibraryMusic, "tab_mp3_player")
    object AiAssistant : Screen("RecOnLine IA", Icons.Default.AutoAwesome, "tab_ai_assistant")
    object Schedule : Screen("Grade", Icons.Default.Schedule, "tab_schedule")
    object Requests : Screen("Interativo", Icons.Default.Chat, "tab_requests")
    object Favorites : Screen("Gospel", Icons.Default.Favorite, "tab_favorites")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                RecOnLineApp()
            }
        }
    }
}

@Composable
fun RecOnLineApp(
    viewModel: RadioViewModel = viewModel(),
    aiViewModel: AiAssistantViewModel = viewModel()
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Intercept back button if on secondary screen
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val currentStation by viewModel.currentStation.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val currentProgram by viewModel.currentProgram.collectAsStateWithLifecycle()
    val nextProgram by viewModel.nextProgram.collectAsStateWithLifecycle()
    val programProgress by viewModel.programProgress.collectAsStateWithLifecycle()
    val currentTimeFormatted by viewModel.currentTimeFormatted.collectAsStateWithLifecycle()
    val volume by viewModel.volume.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val sleepTimerLeft by viewModel.sleepTimerSecondsLeft.collectAsStateWithLifecycle()
    val selectedPreset by viewModel.selectedPreset.collectAsStateWithLifecycle()
    val equalizerSettings by viewModel.equalizerSettings.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val recentTracks by viewModel.recentTracks.collectAsStateWithLifecycle()
    val songRequests by viewModel.songRequests.collectAsStateWithLifecycle()
    val successMsg by viewModel.requestSuccessMessage.collectAsStateWithLifecycle()
    val showInstallDialog by viewModel.showInstallDialog.collectAsStateWithLifecycle()
    val apkExportResult by viewModel.apkExportResult.collectAsStateWithLifecycle()
    val isExportingApk by viewModel.isExportingApk.collectAsStateWithLifecycle()
    val showCustomUrlDialog by viewModel.showCustomUrlDialog.collectAsStateWithLifecycle()
    val showPixDialog by viewModel.showPixDialog.collectAsStateWithLifecycle()

    val localTracks by viewModel.localTracks.collectAsStateWithLifecycle()
    val localPlaylists by viewModel.playlists.collectAsStateWithLifecycle()
    val localCurrentTrack by viewModel.localPlayerTrack.collectAsStateWithLifecycle()
    val isLocalPlaying by viewModel.isLocalPlayerPlaying.collectAsStateWithLifecycle()
    val localPositionMs by viewModel.localPlayerPositionMs.collectAsStateWithLifecycle()
    val localDurationMs by viewModel.localPlayerDurationMs.collectAsStateWithLifecycle()
    val localPlaybackMode by viewModel.localPlaybackMode.collectAsStateWithLifecycle()
    val isScanningAudio by viewModel.isScanningAudio.collectAsStateWithLifecycle()
    val scanFeedback by viewModel.scanFeedback.collectAsStateWithLifecycle()

    val screens = listOf(
        Screen.Player,
        Screen.Mp3Player,
        Screen.AiAssistant,
        Screen.Schedule,
        Screen.Requests,
        Screen.Favorites
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Column {
                // Persistent mini-player when user navigates away from main radio player and radio is active
                if (selectedTab != 0 && playerState == PlayerState.PLAYING) {
                    MiniPlayer(
                        station = currentStation,
                        playerState = playerState,
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onClick = { selectedTab = 0 }
                    )
                }

                NavigationBar(
                    modifier = Modifier.fillMaxWidth().testTag("main_navigation_bar"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    screens.forEachIndexed { index, screen ->
                        val isSelected = selectedTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = {
                                Text(
                                    text = screen.title,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            },
                            alwaysShowLabel = false,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RecOrangePrimary,
                                selectedTextColor = RecOrangePrimary,
                                indicatorColor = RecOrangePrimary.copy(alpha = 0.18f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(screen.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Background Image: Warm Toned Turntable in Motion
            Image(
                painter = painterResource(id = R.drawable.reconline_turntable_bg),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Dark studio gradient overlay for high readability and elegant contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0B0F19).copy(alpha = 0.82f),
                                Color(0xFF0B0F19).copy(alpha = 0.76f),
                                Color(0xFF0B0F19).copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Main Tab Content
            when (selectedTab) {
                0 -> PlayerScreen(
                    currentStation = currentStation,
                    playerState = playerState,
                    currentProgram = currentProgram,
                    nextProgram = nextProgram,
                    programProgress = programProgress,
                    currentTimeFormatted = currentTimeFormatted,
                    programs = viewModel.programs,
                    volume = volume,
                    isMuted = isMuted,
                    sleepTimerSecondsLeft = sleepTimerLeft,
                    selectedPreset = selectedPreset,
                    equalizerSettings = equalizerSettings,
                    errorMessage = errorMessage,
                    stations = viewModel.playerManager.availableStations,
                    onTogglePlayPause = { viewModel.togglePlayPause() },
                    onSelectStation = { viewModel.selectStation(it) },
                    onSetVolume = { viewModel.setVolume(it) },
                    onToggleMute = { viewModel.toggleMute() },
                    onSetSleepTimer = { viewModel.setSleepTimer(it) },
                    onCancelSleepTimer = { viewModel.cancelSleepTimer() },
                    onSelectPreset = { viewModel.setEqualizerPreset(it) },
                    onVoiceChange = { viewModel.updateVoiceEffect(it) },
                    onAcousticChange = { viewModel.updateAcousticEffect(it) },
                    onEightiesChange = { viewModel.updateEightiesEffect(it) },
                    onDelayChange = { viewModel.updateDelayEffect(it) },
                    onBassChange = { viewModel.updateBassEffect(it) },
                    onMidChange = { viewModel.updateMidEffect(it) },
                    onTrebleChange = { viewModel.updateTrebleEffect(it) },
                    onResetEqualizer = { viewModel.resetEqualizer() },
                    onOpenCustomUrlModal = { viewModel.setShowCustomUrlDialog(true) },
                    onShareApp = { viewModel.shareApp() },
                    onOpenWhatsApp = { viewModel.openWhatsAppStudio() },
                    onOpenInstagram = { viewModel.openInstagram() },
                    onOpenYouTube = { viewModel.openYouTube() },
                    onOpenWebsite = { viewModel.openWebsite() },
                    onOpenPixDialog = { viewModel.setShowPixDialog(true) },
                    onOpenInstallDialog = { viewModel.downloadAndExportApk() },
                    onOpenDriveFolder = { viewModel.openDriveFolder() },
                    onNavigateToRequests = { selectedTab = 4 },
                    onNavigateToAiAssistant = { selectedTab = 2 }
                )
                1 -> Mp3PlayerScreen(
                    tracks = localTracks,
                    playlists = localPlaylists,
                    currentTrack = localCurrentTrack,
                    isPlaying = isLocalPlaying,
                    currentPositionMs = localPositionMs,
                    durationMs = localDurationMs,
                    playbackMode = localPlaybackMode,
                    isScanning = isScanningAudio,
                    scanFeedback = scanFeedback,
                    onScanDevice = { viewModel.scanDeviceAudio() },
                    onImportUris = { viewModel.importAudioUris(it) },
                    onPlayTrack = { track, queue -> viewModel.playLocalTrack(track, queue) },
                    onPlayPlaylist = { pl, shuffle -> viewModel.playPlaylist(pl, shuffle) },
                    onTogglePlayPause = { viewModel.toggleLocalPlayPause() },
                    onSeekTo = { viewModel.seekLocalTo(it) },
                    onSkipNext = { viewModel.skipNextLocal() },
                    onSkipPrevious = { viewModel.skipPreviousLocal() },
                    onToggleRepeat = { viewModel.toggleLocalRepeatMode() },
                    onToggleShuffle = { viewModel.toggleLocalShuffle() },
                    onCreatePlaylist = { viewModel.createPlaylist(it) },
                    onDeletePlaylist = { viewModel.deletePlaylist(it) },
                    onAddTrackToPlaylist = { plId, trackId -> viewModel.addTrackToPlaylist(plId, trackId) },
                    onRemoveTrackFromPlaylist = { plId, trackId -> viewModel.removeTrackFromPlaylist(plId, trackId) },
                    onClearScanFeedback = { viewModel.clearScanFeedback() }
                )
                2 -> AiAssistantScreen(
                    viewModel = aiViewModel
                )
                3 -> ScheduleScreen(
                    programs = viewModel.programs,
                    currentProgram = currentProgram,
                    nextProgram = nextProgram,
                    currentTimeFormatted = currentTimeFormatted
                )
                4 -> RequestsScreen(
                    requests = songRequests,
                    successMessage = successMsg,
                    onSubmitRequest = { name, city, song, artist, msg ->
                        viewModel.submitSongRequest(name, city, song, artist, msg)
                    },
                    onClearSuccessMessage = { viewModel.clearRequestMessage() },
                    onOpenWhatsApp = { msg -> viewModel.openWhatsAppStudio(msg) },
                    onOpenInstagram = { viewModel.openInstagram() },
                    onOpenYouTube = { viewModel.openYouTube() },
                    onOpenWebsite = { viewModel.openWebsite() },
                    onOpenPixDialog = { viewModel.setShowPixDialog(true) },
                    onOpenInstallDialog = { viewModel.downloadAndExportApk() },
                    onOpenDriveFolder = { viewModel.openDriveFolder() }
                )
                5 -> FavoritesScreen(
                    tracks = recentTracks,
                    onToggleFavorite = { viewModel.toggleFavorite(it) }
                )
            }
        }
    }

    // Modal dialogs
    if (showInstallDialog) {
        InstallAppDialog(
            onDismiss = { viewModel.setShowInstallDialog(false) },
            onSendApkToOtherPhone = { viewModel.shareApkToOtherDevice() },
            onInstallLocally = { viewModel.installApkLocally() },
            onOpenDriveFolder = { viewModel.openDriveFolder() },
            apkResult = apkExportResult,
            isExporting = isExportingApk
        )
    }

    if (showCustomUrlDialog) {
        CustomUrlDialog(
            onDismiss = { viewModel.setShowCustomUrlDialog(false) },
            onConfirm = { name, url ->
                viewModel.setCustomStation(name, url)
                viewModel.setShowCustomUrlDialog(false)
            }
        )
    }

    if (showPixDialog) {
        PixContributionDialog(
            onDismiss = { viewModel.setShowPixDialog(false) },
            onSharePix = { viewModel.sharePixData() }
        )
    }
}
