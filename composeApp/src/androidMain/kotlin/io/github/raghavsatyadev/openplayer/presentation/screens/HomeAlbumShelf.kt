package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.ShelfPageIndicator
import io.github.raghavsatyadev.appkit.components.ShelfPager
import androidx.compose.ui.semantics.clearAndSetSemantics
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergySectionHeader
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.motion.AppMotion
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.openplayer.data.model.Album
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImage
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.HomeAlbumTracks
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.HomeAlbumTracksState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.cd_album_art_of
import io.github.raghavsatyadev.openplayer.resources.home_shelf_albums
import io.github.raghavsatyadev.openplayer.resources.home_shelf_tracks_in
import io.github.raghavsatyadev.openplayer.resources.home_shelf_view_album
import io.github.raghavsatyadev.openplayer.resources.presentation_batch_b_queue_recently_played
import io.github.raghavsatyadev.openplayer.resources.stringResource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

/** The newest albums only: the shelf is a glance, the Library tab has them all. */
private const val HomeShelfAlbumLimit = 12

@Immutable
internal data class HomeAlbumShelfState(
    val albums: ImmutableList<Album>,
    val pagerState: PagerState,
    val tracksState: HomeAlbumTracksState,
) {
    /** The album whose tracks are on screen: the loaded one, or the previous one kept while loading. */
    val shown: HomeAlbumTracks?
        get() = when (tracksState) {
            is HomeAlbumTracksState.Loaded -> tracksState.tracks
            is HomeAlbumTracksState.Loading -> tracksState.previousTracks
            HomeAlbumTracksState.Idle,
            is HomeAlbumTracksState.Empty,
            -> null
        }?.takeIf { albums.isNotEmpty() }
}

/** A long-pressed Home row, with the queue it was on screen with. */
internal data class HomeSongOptions(val song: Song, val queue: ImmutableList<Song>, val queueName: String)

@Composable
internal fun rememberHomeAlbumShelfState(playerViewModel: PlayerViewModel): HomeAlbumShelfState {
    LaunchedEffect(playerViewModel) { playerViewModel.loadAlbumsIfNeeded() }
    val libraryAlbums by playerViewModel.albumsFlow.collectAsStateWithLifecycle()
    val albums = remember(libraryAlbums) {
        libraryAlbums.sortedByDescending { it.dateAdded }.take(HomeShelfAlbumLimit).toImmutableList()
    }
    val pagerState = rememberPagerState { albums.size }
    val centred = albums.getOrNull(pagerState.settledPage)
    LaunchedEffect(centred?.id, centred?.title, playerViewModel) {
        playerViewModel.selectHomeShelfAlbum(centred)
    }
    val rawTracksState by playerViewModel.homeAlbumTracksState.collectAsStateWithLifecycle()
    val currentTracksState = rawTracksState
    val lastLoadedTracks = remember { mutableStateOf<HomeAlbumTracks?>(null) }
    SideEffect {
        when {
            centred == null -> lastLoadedTracks.value = null
            currentTracksState is HomeAlbumTracksState.Loaded && currentTracksState.tracks.albumId == centred.id -> {
                lastLoadedTracks.value = currentTracksState.tracks
            }
            currentTracksState is HomeAlbumTracksState.Empty && currentTracksState.albumId == centred.id -> {
                lastLoadedTracks.value = null
            }
        }
    }
    val tracksState = when {
        centred == null -> HomeAlbumTracksState.Idle
        currentTracksState is HomeAlbumTracksState.Loaded && currentTracksState.tracks.albumId == centred.id -> currentTracksState
        currentTracksState is HomeAlbumTracksState.Empty && currentTracksState.albumId == centred.id -> currentTracksState
        else -> HomeAlbumTracksState.Loading(
            albumId = centred.id,
            title = centred.title,
            previousTracks = lastLoadedTracks.value,
        )
    }
    return HomeAlbumShelfState(
        albums = albums,
        pagerState = pagerState,
        tracksState = tracksState,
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
        EnergySectionHeader(
            title = stringResource(Res.string.home_shelf_albums),
            modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 4.dp),
            trailing =
                if (onOpenRecentlyPlayed != null) {
                    {
                        EnergyGhostButton(onClick = onOpenRecentlyPlayed) {
                            Text(stringResource(Res.string.presentation_batch_b_queue_recently_played))
                        }
                    }
                } else null,
        )
        ShelfPager(
            items = albums,
            pagerState = pagerState,
            key = { _, album -> album.id },
            showIndicator = false,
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
        if (albums.size > 1) {
            ShelfPageIndicator(
                pageCount = albums.size,
                currentPage = pagerState.currentPage,
                onPageClick = null,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun HomeAlbumCard(album: Album, isCentered: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val appHue = LocalAppEnergyHue.current
    val shape = RoundedCornerShape(24.dp)
    GlassPanel(
        modifier = if (isCentered) Modifier else Modifier.clearAndSetSemantics {},
        onClick = onClick,
        shape = shape,
        color = if (isCentered) colors.surfaceContainer else colors.surfaceContainerLow,
        hue = if (isCentered) appHue else null,
        glow = { if (isCentered) 0.72f else 0f },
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = album.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = album.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Home's primary playable list: the centred album's tracks, or the quick tracks. */
internal fun LazyListScope.homeTrackList(
    tracksState: HomeAlbumTracksState,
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
    val albumTitle: String?
    val tracks: ImmutableList<Song>
    when (tracksState) {
        is HomeAlbumTracksState.Loaded -> {
            albumTitle = tracksState.tracks.title
            tracks = tracksState.tracks.songs
        }
        is HomeAlbumTracksState.Loading -> {
            albumTitle = tracksState.title
            tracks = tracksState.previousTracks?.songs ?: persistentListOf()
        }
        HomeAlbumTracksState.Idle,
        is HomeAlbumTracksState.Empty,
        -> {
            albumTitle = null
            tracks = fallbackTracks
        }
    }
    if (albumTitle == null && tracks.isEmpty()) return

    item(key = "quick_tracks_header", contentType = "quick_tracks_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = albumTitle?.let { stringResource(Res.string.home_shelf_tracks_in, it) }
                    ?: fallbackTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = if (albumTitle != null) onViewAlbum else onFallbackAction) {
                Text(
                    if (albumTitle != null) stringResource(Res.string.home_shelf_view_album)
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
