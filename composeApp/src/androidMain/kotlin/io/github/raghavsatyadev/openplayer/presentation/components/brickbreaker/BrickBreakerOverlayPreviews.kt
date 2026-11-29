package io.github.raghavsatyadev.openplayer.presentation.components.brickbreaker

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview

@Preview
@Composable
private fun BrickBreakerOverlayLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        BrickBreakerOverlay(
            isMiniPlayerVisible = false,
            onPlayRandom = {},
            onClose = {},
        )
    }
}

@Preview
@Composable
private fun BrickBreakerOverlayDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        BrickBreakerOverlay(
            isMiniPlayerVisible = true,
            onPlayRandom = {},
            onClose = {},
        )
    }
}
