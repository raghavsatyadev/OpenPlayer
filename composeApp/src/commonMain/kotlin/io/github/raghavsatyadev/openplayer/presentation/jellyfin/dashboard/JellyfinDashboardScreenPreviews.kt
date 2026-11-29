package io.github.raghavsatyadev.openplayer.presentation.jellyfin.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import kotlinx.collections.immutable.persistentListOf

@Preview
@Composable
private fun JellyfinDashboardScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        JellyfinDashboardScreenContent(
            playlists = PreviewFixtures.sampleJellyfinPlaylists,
            isSyncing = false,
            syncMessage = null,
            username = "demo-user",
            libraries = PreviewFixtures.sampleJellyfinLibraries,
            librariesLoadFailed = false,
            selectedLibraryIds = setOf("lib-music"),
            librarySelectionNeedsSync = false,
            onBack = {},
            onSelectLibraries = {},
            onSyncAll = {},
            onSyncPlaylist = {},
            onDeletePlaylist = {},
            onLoadPlaylistSongs = {},
            onLogout = {},
        )
    }
}

@Preview
@Composable
private fun JellyfinDashboardScreenDarkSyncingPreview() {
    OpenPlayerPreview(darkTheme = true) {
        JellyfinDashboardScreenContent(
            playlists = persistentListOf(),
            isSyncing = true,
            syncMessage = "Syncing 28 tracks from Jellyfin...",
            username = "demo-user",
            libraries = PreviewFixtures.sampleJellyfinLibraries,
            librariesLoadFailed = false,
            selectedLibraryIds = setOf("lib-music", "lib-live"),
            librarySelectionNeedsSync = true,
            onBack = {},
            onSelectLibraries = {},
            onSyncAll = {},
            onSyncPlaylist = {},
            onDeletePlaylist = {},
            onLoadPlaylistSongs = {},
            onLogout = {},
        )
    }
}
