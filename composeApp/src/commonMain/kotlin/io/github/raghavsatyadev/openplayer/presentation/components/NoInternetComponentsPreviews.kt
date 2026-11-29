package io.github.raghavsatyadev.openplayer.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun NoInternetScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        NoInternetScreen(onRetry = {})
    }
}

@Preview
@Composable
private fun NoInternetScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        NoInternetScreen(onRetry = {})
    }
}
