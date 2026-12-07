package io.github.raghavsatyadev.openplayer.desktop.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.openplayer.presentation.components.IconTooltip
import io.github.raghavsatyadev.openplayer.resources.Res
import io.github.raghavsatyadev.openplayer.resources.rounded_dark_mode_filled_24
import io.github.raghavsatyadev.openplayer.resources.rounded_folder_24
import io.github.raghavsatyadev.openplayer.resources.rounded_library_music_24
import io.github.raghavsatyadev.openplayer.resources.rounded_movie_24
import io.github.raghavsatyadev.openplayer.resources.rounded_queue_music_24
import io.github.raghavsatyadev.openplayer.resources.rounded_wb_sunny_filled_24
import io.github.raghavsatyadev.openplayer.resources.setcat_theme_dark
import io.github.raghavsatyadev.openplayer.resources.setcat_theme_light
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import io.github.raghavsatyadev.openplayer.ui.theme.rememberThemeRevealTrigger
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal enum class DesktopSection(val label: String, val icon: DrawableResource) {
  Music("Music", Res.drawable.rounded_library_music_24),
  Videos("Videos", Res.drawable.rounded_movie_24),
  Folders("Folders", Res.drawable.rounded_folder_24),
  Queue("Queue", Res.drawable.rounded_queue_music_24),
}

/**
 * The app's navigation: a labelled sidebar on wide windows, a compact rail on narrow ones. Both end
 * with the theme toggle.
 */
@Composable
internal fun AppNavigation(
  section: DesktopSection,
  expanded: Boolean,
  isDarkTheme: Boolean,
  onSectionChange: (DesktopSection) -> Unit,
  onThemeToggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (expanded) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = modifier.width(220.dp).fillMaxHeight()) {
      Column(Modifier.padding(12.dp)) {
        Text(
          "Library",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp),
        )
        DesktopSection.entries.forEach { item ->
          NavigationDrawerItem(
            label = { Text(item.label) },
            icon = { Icon(vectorResource(item.icon), null) },
            selected = item == section,
            onClick = { onSectionChange(item) },
            modifier = Modifier.padding(vertical = 2.dp),
          )
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
          ThemeToggle(isDarkTheme, onThemeToggle)
          Text(
            stringResource(if (isDarkTheme) Res.string.setcat_theme_dark else Res.string.setcat_theme_light),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp),
          )
        }
      }
    }
  } else {
    NavigationRail(
      modifier = modifier.fillMaxHeight(),
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
      Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.size(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          DesktopSection.entries.forEach { item ->
            NavigationRailItem(
              selected = item == section,
              onClick = { onSectionChange(item) },
              icon = { Icon(vectorResource(item.icon), null) },
              label = { Text(item.label) },
            )
          }
        }
        Spacer(Modifier.weight(1f))
        ThemeToggle(isDarkTheme, onThemeToggle, Modifier.padding(bottom = 16.dp))
      }
    }
  }
}

/** Sun while dark, moon while light; a click flips the theme behind a circular reveal. */
@Composable
private fun ThemeToggle(isDarkTheme: Boolean, onThemeToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
  val reveal = rememberThemeRevealTrigger()
  val label = stringResource(if (isDarkTheme) Res.string.setcat_theme_light else Res.string.setcat_theme_dark)
  IconTooltip(label, modifier) {
    FilledIconButton(
      onClick = { reveal.run(!isDarkTheme) { onThemeToggle(!isDarkTheme) } },
      colors = IconButtonDefaults.filledIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
      ),
      modifier = reveal.modifier,
    ) {
      Icon(
        vectorResource(if (isDarkTheme) Res.drawable.rounded_wb_sunny_filled_24 else Res.drawable.rounded_dark_mode_filled_24),
        contentDescription = label,
      )
    }
  }
}

@Preview
@Composable
private fun AppNavigationSidebarPreview() {
  OpenPlayerTheme(darkTheme = false) {
    AppNavigation(DesktopSection.Music, expanded = true, isDarkTheme = false, onSectionChange = {}, onThemeToggle = {})
  }
}

@Preview
@Composable
private fun AppNavigationRailDarkPreview() {
  OpenPlayerTheme(darkTheme = true) {
    AppNavigation(DesktopSection.Folders, expanded = false, isDarkTheme = true, onSectionChange = {}, onThemeToggle = {})
  }
}
