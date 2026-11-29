package io.github.raghavsatyadev.openplayer.presentation.navidrome.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import kotlinx.collections.immutable.persistentListOf

@Preview
@Composable
private fun NavidromeDashboardScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        NavidromeDashboardScreenContent(
            playlists = PreviewFixtures.sampleNavidromePlaylists,
            isSyncing = false,
            syncProgress = null,
            syncMessage = null,
            selectedPlaylistSongs = persistentListOf(),
            selectedPlaylistName = null,
            musicFolders = PreviewFixtures.sampleNavidromeFolders,
            musicFoldersLoadFailed = false,
            selectedMusicFolderIds = setOf("0"),
            librarySelectionNeedsSync = false,
            username = "demo-user",
            lastSyncTime = 1_720_000_000L,
            onBack = {},
            onSyncAll = {},
            onSelectMusicFolders = {},
            onSyncPlaylist = {},
            onDeletePlaylist = {},
            onLoadPlaylistSongs = {},
            onLogout = {},
        )
    }
}

@Preview
@Composable
private fun NavidromeDashboardScreenDarkSyncingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        NavidromeDashboardScreenContent(
            playlists = PreviewFixtures.sampleNavidromePlaylists,
            isSyncing = true,
            syncProgress = 0.65f,
            syncMessage = "Syncing playlists from Subsonic...",
            selectedPlaylistSongs = PreviewFixtures.sampleSongs,
            selectedPlaylistName = "Subsonic Mix",
            musicFolders = PreviewFixtures.sampleNavidromeFolders,
            musicFoldersLoadFailed = false,
            selectedMusicFolderIds = setOf("0", "1"),
            librarySelectionNeedsSync = true,
            username = "demo-user",
            lastSyncTime = 0L,
            onBack = {},
            onSyncAll = {},
            onSelectMusicFolders = {},
            onSyncPlaylist = {},
            onDeletePlaylist = {},
            onLoadPlaylistSongs = {},
            onLogout = {},
        )
    }
}
