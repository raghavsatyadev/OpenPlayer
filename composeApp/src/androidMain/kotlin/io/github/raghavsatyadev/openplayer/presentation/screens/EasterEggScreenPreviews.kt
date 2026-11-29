package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun EasterEggScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        EasterEggScreenContent(isMiniPlayerVisible = false)
    }
}

@Preview
@Composable
private fun EasterEggScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        EasterEggScreenContent(isMiniPlayerVisible = true)
    }
}
