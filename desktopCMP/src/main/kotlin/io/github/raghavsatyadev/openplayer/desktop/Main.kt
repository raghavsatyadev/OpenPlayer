package io.github.raghavsatyadev.openplayer.desktop

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.awt.Taskbar
import javax.imageio.ImageIO

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "OpenPlayer") {
        // Set through AWT inside the window: Compose painters aren't ready in `application {}`.
        LaunchedEffect(Unit) {
            val logo = Thread.currentThread().contextClassLoader.getResource("app_icon.png")?.let(ImageIO::read)
            if (logo != null) {
                window.iconImage = logo
                if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                    Taskbar.getTaskbar().iconImage = logo
                }
            }
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            BasicText("OpenPlayer for desktop is on its way.")
        }
    }
}
