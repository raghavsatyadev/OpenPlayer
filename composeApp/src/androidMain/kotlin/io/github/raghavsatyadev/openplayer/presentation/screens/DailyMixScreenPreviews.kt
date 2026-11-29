package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures

@Preview
@Composable
private fun DailyMixScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        DailyMixScreenContent(
            dailyMixSongs = PreviewFixtures.sampleSongs,
            currentSongId = PreviewFixtures.sampleSongs.first().id,
            isPlaying = true,
        )
    }
}

@Preview
@Composable
private fun DailyMixScreenDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        DailyMixScreenContent(
            dailyMixSongs = PreviewFixtures.sampleSongs,
            currentSongId = PreviewFixtures.sampleSongs[1].id,
            isPlaying = false,
        )
    }
}
