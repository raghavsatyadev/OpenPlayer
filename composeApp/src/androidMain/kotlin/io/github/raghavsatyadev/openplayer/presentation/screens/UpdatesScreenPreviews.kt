package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.update.AppRelease
import io.github.raghavsatyadev.openplayer.data.update.UpdateChannel
import io.github.raghavsatyadev.openplayer.data.update.UpdateStatus
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.UpdatesUiState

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
