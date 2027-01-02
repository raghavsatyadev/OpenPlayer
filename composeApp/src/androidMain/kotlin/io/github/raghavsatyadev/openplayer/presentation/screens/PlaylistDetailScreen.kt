package io.github.raghavsatyadev.openplayer.presentation.screens


import io.github.raghavsatyadev.appkit.components.ExpressiveScrollBar
import io.github.raghavsatyadev.appkit.components.LocalShowScrollbar
import io.github.raghavsatyadev.appkit.components.animatedScrollbarInset
import io.github.raghavsatyadev.appkit.components.getSegmentedItemShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFromBaseline
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.TwoRowsTopAppBar
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import coil3.size.Size
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.AutoScrollingText
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.components.PlaylistBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.components.PlaylistCover
import io.github.raghavsatyadev.openplayer.presentation.components.QueuePlaylistSongItem
import io.github.raghavsatyadev.openplayer.presentation.components.SongPickerBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImage
import io.github.raghavsatyadev.openplayer.presentation.components.SongInfoBottomSheet
import io.github.raghavsatyadev.openplayer.presentation.components.subcomps.TightWrapText
import io.github.raghavsatyadev.openplayer.presentation.components.resolveNavBarOccupiedHeight
import io.github.raghavsatyadev.openplayer.presentation.navigation.Screen
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaylistUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaylistViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.StablePlayerState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.CloudDownloadsViewModel
import io.github.raghavsatyadev.openplayer.data.offline.CloudOfflineRepository
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaylistViewModel.Companion.FOLDER_PLAYLIST_PREFIX
import io.github.raghavsatyadev.openplayer.presentation.utils.AppHapticType
import io.github.raghavsatyadev.openplayer.presentation.utils.LocalAppHapticsConfig
import io.github.raghavsatyadev.openplayer.presentation.utils.performApp
import io.github.raghavsatyadev.openplayer.presentation.utils.rememberAppHapticPerformer
import io.github.raghavsatyadev.openplayer.ui.theme.RoundedSans
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaylistSongsOrderMode
import io.github.raghavsatyadev.openplayer.utils.formatSongCount
import io.github.raghavsatyadev.openplayer.utils.formatTotalDuration
import racra.compose.smooth_corner_rect_library.AbsoluteSmoothCornerShape
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import io.github.raghavsatyadev.openplayer.presentation.components.LibrarySortBottomSheet
import io.github.raghavsatyadev.openplayer.data.model.SortOption
import io.github.raghavsatyadev.openplayer.data.model.PlaylistShapeType
import io.github.raghavsatyadev.openplayer.data.model.isSmartPlaylist
import io.github.raghavsatyadev.openplayer.data.playlist.rules.SmartRuleCodec
import io.github.raghavsatyadev.openplayer.presentation.components.smartrules.SmartRulePlaylistSheet
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import io.github.raghavsatyadev.openplayer.presentation.components.rememberModalSheetState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import io.github.raghavsatyadev.openplayer.presentation.utils.rememberAppToaster
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.window.DialogProperties

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun PlaylistDetailScreen(
    playlistId: String,
    onBackClick: () -> Unit,
    onDeletePlayListClick: () -> Unit,
    playerViewModel: PlayerViewModel,
    playlistViewModel: PlaylistViewModel = koinViewModel(),
    cloudDownloadsViewModel: CloudDownloadsViewModel = koinViewModel(),
    navController: AppNavigator
) {
    val uiState by playlistViewModel.uiState.collectAsStateWithLifecycle()
    val playerStableState by playerViewModel.stablePlayerState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sortSheetTitle = stringResource(Res.string.presentation_batch_b_sort_songs)
    val toastAddedToQueue = stringResource(Res.string.toast_added_to_queue)
    val toastPlayingNext = stringResource(Res.string.toast_playing_next)
    val currentPlaylist = uiState.currentPlaylistDetails
    val isFolderPlaylist = currentPlaylist?.id?.startsWith(FOLDER_PLAYLIST_PREFIX) == true
    val isSmartPlaylist = currentPlaylist?.isSmartPlaylist == true
    val isEditablePlaylist = !isFolderPlaylist && !isSmartPlaylist
    val songsInPlaylist = uiState.currentPlaylistSongs

    LaunchedEffect(playlistId) {
        playlistViewModel.loadPlaylistDetails(playlistId)
    }

    var showAddSongsSheet by remember { mutableStateOf(false) }
    var showSongInfoBottomSheet by remember { mutableStateOf(false) }
    var showEditPlaylistDialog by remember { mutableStateOf(false) }
    var showRuleSheet by remember { mutableStateOf(false) }

    val m3uExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/x-mpegurl")
    ) { uri ->
        uri?.let {
            currentPlaylist?.let { playlist ->
                playlistViewModel.exportM3u(playlist, it, context)
            }
        }
    }

    val selectedSongForInfo by playerViewModel.selectedSongForInfo.collectAsStateWithLifecycle()
    val favoriteIds by playerViewModel.favoriteSongIds.collectAsStateWithLifecycle()
    val stableOnMoreOptionsClick: (Song) -> Unit = remember {
        { song ->
            playerViewModel.selectSongForInfo(song)
            showSongInfoBottomSheet = true
        }
    }
    val systemNavBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val navBarCompactMode by playerViewModel.navBarCompactMode.collectAsStateWithLifecycle()
    val bottomBarHeightDp = resolveNavBarOccupiedHeight(systemNavBarInset, navBarCompactMode)
    var showPlaylistBottomSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val toaster = rememberAppToaster()

    PlaylistDetailScreenContent(
        uiState = uiState,
        playerStableState = playerStableState,
        listState = listState,
        onBackClick = onBackClick,
        onShowSortClick = { playerViewModel.showSortingSheet() },
        onPlayAll = { songs ->
            if (currentPlaylist != null && songs.isNotEmpty()) {
                playerViewModel.playSongs(
                    songs,
                    songs.first(),
                    currentPlaylist.name,
                    currentPlaylist.id,
                )
                if (playerStableState.isShuffleEnabled) playerViewModel.toggleShuffle()
            }
        },
        onShuffleAll = { songs ->
            if (currentPlaylist != null && songs.isNotEmpty()) {
                playerViewModel.playSongsShuffled(
                    songsToPlay = songs,
                    queueName = currentPlaylist.name,
                    playlistId = currentPlaylist.id,
                    startAtZero = true,
                )
            }
        },
        onSongClick = { song, songs ->
            if (currentPlaylist != null) {
                playerViewModel.playSongs(
                    songs,
                    song,
                    currentPlaylist.name,
                    currentPlaylist.id
                )
            }
        },
        onSongMoreOptionsClick = stableOnMoreOptionsClick,
        onRemoveSongClick = { songId ->
            if (isEditablePlaylist && currentPlaylist != null) {
                playlistViewModel.removeSongFromPlaylist(currentPlaylist.id, songId)
            }
        },
        onReorderSongs = { fromIdx, toIdx ->
            currentPlaylist?.let {
                playlistViewModel.reorderSongsInPlaylist(it.id, fromIdx, toIdx)
            }
        },
        onAddSongsClick = { showAddSongsSheet = true },
        onEditPlaylistClick = { showEditPlaylistDialog = true },
        onEditSmartRulesClick = { showRuleSheet = true },
        onDeletePlaylistConfirm = { id ->
            playlistViewModel.deletePlaylist(id)
            onDeletePlayListClick()
        },
        onSetDefaultTransitionClick = { navController.navigateSafely(Screen.EditTransition(playlistId)) },
        onDownloadPlaylistClick = { cloudSongs ->
            cloudDownloadsViewModel.downloadSelected(cloudSongs)
            scope.launch {
                toaster.show(
                    getPluralString(
                        Res.plurals.cloud_download_selected_started,
                        cloudSongs.size,
                        cloudSongs.size,
                    )
                )
            }
        },
        onExportPlaylistClick = { fileName -> m3uExportLauncher.launch(fileName) },
        songPlaybackStateProvider = { song ->
            val playbackUiState by remember(song.id, playerViewModel) {
                playerViewModel.stablePlayerState
                    .map { state ->
                        val isCurrent = state.currentSong?.id == song.id
                        LibrarySongPlaybackUiState(
                            isCurrentSong = isCurrent,
                            isPlaying = isCurrent && state.isPlaying
                        )
                    }
                    .distinctUntilChanged()
            }.collectAsStateWithLifecycle(initialValue = LibrarySongPlaybackUiState())
            playbackUiState
        },
        overlaysContent = {
            if (showAddSongsSheet && currentPlaylist != null && isEditablePlaylist) {
                SongPickerBottomSheet(
                    initiallySelectedSongIds = currentPlaylist.songIds.toSet(),
                    onDismiss = { showAddSongsSheet = false },
                    onConfirm = { selectedIds ->
                        playlistViewModel.addSongsToPlaylist(currentPlaylist.id, selectedIds.toList())
                        showAddSongsSheet = false
                    },
                    playerViewModel = playerViewModel
                )
            }

            SmartRulePlaylistSheet(
                visible = showRuleSheet && currentPlaylist != null,
                editing = currentPlaylist,
                onDismiss = { showRuleSheet = false }
            )

            if (showEditPlaylistDialog && currentPlaylist != null) {
                val initialShapeType = try {
                    currentPlaylist.coverShapeType?.let { PlaylistShapeType.valueOf(it) } ?: PlaylistShapeType.Circle
                } catch (e: Exception) {
                    PlaylistShapeType.Circle
                }

                EditPlaylistDialog(
                    visible = showEditPlaylistDialog,
                    currentName = currentPlaylist.name,
                    currentImageUri = currentPlaylist.coverImageUri,
                    currentColor = currentPlaylist.coverColorArgb,
                    currentIconName = currentPlaylist.coverIconName,
                    currentShapeType = initialShapeType,
                    currentShapeDetail1 = currentPlaylist.coverShapeDetail1,
                    currentShapeDetail2 = currentPlaylist.coverShapeDetail2,
                    currentShapeDetail3 = currentPlaylist.coverShapeDetail3,
                    currentShapeDetail4 = currentPlaylist.coverShapeDetail4,
                    onDismiss = { showEditPlaylistDialog = false },
                    onSave = { name, imageUri, color, icon, scale, panX, panY, shapeType, d1, d2, d3, d4 ->
                        playlistViewModel.updatePlaylistParameters(
                            playlistId = currentPlaylist.id,
                            name = name,
                            coverImageUri = imageUri,
                            coverColor = color,
                            coverIcon = icon,
                            cropScale = scale,
                            cropPanX = panX,
                            cropPanY = panY,
                            coverShapeType = shapeType,
                            coverShapeDetail1 = d1,
                            coverShapeDetail2 = d2,
                            coverShapeDetail3 = d3,
                            coverShapeDetail4 = d4
                        )
                        showEditPlaylistDialog = false
                    }
                )
            }

            if (showSongInfoBottomSheet && selectedSongForInfo != null) {
                val currentSong = selectedSongForInfo
                val isFavorite = remember(currentSong?.id, favoriteIds) {
                    derivedStateOf {
                        currentSong?.let {
                            favoriteIds.contains(it.id)
                        }
                    }
                }.value ?: false

                if (currentSong != null) {
                    SongInfoBottomSheet(
                        song = currentSong,
                        isFavorite = isFavorite,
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
                            playerViewModel.sendToast(toastAddedToQueue)
                        },
                        onAddNextToQueue = {
                            playerViewModel.queueActions.addSongNextToQueue(currentSong)
                            showSongInfoBottomSheet = false
                            playerViewModel.sendToast(toastPlayingNext)
                        },
                        onAddToPlayList = {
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
                                navController.navigateSafelyReplacing(
                                    route = Screen.GenreDetail(java.net.URLEncoder.encode(it, "UTF-8")),
                                    patternToPop = Screen.GenreDetail::class
                                )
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
                        removeFromListTrigger = {
                            playlistViewModel.removeSongFromPlaylist(playlistId, currentSong.id)
                        }
                    )
                    if (showPlaylistBottomSheet) {
                        val playlistUiState by playlistViewModel.uiState.collectAsStateWithLifecycle()

                        PlaylistBottomSheet(
                            playlistUiState = playlistUiState,
                            songs = persistentListOf(currentSong),
                            onDismiss = {
                                showPlaylistBottomSheet = false
                            },
                            currentPlaylistId = playlistId,
                            bottomBarHeight = bottomBarHeightDp,
                            playerViewModel = playerViewModel,
                        )
                    }
                }
            }

            val isSortSheetVisible by playerViewModel.isSortingSheetVisible.collectAsStateWithLifecycle()

            if (isSortSheetVisible) {
                val isManualMode = uiState.playlistSongsOrderMode is PlaylistSongsOrderMode.Manual
                val rawOption = uiState.currentPlaylistSongsSortOption
                val currentSortOption = if (isManualMode) {
                    SortOption.SongDefaultOrder
                } else if (currentPlaylist != null) {
                    rawOption
                } else {
                    SortOption.SongTitleAZ
                }

                val songSortOptions = persistentListOf(
                    SortOption.SongDefaultOrder,
                    SortOption.SongTitleAZ,
                    SortOption.SongTitleZA,
                    SortOption.SongArtist,
                    SortOption.SongArtistDesc,
                    SortOption.SongAlbum,
                    SortOption.SongAlbumDesc,
                    SortOption.SongDateAdded,
                    SortOption.SongDateAddedAsc,
                    SortOption.SongDuration,
                    SortOption.SongDurationAsc
                )

                LibrarySortBottomSheet(
                    title = sortSheetTitle,
                    options = songSortOptions,
                    selectedOption = currentSortOption,
                    onDismiss = { playerViewModel.hideSortingSheet() },
                    onOptionSelected = { option ->
                        playlistViewModel.sortPlaylistSongs(option)
                        playerViewModel.hideSortingSheet()
                        scope.launch {
                            kotlinx.coroutines.delay(100)
                            listState.animateScrollToItem(0)
                        }
                    },
                    onDirectionToggle = { option ->
                        playlistViewModel.sortPlaylistSongs(option)
                        scope.launch {
                            kotlinx.coroutines.delay(100)
                            listState.animateScrollToItem(0)
                        }
                    },
                    showViewToggle = false
                )
            }
        },
    )
}

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
internal fun PlaylistDetailScreenContent(
    uiState: PlaylistUiState,
    playerStableState: StablePlayerState = StablePlayerState(),
    listState: LazyListState = rememberLazyListState(),
    onBackClick: () -> Unit = {},
    onShowSortClick: () -> Unit = {},
    onPlayAll: (List<Song>) -> Unit = {},
    onShuffleAll: (List<Song>) -> Unit = {},
    onSongClick: (Song, List<Song>) -> Unit = { _, _ -> },
    onSongMoreOptionsClick: (Song) -> Unit = {},
    onRemoveSongClick: (String) -> Unit = {},
    onReorderSongs: (Int, Int) -> Unit = { _, _ -> },
    onAddSongsClick: () -> Unit = {},
    onEditPlaylistClick: () -> Unit = {},
    onEditSmartRulesClick: () -> Unit = {},
    onDeletePlaylistConfirm: (String) -> Unit = {},
    onSetDefaultTransitionClick: () -> Unit = {},
    onDownloadPlaylistClick: (List<Song>) -> Unit = {},
    onExportPlaylistClick: (String) -> Unit = {},
    songPlaybackStateProvider: (@Composable (Song) -> LibrarySongPlaybackUiState)? = null,
    overlaysContent: @Composable () -> Unit = {},
) {
    val hasCurrentSong by remember(playerStableState.currentSong) {
        derivedStateOf { playerStableState.currentSong != null }
    }
    val fallbackPlaylistName = stringResource(Res.string.shortcut_playlist_short)
    val sortSongsLabel = stringResource(Res.string.presentation_batch_b_sort_songs)
    val moreOptionsLabel = stringResource(Res.string.presentation_batch_b_more_options)
    val playItLabel = stringResource(Res.string.presentation_batch_b_play_it)
    val shuffleLabel = stringResource(Res.string.shortcut_shuffle_short)
    val addSongsCd = stringResource(Res.string.presentation_batch_b_add_songs)
    val addLabel = stringResource(Res.string.presentation_batch_b_add)
    val removeLabel = stringResource(Res.string.cd_remove)
    val removeSongsCd = stringResource(Res.string.presentation_batch_b_remove_songs)
    val reorderLabel = stringResource(Res.string.presentation_batch_b_reorder)
    val reorderSongsCd = stringResource(Res.string.presentation_batch_b_reorder_songs)
    val reorderSongCd = stringResource(Res.string.presentation_batch_b_reorder_song)
    val playlistEmptyTitle = stringResource(Res.string.presentation_batch_b_playlist_empty_title)
    val playlistEmptyFolder = stringResource(Res.string.presentation_batch_b_playlist_empty_folder_body)
    val playlistEmptyAddHint = stringResource(Res.string.presentation_batch_b_playlist_empty_add_hint)
    val playlistOptionsTitle = stringResource(Res.string.presentation_batch_b_playlist_options_title)
    val editPlaylistLabel = stringResource(Res.string.presentation_batch_b_edit_playlist)
    val deletePlaylistLabel = stringResource(Res.string.presentation_batch_b_delete_playlist)
    val setDefaultTransitionLabel = stringResource(Res.string.presentation_batch_b_set_default_transition)
    val exportPlaylistLabel = stringResource(Res.string.presentation_batch_b_export_playlist)
    val downloadPlaylistLabel = stringResource(Res.string.cloud_playlist_download)
    val deletePlaylistConfirmTitle = stringResource(Res.string.presentation_batch_b_delete_playlist_confirm_title)
    val deletePlaylistConfirmBody = stringResource(Res.string.presentation_batch_b_delete_playlist_confirm_body)
    val currentPlaylist = uiState.currentPlaylistDetails
    val isFolderPlaylist = currentPlaylist?.id?.startsWith(FOLDER_PLAYLIST_PREFIX) == true
    val isSmartPlaylist = currentPlaylist?.isSmartPlaylist == true
    val isEditablePlaylist = !isFolderPlaylist && !isSmartPlaylist
    val songsInPlaylist = uiState.currentPlaylistSongs
    val cloudSongsInPlaylist = remember(songsInPlaylist) {
        CloudOfflineRepository.downloadCandidates(songsInPlaylist)
    }

    var isReorderModeEnabled by remember { mutableStateOf(false) }
    var isRemoveModeEnabled by remember { mutableStateOf(false) }
    var showPlaylistOptionsSheet by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    // The initial position identifies an occurrence, even when the same song appears twice.
    // Move the entry with its key so dragging never changes a row's identity.
    var localReorderableEntries by remember(songsInPlaylist) {
        mutableStateOf(songsInPlaylist.withIndex().toList())
    }
    val localReorderableSongs = remember(localReorderableEntries) {
        localReorderableEntries.map { it.value }
    }

    val haptics = rememberAppHapticPerformer()
    val appHapticsConfig = LocalAppHapticsConfig.current
    var lastMovedFrom by remember { mutableStateOf<Int?>(null) }
    var lastMovedTo by remember { mutableStateOf<Int?>(null) }

    val reorderableState = rememberReorderableLazyListState(
        lazyListState = listState,
        onMove = { from, to ->
            localReorderableEntries = localReorderableEntries.toMutableList().apply {
                add(to.index, removeAt(from.index))
            }
            if (lastMovedFrom == null) {
                lastMovedFrom = from.index
            }
            lastMovedTo = to.index
        }
    )

    LaunchedEffect(reorderableState.isAnyItemDragging, isEditablePlaylist) {
        if (isEditablePlaylist && !reorderableState.isAnyItemDragging && lastMovedFrom != null && lastMovedTo != null) {
            if (lastMovedFrom != lastMovedTo) {
                onReorderSongs(lastMovedFrom!!, lastMovedTo!!)
            }
            lastMovedFrom = null
            lastMovedTo = null
        } else if (!isEditablePlaylist && !reorderableState.isAnyItemDragging) {
            lastMovedFrom = null
            lastMovedTo = null
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
    // The cover would leave no room for the songs on short (landscape phone) windows.
    val hasRoomForCover = LocalWindowInfo.current.containerDpSize.height >= 560.dp
    // The same first songs the library thumbnail uses, so the collage matches it.
    val coverSongs = remember(currentPlaylist?.songIds, songsInPlaylist) {
        currentPlaylist?.songIds.orEmpty().take(4)
            .mapNotNull { id -> songsInPlaylist.firstOrNull { it.id == id } }
            .toImmutableList()
    }

    Scaffold(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            // TwoRowsTopAppBar styled like LargeFlexibleTopAppBar; it tells the title which row
            // it is in, so the cover only shows above the expanded title.
            TwoRowsTopAppBar(
                title = { expanded ->
                    Column(if (expanded) Modifier.fillMaxWidth() else Modifier) {
                        if (expanded && hasRoomForCover && currentPlaylist != null) {
                            PlaylistCover(
                                playlist = currentPlaylist,
                                playlistSongs = coverSongs,
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 16.dp),
                                size = 168.dp
                            )
                        }
                        AutoScrollingText(
                            modifier = Modifier.padding(start = 8.dp),
                            text = currentPlaylist?.name ?: fallbackPlaylistName,
                            style = if (expanded) {
                                MaterialTheme.typography.displaySmall.copy(fontFamily = RoundedSans)
                            } else {
                                LocalTextStyle.current.copy(fontFamily = RoundedSans)
                            },
                            gradientEdgeColor = MaterialTheme.colorScheme.surface
                        )
                    }
                },
                collapsedHeight = TopAppBarDefaults.LargeAppBarCollapsedHeight,
                expandedHeight = TopAppBarDefaults.LargeFlexibleAppBarWithSubtitleExpandedHeight,
                colors = TopAppBarDefaults.topAppBarColors(
                    scrolledContainerColor = Color.Transparent,
                    containerColor = Color.Transparent
                ),
                subtitle = { expanded ->
                    Text(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .then(if (expanded) Modifier.paddingFromBaseline(bottom = 28.dp) else Modifier),
                        text = stringResource(Res.string.presentation_batch_f_status_bullet_step,
                            formatSongCount(songsInPlaylist.size),
                            formatTotalDuration(songsInPlaylist)
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = RoundedSans),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(
                        modifier = Modifier.padding(start = 10.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        onClick = onBackClick
                    ) {
                        Icon(vectorResource(Res.drawable.rounded_arrow_back_24), stringResource(Res.string.auth_cd_back))
                    }
                },
                actions = {
                    IconButton(onClick = onShowSortClick) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.rounded_sort_24),
                            contentDescription = sortSongsLabel
                        )
                    }
                    if (!isFolderPlaylist) {
                        FilledTonalIconButton(
                            modifier = Modifier.padding(end = 10.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            onClick = { showPlaylistOptionsSheet = true }
                        ) { Icon(vectorResource(Res.drawable.rounded_more_vert_24), moreOptionsLabel) }
                    }
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && currentPlaylist == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()), Alignment.Center
            ) { ContainedLoadingIndicator() }
        } else if (uiState.playlistNotFound) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()), Alignment.Center
            ) { Text(stringResource(Res.string.playlist_not_found)) }
        } else if (currentPlaylist == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()), Alignment.Center
            ) { ContainedLoadingIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                val actionButtonsHeight = 42.dp
                val playbackControlBottomPadding = if (isFolderPlaylist) 8.dp else 6.dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 62.dp)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = playbackControlBottomPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onPlayAll(localReorderableSongs) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 62.dp - playbackControlBottomPadding),
                        enabled = localReorderableSongs.isNotEmpty(),
                        shape = AbsoluteSmoothCornerShape(
                            cornerRadiusTL = 60.dp,
                            smoothnessAsPercentTR = 60,
                            cornerRadiusTR = 14.dp,
                            smoothnessAsPercentTL = 60,
                            cornerRadiusBL = 60.dp,
                            smoothnessAsPercentBR = 60,
                            cornerRadiusBR = 14.dp,
                            smoothnessAsPercentBL = 60
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            vectorResource(Res.drawable.rounded_play_arrow_filled_24),
                            contentDescription = stringResource(Res.string.cd_play),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        TightWrapText(
                            text = playItLabel,
                            modifier = Modifier.padding(end = 4.dp),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                            lineHeight = 20.sp
                        )
                    }
                    FilledTonalButton(
                        onClick = { onShuffleAll(localReorderableSongs) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 62.dp - playbackControlBottomPadding),
                        enabled = localReorderableSongs.isNotEmpty(),
                        shape = AbsoluteSmoothCornerShape(
                            cornerRadiusTL = 14.dp,
                            smoothnessAsPercentTR = 60,
                            cornerRadiusTR = 60.dp,
                            smoothnessAsPercentTL = 60,
                            cornerRadiusBL = 14.dp,
                            smoothnessAsPercentBR = 60,
                            cornerRadiusBR = 60.dp,
                            smoothnessAsPercentBL = 60
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(
                            vectorResource(Res.drawable.rounded_shuffle_24),
                            contentDescription = shuffleLabel,
                            modifier = Modifier.size(ButtonDefaults.IconSize)
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        TightWrapText(
                            text = shuffleLabel,
                            modifier = Modifier.padding(end = 4.dp),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 2,
                            lineHeight = 20.sp
                        )
                    }
                }

                if (isEditablePlaylist) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 8.dp, top = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val reorderCornerRadius by animateDpAsState(
                            targetValue = if (isReorderModeEnabled) 24.dp else 12.dp,
                            label = "reorderCornerRadius"
                        )
                        val reorderButtonColor by animateColorAsState(
                            targetValue = if (isReorderModeEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            label = "reorderButtonColor"
                        )
                        val reorderIconColor by animateColorAsState(
                            targetValue = if (isReorderModeEnabled) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                            label = "reorderIconColor"
                        )

                        val removeCornerRadius by animateDpAsState(
                            targetValue = if (isRemoveModeEnabled) 24.dp else 12.dp,
                            label = "removeCornerRadius"
                        )
                        val removeButtonColor by animateColorAsState(
                            targetValue = if (isRemoveModeEnabled) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            label = "removeButtonColor"
                        )
                        val removeIconColor by animateColorAsState(
                            targetValue = if (isRemoveModeEnabled) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                            label = "removeIconColor"
                        )

                        Button(
                            onClick = onAddSongsClick,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                            ),
                            modifier = Modifier
                                .heightIn(min = actionButtonsHeight)
                                .animateContentSize()
                        ) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.rounded_add_24),
                                contentDescription = addSongsCd,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                modifier = Modifier.padding(end = 4.dp),
                                text = addLabel,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        val chipScrollState = rememberScrollState()
                        val showStartFade by remember {
                            derivedStateOf { chipScrollState.value > 0 }
                        }
                        val showEndFade by remember {
                            derivedStateOf { chipScrollState.value < chipScrollState.maxValue }
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    val gradientWidth = 8.dp.toPx()

                                    if (showStartFade) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(Color.Transparent, Color.Black),
                                                endX = gradientWidth
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }

                                    if (showEndFade) {
                                        drawRect(
                                            brush = Brush.horizontalGradient(
                                                colors = listOf(Color.Black, Color.Transparent),
                                                startX = this.size.width - gradientWidth
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                }
                        ) {
                            val containerWidthPx = constraints.maxWidth

                            Layout(
                                modifier = Modifier.horizontalScroll(chipScrollState),
                                content = {
                                    Button(
                                        onClick = { isRemoveModeEnabled = !isRemoveModeEnabled },
                                        shape = RoundedCornerShape(removeCornerRadius),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = removeButtonColor,
                                            contentColor = removeIconColor
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = actionButtonsHeight)
                                            .animateContentSize()
                                            .clip(RoundedCornerShape(removeCornerRadius))
                                    ) {
                                        Icon(
                                            modifier = Modifier.size(18.dp),
                                            imageVector = vectorResource(Res.drawable.rounded_do_not_disturb_on_24),
                                            contentDescription = removeSongsCd,
                                            tint = removeIconColor
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            modifier = Modifier.padding(end = 4.dp),
                                            text = removeLabel,
                                            color = removeIconColor,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    Button(
                                        onClick = { isReorderModeEnabled = !isReorderModeEnabled },
                                        shape = RoundedCornerShape(reorderCornerRadius),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = reorderButtonColor,
                                            contentColor = reorderIconColor
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = actionButtonsHeight)
                                            .animateContentSize()
                                            .clip(RoundedCornerShape(reorderCornerRadius))
                                    ) {
                                        Icon(
                                            modifier = Modifier.size(22.dp),
                                            painter = painterResource(Res.drawable.drag_order_icon),
                                            contentDescription = reorderSongsCd,
                                            tint = reorderIconColor
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            modifier = Modifier.padding(end = 4.dp),
                                            text = reorderLabel,
                                            color = reorderIconColor,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            ) { measurables, childConstraints ->
                                val spacingPx = 8.dp.roundToPx()
                                val totalSpacing = spacingPx * (measurables.size - 1)

                                // Ask for the natural width without measuring, so we can tell
                                // whether the translated labels still fit side by side.
                                val totalNaturalWidth = measurables.sumOf { measurable ->
                                    measurable.maxIntrinsicWidth(Constraints.Infinity)
                                } + totalSpacing

                                val fits = totalNaturalWidth <= containerWidthPx && containerWidthPx > 0

                                val placeables = if (fits) {
                                    val availableSpace = containerWidthPx - totalSpacing
                                    val equalWidth = (availableSpace / measurables.size).coerceAtLeast(0)
                                    measurables.map { measurable ->
                                        measurable.measure(
                                            childConstraints.copy(
                                                minWidth = equalWidth,
                                                maxWidth = equalWidth
                                            )
                                        )
                                    }
                                } else {
                                    measurables.map { measurable ->
                                        measurable.measure(
                                            childConstraints.copy(
                                                minWidth = 0,
                                                maxWidth = Constraints.Infinity
                                            )
                                        )
                                    }
                                }

                                val layoutWidth = if (fits) containerWidthPx else totalNaturalWidth
                                val height = placeables.maxOfOrNull { it.height } ?: 0

                                layout(layoutWidth, height) {
                                    var xPosition = 0
                                    placeables.forEach { placeable ->
                                        placeable.placeRelative(x = xPosition, y = 0)
                                        xPosition += placeable.width + spacingPx
                                    }
                                }
                            }
                        }
                    }
                }

                if (localReorderableSongs.isEmpty()) {
                    Box(Modifier
                        .fillMaxSize()
                        .weight(1f), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(vectorResource(Res.drawable.rounded_music_off_24), null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text(playlistEmptyTitle, style = MaterialTheme.typography.titleMedium)
                            val emptyMessage = when {
                                isFolderPlaylist -> playlistEmptyFolder
                                isSmartPlaylist -> stringResource(Res.string.presentation_batch_b_playlist_empty_smart_body)
                                else -> playlistEmptyAddHint
                            }
                            Text(emptyMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(
                                    AbsoluteSmoothCornerShape(
                                        cornerRadiusTR = 32.dp,
                                        smoothnessAsPercentTR = 60,
                                        cornerRadiusTL = 32.dp,
                                        smoothnessAsPercentTL = 60,
                                    )
                                )
                                .background(color = MaterialTheme.colorScheme.surfaceContainerHigh),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = run {
                                val scrollbarEnd = animatedScrollbarInset(
                                    LocalShowScrollbar.current && (listState.canScrollForward || listState.canScrollBackward),
                                    24.dp,
                                    0.dp
                                )
                                PaddingValues(
                                    top = 12.dp,
                                    bottom = MiniPlayerHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp,
                                    end = scrollbarEnd
                                )
                            }
                        ) {
                            items(
                                localReorderableEntries,
                                key = { it.index },
                                contentType = { "playlist_song" }) { entry ->
                                val song = entry.value
                                val playbackUiState = if (songPlaybackStateProvider != null) {
                                    songPlaybackStateProvider(song)
                                } else {
                                    val isCurrent = playerStableState.currentSong?.id == song.id
                                    LibrarySongPlaybackUiState(
                                        isCurrentSong = isCurrent,
                                        isPlaying = isCurrent && playerStableState.isPlaying
                                    )
                                }
                                ReorderableItem(
                                    state = reorderableState,
                                    key = entry.index,
                                ) { isDragging ->
                                    val scale by animateFloatAsState(
                                        if (isDragging) 1.05f else 1f,
                                        label = "scale"
                                    )

                                    QueuePlaylistSongItem(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 0.dp)
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                            },
                                        onClick = { onSongClick(song, localReorderableSongs) },
                                        song = song,
                                        isCurrentSong = playbackUiState.isCurrentSong,
                                        isPlaying = playbackUiState.isPlaying,
                                        isDragging = isDragging,
                                        onRemoveClick = { onRemoveSongClick(song.id) },
                                        isFromPlaylist = true,
                                        isReorderModeEnabled = isReorderModeEnabled,
                                        isDragHandleVisible = isReorderModeEnabled && isEditablePlaylist,
                                        isRemoveButtonVisible = isRemoveModeEnabled && isEditablePlaylist,
                                        onMoreOptionsClick = onSongMoreOptionsClick,
                                        dragHandle = {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .draggableHandle(
                                                        onDragStarted = {
                                                            haptics.performApp(
                                                                appHapticsConfig,
                                                                AppHapticType.GestureStart
                                                            )
                                                        },
                                                        onDragStopped = {
                                                            haptics.performApp(
                                                                appHapticsConfig,
                                                                AppHapticType.GestureEnd
                                                            )
                                                        }
                                                    )
                                                    .size(40.dp)
                                            ) {
                                                Icon(
                                                    imageVector = vectorResource(Res.drawable.rounded_drag_indicator_24),
                                                    contentDescription = reorderSongCd,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        ExpressiveScrollBar(
                            listState = listState,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(
                                    bottom = if (hasCurrentSong) MiniPlayerHeight + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 20.dp else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 16.dp,
                                    end = 14.dp,
                                    top = 18.dp
                                )
                        )
                    }
                }
            }
        }
    }

    if (showPlaylistOptionsSheet && !isFolderPlaylist) {
        val sheetState = rememberModalSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showPlaylistOptionsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 4.dp,
        ) {
            // Scrolls so Export stays reachable in landscape and at large font scales.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = playlistOptionsTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    currentPlaylist?.name?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // One segmented group: 4dp apart, only the group's outer corners round.
                val isRulePlaylist = currentPlaylist?.source?.let(SmartRuleCodec::isRuleSource) == true
                val ruleShift = if (isRulePlaylist) 1 else 0
                val optionCount = (if (cloudSongsInPlaylist.isNotEmpty()) 5 else 4) + ruleShift
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PlaylistActionItem(
                        icon = painterResource(Res.drawable.rounded_edit_24),
                        label = editPlaylistLabel,
                        shape = getSegmentedItemShape(0, optionCount),
                        onClick = {
                            showPlaylistOptionsSheet = false
                            onEditPlaylistClick()
                        }
                    )
                    if (isRulePlaylist) {
                        PlaylistActionItem(
                            icon = painterResource(Res.drawable.rounded_tune_24),
                            label = stringResource(Res.string.smart_rules_edit_menu),
                            shape = getSegmentedItemShape(1, optionCount),
                            onClick = {
                                showPlaylistOptionsSheet = false
                                onEditSmartRulesClick()
                            }
                        )
                    }
                    PlaylistActionItem(
                        icon = painterResource(Res.drawable.rounded_delete_24),
                        label = deletePlaylistLabel,
                        shape = getSegmentedItemShape(1 + ruleShift, optionCount),
                        onClick = {
                            showPlaylistOptionsSheet = false
                            showDeleteConfirmation = true
                        }
                    )
                    PlaylistActionItem(
                        icon = painterResource(Res.drawable.outline_graph_1_24),
                        label = setDefaultTransitionLabel,
                        shape = getSegmentedItemShape(2 + ruleShift, optionCount),
                        onClick = {
                            showPlaylistOptionsSheet = false
                            onSetDefaultTransitionClick()
                        }
                    )
                    if (cloudSongsInPlaylist.isNotEmpty()) {
                        PlaylistActionItem(
                            icon = rememberVectorPainter(vectorResource(Res.drawable.rounded_cloud_download_filled_24)),
                            label = downloadPlaylistLabel,
                            shape = getSegmentedItemShape(3 + ruleShift, optionCount),
                            onClick = {
                                showPlaylistOptionsSheet = false
                                onDownloadPlaylistClick(cloudSongsInPlaylist)
                            },
                        )
                    }
                    PlaylistActionItem(
                        icon = painterResource(Res.drawable.rounded_attach_file_24),
                        label = exportPlaylistLabel,
                        shape = getSegmentedItemShape(optionCount - 1, optionCount),
                        onClick = {
                            showPlaylistOptionsSheet = false
                            val sanitizedName = PlaylistViewModel.sanitizeFileName(
                                currentPlaylist?.name ?: fallbackPlaylistName
                            )
                            onExportPlaylistClick("$sanitizedName.m3u")
                        }
                    )
                }
            }
        }
    }

    if (showDeleteConfirmation && currentPlaylist != null) {
        AlertDialog(
            modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
            properties = DialogProperties(usePlatformDefaultWidth = false),
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text(deletePlaylistConfirmTitle) },
            text = {
                Text(deletePlaylistConfirmBody)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlaylistConfirm(currentPlaylist.id)
                        showDeleteConfirmation = false
                    }
                ) {
                    Text(stringResource(Res.string.delete_action), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        )
    }

    overlaysContent()
}

@Preview
@Composable
private fun PlaylistDetailScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        PlaylistDetailScreenContent(
            uiState = PlaylistUiState(
                playlists = PreviewFixtures.samplePlaylists,
                currentPlaylistDetails = PreviewFixtures.samplePlaylists.first(),
                currentPlaylistSongs = PreviewFixtures.sampleSongs,
                isLoading = false,
            ),
            playerStableState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}

@Preview
@Composable
private fun PlaylistDetailScreenDarkEmptyPreview() {
    OpenPlayerPreview(darkTheme = true) {
        PlaylistDetailScreenContent(
            uiState = PlaylistUiState(
                playlists = PreviewFixtures.samplePlaylists,
                currentPlaylistDetails = PreviewFixtures.samplePlaylists.last().copy(songIds = emptyList()),
                currentPlaylistSongs = emptyList(),
                isLoading = false,
            ),
            playerStableState = PreviewFixtures.sampleStablePlayerState,
        )
    }
}


@Composable
private fun PlaylistActionItem(
    icon: Painter,
    label: String,
    shape: Shape,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenamePlaylistDialog(currentName: String, onDismiss: () -> Unit, onRename: (String) -> Unit) {
    var newName by remember { mutableStateOf(TextFieldValue(currentName)) }
    val renameTitle = stringResource(Res.string.presentation_batch_b_rename_playlist_dialog_title)
    val newNameLabel = stringResource(Res.string.presentation_batch_b_new_name)
    val renameAction = stringResource(Res.string.action_rename)
    AlertDialog(
        modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = { Text(renameTitle) },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text(newNameLabel) },
                shape = CircleShape,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (newName.text.isNotBlank()) onRename(newName.text) },
                enabled = newName.text.isNotBlank() && newName.text != currentName
            ) { Text(renameAction, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel), maxLines = 1, overflow = TextOverflow.Ellipsis) } }
    )
}
