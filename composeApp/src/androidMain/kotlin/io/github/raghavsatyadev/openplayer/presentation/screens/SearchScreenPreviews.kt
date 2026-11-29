package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.model.SearchFilterType
import io.github.raghavsatyadev.openplayer.data.model.SearchResultItem
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import kotlinx.collections.immutable.persistentListOf

@Preview
@Composable
private fun SearchScreenGenreBrowseLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        SearchScreenContent(
            searchQuery = "",
            genres = PreviewFixtures.sampleGenres,
        )
    }
}

@Preview
@Composable
private fun SearchScreenResultsDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        SearchScreenContent(
            searchQuery = "orbit",
            currentFilter = SearchFilterType.ALL,
            searchResults = persistentListOf(
                SearchResultItem.SongItem(PreviewFixtures.sampleSongs[0]),
                SearchResultItem.SongItem(PreviewFixtures.sampleSongs[1]),
                SearchResultItem.AlbumItem(PreviewFixtures.sampleAlbums[0]),
                SearchResultItem.ArtistItem(PreviewFixtures.sampleArtists[0]),
                SearchResultItem.PlaylistItem(PreviewFixtures.samplePlaylists[0]),
            ),
            currentPlayingSongId = PreviewFixtures.sampleSongs[0].id,
            isPlaying = true,
        )
    }
}
