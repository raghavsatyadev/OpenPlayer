package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.model.RecentlyPlayedSongUiModel
import io.github.raghavsatyadev.openplayer.presentation.preview.AndroidPreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.recap.RecapEntry
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.HistoryPicksState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.HomeStatsOverviewState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private val sampleHomeRecentlyPlayed = PreviewFixtures.sampleSongs
    .mapIndexed { idx, song ->
        RecentlyPlayedSongUiModel(
            song = song,
            lastPlayedTimestamp = 1_720_000_000_000L - idx * 1_800_000L,
        )
    }
    .toImmutableList()

@Preview
@Composable
private fun HomeScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        HomeScreenContent(
            yourMixSongs = PreviewFixtures.sampleSongs,
            dailyMixSongs = PreviewFixtures.sampleSongs,
            recentlyPlayedSongs = sampleHomeRecentlyPlayed,
            historyPicks = HistoryPicksState(
                timeOfDay = PreviewFixtures.sampleSongs.take(4),
            ),
            homeStatsOverviewState = HomeStatsOverviewState.Ready(AndroidPreviewFixtures.sampleStatsSummary),
            recapHomeCard = RecapEntry(year = 2026, isSoFar = true),
            currentSongId = PreviewFixtures.sampleSongs.first().id,
            isPlaying = true,
        )
    }
}

@Preview
@Composable
private fun HomeScreenDarkEmptyPreview() {
    OpenPlayerPreview(darkTheme = true) {
        HomeScreenContent(
            yourMixSongs = persistentListOf(),
            dailyMixSongs = persistentListOf(),
            recentlyPlayedSongs = persistentListOf(),
            homeStatsOverviewState = HomeStatsOverviewState.Empty,
            shouldShowYourMixLoadingPlaceholder = false,
        )
    }
}
