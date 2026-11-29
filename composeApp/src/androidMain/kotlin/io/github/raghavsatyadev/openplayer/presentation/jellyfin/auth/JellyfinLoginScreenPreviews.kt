package io.github.raghavsatyadev.openplayer.presentation.jellyfin.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun JellyfinLoginScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        JellyfinLoginScreenContent(
            serverUrl = "https://music.example.org",
            username = "demo-user",
            password = "preview-password-placeholder",
        )
    }
}

@Preview
@Composable
private fun JellyfinLoginScreenDarkLoadingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        JellyfinLoginScreenContent(
            serverUrl = "http://192.168.1.40:8096",
            username = "demo-user",
            password = "preview-password-placeholder",
            isLoading = true,
        )
    }
}
