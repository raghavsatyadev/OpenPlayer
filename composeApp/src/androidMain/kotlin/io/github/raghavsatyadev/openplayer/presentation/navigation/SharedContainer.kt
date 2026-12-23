package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.nav3.growsFromCard
import io.github.raghavsatyadev.appkit.nav3.sharedContainer as appKitSharedContainer

/** Entry metadata for a screen that grows out of the card or pill that opened it. */
internal fun growsMetadata(container: String?): Map<String, Any> =
    if (container != null) growsFromCard else emptyMap()

/** The container of album [albumId]: its library card and its detail screen. */
fun albumContainerKey(albumId: Long): String = "album-$albumId"

/** The container of playlist [playlistId]: its library card and its detail screen. */
fun playlistContainerKey(playlistId: String): String = "playlist-$playlistId"

/** The container of artist [artistId]: its row and its detail screen. */
fun artistContainerKey(artistId: Long): String = "artist-$artistId"

/** The container of the genre with URL-encoded id [encodedGenreId]: its card and its screen. */
fun genreContainerKey(encodedGenreId: String): String = "genre-$encodedGenreId"

/** The container of settings category [categoryId]: its row and its screen. */
fun settingsContainerKey(categoryId: String): String = "settings-$categoryId"

/** The container of the bookmark folder of song [songId]: its card and its screen. */
fun bookmarkFolderContainerKey(songId: String): String = "bookmarks-$songId"

/** The container of the Settings row [id] that opens its own screen: the row and that screen. */
fun settingsDestinationContainerKey(id: String): String = "settings-dest-$id"

/** The container of the Stats pill on Home and the Stats screen. */
const val STATS_CONTAINER_KEY = "home-stats"

/** The container of the Recap card for [year] on Home and that year's Recap. */
fun recapContainerKey(year: Int): String = "recap-$year"

/** Corner radius of the Home Stats pill (48 dp touch target with CircleShape -> 24 dp). */
internal val StatsPillCorner: Dp = 24.dp

/** Corner of the Home Recap card that its screen grows out of. */
internal val HomeCardCorner: Dp = 28.dp

private val CardCorner: Dp = 20.dp

/** The container a destination grows out of, or null when it was not opened from a card/pill. */
internal val Screen.container: String?
    get() = when (this) {
        is Screen.AlbumDetail -> if (fromCard) albumContainerKey(albumId) else null
        is Screen.PlaylistDetail -> if (fromCard) playlistContainerKey(playlistId) else null
        is Screen.ArtistDetail -> if (fromCard) artistContainerKey(artistId) else null
        is Screen.GenreDetail -> if (fromCard) genreContainerKey(genreId) else null
        is Screen.SettingsCategory -> if (fromCard) settingsContainerKey(categoryId) else null
        is Screen.AudioBookmarkFolder -> if (fromCard) bookmarkFolderContainerKey(songId) else null
        is Screen.Stats -> if (fromCard) STATS_CONTAINER_KEY else null
        is Screen.Recap -> if (fromCard) recapContainerKey(year) else null
        is Screen.Equalizer -> if (fromCard) settingsDestinationContainerKey("equalizer") else null
        is Screen.DeviceCapabilities -> if (fromCard) settingsDestinationContainerKey("device") else null
        is Screen.About -> if (fromCard) settingsDestinationContainerKey("about") else null
        is Screen.LyricsSettings -> if (fromCard) settingsDestinationContainerKey("lyrics") else null
        is Screen.CloudDownloads -> if (fromCard) settingsDestinationContainerKey("downloads") else null
        is Screen.Accounts -> if (fromCard) settingsDestinationContainerKey("accounts") else null
        is Screen.Updates -> if (fromCard) settingsDestinationContainerKey("updates") else null
        else -> null
    }

/** Corner radius of the card or pill [Screen.container] grows out of. */
internal val Screen.containerCorner: Dp
    get() = when (this) {
        is Screen.Stats -> StatsPillCorner
        is Screen.Recap -> HomeCardCorner
        else -> CardCorner
    }

/**
 * Container transform backed directly by AppKit `ui-nav3` (`sharedContainer` + `SeekToTarget`),
 * supplying OpenPlayer's default card corner and background backdrop.
 */
@Composable
fun Modifier.sharedContainer(
    key: String,
    fullScreen: Boolean = false,
    cardCorner: Dp = CardCorner,
): Modifier = appKitSharedContainer(
    key = key,
    fullScreen = fullScreen,
    cardCorner = cardCorner,
    backdrop = if (fullScreen) MaterialTheme.colorScheme.background else Color.Unspecified,
)
