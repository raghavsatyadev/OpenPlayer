package io.github.raghavsatyadev.openplayer.desktop

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.github.raghavsatyadev.appkit.diagnostics.DesktopDiagnosticsPlatform
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsConfig
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsHost
import io.github.raghavsatyadev.openplayer.desktop.library.DesktopSettings
import io.github.raghavsatyadev.openplayer.desktop.ui.AppWindowFrame
import io.github.raghavsatyadev.openplayer.desktop.ui.DesktopApp
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.ThemeRevealHost
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitDialogParent
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.openDirectoryPicker
import java.awt.Taskbar
import java.awt.Window
import java.io.File
import javax.imageio.ImageIO

fun main() {
  // Strictly opt-in: no crash handler or log file until the user agrees.
  DiagnosticsManager.initialize(
    config =
      DiagnosticsConfig(
        appName = "OpenPlayer",
        // Set by the jpackage launcher; absent in `gradlew run`.
        appVersion = System.getProperty("jpackage.app-version") ?: "dev",
        githubRepo = "raghavsatyadev/OpenPlayer",
      ),
    // Not "OpenPlayer": %LOCALAPPDATA%\OpenPlayer is where the per-user MSI installs the app.
    platform = DesktopDiagnosticsPlatform("io.github.raghavsatyadev.openplayer"),
  )
  runApp()
}

private fun runApp() = application {
  val settings = remember { DesktopSettings() }
  Window(
    onCloseRequest = ::exitApplication,
    title = "OpenPlayer",
    state = rememberWindowState(size = DpSize(1280.dp, 800.dp)),
  ) {
    // Set through AWT inside the window: Compose painters aren't ready in `application {}`.
    LaunchedEffect(Unit) {
      StartupLog.firstContentComposed()
      window.minimumSize = java.awt.Dimension(760, 520)
      val logo =
        Thread.currentThread().contextClassLoader.getResource("app_icon.png")?.let(ImageIO::read)
      if (logo != null) {
        window.iconImage = logo
        if (
          Taskbar.isTaskbarSupported() &&
            Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)
        ) {
          Taskbar.getTaskbar().iconImage = logo
        }
      }
    }
    var darkOverride by remember { mutableStateOf(settings.darkTheme) }
    // Dark/Light only: no stored choice means dark.
    val isDark = darkOverride ?: true
    ThemeRevealHost(themeKey = AppThemeMode.of(isDark)) {
      OpenPlayerTheme(darkTheme = isDark) {
        DiagnosticsHost()
        AppWindowFrame(title = "OpenPlayer") {
          DesktopApp(
            settings = settings,
            isDarkTheme = isDark,
            onThemeToggle = { dark ->
              darkOverride = dark
              settings.darkTheme = dark
            },
            pickFolder = { pickFolder(window) },
          )
        }
      }
    }
  }
}

/** Modern native OS folder picker (Windows IFileOpenDialog / macOS NSOpenPanel / Linux portal). */
private suspend fun pickFolder(parent: Window): File? =
  FileKit.openDirectoryPicker(
    dialogSettings =
      FileKitDialogSettings(
        title = "Add a music or video folder",
        parent = FileKitDialogParent.awt(parent),
      )
  )
    ?.file
