package io.github.raghavsatyadev.openplayer.presentation.navidrome.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun NavidromeLoginScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        NavidromeLoginScreenContent(
            serverUrl = "https://navidrome.example.org",
            username = "demo-user",
            password = "preview-password-placeholder",
        )
    }
}

@Preview
@Composable
private fun NavidromeLoginScreenDarkLoadingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        NavidromeLoginScreenContent(
            serverUrl = "http://192.168.1.25:4533",
            username = "demo-user",
            password = "preview-password-placeholder",
            isLoading = true,
        )
    }
}
