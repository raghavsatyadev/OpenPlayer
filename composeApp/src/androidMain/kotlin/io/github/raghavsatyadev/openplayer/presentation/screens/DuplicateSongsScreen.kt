package io.github.raghavsatyadev.openplayer.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerBottomSpacer
import io.github.raghavsatyadev.openplayer.presentation.components.MiniPlayerHeight
import io.github.raghavsatyadev.openplayer.presentation.navigation.AppNavigator
import io.github.raghavsatyadev.openplayer.data.library.DuplicateFinder
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.preview.OpenPlayerPreview
import io.github.raghavsatyadev.openplayer.presentation.preview.PreviewFixtures
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DuplicateSongsUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DuplicateSongsViewModel
import org.koin.compose.viewmodel.koinViewModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlayerViewModel
import io.github.raghavsatyadev.openplayer.resources.*
import io.github.raghavsatyadev.openplayer.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DuplicateSongsScreen(
    navController: AppNavigator,
    playerViewModel: PlayerViewModel,
    viewModel: DuplicateSongsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val duplicatesQueueName = stringResource(Res.string.duplicates_title)

    DuplicateSongsScreenContent(
        uiState = uiState,
        onBackClick = { navController.navigateUp() },
        onSongClick = { group, song ->
            playerViewModel.playSongs(group.songs, song, queueName = duplicatesQueueName)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun DuplicateSongsScreenContent(
    uiState: io.github.raghavsatyadev.openplayer.presentation.viewmodel.DuplicateSongsUiState,
    onBackClick: () -> Unit,
    onSongClick: (DuplicateFinder.DuplicateGroup, Song) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.duplicates_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(vectorResource(Res.drawable.rounded_arrow_back_24), stringResource(Res.string.auth_cd_back))
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator()
                }
            }

            uiState.groups.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(Res.string.duplicates_none),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                val layoutDirection = LocalLayoutDirection.current
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = padding.calculateStartPadding(layoutDirection),
                        top = padding.calculateTopPadding(),
                        end = padding.calculateEndPadding(layoutDirection),
                        bottom = padding.calculateBottomPadding() +
                            MiniPlayerHeight + MiniPlayerBottomSpacer + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        val groupsLabel = org.jetbrains.compose.resources.pluralStringResource(
                            Res.plurals.duplicates_group_count,
                            uiState.groups.size,
                            uiState.groups.size,
                        )
                        val tracksLabel = org.jetbrains.compose.resources.pluralStringResource(
                            Res.plurals.stats_tracks_count,
                            uiState.totalDuplicates,
                            uiState.totalDuplicates,
                        )
                        Text(
                            text = stringResource(
                                Res.string.duplicates_summary_pair,
                                groupsLabel,
                                tracksLabel,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(uiState.groups, key = { it.title + "|" + it.artist + "|" + it.songs.first().id }) { group ->
                        DuplicateGroupCard(
                            group = group,
                            onSongClick = { song -> onSongClick(group, song) }
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun DuplicateSongsScreenLightPreview() {
    OpenPlayerPreview(darkTheme = false) {
        DuplicateSongsScreenContent(
            uiState = PreviewFixtures.sampleDuplicateSongsState,
            onBackClick = {},
            onSongClick = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun DuplicateSongsScreenEmptyDarkPreview() {
    OpenPlayerPreview(darkTheme = true) {
        DuplicateSongsScreenContent(
            uiState = DuplicateSongsUiState(isLoading = false, groups = emptyList()),
            onBackClick = {},
            onSongClick = { _, _ -> },
        )
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateFinder.DuplicateGroup,
    onSongClick: (Song) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            text = stringResource(Res.string.duplicates_group_title_format, group.title, group.artist),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = stringResource(Res.string.duplicates_group_count, group.songs.size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        group.songs.forEach { song ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSongClick(song) }
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = song.album.ifBlank { song.title },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.path,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
