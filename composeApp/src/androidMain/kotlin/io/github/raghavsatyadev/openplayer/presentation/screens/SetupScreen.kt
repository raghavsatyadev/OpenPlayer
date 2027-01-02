package io.github.raghavsatyadev.openplayer.presentation.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowLabels
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.energy.EnergyBar
import io.github.raghavsatyadev.appkit.energy.EnergyThemeToggleButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupTransferProgressUpdate
import io.github.raghavsatyadev.openplayer.data.video.MediaStoreVideoSource
import io.github.raghavsatyadev.openplayer.presentation.components.BackupModuleSelectionDialog
import io.github.raghavsatyadev.openplayer.presentation.components.FileExplorerDialog
import io.github.raghavsatyadev.openplayer.presentation.jellyfin.auth.JellyfinLoginActivity
import io.github.raghavsatyadev.openplayer.presentation.navidrome.auth.NavidromeLoginActivity
import io.github.raghavsatyadev.openplayer.presentation.onboarding.LibraryScanState
import io.github.raghavsatyadev.openplayer.presentation.onboarding.OpenPlayerOnboardingActions
import io.github.raghavsatyadev.openplayer.presentation.onboarding.OpenPlayerOnboardingSnapshot
import io.github.raghavsatyadev.openplayer.presentation.onboarding.openPlayerOnboardingSteps
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.presentation.utils.rememberAppToaster
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SetupEvent
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SetupViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.StreamingProviderLoginViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.VideoSettingsViewModel
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_upload_file_24
import io.github.raghavsatyadev.openplayer.resources.setcat_theme_dark
import io.github.raghavsatyadev.openplayer.resources.setcat_theme_light
import io.github.raghavsatyadev.openplayer.resources.stringResource
import io.github.raghavsatyadev.openplayer.ui.theme.OnboardingBackdrop
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry point for the setup guide. Permissions, folders, videos, lyrics, server login and
 * the first library scan all happen inside it.
 */
@Composable
fun SetupScreen(
    setupViewModel: SetupViewModel = koinViewModel(),
    videoSettingsViewModel: VideoSettingsViewModel = koinViewModel(),
    streamingLoginViewModel: StreamingProviderLoginViewModel = koinViewModel(),
    onSetupComplete: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val toaster = rememberAppToaster()

    val uiState by setupViewModel.uiState.collectAsStateWithLifecycle()
    val videoSettings by videoSettingsViewModel.settings.collectAsStateWithLifecycle()
    val hasVideoPermission by videoSettingsViewModel.hasPermission.collectAsStateWithLifecycle()
    val isNavidromeLoggedIn by streamingLoginViewModel.isNavidromeLoggedIn.collectAsStateWithLifecycle()
    val isJellyfinLoggedIn by streamingLoginViewModel.isJellyfinLoggedIn.collectAsStateWithLifecycle()

    val libraryScan by setupViewModel.libraryScan.collectAsStateWithLifecycle()

    val currentPath by setupViewModel.currentPath.collectAsStateWithLifecycle()
    val directoryChildren by setupViewModel.currentDirectoryChildren.collectAsStateWithLifecycle()
    val availableStorages by setupViewModel.availableStorages.collectAsStateWithLifecycle()
    val selectedStorageIndex by setupViewModel.selectedStorageIndex.collectAsStateWithLifecycle()
    val isExplorerPriming by setupViewModel.isExplorerPriming.collectAsStateWithLifecycle()
    val isExplorerReady by setupViewModel.isExplorerReady.collectAsStateWithLifecycle()
    val isCurrentDirectoryResolved by setupViewModel.isCurrentDirectoryResolved.collectAsStateWithLifecycle()

    var showFolderPicker by remember { mutableStateOf(false) }
    var mediaPermissionDenied by remember { mutableStateOf(false) }
    var notificationsPermissionDenied by remember { mutableStateOf(false) }
    var selectedBackupUri by remember { mutableStateOf<Uri?>(null) }

    val backupPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        selectedBackupUri = uri
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            setupViewModel.inspectBackupFile(uri)
        }
    }

    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        mediaPermissionDenied = !granted
        setupViewModel.checkPermissions(context)
    }

    val notificationsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsPermissionDenied = !granted
        setupViewModel.checkPermissions(context)
    }

    val videoPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        videoSettingsViewModel.onPermissionResult()
        if (granted) {
            videoSettingsViewModel.setShowInPlayer(true)
            videoSettingsViewModel.setAddToLibrary(true)
        }
    }

    DisposableEffect(lifecycleOwner) {
        setupViewModel.checkPermissions(context)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                setupViewModel.checkPermissions(context)
                videoSettingsViewModel.onPermissionResult()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(setupViewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            setupViewModel.events.collectLatest { event ->
                when (event) {
                    is SetupEvent.Message -> toaster.show(event.value, long = true)
                    is SetupEvent.RestoreCompleted -> {
                        toaster.show(event.message, long = true)
                        setupViewModel.setSetupComplete()
                        onSetupComplete()
                    }
                }
            }
        }
    }

    val snapshot = OpenPlayerOnboardingSnapshot(
        mediaPermissionGranted = uiState.mediaPermissionGranted,
        mediaPermissionDenied = mediaPermissionDenied,
        notificationsPermissionDenied = notificationsPermissionDenied,
        notificationsPermissionGranted = uiState.notificationsPermissionGranted,
        requiresNotificationsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        excludedFoldersCount = uiState.blockedDirectories.size,
        videoPermissionGranted = hasVideoPermission,
        videoAddToLibraryEnabled = videoSettings.addToLibrary,
        videoShowInPlayerEnabled = videoSettings.showInPlayer,
        externalLyricsEnabled = uiState.externalLyricsEnabled,
        isNavidromeConnected = isNavidromeLoggedIn,
        isJellyfinConnected = isJellyfinLoggedIn,
        scan = libraryScan,
        isDarkTheme = uiState.appThemeMode.isDark,
    )

    val actions = OpenPlayerOnboardingActions(
        onRequestMediaPermission = { audioPermissionLauncher.launch(audioPermission) },
        onRequestNotificationsPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onOpenAppSettings = {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
            )
        },
        onOpenFolderPicker = {
            setupViewModel.loadMusicDirectories()
            setupViewModel.openExplorer()
            showFolderPicker = true
        },
        onEnableMusicVideos = {
            if (hasVideoPermission) {
                val enable = !(videoSettings.addToLibrary && videoSettings.showInPlayer)
                videoSettingsViewModel.setShowInPlayer(enable)
                videoSettingsViewModel.setAddToLibrary(enable)
            } else {
                videoPermissionLauncher.launch(MediaStoreVideoSource.videoPermission)
            }
        },
        onToggleExternalLyrics = {
            setupViewModel.setExternalLyricsEnabled(!uiState.externalLyricsEnabled)
        },
        onConnectNavidrome = {
            context.startActivity(Intent(context, NavidromeLoginActivity::class.java))
        },
        onConnectJellyfin = {
            context.startActivity(Intent(context, JellyfinLoginActivity::class.java))
        },
        onStartScan = setupViewModel::startLibraryScan,
        onRetryScan = setupViewModel::startLibraryScan,
    )

    SetupScreenContent(
        snapshot = snapshot,
        actions = actions,
        isBackupBusy = uiState.isInspectingBackup || uiState.isRestoringBackup,
        onRestoreBackupClick = { backupPickerLauncher.launch(arrayOf("*/*")) },
        onThemeModeChange = setupViewModel::setAppThemeMode,
        onComplete = {
            setupViewModel.applyPendingDirectoryRuleChanges()
            setupViewModel.setSetupComplete()
            onSetupComplete()
        },
    )

    val restorePlan = uiState.restorePlan
    val restoreUri = selectedBackupUri
    if (restorePlan != null && restoreUri != null) {
        BackupModuleSelectionDialog(
            plan = restorePlan,
            inProgress = uiState.isRestoringBackup,
            onDismiss = {
                setupViewModel.clearRestorePlan()
                selectedBackupUri = null
            },
            onBack = {
                setupViewModel.clearRestorePlan()
                selectedBackupUri = null
            },
            onSelectionChanged = setupViewModel::updateRestorePlanSelection,
            onConfirm = {
                selectedBackupUri = null
                setupViewModel.restoreFromPlan(restoreUri)
            },
        )
    }

    uiState.backupTransferProgress?.let { progress ->
        SetupBackupProgressDialog(progress = progress)
    }

    FileExplorerDialog(
        visible = showFolderPicker,
        currentPath = currentPath,
        directoryChildren = directoryChildren,
        availableStorages = availableStorages,
        selectedStorageIndex = selectedStorageIndex,
        isLoading = uiState.isLoadingDirectories,
        isPriming = isExplorerPriming,
        isReady = isExplorerReady,
        isCurrentDirectoryResolved = isCurrentDirectoryResolved,
        isAtRoot = setupViewModel.isAtRoot(),
        rootDirectory = setupViewModel.explorerRoot(),
        onNavigateTo = setupViewModel::loadDirectory,
        onNavigateUp = setupViewModel::navigateUp,
        onNavigateHome = { setupViewModel.loadDirectory(setupViewModel.explorerRoot()) },
        onToggleAllowed = setupViewModel::toggleDirectoryAllowed,
        onRefresh = setupViewModel::refreshCurrentDirectory,
        onStorageSelected = setupViewModel::selectStorage,
        onDone = {
            setupViewModel.applyPendingDirectoryRuleChanges()
            showFolderPicker = false
        },
        onDismiss = {
            setupViewModel.applyPendingDirectoryRuleChanges()
            showFolderPicker = false
        },
    )
}

/**
 * Stateless setup guide driven by AppKit's [OnboardingFlowScaffold].
 */
@Composable
internal fun SetupScreenContent(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions = OpenPlayerOnboardingActions(),
    isBackupBusy: Boolean = false,
    onRestoreBackupClick: () -> Unit = {},
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    onComplete: () -> Unit = {},
) {
    val steps = openPlayerOnboardingSteps(snapshot = snapshot, actions = actions)
    val flowState = rememberOnboardingFlowState(onComplete = { onComplete() }) { steps }

    val restoreBackupLabel = stringResource(Res.string.setup_cd_restore_backup)
    OnboardingBackdrop {
        OnboardingFlowScaffold(
            state = flowState,
            labels = OnboardingFlowLabels(
                back = stringResource(Res.string.auth_cd_back),
                next = stringResource(Res.string.cd_next_step),
                skip = stringResource(Res.string.setup_action_skip),
                done = stringResource(Res.string.setup_action_start_listening),
            ),
            topBarTrailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconTooltip(restoreBackupLabel) {
                        EnergyIconButton(
                            onClick = onRestoreBackupClick,
                            enabled = !isBackupBusy,
                            size = 44.dp,
                        ) {
                            if (isBackupBusy) {
                                EnergyOpenRing(
                                    size = 18.dp,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.rounded_upload_file_24),
                                    contentDescription = restoreBackupLabel,
                                )
                            }
                        }
                    }
                    EnergyThemeToggleButton(
                        mode = AppThemeMode.of(snapshot.isDarkTheme),
                        onModeChange = onThemeModeChange,
                        toLightLabel = stringResource(Res.string.setcat_theme_light),
                        toDarkLabel = stringResource(Res.string.setcat_theme_dark),
                    )
                }
            },
        )
    }
}

@Composable
private fun SetupBackupProgressDialog(progress: BackupTransferProgressUpdate) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        val appHue = LocalAppEnergyHue.current
        GlassPanel(
            shape = RoundedCornerShape(28.dp),
            hue = appHue,
            glow = { 1f },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = progress.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (progress.detail.isNotBlank()) {
                    Text(
                        text = progress.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                EnergyBar(
                    progress = { progress.progress.coerceIn(0f, 1f) },
                    hue = appHue,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(name = "Setup Features Light", showBackground = true)
@Composable
private fun SetupScreenFeaturesLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SetupScreenContent(
            snapshot = OpenPlayerOnboardingSnapshot(isDarkTheme = false),
        )
    }
}

@Preview(name = "Setup Features Dark", showBackground = true)
@Composable
private fun SetupScreenFeaturesDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SetupScreenContent(
            snapshot = OpenPlayerOnboardingSnapshot(
                mediaPermissionGranted = true,
                notificationsPermissionGranted = true,
                requiresNotificationsPermission = true,
                excludedFoldersCount = 3,
                videoPermissionGranted = true,
                videoAddToLibraryEnabled = true,
                scan = LibraryScanState(LibraryScanState.Phase.Done, songCount = 812),
                isDarkTheme = true,
            ),
        )
    }
}
