package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun SetupScreenWelcomeLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SetupScreenContent(initialPageIndex = 0)
    }
}

@Preview
@Composable
private fun SetupScreenThemeSelectionDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SetupScreenContent(initialPageIndex = 1)
    }
}
