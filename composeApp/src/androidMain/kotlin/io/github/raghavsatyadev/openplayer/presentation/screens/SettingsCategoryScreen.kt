@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.material3.minimumInteractiveComponentSize
import io.github.raghavsatyadev.openplayer.presentation.components.FullScreenDialogSystemBars
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.utils.rememberAppToaster
import io.github.raghavsatyadev.openplayer.presentation.components.BackupModuleSelectionDialog
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.draw.rotate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import io.github.raghavsatyadev.openplayer.utils.elapsedRealtimeMs
import android.text.format.Formatter
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import org.koin.compose.viewmodel.koinViewModel
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupHistoryEntry
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupOperationType
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupSection
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupTransferProgressUpdate
import io.github.raghavsatyadev.openplayer.data.backup.model.ModuleRestoreDetail
import io.github.raghavsatyadev.openplayer.data.backup.model.RestorePlan
import io.github.raghavsatyadev.openplayer.data.model.AudioOutputMode
import io.github.raghavsatyadev.openplayer.data.preferences.AppLanguage
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeSwitchRow
import io.github.raghavsatyadev.openplayer.data.preferences.CollagePattern
import io.github.raghavsatyadev.openplayer.data.preferences.CarouselStyle
import io.github.raghavsatyadev.openplayer.data.preferences.LaunchTab
import io.github.raghavsatyadev.openplayer.data.preferences.LibraryNavigationMode
import io.github.raghavsatyadev.openplayer.data.preferences.NavBarStyle
import io.github.raghavsatyadev.openplayer.data.preferences.PreviousButtonBehavior
import io.github.raghavsatyadev.openplayer.data.preferences.ThemePreference
import io.github.raghavsatyadev.openplayer.data.preferences.ThemePreset
import io.github.raghavsatyadev.openplayer.utils.isIgnoringBatteryOptimizations
import io.github.raghavsatyadev.openplayer.utils.openBatteryOptimizationSettings
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.CollapsibleCommonTopBar
import io.github.raghavsatyadev.openplayer.presentation.components.ExpressiveTopBarContent
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.components.PlaybackSpeedControls
import io.github.raghavsatyadev.openplayer.presentation.model.SettingsCategory
import io.github.raghavsatyadev.openplayer.presentation.navigation.Screen
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.settings.search.settingHighlight
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.LyricsRefreshProgress
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.M3uSyncViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SettingsViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SmartMixViewModel
import io.github.raghavsatyadev.openplayer.ui.theme.RoundedSans
import io.github.raghavsatyadev.openplayer.presentation.components.rememberModalSheetState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import io.github.raghavsatyadev.openplayer.R
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.foundation.layout.widthIn

internal class SettingsCategoryCallbacks(
    val onBackClick: () -> Unit = {},
    val onNavigate: (Screen) -> Unit = {},
    val onMinSongDurationChange: (Int) -> Unit = {},
    val onMinTracksPerAlbumChange: (Int) -> Unit = {},
    val onAlbumArtCacheLimitChange: (Int) -> Unit = {},
    val onFullSyncLibrary: () -> Unit = {},
    val onRequestRebuildDatabase: () -> Unit = {},
    val onAutoScanLrcFilesChange: (Boolean) -> Unit = {},
    val onFolderAlbumArtToggle: (Boolean) -> Unit = {},
    val onOnlineCoversEnabledChange: (Boolean) -> Unit = {},
    val onOnlineCoversWifiOnlyChange: (Boolean) -> Unit = {},
    val onOnlineGenresEnabledChange: (Boolean) -> Unit = {},
    val onOnlineGenresWifiOnlyChange: (Boolean) -> Unit = {},
    val onM3uSyncToggle: (Boolean) -> Unit = {},
    val onM3uSyncNow: () -> Unit = {},
    val onClearSmartMixHistory: () -> Unit = {},
    val onExternalLyricsChange: (Boolean) -> Unit = {},
    val onExternalArtistImagesChange: (Boolean) -> Unit = {},
    val onAppLanguageChange: (String) -> Unit = {},
    val onAppThemeModeChange: (AppThemeMode) -> Unit = {},
    val onThemePresetChange: (String) -> Unit = {},
    val onGlobalNowPlayingThemeChange: (Boolean) -> Unit = {},
    val onUseSmoothCornersChange: (Boolean) -> Unit = {},
    val onShowScrollbarChange: (Boolean) -> Unit = {},
    val onPlayerThemePreferenceChange: (String) -> Unit = {},
    val onShowPlayerFileInfoChange: (Boolean) -> Unit = {},
    val onCarouselStyleChange: (String) -> Unit = {},
    val onCollagePatternChange: (CollagePattern) -> Unit = {},
    val onCollageAutoRotateChange: (Boolean) -> Unit = {},
    val onNavBarStyleChange: (String) -> Unit = {},
    val onNavBarCompactModeChange: (Boolean) -> Unit = {},
    val onImmersiveLyricsChange: (Boolean) -> Unit = {},
    val onImmersiveLyricsTimeoutChange: (Long) -> Unit = {},
    val onLaunchTabChange: (String) -> Unit = {},
    val onLibraryNavigationModeChange: (String) -> Unit = {},
    val onKeepPlayingInBackgroundChange: (Boolean) -> Unit = {},
    val onBatteryOptimizationClick: () -> Unit = {},
    val onKeepScreenAwakeChange: (Boolean) -> Unit = {},
    val onReplayGainEnabledChange: (Boolean) -> Unit = {},
    val onReplayGainUseAlbumGainChange: (Boolean) -> Unit = {},
    val onResumeOnHeadsetReconnectChange: (Boolean) -> Unit = {},
    val onListenCountMinSecondsChange: (Int) -> Unit = {},
    val onListenCountMinPercentageChange: (Int) -> Unit = {},
    val onCrossfadeEnabledChange: (Boolean) -> Unit = {},
    val onCrossfadeDurationChange: (Int) -> Unit = {},
    val onSmartCrossfadeEnabledChange: (Boolean) -> Unit = {},
    val onPlaybackSpeedChange: (Float) -> Unit = {},
    val onAudioOutputModeChange: (AudioOutputMode) -> Unit = {},
    val onPersistentShuffleChange: (Boolean) -> Unit = {},
    val onShowQueueHistoryChange: (Boolean) -> Unit = {},
    val onFolderBackGestureChange: (Boolean) -> Unit = {},
    val onTapBackgroundClosesPlayerChange: (Boolean) -> Unit = {},
    val onMiniPlayerSwipeToSkipChange: (Boolean) -> Unit = {},
    val onAutoplayOnSkipChange: (Boolean) -> Unit = {},
    val onInsertAfterLatestChange: (Boolean) -> Unit = {},
    val onPreviousButtonBehaviorChange: (PreviousButtonBehavior) -> Unit = {},
    val onHapticsEnabledChange: (Boolean) -> Unit = {},
    val onDismissBackupInfo: () -> Unit = {},
    val onOpenExportDialog: () -> Unit = {},
    val onOpenImportFlow: () -> Unit = {},
    val onResetSetupFlow: () -> Unit = {},
    val onOpenRegenerateDailyMixDialog: () -> Unit = {},
    val onOpenRegenerateStatsDialog: () -> Unit = {},
    val onOpenRegenerateAllPalettesDialog: () -> Unit = {},
    val onOpenPaletteRegenerateSheet: () -> Unit = {},
    val onTriggerTestCrash: () -> Unit = {},
)

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalPermissionsApi::class
)
@Composable
fun SettingsCategoryScreen(
    categoryId: String,
    highlightKey: String? = null,
    navController: AppNavigator,
    playerViewModel: PlayerViewModel,
    settingsViewModel: SettingsViewModel = koinViewModel(),
    m3uSyncViewModel: M3uSyncViewModel = koinViewModel(),
    statsViewModel: io.github.raghavsatyadev.openplayer.presentation.viewmodel.StatsViewModel = koinViewModel(),
    smartMixViewModel: SmartMixViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    val category = SettingsCategory.fromId(categoryId) ?: return
    val context = LocalContext.current
    val toaster = rememberAppToaster()
    val syncFullRescanLabel = stringResource(Res.string.setcat_sync_full_rescan_label)
    val syncRebuildingLabel = stringResource(Res.string.sync_indicator_rebuilding)
    val msgFullRescanStarted = stringResource(Res.string.toast_full_rescan_started)
    val msgRebuildingDatabase = stringResource(Res.string.toast_rebuilding_database)
    val msgDailyMixRegenerationStarted = stringResource(Res.string.toast_daily_mix_regeneration_started)
    val msgStatsRegenerationStarted = stringResource(Res.string.toast_stats_regeneration_started)
    val msgBatteryAlreadyDisabled = stringResource(Res.string.setcat_toast_battery_already_disabled)
    val msgBatterySettingsUnavailable = stringResource(Res.string.setcat_toast_battery_settings_unavailable)
    
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val playbackSpeed by settingsViewModel.playbackSpeed.collectAsStateWithLifecycle()
    val listenCountRule by settingsViewModel.listenCountRule.collectAsStateWithLifecycle()
    val isSyncing by settingsViewModel.isSyncing.collectAsStateWithLifecycle()
    val syncProgress by settingsViewModel.syncProgress.collectAsStateWithLifecycle()
    val dataTransferProgress by settingsViewModel.dataTransferProgress.collectAsStateWithLifecycle()
    val m3uSyncState by m3uSyncViewModel.state.collectAsStateWithLifecycle()
    val paletteRegenerateTargets by playerViewModel.paletteRegenerationTargets.collectAsStateWithLifecycle()
    var refreshRequested by remember { mutableStateOf(false) }
    var syncRequestObservedRunning by remember { mutableStateOf(false) }
    var syncIndicatorLabel by remember { mutableStateOf<String?>(null) }
    var showRebuildDatabaseWarning by remember { mutableStateOf(false) }
    var showRegenerateDailyMixDialog by remember { mutableStateOf(false) }
    var showRegenerateStatsDialog by remember { mutableStateOf(false) }
    var showRegenerateAllPalettesDialog by remember { mutableStateOf(false) }
    var showExportDataDialog by remember { mutableStateOf(false) }
    var showImportFlow by remember { mutableStateOf(false) }
    var exportSections by remember { mutableStateOf(BackupSection.defaultSelection) }
    var importFileUri by remember { mutableStateOf<Uri?>(null) }
    var showExportEncryptionDialog by remember { mutableStateOf(false) }
    var exportPassphrase by remember { mutableStateOf<String?>(null) }

    val useFolderAlbumArt by settingsViewModel.useFolderAlbumArt.collectAsStateWithLifecycle()
    val onlineCoversEnabled by settingsViewModel.onlineCoversEnabled.collectAsStateWithLifecycle()
    val onlineCoversWifiOnly by settingsViewModel.onlineCoversWifiOnly.collectAsStateWithLifecycle()
    val onlineGenresEnabled by settingsViewModel.onlineGenresEnabled.collectAsStateWithLifecycle()
    val onlineGenresWifiOnly by settingsViewModel.onlineGenresWifiOnly.collectAsStateWithLifecycle()

    // Reading a cover image next to an audio file needs READ_MEDIA_IMAGES on API 33+;
    // READ_MEDIA_AUDIO covers audio files only. Older Android versions use the storage
    // permission also requested during setup; it may have been revoked since then.
    //
    // Request selected-photo access alongside full access on Android 14+. Without it Android's
    // compatibility mode reports a temporary full grant even when only selected photos are
    // readable. Folder discovery needs full access, so a partial grant leaves the setting off.
    val folderArtRefreshingMessage = stringResource(Res.string.setcat_folder_album_art_refreshing)
    val folderArtPermissionMessage =
        stringResource(Res.string.setcat_folder_album_art_permission_required)
    val enableFolderAlbumArt: () -> Unit = {
        settingsViewModel.setUseFolderAlbumArt(true)
        toaster.show(folderArtRefreshingMessage)
    }
    val folderArtPermissions = remember {
        io.github.raghavsatyadev.openplayer.utils.folderArtworkPermissions(Build.VERSION.SDK_INT)
    }
    val imagesPermissionState = rememberMultiplePermissionsState(folderArtPermissions) { grants ->
        if (grants[folderArtPermissions.first()] == true) {
            enableFolderAlbumArt()
        } else {
            toaster.show(folderArtPermissionMessage, long = true)
        }
    }
    // Shown as off when the permission is gone even though the preference is still true: the
    // feature genuinely is not working in that state, and tapping it re-requests access.
    val hasImagesPermission = imagesPermissionState.permissions.any {
        it.permission == folderArtPermissions.first() && it.status.isGranted
    }
    val onFolderAlbumArtToggled: (Boolean) -> Unit = { enabled ->
        when {
            !enabled -> settingsViewModel.setUseFolderAlbumArt(false)
            hasImagesPermission -> enableFolderAlbumArt()
            else -> imagesPermissionState.launchMultiplePermissionRequest()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            settingsViewModel.exportAppData(uri, exportSections, exportPassphrase)
        }
        exportPassphrase = null
    }

    val importFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            // Keep read access so the Recent Backups entry still opens after a restart.
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            importFileUri = uri
            settingsViewModel.inspectBackupFile(uri)
        }
    }

    val m3uFolderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) m3uSyncViewModel.selectFolder(uri)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(settingsViewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            settingsViewModel.dataTransferEvents.collectLatest { message ->
                toaster.show(message)
            }
        }
    }

    LaunchedEffect(m3uSyncViewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            m3uSyncViewModel.messages.collectLatest { message ->
                toaster.show(message, long = true)
            }
        }
    }

    LaunchedEffect(isSyncing, refreshRequested) {
        if (!refreshRequested) return@LaunchedEffect

        if (isSyncing) {
            syncRequestObservedRunning = true
        } else if (syncRequestObservedRunning) {
            toaster.show(getString(Res.string.toast_library_sync_finished))
            refreshRequested = false
            syncRequestObservedRunning = false
            syncIndicatorLabel = null
        }
    }

    var showPaletteRegenerateSheet by remember { mutableStateOf(false) }
    var isPaletteRegenerateRunning by remember { mutableStateOf(false) }
    var isPaletteBulkRegenerateRunning by remember { mutableStateOf(false) }
    var paletteBulkCompletedCount by remember { mutableStateOf(0) }
    var paletteBulkTotalCount by remember { mutableStateOf(0) }
    var paletteSongSearchQuery by remember { mutableStateOf("") }
    val paletteRegenerateSheetState = rememberModalSheetState(skipPartiallyExpanded = true)
    val isAnyPaletteRegenerateRunning = isPaletteRegenerateRunning || isPaletteBulkRegenerateRunning
    val filteredPaletteSongs = remember(paletteRegenerateTargets, paletteSongSearchQuery) {
        val query = paletteSongSearchQuery.trim()
        if (query.isBlank()) {
            paletteRegenerateTargets
        } else {
            paletteRegenerateTargets.filter { song ->
                song.title.contains(query, ignoreCase = true) ||
                    song.displayArtist.contains(query, ignoreCase = true) ||
                    song.album.contains(query, ignoreCase = true)
            }
        }.toImmutableList()
    }

    val useSmoothCorners by settingsViewModel.useSmoothCorners.collectAsStateWithLifecycle()
    val smartMixHistoryCleared = stringResource(Res.string.setcat_smart_mix_history_cleared)
    val callbacks = remember(
        settingsViewModel,
        m3uSyncViewModel,
        smartMixViewModel,
        navController,
        context,
        onBackClick,
    ) {
        SettingsCategoryCallbacks(
            onBackClick = onBackClick,
            onNavigate = { navController.navigateSafely(it) },
            onMinSongDurationChange = settingsViewModel::setMinSongDuration,
            onMinTracksPerAlbumChange = settingsViewModel::setMinTracksPerAlbum,
            onAlbumArtCacheLimitChange = settingsViewModel::setAlbumArtCacheLimitMb,
            onFullSyncLibrary = {
                if (!isSyncing) {
                    refreshRequested = true
                    syncRequestObservedRunning = false
                    syncIndicatorLabel = syncFullRescanLabel
                    toaster.show(msgFullRescanStarted)
                    settingsViewModel.fullSyncLibrary()
                }
            },
            onRequestRebuildDatabase = {
                if (!isSyncing) showRebuildDatabaseWarning = true
            },
            onAutoScanLrcFilesChange = settingsViewModel::setAutoScanLrcFiles,
            onFolderAlbumArtToggle = onFolderAlbumArtToggled,
            onOnlineCoversEnabledChange = settingsViewModel::setOnlineCoversEnabled,
            onOnlineCoversWifiOnlyChange = settingsViewModel::setOnlineCoversWifiOnly,
            onOnlineGenresEnabledChange = settingsViewModel::setOnlineGenresEnabled,
            onOnlineGenresWifiOnlyChange = settingsViewModel::setOnlineGenresWifiOnly,
            onM3uSyncToggle = { enabled ->
                if (enabled) m3uFolderPicker.launch(null) else m3uSyncViewModel.disable()
            },
            onM3uSyncNow = {
                if (!m3uSyncState.isSyncing) m3uSyncViewModel.syncNow()
            },
            onClearSmartMixHistory = {
                smartMixViewModel.clearHistory { toaster.show(smartMixHistoryCleared) }
            },
            onExternalLyricsChange = settingsViewModel::setExternalLyricsEnabled,
            onExternalArtistImagesChange = settingsViewModel::setExternalArtistImagesEnabled,
            onAppLanguageChange = {
                settingsViewModel.setAppLanguage(it)
                (context as? Activity)?.recreate()
            },
            onAppThemeModeChange = settingsViewModel::setAppThemeMode,
            onThemePresetChange = settingsViewModel::setThemePreset,
            onGlobalNowPlayingThemeChange = settingsViewModel::setGlobalNowPlayingThemeEnabled,
            onUseSmoothCornersChange = settingsViewModel::setUseSmoothCorners,
            onShowScrollbarChange = settingsViewModel::setShowScrollbar,
            onPlayerThemePreferenceChange = settingsViewModel::setPlayerThemePreference,
            onShowPlayerFileInfoChange = settingsViewModel::setShowPlayerFileInfo,
            onCarouselStyleChange = settingsViewModel::setCarouselStyle,
            onCollagePatternChange = settingsViewModel::setCollagePattern,
            onCollageAutoRotateChange = settingsViewModel::setCollageAutoRotate,
            onNavBarStyleChange = settingsViewModel::setNavBarStyle,
            onNavBarCompactModeChange = settingsViewModel::setNavBarCompactMode,
            onImmersiveLyricsChange = settingsViewModel::setImmersiveLyricsEnabled,
            onImmersiveLyricsTimeoutChange = settingsViewModel::setImmersiveLyricsTimeout,
            onLaunchTabChange = settingsViewModel::setLaunchTab,
            onLibraryNavigationModeChange = settingsViewModel::setLibraryNavigationMode,
            onKeepPlayingInBackgroundChange = settingsViewModel::setKeepPlayingInBackground,
            onBatteryOptimizationClick = {
                when {
                    isIgnoringBatteryOptimizations(context) -> toaster.show(msgBatteryAlreadyDisabled)
                    !openBatteryOptimizationSettings(context) -> toaster.show(msgBatterySettingsUnavailable)
                }
            },
            onKeepScreenAwakeChange = settingsViewModel::setKeepScreenAwakeWhilePlaying,
            onReplayGainEnabledChange = settingsViewModel::setReplayGainEnabled,
            onReplayGainUseAlbumGainChange = settingsViewModel::setReplayGainUseAlbumGain,
            onResumeOnHeadsetReconnectChange = settingsViewModel::setResumeOnHeadsetReconnect,
            onListenCountMinSecondsChange = settingsViewModel::setListenCountMinSeconds,
            onListenCountMinPercentageChange = settingsViewModel::setListenCountMinPercentage,
            onCrossfadeEnabledChange = settingsViewModel::setCrossfadeEnabled,
            onCrossfadeDurationChange = settingsViewModel::setCrossfadeDuration,
            onSmartCrossfadeEnabledChange = settingsViewModel::setSmartCrossfadeEnabled,
            onPlaybackSpeedChange = settingsViewModel::setPlaybackSpeed,
            onAudioOutputModeChange = settingsViewModel::setAudioOutputMode,
            onPersistentShuffleChange = settingsViewModel::setPersistentShuffleEnabled,
            onShowQueueHistoryChange = settingsViewModel::setShowQueueHistory,
            onFolderBackGestureChange = settingsViewModel::setFolderBackGestureNavigation,
            onTapBackgroundClosesPlayerChange = settingsViewModel::setTapBackgroundClosesPlayer,
            onMiniPlayerSwipeToSkipChange = settingsViewModel::setMiniPlayerSwipeToSkip,
            onAutoplayOnSkipChange = settingsViewModel::setAutoplayOnSkip,
            onInsertAfterLatestChange = settingsViewModel::setInsertAfterLatest,
            onPreviousButtonBehaviorChange = settingsViewModel::setPreviousButtonBehavior,
            onHapticsEnabledChange = settingsViewModel::setHapticsEnabled,
            onDismissBackupInfo = { settingsViewModel.setBackupInfoDismissed(true) },
            onOpenExportDialog = { showExportDataDialog = true },
            onOpenImportFlow = { showImportFlow = true },
            onResetSetupFlow = { settingsViewModel.resetSetupFlow() },
            onOpenRegenerateDailyMixDialog = { showRegenerateDailyMixDialog = true },
            onOpenRegenerateStatsDialog = { showRegenerateStatsDialog = true },
            onOpenRegenerateAllPalettesDialog = { showRegenerateAllPalettesDialog = true },
            onOpenPaletteRegenerateSheet = { showPaletteRegenerateSheet = true },
            onTriggerTestCrash = { settingsViewModel.triggerTestCrash() },
        )
    }

    SettingsCategoryScreenContent(
        category = category,
        highlightKey = highlightKey,
        uiState = uiState,
        useSmoothCorners = useSmoothCorners,
        playbackSpeed = playbackSpeed,
        listenCountRule = listenCountRule,
        isSyncing = isSyncing,
        syncProgress = syncProgress,
        syncIndicatorLabel = syncIndicatorLabel,
        m3uSyncState = m3uSyncState,
        useFolderAlbumArt = useFolderAlbumArt,
        hasImagesPermission = hasImagesPermission,
        onlineCoversEnabled = onlineCoversEnabled,
        onlineCoversWifiOnly = onlineCoversWifiOnly,
        onlineGenresEnabled = onlineGenresEnabled,
        onlineGenresWifiOnly = onlineGenresWifiOnly,
        exportSections = exportSections,
        paletteRegenerateTargetsCount = paletteRegenerateTargets.size,
        isPaletteBulkRegenerateRunning = isPaletteBulkRegenerateRunning,
        isAnyPaletteRegenerateRunning = isAnyPaletteRegenerateRunning,
        callbacks = callbacks,
        videoLibrarySettingsContent = { VideoLibrarySettings(highlightKey = it) },
        videoPlayerSettingsContent = { VideoPlayerSettings(highlightKey = it) },
        seekbarStyleSettingContent = { SeekbarStyleSetting(it) },
        searchTapModeSettingContent = { SearchTapModeSetting(it) },
    )

    val coroutineScope = rememberCoroutineScope()
    BackupTransferProgressDialogHost(progress = dataTransferProgress)

    if (showPaletteRegenerateSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                if (!isAnyPaletteRegenerateRunning) {
                    showPaletteRegenerateSheet = false
                    paletteSongSearchQuery = ""
                }
            },
            sheetState = paletteRegenerateSheetState
        ) {
            PaletteRegenerateSongSheetContent(
                songs = filteredPaletteSongs,
                isRunning = isPaletteRegenerateRunning,
                searchQuery = paletteSongSearchQuery,
                onSearchQueryChange = { paletteSongSearchQuery = it },
                onClearSearch = { paletteSongSearchQuery = "" },
                onSongClick = { song ->
                    if (isAnyPaletteRegenerateRunning) return@PaletteRegenerateSongSheetContent
                    isPaletteRegenerateRunning = true
                    coroutineScope.launch {
                        val success = playerViewModel.metadataEditor.forceRegenerateAlbumPaletteForSong(song)
                        isPaletteRegenerateRunning = false
                        if (success) {
                            showPaletteRegenerateSheet = false
                            paletteSongSearchQuery = ""
                            toaster.show(getString(Res.string.dialog_palette_regenerated, song.title))
                        } else {
                            toaster.show(getString(Res.string.dialog_palette_regenerate_failed, song.title))
                        }
                    }
                }
            )
        }
    }

    if (showRegenerateAllPalettesDialog) {
        AlertDialog(
            modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            icon = {
                Icon(
                    vectorResource(Res.drawable.rounded_style_24),
                    null,
                    tint = if (isPaletteBulkRegenerateRunning) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                )
            },
            title = {
                Text(
                    if (isPaletteBulkRegenerateRunning) {
                        stringResource(Res.string.dialog_regenerating_palettes_title)
                    } else {
                        stringResource(Res.string.dialog_regenerate_palettes_title)
                    }
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isPaletteBulkRegenerateRunning) {
                            stringResource(Res.string.dialog_regenerate_palettes_progress_body, paletteBulkTotalCount)
                        } else {
                            stringResource(Res.string.dialog_regenerate_palettes_confirm_body, paletteRegenerateTargets.size)
                        }
                    )

                    if (isPaletteBulkRegenerateRunning) {
                        val progress = if (paletteBulkTotalCount > 0) {
                            paletteBulkCompletedCount.toFloat() / paletteBulkTotalCount.toFloat()
                        } else {
                            0f
                        }

                        LinearWavyProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )

                        Text(
                            text = stringResource(Res.string.dialog_palette_progress_format, paletteBulkCompletedCount, paletteBulkTotalCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            onDismissRequest = {
                if (!isPaletteBulkRegenerateRunning) {
                    showRegenerateAllPalettesDialog = false
                }
            },
            confirmButton = {
                if (isPaletteBulkRegenerateRunning) {
                    TextButton(
                        onClick = {},
                        enabled = false
                    ) {
                        Text(stringResource(Res.string.working_ellipsis), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                } else {
                    TextButton(
                        onClick = {
                            isPaletteBulkRegenerateRunning = true
                            paletteBulkCompletedCount = 0
                            paletteBulkTotalCount = paletteRegenerateTargets.size

                            coroutineScope.launch {
                                var successCount = 0
                                paletteRegenerateTargets.forEachIndexed { index, song ->
                                    if (playerViewModel.metadataEditor.forceRegenerateAlbumPaletteForSong(song)) {
                                        successCount++
                                    }
                                    paletteBulkCompletedCount = index + 1
                                }

                                isPaletteBulkRegenerateRunning = false
                                showRegenerateAllPalettesDialog = false

                                val totalCount = paletteRegenerateTargets.size
                                toaster.show(
                                    if (successCount == totalCount) {
                                        getString(Res.string.toast_regenerated_palettes_all, successCount)
                                    } else {
                                        getString(Res.string.toast_regenerated_palettes_partial, successCount, totalCount)
                                    },
                                    long = true
                                )
                            }
                        }
                    ) {
                        Text(stringResource(Res.string.dialog_regenerate))
                    }
                }
            },
            dismissButton = {
                if (!isPaletteBulkRegenerateRunning) {
                    TextButton(
                        onClick = { showRegenerateAllPalettesDialog = false }
                    ) {
                        Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        )
    }

    if (showRebuildDatabaseWarning) {
        AlertDialog(
            modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            icon = { Icon(vectorResource(Res.drawable.rounded_warning_24), null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(Res.string.dialog_rebuild_database_title)) },
            text = { Text(stringResource(Res.string.dialog_rebuild_database_message)) },
            onDismissRequest = { showRebuildDatabaseWarning = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRebuildDatabaseWarning = false
                        refreshRequested = true
                        syncRequestObservedRunning = false
                        syncIndicatorLabel = syncRebuildingLabel
                        toaster.show(msgRebuildingDatabase)
                        settingsViewModel.rebuildDatabase()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(Res.string.rebuild))
                }
            },
            dismissButton = { TextButton(onClick = { showRebuildDatabaseWarning = false }) { Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis) } }
        )
    }

    if (showRegenerateDailyMixDialog) {
        AlertDialog(
            modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            icon = { Icon(painterResource(Res.drawable.rounded_instant_mix_24), null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(Res.string.dialog_regenerate_daily_mix_title)) },
            text = { Text(stringResource(Res.string.dialog_regenerate_daily_mix_body)) },
            onDismissRequest = { showRegenerateDailyMixDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRegenerateDailyMixDialog = false
                        playerViewModel.forceUpdateDailyMix()
                        toaster.show(msgDailyMixRegenerationStarted)
                    }
                ) {
                    Text(stringResource(Res.string.dialog_regenerate), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            dismissButton = { TextButton(onClick = { showRegenerateDailyMixDialog = false }) { Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis) } }
        )
    }

    if (showRegenerateStatsDialog) {
        AlertDialog(
            modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            icon = { Icon(painterResource(Res.drawable.rounded_monitoring_24), null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(stringResource(Res.string.dialog_regenerate_stats_title)) },
            text = { Text(stringResource(Res.string.dialog_regenerate_stats_body)) },
            onDismissRequest = { showRegenerateStatsDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRegenerateStatsDialog = false
                        statsViewModel.forceRegenerateStats()
                        toaster.show(msgStatsRegenerationStarted)
                    }
                ) {
                    Text(stringResource(Res.string.dialog_regenerate), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            dismissButton = { TextButton(onClick = { showRegenerateStatsDialog = false }) { Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis) } }
        )
    }

    if (showExportDataDialog) {
        BackupSectionSelectionDialog(
            operation = BackupOperationType.EXPORT,
            title = stringResource(Res.string.setcat_export_backup_title),
            supportingText = stringResource(Res.string.backup_dialog_supporting_export),
            selectedSections = exportSections,
            confirmLabel = stringResource(Res.string.backup_confirm_export_pxpl),
            inProgress = uiState.isDataTransferInProgress,
            onDismiss = { showExportDataDialog = false },
            onSelectionChanged = { exportSections = it },
            onConfirm = {
                showExportDataDialog = false
                showExportEncryptionDialog = true
            }
        )
    }

    if (showExportEncryptionDialog) {
        BackupEncryptionDialog(
            onDismiss = { showExportEncryptionDialog = false },
            onConfirm = { passphrase ->
                showExportEncryptionDialog = false
                exportPassphrase = passphrase
                coroutineScope.launch {
                    val fileName = getString(Res.string.backup_file_name_format, System.currentTimeMillis())
                    exportLauncher.launch(fileName)
                }
            }
        )
    }

    val pendingEncryptedUri = uiState.pendingEncryptedBackupUri
    if (pendingEncryptedUri != null) {
        BackupPasswordPromptDialog(
            wrongPassword = uiState.wrongBackupPassword,
            isInspecting = uiState.isInspectingBackup,
            onDismiss = { settingsViewModel.dismissEncryptedBackupPrompt() },
            onConfirm = { password ->
                settingsViewModel.inspectBackupFile(Uri.parse(pendingEncryptedUri), password)
            }
        )
    }

    if (showImportFlow) {
        val restorePlan = uiState.restorePlan
        if (restorePlan != null && importFileUri != null) {
            ImportModuleSelectionDialog(
                plan = restorePlan,
                inProgress = uiState.isDataTransferInProgress,
                onDismiss = {
                    showImportFlow = false
                    importFileUri = null
                    settingsViewModel.clearRestorePlan()
                },
                onBack = {
                    importFileUri = null
                    settingsViewModel.clearRestorePlan()
                },
                onSelectionChanged = { settingsViewModel.updateRestorePlanSelection(it) },
                onConfirm = {
                    settingsViewModel.restoreFromPlan(importFileUri!!)
                    showImportFlow = false
                    importFileUri = null
                }
            )
        } else {
            ImportFileSelectionDialog(
                backupHistory = uiState.backupHistory,
                isInspecting = uiState.isInspectingBackup,
                onDismiss = {
                    showImportFlow = false
                    importFileUri = null
                    settingsViewModel.clearRestorePlan()
                },
                onBrowseFile = { importFilePicker.launch(arrayOf("*/*")) },
                onHistoryItemSelected = { entry ->
                    val uri = entry.uri.toUri()
                    importFileUri = uri
                    settingsViewModel.inspectBackupFile(uri)
                },
                onRemoveHistoryEntry = { settingsViewModel.removeBackupHistoryEntry(it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SettingsCategoryScreenContent(
    category: SettingsCategory,
    highlightKey: String? = null,
    uiState: io.github.raghavsatyadev.openplayer.presentation.viewmodel.SettingsUiState,
    useSmoothCorners: Boolean = true,
    playbackSpeed: Float = 1f,
    listenCountRule: io.github.raghavsatyadev.openplayer.data.history.ListenCountRule =
        io.github.raghavsatyadev.openplayer.data.history.ListenCountRule(),
    isSyncing: Boolean = false,
    syncProgress: io.github.raghavsatyadev.openplayer.data.worker.SyncProgress =
        io.github.raghavsatyadev.openplayer.data.worker.SyncProgress(),
    syncIndicatorLabel: String? = null,
    m3uSyncState: io.github.raghavsatyadev.openplayer.data.playlist.M3uSyncState =
        io.github.raghavsatyadev.openplayer.data.playlist.M3uSyncState(),
    useFolderAlbumArt: Boolean = false,
    hasImagesPermission: Boolean = true,
    onlineCoversEnabled: Boolean = false,
    onlineCoversWifiOnly: Boolean = true,
    onlineGenresEnabled: Boolean = false,
    onlineGenresWifiOnly: Boolean = true,
    exportSections: Set<BackupSection> = BackupSection.defaultSelection,
    paletteRegenerateTargetsCount: Int = 0,
    isPaletteBulkRegenerateRunning: Boolean = false,
    isAnyPaletteRegenerateRunning: Boolean = false,
    callbacks: SettingsCategoryCallbacks = SettingsCategoryCallbacks(),
    videoLibrarySettingsContent: @Composable (highlightKey: String?) -> Unit = {},
    videoPlayerSettingsContent: @Composable (highlightKey: String?) -> Unit = {},
    seekbarStyleSettingContent: @Composable (highlightKey: String?) -> Unit = {},
    searchTapModeSettingContent: @Composable (highlightKey: String?) -> Unit = {},
) {
    var minSongDurationDraft by remember(uiState.minSongDuration) {
        mutableStateOf(uiState.minSongDuration.toFloat())
    }
    var pendingMinSongDuration by remember { mutableStateOf<Int?>(null) }
    var minTracksPerAlbumDraft by remember(uiState.minTracksPerAlbum) {
        mutableStateOf(uiState.minTracksPerAlbum.toFloat())
    }
    var albumArtCacheLimitDraft by remember(uiState.albumArtCacheLimitMb) {
        mutableStateOf(uiState.albumArtCacheLimitMb.toFloat())
    }
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    
    val categoryTitle = stringResource(category.titleRes)
    val isLongTitle = categoryTitle.length > 13
    
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val minTopBarHeight = 64.dp + statusBarHeight
    val maxTopBarHeight = if (isLongTitle) 200.dp else 180.dp

    val minTopBarHeightPx = with(density) { minTopBarHeight.toPx() }
    val maxTopBarHeightPx = with(density) { maxTopBarHeight.toPx() }
    
    val titleMaxLines = if (isLongTitle) 2 else 1

    val topBarHeight = remember(maxTopBarHeightPx) { Animatable(maxTopBarHeightPx) }
    var collapseFraction by remember { mutableStateOf(0f) }

    LaunchedEffect(topBarHeight.value, maxTopBarHeightPx) {
        collapseFraction =
                1f -
                        ((topBarHeight.value - minTopBarHeightPx) /
                                        (maxTopBarHeightPx - minTopBarHeightPx))
                                .coerceIn(0f, 1f)
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val isScrollingDown = delta < 0

                if (!isScrollingDown &&
                                (lazyListState.firstVisibleItemIndex > 0 ||
                                        lazyListState.firstVisibleItemScrollOffset > 0)
                ) {
                    return Offset.Zero
                }

                val previousHeight = topBarHeight.value
                val newHeight =
                        (previousHeight + delta).coerceIn(minTopBarHeightPx, maxTopBarHeightPx)
                val consumed = newHeight - previousHeight

                if (consumed.roundToInt() != 0) {
                    coroutineScope.launch { topBarHeight.snapTo(newHeight) }
                }

                val canConsumeScroll = !(isScrollingDown && newHeight == minTopBarHeightPx)
                return if (canConsumeScroll) Offset(0f, consumed) else Offset.Zero
            }
        }
    }

    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (!lazyListState.isScrollInProgress) {
            val shouldExpand = topBarHeight.value > (minTopBarHeightPx + maxTopBarHeightPx) / 2
            val canExpand =
                    lazyListState.firstVisibleItemIndex == 0 &&
                            lazyListState.firstVisibleItemScrollOffset == 0

            val targetValue =
                    if (shouldExpand && canExpand) maxTopBarHeightPx else minTopBarHeightPx

            if (topBarHeight.value != targetValue) {
                coroutineScope.launch {
                    topBarHeight.animateTo(targetValue, spring(stiffness = Spring.StiffnessMedium))
                }
            }
        }
    }

    Box(
        modifier =
            Modifier.nestedScroll(nestedScrollConnection).fillMaxSize()
    ) {
        val currentTopBarHeightDp = with(density) { topBarHeight.value.toDp() }
        
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = currentTopBarHeightDp + 8.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = MiniPlayerHeight + MiniPlayerBottomSpacer +
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
            )
        ) {
            item {
               Column(
                    modifier = Modifier.background(Color.Transparent)
               ) {
                    when (category) {
                        SettingsCategory.LIBRARY -> {
                            SettingsSubsection(title = stringResource(Res.string.setcat_library_structure)) {
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_excluded_directories_title),
                                    subtitle = stringResource(Res.string.setcat_excluded_directories_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_folder_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), stringResource(Res.string.cd_open), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    modifier = Modifier.settingHighlight("item_library_excluded_directories", highlightKey),
                                    onClick = { callbacks.onNavigate(Screen.ExcludedDirectories) }
                                )
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_artists_title),
                                    subtitle = stringResource(Res.string.setcat_artists_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_person_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), stringResource(Res.string.cd_open), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    modifier = Modifier.settingHighlight("item_library_artists", highlightKey),
                                    onClick = { callbacks.onNavigate(Screen.ArtistSettings()) }
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setting_videos_section)) {
                                videoLibrarySettingsContent(highlightKey)
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_filtering)) {
                                SliderSettingsItem(
                                    label = stringResource(Res.string.setcat_min_song_duration),
                                    value = minSongDurationDraft,
                                    valueRange = 0f..120000f,
                                    steps = 23,
                                    onValueChange = { minSongDurationDraft = it },
                                    onValueChangeFinished = {
                                        val selectedDuration = minSongDurationDraft.toInt()
                                        if (selectedDuration > uiState.minSongDuration) {
                                            pendingMinSongDuration = selectedDuration
                                        } else if (selectedDuration != uiState.minSongDuration) {
                                            callbacks.onMinSongDurationChange(selectedDuration)
                                        }
                                    },
                                    valueText = { value -> "${(value / 1000).toInt()}s" },
                                    supportingText = stringResource(Res.string.hide_songs_deletes_user_data_warning),
                                    modifier = Modifier.settingHighlight("item_library_min_duration", highlightKey)
                                )
                                pendingMinSongDuration?.let { candidateDuration ->
                                    AlertDialog(
                                        onDismissRequest = {
                                            pendingMinSongDuration = null
                                            minSongDurationDraft = uiState.minSongDuration.toFloat()
                                        },
                                        title = { Text(stringResource(Res.string.hide_songs_confirm_title)) },
                                        text = { Text(stringResource(Res.string.hide_songs_deletes_user_data_warning)) },
                                        confirmButton = {
                                            TextButton(
                                                onClick = {
                                                    pendingMinSongDuration = null
                                                    callbacks.onMinSongDurationChange(candidateDuration)
                                                }
                                            ) {
                                                Text(stringResource(Res.string.hide_songs_confirm_action))
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(
                                                onClick = {
                                                    pendingMinSongDuration = null
                                                    minSongDurationDraft = uiState.minSongDuration.toFloat()
                                                }
                                            ) {
                                                Text(stringResource(Res.string.cancel))
                                            }
                                        }
                                    )
                                }
                                SliderSettingsItem(
                                    label = stringResource(Res.string.setcat_min_tracks_per_album),
                                    value = minTracksPerAlbumDraft,
                                    valueRange = 1f..5f,
                                    steps = 3,
                                    onValueChange = { minTracksPerAlbumDraft = it },
                                    onValueChangeFinished = {
                                        val selectedTracks = minTracksPerAlbumDraft.toInt()
                                        if (selectedTracks != uiState.minTracksPerAlbum) {
                                            callbacks.onMinTracksPerAlbumChange(selectedTracks)
                                        }
                                    },
                                    valueText = { value -> "${value.toInt()}" },
                                    modifier = Modifier.settingHighlight("item_library_min_tracks", highlightKey)
                                )
                                SliderSettingsItem(
                                    label = stringResource(Res.string.setcat_album_art_cache_limit),
                                    value = albumArtCacheLimitDraft,
                                    valueRange = 50f..1500f,
                                    steps = 28,
                                    onValueChange = { albumArtCacheLimitDraft = it },
                                    onValueChangeFinished = {
                                        val selectedLimit = albumArtCacheLimitDraft.toInt()
                                        if (selectedLimit != uiState.albumArtCacheLimitMb) {
                                            callbacks.onAlbumArtCacheLimitChange(selectedLimit)
                                        }
                                    },
                                    valueText = { value -> "${value.toInt()} MB" },
                                    modifier = Modifier.settingHighlight("item_library_album_art_cache", highlightKey)
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_sync_scanning)) {
                                Box(modifier = Modifier.settingHighlight("item_library_refresh", highlightKey)) {
                                RefreshLibraryItem(
                                    isSyncing = isSyncing,
                                    syncProgress = syncProgress,
                                    activeOperationLabel = if (isSyncing) syncIndicatorLabel else null,
                                    onFullSync = callbacks.onFullSyncLibrary,
                                    onRebuild = callbacks.onRequestRebuildDatabase
                                )
                                }
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_auto_scan_lrc_title),
                                    subtitle = stringResource(Res.string.setcat_auto_scan_lrc_subtitle),
                                    checked = uiState.autoScanLrcFiles,
                                    onCheckedChange = callbacks.onAutoScanLrcFilesChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_folder_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_library_auto_scan_lrc", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_folder_album_art_title),
                                    subtitle = stringResource(Res.string.setcat_folder_album_art_subtitle),
                                    checked = useFolderAlbumArt && hasImagesPermission,
                                    onCheckedChange = callbacks.onFolderAlbumArtToggle,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_image_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_library_folder_album_art", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_online_covers_title),
                                    subtitle = stringResource(Res.string.setcat_online_covers_subtitle),
                                    checked = onlineCoversEnabled,
                                    onCheckedChange = callbacks.onOnlineCoversEnabledChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_public_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_library_online_covers", highlightKey)
                                )
                                if (onlineCoversEnabled) {
                                    SwitchSettingItem(
                                        title = stringResource(Res.string.setcat_online_covers_wifi_title),
                                        subtitle = stringResource(Res.string.setcat_online_covers_wifi_subtitle),
                                        checked = onlineCoversWifiOnly,
                                        onCheckedChange = callbacks.onOnlineCoversWifiOnlyChange,
                                        leadingIcon = { Icon(vectorResource(Res.drawable.rounded_public_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                        modifier = Modifier.settingHighlight("item_library_online_covers_wifi", highlightKey)
                                    )
                                }
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_online_genres_title),
                                    subtitle = stringResource(Res.string.setcat_online_genres_subtitle),
                                    checked = onlineGenresEnabled,
                                    onCheckedChange = callbacks.onOnlineGenresEnabledChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_public_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_library_online_genres", highlightKey)
                                )
                                if (onlineGenresEnabled) {
                                    SwitchSettingItem(
                                        title = stringResource(Res.string.setcat_online_covers_wifi_title),
                                        subtitle = stringResource(Res.string.setcat_online_genres_wifi_subtitle),
                                        checked = onlineGenresWifiOnly,
                                        onCheckedChange = callbacks.onOnlineGenresWifiOnlyChange,
                                        leadingIcon = { Icon(vectorResource(Res.drawable.rounded_public_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                        modifier = Modifier.settingHighlight("item_library_online_genres_wifi", highlightKey)
                                    )
                                }
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_find_duplicates_title),
                                    subtitle = stringResource(Res.string.setcat_find_duplicates_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_folder_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), stringResource(Res.string.cd_open), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    modifier = Modifier.settingHighlight("item_library_find_duplicates", highlightKey),
                                    onClick = { callbacks.onNavigate(Screen.Duplicates()) }
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_m3u_sync_section)) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_m3u_sync_title),
                                    subtitle = if (m3uSyncState.enabled) {
                                        val folder = remember(m3uSyncState.treeUri) {
                                            m3uSyncState.treeUri
                                                ?.let(Uri::parse)
                                                ?.lastPathSegment
                                                ?.substringAfterLast(':')
                                                .orEmpty()
                                        }
                                        stringResource(Res.string.setcat_m3u_sync_enabled_subtitle,
                                            folder.ifBlank { stringResource(Res.string.setcat_m3u_sync_selected_folder) },
                                        )
                                    } else {
                                        stringResource(Res.string.setcat_m3u_sync_disabled_subtitle)
                                    },
                                    checked = m3uSyncState.enabled,
                                    onCheckedChange = callbacks.onM3uSyncToggle,
                                    leadingIcon = {
                                        Icon(
                                            vectorResource(Res.drawable.rounded_folder_24),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                        )
                                    },
                                    modifier = Modifier.settingHighlight("item_library_m3u_sync", highlightKey),
                                )
                                if (m3uSyncState.enabled) {
                                    SettingsItem(
                                        title = stringResource(Res.string.setcat_m3u_sync_now_title),
                                        subtitle = when {
                                            m3uSyncState.error != null -> m3uSyncState.error.orEmpty()
                                            m3uSyncState.lastReport != null -> {
                                                val report = m3uSyncState.lastReport!!
                                                stringResource(Res.string.setcat_m3u_sync_result,
                                                    report.changed,
                                                    report.conflicts.size,
                                                    report.unresolvedEntries,
                                                )
                                            }
                                            else -> stringResource(Res.string.setcat_m3u_sync_now_subtitle)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                vectorResource(Res.drawable.rounded_history_24),
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                            )
                                        },
                                        trailingIcon = {
                                            if (m3uSyncState.isSyncing) {
                                                LoadingIndicator(modifier = Modifier.size(20.dp))
                                            }
                                        },
                                        modifier = Modifier.settingHighlight(
                                            "item_library_m3u_sync_now",
                                            highlightKey,
                                        ),
                                        onClick = callbacks.onM3uSyncNow,
                                    )
                                }
                            }

                            SettingsSubsection(title = stringResource(Res.string.mix_title)) {
                                ActionSettingsItem(
                                    title = stringResource(Res.string.setcat_smart_mix_history_title),
                                    subtitle = stringResource(Res.string.setcat_smart_mix_history_subtitle),
                                    icon = { Icon(vectorResource(Res.drawable.rounded_history_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    primaryActionLabel = stringResource(Res.string.setcat_smart_mix_history_action),
                                    onPrimaryAction = callbacks.onClearSmartMixHistory,
                                    modifier = Modifier.settingHighlight("item_library_smart_mix_history", highlightKey)
                                )
                            }

                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_online_services),
                                addBottomSpace = false
                            ) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_external_lyrics_title),
                                    subtitle = stringResource(Res.string.setcat_external_lyrics_subtitle),
                                    checked = uiState.externalLyricsEnabled,
                                    onCheckedChange = callbacks.onExternalLyricsChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_lyrics_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_library_external_lyrics", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_external_artist_images_title),
                                    subtitle = stringResource(Res.string.setcat_external_artist_images_subtitle),
                                    checked = uiState.externalArtistImagesEnabled,
                                    onCheckedChange = callbacks.onExternalArtistImagesChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_artist_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_library_external_artist_images", highlightKey)
                                )
                            }

                        }
                        SettingsCategory.APPEARANCE -> {
                            SettingsSubsection(title = stringResource(Res.string.setcat_global_theme)) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_app_language_label),
                                    description = stringResource(Res.string.setcat_app_language_desc),
                                    options = AppLanguage.getLanguageOptions(),
                                    selectedKey = uiState.appLanguageTag,
                                    onSelectionChanged = callbacks.onAppLanguageChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_language_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_app_language", highlightKey)
                                )
                                // Dark/Light switch; the circular reveal starts at the switch thumb.
                                ExpressiveThemeSwitchRow(
                                    mode = uiState.appThemeMode,
                                    onModeChange = callbacks.onAppThemeModeChange,
                                    title = stringResource(Res.string.setcat_app_theme_label),
                                    lightLabel = stringResource(Res.string.setup_theme_light_title),
                                    darkLabel = stringResource(Res.string.setup_theme_dark_title),
                                    leading = { Icon(vectorResource(Res.drawable.rounded_light_mode_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_app_theme", highlightKey)
                                )
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_theme_preset_label),
                                    description = stringResource(Res.string.setcat_theme_preset_desc),
                                    options = mapOf(
                                        ThemePreset.DEFAULT to stringResource(Res.string.setcat_theme_preset_default),
                                        ThemePreset.AMOLED to stringResource(Res.string.setcat_theme_preset_amoled)
                                    ),
                                    selectedKey = uiState.themePreset,
                                    onSelectionChanged = callbacks.onThemePresetChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_contrast_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_theme_preset", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_global_now_playing_theme_title),
                                    subtitle = stringResource(Res.string.setcat_global_now_playing_theme_subtitle),
                                    checked = uiState.globalNowPlayingThemeEnabled,
                                    onCheckedChange = callbacks.onGlobalNowPlayingThemeChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_play_circle_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_global_now_playing_theme", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_smooth_corners_title),
                                    subtitle = stringResource(Res.string.setcat_smooth_corners_subtitle),
                                    checked = useSmoothCorners,
                                    onCheckedChange = callbacks.onUseSmoothCornersChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_rounded_corner_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_smooth_corners", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_show_scrollbar_title),
                                    subtitle = stringResource(Res.string.setcat_show_scrollbar_subtitle),
                                    checked = uiState.showScrollbar,
                                    onCheckedChange = callbacks.onShowScrollbarChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_unfold_more_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_show_scrollbar", highlightKey)
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_now_playing)) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_player_theme_label),
                                    description = stringResource(Res.string.setcat_player_theme_desc),
                                    options = mapOf(
                                        ThemePreference.ALBUM_ART to stringResource(Res.string.setcat_player_theme_album_art),
                                        ThemePreference.DYNAMIC to stringResource(Res.string.setcat_player_theme_dynamic)
                                    ),
                                    selectedKey = uiState.playerThemePreference,
                                    onSelectionChanged = callbacks.onPlayerThemePreferenceChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_play_circle_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_player_theme", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_show_player_file_info_title),
                                    subtitle = stringResource(Res.string.setcat_show_player_file_info_subtitle),
                                    checked = uiState.showPlayerFileInfo,
                                    onCheckedChange = callbacks.onShowPlayerFileInfoChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_attach_file_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_show_player_file_info", highlightKey)
                                )
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_album_art_palette_title),
                                    subtitle = stringResource(Res.string.setcat_album_art_palette_subtitle, uiState.albumArtPaletteStyle.label),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_style_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    onClick = { callbacks.onNavigate(Screen.PaletteStyle()) }
                                )
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_carousel_style_label),
                                    description = stringResource(Res.string.setcat_carousel_style_desc),
                                    options = mapOf(
                                        CarouselStyle.NO_PEEK to stringResource(Res.string.setcat_carousel_no_peek),
                                        CarouselStyle.ONE_PEEK to stringResource(Res.string.setcat_carousel_one_peek)
                                    ),
                                    selectedKey = uiState.carouselStyle,
                                    onSelectionChanged = callbacks.onCarouselStyleChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_view_carousel_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_carousel_style", highlightKey)
                                )
                                seekbarStyleSettingContent(highlightKey)
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_home_collage)) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_collage_pattern_label),
                                    description = stringResource(Res.string.setcat_collage_pattern_desc),
                                    options = CollagePattern.entries.associate { it.storageKey to stringResource(it.labelRes) },
                                    selectedKey = uiState.collagePattern.storageKey,
                                    onSelectionChanged = { key ->
                                        callbacks.onCollagePatternChange(CollagePattern.fromStorageKey(key))
                                    },
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_view_column_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_collage_pattern", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_auto_rotate_patterns_title),
                                    subtitle = stringResource(Res.string.setcat_auto_rotate_patterns_subtitle),
                                    checked = uiState.collageAutoRotate,
                                    onCheckedChange = callbacks.onCollageAutoRotateChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_shuffle_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_collage_auto_rotate", highlightKey)
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_navigation_bar)) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_navbar_style_label),
                                    description = stringResource(Res.string.setcat_navbar_style_desc),
                                    options = mapOf(
                                        NavBarStyle.DEFAULT to stringResource(Res.string.setcat_navbar_style_default),
                                        NavBarStyle.FULL_WIDTH to stringResource(Res.string.setcat_navbar_style_full_width)
                                    ),
                                    selectedKey = uiState.navBarStyle,
                                    onSelectionChanged = callbacks.onNavBarStyleChange,
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_style_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_navbar_style", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_compact_mode_title),
                                    subtitle = stringResource(Res.string.setcat_compact_mode_subtitle),
                                    checked = uiState.navBarCompactMode,
                                    onCheckedChange = callbacks.onNavBarCompactModeChange,
                                    leadingIcon = {
                                        Icon(
                                            painterResource(Res.drawable.rounded_view_week_24),
                                            null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    },
                                    modifier = Modifier.settingHighlight("item_appearance_navbar_compact", highlightKey)
                                )
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_navbar_corner_title),
                                    subtitle = stringResource(Res.string.setcat_navbar_corner_subtitle),
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_rounded_corner_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    onClick = { callbacks.onNavigate(Screen.NavBarCrRad()) }
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_lyrics_screen)) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_immersive_lyrics_title),
                                    subtitle = stringResource(Res.string.setcat_immersive_lyrics_subtitle),
                                    checked = uiState.immersiveLyricsEnabled,
                                    onCheckedChange = callbacks.onImmersiveLyricsChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_lyrics_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_immersive_lyrics", highlightKey)
                                )

                                if (uiState.immersiveLyricsEnabled) {
                                    ThemeSelectorItem(
                                        label = stringResource(Res.string.setcat_auto_hide_delay_label),
                                        description = stringResource(Res.string.setcat_auto_hide_delay_desc),
                                        options = mapOf(
                                            "3000" to stringResource(Res.string.setcat_lyrics_delay_3s),
                                            "4000" to stringResource(Res.string.setcat_lyrics_delay_4s),
                                            "5000" to stringResource(Res.string.setcat_lyrics_delay_5s),
                                            "6000" to stringResource(Res.string.setcat_lyrics_delay_6s)
                                        ),
                                        selectedKey = uiState.immersiveLyricsTimeout.toString(),
                                        onSelectionChanged = { callbacks.onImmersiveLyricsTimeoutChange(it.toLong()) },
                                        leadingIcon = { Icon(vectorResource(Res.drawable.rounded_timer_filled_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                        modifier = Modifier.settingHighlight("item_appearance_lyrics_auto_hide_delay", highlightKey)
                                    )
                                }
                            }

                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_app_navigation_section),
                                addBottomSpace = false
                            ) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_default_tab_label),
                                    description = stringResource(Res.string.setcat_default_tab_desc),
                                    options = mapOf(
                                        LaunchTab.HOME to stringResource(Res.string.tab_home),
                                        LaunchTab.SEARCH to stringResource(Res.string.search),
                                        LaunchTab.LIBRARY to stringResource(Res.string.tab_library),
                                    ),
                                    selectedKey = uiState.launchTab,
                                    onSelectionChanged = callbacks.onLaunchTabChange,
                                    leadingIcon = { Icon(androidx.compose.ui.res.painterResource(R.drawable.tab_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_default_tab", highlightKey)
                                )
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_library_navigation_label),
                                    description = stringResource(Res.string.setcat_library_navigation_desc),
                                    options = mapOf(
                                        LibraryNavigationMode.TAB_ROW to stringResource(Res.string.setcat_library_nav_tab_row),
                                        LibraryNavigationMode.COMPACT_PILL to stringResource(Res.string.setcat_library_nav_compact_pill)
                                    ),
                                    selectedKey = uiState.libraryNavigationMode,
                                    onSelectionChanged = callbacks.onLibraryNavigationModeChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_library_music_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_appearance_library_navigation", highlightKey)
                                )
                            }
                        }
                        SettingsCategory.PLAYBACK -> {
                            SettingsSubsection(title = stringResource(Res.string.setcat_background_playback)) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_keep_playing_label),
                                    description = stringResource(Res.string.setcat_keep_playing_desc),
                                    options = mapOf("true" to stringResource(Res.string.label_on), "false" to stringResource(Res.string.label_off)),
                                    selectedKey = if (uiState.keepPlayingInBackground) "true" else "false",
                                    onSelectionChanged = { callbacks.onKeepPlayingInBackgroundChange(it.toBoolean()) },
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_music_note_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_keep_playing", highlightKey)
                                )
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_battery_optimization_title),
                                    subtitle = stringResource(Res.string.setcat_battery_optimization_subtitle),
                                    onClick = callbacks.onBatteryOptimizationClick,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_all_inclusive_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_battery_optimization", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_keep_screen_awake_title),
                                    subtitle = stringResource(Res.string.setcat_keep_screen_awake_subtitle),
                                    checked = uiState.keepScreenAwakeWhilePlaying,
                                    onCheckedChange = callbacks.onKeepScreenAwakeChange,
                                    leadingIcon = {
                                        Icon(
                                            vectorResource(Res.drawable.rounded_light_mode_24),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                        )
                                    },
                                    modifier = Modifier.settingHighlight(
                                        "item_playback_keep_screen_awake",
                                        highlightKey,
                                    ),
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_replaygain_section)) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_replaygain_enable_title),
                                    subtitle = stringResource(Res.string.setcat_replaygain_enable_subtitle),
                                    checked = uiState.replayGainEnabled,
                                    onCheckedChange = callbacks.onReplayGainEnabledChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_volume_down_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_replaygain", highlightKey)
                                )
                                AnimatedVisibility(
                                    visible = uiState.replayGainEnabled,
                                    enter = expandVertically(animationSpec = spring(dampingRatio = 0.8f, stiffness = 400f)) + fadeIn(animationSpec = spring(stiffness = 400f)),
                                    exit = shrinkVertically(animationSpec = spring(stiffness = 500f)) + fadeOut(animationSpec = spring(stiffness = 500f))
                                ) {
                                    ThemeSelectorItem(
                                        label = stringResource(Res.string.setcat_gain_mode_label),
                                        description = stringResource(Res.string.setcat_gain_mode_desc),
                                        options = mapOf("track" to stringResource(Res.string.setcat_gain_mode_track), "album" to stringResource(Res.string.setcat_gain_mode_album)),
                                        selectedKey = if (uiState.replayGainUseAlbumGain) "album" else "track",
                                        onSelectionChanged = { callbacks.onReplayGainUseAlbumGainChange(it == "album") },
                                        leadingIcon = { Icon(painterResource(Res.drawable.rounded_volume_down_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                        modifier = Modifier.settingHighlight("item_playback_gain_mode", highlightKey)
                                    )
                                }
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_headphones)) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_headphones_resume_title),
                                    subtitle = stringResource(Res.string.setcat_headphones_resume_subtitle),
                                    checked = uiState.resumeOnHeadsetReconnect,
                                    onCheckedChange = callbacks.onResumeOnHeadsetReconnectChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_headphones_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_headset_resume", highlightKey)
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_listen_count_section)) {
                                ListenCountSettings(
                                    rule = listenCountRule,
                                    onMinSecondsChange = callbacks.onListenCountMinSecondsChange,
                                    onMinPercentageChange = callbacks.onListenCountMinPercentageChange,
                                    modifier = Modifier.settingHighlight("item_playback_listen_count", highlightKey)
                                )
                                io.github.raghavsatyadev.openplayer.presentation.screens.historyimport.HistoryImportSettingsItem(
                                    modifier = Modifier.settingHighlight("item_playback_history_import", highlightKey)
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setting_videos_section)) {
                                videoPlayerSettingsContent(highlightKey)
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_queue_transitions)) {
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_crossfade_label),
                                    description = stringResource(Res.string.setcat_crossfade_desc),
                                    options = mapOf("true" to stringResource(Res.string.label_enabled), "false" to stringResource(Res.string.label_disabled)),
                                    selectedKey = if (uiState.isCrossfadeEnabled) "true" else "false",
                                    onSelectionChanged = { callbacks.onCrossfadeEnabledChange(it.toBoolean()) },
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_align_justify_space_even_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_crossfade", highlightKey)
                                )
                                if (uiState.isCrossfadeEnabled) {
                                    SliderSettingsItem(
                                        label = stringResource(Res.string.setcat_crossfade_duration),
                                        value = uiState.crossfadeDuration.toFloat(),
                                        valueRange = 1000f..12000f,
                                        steps= 10,
                                        onValueChange = { callbacks.onCrossfadeDurationChange(it.toInt()) },
                                        valueText = { value -> "${(value / 1000).toInt()}s" },
                                        modifier = Modifier.settingHighlight("item_playback_crossfade_duration", highlightKey)
                                    )
                                    SwitchSettingItem(
                                        title = stringResource(Res.string.setcat_smart_crossfade_title),
                                        subtitle = stringResource(Res.string.setcat_smart_crossfade_subtitle),
                                        checked = uiState.smartCrossfadeEnabled,
                                        onCheckedChange = callbacks.onSmartCrossfadeEnabledChange,
                                        leadingIcon = { Icon(painterResource(Res.drawable.rounded_align_justify_space_even_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                        modifier = Modifier.settingHighlight("item_playback_smart_crossfade", highlightKey)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .settingHighlight("item_playback_speed", highlightKey)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    PlaybackSpeedControls(
                                        speed = playbackSpeed,
                                        onSpeedChange = callbacks.onPlaybackSpeedChange,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_audio_output_mode_title),
                                    description = stringResource(Res.string.setcat_audio_output_mode_description),
                                    options = linkedMapOf(
                                        AudioOutputMode.SYSTEM_DEFAULT.storageKey to
                                            stringResource(Res.string.setcat_audio_output_mode_system_default),
                                        AudioOutputMode.DIRECT.storageKey to
                                            stringResource(Res.string.setcat_audio_output_mode_direct),
                                        AudioOutputMode.PCM_FLOAT.storageKey to
                                            stringResource(Res.string.setcat_audio_output_mode_pcm_float)
                                    ),
                                    optionDescriptions = mapOf(
                                        AudioOutputMode.SYSTEM_DEFAULT.storageKey to
                                            stringResource(Res.string.setcat_audio_output_mode_system_default_description),
                                        AudioOutputMode.DIRECT.storageKey to
                                            stringResource(Res.string.setcat_audio_output_mode_direct_description),
                                        AudioOutputMode.PCM_FLOAT.storageKey to if (uiState.pcmFloatOutputSupported) {
                                            stringResource(Res.string.setcat_audio_output_mode_pcm_float_description)
                                        } else {
                                            stringResource(Res.string.setcat_audio_output_mode_pcm_float_unsupported)
                                        }
                                    ),
                                    disabledOptionKeys = if (uiState.pcmFloatOutputSupported) {
                                        emptySet()
                                    } else {
                                        setOf(AudioOutputMode.PCM_FLOAT.storageKey)
                                    },
                                    selectedKey = uiState.audioOutputMode.storageKey,
                                    onSelectionChanged = { key ->
                                        callbacks.onAudioOutputModeChange(
                                            AudioOutputMode.fromStorageKey(key)
                                        )
                                    },
                                    leadingIcon = { Icon(painterResource(Res.drawable.outline_high_quality_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_audio_output_mode", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_persistent_shuffle_title),
                                    subtitle = stringResource(Res.string.setcat_persistent_shuffle_subtitle),
                                    checked = uiState.persistentShuffleEnabled,
                                    onCheckedChange = callbacks.onPersistentShuffleChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_shuffle_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_persistent_shuffle", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_show_queue_history_title),
                                    subtitle = stringResource(Res.string.setcat_show_queue_history_subtitle),
                                    checked = uiState.showQueueHistory,
                                    onCheckedChange = callbacks.onShowQueueHistoryChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_queue_music_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_playback_show_queue_history", highlightKey)
                                )
                            }

                        }
                        SettingsCategory.BEHAVIOR -> {
                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_folders)
                            ) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_folder_back_gesture_title),
                                    subtitle = stringResource(Res.string.setcat_folder_back_gesture_subtitle),
                                    checked = uiState.folderBackGestureNavigation,
                                    onCheckedChange = callbacks.onFolderBackGestureChange,
                                    leadingIcon = {
                                        Icon(
                                            painterResource(Res.drawable.rounded_touch_app_24),
                                            null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    },
                                    modifier = Modifier.settingHighlight("item_behavior_folder_back_gesture", highlightKey)
                                )
                            }
                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_player_gestures)
                            ) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_tap_bg_closes_title),
                                    subtitle = stringResource(Res.string.setcat_tap_bg_closes_subtitle),
                                    checked = uiState.tapBackgroundClosesPlayer,
                                    onCheckedChange = callbacks.onTapBackgroundClosesPlayerChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_touch_app_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_behavior_tap_bg_closes", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_mini_player_swipe_to_skip_title),
                                    subtitle = stringResource(Res.string.setcat_mini_player_swipe_to_skip_subtitle),
                                    checked = uiState.miniPlayerSwipeToSkip,
                                    onCheckedChange = callbacks.onMiniPlayerSwipeToSkipChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_skip_next_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_behavior_mini_swipe_skip", highlightKey)
                                )
                            }
                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_playback_behavior)
                            ) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_autoplay_on_skip_title),
                                    subtitle = stringResource(Res.string.setcat_autoplay_on_skip_subtitle),
                                    checked = uiState.autoplayOnSkip,
                                    onCheckedChange = callbacks.onAutoplayOnSkipChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_play_arrow_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_behavior_autoplay_skip", highlightKey)
                                )
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_insert_after_latest_title),
                                    subtitle = stringResource(Res.string.setcat_insert_after_latest_subtitle),
                                    checked = uiState.insertAfterLatest,
                                    onCheckedChange = callbacks.onInsertAfterLatestChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_playlist_add_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_behavior_insert_after_latest", highlightKey)
                                )
                                searchTapModeSettingContent(highlightKey)
                                ThemeSelectorItem(
                                    label = stringResource(Res.string.setcat_previous_button_title),
                                    description = stringResource(Res.string.setcat_previous_button_description),
                                    options = linkedMapOf(
                                        PreviousButtonBehavior.RESTART_TRACK.storageKey to
                                            stringResource(Res.string.setcat_previous_button_restart_track),
                                        PreviousButtonBehavior.PREVIOUS_TRACK.storageKey to
                                            stringResource(Res.string.setcat_previous_button_previous_track)
                                    ),
                                    optionDescriptions = mapOf(
                                        PreviousButtonBehavior.RESTART_TRACK.storageKey to
                                            stringResource(Res.string.setcat_previous_button_restart_track_description),
                                        PreviousButtonBehavior.PREVIOUS_TRACK.storageKey to
                                            stringResource(Res.string.setcat_previous_button_previous_track_description)
                                    ),
                                    selectedKey = uiState.previousButtonBehavior.storageKey,
                                    onSelectionChanged = { key ->
                                        callbacks.onPreviousButtonBehaviorChange(
                                            PreviousButtonBehavior.fromStorageKey(key)
                                        )
                                    },
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_skip_previous_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_behavior_previous_button", highlightKey)
                                )
                            }
                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_haptics),
                                addBottomSpace = false
                            ) {
                                SwitchSettingItem(
                                    title = stringResource(Res.string.setcat_haptic_feedback_title),
                                    subtitle = stringResource(Res.string.setcat_haptic_feedback_subtitle),
                                    checked = uiState.hapticsEnabled,
                                    onCheckedChange = callbacks.onHapticsEnabledChange,
                                    leadingIcon = { Icon(painterResource(Res.drawable.rounded_touch_app_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    modifier = Modifier.settingHighlight("item_behavior_haptics", highlightKey)
                                )
                            }
                        }
                        SettingsCategory.BACKUP_RESTORE -> {
                            if (!uiState.backupInfoDismissed) {
                                BackupInfoNoticeCard(
                                    onDismiss = callbacks.onDismissBackupInfo
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_create_backup)) {
                                ActionSettingsItem(
                                    title = stringResource(Res.string.setcat_export_backup_title),
                                    subtitle = stringResource(Res.string.setcat_export_backup_subtitle,
                                        buildBackupSelectionSummary(exportSections)
                                    ),
                                    icon = {
                                        Icon(
                                            painter = painterResource(Res.drawable.outline_save_24),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    },
                                    primaryActionLabel = stringResource(Res.string.setcat_select_export),
                                    onPrimaryAction = callbacks.onOpenExportDialog,
                                    enabled = !uiState.isDataTransferInProgress,
                                    modifier = Modifier.settingHighlight("item_backup_export", highlightKey)
                                )
                            }

                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_restore_backup_section),
                                addBottomSpace = false
                            ) {
                                ActionSettingsItem(
                                    title = stringResource(Res.string.setcat_import_backup_title),
                                    subtitle = stringResource(Res.string.setcat_import_backup_subtitle),
                                    icon = {
                                        Icon(
                                            imageVector = vectorResource(Res.drawable.rounded_history_24),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    },
                                    primaryActionLabel = stringResource(Res.string.setcat_select_restore),
                                    onPrimaryAction = callbacks.onOpenImportFlow,
                                    enabled = !uiState.isDataTransferInProgress,
                                    modifier = Modifier.settingHighlight("item_backup_import", highlightKey)
                                )
                            }
                        }
                        SettingsCategory.DEVELOPER -> {
                            SettingsSubsection(title = stringResource(Res.string.setcat_experiments)) {
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_experimental_title),
                                    subtitle = stringResource(Res.string.setcat_experimental_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_science_filled_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), stringResource(Res.string.cd_open), tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    onClick = { callbacks.onNavigate(Screen.Experimental()) }
                                )
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_test_setup_title),
                                    subtitle = stringResource(Res.string.setcat_test_setup_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_science_filled_24), null, tint = MaterialTheme.colorScheme.tertiary) },
                                    modifier = Modifier.settingHighlight("item_developer_test_setup", highlightKey),
                                    onClick = callbacks.onResetSetupFlow
                                )
                            }

                            SettingsSubsection(title = stringResource(Res.string.setcat_maintenance)) {
                                ActionSettingsItem(
                                    title = stringResource(Res.string.setcat_force_daily_mix_title),
                                    subtitle = stringResource(Res.string.setcat_force_daily_mix_subtitle),
                                    icon = { Icon(painterResource(Res.drawable.rounded_instant_mix_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    primaryActionLabel = stringResource(Res.string.setcat_regenerate_daily_mix_action),
                                    onPrimaryAction = callbacks.onOpenRegenerateDailyMixDialog,
                                    modifier = Modifier.settingHighlight("item_developer_daily_mix", highlightKey)
                                )
                                ActionSettingsItem(
                                    title = stringResource(Res.string.setcat_force_stats_title),
                                    subtitle = stringResource(Res.string.setcat_force_stats_subtitle),
                                    icon = { Icon(painterResource(Res.drawable.rounded_monitoring_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    primaryActionLabel = stringResource(Res.string.setcat_regenerate_stats_action),
                                    onPrimaryAction = callbacks.onOpenRegenerateStatsDialog,
                                    modifier = Modifier.settingHighlight("item_developer_stats_regen", highlightKey)
                                )
                                ActionSettingsItem(
                                    title = stringResource(Res.string.setcat_force_palette_title),
                                    subtitle = if (paletteRegenerateTargetsCount == 0) {
                                        stringResource(Res.string.setcat_force_palette_empty)
                                    } else {
                                        stringResource(Res.string.setcat_force_palette_subtitle)
                                    },
                                    icon = { Icon(vectorResource(Res.drawable.rounded_style_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    primaryActionLabel = if (isPaletteBulkRegenerateRunning) stringResource(Res.string.setcat_regenerating) else stringResource(Res.string.setcat_regenerate_all),
                                    onPrimaryAction = callbacks.onOpenRegenerateAllPalettesDialog,
                                    secondaryActionLabel = stringResource(Res.string.setcat_choose_song),
                                    onSecondaryAction = callbacks.onOpenPaletteRegenerateSheet,
                                    enabled = paletteRegenerateTargetsCount > 0 && !isAnyPaletteRegenerateRunning,
                                    modifier = Modifier.settingHighlight("item_developer_palette_regen", highlightKey)
                                )
                            }

                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_diagnostics),
                                addBottomSpace = false
                            ) {
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_trigger_crash_title),
                                    subtitle = stringResource(Res.string.setcat_trigger_crash_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_warning_24), null, tint = MaterialTheme.colorScheme.error) },
                                    modifier = Modifier.settingHighlight("item_developer_test_crash", highlightKey),
                                    onClick = callbacks.onTriggerTestCrash
                                )
                            }
                        }
                        SettingsCategory.ABOUT -> {
                            SettingsSubsection(
                                title = stringResource(Res.string.setcat_application),
                                addBottomSpace = false
                            ) {
                                SettingsItem(
                                    title = stringResource(Res.string.setcat_about_openplayer_title),
                                    subtitle = stringResource(Res.string.setcat_about_openplayer_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_info_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    modifier = Modifier.settingHighlight("item_about_app", highlightKey),
                                    onClick = { callbacks.onNavigate(io.github.raghavsatyadev.openplayer.presentation.navigation.Screen.About()) }
                                )
                                if (io.github.raghavsatyadev.openplayer.AppBuildInfo.selfUpdateEnabled) SettingsItem(
                                    title = stringResource(Res.string.updates_check_row_title),
                                    subtitle = stringResource(Res.string.updates_settings_subtitle),
                                    leadingIcon = { Icon(vectorResource(Res.drawable.rounded_system_update_filled_24), null, tint = MaterialTheme.colorScheme.secondary) },
                                    trailingIcon = { Icon(vectorResource(Res.drawable.rounded_chevron_right_24), null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    modifier = Modifier.settingHighlight("item_updates", highlightKey),
                                    onClick = { callbacks.onNavigate(Screen.Updates()) }
                                )
                            }
                        }
                        SettingsCategory.EQUALIZER -> {
                        }
                        SettingsCategory.DEVICE_CAPABILITIES -> {
                        }

                    }
               }
            }

            item {
                Spacer(Modifier.height(1.dp))
            }
        }

        CollapsibleCommonTopBar(
            collapseFraction = collapseFraction,
            headerHeight = currentTopBarHeightDp,
            onBackClick = callbacks.onBackClick,
            title = categoryTitle,
            maxLines = titleMaxLines
        )
    }
}

@Preview
@Composable
private fun SettingsCategoryAppearanceLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SettingsCategoryScreenContent(
            category = SettingsCategory.APPEARANCE,
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Preview
@Composable
private fun SettingsCategoryPlaybackDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SettingsCategoryScreenContent(
            category = SettingsCategory.PLAYBACK,
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Preview
@Composable
private fun SettingsCategoryLibraryLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SettingsCategoryScreenContent(
            category = SettingsCategory.LIBRARY,
            uiState = AndroidPreviewFixtures.sampleSettingsUiState,
        )
    }
}

@Composable
private fun buildBackupSelectionSummary(selected: Set<BackupSection>): String {
    if (selected.isEmpty()) return stringResource(Res.string.backup_summary_none)
    val total = BackupSection.entries.size
    return if (selected.size == total) {
        stringResource(Res.string.backup_summary_all)
    } else {
        stringResource(Res.string.backup_summary_partial, selected.size, total)
    }
}

private fun backupSectionIconRes(section: BackupSection): org.jetbrains.compose.resources.DrawableResource {
    return section.iconRes
}

@Composable
private fun BackupInfoNoticeCard(
    onDismiss: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                painter = painterResource(Res.drawable.rounded_upload_file_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(Res.string.backup_how_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(Res.string.backup_how_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize().size(28.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.rounded_close_24),
                    contentDescription = stringResource(Res.string.cd_close_notice),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BackupSectionSelectionDialog(
    operation: BackupOperationType,
    title: String,
    supportingText: String,
    selectedSections: Set<BackupSection>,
    confirmLabel: String,
    inProgress: Boolean,
    onDismiss: () -> Unit,
    onSelectionChanged: (Set<BackupSection>) -> Unit,
    onConfirm: () -> Unit
) {
    val listState = rememberLazyListState()
    val selectedCount = selectedSections.size
    val totalCount = BackupSection.entries.size
    val transitionState = remember { MutableTransitionState(false) }
    var shouldShowDialog by remember { mutableStateOf(true) }
    var onDialogHiddenAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    transitionState.targetState = shouldShowDialog

    fun closeDialog(afterClose: () -> Unit) {
        if (!shouldShowDialog) return
        onDialogHiddenAction = afterClose
        shouldShowDialog = false
    }

    LaunchedEffect(transitionState.currentState, transitionState.targetState) {
        if (!transitionState.currentState && !transitionState.targetState) {
            onDialogHiddenAction?.let { action ->
                onDialogHiddenAction = null
                action()
            }
        }
    }

    if (transitionState.currentState || transitionState.targetState) {
        Dialog(
            onDismissRequest = { closeDialog(onDismiss) },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            FullScreenDialogSystemBars()
            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInVertically(initialOffsetY = { it / 6 }) + fadeIn(animationSpec = tween(220)),
                exit = slideOutVertically(targetOffsetY = { it / 6 }) + fadeOut(animationSpec = tween(200)),
                label = "backup_section_dialog"
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentWindowInsets = WindowInsets.systemBars,
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 24.sp,
                                            textGeometricTransform = TextGeometricTransform(scaleX = 1.2f),
                                        ),
                                        fontFamily = RoundedSans,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                navigationIcon = {
                                    FilledIconButton(
                                        modifier = Modifier.padding(start = 6.dp),
                                        onClick = { closeDialog(onDismiss) },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    ) {
                                        Icon(
                                            imageVector = vectorResource(Res.drawable.rounded_close_24),
                                            contentDescription = stringResource(Res.string.cd_close)
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                )
                            )
                        },
                        bottomBar = {
                            BottomAppBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Absolute.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledIconButton(
                                            onClick = { onSelectionChanged(BackupSection.entries.toSet()) },
                                            enabled = !inProgress,
                                            colors = IconButtonDefaults.filledIconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.round_select_all_24),
                                                contentDescription = stringResource(Res.string.cd_select_all)
                                            )
                                        }
                                        FilledIconButton(
                                            onClick = { onSelectionChanged(emptySet()) },
                                            enabled = !inProgress,
                                            colors = IconButtonDefaults.filledIconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.baseline_deselect_24),
                                                contentDescription = stringResource(Res.string.cd_clear_selection)
                                            )
                                        }
                                    }

                                    ExtendedFloatingActionButton(
                                        onClick = { closeDialog(onConfirm) },
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        containerColor = if (operation == BackupOperationType.EXPORT) {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer
                                        },
                                        contentColor = if (operation == BackupOperationType.EXPORT) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    ) {
                                        if (inProgress) {
                                            LoadingIndicator(modifier = Modifier.height(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (operation == BackupOperationType.EXPORT) stringResource(Res.string.backup_exporting) else stringResource(Res.string.backup_importing),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(
                                                        if (operation == BackupOperationType.EXPORT) {
                                                            Res.drawable.outline_save_24
                                                        } else {
                                                            Res.drawable.rounded_upload_file_24
                                                        }
                                                    ),
                                                    contentDescription = confirmLabel
                                                )

                                                Text(
                                                    text = if (operation == BackupOperationType.EXPORT) {
                                                        stringResource(Res.string.setcat_export_backup_title)
                                                    } else {
                                                        stringResource(Res.string.setcat_import_backup_title)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.62f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = supportingText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = stringResource(Res.string.backup_sections_selected_format, selectedCount, totalCount),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (inProgress) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            LoadingIndicator(modifier = Modifier.height(24.dp))
                                            Text(
                                                text = stringResource(Res.string.backup_transfer_in_progress),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(BackupSection.entries, key = { it.key }) { section ->
                                    val isSelected = section in selectedSections
                                    BackupSectionSelectableCard(
                                        section = section,
                                        selected = isSelected,
                                        enabled = !inProgress,
                                        onToggle = {
                                            onSelectionChanged(
                                                if (isSelected) selectedSections - section else selectedSections + section
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun BackupSectionSelectableCard(
    section: BackupSection,
    selected: Boolean,
    enabled: Boolean,
    detail: ModuleRestoreDetail? = null,
    onToggle: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
        } else {
            Color.Transparent
        },
        label = "backup_section_border"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.5.dp else 1.dp,
        label = "backup_section_border_width"
    )
    val iconContainerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        label = "backup_section_icon_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "backup_section_icon_tint"
    )

    Surface(
        onClick = onToggle,
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(width = borderWidth, color = borderColor),
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = iconContainerColor,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(backupSectionIconRes(section)),
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = RoundedSans
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = section.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (detail != null && detail.entryCount > 0) {
                        Text(
                            text = stringResource(Res.string.backup_entries_will_replace, detail.entryCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                Switch(
                    checked = selected,
                    onCheckedChange = { onToggle() },
                    enabled = enabled,
                    thumbContent = {
                        AnimatedContent(
                            targetState = selected,
                            transitionSpec = { fadeIn(tween(100)) togetherWith fadeOut(tween(100)) },
                            label = "switch_thumb_icon"
                        ) { isSelected ->
                            Icon(
                                imageVector = if (isSelected) vectorResource(Res.drawable.rounded_check_24) else vectorResource(Res.drawable.rounded_close_24),
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize)
                            )
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        checkedIconColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                        uncheckedIconColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }
        }
    }
}

private const val BackupTransferDialogMinimumVisibilityMs = 1500L

@Composable
private fun BackupTransferProgressDialogHost(progress: BackupTransferProgressUpdate?) {
    var visibleProgress by remember { mutableStateOf<BackupTransferProgressUpdate?>(null) }
    var visibleSinceMs by remember { mutableStateOf(0L) }
    var isHoldingForMinimumTime by remember { mutableStateOf(false) }

    LaunchedEffect(progress) {
        if (progress != null) {
            if (visibleProgress == null || isHoldingForMinimumTime) {
                visibleSinceMs = elapsedRealtimeMs()
            }
            isHoldingForMinimumTime = false
            visibleProgress = progress
            return@LaunchedEffect
        }

        val currentVisibleProgress = visibleProgress ?: return@LaunchedEffect
        isHoldingForMinimumTime = true
        val elapsed = elapsedRealtimeMs() - visibleSinceMs
        val remaining = BackupTransferDialogMinimumVisibilityMs - elapsed
        if (remaining > 0) {
            delay(remaining)
        }
        if (visibleProgress == currentVisibleProgress) {
            visibleProgress = null
            visibleSinceMs = 0L
        }
        isHoldingForMinimumTime = false
    }

    visibleProgress?.let { currentProgress ->
        BackupTransferProgressDialog(progress = currentProgress)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BackupTransferProgressDialog(progress: BackupTransferProgressUpdate) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "BackupTransferProgress"
    )
    val progressPercent = (animatedProgress * 100f).roundToInt().coerceIn(0, 100)
    val statusText = when (progress.operation) {
        BackupOperationType.EXPORT -> stringResource(Res.string.backup_exporting)
        else -> stringResource(Res.string.backup_importing)
    }
    val stepText = stringResource(Res.string.backup_step_format,
        progress.step.coerceAtLeast(1),
        progress.totalSteps
    )

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (progress.operation == BackupOperationType.EXPORT) {
                        stringResource(Res.string.backup_dialog_creating)
                    } else {
                        stringResource(Res.string.backup_dialog_restoring)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )

                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoadingIndicator(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.84f),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(Res.string.presentation_batch_f_percent, progressPercent),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = MaterialTheme.typography.labelLarge.fontSize * 1.4f
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                LinearWavyProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )

                Text(
                    text = progress.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = stringResource(Res.string.presentation_batch_f_status_bullet_step, statusText, stepText),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                AnimatedContent(
                    targetState = progress.detail,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "BackupStepDetail"
                ) { animatedDetail ->
                    Text(
                        text = animatedDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                progress.section?.let { section ->
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ImportFileSelectionDialog(
    backupHistory: ImmutableList<BackupHistoryEntry>,
    isInspecting: Boolean,
    onDismiss: () -> Unit,
    onBrowseFile: () -> Unit,
    onHistoryItemSelected: (BackupHistoryEntry) -> Unit,
    onRemoveHistoryEntry: (BackupHistoryEntry) -> Unit
) {
    val context = LocalContext.current
    val transitionState = remember { MutableTransitionState(false) }
    var shouldShowDialog by remember { mutableStateOf(true) }
    var onDialogHiddenAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    transitionState.targetState = shouldShowDialog

    fun closeDialog(afterClose: () -> Unit) {
        if (!shouldShowDialog) return
        onDialogHiddenAction = afterClose
        shouldShowDialog = false
    }

    LaunchedEffect(transitionState.currentState, transitionState.targetState) {
        if (!transitionState.currentState && !transitionState.targetState) {
            onDialogHiddenAction?.let { action ->
                onDialogHiddenAction = null
                action()
            }
        }
    }

    if (transitionState.currentState || transitionState.targetState) {
        Dialog(
            onDismissRequest = { closeDialog(onDismiss) },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            FullScreenDialogSystemBars()
            AnimatedVisibility(
                visibleState = transitionState,
                enter = slideInVertically(initialOffsetY = { it / 6 }) + fadeIn(animationSpec = tween(220)),
                exit = slideOutVertically(targetOffsetY = { it / 6 }) + fadeOut(animationSpec = tween(200)),
                label = "import_file_selection_dialog"
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        contentWindowInsets = WindowInsets.systemBars,
                        topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(
                                        text = stringResource(Res.string.import_backup_toolbar_title),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 24.sp,
                                            textGeometricTransform = TextGeometricTransform(scaleX = 1.2f),
                                        ),
                                        fontFamily = RoundedSans,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                navigationIcon = {
                                    FilledIconButton(
                                        modifier = Modifier.padding(start = 6.dp),
                                        onClick = { closeDialog(onDismiss) },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    ) {
                                        Icon(
                                            imageVector = vectorResource(Res.drawable.rounded_close_24),
                                            contentDescription = stringResource(Res.string.cd_close)
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                                )
                            )
                        },
                        bottomBar = {
                            BottomAppBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ExtendedFloatingActionButton(
                                        onClick = onBrowseFile,
                                        modifier = Modifier.height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ) {
                                        if (isInspecting) {
                                            LoadingIndicator(modifier = Modifier.height(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(Res.string.import_inspecting),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            Icon(
                                                painter = painterResource(Res.drawable.rounded_upload_file_24),
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = stringResource(Res.string.import_browse_file),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                                .padding(horizontal = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.62f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.import_backup_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (backupHistory.isNotEmpty()) {
                                Text(
                                    text = stringResource(Res.string.import_recent_backups),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                )
                            }

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (backupHistory.isEmpty()) {
                                    item {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(18.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = vectorResource(Res.drawable.rounded_history_24),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(36.dp),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                )
                                                Text(
                                                    text = stringResource(Res.string.import_no_recent_title),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = stringResource(Res.string.import_no_recent_subtitle),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    items(backupHistory, key = { it.uri }) { entry ->
                                        BackupHistoryCard(
                                            entry = entry,
                                            context = context,
                                            onSelect = { onHistoryItemSelected(entry) },
                                            onRemove = { onRemoveHistoryEntry(entry) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackupHistoryCard(
    entry: BackupHistoryEntry,
    context: Context,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    val unknownShort = stringResource(Res.string.presentation_batch_f_unknown_short)
    val dateText = remember(entry.createdAt) {
        val sdf = java.text.SimpleDateFormat("MMM d, yyyy 'at' h:mm a", java.util.Locale.getDefault())
        sdf.format(java.util.Date(entry.createdAt))
    }
    val sizeText = remember(entry.sizeBytes) {
        if (entry.sizeBytes > 0) Formatter.formatShortFileSize(context, entry.sizeBytes) else ""
    }
    val moduleCount = entry.modules.size

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(Res.drawable.rounded_upload_file_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = entry.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = RoundedSans
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = dateText +
                            if (sizeText.isNotEmpty()) {
                                stringResource(Res.string.presentation_batch_f_dot_space_suffix, sizeText)
                            } else {
                                ""
                            },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.minimumInteractiveComponentSize().size(36.dp)
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.rounded_delete_filled_24),
                        contentDescription = stringResource(Res.string.cd_remove_from_history),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(Res.string.backup_history_modules_line,
                        moduleCount,
                        entry.appVersion.ifEmpty { unknownShort },
                        entry.schemaVersion
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ImportModuleSelectionDialog(
    plan: RestorePlan,
    inProgress: Boolean,
    onDismiss: () -> Unit,
    onBack: () -> Unit,
    onSelectionChanged: (Set<BackupSection>) -> Unit,
    onConfirm: () -> Unit
) {
    BackupModuleSelectionDialog(
        plan = plan,
        inProgress = inProgress,
        onDismiss = onDismiss,
        onBack = onBack,
        onSelectionChanged = onSelectionChanged,
        onConfirm = onConfirm
    )
}
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PaletteRegenerateSongSheetContent(
    songs: ImmutableList<Song>,
    isRunning: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSongClick: (Song) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(Res.string.palette_force_regenerate_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(Res.string.palette_force_regenerate_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isRunning,
            placeholder = { Text(stringResource(Res.string.search_songs_by_title_artist_album)) },
            leadingIcon = { Icon(vectorResource(Res.drawable.rounded_search_24), contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(
                        onClick = onClearSearch,
                        enabled = !isRunning
                    ) {
                        Icon(vectorResource(Res.drawable.rounded_clear_all_24), contentDescription = stringResource(Res.string.cd_clear_search))
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        )

        if (isRunning) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoadingIndicator(
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(Res.string.palette_regenerating_progress),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp, max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (songs.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(Res.string.search_no_songs_match),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(songs, key = { it.id }) { song ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isRunning) { onSongClick(song) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.displayArtist,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (song.album.isNotBlank()) {
                                Text(
                                    text = song.album,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Optional-encryption step shown between section selection and the actual
 * export. Confirms with `null` for a plain backup or the passphrase when the
 * user enables encryption.
 */
@Composable
private fun BackupEncryptionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String?) -> Unit
) {
    var encryptEnabled by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val passwordTooShort = encryptEnabled && password.isNotEmpty() && password.length < 4
    val passwordsMismatch = encryptEnabled && confirmPassword.isNotEmpty() && password != confirmPassword
    val canConfirm = !encryptEnabled || (password.length >= 4 && password == confirmPassword)

    AlertDialog(
        modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.backup_encrypt_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.backup_encrypt_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = encryptEnabled,
                        onCheckedChange = { encryptEnabled = it }
                    )
                }
                if (encryptEnabled) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(stringResource(Res.string.backup_password_hint)) },
                        singleLine = true,
                        isError = passwordTooShort,
                        supportingText = if (passwordTooShort) {
                            { Text(stringResource(Res.string.backup_password_too_short)) }
                        } else null,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text(stringResource(Res.string.backup_password_confirm_hint)) },
                        singleLine = true,
                        isError = passwordsMismatch,
                        supportingText = if (passwordsMismatch) {
                            { Text(stringResource(Res.string.backup_password_mismatch)) }
                        } else null,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canConfirm,
                onClick = { onConfirm(if (encryptEnabled) password else null) }
            ) { Text(stringResource(Res.string.backup_confirm_export_pxpl), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    )
}

/** Password prompt for opening an encrypted backup. */
@Composable
private fun BackupPasswordPromptDialog(
    wrongPassword: Boolean,
    isInspecting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = { if (!isInspecting) onDismiss() },
        title = { Text(stringResource(Res.string.backup_encrypted_prompt_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(Res.string.backup_encrypted_prompt_body),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(stringResource(Res.string.backup_password_hint)) },
                    singleLine = true,
                    enabled = !isInspecting,
                    isError = wrongPassword,
                    supportingText = if (wrongPassword) {
                        { Text(stringResource(Res.string.backup_wrong_password)) }
                    } else null,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isInspecting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        LoadingIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = password.isNotEmpty() && !isInspecting,
                onClick = { onConfirm(password) }
            ) { Text(stringResource(Res.string.backup_unlock), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        dismissButton = {
            TextButton(enabled = !isInspecting, onClick = onDismiss) {
                Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    )
}

@Composable
private fun SettingsSubsectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsSubsection(
    title: String,
    addBottomSpace: Boolean = true,
    content: @Composable () -> Unit
) {
    SettingsSubsectionHeader(title)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.Transparent),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        content()
    }
    if (addBottomSpace) {
        Spacer(modifier = Modifier.height(10.dp))
    }
}
