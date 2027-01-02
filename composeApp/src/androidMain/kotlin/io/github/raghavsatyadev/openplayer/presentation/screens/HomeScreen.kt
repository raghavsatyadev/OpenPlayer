package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import io.github.raghavsatyadev.appkit.energy.EnergyScaffold
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.StageLight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.HomeGradientTopBar
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.components.RecentlyPlayedSongOptionsSheet
import io.github.raghavsatyadev.openplayer.presentation.components.StreamingProviderSheet
import io.github.raghavsatyadev.openplayer.presentation.components.resolveMainScreenBottomGradientHeight
import io.github.raghavsatyadev.openplayer.presentation.model.collectRecentlyPlayedSongIds
import io.github.raghavsatyadev.openplayer.presentation.model.mapRecentlyPlayedSongs
import io.github.raghavsatyadev.openplayer.presentation.model.withUpdatedSongs
import io.github.raghavsatyadev.openplayer.presentation.model.withoutSong
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import io.github.raghavsatyadev.openplayer.presentation.navigation.Screen
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.HomeAlbumTracksState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SettingsViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.StreamingProviderLoginViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.sharedPlayerViewModel
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.home_browse_library
import io.github.raghavsatyadev.openplayer.resources.home_jump_back_in
import io.github.raghavsatyadev.openplayer.resources.home_quick_play
import io.github.raghavsatyadev.openplayer.resources.home_see_all
import io.github.raghavsatyadev.openplayer.resources.home_your_mix_queue_name
import io.github.raghavsatyadev.openplayer.resources.presentation_batch_b_queue_recently_played
import io.github.raghavsatyadev.openplayer.resources.stringResource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.compose.viewmodel.koinViewModel

private const val HomeLoadingPlaceholderMinDurationMillis = 900L
private const val HomeQuickTracksLimit = 12

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: AppNavigator,
    paddingValuesParent: PaddingValues,
    playerViewModel: PlayerViewModel = sharedPlayerViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel(),
    streamingLoginViewModel: StreamingProviderLoginViewModel = koinViewModel(),
    onOpenSidebar: () -> Unit,
) {
    val context = LocalContext.current
    val isBenchmarkMode = remember {
        io.github.raghavsatyadev.openplayer.AppBuildInfo.benchmarkModeAllowed &&
            ((context as? android.app.Activity)?.intent?.getBooleanExtra("is_benchmark", false) ?: false)
    }
    val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val dailyMixSongs by playerViewModel.dailyMixSongs.collectAsStateWithLifecycle()
    val curatedYourMixSongs by playerViewModel.yourMixSongs.collectAsStateWithLifecycle()
    val homeMixPreviewSongs by playerViewModel.homeMixPreviewSongs.collectAsStateWithLifecycle()
    val playbackHistory by playerViewModel.playbackHistory.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    val usesFallbackHomeMix = remember(curatedYourMixSongs, dailyMixSongs) {
        curatedYourMixSongs.isEmpty() && dailyMixSongs.isEmpty()
    }
    val yourMixSongs = remember(curatedYourMixSongs, dailyMixSongs, homeMixPreviewSongs) {
        when {
            curatedYourMixSongs.isNotEmpty() -> curatedYourMixSongs
            dailyMixSongs.isNotEmpty() -> dailyMixSongs
            else -> homeMixPreviewSongs
        }
    }

    var homePlaceholderRefreshGeneration by rememberSaveable { mutableIntStateOf(0) }
    var hasHomeLoadingMinimumElapsed by rememberSaveable(homePlaceholderRefreshGeneration) {
        mutableStateOf(false)
    }

    LaunchedEffect(homePlaceholderRefreshGeneration, yourMixSongs.isEmpty()) {
        if (yourMixSongs.isEmpty()) {
            hasHomeLoadingMinimumElapsed = false
            delay(HomeLoadingPlaceholderMinDurationMillis)
            hasHomeLoadingMinimumElapsed = true
        } else {
            hasHomeLoadingMinimumElapsed = true
        }
    }

    val recentSongIds = remember(playbackHistory) {
        collectRecentlyPlayedSongIds(playbackHistory = playbackHistory, maxItems = 24)
    }
    val recentlyPlayedSourceSongs by remember(recentSongIds, playerViewModel) {
        playerViewModel.observeSongs(recentSongIds).map<List<Song>, List<Song>?> { it }
    }.collectAsStateWithLifecycle(initialValue = if (recentSongIds.isEmpty()) persistentListOf() else null)

    val latestRecentlyPlayedSongs = remember(playbackHistory, recentlyPlayedSourceSongs) {
        val sourceSongs = recentlyPlayedSourceSongs ?: return@remember emptyList()
        mapRecentlyPlayedSongs(playbackHistory = playbackHistory, songs = sourceSongs, maxItems = 24)
    }
    var recentlyPlayedSongs by rememberSaveable { mutableStateOf(latestRecentlyPlayedSongs) }
    val latestRecentlyPlayedState = rememberUpdatedState(latestRecentlyPlayedSongs)

    LaunchedEffect(latestRecentlyPlayedSongs, lifecycleOwner) {
        val isHomeVisible = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        recentlyPlayedSongs = if (recentlyPlayedSongs.isEmpty() || !isHomeVisible) {
            latestRecentlyPlayedSongs
        } else {
            recentlyPlayedSongs.withUpdatedSongs(latestRecentlyPlayedSongs)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                recentlyPlayedSongs = latestRecentlyPlayedState.value
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val recentlyPlayedQueue = remember(recentlyPlayedSongs) {
        recentlyPlayedSongs.map { it.song }.toImmutableList()
    }

    ReportDrawnWhen {
        yourMixSongs.isNotEmpty() || recentlyPlayedQueue.isNotEmpty() || hasHomeLoadingMinimumElapsed || isBenchmarkMode
    }

    val yourMixQueueName = stringResource(Res.string.home_your_mix_queue_name)
    val recentlyPlayedQueueName = stringResource(Res.string.presentation_batch_b_queue_recently_played)

    val initialCurrentSong = remember(playerViewModel) {
        playerViewModel.stablePlayerState.value.currentSong
    }
    val currentSong by remember(playerViewModel.stablePlayerState) {
        playerViewModel.stablePlayerState.map { it.currentSong }
    }.collectAsStateWithLifecycle(initialValue = initialCurrentSong)
    val isPlaying by remember(playerViewModel.stablePlayerState) {
        playerViewModel.stablePlayerState.map { it.isPlaying }.distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = false)

    val navBarCompactMode by playerViewModel.navBarCompactMode.collectAsStateWithLifecycle()
    var showStreamingProviderSheet by remember { mutableStateOf(false) }
    var recentSongForOptions by remember { mutableStateOf<HomeSongOptions?>(null) }

    val featuredSong = currentSong ?: recentlyPlayedQueue.firstOrNull() ?: yourMixSongs.firstOrNull()
    val hasRecentHistory = recentlyPlayedQueue.isNotEmpty()
    val quickTracks = remember(recentlyPlayedQueue, yourMixSongs) {
        val source = if (recentlyPlayedQueue.isNotEmpty()) recentlyPlayedQueue else yourMixSongs
        source.take(HomeQuickTracksLimit).toImmutableList()
    }
    val shouldShowLoadingPlaceholder = featuredSong == null && !hasHomeLoadingMinimumElapsed
    val albumShelf = rememberHomeAlbumShelfState(playerViewModel)

    // The queue behind the rows on screen, shared by tap and long-press.
    val albumOnScreen = albumShelf.shown
    val rowQueue = albumOnScreen?.songs ?: if (hasRecentHistory) recentlyPlayedQueue else yourMixSongs
    val rowQueueName = albumOnScreen?.title
        ?: if (hasRecentHistory) recentlyPlayedQueueName else yourMixQueueName

    HomeScreenContent(
        paddingValuesParent = paddingValuesParent,
        featuredSong = featuredSong,
        quickTracks = quickTracks,
        hasRecentHistory = hasRecentHistory,
        currentSongId = currentSong?.id,
        isPlaying = isPlaying,
        shouldShowLoadingPlaceholder = shouldShowLoadingPlaceholder,
        navBarCompactMode = navBarCompactMode,
        isDarkTheme = settingsUiState.appThemeMode.isDark,
        onThemeToggle = { toDark -> settingsViewModel.setAppThemeMode(AppThemeMode.of(toDark)) },
        onOpenSidebar = onOpenSidebar,
        onStreamingClick = { showStreamingProviderSheet = true },
        onSettingsClick = { navController.navigateSafely(Screen.Settings) },
        onRefreshPlaceholder = {
            homePlaceholderRefreshGeneration++
            settingsViewModel.refreshLibrary()
            playerViewModel.forceUpdateDailyMix()
        },
        onPrimaryHeroClick = {
            val hero = featuredSong ?: return@HomeScreenContent
            if (currentSong?.id == hero.id) {
                if (!isPlaying) playerViewModel.transport.playPause()
                playerViewModel.expandPlayerSheet()
            } else if (hasRecentHistory) {
                playerViewModel.playSongs(recentlyPlayedQueue, hero, recentlyPlayedQueueName)
            } else if (usesFallbackHomeMix) {
                playerViewModel.showAndPlaySongFromLibrary(hero, queueName = yourMixQueueName)
            } else {
                playerViewModel.showAndPlaySong(hero, yourMixSongs, yourMixQueueName)
            }
        },
        onShuffleAllClick = {
            if (usesFallbackHomeMix) {
                playerViewModel.shuffleAllSongs(queueName = yourMixQueueName)
            } else {
                playerViewModel.playSongsShuffled(
                    songsToPlay = yourMixSongs,
                    queueName = yourMixQueueName,
                    startAtZero = true,
                )
            }
        },
        albumShelf = albumShelf,
        onOpenAlbum = { navController.navigateSafely(Screen.AlbumDetail(it)) },
        onTrackClick = { song ->
            if (albumOnScreen != null || hasRecentHistory) {
                playerViewModel.playSongs(rowQueue, song, rowQueueName)
            } else if (usesFallbackHomeMix) {
                playerViewModel.showAndPlaySongFromLibrary(song, queueName = yourMixQueueName)
            } else {
                playerViewModel.showAndPlaySong(song, yourMixSongs, yourMixQueueName)
            }
        },
        onTrackLongClick = { song -> recentSongForOptions = HomeSongOptions(song, rowQueue, rowQueueName) },
        onSeeAllTracksClick = {
            if (hasRecentHistory) {
                navController.navigateSafely(Screen.RecentlyPlayed)
            } else {
                navController.navigateToTabRoot(Screen.Library)
            }
        },
        onOpenDailyMix = { navController.navigateSafely(Screen.DailyMixScreen) },
        onOpenLibrary = { navController.navigateToTabRoot(Screen.Library) },
        onOpenStats = { navController.navigateSafely(Screen.Stats(fromCard = true)) },
        onOpenEqualizer = { navController.navigateSafely(Screen.Equalizer()) },
        overlaysContent = {
            if (showStreamingProviderSheet) {
                val isNavidromeLoggedIn by streamingLoginViewModel.isNavidromeLoggedIn.collectAsStateWithLifecycle()
                val isJellyfinLoggedIn by streamingLoginViewModel.isJellyfinLoggedIn.collectAsStateWithLifecycle()
                StreamingProviderSheet(
                    onDismissRequest = { showStreamingProviderSheet = false },
                    isNavidromeLoggedIn = isNavidromeLoggedIn,
                    onNavigateToNavidromeDashboard = { navController.navigateSafely(Screen.NavidromeDashboard) },
                    isJellyfinLoggedIn = isJellyfinLoggedIn,
                    onNavigateToJellyfinDashboard = { navController.navigateSafely(Screen.JellyfinDashboard) },
                )
            }
            recentSongForOptions?.let { options ->
                RecentlyPlayedSongOptionsSheet(
                    song = options.song,
                    queueSongs = options.queue,
                    queueName = options.queueName,
                    playerViewModel = playerViewModel,
                    onDismiss = { recentSongForOptions = null },
                    onSongDeleted = { deletedSong ->
                        recentlyPlayedSongs = recentlyPlayedSongs.withoutSong(deletedSong.id)
                    },
                    onNavigateToAlbum = { selectedSong ->
                        navController.navigateSafelyReplacing(
                            route = Screen.AlbumDetail(selectedSong.albumId),
                            patternToPop = Screen.AlbumDetail::class,
                        )
                    },
                    onNavigateToArtist = { artistId ->
                        navController.navigateSafelyReplacing(
                            route = Screen.ArtistDetail(artistId),
                            patternToPop = Screen.ArtistDetail::class,
                        )
                    },
                    onNavigateToGenre = { selectedSong ->
                        selectedSong.genre?.let {
                            navController.navigateSafely(Screen.GenreDetail(java.net.URLEncoder.encode(it, "UTF-8")))
                        }
                    },
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeScreenContent(
    paddingValuesParent: PaddingValues = PaddingValues(),
    featuredSong: Song? = null,
    quickTracks: ImmutableList<Song> = persistentListOf(),
    hasRecentHistory: Boolean = false,
    currentSongId: String? = null,
    isPlaying: Boolean = false,
    shouldShowLoadingPlaceholder: Boolean = false,
    navBarCompactMode: Boolean = false,
    listState: LazyListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() },
    isDarkTheme: Boolean = false,
    onThemeToggle: ((Boolean) -> Unit)? = null,
    onOpenSidebar: () -> Unit = {},
    onStreamingClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onRefreshPlaceholder: () -> Unit = {},
    onPrimaryHeroClick: () -> Unit = {},
    onShuffleAllClick: () -> Unit = {},
    onTrackClick: (Song) -> Unit = {},
    onTrackLongClick: (Song) -> Unit = {},
    onSeeAllTracksClick: () -> Unit = {},
    onOpenDailyMix: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenEqualizer: () -> Unit = {},
    albumShelf: HomeAlbumShelfState? = null,
    onOpenAlbum: (Long) -> Unit = {},
    overlaysContent: @Composable () -> Unit = {},
) {
    val bottomPadding = if (currentSongId != null) MiniPlayerHeight + MiniPlayerBottomSpacer + 24.dp else 0.dp
    val bottomGradientHeight = resolveMainScreenBottomGradientHeight(navBarCompactMode)
    val density = LocalDensity.current
    val scrollThresholdPx = remember(density) { with(density) { 120.dp.toPx() } }
    val isScrolledPastThreshold = remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > scrollThresholdPx }
    }
    val fallbackTitle = stringResource(
        if (hasRecentHistory) Res.string.home_jump_back_in else Res.string.home_quick_play
    )
    val fallbackActionLabel = stringResource(
        if (hasRecentHistory) Res.string.home_see_all else Res.string.home_browse_library
    )

    val appHue = LocalAppEnergyHue.current
    Box(modifier = Modifier.fillMaxSize()) {
        EnergyScaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                HomeGradientTopBar(
                    onNavigationIconClick = onSettingsClick,
                    onStreamingClick = onStreamingClick,
                    onMenuClick = onOpenSidebar,
                    isScrolled = isScrolledPastThreshold.value,
                    isDarkTheme = isDarkTheme,
                    onThemeToggle = onThemeToggle,
                    showBuildBadge = false,
                    showChangelogButton = false,
                )
            },
        ) { innerPadding ->
            StageLight(hue = { appHue }, gain = { 0.42f })
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    bottom = paddingValuesParent.calculateBottomPadding() + 36.dp + bottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "hero_section", contentType = "hero_section") {
                    when {
                        featuredSong != null -> ContinueListeningHeroCard(
                            featuredSong = featuredSong,
                            isCurrentSong = featuredSong.id == currentSongId,
                            isPlaying = isPlaying,
                            onPrimaryPlayClick = onPrimaryHeroClick,
                            onShuffleAllClick = onShuffleAllClick,
                        )
                        shouldShowLoadingPlaceholder -> HomeHeroLoadingPlaceholder()
                        else -> HomeEmptyLibraryCard(
                            onRefresh = onRefreshPlaceholder,
                            onConnectServer = onStreamingClick,
                        )
                    }
                }

                item(key = "explore_strip", contentType = "explore_strip") {
                    HomeExploreStrip(
                        onOpenDailyMix = onOpenDailyMix,
                        onOpenLibrary = onOpenLibrary,
                        onOpenServers = onStreamingClick,
                        onOpenStats = onOpenStats,
                        onOpenEqualizer = onOpenEqualizer,
                    )
                }

                if (albumShelf != null && albumShelf.albums.isNotEmpty()) {
                    item(key = "album_shelf", contentType = "album_shelf") {
                        HomeAlbumShelf(
                            albums = albumShelf.albums,
                            pagerState = albumShelf.pagerState,
                            onOpenAlbum = onOpenAlbum,
                            onOpenRecentlyPlayed = onSeeAllTracksClick.takeIf { hasRecentHistory },
                        )
                    }
                }

                homeTrackList(
                    tracksState = albumShelf?.tracksState ?: HomeAlbumTracksState.Idle,
                    fallbackTitle = fallbackTitle,
                    fallbackActionLabel = fallbackActionLabel,
                    fallbackTracks = quickTracks,
                    currentSongId = currentSongId,
                    isPlaying = isPlaying,
                    onFallbackAction = onSeeAllTracksClick,
                    onViewAlbum = {
                        albumShelf?.let { shelf ->
                            shelf.albums.getOrNull(shelf.pagerState.settledPage)
                                ?.let { onOpenAlbum(it.id) }
                        }
                    },
                    onTrackClick = onTrackClick,
                    onTrackLongClick = onTrackLongClick,
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .height(bottomGradientHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.2f to Color.Transparent,
                            0.8f to MaterialTheme.colorScheme.surfaceContainerLowest,
                            1.0f to MaterialTheme.colorScheme.surfaceContainerLowest,
                        )
                    )
                )
        )
    }
    overlaysContent()
}

@Preview(name = "Home Hero Light", showBackground = true)
@Composable
private fun HomeScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        HomeScreenContent(
            featuredSong = PreviewFixtures.sampleSongs.first(),
            quickTracks = PreviewFixtures.sampleSongs,
            hasRecentHistory = true,
            currentSongId = PreviewFixtures.sampleSongs.first().id,
            isPlaying = true,
            isDarkTheme = false,
            onThemeToggle = {},
        )
    }
}

@Preview(name = "Home Hero Dark Empty", showBackground = true)
@Composable
private fun HomeScreenDarkEmptyPreview() {
    OpenPlayerPreview(darkTheme = true) {
        HomeScreenContent(
            featuredSong = null,
            quickTracks = persistentListOf(),
            shouldShowLoadingPlaceholder = false,
            isDarkTheme = true,
            onThemeToggle = {},
        )
    }
}
