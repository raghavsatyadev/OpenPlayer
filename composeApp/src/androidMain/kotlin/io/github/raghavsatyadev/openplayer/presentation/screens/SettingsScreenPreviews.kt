package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun SettingsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SettingsScreenContent()
    }
}

@Preview
@Composable
private fun SettingsScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SettingsScreenContent()
    }
}
