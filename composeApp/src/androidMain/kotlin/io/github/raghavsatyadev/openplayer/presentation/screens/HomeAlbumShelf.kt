package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.ShelfPager
import io.github.raghavsatyadev.openplayer.data.model.Album
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImage
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.cd_album_art_of
import io.github.raghavsatyadev.openplayer.resources.home_shelf_albums
import io.github.raghavsatyadev.openplayer.resources.home_shelf_tracks_in
import io.github.raghavsatyadev.openplayer.resources.home_shelf_view_album
import io.github.raghavsatyadev.openplayer.resources.presentation_batch_b_queue_recently_played
import io.github.raghavsatyadev.openplayer.resources.stringResource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** The newest albums only: the shelf is a glance, the Library tab has them all. */
private const val HomeShelfAlbumLimit = 12

/** The tracks of the centred album, kept together with its title so the two never disagree. */
@Immutable
internal data class HomeAlbumTracks(val title: String, val songs: ImmutableList<Song>)

@Immutable
internal data class HomeAlbumShelfState(
    val albums: ImmutableList<Album>,
    val pagerState: PagerState,
    val shown: HomeAlbumTracks?,
)

@Composable
internal fun rememberHomeAlbumShelfState(playerViewModel: PlayerViewModel): HomeAlbumShelfState {
    LaunchedEffect(playerViewModel) { playerViewModel.loadAlbumsIfNeeded() }
    val libraryAlbums by playerViewModel.albumsFlow.collectAsStateWithLifecycle()
    val albums = remember(libraryAlbums) {
        libraryAlbums.sortedByDescending { it.dateAdded }.take(HomeShelfAlbumLimit).toImmutableList()
    }
    val pagerState = rememberPagerState { albums.size }
    val centred = albums.getOrNull(pagerState.settledPage)
    // A new flow per album cancels the previous album's load.
    val tracksFlow = remember(centred?.id, centred?.title, playerViewModel) {
        centred?.let { album ->
            playerViewModel.observeAlbumSongs(album.id).map<List<Song>, HomeAlbumTracks?> { songs ->
                HomeAlbumTracks(
                    title = album.title,
                    songs = songs
                        .sortedWith(
                            compareBy<Song> { it.discNumber ?: 1 }
                                .thenBy { it.trackNumber.takeIf { n -> n > 0 } ?: Int.MAX_VALUE }
                                .thenBy { it.title.lowercase() }
                        )
                        .toImmutableList(),
                )
            }
        } ?: kotlinx.coroutines.flow.flowOf(null)
    }
    val tracks by tracksFlow.collectAsStateWithLifecycle(initialValue = null)
    return HomeAlbumShelfState(
        albums = albums,
        pagerState = pagerState,
        shown = tracks?.takeIf { albums.isNotEmpty() && it.songs.isNotEmpty() },
    )
}

/** Album cards on a shelf. The centred card opens its album; a neighbour first moves to centre. */
@Composable
internal fun HomeAlbumShelf(
    albums: ImmutableList<Album>,
    pagerState: PagerState,
    onOpenAlbum: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onOpenRecentlyPlayed: (() -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.home_shelf_albums),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            // The track list below follows the shelf, so recent plays are reached from here.
            if (onOpenRecentlyPlayed != null) {
                TextButton(onClick = onOpenRecentlyPlayed) {
                    Text(stringResource(Res.string.presentation_batch_b_queue_recently_played))
                }
            }
        }
        ShelfPager(
            items = albums,
            pagerState = pagerState,
            key = { _, album -> album.id },
            modifier = Modifier.fillMaxWidth(),
        ) { index, album, isCentered ->
            HomeAlbumCard(
                album = album,
                isCentered = isCentered,
                onClick = {
                    if (isCentered) onOpenAlbum(album.id)
                    else scope.launch { pagerState.animateScrollToPage(index) }
                },
            )
        }
    }
}

@Composable
private fun HomeAlbumCard(album: Album, isCentered: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(24.dp)
    Card(
        onClick = onClick,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor =
                if (isCentered) colors.primaryContainer else colors.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SmartImage(
                model = album.albumArtUriString,
                contentDescription = stringResource(Res.string.cd_album_art_of, album.title),
                contentScale = ContentScale.Crop,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(108.dp),
            )
            val contentColor =
                if (isCentered) colors.onPrimaryContainer else colors.onSurface
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = album.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = album.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Home's primary playable list: the centred album's tracks, or the quick tracks. */
internal fun LazyListScope.homeTrackList(
    album: HomeAlbumTracks?,
    fallbackTitle: String,
    fallbackActionLabel: String,
    fallbackTracks: ImmutableList<Song>,
    currentSongId: String?,
    isPlaying: Boolean,
    onFallbackAction: () -> Unit,
    onViewAlbum: () -> Unit,
    onTrackClick: (Song) -> Unit,
    onTrackLongClick: (Song) -> Unit,
) {
    val tracks = album?.songs ?: fallbackTracks
    if (tracks.isEmpty()) return

    item(key = "quick_tracks_header", contentType = "quick_tracks_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = album?.let { stringResource(Res.string.home_shelf_tracks_in, it.title) }
                    ?: fallbackTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = if (album != null) onViewAlbum else onFallbackAction) {
                Text(
                    if (album != null) stringResource(Res.string.home_shelf_view_album)
                    else fallbackActionLabel
                )
            }
        }
    }

    items(
        items = tracks,
        key = { it.id },
        contentType = { "home_track_row" },
    ) { song ->
        HomeTrackRow(
            song = song,
            isCurrentSong = song.id == currentSongId,
            isPlaying = isPlaying,
            onClick = { onTrackClick(song) },
            onLongClick = { onTrackLongClick(song) },
        )
    }
}

@Composable
private fun HomeAlbumShelfSample() {
    HomeAlbumShelf(
        albums = PreviewFixtures.sampleAlbums,
        pagerState = rememberPagerState { PreviewFixtures.sampleAlbums.size },
        onOpenAlbum = {},
        onOpenRecentlyPlayed = {},
        modifier = Modifier.padding(vertical = 12.dp),
    )
}

@Preview(name = "Home album shelf light", showBackground = true)
@Composable
private fun HomeAlbumShelfLightPreview() {
    OpenPlayerPreview(darkTheme = false) { HomeAlbumShelfSample() }
}

@Preview(name = "Home album shelf dark", showBackground = true)
@Composable
private fun HomeAlbumShelfDarkPreview() {
    OpenPlayerPreview(darkTheme = true) { HomeAlbumShelfSample() }
}
