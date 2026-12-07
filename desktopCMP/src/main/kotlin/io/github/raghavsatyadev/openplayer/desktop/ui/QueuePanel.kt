package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.presentation.components.IconTooltip
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_close_24
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.openplayer.utils.formatDuration
import org.jetbrains.compose.resources.vectorResource

/** The play queue: jump to a track, drop one, or clear it all. */
@Composable
internal fun QueuePanel(
  queue: List<Song>,
  currentIndex: Int,
  onPlayIndex: (Int) -> Unit,
  onRemove: (Int) -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
      Column(Modifier.weight(1f)) {
        Text("Up next", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Text(
          "${queue.size} tracks  ·  ${formatDuration(queue.sumOf { it.duration })}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (queue.isNotEmpty()) TextButton(onClick = onClear) { Text("Clear") }
    }
    if (queue.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Play something to fill the queue.", color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      return@Column
    }
    LazyColumn(Modifier.weight(1f)) {
      itemsIndexed(queue, key = { i, song -> "$i:${song.id}" }) { index, song ->
        TrackRow(
          song = song,
          isCurrent = index == currentIndex,
          onClick = { onPlayIndex(index) },
          trailing = {
            IconTooltip("Remove from queue") {
              IconButton(onClick = { onRemove(index) }) {
                Icon(vectorResource(Res.drawable.rounded_close_24), "Remove ${song.title}")
              }
            }
          },
        )
      }
    }
  }
}

@Preview
@Composable
private fun QueuePanelLightPreview() {
  OpenPlayerTheme(darkTheme = false) {
    Surface { QueuePanel(PreviewFixtures.songs, currentIndex = 2, onPlayIndex = {}, onRemove = {}, onClear = {}) }
  }
}

@Preview
@Composable
private fun QueuePanelDarkEmptyPreview() {
  OpenPlayerTheme(darkTheme = true) {
    Surface { QueuePanel(emptyList(), currentIndex = -1, onPlayIndex = {}, onRemove = {}, onClear = {}) }
  }
}
