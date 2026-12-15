package io.github.raghavsatyadev.openplayer.presentation.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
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
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowLabels
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeToggleButton
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupTransferProgressUpdate
import io.github.raghavsatyadev.openplayer.data.video.MediaStoreVideoSource
import io.github.raghavsatyadev.openplayer.presentation.components.BackupModuleSelectionDialog
import io.github.raghavsatyadev.openplayer.presentation.components.FileExplorerDialog
import io.github.raghavsatyadev.openplayer.presentation.jellyfin.auth.JellyfinLoginActivity
import io.github.raghavsatyadev.openplayer.presentation.navidrome.auth.NavidromeLoginActivity
import io.github.raghavsatyadev.openplayer.presentation.onboarding.OpenPlayerOnboardingActions
import io.github.raghavsatyadev.openplayer.presentation.onboarding.OpenPlayerOnboardingIds
import io.github.raghavsatyadev.openplayer.presentation.onboarding.OpenPlayerOnboardingSnapshot
import io.github.raghavsatyadev.openplayer.presentation.onboarding.buildOpenPlayerOnboardingSteps
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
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
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful entry point for OpenPlayer's adaptive branching onboarding journey.
 * Wires live permissions, folder exclusion, music videos, synced lyrics, and Navidrome/Jellyfin
 * server login directly inside onboarding before landing on the focused hero Home screen.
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

    val currentPath by setupViewModel.currentPath.collectAsStateWithLifecycle()
    val directoryChildren by setupViewModel.currentDirectoryChildren.collectAsStateWithLifecycle()
    val availableStorages by setupViewModel.availableStorages.collectAsStateWithLifecycle()
    val selectedStorageIndex by setupViewModel.selectedStorageIndex.collectAsStateWithLifecycle()
    val isExplorerPriming by setupViewModel.isExplorerPriming.collectAsStateWithLifecycle()
    val isExplorerReady by setupViewModel.isExplorerReady.collectAsStateWithLifecycle()
    val isCurrentDirectoryResolved by setupViewModel.isCurrentDirectoryResolved.collectAsStateWithLifecycle()

    var showFolderPicker by remember { mutableStateOf(false) }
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
    val corePermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        setupViewModel.checkPermissions(context)
    }

    val notificationsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        setupViewModel.checkPermissions(context)
    }

    val corePermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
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
        notificationsPermissionGranted = uiState.notificationsPermissionGranted,
        requiresNotificationsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
        excludedFoldersCount = uiState.blockedDirectories.size,
        videoPermissionGranted = hasVideoPermission,
        videoAddToLibraryEnabled = videoSettings.addToLibrary,
        videoShowInPlayerEnabled = videoSettings.showInPlayer,
        externalLyricsEnabled = uiState.externalLyricsEnabled,
        isNavidromeConnected = isNavidromeLoggedIn,
        isJellyfinConnected = isJellyfinLoggedIn,
        isDarkTheme = uiState.appThemeMode.isDark,
    )

    val actions = OpenPlayerOnboardingActions(
        onRequestMediaPermission = { audioPermissionLauncher.launch(audioPermission) },
        onRequestNotificationsPermission = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onRequestCorePermissions = { corePermissionsLauncher.launch(corePermissions) },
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
    )

    val initialAnswers = remember(uiState.onboardingPrimaryMode) {
        OnboardingAnswers().withOption(
            OpenPlayerOnboardingIds.STEP_PRIMARY_MODE,
            uiState.onboardingPrimaryMode,
        )
    }

    SetupScreenContent(
        snapshot = snapshot,
        actions = actions,
        initialAnswers = initialAnswers,
        isBackupBusy = uiState.isInspectingBackup || uiState.isRestoringBackup,
        onRestoreBackupClick = { backupPickerLauncher.launch(arrayOf("*/*")) },
        onThemeModeChange = setupViewModel::setAppThemeMode,
        onComplete = { finalAnswers ->
            val mode = finalAnswers.selectedOption(OpenPlayerOnboardingIds.STEP_PRIMARY_MODE)
                ?: OpenPlayerOnboardingIds.MODE_LOCAL_DEVICE
            setupViewModel.applyPendingDirectoryRuleChanges()
            setupViewModel.setSetupComplete(primaryMode = mode)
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
 * Stateless adaptive onboarding screen driven by AppKit's [OnboardingFlowScaffold].
 */
@Composable
internal fun SetupScreenContent(
    snapshot: OpenPlayerOnboardingSnapshot,
    actions: OpenPlayerOnboardingActions = OpenPlayerOnboardingActions(),
    initialAnswers: OnboardingAnswers = OnboardingAnswers().withOption(
        OpenPlayerOnboardingIds.STEP_PRIMARY_MODE,
        OpenPlayerOnboardingIds.MODE_LOCAL_DEVICE,
    ),
    isBackupBusy: Boolean = false,
    onRestoreBackupClick: () -> Unit = {},
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    onComplete: (OnboardingAnswers) -> Unit = {},
) {
    val flowState = rememberOnboardingFlowState(
        initialAnswers = initialAnswers,
        onComplete = onComplete,
    ) { answers ->
        buildOpenPlayerOnboardingSteps(
            answers = answers,
            snapshot = snapshot,
            actions = actions,
        )
    }

    OnboardingFlowScaffold(
        state = flowState,
        labels = OnboardingFlowLabels(
            back = "Back",
            next = "Next",
            skip = "Skip",
            done = "Start Listening",
        ),
        topBarTrailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconTooltip("Restore Backup") {
                    FilledTonalIconButton(
                        onClick = onRestoreBackupClick,
                        enabled = !isBackupBusy,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        if (isBackupBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = vectorResource(Res.drawable.rounded_upload_file_24),
                                contentDescription = "Restore Backup",
                            )
                        }
                    }
                }
                ExpressiveThemeToggleButton(
                    mode = AppThemeMode.of(snapshot.isDarkTheme),
                    onModeChange = onThemeModeChange,
                    toLightLabel = stringResource(Res.string.setcat_theme_light),
                    toDarkLabel = stringResource(Res.string.setcat_theme_dark),
                )
            }
        },
    )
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
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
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
                LinearProgressIndicator(
                    progress = { progress.progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(name = "Setup Adaptive Choice Light", showBackground = true)
@Composable
private fun SetupScreenChoiceLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SetupScreenContent(
            snapshot = OpenPlayerOnboardingSnapshot(isDarkTheme = false),
        )
    }
}

@Preview(name = "Setup Adaptive Local Setup Dark", showBackground = true)
@Composable
private fun SetupScreenLocalSetupDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SetupScreenContent(
            snapshot = OpenPlayerOnboardingSnapshot(
                mediaPermissionGranted = true,
                notificationsPermissionGranted = true,
                requiresNotificationsPermission = true,
                excludedFoldersCount = 3,
                videoPermissionGranted = true,
                videoAddToLibraryEnabled = true,
                isDarkTheme = true,
            ),
        )
    }
}
