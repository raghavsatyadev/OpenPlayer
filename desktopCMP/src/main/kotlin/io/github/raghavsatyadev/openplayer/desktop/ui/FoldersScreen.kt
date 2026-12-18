package io.github.raghavsatyadev.openplayer.desktop.ui

import io.github.raghavsatyadev.appkit.components.IconTooltip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsSettingsSection
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_create_new_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_delete_24
import io.github.raghavsatyadev.openplayer.resources.rounded_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_folder_open_24
import io.github.raghavsatyadev.openplayer.resources.rounded_refresh_24
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import java.io.File
import org.jetbrains.compose.resources.vectorResource

/** One folder that holds media, with the tracks directly inside it. */
internal data class MediaFolder(val path: String, val songs: List<Song>) {
  val name: String get() = File(path).name.ifBlank { path }
}

internal fun groupByFolder(songs: List<Song>): List<MediaFolder> =
  songs
    .groupBy { File(it.path).parent.orEmpty() }
    .map { (path, items) -> MediaFolder(path, items.sortedBy { it.title.lowercase() }) }
    .sortedBy { it.name.lowercase() }

/**
 * Library folders (add, remove, rescan) on the left; every folder that holds media in the middle;
 * the selected folder's files on the right.
 */
@Composable
internal fun FoldersScreen(
  libraryFolders: List<String>,
  mediaFolders: List<MediaFolder>,
  selectedFolder: String?,
  currentPath: String?,
  onAddFolder: () -> Unit,
  onRemoveFolder: (String) -> Unit,
  onRescan: () -> Unit,
  onSelectFolder: (String) -> Unit,
  onOpenGuide: () -> Unit,
  onPlay: (List<Song>, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
    Column(Modifier.width(300.dp).fillMaxHeight()) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          "Library folders",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.weight(1f),
        )
        IconTooltip("Rescan") {
          IconButton(onClick = onRescan) { Icon(vectorResource(Res.drawable.rounded_refresh_24), "Rescan") }
        }
      }
      Spacer(Modifier.size(8.dp))
      libraryFolders.forEach { path ->
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(vectorResource(Res.drawable.rounded_folder_24), null, tint = MaterialTheme.colorScheme.primary)
          Text(
            path,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
          )
          IconTooltip("Remove from library") {
            IconButton(onClick = { onRemoveFolder(path) }) {
              Icon(vectorResource(Res.drawable.rounded_delete_24), "Remove $path")
            }
          }
        }
      }
      Spacer(Modifier.size(12.dp))
      FilledTonalButton(onClick = onAddFolder) {
        Icon(vectorResource(Res.drawable.rounded_create_new_folder_24), null)
        Spacer(Modifier.width(8.dp))
        Text("Add folder")
      }
      HorizontalDivider(Modifier.padding(vertical = 16.dp))
      Text("Folders with media", style = MaterialTheme.typography.titleSmall)
      LazyColumn(Modifier.weight(1f).padding(top = 8.dp)) {
        items(mediaFolders, key = { it.path }) { folder ->
          FolderRow(folder, selected = folder.path == selectedFolder, onClick = { onSelectFolder(folder.path) })
        }
      }
      // The desktop app has no settings screen; library management is the closest place.
      TextButton(onClick = onOpenGuide, modifier = Modifier.padding(top = 12.dp)) { Text("Open setup guide") }
      DiagnosticsSettingsSection(Modifier.padding(top = 12.dp))
    }
    val selected = mediaFolders.firstOrNull { it.path == selectedFolder }
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      modifier = Modifier.weight(1f).fillMaxHeight(),
    ) {
      if (selected == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          Text("Pick a folder to see its files.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      } else {
        Column(Modifier.padding(16.dp)) {
          Text(selected.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
          Text(
            "${selected.songs.size} files  ·  ${selected.path}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(Modifier.size(12.dp))
          TrackList(selected.songs, currentPath, onPlay, Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun FolderRow(folder: MediaFolder, selected: Boolean, onClick: () -> Unit) {
  val colors = MaterialTheme.colorScheme
  Row(
    Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(if (selected) colors.secondaryContainer else colors.surface.copy(alpha = 0f))
      .clickable(onClick = onClick)
      .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      vectorResource(if (selected) Res.drawable.rounded_folder_open_24 else Res.drawable.rounded_folder_24),
      null,
      tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
    )
    Text(
      folder.name,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
    )
    Text("${folder.songs.size}", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
  }
}

@Composable
private fun FoldersPreview(dark: Boolean) {
  val media = groupByFolder(PreviewFixtures.songs)
  OpenPlayerTheme(darkTheme = dark) {
    Surface {
      FoldersScreen(
        libraryFolders = PreviewFixtures.folders,
        mediaFolders = media,
        selectedFolder = media.first().path,
        currentPath = null,
        onAddFolder = {},
        onRemoveFolder = {},
        onRescan = {},
        onSelectFolder = {},
        onOpenGuide = {},
        onPlay = { _, _ -> },
      )
    }
  }
}

@Preview
@Composable
private fun FoldersScreenLightPreview() = FoldersPreview(dark = false)

@Preview
@Composable
private fun FoldersScreenDarkPreview() = FoldersPreview(dark = true)
