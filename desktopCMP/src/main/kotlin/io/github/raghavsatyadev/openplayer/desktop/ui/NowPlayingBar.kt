package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.desktop.player.PlayerUiState
import io.github.raghavsatyadev.openplayer.desktop.player.RepeatMode
import io.github.raghavsatyadev.openplayer.presentation.components.IconTooltip
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_pause_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_play_arrow_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_queue_music_24
import io.github.raghavsatyadev.openplayer.resources.rounded_repeat_24
import io.github.raghavsatyadev.openplayer.resources.rounded_repeat_one_24
import io.github.raghavsatyadev.openplayer.resources.rounded_shuffle_24
import io.github.raghavsatyadev.openplayer.resources.rounded_skip_next_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_skip_previous_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_volume_down_24
import io.github.raghavsatyadev.openplayer.resources.rounded_volume_up_filled_mirrored_24
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.openplayer.utils.formatDuration
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource

/** Callbacks of the now-playing bar, grouped so the bar's signature stays readable. */
internal class PlayerActions(
  val onTogglePlay: () -> Unit = {},
  val onNext: () -> Unit = {},
  val onPrevious: () -> Unit = {},
  val onSeek: (Long) -> Unit = {},
  val onVolume: (Float) -> Unit = {},
  /** The volume slider was released: a good moment to save it. */
  val onVolumeFinished: () -> Unit = {},
  val onShuffle: () -> Unit = {},
  val onRepeat: () -> Unit = {},
  val onToggleQueue: () -> Unit = {},
)

/** The bottom bar: current track, transport controls with a seek bar, and volume. */
@Composable
internal fun NowPlayingBar(
  state: PlayerUiState,
  queueOpen: Boolean,
  actions: PlayerActions,
  modifier: Modifier = Modifier,
) {
  val song = state.current
  // Level to restore on unmute; the bar itself has no other place to keep it.
  var volumeBeforeMute by remember { mutableStateOf(0.8f) }
  Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 3.dp, modifier = modifier.fillMaxWidth()) {
    Row(
      Modifier.fillMaxWidth().height(92.dp).padding(horizontal = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        Artwork(song?.path, size = 60.dp)
        Column(Modifier.padding(start = 14.dp)) {
          Text(
            song?.title ?: "Nothing playing",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            song?.let { it.displayArtist.ifBlank { it.album } } ?: "Pick a track from your library",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      TransportControls(state, actions, Modifier.weight(1.6f))
      Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
        BarIcon(
          if (state.volume <= 0.01f) Res.drawable.rounded_volume_down_24 else Res.drawable.rounded_volume_up_filled_mirrored_24,
          "Volume",
        ) {
          if (state.volume <= 0.01f) {
            actions.onVolume(volumeBeforeMute.takeIf { it > 0.01f } ?: 0.8f)
          } else {
            volumeBeforeMute = state.volume
            actions.onVolume(0f)
          }
          actions.onVolumeFinished()
        }
        Slider(
          value = state.volume,
          onValueChange = actions.onVolume,
          onValueChangeFinished = actions.onVolumeFinished,
          modifier = Modifier.width(120.dp),
        )
        IconTooltip(if (queueOpen) "Hide queue" else "Show queue") {
          IconToggleButton(checked = queueOpen, onCheckedChange = { actions.onToggleQueue() }) {
            Icon(vectorResource(Res.drawable.rounded_queue_music_24), "Queue")
          }
        }
      }
    }
  }
}

@Composable
private fun TransportControls(state: PlayerUiState, actions: PlayerActions, modifier: Modifier) {
  val enabled = state.current != null
  Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      IconTooltip("Shuffle") {
        IconToggleButton(checked = state.shuffle, onCheckedChange = { actions.onShuffle() }) {
          Icon(vectorResource(Res.drawable.rounded_shuffle_24), "Shuffle", Modifier.size(20.dp))
        }
      }
      BarIcon(Res.drawable.rounded_skip_previous_filled_24, "Previous", enabled, actions.onPrevious)
      IconTooltip(if (state.isPlaying) "Pause" else "Play") {
        FilledIconButton(
          onClick = actions.onTogglePlay,
          enabled = enabled,
          modifier = Modifier.size(44.dp),
          colors = IconButtonDefaults.filledIconButtonColors(),
        ) {
          Icon(
            vectorResource(if (state.isPlaying) Res.drawable.rounded_pause_filled_24 else Res.drawable.rounded_play_arrow_filled_24),
            if (state.isPlaying) "Pause" else "Play",
          )
        }
      }
      BarIcon(Res.drawable.rounded_skip_next_filled_24, "Next", enabled, actions.onNext)
      val repeatLabel =
        when (state.repeat) {
          RepeatMode.Off -> "Repeat off"
          RepeatMode.All -> "Repeat all"
          RepeatMode.One -> "Repeat one"
        }
      IconTooltip(repeatLabel) {
        IconToggleButton(checked = state.repeat != RepeatMode.Off, onCheckedChange = { actions.onRepeat() }) {
          Icon(
            vectorResource(if (state.repeat == RepeatMode.One) Res.drawable.rounded_repeat_one_24 else Res.drawable.rounded_repeat_24),
            repeatLabel,
            Modifier.size(20.dp),
          )
        }
      }
    }
    SeekBar(state.positionMs, state.durationMs, enabled, actions.onSeek)
  }
}

@Composable
private fun SeekBar(positionMs: Long, durationMs: Long, enabled: Boolean, onSeek: (Long) -> Unit) {
  var dragging by remember { mutableStateOf<Float?>(null) }
  val duration = durationMs.coerceAtLeast(1L)
  val fraction = dragging ?: (positionMs.toFloat() / duration).coerceIn(0f, 1f)
  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
    TimeLabel(if (dragging != null) (fraction * duration).toLong() else positionMs)
    Slider(
      value = fraction,
      onValueChange = { dragging = it },
      onValueChangeFinished = {
        dragging?.let { onSeek((it * duration).toLong()) }
        dragging = null
      },
      enabled = enabled && durationMs > 0,
      modifier = Modifier.weight(1f).height(24.dp).padding(horizontal = 8.dp),
    )
    TimeLabel(durationMs)
  }
}

@Composable
private fun TimeLabel(ms: Long) {
  Text(
    formatDuration(ms),
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )
}

@Composable
private fun BarIcon(icon: DrawableResource, label: String, enabled: Boolean = true, onClick: () -> Unit) {
  IconTooltip(label) {
    IconButton(onClick = onClick, enabled = enabled) { Icon(vectorResource(icon), label) }
  }
}

@Preview
@Composable
private fun NowPlayingBarLightPreview() {
  OpenPlayerTheme(darkTheme = false) {
    NowPlayingBar(
      state = PlayerUiState(queue = PreviewFixtures.songs, index = 0, isPlaying = true, positionMs = 61_000L, shuffle = true),
      queueOpen = false,
      actions = PlayerActions(),
    )
  }
}

@Preview
@Composable
private fun NowPlayingBarDarkIdlePreview() {
  OpenPlayerTheme(darkTheme = true) { NowPlayingBar(PlayerUiState(), queueOpen = true, actions = PlayerActions()) }
}
