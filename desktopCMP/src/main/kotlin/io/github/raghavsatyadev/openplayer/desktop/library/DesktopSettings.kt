package io.github.raghavsatyadev.openplayer.desktop.library

import io.github.raghavsatyadev.openplayer.data.model.SortOption
import io.github.raghavsatyadev.openplayer.platform.JvmAppDirectories
import java.io.File
import java.util.Properties

/**
 * Desktop preferences: library folders, theme, volume and sort, kept in a small properties file in
 * the app's data folder (`~/.openplayer/files/desktop.properties`).
 */
internal class DesktopSettings(
  private val file: File = File(JvmAppDirectories().filesDir, "desktop.properties"),
) {
  private val props = Properties().apply {
    runCatching { if (file.isFile) file.inputStream().use(::load) }
  }

  var folders: List<String>
    get() = props.getProperty(KEY_FOLDERS).orEmpty().split('\n').filter { it.isNotBlank() }
    set(value) = put(KEY_FOLDERS, value.distinct().joinToString("\n"))

  /** Null means no choice yet; the app then starts dark. */
  var darkTheme: Boolean?
    get() = props.getProperty(KEY_DARK)?.toBooleanStrictOrNull()
    set(value) = put(KEY_DARK, value?.toString())

  var volume: Float
    get() = props.getProperty(KEY_VOLUME)?.toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.8f
    set(value) = put(KEY_VOLUME, value.coerceIn(0f, 1f).toString())

  var sort: SortOption
    get() = props.getProperty(KEY_SORT)
      ?.let { key -> LIBRARY_SORTS.firstOrNull { it.storageKey == key } }
      ?: SortOption.SongTitleAZ
    set(value) = put(KEY_SORT, value.storageKey)

  /** Whether the setup guide is finished. People who already added folders never see it. */
  var setupGuideDone: Boolean
    get() = props.getProperty(KEY_GUIDE)?.toBooleanStrictOrNull() ?: folders.isNotEmpty()
    set(value) = put(KEY_GUIDE, value.toString())

  private fun put(key: String, value: String?) {
    if (value == null) props.remove(key) else props.setProperty(key, value)
    runCatching {
      file.parentFile?.mkdirs()
      file.outputStream().use { props.store(it, "OpenPlayer desktop") }
    }
  }

  private companion object {
    const val KEY_FOLDERS = "library.folders"
    const val KEY_DARK = "theme.dark"
    const val KEY_VOLUME = "player.volume"
    const val KEY_GUIDE = "onboarding.done"
    const val KEY_SORT = "library.sort"
  }
}

/** The song orders the desktop library offers, reused from the shared sort model. */
internal val LIBRARY_SORTS: List<SortOption> =
  listOf(
    SortOption.SongTitleAZ,
    SortOption.SongTitleZA,
    SortOption.SongArtist,
    SortOption.SongAlbum,
    SortOption.SongDateAdded,
    SortOption.SongDuration,
  )
