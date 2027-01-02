package io.github.raghavsatyadev.openplayer.presentation.navigation

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * Type-safe `@Serializable` routes for `androidx.navigation.compose.NavHost`.
 */
@Immutable
@Serializable
sealed interface Screen {

    /** Shows the bottom bar / rail. Only the main tabs and the cloud dashboards keep it. */
    val showsNavBar: Boolean get() = false

    /** Hides the mini player while this screen is on top. */
    val hidesMiniPlayer: Boolean get() = false

    /** Main tab index (Home 0, Search 1, Library 2), or null for every other screen. */
    val mainTabIndex: Int? get() = null

    /** Same screen with a settings row to highlight; screens without highlight support ignore it. */
    fun withHighlight(highlightKey: String?): Screen = this

    @Serializable data object Home : Screen {
        override val showsNavBar get() = true
        override val mainTabIndex get() = 0
    }

    @Serializable data object Search : Screen {
        override val showsNavBar get() = true
        override val mainTabIndex get() = 1
    }

    @Serializable data object Library : Screen {
        override val showsNavBar get() = true
        override val mainTabIndex get() = 2
    }

    @Serializable data object Settings : Screen

    /** Transient replay of the Setup Guide pushed from Settings without wiping DataStore completion. */
    @Serializable data object Setup : Screen {
        override val hidesMiniPlayer get() = true
    }

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class Accounts(val highlightKey: String? = null, val fromCard: Boolean = false) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    @Serializable data class SettingsCategory(
        val categoryId: String,
        val highlightKey: String? = null,
        /** Opened by tapping its row on the Settings list, so it grows out of that row. */
        val fromCard: Boolean = false,
    ) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    @Serializable data class PaletteStyle(val highlightKey: String? = null) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    @Serializable data class Experimental(val highlightKey: String? = null) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class LyricsSettings(val highlightKey: String? = null, val fromCard: Boolean = false) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    @Serializable data class NavBarCrRad(val highlightKey: String? = null) : Screen {
        override val hidesMiniPlayer get() = true
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    /** [fromCard]: opened by tapping a playlist card, so it grows out of that card. */
    @Serializable data class PlaylistDetail(val playlistId: String, val fromCard: Boolean = false) : Screen

    @Serializable data object DailyMixScreen : Screen
    @Serializable data object RecentlyPlayed : Screen
    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class Stats(val fromCard: Boolean = false) : Screen

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class Recap(val year: Int, val fromCard: Boolean = false) : Screen {
        override val hidesMiniPlayer get() = true
    }

    @Serializable data class Duplicates(val highlightKey: String? = null) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    /** [fromCard]: opened by tapping a genre card, so it grows out of that card. */
    @Serializable data class GenreDetail(val genreId: String, val fromCard: Boolean = false) : Screen
    @Serializable data object DJSpace : Screen
    /** [fromCard]: opened by tapping an album card, so it grows out of that card. */
    @Serializable data class AlbumDetail(val albumId: Long, val fromCard: Boolean = false) : Screen
    /** [fromCard]: opened by tapping an artist row, so it grows out of that row. */
    @Serializable data class ArtistDetail(val artistId: Long, val fromCard: Boolean = false) : Screen
    @Serializable data class EditTransition(val playlistId: String? = null) : Screen

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class About(val fromCard: Boolean = false) : Screen
    @Serializable data object Licenses : Screen
    @Serializable data object EasterEgg : Screen

    @Serializable data class ArtistSettings(val highlightKey: String? = null) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    @Serializable data object DelimiterConfig : Screen
    @Serializable data object WordDelimiterConfig : Screen
    @Serializable data object ExcludedDirectories : Screen

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class Equalizer(val highlightKey: String? = null, val fromCard: Boolean = false) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class DeviceCapabilities(
        val highlightKey: String? = null,
        val fromCard: Boolean = false,
    ) : Screen {
        override fun withHighlight(highlightKey: String?) = copy(highlightKey = highlightKey)
    }

    @Serializable data object NavidromeDashboard : Screen {
        override val showsNavBar get() = true
    }

    @Serializable data object JellyfinDashboard : Screen {
        override val showsNavBar get() = true
    }

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class CloudDownloads(val fromCard: Boolean = false) : Screen

    /** [fromCard]: opened by tapping its row or card, so it grows out of it. */
    @Serializable data class Updates(val fromCard: Boolean = false) : Screen
    @Serializable data object AudioBookmarks : Screen
    /** [fromCard]: opened by tapping a folder card, so it grows out of that card. */
    @Serializable data class AudioBookmarkFolder(val songId: String, val fromCard: Boolean = false) : Screen
}

/**
 * The same destination with its transition-only flags (`fromCard`) cleared, so two routes that
 * differ only in how they were opened compare equal.
 */
fun Screen.withoutTransitionFlags(): Screen = when (this) {
    is Screen.Accounts -> copy(fromCard = false)
    is Screen.SettingsCategory -> copy(fromCard = false)
    is Screen.LyricsSettings -> copy(fromCard = false)
    is Screen.PlaylistDetail -> copy(fromCard = false)
    is Screen.Stats -> copy(fromCard = false)
    is Screen.Recap -> copy(fromCard = false)
    is Screen.GenreDetail -> copy(fromCard = false)
    is Screen.AlbumDetail -> copy(fromCard = false)
    is Screen.ArtistDetail -> copy(fromCard = false)
    is Screen.About -> copy(fromCard = false)
    is Screen.Equalizer -> copy(fromCard = false)
    is Screen.DeviceCapabilities -> copy(fromCard = false)
    is Screen.CloudDownloads -> copy(fromCard = false)
    is Screen.Updates -> copy(fromCard = false)
    is Screen.AudioBookmarkFolder -> copy(fromCard = false)
    else -> this
}
