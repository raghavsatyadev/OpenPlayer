package io.github.raghavsatyadev.openplayer.desktop

import androidx.compose.foundation.isSystemInDarkTheme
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
import io.github.raghavsatyadev.openplayer.desktop.library.DesktopSettings
import io.github.raghavsatyadev.openplayer.desktop.ui.AppWindowFrame
import io.github.raghavsatyadev.openplayer.desktop.ui.DesktopApp
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.openplayer.ui.theme.ThemeRevealHost
import java.awt.Taskbar
import java.io.File
import javax.imageio.ImageIO
import javax.swing.JFileChooser
import javax.swing.UIManager

fun main() = application {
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
    val isDark = darkOverride ?: isSystemInDarkTheme()
    OpenPlayerTheme(darkTheme = isDark) {
      ThemeRevealHost(themeKey = isDark) {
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

/**
 * A folder chooser in the system look; `FileDialog` can't pick folders on Windows. Compose doesn't
 * draw through Swing, so switching Swing's look and feel only affects dialogs like this one.
 */
private fun pickFolder(parent: java.awt.Component): File? {
  if (!systemLookApplied) {
    systemLookApplied = true
    runCatching { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()) }
  }
  val chooser =
    JFileChooser(System.getProperty("user.home")).apply {
      dialogTitle = "Add a music or video folder"
      fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
      isAcceptAllFileFilterUsed = false
    }
  return if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) chooser.selectedFile else null
}

private var systemLookApplied = false
