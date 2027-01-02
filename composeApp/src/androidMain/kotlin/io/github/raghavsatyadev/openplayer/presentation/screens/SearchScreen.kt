package io.github.raghavsatyadev.openplayer.presentation.screens

import io.github.raghavsatyadev.appkit.components.dragToSelect
import io.github.raghavsatyadev.appkit.components.rememberDragToSelectState
import androidx.compose.material3.minimumInteractiveComponentSize
import io.github.raghavsatyadev.openplayer.presentation.components.rememberQueueFlightSource
import io.github.raghavsatyadev.openplayer.presentation.navigation.albumContainerKey
import io.github.raghavsatyadev.openplayer.presentation.navigation.artistContainerKey
import io.github.raghavsatyadev.openplayer.presentation.navigation.playlistContainerKey
import io.github.raghavsatyadev.openplayer.presentation.navigation.sharedContainer
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.search.SearchTapModeViewModel
import io.github.raghavsatyadev.openplayer.utils.elapsedRealtimeMs
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.search.execute
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.search.planSearchTap
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.search.searchTapActions

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import io.github.raghavsatyadev.openplayer.ui.theme.ShapeCache
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.FourPointSparkIcon
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.filamentPill
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import org.koin.compose.viewmodel.koinViewModel
import io.github.raghavsatyadev.openplayer.data.model.Album
import io.github.raghavsatyadev.openplayer.data.model.Artist
import io.github.raghavsatyadev.openplayer.data.model.Playlist
import io.github.raghavsatyadev.openplayer.data.model.SearchFilterType
import io.github.raghavsatyadev.openplayer.data.model.SearchHistoryItem
import io.github.raghavsatyadev.openplayer.data.model.SearchResultItem
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImage
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImageListTargetSize
import io.github.raghavsatyadev.openplayer.presentation.components.SongInfoBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.sharedPlayerViewModel
import io.github.raghavsatyadev.openplayer.ui.theme.LocalOpenPlayerDarkTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import io.github.raghavsatyadev.openplayer.data.diagnostics.AdvancedPerformanceDiagnostics
import io.github.raghavsatyadev.openplayer.data.repository.MusicRepository
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.components.PlaylistBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.components.PlaylistCover
import io.github.raghavsatyadev.openplayer.presentation.components.resolveMainScreenBottomGradientHeight
import io.github.raghavsatyadev.openplayer.presentation.components.resolveNavBarOccupiedHeight
import io.github.raghavsatyadev.openplayer.presentation.navigation.Screen
import io.github.raghavsatyadev.openplayer.presentation.screens.search.components.GenreCategoriesGrid
import io.github.raghavsatyadev.openplayer.presentation.screens.search.components.GenreCategoriesGridContent
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaylistViewModel
import io.github.raghavsatyadev.openplayer.utils.formatSongCount
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import racra.compose.smooth_corner_rect_library.AbsoluteSmoothCornerShape
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.presentation.components.subcomps.EnhancedSongListItem
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import io.github.raghavsatyadev.openplayer.data.model.Genre
import io.github.raghavsatyadev.openplayer.data.offline.CloudOfflineRepository
import io.github.raghavsatyadev.openplayer.presentation.components.AlbumMultiSelectionOptionSheet
import io.github.raghavsatyadev.openplayer.presentation.components.EditMultipleSongsSheet
import io.github.raghavsatyadev.openplayer.presentation.components.GenreMultiSelectionOptionSheet
import io.github.raghavsatyadev.openplayer.presentation.components.MultiSelectionBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.utils.AppBackHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.raghavsatyadev.openplayer.presentation.components.PlaylistMultiSelectionBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.components.DeletePlaylistsConfirmationDialog
import io.github.raghavsatyadev.openplayer.presentation.components.subcomps.SelectionActionRow
import io.github.raghavsatyadev.openplayer.presentation.components.subcomps.SelectionCountPill
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.CloudDownloadsViewModel
import androidx.compose.runtime.State
import androidx.compose.ui.unit.Dp
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.vectorResource

private data class SearchUiSlice(
    val selectedSearchFilter: SearchFilterType = SearchFilterType.ALL,
    val searchResults: ImmutableList<SearchResultItem> = persistentListOf()
)

private const val MAX_ALBUM_MULTI_SELECTION = 6

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SearchScreen(
    paddingValues: PaddingValues,
    playerViewModel: PlayerViewModel = sharedPlayerViewModel(),
    playlistViewModel: PlaylistViewModel = koinViewModel(),
    navController: AppNavigator,
    onSearchBarActiveChange: (Boolean) -> Unit = {},
    cloudDownloadsViewModel: CloudDownloadsViewModel = koinViewModel()
) {
    val searchScreenEnteredAt = remember { elapsedRealtimeMs() }
    var searchQuery by rememberSaveable { mutableStateOf(playerViewModel.searchQuery) }
    val systemNavBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val navBarCompactMode by playerViewModel.navBarCompactMode.collectAsStateWithLifecycle()
    val bottomBarHeightDp = resolveNavBarOccupiedHeight(systemNavBarInset, navBarCompactMode)
    var showPlaylistBottomSheet by remember { mutableStateOf(false) }
    var playlistSheetSongs by remember { mutableStateOf<ImmutableList<Song>>(persistentListOf()) }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Song selection is shared with the library through the player view model.
    val multiSelectionState = playerViewModel.multiSelectionStateHolder
    val selectedSongs by multiSelectionState.selectedSongs.collectAsStateWithLifecycle()
    val isSongSelectionMode by multiSelectionState.isSelectionMode.collectAsStateWithLifecycle()
    val selectedSongIds by multiSelectionState.selectedSongIds.collectAsStateWithLifecycle()
    var showMultiSelectionSheet by remember { mutableStateOf(false) }
    var showBatchEditSheet by remember { mutableStateOf(false) }

    var selectedAlbums by remember { mutableStateOf<ImmutableList<Album>>(persistentListOf()) }
    val selectedAlbumIds = remember(selectedAlbums) { selectedAlbums.mapTo(HashSet()) { it.id } }
    val isAlbumSelectionMode = selectedAlbums.isNotEmpty()
    var showAlbumMultiSelectionSheet by remember { mutableStateOf(false) }

    val playlistSelectionState = playerViewModel.playlistSelectionStateHolder
    val selectedPlaylists by playlistSelectionState.selectedPlaylists.collectAsStateWithLifecycle()
    val isPlaylistSelectionMode by playlistSelectionState.isSelectionMode.collectAsStateWithLifecycle()
    val selectedPlaylistIds by playlistSelectionState.selectedPlaylistIds.collectAsStateWithLifecycle()
    var showPlaylistMultiSelectionSheet by remember { mutableStateOf(false) }
    var showDeletePlaylistConfirmation by remember { mutableStateOf(false) }
    var pendingDeletePlaylistIds by remember { mutableStateOf(emptyList<String>()) }

    var selectedGenres by remember { mutableStateOf<ImmutableList<Genre>>(persistentListOf()) }
    val selectedGenreIds = remember(selectedGenres) { selectedGenres.mapTo(HashSet()) { it.id } }
    val isGenreSelectionMode = selectedGenres.isNotEmpty()
    var showGenreMultiSelectionSheet by remember { mutableStateOf(false) }

    val anySelectionMode =
        isSongSelectionMode || isPlaylistSelectionMode || isAlbumSelectionMode || isGenreSelectionMode

    // Back clears the selection before leaving Search.
    AppBackHandler(enabled = anySelectionMode) {
        multiSelectionState.clearSelection()
        playlistSelectionState.clearSelection()
        selectedAlbums = persistentListOf()
        selectedGenres = persistentListOf()
    }

    val maxAlbumsMessage = stringResource(Res.string.presentation_batch_d_max_albums_selection, MAX_ALBUM_MULTI_SELECTION)
    val showMaxAlbumsToast: () -> Unit = {
        playerViewModel.sendToast(maxAlbumsMessage)
    }
    val toggleAlbumSelection: (Album) -> Unit = { album ->
        when {
            album.id in selectedAlbumIds ->
                selectedAlbums = selectedAlbums.filterNot { it.id == album.id }.toImmutableList()
            selectedAlbums.size >= MAX_ALBUM_MULTI_SELECTION -> showMaxAlbumsToast()
            else -> selectedAlbums = (selectedAlbums + album).toImmutableList()
        }
    }
    val toggleGenreSelection: (Genre) -> Unit = { genre ->
        selectedGenres = if (genre.id in selectedGenreIds) {
            selectedGenres.filterNot { it.id == genre.id }.toImmutableList()
        } else {
            (selectedGenres + genre).toImmutableList()
        }
    }
    val searchUiState by remember(playerViewModel) {
        playerViewModel.playerUiState
            .map { uiState ->
                SearchUiSlice(
                    selectedSearchFilter = uiState.selectedSearchFilter,
                    searchResults = uiState.searchResults
                )
            }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = SearchUiSlice())
    val currentFilter = searchUiState.selectedSearchFilter
    val genres by playerViewModel.genres.collectAsStateWithLifecycle()
    val stablePlayerState by playerViewModel.stablePlayerState.collectAsStateWithLifecycle()
    val favoriteSongIds by playerViewModel.favoriteSongIds.collectAsStateWithLifecycle()
    val selectedSongForInfo by playerViewModel.selectedSongForInfo.collectAsStateWithLifecycle()
    var showSongInfoBottomSheet by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchInputFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        AdvancedPerformanceDiagnostics.recordEventIfEnabled(
            type = AdvancedPerformanceDiagnostics.EventTypes.UI,
            name = "search_screen_entered",
        )
        onSearchBarActiveChange(false)
        withFrameNanos { }
        AdvancedPerformanceDiagnostics.recordEventIfEnabled(
            type = AdvancedPerformanceDiagnostics.EventTypes.UI,
            name = "search_screen_first_frame",
        ) {
            mapOf(
                "durationMs" to
                    (elapsedRealtimeMs() - searchScreenEnteredAt).toString(),
                "genreCount" to genres.size.toString(),
            )
        }
    }

    LaunchedEffect(playerViewModel, keyboardController) {
        playerViewModel.searchNavDoubleTapEvents.collect {
            delay(40L)
            searchInputFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    // A filter change re-runs the query inside the search holder, so only the query restarts it.
    LaunchedEffect(searchQuery) {
        playerViewModel.searchStateHolder.performSearch(searchQuery)
    }
    val searchResults = searchUiState.searchResults
    val handleSongMoreOptionsClick: (Song) -> Unit = { song ->
        playerViewModel.selectSongForInfo(song)
        showSongInfoBottomSheet = true
    }

    DisposableEffect(Unit) {
        onDispose {
            onSearchBarActiveChange(false)
        }
    }

    val customGenreIcons = playerViewModel.customGenreIcons.collectAsStateWithLifecycle(
        initialValue = emptyMap(),
        context = kotlin.coroutines.EmptyCoroutineContext
    ).value
    val isGenreGridView by playerViewModel.isGenreGridView.collectAsStateWithLifecycle()

    SearchScreenContent(
        searchQuery = searchQuery,
        onQueryChange = {
            searchQuery = it
            playerViewModel.updateSearchQuery(it)
        },
        onSearchSubmit = { query ->
            if (query.isNotBlank()) {
                playerViewModel.searchStateHolder.onSearchQuerySubmitted(query)
            }
            keyboardController?.hide()
        },
        onClearQuery = {
            searchQuery = ""
            playerViewModel.updateSearchQuery("")
        },
        searchInputFocusRequester = searchInputFocusRequester,
        navBarCompactMode = navBarCompactMode,
        genres = genres,
        customGenreIcons = customGenreIcons,
        isGenreGridView = isGenreGridView,
        onToggleGenreGridView = { playerViewModel.toggleGenreViewMode() },
        isGenreSelectionMode = isGenreSelectionMode,
        selectedGenresCount = selectedGenres.size,
        selectedGenreIds = selectedGenreIds,
        onGenreSelectAll = { selectedGenres = genres },
        onGenreDeselectAll = { selectedGenres = persistentListOf() },
        onShowGenreMultiSelectionSheet = { showGenreMultiSelectionSheet = true },
        onGenreClick = { genre ->
            Logger.withTag("SearchScreen").d { "Genre clicked: ${genre.name} (ID: ${genre.id})" }
            val encodedGenreId = java.net.URLEncoder.encode(genre.id, "UTF-8")
            navController.navigateSafely(Screen.GenreDetail(encodedGenreId, fromCard = true))
        },
        onGenreLongPress = { genre ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            toggleGenreSelection(genre)
        },
        onGenreSelectionToggle = toggleGenreSelection,
        getGenreSelectionIndex = { genreId ->
            val idx = selectedGenres.indexOfFirst { it.id == genreId }
            if (idx >= 0) idx + 1 else null
        },
        currentFilter = currentFilter,
        onFilterSelected = { filterType -> playerViewModel.searchStateHolder.updateSearchFilter(filterType) },
        searchResults = searchResults,
        isSongSelectionMode = isSongSelectionMode,
        selectedSongsCount = selectedSongs.size,
        isPlaylistSelectionMode = isPlaylistSelectionMode,
        selectedPlaylistsCount = selectedPlaylists.size,
        isAlbumSelectionMode = isAlbumSelectionMode,
        selectedAlbumsCount = selectedAlbums.size,
        onResultSelectAll = {
            when {
                isSongSelectionMode -> multiSelectionState.selectAll(
                    searchResults.filterIsInstance<SearchResultItem.SongItem>().map { it.song }
                )
                isPlaylistSelectionMode -> playlistSelectionState.selectAll(
                    searchResults.filterIsInstance<SearchResultItem.PlaylistItem>().map { it.playlist }
                )
                isAlbumSelectionMode -> {
                    val remaining = MAX_ALBUM_MULTI_SELECTION - selectedAlbums.size
                    if (remaining <= 0) {
                        showMaxAlbumsToast()
                    } else {
                        val toAdd = searchResults
                            .filterIsInstance<SearchResultItem.AlbumItem>()
                            .map { it.album }
                            .filterNot { it.id in selectedAlbumIds }
                            .take(remaining)
                        selectedAlbums = (selectedAlbums + toAdd).toImmutableList()
                    }
                }
            }
        },
        onResultDeselectAll = {
            multiSelectionState.clearSelection()
            playlistSelectionState.clearSelection()
            selectedAlbums = persistentListOf()
        },
        onResultOptionsClick = {
            when {
                isSongSelectionMode -> showMultiSelectionSheet = true
                isPlaylistSelectionMode -> showPlaylistMultiSelectionSheet = true
                isAlbumSelectionMode -> showAlbumMultiSelectionSheet = true
            }
        },
        onSettingsClick = { navController.navigateSafely(Screen.Settings) },
        searchResultsListContent = {
            SearchResultsList(
                results = searchResults,
                searchQuery = searchQuery,
                selectedFilter = currentFilter,
                playerViewModel = playerViewModel,
                onItemSelected = {
                    if (searchQuery.isNotBlank()) {
                        playerViewModel.searchStateHolder.onSearchQuerySubmitted(searchQuery)
                    }
                },
                currentPlayingSongId = stablePlayerState.currentSong?.id,
                isPlaying = stablePlayerState.isPlaying,
                onSongMoreOptionsClick = handleSongMoreOptionsClick,
                navController = navController,
                isSongSelectionMode = isSongSelectionMode,
                selectedSongIds = selectedSongIds,
                getSongSelectionIndex = multiSelectionState::getSelectionIndex,
                onSongLongPress = { song ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    multiSelectionState.toggleSelection(song)
                },
                currentSelectedSongIds = multiSelectionState.selectedSongIds::value,
                onSongDragSelectionChange = multiSelectionState::applyDragSelection,
                bottomBarHeight = bottomBarHeightDp,
                isAlbumSelectionMode = isAlbumSelectionMode,
                selectedAlbumIds = selectedAlbumIds,
                getAlbumSelectionIndex = { albumId ->
                    val idx = selectedAlbums.indexOfFirst { it.id == albumId }
                    if (idx >= 0) idx + 1 else null
                },
                onAlbumLongPress = { album ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    toggleAlbumSelection(album)
                },
                onAlbumSelectionToggle = toggleAlbumSelection,
                isPlaylistSelectionMode = isPlaylistSelectionMode,
                selectedPlaylistIds = selectedPlaylistIds,
                getPlaylistSelectionIndex = playlistSelectionState::getSelectionIndex,
                onPlaylistLongPress = { playlist ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    playlistSelectionState.toggleSelection(playlist)
                },
                onPlaylistSelectionToggle = playlistSelectionState::toggleSelection
            )
        },
    )

    if (showSongInfoBottomSheet && selectedSongForInfo != null) {
        val currentSong = selectedSongForInfo
        val isFavorite = remember(currentSong?.id, favoriteSongIds) {
            derivedStateOf {
                currentSong?.let { favoriteSongIds.contains(it.id) }
            }
        }.value ?: false
        val removeFromListTrigger = remember(currentSong) {
            {
                searchQuery = "$searchQuery "
            }
        }

        if (currentSong != null) {
            SongInfoBottomSheet(
                song = currentSong,
                isFavorite = isFavorite,
                removeFromListTrigger = removeFromListTrigger,
                onToggleFavorite = {
                    playerViewModel.toggleFavoriteSpecificSong(currentSong)
                },
                onDismiss = { showSongInfoBottomSheet = false },
                onPlaySong = {
                    playerViewModel.showAndPlaySong(currentSong)
                    showSongInfoBottomSheet = false
                },
                onAddToQueue = {
                    playerViewModel.queueActions.addSongToQueue(currentSong)
                    showSongInfoBottomSheet = false
                },
                onAddNextToQueue = {
                    playerViewModel.queueActions.addSongNextToQueue(currentSong)
                    showSongInfoBottomSheet = false
                },
                onAddToPlayList = {
                    playlistSheetSongs = persistentListOf(currentSong)
                    showPlaylistBottomSheet = true
                },
                onDeleteFromDevice = playerViewModel.deleteActions::deleteFromDevice,
                onNavigateToAlbum = {
                    navController.navigateSafelyReplacing(
                        route = Screen.AlbumDetail(currentSong.albumId),
                        patternToPop = Screen.AlbumDetail::class
                    )
                    showSongInfoBottomSheet = false
                },
                onNavigateToArtist = {
                    navController.navigateSafelyReplacing(
                        route = Screen.ArtistDetail(currentSong.artistId),
                        patternToPop = Screen.ArtistDetail::class
                    )
                    showSongInfoBottomSheet = false
                },
                onNavigateToArtistById = { artistId ->
                    navController.navigateSafelyReplacing(
                        route = Screen.ArtistDetail(artistId),
                        patternToPop = Screen.ArtistDetail::class
                    )
                    showSongInfoBottomSheet = false
                },
                onNavigateToGenre = {
                    currentSong.genre?.let {
                        navController.navigateSafely(Screen.GenreDetail(java.net.URLEncoder.encode(it, "UTF-8")))
                    }
                    showSongInfoBottomSheet = false
                },
                onEditSong = { newTitle, newArtist, newAlbum, newAlbumArtist, newComposer, newGenre, newLyrics, newTrackNumber, newDiscNumber, replayGainTrackGainDb, replayGainAlbumGainDb, coverArtUpdate, customMetadataChanges ->
                    playerViewModel.metadataEditor.editSongMetadata(
                        currentSong,
                        newTitle,
                        newArtist,
                        newAlbum,
                        newAlbumArtist,
                        newComposer,
                        newGenre,
                        newLyrics,
                        newTrackNumber,
                        newDiscNumber,
                        replayGainTrackGainDb,
                        replayGainAlbumGainDb,
                        coverArtUpdate,
                        customMetadataChanges
                    )
                },
            )
        }
    }

    if (showPlaylistBottomSheet && playlistSheetSongs.isNotEmpty()) {
        val playlistUiState by playlistViewModel.uiState.collectAsStateWithLifecycle()

        PlaylistBottomSheet(
            playlistUiState = playlistUiState,
            songs = playlistSheetSongs,
            onDismiss = {
                showPlaylistBottomSheet = false
                playlistSheetSongs = persistentListOf()
            },
            bottomBarHeight = bottomBarHeightDp,
            playerViewModel = playerViewModel,
        )
    }

    if (showMultiSelectionSheet && selectedSongs.isNotEmpty()) {
        MultiSelectionBottomSheet(
            selectedSongs = selectedSongs,
            favoriteSongIds = favoriteSongIds,
            onDismiss = { showMultiSelectionSheet = false },
            onPlayAll = {
                playerViewModel.selectionActions.playSelectedSongs(selectedSongs)
                showMultiSelectionSheet = false
            },
            onAddToQueue = {
                playerViewModel.selectionActions.addSelectedToQueue(selectedSongs)
                showMultiSelectionSheet = false
            },
            onPlayNext = {
                playerViewModel.selectionActions.addSelectedAsNext(selectedSongs)
                showMultiSelectionSheet = false
            },
            onAddToPlaylist = {
                playlistSheetSongs = selectedSongs
                multiSelectionState.clearSelection()
                showMultiSelectionSheet = false
                showPlaylistBottomSheet = true
            },
            onToggleLikeAll = { shouldLike ->
                if (shouldLike) {
                    playerViewModel.selectionActions.likeSelectedSongs(selectedSongs)
                } else {
                    playerViewModel.selectionActions.unlikeSelectedSongs(selectedSongs)
                }
                showMultiSelectionSheet = false
            },
            onShareAll = {
                playerViewModel.selectionActions.shareSelectedAsZip(selectedSongs)
                showMultiSelectionSheet = false
            },
            onDownloadAll = {
                val cloudSongCount = CloudOfflineRepository.downloadCandidates(selectedSongs).size
                cloudDownloadsViewModel.downloadSelected(selectedSongs)
                multiSelectionState.clearSelection()
                scope.launch {
                    playerViewModel.sendToast(
                        getPluralString(
                            Res.plurals.cloud_download_selected_started,
                            cloudSongCount,
                            cloudSongCount
                        )
                    )
                }
                showMultiSelectionSheet = false
            },
            onDeleteAll = { deleteActivity, onComplete ->
                playerViewModel.deleteActions.deleteSelectedFromDevice(deleteActivity, selectedSongs) {
                    showMultiSelectionSheet = false
                    onComplete(true)
                }
            },
            onBatchEdit = {
                showMultiSelectionSheet = false
                showBatchEditSheet = true
            }
        )
    }

    if (showBatchEditSheet && selectedSongs.isNotEmpty()) {
        EditMultipleSongsSheet(
            visible = showBatchEditSheet,
            songs = selectedSongs,
            onDismiss = { showBatchEditSheet = false },
            onSave = { songs, title, artist, album, albumArtist, composer, genre, lyrics, trackNumber, discNumber, replayGainTrackGainDb, replayGainAlbumGainDb, coverArtUpdate ->
                playerViewModel.metadataEditor.saveBatchMetadata(
                    songs = songs,
                    title = title,
                    artist = artist,
                    album = album,
                    albumArtist = albumArtist,
                    composer = composer,
                    genre = genre,
                    lyrics = lyrics,
                    trackNumber = trackNumber,
                    discNumber = discNumber,
                    replayGainTrackGainDb = replayGainTrackGainDb,
                    replayGainAlbumGainDb = replayGainAlbumGainDb,
                    coverArtUpdate = coverArtUpdate
                )
            }
        )
    }

    if (showAlbumMultiSelectionSheet && selectedAlbums.isNotEmpty()) {
        AlbumMultiSelectionOptionSheet(
            selectedAlbums = selectedAlbums,
            maxSelection = MAX_ALBUM_MULTI_SELECTION,
            onDismiss = { showAlbumMultiSelectionSheet = false },
            onPlay = {
                playerViewModel.selectionActions.playSelectedAlbums(selectedAlbums)
                selectedAlbums = persistentListOf()
                showAlbumMultiSelectionSheet = false
            },
            onPlayNext = {
                playerViewModel.selectionActions.addSelectedAlbumsAsNext(selectedAlbums)
                selectedAlbums = persistentListOf()
                showAlbumMultiSelectionSheet = false
            },
            onAddToQueue = {
                playerViewModel.selectionActions.addSelectedAlbumsToQueue(selectedAlbums)
                selectedAlbums = persistentListOf()
                showAlbumMultiSelectionSheet = false
            },
            onAddToPlaylist = {
                val albums = selectedAlbums
                selectedAlbums = persistentListOf()
                showAlbumMultiSelectionSheet = false
                scope.launch {
                    val songs = playerViewModel.selectionActions.getSongsForAlbums(albums)
                    if (songs.isNotEmpty()) {
                        playlistSheetSongs = songs.toImmutableList()
                        showPlaylistBottomSheet = true
                    } else {
                        playerViewModel.sendToast(getString(Res.string.player_no_playable_songs_in_albums))
                    }
                }
            }
        )
    }

    if (showPlaylistMultiSelectionSheet && selectedPlaylists.isNotEmpty()) {
        val activity = context as? android.app.Activity

        PlaylistMultiSelectionBottomSheet(
            selectedPlaylists = selectedPlaylists,
            onDismiss = { showPlaylistMultiSelectionSheet = false },
            onDeleteAll = {
                // Keep the selection until the deletion is confirmed, so Cancel leaves it as it was.
                pendingDeletePlaylistIds = selectedPlaylistIds.toList()
                showPlaylistMultiSelectionSheet = false
                showDeletePlaylistConfirmation = true
            },
            onExportAll = {
                playlistViewModel.exportPlaylistsAsM3u(selectedPlaylistIds.toList())
                showPlaylistMultiSelectionSheet = false
                playlistSelectionState.clearSelection()
            },
            onMergeAll = {
                showPlaylistMultiSelectionSheet = false
                playlistSelectionState.clearSelection()
            },
            onShareAll = {
                activity?.let {
                    playlistViewModel.shareSelectedPlaylistsAsZip(selectedPlaylistIds.toList(), it)
                }
                showPlaylistMultiSelectionSheet = false
                playlistSelectionState.clearSelection()
            }
        )
    }

    if (showDeletePlaylistConfirmation && pendingDeletePlaylistIds.isNotEmpty()) {
        DeletePlaylistsConfirmationDialog(
            count = pendingDeletePlaylistIds.size,
            onConfirm = {
                playlistViewModel.deletePlaylistsInBatch(pendingDeletePlaylistIds)
                playlistSelectionState.clearSelection()
                showDeletePlaylistConfirmation = false
                pendingDeletePlaylistIds = emptyList()
            },
            onDismiss = {
                showDeletePlaylistConfirmation = false
                pendingDeletePlaylistIds = emptyList()
            }
        )
    }

    if (showGenreMultiSelectionSheet && selectedGenres.isNotEmpty()) {
        GenreMultiSelectionOptionSheet(
            selectedGenres = selectedGenres,
            onDismiss = { showGenreMultiSelectionSheet = false },
            onPlay = {
                playerViewModel.selectionActions.playSelectedGenres(selectedGenres)
                selectedGenres = persistentListOf()
                showGenreMultiSelectionSheet = false
            },
            onPlayNext = {
                playerViewModel.selectionActions.addSelectedGenresAsNext(selectedGenres)
                selectedGenres = persistentListOf()
                showGenreMultiSelectionSheet = false
            },
            onAddToQueue = {
                playerViewModel.selectionActions.addSelectedGenresToQueue(selectedGenres)
                selectedGenres = persistentListOf()
                showGenreMultiSelectionSheet = false
            },
            onAddToPlaylist = {
                val genresToResolve = selectedGenres
                selectedGenres = persistentListOf()
                showGenreMultiSelectionSheet = false
                scope.launch {
                    val songs = playerViewModel.selectionActions.getSongsForGenres(genresToResolve)
                    if (songs.isNotEmpty()) {
                        playlistSheetSongs = songs.toImmutableList()
                        showPlaylistBottomSheet = true
                    } else {
                        playerViewModel.sendToast(getString(Res.string.player_no_playable_songs_in_genres))
                    }
                }
            }
        )
    }
}

@Composable
fun SearchResultSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SearchScreenContent(
    searchQuery: String = "",
    onQueryChange: (String) -> Unit = {},
    onSearchSubmit: (String) -> Unit = {},
    onClearQuery: () -> Unit = {},
    searchInputFocusRequester: FocusRequester = remember { FocusRequester() },
    navBarCompactMode: Boolean = false,
    genres: ImmutableList<Genre> = persistentListOf(),
    customGenreIcons: Map<String, Int> = emptyMap(),
    isGenreGridView: Boolean = true,
    onToggleGenreGridView: () -> Unit = {},
    isGenreSelectionMode: Boolean = false,
    selectedGenresCount: Int = 0,
    selectedGenreIds: Set<String> = emptySet(),
    onGenreSelectAll: () -> Unit = {},
    onGenreDeselectAll: () -> Unit = {},
    onShowGenreMultiSelectionSheet: () -> Unit = {},
    onGenreClick: (Genre) -> Unit = {},
    onGenreLongPress: (Genre) -> Unit = {},
    onGenreSelectionToggle: (Genre) -> Unit = {},
    getGenreSelectionIndex: (String) -> Int? = { null },
    currentFilter: SearchFilterType = SearchFilterType.ALL,
    onFilterSelected: (SearchFilterType) -> Unit = {},
    searchResults: ImmutableList<SearchResultItem> = persistentListOf(),
    currentPlayingSongId: String? = null,
    isPlaying: Boolean = false,
    isSongSelectionMode: Boolean = false,
    selectedSongsCount: Int = 0,
    isPlaylistSelectionMode: Boolean = false,
    selectedPlaylistsCount: Int = 0,
    isAlbumSelectionMode: Boolean = false,
    selectedAlbumsCount: Int = 0,
    onResultSelectAll: () -> Unit = {},
    onResultDeselectAll: () -> Unit = {},
    onResultOptionsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    searchResultsListContent: (@Composable () -> Unit)? = null,
) {
    val statusBarTopInset = WindowInsets.systemBars.asPaddingValues().calculateTopPadding()
    val systemNavBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarHeightDp = resolveNavBarOccupiedHeight(systemNavBarInset, navBarCompactMode)
    val bottomGradientHeight = resolveMainScreenBottomGradientHeight(navBarCompactMode)
    val searchbarCornerRadius = 28.dp
    val colorScheme = MaterialTheme.colorScheme
    val bottomGradientBrush = remember(colorScheme.surfaceContainerLowest) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to Color.Transparent,
                0.2f to Color.Transparent,
                0.8f to colorScheme.surfaceContainerLowest,
                1.0f to colorScheme.surfaceContainerLowest
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = statusBarTopInset + 12.dp, end = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val appHue = LocalAppEnergyHue.current
                Box(
                    Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                        .filamentPill(continuous = true)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { searchInputFocusRequester.requestFocus() },
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val searchPlaceholder = stringResource(Res.string.search_placeholder)
                        FourPointSparkIcon(size = 20.dp, spectral = true)
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(searchInputFocusRequester)
                                .semantics { contentDescription = searchPlaceholder },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(appHue.core),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(searchQuery) }),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            searchPlaceholder,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )
                        if (searchQuery.isNotBlank()) {
                            EnergyIconButton(
                                onClick = onClearQuery,
                                size = 44.dp,
                                modifier = Modifier.minimumInteractiveComponentSize(),
                            ) {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.rounded_close_24),
                                    contentDescription = stringResource(Res.string.cd_clear_search_query),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            Icon(
                                imageVector = vectorResource(Res.drawable.rounded_search_24),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                EnergyIconButton(
                    onClick = onSettingsClick,
                    size = 48.dp,
                    modifier = Modifier.minimumInteractiveComponentSize().padding(bottom = 2.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.rounded_settings_24),
                        contentDescription = stringResource(Res.string.presentation_batch_d_open_settings_cd),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            val showGenreBrowse by remember(searchQuery) { derivedStateOf { searchQuery.isBlank() } }
            AnimatedContent(
                targetState = showGenreBrowse,
                transitionSpec = {
                    val switchingToGenre = targetState
                    val enter = fadeIn(animationSpec = tween(durationMillis = 320, delayMillis = 70)) +
                        slideInVertically(animationSpec = tween(durationMillis = 320)) { fullHeight ->
                            if (switchingToGenre) -fullHeight / 10 else fullHeight / 10
                        }
                    val exit = fadeOut(animationSpec = tween(durationMillis = 220)) +
                        slideOutVertically(animationSpec = tween(durationMillis = 220)) { fullHeight ->
                            if (switchingToGenre) fullHeight / 12 else -fullHeight / 12
                        }
                    (enter togetherWith exit).using(SizeTransform(clip = false))
                },
                label = "search_mode_transition"
            ) { isGenreMode ->
                if (isGenreMode) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (isGenreSelectionMode) {
                            SelectionActionRow(
                                selectedCount = selectedGenresCount,
                                onSelectAll = onGenreSelectAll,
                                onDeselect = onGenreDeselectAll,
                                onOptionsClick = onShowGenreMultiSelectionSheet,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        Box(modifier = Modifier.fillMaxSize()) {
                            GenreCategoriesGridContent(
                                genres = genres,
                                onGenreClick = onGenreClick,
                                customGenreIcons = customGenreIcons,
                                isGridView = isGenreGridView,
                                navBarCompactMode = navBarCompactMode,
                                onToggleGridView = onToggleGenreGridView,
                                modifier = Modifier.padding(top = 12.dp),
                                isSelectionMode = isGenreSelectionMode,
                                selectedGenreIds = selectedGenreIds,
                                onGenreLongPress = onGenreLongPress,
                                onGenreSelectionToggle = onGenreSelectionToggle,
                                getSelectionIndex = getGenreSelectionIndex,
                            )

                            SelectionCountPill(
                                selectedCount = selectedGenresCount,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .zIndex(2f)
                                    .padding(top = 16.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        val resultSelectionCount = when {
                            isSongSelectionMode -> selectedSongsCount
                            isPlaylistSelectionMode -> selectedPlaylistsCount
                            isAlbumSelectionMode -> selectedAlbumsCount
                            else -> 0
                        }
                        SearchResultsHeader(
                            showSelectionActions = resultSelectionCount > 0,
                            modifier = Modifier.fillMaxWidth(),
                            filterChips = {
                                FlowRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(0.dp)
                                ) {
                                    SearchFilterChipContent(SearchFilterType.ALL, currentFilter, onFilterSelected)
                                    SearchFilterChipContent(SearchFilterType.SONGS, currentFilter, onFilterSelected)
                                    SearchFilterChipContent(SearchFilterType.ALBUMS, currentFilter, onFilterSelected)
                                    SearchFilterChipContent(SearchFilterType.ARTISTS, currentFilter, onFilterSelected)
                                    SearchFilterChipContent(SearchFilterType.PLAYLISTS, currentFilter, onFilterSelected)
                                }
                            }
                        ) {
                            SelectionActionRow(
                                selectedCount = resultSelectionCount,
                                onSelectAll = onResultSelectAll,
                                onDeselect = onResultDeselectAll,
                                onOptionsClick = onResultOptionsClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 8.dp)
                            )
                        }
                        Box(modifier = Modifier.fillMaxSize()) {
                            Crossfade(
                                targetState = searchResults.isEmpty(),
                                animationSpec = tween(durationMillis = 190),
                                label = "search_results_fade"
                            ) { isEmpty ->
                                if (isEmpty) {
                                    EmptySearchResults(
                                        searchQuery = searchQuery,
                                        colorScheme = colorScheme
                                    )
                                } else if (searchResultsListContent != null) {
                                    searchResultsListContent()
                                } else {
                                    SearchResultsListPreviewBody(
                                        results = searchResults,
                                        currentPlayingSongId = currentPlayingSongId,
                                        isPlaying = isPlaying,
                                        bottomBarHeight = bottomBarHeightDp,
                                    )
                                }
                            }

                            SelectionCountPill(
                                selectedCount = resultSelectionCount,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .zIndex(2f)
                                    .padding(top = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(bottomGradientHeight)
                .background(brush = bottomGradientBrush)
        )
    }
}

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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchFilterChipContent(
    filterType: SearchFilterType,
    currentFilter: SearchFilterType,
    onSelect: (SearchFilterType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = filterType == currentFilter

    ToggleButton(
        checked = selected,
        onCheckedChange = { onSelect(filterType) },
        modifier = modifier,
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (selected) {
            Icon(
                painter = painterResource(Res.drawable.rounded_check_circle_24),
                contentDescription = stringResource(Res.string.presentation_batch_g_cd_selected),
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(stringResource(searchFilterLabelRes(filterType)))
    }
}

@Composable
private fun SearchResultsListPreviewBody(
    results: ImmutableList<SearchResultItem>,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    bottomBarHeight: Dp,
) {
    val groupedResults = remember(results) {
        results.groupBy { item ->
            when (item) {
                is SearchResultItem.SongItem -> SearchFilterType.SONGS
                is SearchResultItem.AlbumItem -> SearchFilterType.ALBUMS
                is SearchResultItem.ArtistItem -> SearchFilterType.ARTISTS
                is SearchResultItem.PlaylistItem -> SearchFilterType.PLAYLISTS
            }
        }
    }
    val sectionOrder = listOf(
        SearchFilterType.SONGS,
        SearchFilterType.ALBUMS,
        SearchFilterType.ARTISTS,
        SearchFilterType.PLAYLISTS
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
        contentPadding = PaddingValues(top = 8.dp, bottom = MiniPlayerHeight + bottomBarHeight + 16.dp)
    ) {
        sectionOrder.forEach { filterType ->
            val itemsForSection = groupedResults[filterType].orEmpty()
            if (itemsForSection.isNotEmpty()) {
                item(key = "preview_header_${filterType.name}") {
                    SearchResultSectionHeader(title = stringResource(searchFilterLabelRes(filterType)))
                }
                items(
                    count = itemsForSection.size,
                    key = { idx -> "preview_${filterType.name}_$idx" },
                ) { idx ->
                    val item = itemsForSection[idx]
                    Box(modifier = Modifier.padding(bottom = 12.dp)) {
                        when (item) {
                            is SearchResultItem.SongItem -> EnhancedSongListItem(
                                song = item.song,
                                isPlaying = isPlaying,
                                isCurrentSong = currentPlayingSongId == item.song.id,
                                onMoreOptionsClick = {},
                                onClick = {},
                            )
                            is SearchResultItem.AlbumItem -> SearchResultAlbumItem(
                                album = item.album,
                                onOpenClick = {},
                                onPlayClick = {},
                            )
                            is SearchResultItem.ArtistItem -> SearchResultArtistItem(
                                artist = item.artist,
                                onOpenClick = {},
                                onPlayClick = {},
                            )
                            is SearchResultItem.PlaylistItem -> SearchResultPlaylistItem(
                                playlist = item.playlist,
                                playlistSongs = persistentListOf(),
                                onOpenClick = {},
                                onPlayClick = {},
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchHistoryList(
    historyItems: ImmutableList<SearchHistoryItem>,
    onHistoryClick: (String) -> Unit,
    onHistoryDelete: (String) -> Unit,
    onClearAllHistory: () -> Unit
) {
    val localDensity = LocalDensity.current
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(Res.string.recent_searches),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (historyItems.isNotEmpty()) {
                TextButton(onClick = onClearAllHistory) {
                    Text(stringResource(Res.string.clear_all), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(
                top = 8.dp,
            )
        ) {
            items(historyItems, key = { "history_${it.id ?: it.query}" }, contentType = { "search_history" }) { item ->
                SearchHistoryListItem(
                    item = item,
                    onHistoryClick = onHistoryClick,
                    onHistoryDelete = onHistoryDelete
                )
            }
        }
    }
}

@Composable
fun SearchHistoryListItem(
    item: SearchHistoryItem,
    onHistoryClick: (String) -> Unit,
    onHistoryDelete: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(Unit) { detectTapGestures(onTap = { onHistoryClick(item.query) }) }
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = vectorResource(Res.drawable.rounded_history_24),
                contentDescription = stringResource(Res.string.cd_search_history_icon),
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = item.query,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = { onHistoryDelete(item.query) }) {
            Icon(
                imageVector = vectorResource(Res.drawable.rounded_delete_forever_filled_24),
                contentDescription = stringResource(Res.string.cd_delete_search_history_item),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}


@Composable
fun EmptySearchResults(searchQuery: String, colorScheme: ColorScheme) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = vectorResource(Res.drawable.rounded_search_24),
            contentDescription = stringResource(Res.string.cd_no_search_results),
            modifier = Modifier
                .size(80.dp)
                .padding(bottom = 16.dp),
            tint = colorScheme.primary.copy(alpha = 0.6f)
        )

        Text(
            text = if (searchQuery.isNotBlank()) {
                stringResource(Res.string.search_no_results_for_query, searchQuery)
            } else {
                stringResource(Res.string.search_nothing_found)
            },
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(Res.string.search_try_different_or_filters),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun SearchResultsList(
    results: ImmutableList<SearchResultItem>,
    searchQuery: String,
    selectedFilter: SearchFilterType,
    playerViewModel: PlayerViewModel,
    onItemSelected: () -> Unit,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onSongMoreOptionsClick: (Song) -> Unit,
    navController: AppNavigator,
    isSongSelectionMode: Boolean = false,
    selectedSongIds: Set<String> = emptySet(),
    getSongSelectionIndex: (String) -> Int? = { null },
    onSongLongPress: (Song) -> Unit = {},
    currentSelectedSongIds: () -> Set<String> = { emptySet() },
    onSongDragSelectionChange: (select: List<Song>, deselect: List<Song>) -> Unit = { _, _ -> },
    bottomBarHeight: Dp = 0.dp,
    isAlbumSelectionMode: Boolean = false,
    selectedAlbumIds: Set<Long> = emptySet(),
    getAlbumSelectionIndex: (Long) -> Int? = { null },
    onAlbumLongPress: (Album) -> Unit = {},
    onAlbumSelectionToggle: (Album) -> Unit = {},
    isPlaylistSelectionMode: Boolean = false,
    selectedPlaylistIds: Set<String> = emptySet(),
    getPlaylistSelectionIndex: (String) -> Int? = { null },
    onPlaylistLongPress: (Playlist) -> Unit = {},
    onPlaylistSelectionToggle: (Playlist) -> Unit = {}
) {
    val localDensity = LocalDensity.current
    val playerStableState by playerViewModel.stablePlayerState.collectAsStateWithLifecycle()

    if (results.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(Res.string.search_no_results_found), style = MaterialTheme.typography.bodyLarge)
        }
        return
    }

    val groupedResults = remember(results) {
        results.groupBy { item ->
            when (item) {
                is SearchResultItem.SongItem -> SearchFilterType.SONGS
                is SearchResultItem.AlbumItem -> SearchFilterType.ALBUMS
                is SearchResultItem.ArtistItem -> SearchFilterType.ARTISTS
                is SearchResultItem.PlaylistItem -> SearchFilterType.PLAYLISTS
            }
        }
    }
    // Another filter, or results with another set of sections, get a fresh scroll state and open
    // at the top. The old state would keep the previous first visible item in place: going from
    // Albums back to All opened at the Albums header, songs hidden above it. The filter is keyed
    // on its own because both filters can return the same sections, such as Songs and All for a
    // query that only matches song titles. The sections stay keyed too: the filter changes before
    // the query re-run with it delivers its results, and those can add sections above the old ones.
    val sectionTypes = remember(groupedResults) { groupedResults.keys }
    val listState = rememberSaveable(selectedFilter, sectionTypes, saver = LazyListState.Saver) {
        LazyListState()
    }
    val songResultsQueue = remember(groupedResults) {
        buildList {
            groupedResults[SearchFilterType.SONGS]
                ?.forEach { item ->
                    val song = (item as? SearchResultItem.SongItem)?.song ?: return@forEach
                    add(song)
                }
        }
    }
    val searchQueueName = remember(searchQuery) {
        searchQuery.trim()
            .takeIf { it.isNotEmpty() }
            ?.let { "Search: $it" }
            ?: "Search Results"
    }
    val searchTapModeViewModel: SearchTapModeViewModel = koinViewModel()
    val searchTapMode by searchTapModeViewModel.mode.collectAsStateWithLifecycle()
    val searchTapActions = remember(playerViewModel) { playerViewModel.searchTapActions() }
    val onSongResultClick = remember(searchTapActions, onItemSelected, songResultsQueue, searchQueueName, searchTapMode) {
        { song: Song ->
            val plan = planSearchTap(searchTapMode, song, songResultsQueue, searchQueueName)
            searchTapActions.execute(plan)
            if (plan.startsPlayback) onItemSelected()
        }
    }

    val sectionOrder = listOf(
        SearchFilterType.SONGS,
        SearchFilterType.ALBUMS,
        SearchFilterType.ARTISTS,
        SearchFilterType.PLAYLISTS
    )

    val imePadding = WindowInsets.ime.getBottom(localDensity).dp
    val systemBarPaddingBottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 94.dp

    val dragSelectState = rememberDragToSelectState<Song>()
    // Section headers, albums, artists and playlists share the list with the songs but are not
    // selectable, so each list index maps to its song, if any.
    val dragSelectRows = remember(groupedResults) {
        buildList<Song?> {
            sectionOrder.forEach { filterType ->
                val itemsForSection = groupedResults[filterType].orEmpty()
                if (itemsForSection.isNotEmpty()) {
                    add(null)
                    itemsForSection.forEach { add((it as? SearchResultItem.SongItem)?.song) }
                }
            }
        }
    }
    val dragSelectSongAt: (Int) -> Song? = remember(dragSelectRows) {
        { index -> dragSelectRows.getOrNull(index) }
    }
    val hasCurrentSong = playerStableState.currentSong.let { it != null && it != Song.emptySong() }
    // The keyboard, when open, covers the navigation bar and the mini player.
    val dragSelectBottomInset = maxOf(
        with(localDensity) { WindowInsets.ime.getBottom(this).toDp() },
        if (hasCurrentSong) bottomBarHeight + MiniPlayerHeight else bottomBarHeight
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .clip(
                RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp
                )
            )
            .dragToSelect(
                state = dragSelectState,
                listState = listState,
                itemAt = dragSelectSongAt,
                itemKey = Song::id,
                selectedKeys = currentSelectedSongIds,
                onSelectionChange = onSongDragSelectionChange,
                bottomInset = dragSelectBottomInset
            ),
        state = listState,
        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = if (imePadding <= 8.dp) (MiniPlayerHeight + systemBarPaddingBottom) else imePadding
        )
    ) {
        sectionOrder.forEach { filterType ->
            val itemsForSection = groupedResults[filterType] ?: emptyList()

            if (itemsForSection.isNotEmpty()) {
                item(key = "header_${filterType.name}") {
                    SearchResultSectionHeader(title = stringResource(searchFilterLabelRes(filterType)))
                }

                items(
                    count = itemsForSection.size,
                    key = { index ->
                        val item = itemsForSection[index]
                        when (item) {
                            is SearchResultItem.SongItem -> "song_${item.song.id}"
                            is SearchResultItem.AlbumItem -> "album_${item.album.id}"
                            is SearchResultItem.ArtistItem -> "artist_${item.artist.id}"
                            is SearchResultItem.PlaylistItem -> "playlist_${item.playlist.id}_${index}"
                        }
                    },
                    contentType = { index ->
                        when (itemsForSection[index]) {
                            is SearchResultItem.SongItem -> "search_song"
                            is SearchResultItem.AlbumItem -> "search_album"
                            is SearchResultItem.ArtistItem -> "search_artist"
                            is SearchResultItem.PlaylistItem -> "search_playlist"
                        }
                    }
                ) { index ->
                    val item = itemsForSection[index]
                    Box(modifier = Modifier.padding(bottom = 12.dp)) {
                        when (item) {
                            is SearchResultItem.SongItem -> {
                                // The "tap adds to queue" modes fly the cover from this row.
                                val queueFlight = rememberQueueFlightSource()
                                EnhancedSongListItem(
                                    modifier = queueFlight.modifier,
                                    song = item.song,
                                    isPlaying = isPlaying,
                                    isCurrentSong = currentPlayingSongId == item.song.id,
                                    onMoreOptionsClick = onSongMoreOptionsClick,
                                    onClick = { queueFlight.around { onSongResultClick(item.song) } },
                                    isSelected = item.song.id in selectedSongIds,
                                    selectionIndex = getSongSelectionIndex(item.song.id),
                                    isSelectionMode = isSongSelectionMode,
                                    onLongPress = {
                                        onSongLongPress(item.song)
                                        dragSelectState.onItemLongPressed(item.song)
                                    }
                                )
                            }

                            is SearchResultItem.AlbumItem -> {
                                val onPlayClick = remember(item.album, playerViewModel, onItemSelected) {
                                    {
                                        Logger.withTag("SearchScreen").d { "Album clicked: ${item.album.title}" }
                                        playerViewModel.playAlbum(item.album)
                                        onItemSelected()
                                    }
                                }
                                val onOpenClick = remember(
                                    item.album,
                                    playerViewModel, onItemSelected
                                ) {
                                    {
                                        navController.navigateSafelyReplacing(
                                            route = Screen.AlbumDetail(item.album.id, fromCard = true),
                                            patternToPop = Screen.AlbumDetail::class
                                        )
                                        onItemSelected()
                                    }
                                }
                                Box(Modifier.sharedContainer(albumContainerKey(item.album.id))) {
                                    SearchResultAlbumItem(
                                        album = item.album,
                                        onPlayClick = onPlayClick,
                                        onOpenClick = onOpenClick,
                                        isSelected = item.album.id in selectedAlbumIds,
                                        selectionIndex = getAlbumSelectionIndex(item.album.id),
                                        isSelectionMode = isAlbumSelectionMode,
                                        onLongPress = { onAlbumLongPress(item.album) },
                                        onSelectionToggle = { onAlbumSelectionToggle(item.album) }
                                    )
                                }
                            }

                            is SearchResultItem.ArtistItem -> {
                                val onPlayClick = remember(item.artist, playerViewModel, onItemSelected) {
                                    {
                                        Logger.withTag("SearchScreen").d { "Artist clicked: ${item.artist.name}" }
                                        playerViewModel.playArtist(item.artist)
                                        onItemSelected()
                                    }
                                }
                                val onOpenClick = remember(
                                    item.artist,
                                    playerViewModel, onItemSelected
                                ) {
                                    {
                                        navController.navigateSafelyReplacing(
                                            route = Screen.ArtistDetail(item.artist.id, fromCard = true),
                                            patternToPop = Screen.ArtistDetail::class
                                        )
                                        onItemSelected()
                                    }
                                }
                                Box(Modifier.sharedContainer(artistContainerKey(item.artist.id))) {
                                    SearchResultArtistItem(
                                        artist = item.artist,
                                        onPlayClick = onPlayClick,
                                        onOpenClick = onOpenClick
                                    )
                                }
                            }

                            is SearchResultItem.PlaylistItem -> {
                                val playlistSongs by remember(item.playlist.songIds, playerViewModel) {
                                    playerViewModel.observeSongs(item.playlist.songIds)
                                        .map { it.toImmutableList() }
                                }.collectAsStateWithLifecycle(initialValue = persistentListOf())
                                val coroutineScope = rememberCoroutineScope()
                                val onPlayClick: () -> Unit = {
                                    coroutineScope.launch {
                                        val songs = playerViewModel.getSongs(item.playlist.songIds)
                                        if (songs.isNotEmpty()) {
                                            playerViewModel.playSongs(
                                                songs,
                                                songs.first(),
                                                item.playlist.name
                                            )
                                            if (playerStableState.isShuffleEnabled) playerViewModel.toggleShuffle()
                                        } else {
                                            playerViewModel.sendToast("Empty playlist")
                                        }
                                        onItemSelected()
                                    }
                                }
                                val onOpenClick = remember(
                                    item.playlist,
                                    playerViewModel, onItemSelected
                                ) {
                                    {
                                        navController.navigateSafely(Screen.PlaylistDetail(item.playlist.id, fromCard = true))
                                        onItemSelected()
                                    }
                                }
                                Box(Modifier.sharedContainer(playlistContainerKey(item.playlist.id))) {
                                    SearchResultPlaylistItem(
                                        playlist = item.playlist,
                                        playlistSongs = playlistSongs,
                                        onPlayClick = onPlayClick,
                                        onOpenClick = onOpenClick,
                                        isSelected = item.playlist.id in selectedPlaylistIds,
                                        selectionIndex = getPlaylistSelectionIndex(item.playlist.id),
                                        isSelectionMode = isPlaylistSelectionMode,
                                        onLongPress = { onPlaylistLongPress(item.playlist) },
                                        onSelectionToggle = { onPlaylistSelectionToggle(item.playlist) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultAlbumItem(
    album: Album,
    onOpenClick: () -> Unit,
    onPlayClick: () -> Unit,
    isSelected: Boolean = false,
    selectionIndex: Int? = null,
    isSelectionMode: Boolean = false,
    onLongPress: () -> Unit = {},
    onSelectionToggle: () -> Unit = {}
) {
    val itemShape = remember {
        AbsoluteSmoothCornerShape(
            cornerRadiusTL = 26.dp,
            smoothnessAsPercentTR = 60,
            cornerRadiusTR = 26.dp,
            smoothnessAsPercentBR = 60,
            cornerRadiusBR = 26.dp,
            smoothnessAsPercentBL = 60,
            cornerRadiusBL = 26.dp,
            smoothnessAsPercentTL = 60
        )
    }

    val selectionScale by animateSelectionScale(isSelected)
    val selectionBorderWidth by animateSelectionBorderWidth(isSelected)

    Card(
        shape = itemShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .searchResultSelection(
                shape = itemShape,
                scale = selectionScale,
                borderWidth = selectionBorderWidth,
                borderColor = MaterialTheme.colorScheme.primary,
                isSelected = isSelected,
                isSelectionMode = isSelectionMode,
                onClick = onOpenClick,
                onLongPress = onLongPress,
                onSelectionToggle = onSelectionToggle
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmartImage(
                    model = album.albumArtUriString,
                    contentDescription = stringResource(Res.string.cd_album_art_of, album.title),
                    targetSize = SmartImageListTargetSize,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(itemShape)
                )
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = album.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = album.artist,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledIconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.minimumInteractiveComponentSize().size(40.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Icon(vectorResource(Res.drawable.rounded_play_arrow_filled_24), contentDescription = stringResource(Res.string.cd_play_album), modifier = Modifier.size(24.dp))
                }
            }
            if (isSelectionMode && isSelected) {
                SearchSelectionBadge(
                    selectionIndex = selectionIndex,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultArtistItem(
    artist: Artist,
    onOpenClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    val itemShape = remember {
        AbsoluteSmoothCornerShape(
            cornerRadiusTL = 26.dp,
            smoothnessAsPercentTR = 60,
            cornerRadiusTR = 26.dp,
            smoothnessAsPercentBR = 60,
            cornerRadiusBR = 26.dp,
            smoothnessAsPercentBL = 60,
            cornerRadiusBL = 26.dp,
            smoothnessAsPercentTL = 60
        )
    }

    Card(
        onClick = onOpenClick,
        shape = itemShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!artist.effectiveImageUrl.isNullOrBlank()) {
                SmartImage(
                    model = artist.effectiveImageUrl,
                    contentDescription = stringResource(Res.string.cd_artist_format, artist.name),
                    targetSize = SmartImageListTargetSize,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(ShapeCache.expressiveAvatar)
                )
            } else {
                Icon(
                    painter = painterResource(Res.drawable.rounded_artist_24),
                    contentDescription = stringResource(Res.string.cd_artist_icon),
                    modifier = Modifier
                        .size(56.dp)
                        .background(MaterialTheme.colorScheme.tertiaryContainer, ShapeCache.expressiveAvatar)
                        .padding(12.dp),
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = artist.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatSongCount(artist.songCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledIconButton(
                onClick = onPlayClick,
                modifier = Modifier.minimumInteractiveComponentSize().size(40.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.8f),
                    contentColor = MaterialTheme.colorScheme.onTertiary
                )
            ) {
                Icon(vectorResource(Res.drawable.rounded_play_arrow_filled_24), contentDescription = stringResource(Res.string.cd_play_artist), modifier = Modifier.size(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultPlaylistItem(
    playlist: Playlist,
    playlistSongs: ImmutableList<Song>,
    onOpenClick: () -> Unit,
    onPlayClick: () -> Unit,
    isSelected: Boolean = false,
    selectionIndex: Int? = null,
    isSelectionMode: Boolean = false,
    onLongPress: () -> Unit = {},
    onSelectionToggle: () -> Unit = {}
) {
    val itemShape = remember {
        AbsoluteSmoothCornerShape(
            cornerRadiusTL = 26.dp,
            smoothnessAsPercentTR = 60,
            cornerRadiusTR = 26.dp,
            smoothnessAsPercentBR = 60,
            cornerRadiusBR = 26.dp,
            smoothnessAsPercentBL = 60,
            cornerRadiusBL = 26.dp,
            smoothnessAsPercentTL = 60
        )
    }

    val selectionScale by animateSelectionScale(isSelected)
    val selectionBorderWidth by animateSelectionBorderWidth(isSelected)

    Card(
        shape = itemShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .searchResultSelection(
                shape = itemShape,
                scale = selectionScale,
                borderWidth = selectionBorderWidth,
                borderColor = MaterialTheme.colorScheme.primary,
                isSelected = isSelected,
                isSelectionMode = isSelectionMode,
                onClick = onOpenClick,
                onLongPress = onLongPress,
                onSelectionToggle = onSelectionToggle
            )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlaylistCover(
                    playlist = playlist,
                    playlistSongs = playlistSongs,
                    size = 56.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = playlist.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatSongCount(playlist.songIds.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledIconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.minimumInteractiveComponentSize().size(40.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(vectorResource(Res.drawable.rounded_play_arrow_filled_24), contentDescription = stringResource(Res.string.cd_play_playlist), modifier = Modifier.size(24.dp))
                }
            }
            if (isSelectionMode && isSelected) {
                SearchSelectionBadge(
                    selectionIndex = selectionIndex,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
private fun animateSelectionScale(isSelected: Boolean): State<Float> = animateFloatAsState(
    targetValue = if (isSelected) 0.98f else 1f,
    animationSpec = tween(durationMillis = 200),
    label = "searchSelectionScale"
)

@Composable
private fun animateSelectionBorderWidth(isSelected: Boolean): State<Dp> = animateDpAsState(
    targetValue = if (isSelected) 2.dp else 0.dp,
    animationSpec = tween(durationMillis = 200),
    label = "searchSelectionBorder"
)

private fun Modifier.searchResultSelection(
    shape: Shape,
    scale: Float,
    borderWidth: Dp,
    borderColor: Color,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onSelectionToggle: () -> Unit
): Modifier = this
    .scale(scale)
    .then(if (isSelected) Modifier.border(borderWidth, borderColor, shape) else Modifier)
    .clip(shape)
    .combinedClickable(
        onClick = if (isSelectionMode) onSelectionToggle else onClick,
        onLongClick = onLongPress
    )

@Composable
private fun SearchSelectionBadge(
    selectionIndex: Int?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(8.dp)
            .size(24.dp)
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = selectionIndex?.toString() ?: "✓",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SearchFilterChip(
    filterType: SearchFilterType,
    currentFilter: SearchFilterType,
    playerViewModel: PlayerViewModel,
    modifier: Modifier = Modifier
) {
    val selected = filterType == currentFilter

    ToggleButton(
        checked = selected,
        onCheckedChange = { playerViewModel.searchStateHolder.updateSearchFilter(filterType) },
        modifier = modifier,
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (selected) {
            Icon(
                painter = painterResource(Res.drawable.rounded_check_circle_24),
                contentDescription = stringResource(Res.string.presentation_batch_g_cd_selected),
                modifier = Modifier.size(FilterChipDefaults.IconSize)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(stringResource(searchFilterLabelRes(filterType)))
    }
}

/**
 * The filter chips above the search results, or the selection actions in their place while
 * results are selected.
 *
 * The header keeps the height of the taller of the two either way. The chips can wrap to two
 * rows while the actions take one, and a header that shrank as a long press started a selection
 * would pull the results up under the finger, so the drag that follows the long press would
 * start on the row below. Both stay composed so both can be measured; only the one shown is
 * placed, so the other is neither drawn nor reachable by touch, focus or accessibility.
 */
@Composable
internal fun SearchResultsHeader(
    showSelectionActions: Boolean,
    filterChips: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selectionActions: @Composable () -> Unit,
) {
    Layout(
        contents = listOf(filterChips, selectionActions),
        modifier = modifier,
    ) { (chipMeasurables, actionMeasurables), constraints ->
        val childConstraints = constraints.copy(minHeight = 0)
        val chips = chipMeasurables.map { it.measure(childConstraints) }
        val actions = actionMeasurables.map { it.measure(childConstraints) }
        val all = chips + actions
        val width = (all.maxOfOrNull { it.width } ?: 0).coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = (all.maxOfOrNull { it.height } ?: 0).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            val shown = if (showSelectionActions) actions else chips
            shown.forEach { it.placeRelative(x = 0, y = (height - it.height) / 2) }
        }
    }
}

private fun searchFilterLabelRes(filterType: SearchFilterType): StringResource = when (filterType) {
    SearchFilterType.ALL -> Res.string.search_filter_all
    SearchFilterType.SONGS -> Res.string.library_tab_songs
    SearchFilterType.ALBUMS -> Res.string.library_tab_albums
    SearchFilterType.ARTISTS -> Res.string.library_tab_artists
    SearchFilterType.PLAYLISTS -> Res.string.library_tab_playlists
}
