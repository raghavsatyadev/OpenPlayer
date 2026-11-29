package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.stats.StatsTimeRange
import io.github.raghavsatyadev.openplayer.presentation.model.RecentlyPlayedSongUiModel
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private val sampleRecentlyPlayedSongs = PreviewFixtures.sampleSongs
    .mapIndexed { idx, song ->
        RecentlyPlayedSongUiModel(
            song = song,
            lastPlayedTimestamp = 1_720_000_000_000L - idx * 3_600_000L,
        )
    }
    .toImmutableList()

@Preview
@Composable
private fun RecentlyPlayedScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        RecentlyPlayedScreenContent(
            recentlyPlayedSongs = sampleRecentlyPlayedSongs,
            selectedRange = StatsTimeRange.WEEK,
            currentSongId = PreviewFixtures.sampleSongs.first().id,
            isPlaying = true,
        )
    }
}

@Preview
@Composable
private fun RecentlyPlayedScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        RecentlyPlayedScreenContent(
            recentlyPlayedSongs = persistentListOf(),
            selectedRange = StatsTimeRange.DAY,
        )
    }
}
