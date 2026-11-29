package io.github.raghavsatyadev.openplayer.presentation.components.external

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures

@Preview
@Composable
private fun ExternalPlayerOverlayLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        ExternalPlayerOverlayContent(
            stablePlayerState = PreviewFixtures.sampleStablePlayerState,
            playbackPosition = 92_000L,
        )
    }
}

@Preview
@Composable
private fun ExternalPlayerOverlayDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        ExternalPlayerOverlayContent(
            stablePlayerState = PreviewFixtures.sampleStablePlayerState.copy(isPlaying = false),
            playbackPosition = 45_000L,
        )
    }
}
