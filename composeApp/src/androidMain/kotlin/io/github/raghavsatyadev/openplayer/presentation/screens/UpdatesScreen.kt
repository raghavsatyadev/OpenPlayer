@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.openplayer.presentation.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import org.koin.compose.viewmodel.koinViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergyBar
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyCometPill
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyOpenRing
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.openplayer.data.update.AppRelease
import io.github.raghavsatyadev.openplayer.data.update.UpdateChannel
import io.github.raghavsatyadev.openplayer.data.update.UpdateError
import io.github.raghavsatyadev.openplayer.data.update.UpdateStatus
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.UpdatesUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.UpdatesViewModel
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.window.DialogProperties

@Composable
fun UpdatesScreen(
    onBack: () -> Unit,
    onOpenBackup: () -> Unit,
    viewModel: UpdatesViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var switchRelease by rememberSaveable { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onResume() }

    UpdatesScreenContent(
        state = state,
        onBack = onBack,
        onCheck = viewModel::checkNow,
        onInstall = viewModel::downloadAndInstall,
        onCancel = viewModel::cancel,
        onDismiss = viewModel::dismissError,
        onAllowInstalls = {
            context.startActivitySafely(
                Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:${context.packageName}".toUri())
            )
        },
        onOpenPrompt = { intent -> context.startActivitySafely(Intent(intent as Intent)) },
        onOpenUrl = { url -> context.openUrl(url) },
        onShowSwitch = { switchRelease = it.versionName },
        onChannelSelected = { key -> UpdateChannel.fromStorageKey(key)?.let(viewModel::setChannel) },
        onAutoCheckChanged = viewModel::setAutoCheck,
    )

    val pendingSwitch = (state.status as? UpdateStatus.Available)?.release
        ?.takeIf { switchRelease != null && it.versionName == switchRelease }
    if (pendingSwitch != null) {
        ChannelSwitchDialog(
            release = pendingSwitch,
            onBackup = {
                switchRelease = null
                onOpenBackup()
            },
            onDownload = {
                context.openUrl(pendingSwitch.apkUrl)
            },
            onUninstall = {
                context.startActivitySafely(Intent(Intent.ACTION_DELETE, "package:${context.packageName}".toUri()))
            },
            onDismiss = { switchRelease = null }
        )
    }
}

@Composable
internal fun UpdatesScreenContent(
    state: UpdatesUiState,
    onBack: () -> Unit,
    onCheck: () -> Unit,
    onInstall: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onAllowInstalls: () -> Unit,
    onOpenPrompt: (Any) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowSwitch: (AppRelease) -> Unit,
    onChannelSelected: (String) -> Unit,
    onAutoCheckChanged: (Boolean) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(Res.string.updates_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBack,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    ) {
                        Icon(vectorResource(Res.drawable.rounded_arrow_back_24), contentDescription = stringResource(Res.string.auth_cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            )
        }
    ) { scaffoldPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = scaffoldPadding.calculateTopPadding() + 12.dp,
                end = 16.dp,
                bottom = MiniPlayerHeight + MiniPlayerBottomSpacer +
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "status") {
                UpdateStatusCard(
                    state = state,
                    onCheck = onCheck,
                    onInstall = onInstall,
                    onCancel = onCancel,
                    onDismiss = onDismiss,
                    onAllowInstalls = onAllowInstalls,
                    onOpenPrompt = onOpenPrompt,
                    onOpenUrl = onOpenUrl,
                    onShowSwitch = onShowSwitch,
                )
            }
            item(key = "settings") {
                ExpressiveSettingsGroup {
                    ThemeSelectorItem(
                        label = stringResource(Res.string.updates_channel_title),
                        description = stringResource(
                            when (state.selectedChannel) {
                                UpdateChannel.STABLE -> Res.string.updates_channel_stable_description
                                UpdateChannel.ALPHA -> Res.string.updates_channel_alpha_description
                            }
                        ),
                        options = mapOf(
                            UpdateChannel.STABLE.storageKey to stringResource(Res.string.updates_channel_stable_source),
                            UpdateChannel.ALPHA.storageKey to stringResource(Res.string.updates_channel_alpha_source),
                        ),
                        optionDescriptions = mapOf(
                            UpdateChannel.STABLE.storageKey to stringResource(Res.string.updates_channel_stable_description),
                            UpdateChannel.ALPHA.storageKey to stringResource(Res.string.updates_channel_alpha_description),
                        ),
                        selectedKey = state.selectedChannel.storageKey,
                        onSelectionChanged = onChannelSelected,
                        leadingIcon = {
                            Icon(vectorResource(Res.drawable.rounded_new_releases_filled_24), contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                    SwitchSettingItem(
                        title = stringResource(Res.string.updates_auto_check_title),
                        subtitle = stringResource(Res.string.updates_auto_check_subtitle),
                        checked = state.autoCheckEnabled,
                        onCheckedChange = onAutoCheckChanged,
                        leadingIcon = {
                            Icon(vectorResource(Res.drawable.rounded_schedule_filled_24), contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun UpdatesScreenAvailableLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        UpdatesScreenContent(
            state = UpdatesUiState(
                installedVersion = "0.4.0",
                installedChannel = UpdateChannel.STABLE,
                selectedChannel = UpdateChannel.STABLE,
                autoCheckEnabled = true,
                status = UpdateStatus.Available(
                    release = AppRelease(
                        channel = UpdateChannel.STABLE,
                        versionName = "0.5.0",
                        versionCode = 5L,
                        apkUrl = "https://example.org/openplayer-0.5.0.apk",
                        apkSizeBytes = 28_500_000L,
                        pageUrl = "https://github.com/raghavsatyadev/OpenPlayer/releases",
                    ),
                    requiresReinstall = false,
                ),
            ),
            onBack = {},
            onCheck = {},
            onInstall = {},
            onCancel = {},
            onDismiss = {},
            onAllowInstalls = {},
            onOpenPrompt = {},
            onOpenUrl = {},
            onShowSwitch = {},
            onChannelSelected = {},
            onAutoCheckChanged = {},
        )
    }
}

@Preview
@Composable
private fun UpdatesScreenUpToDateDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        UpdatesScreenContent(
            state = UpdatesUiState(
                installedVersion = "0.4.0",
                installedChannel = UpdateChannel.STABLE,
                selectedChannel = UpdateChannel.ALPHA,
                autoCheckEnabled = false,
                status = UpdateStatus.UpToDate(UpdateChannel.STABLE),
            ),
            onBack = {},
            onCheck = {},
            onInstall = {},
            onCancel = {},
            onDismiss = {},
            onAllowInstalls = {},
            onOpenPrompt = {},
            onOpenUrl = {},
            onShowSwitch = {},
            onChannelSelected = {},
            onAutoCheckChanged = {},
        )
    }
}

@Composable
private fun UpdateStatusCard(
    state: UpdatesUiState,
    onCheck: () -> Unit,
    onInstall: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
    onAllowInstalls: () -> Unit,
    onOpenPrompt: (Any) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShowSwitch: (AppRelease) -> Unit,
) {
    val appHue = LocalAppEnergyHue.current
    GlassPanel(
        shape = RoundedCornerShape(24.dp),
        hue = appHue,
        glow = { 1f },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(
                    vectorResource(Res.drawable.rounded_system_update_filled_24),
                    contentDescription = null,
                    tint = appHue.core,
                    modifier = Modifier.size(32.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(Res.string.updates_installed_version, state.installedVersion),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(channelSource(state.installedChannel)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = statusMessage(state),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            when (val status = state.status) {
                UpdateStatus.Idle -> PrimaryAction(stringResource(Res.string.updates_action_check), onCheck)
                UpdateStatus.Checking -> EnergyOpenRing(size = 28.dp)
                is UpdateStatus.UpToDate -> SecondaryAction(stringResource(Res.string.updates_action_check_again), onCheck)
                is UpdateStatus.Available -> {
                    if (status.requiresReinstall) {
                        PrimaryAction(stringResource(Res.string.updates_action_switch)) { onShowSwitch(status.release) }
                    } else {
                        PrimaryAction(stringResource(Res.string.updates_action_install), onInstall)
                    }
                    SecondaryAction(stringResource(Res.string.updates_action_release_notes)) {
                        onOpenUrl(status.release.pageUrl)
                    }
                }
                is UpdateStatus.Downloading -> {
                    if (status.progress != null) {
                        EnergyBar(progress = { status.progress }, hue = appHue, modifier = Modifier.fillMaxWidth())
                    } else {
                        EnergyCometPill(text = stringResource(Res.string.updates_action_install), active = true)
                    }
                    SecondaryAction(stringResource(Res.string.updates_action_cancel), onCancel)
                }
                is UpdateStatus.AwaitingInstallPermission -> {
                    PrimaryAction(stringResource(Res.string.updates_action_allow_installs), onAllowInstalls)
                    SecondaryAction(stringResource(Res.string.updates_action_cancel), onCancel)
                }
                // The committed session is decided in the system prompt (its Cancel aborts it).
                is UpdateStatus.AwaitingConfirmation ->
                    PrimaryAction(stringResource(Res.string.updates_action_open_prompt)) { onOpenPrompt(status.confirmIntent) }
                is UpdateStatus.Installing -> EnergyCometPill(text = stringResource(Res.string.updates_action_install), active = true)
                is UpdateStatus.Failed -> {
                    PrimaryAction(stringResource(Res.string.updates_action_check_again), onCheck)
                    SecondaryAction(stringResource(Res.string.updates_action_dismiss), onDismiss)
                }
            }
        }
    }
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    EnergyButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}

@Composable
private fun SecondaryAction(label: String, onClick: () -> Unit) {
    EnergySecondaryButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(label) }
}

@Composable
private fun statusMessage(state: UpdatesUiState): String = when (val status = state.status) {
    UpdateStatus.Idle -> stringResource(Res.string.updates_status_idle)
    UpdateStatus.Checking -> stringResource(Res.string.updates_status_checking)
    is UpdateStatus.UpToDate -> stringResource(Res.string.updates_status_up_to_date,
        stringResource(channelLabel(status.channel))
    )
    is UpdateStatus.Available -> when {
        !status.requiresReinstall -> stringResource(Res.string.updates_status_available, status.release.versionName)
        status.release.channel != state.installedChannel -> stringResource(Res.string.updates_status_reinstall,
            status.release.versionName,
            stringResource(channelLabel(status.release.channel))
        )
        else -> stringResource(Res.string.updates_status_reinstall_signature, status.release.versionName)
    }
    is UpdateStatus.Downloading -> status.progress
        ?.let { stringResource(Res.string.updates_status_downloading_progress, status.release.versionName, (it * 100).toInt()) }
        ?: stringResource(Res.string.updates_status_downloading, status.release.versionName)
    is UpdateStatus.AwaitingInstallPermission -> stringResource(Res.string.updates_status_permission, status.release.versionName)
    is UpdateStatus.AwaitingConfirmation -> stringResource(Res.string.updates_status_confirm, status.release.versionName)
    is UpdateStatus.Installing -> stringResource(Res.string.updates_status_installing, status.release.versionName)
    is UpdateStatus.Failed -> stringResource(
        when (status.error) {
            UpdateError.CHECK_FAILED -> Res.string.updates_error_check
            UpdateError.NOTHING_PUBLISHED -> Res.string.updates_error_nothing_published
            UpdateError.DOWNLOAD_FAILED -> Res.string.updates_error_download
            UpdateError.INVALID_APK -> Res.string.updates_error_invalid_apk
            UpdateError.NOT_NEWER -> Res.string.updates_error_not_newer
            UpdateError.INSTALL_FAILED -> Res.string.updates_error_install
        }
    )
}

@Composable
private fun ChannelSwitchDialog(
    release: AppRelease,
    onBackup: () -> Unit,
    onDownload: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val appHue = LocalAppEnergyHue.current
    EnergyDialog(
        onDismissRequest = onDismiss,
        hue = appHue,
        title = { Text(stringResource(Res.string.updates_switch_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(Res.string.updates_switch_dialog_body))
                Text(stringResource(Res.string.updates_switch_step_backup))
                EnergySecondaryButton(onClick = onBackup, hue = appHue, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.updates_switch_action_backup))
                }
                Text(stringResource(Res.string.updates_switch_step_download_alpha, release.versionName))
                EnergySecondaryButton(onClick = onDownload, hue = appHue, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.updates_switch_action_download))
                }
                Text(stringResource(Res.string.updates_switch_step_uninstall))
                EnergySecondaryButton(onClick = onUninstall, hue = EnergyHue.Coral, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(Res.string.updates_switch_action_uninstall))
                }
            }
        },
        confirmButton = {
            EnergyGhostButton(onClick = onDismiss, hue = appHue) {
                Text(stringResource(Res.string.updates_switch_action_close))
            }
        },
    )
}

private fun channelLabel(channel: UpdateChannel): StringResource = when (channel) {
    UpdateChannel.STABLE -> Res.string.updates_channel_stable
    UpdateChannel.ALPHA -> Res.string.updates_channel_alpha
}

private fun channelSource(channel: UpdateChannel): StringResource = when (channel) {
    UpdateChannel.STABLE -> Res.string.updates_channel_stable_source
    UpdateChannel.ALPHA -> Res.string.updates_channel_alpha_source
}

private fun Context.openUrl(url: String) = startActivitySafely(Intent(Intent.ACTION_VIEW, url.toUri()))

private fun Context.startActivitySafely(intent: Intent) {
    try {
        startActivity(intent)
    } catch (error: ActivityNotFoundException) {
        Logger.w(error) { "No activity for $intent" }
    }
}
