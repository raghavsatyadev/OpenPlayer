package io.github.raghavsatyadev.openplayer.presentation.jellyfin.dashboard


import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.ui.platform.LocalLayoutDirection
import io.github.raghavsatyadev.appkit.components.IconTooltip
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import org.koin.compose.viewmodel.koinViewModel
import io.github.raghavsatyadev.openplayer.data.database.JellyfinPlaylistEntity
import io.github.raghavsatyadev.openplayer.data.jellyfin.model.JellyfinLibrary
import io.github.raghavsatyadev.openplayer.data.jellyfin.selectedJellyfinLibraryIds
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.CloudLibrarySelectorChoice
import io.github.raghavsatyadev.openplayer.presentation.components.SmartImage
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.ui.theme.RoundedSans
import racra.compose.smooth_corner_rect_library.AbsoluteSmoothCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JellyfinDashboardScreen(
    viewModel: JellyfinDashboardViewModel = koinViewModel(),
    onBack: () -> Unit,
    parentPaddingValues: PaddingValues = PaddingValues(),
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val libraries by viewModel.libraries.collectAsStateWithLifecycle()
    val librariesLoadFailed by viewModel.librariesLoadFailed.collectAsStateWithLifecycle()
    val selectedLibraryIds by viewModel.selectedLibraryIds.collectAsStateWithLifecycle()
    val librarySelectionNeedsSync by viewModel.librarySelectionNeedsSync.collectAsStateWithLifecycle()

    JellyfinDashboardScreenContent(
        playlists = playlists,
        isSyncing = isSyncing,
        syncMessage = syncMessage,
        username = viewModel.username,
        libraries = libraries,
        librariesLoadFailed = librariesLoadFailed,
        selectedLibraryIds = selectedLibraryIds,
        librarySelectionNeedsSync = librarySelectionNeedsSync,
        onBack = onBack,
        onSelectLibraries = { viewModel.setSelectedLibraryIds(it) },
        onSyncAll = { viewModel.syncAllPlaylistsAndSongs() },
        onSyncPlaylist = { viewModel.syncPlaylistSongs(it) },
        onDeletePlaylist = { viewModel.deletePlaylist(it) },
        onLoadPlaylistSongs = { viewModel.loadPlaylistSongs(it) },
        onLogout = {
            viewModel.logout()
            onBack()
        },
        parentPaddingValues = parentPaddingValues,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun JellyfinDashboardScreenContent(
    playlists: ImmutableList<JellyfinPlaylistEntity>,
    isSyncing: Boolean,
    syncMessage: String?,
    username: String?,
    libraries: ImmutableList<JellyfinLibrary>,
    librariesLoadFailed: Boolean,
    selectedLibraryIds: Set<String>,
    librarySelectionNeedsSync: Boolean,
    onBack: () -> Unit,
    onSelectLibraries: (Set<String>) -> Unit,
    onSyncAll: () -> Unit,
    onSyncPlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onLoadPlaylistSongs: (String) -> Unit,
    onLogout: () -> Unit,
    parentPaddingValues: PaddingValues = PaddingValues(),
) {
    val cardShape = AbsoluteSmoothCornerShape(
        cornerRadiusTR = 20.dp, cornerRadiusTL = 20.dp,
        cornerRadiusBR = 20.dp, cornerRadiusBL = 20.dp,
        smoothnessAsPercentTR = 60, smoothnessAsPercentTL = 60,
        smoothnessAsPercentBR = 60, smoothnessAsPercentBL = 60
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.auth_jellyfin_title),
                        fontFamily = RoundedSans,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                navigationIcon = {
                    val backLabel = stringResource(Res.string.auth_cd_back)
                    IconTooltip(backLabel) {
                        FilledTonalIconButton(
                            onClick = onBack,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(
                                vectorResource(Res.drawable.rounded_arrow_back_24),
                                contentDescription = backLabel
                            )
                        }
                    }
                },
                actions = {}
            )
        }
    ) { paddingValues ->
        JellyfinDashboardContent(
            playlists = playlists,
            isSyncing = isSyncing,
            syncMessage = syncMessage,
            username = username,
            libraries = libraries,
            librariesLoadFailed = librariesLoadFailed,
            selectedLibraryIds = selectedLibraryIds,
            librarySelectionNeedsSync = librarySelectionNeedsSync,
            onSelectLibraries = onSelectLibraries,
            onSyncAll = onSyncAll,
            onSyncPlaylist = onSyncPlaylist,
            onDeletePlaylist = onDeletePlaylist,
            onLoadPlaylistSongs = onLoadPlaylistSongs,
            onLogout = onLogout,
            cardShape = cardShape,
            paddingValues = paddingValues,
            parentPaddingValues = parentPaddingValues
        )
    }
}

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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun JellyfinDashboardContent(
    playlists: ImmutableList<JellyfinPlaylistEntity>,
    isSyncing: Boolean,
    syncMessage: String?,
    username: String?,
    libraries: ImmutableList<JellyfinLibrary>,
    librariesLoadFailed: Boolean,
    selectedLibraryIds: Set<String>,
    librarySelectionNeedsSync: Boolean,
    onSelectLibraries: (Set<String>) -> Unit,
    onSyncAll: () -> Unit,
    onSyncPlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onLoadPlaylistSongs: (String) -> Unit,
    onLogout: () -> Unit,
    cardShape: AbsoluteSmoothCornerShape,
    paddingValues: PaddingValues,
    parentPaddingValues: PaddingValues
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = paddingValues.calculateStartPadding(layoutDirection),
            end = paddingValues.calculateEndPadding(layoutDirection),
            top = paddingValues.calculateTopPadding(),
            // Clear the floating navigation bar and mini player.
            bottom = maxOf(
                paddingValues.calculateBottomPadding(),
                parentPaddingValues.calculateBottomPadding(),
            ) + MiniPlayerHeight + MiniPlayerBottomSpacer + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "header") {
            Column {
                AnimatedVisibility(
                    visible = syncMessage != null,
                    enter = slideInVertically(
                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                    ) + fadeIn(),
                    exit = fadeOut()
                ) {
                    syncMessage?.let { message ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = cardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = if (message.contains("failed"))
                                    MaterialTheme.colorScheme.errorContainer
                                else
                                    MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSyncing) {
                                    LoadingIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                }
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = RoundedSans
                                )
                            }
                        }
                    }
                }

                username?.let { name ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = cardShape,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00A4DC)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_jellyfin),
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                    tint = Color.White
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = RoundedSans,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = org.jetbrains.compose.resources.pluralStringResource(
                                        Res.plurals.dash_playlists_synced_count,
                                        playlists.size,
                                        playlists.size,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = RoundedSans,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                JellyfinMenuCard(
                    isSyncing = isSyncing,
                    libraries = libraries,
                    librariesLoadFailed = librariesLoadFailed,
                    selectedLibraryIds = selectedLibraryIds,
                    librarySelectionNeedsSync = librarySelectionNeedsSync,
                    onSelectLibraries = onSelectLibraries,
                    onSyncAll = onSyncAll,
                    onLogout = onLogout,
                    cardShape = cardShape
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(Res.string.dash_title_playlists),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = RoundedSans,
                        fontWeight = FontWeight.Bold
                    )
                    if (playlists.isEmpty()) {
                        TextButton(onClick = onSyncAll) {
                            Icon(
                                vectorResource(Res.drawable.rounded_sync_24),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(Res.string.dash_action_sync), fontFamily = RoundedSans, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        if (playlists.isEmpty() && !isSyncing) {
            item(key = "empty") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_jellyfin),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = stringResource(Res.string.dash_playlists_empty_title),
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = RoundedSans,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.dash_playlists_empty_hint_jellyfin),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = RoundedSans,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        } else {
            items(
                items = playlists,
                key = { it.id }
            ) { playlist ->
                Box(Modifier.padding(horizontal = 16.dp)) {
                    JellyfinPlaylistCard(
                        playlist = playlist,
                        onSyncClick = { onSyncPlaylist(playlist.id) },
                        onDeleteClick = { onDeletePlaylist(playlist.id) },
                        onClick = { onLoadPlaylistSongs(playlist.id) },
                        cardShape = cardShape,
                        isSyncing = isSyncing
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun JellyfinMenuCard(
    isSyncing: Boolean,
    libraries: ImmutableList<JellyfinLibrary>,
    librariesLoadFailed: Boolean,
    selectedLibraryIds: Set<String>,
    librarySelectionNeedsSync: Boolean,
    onSelectLibraries: (Set<String>) -> Unit,
    onSyncAll: () -> Unit,
    onLogout: () -> Unit,
    cardShape: AbsoluteSmoothCornerShape
) {
    var showLibrarySelector by remember { mutableStateOf(false) }
    val musicLibraries = remember(libraries) {
        libraries.filter { it.isMusic }.toImmutableList()
    }
    val effectiveSelectedIds = selectedJellyfinLibraryIds(musicLibraries, selectedLibraryIds)
    val selectedLibraryNames = remember(musicLibraries, effectiveSelectedIds) {
        musicLibraries.filter { it.id in effectiveSelectedIds }.map { it.name }.toImmutableList()
    }
    val librarySummary = when {
        librariesLoadFailed -> stringResource(Res.string.dash_libraries_load_failed)
        musicLibraries.isEmpty() -> stringResource(Res.string.dash_libraries_all)
        effectiveSelectedIds.size == musicLibraries.size -> stringResource(Res.string.dash_libraries_all)
        else -> stringResource(Res.string.dash_libraries_selected_count,
            effectiveSelectedIds.size,
            musicLibraries.size
        )
    }

    if (showLibrarySelector) {
        JellyfinLibrarySelectorSheet(
            libraries = libraries,
            musicLibraries = musicLibraries,
            selectedLibraryIds = selectedLibraryIds,
            onDismiss = { showLibrarySelector = false },
            onSelectionChange = onSelectLibraries
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = stringResource(Res.string.dash_quick_actions),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = RoundedSans,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.dash_quick_actions_jellyfin_subtitle),
                style = MaterialTheme.typography.bodySmall,
                fontFamily = RoundedSans,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            JellyfinLibrarySummaryPanel(
                librarySummary = librarySummary,
                selectedLibraryNames = selectedLibraryNames,
                selectedCount = effectiveSelectedIds.size,
                totalCount = musicLibraries.size,
                loadFailed = librariesLoadFailed,
                needsSync = librarySelectionNeedsSync,
                enabled = !isSyncing && musicLibraries.size > 1,
                onClick = { showLibrarySelector = true }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onSyncAll,
                    enabled = !isSyncing,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    if (isSyncing) {
                        LoadingIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(Res.string.dash_status_syncing), fontFamily = RoundedSans)
                    } else {
                        Icon(
                            vectorResource(Res.drawable.rounded_cloud_sync_filled_24),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(Res.string.dash_action_sync_library), fontFamily = RoundedSans)
                    }
                }

                FilledTonalButton(
                    onClick = onLogout,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(
                        vectorResource(Res.drawable.rounded_logout_mirrored_24),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(Res.string.dash_action_disconnect), fontFamily = RoundedSans)
                }
            }
        }
    }
}

@Composable
private fun JellyfinLibrarySummaryPanel(
    librarySummary: String,
    selectedLibraryNames: ImmutableList<String>,
    selectedCount: Int,
    totalCount: Int,
    loadFailed: Boolean,
    needsSync: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (needsSync) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val iconContainerColor = if (loadFailed) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconColor = if (loadFailed) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        tonalElevation = if (needsSync) 3.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (loadFailed) vectorResource(Res.drawable.rounded_warning_filled_24) else vectorResource(Res.drawable.rounded_library_music_filled_24),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = iconColor
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.dash_libraries_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = RoundedSans,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = librarySummary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = RoundedSans,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (enabled) {
                    AssistChip(
                        onClick = onClick,
                        label = {
                            Text(
                                stringResource(Res.string.dash_libraries_change),
                                fontFamily = RoundedSans
                            )
                        },
                        leadingIcon = {
                            Icon(
                                vectorResource(Res.drawable.rounded_folder_filled_24),
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize)
                            )
                        }
                    )
                }
            }

            if (needsSync || selectedLibraryNames.isNotEmpty() || totalCount > 0) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (needsSync) {
                        SuggestionChip(
                            onClick = {},
                            enabled = false,
                            label = {
                                Text(
                                    stringResource(Res.string.dash_libraries_sync_needed),
                                    fontFamily = RoundedSans
                                )
                            },
                            icon = {
                                Icon(
                                    vectorResource(Res.drawable.rounded_sync_24),
                                    contentDescription = null,
                                    modifier = Modifier.size(SuggestionChipDefaults.IconSize)
                                )
                            }
                        )
                    }

                    if (totalCount > 0) {
                        AssistChip(
                            onClick = {},
                            enabled = false,
                            label = {
                                Text(
                                    stringResource(Res.string.dash_libraries_selected_count,
                                        selectedCount,
                                        totalCount
                                    ),
                                    fontFamily = RoundedSans
                                )
                            }
                        )
                    }

                    selectedLibraryNames.take(3).forEach { libraryName ->
                        FilterChip(
                            selected = true,
                            onClick = onClick,
                            enabled = enabled,
                            label = {
                                Text(
                                    libraryName,
                                    fontFamily = RoundedSans,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    vectorResource(Res.drawable.rounded_check_circle_filled_24),
                                    contentDescription = null,
                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                )
                            }
                        )
                    }

                    val hiddenCount = (selectedLibraryNames.size - 3).coerceAtLeast(0)
                    if (hiddenCount > 0) {
                        AssistChip(
                            onClick = {},
                            enabled = false,
                            label = {
                                Text(
                                    stringResource(Res.string.dash_libraries_more_count, hiddenCount),
                                    fontFamily = RoundedSans
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JellyfinLibrarySelectorSheet(
    libraries: ImmutableList<JellyfinLibrary>,
    musicLibraries: ImmutableList<JellyfinLibrary>,
    selectedLibraryIds: Set<String>,
    onDismiss: () -> Unit,
    onSelectionChange: (Set<String>) -> Unit
) {
    val availableMusicIds = remember(musicLibraries) { musicLibraries.map { it.id }.toSet() }
    val effectiveSelectedIds = selectedJellyfinLibraryIds(musicLibraries, selectedLibraryIds)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = stringResource(Res.string.dash_libraries_title),
                style = MaterialTheme.typography.titleLarge,
                fontFamily = RoundedSans,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.dash_libraries_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = RoundedSans,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))

            CloudLibrarySelectorChoice(
                icon = vectorResource(Res.drawable.rounded_select_all_24),
                title = stringResource(Res.string.dash_libraries_all),
                subtitle = stringResource(Res.string.dash_libraries_all_subtitle),
                checked = effectiveSelectedIds.size == musicLibraries.size,
                enabled = true,
                onClick = { onSelectionChange(availableMusicIds) }
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            libraries.forEach { library ->
                if (library.isMusic) {
                    CloudLibrarySelectorChoice(
                        icon = vectorResource(Res.drawable.rounded_library_music_filled_24),
                        title = library.name,
                        subtitle = stringResource(Res.string.dash_libraries_folder_subtitle),
                        checked = library.id in effectiveSelectedIds,
                        enabled = true,
                        onClick = {
                            val nextIds = if (library.id in effectiveSelectedIds) {
                                effectiveSelectedIds - library.id
                            } else {
                                effectiveSelectedIds + library.id
                            }
                            onSelectionChange(nextIds)
                        }
                    )
                } else {
                    CloudLibrarySelectorChoice(
                        icon = vectorResource(Res.drawable.rounded_folder_filled_24),
                        title = library.name,
                        subtitle = stringResource(Res.string.dash_libraries_not_music),
                        checked = false,
                        enabled = false,
                        onClick = {}
                    )
                }
            }
        }
    }
}

@Composable
private fun JellyfinPlaylistCard(
    playlist: JellyfinPlaylistEntity,
    onSyncClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onClick: () -> Unit,
    cardShape: AbsoluteSmoothCornerShape,
    isSyncing: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    vectorResource(Res.drawable.rounded_music_note_24),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = RoundedSans,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = org.jetbrains.compose.resources.pluralStringResource(
                        Res.plurals.dash_song_count,
                        playlist.songCount,
                        playlist.songCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = RoundedSans,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val syncLabel = stringResource(Res.string.cd_sync)
            IconTooltip(syncLabel) {
                FilledTonalIconButton(
                    onClick = onSyncClick,
                    enabled = !isSyncing,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        vectorResource(Res.drawable.rounded_sync_24),
                        contentDescription = syncLabel,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(4.dp))

            val deleteLabel = stringResource(Res.string.delete_action)
            IconTooltip(deleteLabel) {
                FilledTonalIconButton(
                    onClick = onDeleteClick,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(
                        vectorResource(Res.drawable.rounded_delete_filled_24),
                        contentDescription = deleteLabel,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
