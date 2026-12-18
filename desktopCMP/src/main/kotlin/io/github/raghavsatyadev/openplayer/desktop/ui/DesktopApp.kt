package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.model.SortOption
import io.github.raghavsatyadev.openplayer.desktop.library.DesktopSettings
import io.github.raghavsatyadev.openplayer.desktop.player.PlayerUiState
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import java.io.File
import kotlinx.coroutines.launch

/** Stateful shell: wires [DesktopAppState] and the player into [DesktopAppContent]. */
@Composable
internal fun DesktopApp(
  settings: DesktopSettings,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  pickFolder: suspend () -> File?,
  appState: DesktopAppState = rememberDesktopAppState(settings),
) {
  val player by appState.player.state.collectAsState()
  val scope = rememberCoroutineScope()
  val addFolder = {
    scope.launch { pickFolder()?.let(appState::addFolder) }
    Unit
  }
  var showGuide by remember { mutableStateOf(!settings.setupGuideDone) }
  if (showGuide) {
    DesktopSetupGuide(
      appState = appState,
      isDarkTheme = isDarkTheme,
      onThemeToggle = onThemeToggle,
      onAddFolder = addFolder,
      onFinish = {
        settings.setupGuideDone = true
        showGuide = false
      },
    )
    return
  }
  DesktopAppContent(
    model =
      DesktopUiModel(
        section = appState.section,
        music = appState.music,
        videos = appState.videos,
        libraryFolders = appState.folders,
        mediaFolders = appState.mediaFolders,
        selectedFolder = appState.selectedFolder,
        query = appState.query,
        sort = appState.sort,
        scanning = appState.scanning,
        queueOpen = appState.queueOpen,
        isDarkTheme = isDarkTheme,
        player = player,
      ),
    events =
      DesktopEvents(
        onSectionChange = { appState.section = it },
        onThemeToggle = onThemeToggle,
        onQueryChange = { appState.query = it },
        onSortChange = appState::changeSort,
        onPlay = appState::play,
        onAddFolder = addFolder,
        onRemoveFolder = appState::removeFolder,
        onRescan = appState::rescan,
        onSelectFolder = { appState.selectedFolder = it },
        onOpenGuide = { showGuide = true },
        onPlayQueueIndex = appState.player::playQueueIndex,
        onRemoveFromQueue = appState.player::removeFromQueue,
        onClearQueue = appState.player::clearQueue,
        onDismissMessage = appState.player::dismissMessage,
        player =
          PlayerActions(
            onTogglePlay = appState.player::togglePlay,
            onNext = appState.player::next,
            onPrevious = appState.player::previous,
            onSeek = appState.player::seekTo,
            onVolume = appState::setVolume,
            onVolumeFinished = appState::saveVolume,
            onShuffle = appState.player::toggleShuffle,
            onRepeat = appState.player::cycleRepeat,
            onToggleQueue = { appState.queueOpen = !appState.queueOpen },
          ),
      ),
  )
}

/** Everything the window draws, as plain values. */
internal data class DesktopUiModel(
  val section: DesktopSection,
  val music: List<Song>,
  val videos: List<Song>,
  val libraryFolders: List<String>,
  val mediaFolders: List<MediaFolder>,
  val selectedFolder: String?,
  val query: String,
  val sort: SortOption,
  val scanning: Boolean,
  val queueOpen: Boolean,
  val isDarkTheme: Boolean,
  val player: PlayerUiState,
)

internal class DesktopEvents(
  val onSectionChange: (DesktopSection) -> Unit = {},
  val onThemeToggle: (Boolean) -> Unit = {},
  val onQueryChange: (String) -> Unit = {},
  val onSortChange: (SortOption) -> Unit = {},
  val onPlay: (List<Song>, Int) -> Unit = { _, _ -> },
  val onAddFolder: () -> Unit = {},
  val onRemoveFolder: (String) -> Unit = {},
  val onRescan: () -> Unit = {},
  val onSelectFolder: (String) -> Unit = {},
  val onOpenGuide: () -> Unit = {},
  val onPlayQueueIndex: (Int) -> Unit = {},
  val onRemoveFromQueue: (Int) -> Unit = {},
  val onClearQueue: () -> Unit = {},
  val onDismissMessage: () -> Unit = {},
  val player: PlayerActions = PlayerActions(),
)

/**
 * Stateless window layout: navigation on the left, the section in the middle, the queue as a side
 * panel on wide windows, and the now-playing bar along the bottom.
 */
@Composable
internal fun DesktopAppContent(model: DesktopUiModel, events: DesktopEvents, modifier: Modifier = Modifier) {
  Surface(color = MaterialTheme.colorScheme.background, modifier = modifier.fillMaxSize()) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
      val wide = maxWidth >= 1000.dp
      Column(Modifier.fillMaxSize()) {
        Row(Modifier.weight(1f)) {
          AppNavigation(
            section = model.section,
            expanded = wide,
            isDarkTheme = model.isDarkTheme,
            onSectionChange = events.onSectionChange,
            onThemeToggle = events.onThemeToggle,
          )
          Column(Modifier.weight(1f).fillMaxHeight()) {
            Crossfade(model.section, modifier = Modifier.weight(1f), label = "section") { section ->
              SectionContent(section, model, events)
            }
            model.player.message?.let { message ->
              Snackbar(
                modifier = Modifier.padding(16.dp),
                action = { TextButton(onClick = events.onDismissMessage) { Text("Dismiss") } },
              ) {
                Text(message)
              }
            }
          }
          AnimatedVisibility(
            visible = wide && model.queueOpen && model.section != DesktopSection.Queue,
            enter = expandHorizontally(),
            exit = shrinkHorizontally(),
          ) {
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(topStart = 20.dp),
              modifier = Modifier.width(360.dp).fillMaxHeight(),
            ) {
              QueuePanel(
                queue = model.player.queue,
                currentIndex = model.player.index,
                onPlayIndex = events.onPlayQueueIndex,
                onRemove = events.onRemoveFromQueue,
                onClear = events.onClearQueue,
              )
            }
          }
        }
        val queueActions =
          if (wide) events.player
          else
            // Narrow windows have no room for a side panel: the queue button opens the Queue section.
            events.player.copy(onToggleQueue = {
              events.onSectionChange(
                if (model.section == DesktopSection.Queue) DesktopSection.Music else DesktopSection.Queue
              )
            })
        NowPlayingBar(
          state = model.player,
          queueOpen = if (wide) model.queueOpen else model.section == DesktopSection.Queue,
          actions = queueActions,
        )
      }
    }
  }
}

@Composable
private fun SectionContent(section: DesktopSection, model: DesktopUiModel, events: DesktopEvents) {
  val currentPath = model.player.current?.path
  when (section) {
    DesktopSection.Music, DesktopSection.Videos -> {
      val isMusic = section == DesktopSection.Music
      val items = if (isMusic) model.music else model.videos
      LibraryScreen(
        title = section.label,
        songs = items,
        query = model.query,
        sort = model.sort,
        scanning = model.scanning,
        hasFolders = model.libraryFolders.isNotEmpty(),
        currentPath = currentPath,
        onQueryChange = events.onQueryChange,
        onSortChange = events.onSortChange,
        onPlay = events.onPlay,
        onAddFolder = events.onAddFolder,
        subtitle = if (isMusic) "${items.size} tracks" else "${items.size} videos  ·  open in your video player",
      )
    }
    DesktopSection.Folders ->
      FoldersScreen(
        libraryFolders = model.libraryFolders,
        mediaFolders = model.mediaFolders,
        selectedFolder = model.selectedFolder,
        currentPath = currentPath,
        onAddFolder = events.onAddFolder,
        onRemoveFolder = events.onRemoveFolder,
        onRescan = events.onRescan,
        onSelectFolder = events.onSelectFolder,
        onOpenGuide = events.onOpenGuide,
        onPlay = events.onPlay,
      )
    DesktopSection.Queue ->
      QueuePanel(
        queue = model.player.queue,
        currentIndex = model.player.index,
        onPlayIndex = events.onPlayQueueIndex,
        onRemove = events.onRemoveFromQueue,
        onClear = events.onClearQueue,
      )
  }
}

private fun PlayerActions.copy(onToggleQueue: () -> Unit) =
  PlayerActions(onTogglePlay, onNext, onPrevious, onSeek, onVolume, onVolumeFinished, onShuffle, onRepeat, onToggleQueue)

private fun previewModel(dark: Boolean, section: DesktopSection = DesktopSection.Music) =
  DesktopUiModel(
    section = section,
    music = PreviewFixtures.songs,
    videos = PreviewFixtures.videos,
    libraryFolders = PreviewFixtures.folders,
    mediaFolders = groupByFolder(PreviewFixtures.songs),
    selectedFolder = null,
    query = "",
    sort = SortOption.SongTitleAZ,
    scanning = false,
    queueOpen = true,
    isDarkTheme = dark,
    player = PlayerUiState(queue = PreviewFixtures.songs, index = 1, isPlaying = true, positionMs = 42_000L),
  )

@Preview
@Composable
private fun DesktopAppLightPreview() {
  OpenPlayerTheme(darkTheme = false) { DesktopAppContent(previewModel(dark = false), DesktopEvents()) }
}

@Preview
@Composable
private fun DesktopAppDarkFoldersPreview() {
  OpenPlayerTheme(darkTheme = true) {
    DesktopAppContent(previewModel(dark = true, section = DesktopSection.Folders), DesktopEvents())
  }
}
