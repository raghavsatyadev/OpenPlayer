package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFeature
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowLabels
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupItem
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.openplayer.presentation.onboarding.LibraryScanState
import io.github.raghavsatyadev.openplayer.presentation.onboarding.libraryScanStep
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_create_new_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_library_music_24
import io.github.raghavsatyadev.openplayer.resources.rounded_movie_24
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import java.io.File
import org.jetbrains.compose.resources.vectorResource

/** Setup guide for the computer: what the app does, which folders to read, and the first scan. */
@Composable
internal fun DesktopSetupGuide(
  appState: DesktopAppState,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  onAddFolder: () -> Unit,
  onFinish: () -> Unit,
) {
  // Track whether any scan has run or completed (including auto-scans started when a folder was added).
  var scanSeen by remember { mutableStateOf(appState.scanning || appState.media.isNotEmpty()) }
  LaunchedEffect(appState.scanning, appState.media.size) {
    if (appState.scanning || appState.media.isNotEmpty()) scanSeen = true
  }
  DesktopSetupGuideContent(
    folders = appState.folders,
    scan =
      LibraryScanState(
        phase =
          when {
            appState.scanning -> LibraryScanState.Phase.Running
            scanSeen -> LibraryScanState.Phase.Done
            else -> LibraryScanState.Phase.Idle
          },
        songCount = appState.media.size,
      ),
    isDarkTheme = isDarkTheme,
    onThemeToggle = onThemeToggle,
    onAddFolder = onAddFolder,
    onRemoveFolder = appState::removeFolder,
    onStartScan = {
      scanSeen = true
      appState.rescan()
    },
    onRetryScan = appState::rescan,
    onFinish = onFinish,
  )
}

@Composable
internal fun DesktopSetupGuideContent(
  folders: List<String>,
  scan: LibraryScanState,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  onAddFolder: () -> Unit,
  onRemoveFolder: (String) -> Unit,
  onStartScan: () -> Unit,
  onRetryScan: () -> Unit,
  onFinish: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val steps = buildList {
    add(featuresStep())
    add(foldersStep(folders, onAddFolder, onRemoveFolder))
    if (folders.isNotEmpty()) {
      add(
        libraryScanStep(
          scan = scan,
          emptyMessage = "No music in those folders yet. You can add another one under Folders.",
          onStart = onStartScan,
          onRetry = onRetryScan,
        )
      )
    }
    add(readyStep(folders.size, scan))
  }
  val state = rememberOnboardingFlowState(onComplete = { onFinish() }) { steps }
  Surface(modifier.fillMaxSize()) {
    OnboardingFlowScaffold(
      state = state,
      modifier = Modifier.fillMaxSize(),
      labels = OnboardingFlowLabels(done = "Open my library"),
      onSkip = onFinish,
      topBarTrailing = { ThemeToggle(isDarkTheme, onThemeToggle) },
    )
  }
}

@Composable
private fun featuresStep() =
  OnboardingStep.WalkthroughStep(
    id = "features",
    title = "Play the music on this computer",
    subtitle = "Pick your music folders and you are ready.",
    features =
      listOf(
        OnboardingFeature(
          title = "One library from many folders",
          description = "Search and sort everything together, or browse folder by folder.",
          icon = vectorResource(Res.drawable.rounded_library_music_24),
        ),
        OnboardingFeature(
          title = "Your files stay where they are",
          description = "OpenPlayer reads the folders. It doesn't move, copy or upload anything.",
          icon = vectorResource(Res.drawable.rounded_folder_24),
        ),
        OnboardingFeature(
          title = "Videos too",
          description = "They are listed next to your music and open in your video player.",
          icon = vectorResource(Res.drawable.rounded_movie_24),
        ),
      ),
  )

@Composable
private fun foldersStep(folders: List<String>, onAdd: () -> Unit, onRemove: (String) -> Unit) =
  OnboardingStep.SetupStep(
    id = "folders",
    title = "Where is your music?",
    subtitle = "Add as many folders as you like. Folders inside them are included.",
    items =
      folders.map { path ->
        OnboardingSetupItem(
          id = path,
          title = File(path).name.ifBlank { path },
          subtitle = path,
          actionLabel = "Remove",
          status = OnboardingSetupStatus.Completed,
          icon = vectorResource(Res.drawable.rounded_folder_24),
          onAction = { onRemove(path) },
        )
      } +
        OnboardingSetupItem(
          id = "add",
          title = if (folders.isEmpty()) "Add a folder" else "Add another folder",
          subtitle = if (folders.isEmpty()) "For example your Music folder." else "From any drive.",
          actionLabel = "Browse",
          status = OnboardingSetupStatus.Pending,
          icon = vectorResource(Res.drawable.rounded_create_new_folder_24),
          onAction = onAdd,
        ),
  )

@Composable
private fun readyStep(folderCount: Int, scan: LibraryScanState) =
  OnboardingStep.ReadyStep(
    id = "ready",
    title =
      when {
        folderCount == 0 -> "No folders yet"
        scan.songCount > 0 -> "Ready to play"
        scan.phase == LibraryScanState.Phase.Running -> "Still looking for music"
        else -> "No music found yet"
      },
    subtitle =
      if (folderCount == 0) "Your library is empty until you add one. You can do that under Folders."
      else "Add or remove folders any time under Folders. This guide is there too.",
    summaryItems =
      listOf(
        OnboardingSummaryHighlight(
          label = "Folders",
          value = if (folderCount == 0) "None" else "$folderCount",
          icon = vectorResource(Res.drawable.rounded_folder_24),
        ),
        OnboardingSummaryHighlight(
          label = "Songs and videos",
          value =
            if (scan.phase == LibraryScanState.Phase.Running) "${scan.songCount} so far"
            else "${scan.songCount}",
          icon = vectorResource(Res.drawable.rounded_library_music_24),
        ),
      ),
  )

@Composable
private fun GuidePreview(dark: Boolean, folders: List<String>) {
  OpenPlayerTheme(darkTheme = dark) {
    DesktopSetupGuideContent(
      folders = folders,
      scan = LibraryScanState(LibraryScanState.Phase.Done, songCount = 248),
      isDarkTheme = dark,
      onThemeToggle = {},
      onAddFolder = {},
      onRemoveFolder = {},
      onStartScan = {},
      onRetryScan = {},
      onFinish = {},
    )
  }
}

@Preview
@Composable
private fun DesktopSetupGuideLightPreview() = GuidePreview(dark = false, folders = emptyList())

@Preview
@Composable
private fun DesktopSetupGuideDarkPreview() = GuidePreview(dark = true, folders = PreviewFixtures.folders)
