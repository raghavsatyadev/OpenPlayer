package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AccountsUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ExternalServiceAccount
import kotlinx.collections.immutable.persistentListOf

@Preview
@Composable
private fun AccountsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        AccountsScreenContent(
            uiState = AndroidPreviewFixtures.sampleAccountsUiState,
        )
    }
}

@Preview
@Composable
private fun AccountsScreenDarkDisconnectedPreview() {
    OpenPlayerPreview(darkTheme = true) {
        AccountsScreenContent(
            uiState = AccountsUiState(
                connectedAccounts = emptyList(),
                disconnectedServices = persistentListOf(
                    ExternalServiceAccount.NAVIDROME,
                    ExternalServiceAccount.JELLYFIN,
                    ExternalServiceAccount.LISTENBRAINZ,
                ),
            ),
        )
    }
}
