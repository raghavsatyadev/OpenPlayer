package io.github.raghavsatyadev.openplayer.presentation.components.player

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.presentation.components.ConnectedToggleButtonRow
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.stringResource
import io.github.raghavsatyadev.openplayer.resources.video_mode_song
import io.github.raghavsatyadev.openplayer.resources.video_mode_video
import kotlinx.collections.immutable.persistentListOf

/**
 * Song/Video switch for an item that is itself a music video. "Song" shows the album art and
 * "Video" the picture; the sound comes from the music player either way, so it never stops.
 */
@Composable
internal fun VideoModeToggle(
    showArt: Boolean,
    onShowArtChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val song = stringResource(Res.string.video_mode_song)
    val video = stringResource(Res.string.video_mode_video)
    val labels = remember(song, video) { persistentListOf(song, video) }
    ConnectedToggleButtonRow(
        labels = labels,
        selectedIndex = if (showArt) SONG_INDEX else VIDEO_INDEX,
        onSelect = { index -> onShowArtChange(index == SONG_INDEX) },
        modifier = modifier.width(TOGGLE_WIDTH),
    )
}

private const val SONG_INDEX = 0
private const val VIDEO_INDEX = 1
private val TOGGLE_WIDTH = 216.dp
