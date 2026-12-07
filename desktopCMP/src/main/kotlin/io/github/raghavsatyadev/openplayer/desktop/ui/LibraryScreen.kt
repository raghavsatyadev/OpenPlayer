package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.model.SortOption
import io.github.raghavsatyadev.openplayer.desktop.library.LIBRARY_SORTS
import io.github.raghavsatyadev.openplayer.desktop.library.isVideo
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_close_24
import io.github.raghavsatyadev.openplayer.resources.rounded_create_new_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_graphic_eq_24
import io.github.raghavsatyadev.openplayer.resources.rounded_search_24
import io.github.raghavsatyadev.openplayer.resources.rounded_sort_24
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.openplayer.utils.formatDuration
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/**
 * A searchable, sortable list of tracks or videos. Stateless: the caller owns the query, sort and
 * list; [onPlay] gets the visible list and the clicked row's index in it.
 */
@Composable
internal fun LibraryScreen(
  title: String,
  songs: List<Song>,
  query: String,
  sort: SortOption,
  scanning: Boolean,
  hasFolders: Boolean,
  currentPath: String?,
  onQueryChange: (String) -> Unit,
  onSortChange: (SortOption) -> Unit,
  onPlay: (List<Song>, Int) -> Unit,
  onAddFolder: () -> Unit,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
) {
  Column(modifier.fillMaxSize().padding(horizontal = 24.dp)) {
    LibraryHeader(title, subtitle ?: "${songs.size} items", query, sort, onQueryChange, onSortChange)
    if (scanning) LinearProgressIndicator(Modifier.fillMaxWidth().padding(bottom = 8.dp))
    when {
      !hasFolders -> EmptyLibrary("Add a folder to start your library.", onAddFolder)
      songs.isEmpty() && query.isNotBlank() -> EmptyLibrary("Nothing matches \"$query\".", null)
      songs.isEmpty() && !scanning -> EmptyLibrary("No media found in your folders yet.", onAddFolder)
      else -> TrackList(songs, currentPath, onPlay, Modifier.weight(1f))
    }
  }
}

@Composable
private fun LibraryHeader(
  title: String,
  subtitle: String,
  query: String,
  sort: SortOption,
  onQueryChange: (String) -> Unit,
  onSortChange: (SortOption) -> Unit,
) {
  Row(
    Modifier.fillMaxWidth().padding(vertical = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
      Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    OutlinedTextField(
      value = query,
      onValueChange = onQueryChange,
      singleLine = true,
      placeholder = { Text("Search title, artist, album") },
      leadingIcon = { Icon(vectorResource(Res.drawable.rounded_search_24), contentDescription = null) },
      trailingIcon = {
        if (query.isNotEmpty()) {
          Icon(
            vectorResource(Res.drawable.rounded_close_24),
            contentDescription = "Clear search",
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onQueryChange("") }.padding(4.dp),
          )
        }
      },
      shape = RoundedCornerShape(50),
      modifier = Modifier.width(320.dp),
    )
    SortMenu(sort, onSortChange)
  }
}

@Composable
private fun SortMenu(sort: SortOption, onSortChange: (SortOption) -> Unit) {
  var open by remember { mutableStateOf(false) }
  Box {
    TextButton(onClick = { open = true }) {
      Icon(vectorResource(Res.drawable.rounded_sort_24), contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(8.dp))
      Text(stringResource(sort.methodLabelRes) + directionSuffix(sort))
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      LIBRARY_SORTS.forEach { option ->
        DropdownMenuItem(
          text = { Text(stringResource(option.methodLabelRes) + directionSuffix(option)) },
          onClick = {
            open = false
            onSortChange(option)
          },
        )
      }
    }
  }
}

private fun directionSuffix(option: SortOption): String =
  when (option) {
    SortOption.SongTitleAZ -> " (A-Z)"
    SortOption.SongTitleZA -> " (Z-A)"
    else -> ""
  }

@Composable
internal fun TrackList(
  songs: List<Song>,
  currentPath: String?,
  onPlay: (List<Song>, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  LazyColumn(modifier.fillMaxWidth(), state = listState) {
    itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
      TrackRow(song, isCurrent = song.path == currentPath, onClick = { onPlay(songs, index) })
    }
  }
}

@Composable
internal fun TrackRow(
  song: Song,
  isCurrent: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  trailing: @Composable (() -> Unit)? = null,
) {
  val colors = MaterialTheme.colorScheme
  Row(
    modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(if (isCurrent) colors.secondaryContainer.copy(alpha = 0.6f) else colors.surface.copy(alpha = 0f))
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Artwork(song.path, size = 44.dp, isVideo = song.isVideo)
    Column(Modifier.weight(1.4f)) {
      Text(
        song.title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
        color = if (isCurrent) colors.primary else colors.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        song.displayArtist.ifBlank { "Unknown artist" },
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Text(
      song.album,
      style = MaterialTheme.typography.bodyMedium,
      color = colors.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f),
    )
    if (isCurrent) {
      Icon(
        vectorResource(Res.drawable.rounded_graphic_eq_24),
        contentDescription = "Now playing",
        tint = colors.primary,
        modifier = Modifier.size(18.dp),
      )
    }
    Text(
      if (song.duration > 0) formatDuration(song.duration) else "--:--",
      style = MaterialTheme.typography.labelMedium,
      color = colors.onSurfaceVariant,
    )
    trailing?.invoke()
  }
}

@Composable
private fun EmptyLibrary(message: String, onAddFolder: (() -> Unit)?) {
  Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
      Text(message, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      if (onAddFolder != null) {
        Button(onClick = onAddFolder) {
          Icon(vectorResource(Res.drawable.rounded_create_new_folder_24), contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Add folder")
        }
      }
    }
  }
}

@Composable
private fun LibraryPreview(dark: Boolean, songs: List<Song>, hasFolders: Boolean = true) {
  OpenPlayerTheme(darkTheme = dark) {
    Surface {
      LibraryScreen(
        title = "Music",
        songs = songs,
        query = "",
        sort = SortOption.SongTitleAZ,
        scanning = false,
        hasFolders = hasFolders,
        currentPath = songs.getOrNull(1)?.path,
        onQueryChange = {},
        onSortChange = {},
        onPlay = { _, _ -> },
        onAddFolder = {},
      )
    }
  }
}

@Preview
@Composable
private fun LibraryScreenLightPreview() = LibraryPreview(dark = false, songs = PreviewFixtures.songs)

@Preview
@Composable
private fun LibraryScreenDarkPreview() = LibraryPreview(dark = true, songs = PreviewFixtures.songs)

@Preview
@Composable
private fun LibraryScreenEmptyPreview() = LibraryPreview(dark = false, songs = emptyList(), hasFolders = false)
