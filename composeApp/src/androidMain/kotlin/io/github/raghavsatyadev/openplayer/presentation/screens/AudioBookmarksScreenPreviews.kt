package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.data.database.AudioBookmarkEntity
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures

private val sampleAudioBookmarks = listOf(
    AudioBookmarkEntity(
        id = 1L,
        songId = PreviewFixtures.sampleSongs[0].id,
        songTitle = PreviewFixtures.sampleSongs[0].title,
        artistName = PreviewFixtures.sampleSongs[0].artist,
        albumArtUri = null,
        title = "Synth drop intro",
        timestampMs = 46_000L,
        createdTime = 1_720_000_000_000L,
    ),
    AudioBookmarkEntity(
        id = 2L,
        songId = PreviewFixtures.sampleSongs[0].id,
        songTitle = PreviewFixtures.sampleSongs[0].title,
        artistName = PreviewFixtures.sampleSongs[0].artist,
        albumArtUri = null,
        title = "Analog bridge",
        timestampMs = 132_000L,
        createdTime = 1_719_900_000_000L,
    ),
)

private val sampleBookmarkFolders = listOf(
    AudioBookmarkFolder(
        song = PreviewFixtures.sampleSongs[0],
        bookmarks = sampleAudioBookmarks,
    ),
    AudioBookmarkFolder(
        song = PreviewFixtures.sampleSongs[1],
        bookmarks = listOf(
            AudioBookmarkEntity(
                id = 3L,
                songId = PreviewFixtures.sampleSongs[1].id,
                songTitle = PreviewFixtures.sampleSongs[1].title,
                artistName = PreviewFixtures.sampleSongs[1].artist,
                albumArtUri = null,
                title = "Chorus harmony",
                timestampMs = 78_000L,
                createdTime = 1_719_800_000_000L,
            )
        ),
    ),
)

@Preview
@Composable
private fun AudioBookmarksScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        AudioBookmarksScreenContent(
            folders = sampleBookmarkFolders,
        )
    }
}

@Preview
@Composable
private fun AudioBookmarksScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        AudioBookmarksScreenContent(
            folders = emptyList(),
        )
    }
}

@Preview
@Composable
private fun AudioBookmarkFolderScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        AudioBookmarkFolderScreenContent(
            song = PreviewFixtures.sampleSongs[0],
            songBookmarks = sampleAudioBookmarks,
        )
    }
}

@Preview
@Composable
private fun AudioBookmarkFolderScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        AudioBookmarkFolderScreenContent(
            song = PreviewFixtures.sampleSongs[0],
            songBookmarks = emptyList(),
        )
    }
}
