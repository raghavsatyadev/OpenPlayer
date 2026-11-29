package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun AboutScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        AboutScreenContent(
            versionName = "2.4.0-preview",
            onNavigationIconClick = {},
            onVersionLongPress = {},
            onOpenLicenses = {},
            onOpenUrl = {},
        )
    }
}

@Preview
@Composable
private fun AboutScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        AboutScreenContent(
            versionName = "2.4.0-preview",
            onNavigationIconClick = {},
            onVersionLongPress = {},
            onOpenLicenses = {},
            onOpenUrl = {},
        )
    }
}
