package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.data.model.LibraryTabId
import io.github.raghavsatyadev.openplayer.data.model.StorageFilter
import io.github.raghavsatyadev.openplayer.presentation.components.subcomps.EnhancedSongListItem
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.utils.SegmentedItemShapeDefaults
import io.github.raghavsatyadev.openplayer.presentation.utils.getSegmentedItemShape
import kotlinx.collections.immutable.persistentListOf

private val sampleLibraryTabs = persistentListOf(
    LibraryTabId.SONGS.storageKey,
    LibraryTabId.ALBUMS.storageKey,
    LibraryTabId.ARTISTS.storageKey,
    LibraryTabId.PLAYLISTS.storageKey,
    LibraryTabId.FOLDERS.storageKey,
    LibraryTabId.LIKED.storageKey,
)

@Preview
@Composable
private fun LibraryScreenLightPreview() {
    val songs = PreviewFixtures.sampleSongs
    OpenPlayerPreview(darkTheme = false) {
        LibraryScreenContent(
            tabTitles = sampleLibraryTabs,
            visibleCurrentTabId = LibraryTabId.SONGS,
            currentTabIndex = 0,
            isShuffleEnabled = true,
            tabPageContent = { tabId, bottomBarHeightDp ->
                when (tabId) {
                    LibraryTabId.SONGS -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp)
                                .clip(SegmentedItemShapeDefaults.LibraryContainerShape),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            contentPadding = PaddingValues(bottom = bottomBarHeightDp + 24.dp),
                        ) {
                            itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                                EnhancedSongListItem(
                                    song = song,
                                    isPlaying = index == 0,
                                    isCurrentSong = index == 0,
                                    customShape = getSegmentedItemShape(index, songs.size),
                                    onMoreOptionsClick = {},
                                    onClick = {},
                                )
                            }
                        }
                    }

                    else -> Unit
                }
            },
        )
    }
}

@Preview
@Composable
private fun LibraryScreenCompactDarkEmptyPreview() {
    OpenPlayerPreview(darkTheme = true) {
        LibraryScreenContent(
            tabTitles = sampleLibraryTabs,
            visibleCurrentTabId = LibraryTabId.SONGS,
            currentTabIndex = 0,
            isCompactNavigation = true,
            isLibraryContentEmpty = true,
            tabPageContent = { _, bottomBarHeightDp ->
                LibraryExpressiveEmptyState(
                    tabId = LibraryTabId.SONGS,
                    storageFilter = StorageFilter.ALL,
                    bottomBarHeight = bottomBarHeightDp,
                )
            },
        )
    }
}
