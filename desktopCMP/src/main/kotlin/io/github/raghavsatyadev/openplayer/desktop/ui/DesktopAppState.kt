package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.model.SortOption
import io.github.raghavsatyadev.openplayer.desktop.library.DesktopSettings
import io.github.raghavsatyadev.openplayer.desktop.library.LibraryScanner
import io.github.raghavsatyadev.openplayer.desktop.library.filterAndSort
import io.github.raghavsatyadev.openplayer.desktop.library.isVideo
import io.github.raghavsatyadev.openplayer.desktop.player.PlayerController
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Everything the desktop window shows besides the theme: library folders and their media, search,
 * sort, the selected section and the player. Lives as long as the window.
 */
@Stable
internal class DesktopAppState(
  private val settings: DesktopSettings,
  private val scope: CoroutineScope,
) {
  private val scanner = LibraryScanner()
  val player = PlayerController(scope, settings.volume)
  private var scanJob: Job? = null

  var section by mutableStateOf(DesktopSection.Music)
  var folders by mutableStateOf(settings.folders)
    private set
  var media by mutableStateOf<List<Song>>(emptyList())
    private set
  var scanning by mutableStateOf(false)
    private set
  var query by mutableStateOf("")
  var sort by mutableStateOf(settings.sort)
    private set
  var selectedFolder by mutableStateOf<String?>(null)
  var queueOpen by mutableStateOf(false)

  val music: List<Song> by derivedStateOf { filterAndSort(media.filterNot { it.isVideo }, query, sort) }
  val videos: List<Song> by derivedStateOf { filterAndSort(media.filter { it.isVideo }, query, sort) }
  val mediaFolders: List<MediaFolder> by derivedStateOf { groupByFolder(media) }

  init {
    rescan()
  }

  fun changeSort(option: SortOption) {
    sort = option
    settings.sort = option
  }

  fun addFolder(folder: File) {
    val path = folder.absolutePath
    if (path in folders) return
    folders = folders + path
    settings.folders = folders
    rescan()
  }

  fun removeFolder(path: String) {
    folders = folders - path
    settings.folders = folders
    // Match the folder itself or its children only: "Rock" must not clear "Rock Live".
    val selected = selectedFolder
    if (selected != null && (selected == path || selected.startsWith(path.trimEnd('/', '\\') + File.separator))) {
      selectedFolder = null
    }
    rescan()
  }

  fun rescan() {
    scanJob?.cancel()
    scanJob =
      scope.launch {
        scanning = true
        try {
          scanner.scan(folders).collect { media = it }
        } finally {
          scanning = false
        }
      }
  }

  fun setVolume(volume: Float) = player.setVolume(volume)

  /** Saves the volume once the slider is let go, not on every drag step. */
  fun saveVolume() {
    settings.volume = player.state.value.volume
  }

  /** Plays audio in-app; videos (and audio formats JavaSound can't decode) open in the system player. */
  fun play(list: List<Song>, index: Int) {
    val song = list.getOrNull(index) ?: return
    if (song.isVideo) player.openExternally(song) else player.playList(list, index)
  }

  fun dispose() {
    saveVolume()
    scanJob?.cancel()
    player.release()
  }
}

@Composable
internal fun rememberDesktopAppState(settings: DesktopSettings): DesktopAppState {
  val scope = rememberCoroutineScope()
  val state = remember(settings) { DesktopAppState(settings, scope) }
  DisposableEffect(state) { onDispose { state.dispose() } }
  return state
}
