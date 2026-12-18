package io.github.raghavsatyadev.openplayer.presentation.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.data.backup.BackupManager
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupTransferProgressUpdate
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupOperationType
import io.github.raghavsatyadev.openplayer.data.backup.model.BackupSection
import io.github.raghavsatyadev.openplayer.data.backup.model.RestorePlan
import io.github.raghavsatyadev.openplayer.data.backup.model.RestoreResult
import io.github.raghavsatyadev.openplayer.data.backup.model.mergeRestoreResults
import io.github.raghavsatyadev.openplayer.data.backup.model.splitAroundLibraryScan
import kotlinx.coroutines.withTimeoutOrNull
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.openplayer.data.preferences.ThemePreferencesRepository
import io.github.raghavsatyadev.openplayer.data.preferences.UserPreferencesRepository
import io.github.raghavsatyadev.openplayer.data.repository.MusicRepository
import io.github.raghavsatyadev.openplayer.data.worker.SyncManager
import io.github.raghavsatyadev.openplayer.presentation.onboarding.LibraryScanState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

data class SetupUiState(
    val mediaPermissionGranted: Boolean = false,
    val notificationsPermissionGranted: Boolean = false,
    val isLoadingDirectories: Boolean = false,
    val blockedDirectories: Set<String> = emptySet(),
    val libraryNavigationMode: String = "tab_row",
    val navBarStyle: String = "default",
    val navBarCornerRadius: Int = 28,
    val externalLyricsEnabled: Boolean = false,
    val externalArtistImagesEnabled: Boolean = false,
    val alarmsPermissionGranted: Boolean = false,
    val appThemeMode: AppThemeMode = AppThemeMode.DARK,
    val isInspectingBackup: Boolean = false,
    val isRestoringBackup: Boolean = false,
    val restorePlan: RestorePlan? = null,
    val backupTransferProgress: BackupTransferProgressUpdate? = null
)

sealed interface SetupEvent {
    data class Message(val value: String) : SetupEvent
    data class RestoreCompleted(val message: String) : SetupEvent
}

class SetupViewModel(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val themePreferencesRepository: ThemePreferencesRepository,
    private val syncManager: SyncManager,
    private val backupManager: BackupManager,
    private val musicRepository: MusicRepository,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState = _uiState.asStateFlow()
    private val _events = Channel<SetupEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()
    
    private val scanPhase = MutableStateFlow(LibraryScanState.Phase.Idle)
    private var scanJob: Job? = null

    /** The first library scan, shown live on its own setup page. */
    val libraryScan: StateFlow<LibraryScanState> = combine(
        scanPhase,
        syncManager.syncProgress,
        musicRepository.getSongCountFlow()
    ) { phase, sync, songCount ->
        LibraryScanState(
            phase = phase,
            progress = sync.progress.takeIf { sync.isRunning && sync.hasProgress },
            songCount = songCount
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryScanState())

    private val fileExplorerStateHolder = FileExplorerStateHolder(userPreferencesRepository, viewModelScope, context)

    val currentPath = fileExplorerStateHolder.currentPath
    val currentDirectoryChildren = fileExplorerStateHolder.currentDirectoryChildren
    val blockedDirectories = fileExplorerStateHolder.blockedDirectories
    val availableStorages = fileExplorerStateHolder.availableStorages
    val selectedStorageIndex = fileExplorerStateHolder.selectedStorageIndex
    val isLoadingDirectories = fileExplorerStateHolder.isLoading
    val isExplorerPriming = fileExplorerStateHolder.isPrimingExplorer
    val isExplorerReady = fileExplorerStateHolder.isExplorerReady
    val isCurrentDirectoryResolved = fileExplorerStateHolder.isCurrentDirectoryResolved
    private var hasPendingDirectoryRuleChanges = false
    private var latestDirectoryRuleUpdateJob: Job? = null

    init {
        viewModelScope.launch {
            if (!userPreferencesRepository.initialSetupDoneFlow.first()) {
                themePreferencesRepository.initializeAppThemeMode(AppThemeMode.DARK)
            }
        }

        viewModelScope.launch {
            combine<Any?, SetupPrefsUpdate>(
                userPreferencesRepository.blockedDirectoriesFlow,
                userPreferencesRepository.libraryNavigationModeFlow,
                userPreferencesRepository.navBarStyleFlow,
                userPreferencesRepository.navBarCornerRadiusFlow,
                userPreferencesRepository.externalLyricsEnabledFlow,
                userPreferencesRepository.externalArtistImagesEnabledFlow,
                themePreferencesRepository.appThemeModeFlow
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val blockedDirectories = values[0] as Set<String>
                SetupPrefsUpdate(
                    blocked = blockedDirectories,
                    mode = values[1] as String,
                    style = values[2] as String,
                    radius = values[3] as Int,
                    externalLyricsEnabled = values[4] as Boolean,
                    externalArtistImagesEnabled = values[5] as Boolean,
                    appThemeMode = values[6] as AppThemeMode
                )
            }.collect { update ->
                _uiState.update { state ->
                    state.copy(
                        blockedDirectories = update.blocked,
                        libraryNavigationMode = update.mode,
                        navBarStyle = update.style,
                        navBarCornerRadius = update.radius,
                        externalLyricsEnabled = update.externalLyricsEnabled,
                        externalArtistImagesEnabled = update.externalArtistImagesEnabled,
                        appThemeMode = update.appThemeMode
                    )
                }
            }
        }

        viewModelScope.launch {
            fileExplorerStateHolder.isLoading.collect { loading ->
                _uiState.update { it.copy(isLoadingDirectories = loading) }
            }
        }
    }
    
    private data class SetupPrefsUpdate(
        val blocked: Set<String>,
        val mode: String,
        val style: String,
        val radius: Int,
        val externalLyricsEnabled: Boolean,
        val externalArtistImagesEnabled: Boolean,
        val appThemeMode: AppThemeMode
    )

    fun checkPermissions(context: Context) {
        val mediaPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }

        val notificationsPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val alarmsPermissionGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        _uiState.update {
            it.copy(
                mediaPermissionGranted = mediaPermissionGranted,
                notificationsPermissionGranted = notificationsPermissionGranted,
                alarmsPermissionGranted = alarmsPermissionGranted
            )
        }
    }

    fun loadMusicDirectories() {
        viewModelScope.launch {
            if (!userPreferencesRepository.initialSetupDoneFlow.first()) {
            }

            userPreferencesRepository.blockedDirectoriesFlow.first().let { blocked ->
                _uiState.update { it.copy(blockedDirectories = blocked) }
            }
            fileExplorerStateHolder.primeExplorerRoot()?.join()
        }
    }

    fun toggleDirectoryAllowed(file: File) {
        hasPendingDirectoryRuleChanges = true
        latestDirectoryRuleUpdateJob = viewModelScope.launch {
            fileExplorerStateHolder.toggleDirectoryAllowed(file)
        }
    }

    fun applyPendingDirectoryRuleChanges() {
        if (!hasPendingDirectoryRuleChanges) return
        hasPendingDirectoryRuleChanges = false
        viewModelScope.launch {
            latestDirectoryRuleUpdateJob?.join()
            syncManager.forceRefresh()
        }
    }

    fun loadDirectory(file: File) {
        fileExplorerStateHolder.loadDirectory(file)
    }

    fun selectStorage(index: Int) {
        fileExplorerStateHolder.selectStorage(index)
    }

    fun refreshAvailableStorages() {
        fileExplorerStateHolder.refreshAvailableStorages()
    }

    fun refreshCurrentDirectory() {
        fileExplorerStateHolder.refreshCurrentDirectory()
    }

    fun primeExplorer() {
        fileExplorerStateHolder.primeExplorerRoot()
    }

    fun openExplorer() {
        fileExplorerStateHolder.openExplorerRoot()
    }

    fun navigateUp() {
        fileExplorerStateHolder.navigateUp()
    }

    fun isAtRoot(): Boolean = fileExplorerStateHolder.isAtRoot()

    fun explorerRoot(): File = fileExplorerStateHolder.rootDirectory()

    fun setLibraryNavigationMode(mode: String) {
        viewModelScope.launch {
            userPreferencesRepository.setLibraryNavigationMode(mode)
        }
    }

    fun setNavBarStyle(style: String) {
        viewModelScope.launch {
            userPreferencesRepository.setNavBarStyle(style)
        }
    }

    fun setNavBarCornerRadius(radius: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setNavBarCornerRadius(radius)
        }
    }

    fun setExternalLyricsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setExternalLyricsEnabled(enabled)
        }
    }

    fun setExternalArtistImagesEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setExternalArtistImagesEnabled(enabled)
        }
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            themePreferencesRepository.setAppThemeMode(mode)
        }
    }

    fun setSetupComplete() {
        viewModelScope.launch {
            // The setup page already scanned (or is scanning) the library; don't start over.
            val scanned = scanPhase.value == LibraryScanState.Phase.Done ||
                scanPhase.value == LibraryScanState.Phase.Running
            completeSetup(syncAfter = !scanned)
        }
    }
    
    /** Starts the first library scan unless one is running or already finished. */
    fun startLibraryScan() {
        if (scanJob?.isActive == true || scanPhase.value == LibraryScanState.Phase.Done) return
        scanPhase.value = LibraryScanState.Phase.Running
        scanJob = viewModelScope.launch {
            var failed = false
            val failureWatch = launch { syncManager.syncFailed.collect { failed = true } }
            val finished = scanLibraryAndWait()
            // A failed run ends its sync state and reports the failure separately.
            delay(SCAN_FAILURE_GRACE_MS)
            failureWatch.cancel()
            scanPhase.value = if (finished && !failed) {
                LibraryScanState.Phase.Done
            } else {
                LibraryScanState.Phase.Failed
            }
        }
    }

    fun inspectBackupFile(uri: Uri) {
        if (_uiState.value.isInspectingBackup || _uiState.value.isRestoringBackup) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isInspectingBackup = true,
                    restorePlan = null,
                    backupTransferProgress = null
                )
            }
            val result = backupManager.inspectBackup(uri)
            result.fold(
                onSuccess = { plan ->
                    _uiState.update {
                        it.copy(
                            isInspectingBackup = false,
                            restorePlan = plan
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isInspectingBackup = false) }
                    _events.send(
                        SetupEvent.Message(
                            getString(Res.string.backup_invalid_format,
                                error.localizedMessage ?: getString(Res.string.error_unknown),
                            )
                        )
                    )
                }
            )
        }
    }

    fun updateRestorePlanSelection(selectedModules: Set<BackupSection>) {
        _uiState.update { state ->
            state.restorePlan?.let { plan ->
                state.copy(restorePlan = plan.copy(selectedModules = selectedModules))
            } ?: state
        }
    }

    fun clearRestorePlan() {
        _uiState.update {
            it.copy(
                restorePlan = null,
                isInspectingBackup = false,
                isRestoringBackup = false,
                backupTransferProgress = null
            )
        }
    }

    fun restoreFromPlan(uri: Uri) {
        val plan = _uiState.value.restorePlan ?: return
        if (plan.selectedModules.isEmpty() || _uiState.value.isRestoringBackup) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRestoringBackup = true,
                    backupTransferProgress = BackupTransferProgressUpdate(
                        operation = BackupOperationType.IMPORT,
                        step = 0,
                        totalSteps = 1,
                        title = getString(Res.string.backup_progress_preparing_restore),
                        detail = getString(Res.string.backup_progress_starting_task),
                    )
                )
            }

            // Song-linked sections are matched against the library, which is still empty here.
            // Restore settings (and folder rules) first, scan, then restore the rest.
            val (beforeScan, afterScan) = plan.splitAroundLibraryScan()
            val onProgress: (BackupTransferProgressUpdate) -> Unit = { progress ->
                _uiState.update { state -> state.copy(backupTransferProgress = progress) }
            }
            val firstResult = beforeScan?.let { backupManager.restore(uri, it, onProgress) }
            val secondResult = afterScan?.let {
                _uiState.update { state ->
                    state.copy(
                        backupTransferProgress = BackupTransferProgressUpdate(
                            operation = BackupOperationType.IMPORT,
                            step = 0,
                            totalSteps = 1,
                            title = getString(Res.string.setup_restore_scanning_library),
                            detail = getString(Res.string.setup_restore_scanning_library_detail),
                        )
                    )
                }
                scanLibraryAndWait()
                backupManager.restore(uri, it, onProgress)
            }
            val result = mergeRestoreResults(
                firstResult, beforeScan?.selectedModules.orEmpty(),
                secondResult, afterScan?.selectedModules.orEmpty()
            )

            when (result) {
                is RestoreResult.Success -> {
                    _events.send(SetupEvent.RestoreCompleted(getString(Res.string.restore_completed_success)))
                }
                is RestoreResult.PartialFailure -> {
                    val canFinishSetup = result.succeeded.isNotEmpty() || !result.rolledBack
                    if (canFinishSetup) {
                        _events.send(
                            SetupEvent.RestoreCompleted(
                                getString(Res.string.restore_completed_partial_issues),
                            )
                        )
                    } else {
                        _events.send(
                            SetupEvent.Message(
                                getString(Res.string.restore_could_not_complete,
                                    result.failed.values.joinToString(),
                                ),
                            )
                        )
                    }
                }
                is RestoreResult.TotalFailure -> {
                    _events.send(SetupEvent.Message(getString(Res.string.restore_failed_format, result.error)))
                }
            }

            _uiState.update {
                it.copy(
                    isRestoringBackup = false,
                    restorePlan = null,
                    backupTransferProgress = null
                )
            }
        }
    }

    /** Runs a library scan and waits for it to end (or time out, so setup never hangs). */
    private suspend fun scanLibraryAndWait(): Boolean {
        syncManager.fullSync(deepScan = false)
        withTimeoutOrNull(SCAN_START_TIMEOUT_MS) { syncManager.isSyncing.first { it } }
        return withTimeoutOrNull(SCAN_FINISH_TIMEOUT_MS) { syncManager.isSyncing.first { !it } } != null
    }

    private companion object {
        const val SCAN_START_TIMEOUT_MS = 15_000L
        const val SCAN_FINISH_TIMEOUT_MS = 10 * 60_000L
        const val SCAN_FAILURE_GRACE_MS = 300L
    }

    private suspend fun completeSetup(syncAfter: Boolean) {
        userPreferencesRepository.setInitialSetupDone(true)
        if (syncAfter) {
            syncManager.fullSync(deepScan = false)
        }
    }
}
