package io.github.raghavsatyadev.openplayer.presentation.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun OpenPlayerSplashLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        OpenPlayerSplash(
            systemSplashGone = false,
            onFinished = {},
        )
    }
}

@Preview
@Composable
private fun OpenPlayerSplashDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        OpenPlayerSplash(
            systemSplashGone = false,
            onFinished = {},
        )
    }
}
