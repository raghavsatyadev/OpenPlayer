package io.github.raghavsatyadev.openplayer.presentation.preview

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.openplayer.data.database.JellyfinPlaylistEntity
import io.github.raghavsatyadev.openplayer.data.database.NavidromePlaylistEntity
import io.github.raghavsatyadev.openplayer.data.history.importer.HistoryImportState
import io.github.raghavsatyadev.openplayer.data.history.importer.HistoryImportSummary
import io.github.raghavsatyadev.openplayer.data.history.importer.HistorySource
import io.github.raghavsatyadev.openplayer.data.history.importer.UnmatchedTrack
import io.github.raghavsatyadev.openplayer.data.jellyfin.model.JellyfinLibrary
import io.github.raghavsatyadev.openplayer.data.library.DuplicateFinder
import io.github.raghavsatyadev.openplayer.data.model.Album
import io.github.raghavsatyadev.openplayer.data.model.Artist
import io.github.raghavsatyadev.openplayer.data.model.ArtistRef
import io.github.raghavsatyadev.openplayer.data.model.Curve
import io.github.raghavsatyadev.openplayer.data.model.Genre
import io.github.raghavsatyadev.openplayer.data.model.MusicFolder
import io.github.raghavsatyadev.openplayer.data.model.Playlist
import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.model.TransitionMode
import io.github.raghavsatyadev.openplayer.data.model.TransitionRule
import io.github.raghavsatyadev.openplayer.data.model.TransitionSettings
import io.github.raghavsatyadev.openplayer.data.navidrome.model.NavidromeMusicFolder
import io.github.raghavsatyadev.openplayer.data.offline.OfflineDownload
import io.github.raghavsatyadev.openplayer.data.offline.OfflineDownloadStatus
import io.github.raghavsatyadev.openplayer.data.preferences.ThemePreset
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.CloudDownloadsUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ColorSchemePair
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DuplicateSongsUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.StablePlayerState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.TransitionUiState
import io.github.raghavsatyadev.openplayer.ui.theme.DarkColorScheme
import io.github.raghavsatyadev.openplayer.ui.theme.LightColorScheme
import io.github.raghavsatyadev.openplayer.ui.theme.OpenPlayerTheme
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private val PreviewColorSchemePair = ColorSchemePair(
    light = LightColorScheme,
    dark = DarkColorScheme,
)

/** Wraps a Compose preview in [OpenPlayerTheme] with deterministic brand colors and surface. */
@Composable
fun OpenPlayerPreview(
    darkTheme: Boolean = false,
    themePreset: String = ThemePreset.DEFAULT,
    content: @Composable () -> Unit,
) {
    OpenPlayerTheme(
        darkTheme = darkTheme,
        colorSchemePairOverride = PreviewColorSchemePair,
        themePreset = themePreset,
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

object PreviewFixtures {
    val sampleColorSchemePair: ColorSchemePair = PreviewColorSchemePair

    val sampleArtists: ImmutableList<Artist> = persistentListOf(
        Artist(id = 1L, name = "Aether Waves", songCount = 14),
        Artist(id = 2L, name = "Solstice Drift", songCount = 9),
        Artist(id = 3L, name = "Nora Lin", songCount = 11),
        Artist(id = 4L, name = "Kairo & Echo", songCount = 7),
    )

    val sampleAlbums: ImmutableList<Album> = persistentListOf(
        Album(
            id = 101L,
            title = "Midnight Telemetry",
            artist = "Aether Waves",
            year = 2024,
            dateAdded = 1_710_000_000L,
            albumArtUriString = null,
            songCount = 10,
            albumArtist = "Aether Waves",
        ),
        Album(
            id = 102L,
            title = "Glass Harbor",
            artist = "Solstice Drift",
            year = 2023,
            dateAdded = 1_705_000_000L,
            albumArtUriString = null,
            songCount = 8,
            albumArtist = "Solstice Drift",
        ),
        Album(
            id = 103L,
            title = "Paper Lanterns",
            artist = "Nora Lin",
            year = 2025,
            dateAdded = 1_720_000_000L,
            albumArtUriString = null,
            songCount = 9,
            albumArtist = "Nora Lin",
        ),
        Album(
            id = 104L,
            title = "Analog Horizons",
            artist = "Kairo & Echo",
            year = 2022,
            dateAdded = 1_695_000_000L,
            albumArtUriString = null,
            songCount = 7,
            albumArtist = "Kairo & Echo",
        ),
    )

    val sampleSongs: ImmutableList<Song> = persistentListOf(
        Song(
            id = "song-1",
            title = "Orbiting Amber",
            artist = "Aether Waves",
            artistId = 1L,
            artists = listOf(ArtistRef(1L, "Aether Waves", isPrimary = true)),
            album = "Midnight Telemetry",
            albumId = 101L,
            albumArtist = "Aether Waves",
            path = "/storage/emulated/0/Music/Aether Waves/01 Orbiting Amber.flac",
            contentUriString = "content://media/external/audio/media/1001",
            albumArtUriString = null,
            duration = 234_000L,
            genre = "Electronic",
            isFavorite = true,
            trackNumber = 1,
            discNumber = 1,
            year = 2024,
            mimeType = "audio/flac",
            bitrate = 1411,
            sampleRate = 48000,
        ),
        Song(
            id = "song-2",
            title = "Low Tide Signals",
            artist = "Solstice Drift",
            artistId = 2L,
            artists = listOf(
                ArtistRef(2L, "Solstice Drift", isPrimary = true),
                ArtistRef(3L, "Nora Lin", isPrimary = false),
            ),
            album = "Glass Harbor",
            albumId = 102L,
            albumArtist = "Solstice Drift",
            path = "/storage/emulated/0/Music/Solstice Drift/02 Low Tide Signals.mp3",
            contentUriString = "content://media/external/audio/media/1002",
            albumArtUriString = null,
            duration = 198_000L,
            genre = "Ambient",
            isFavorite = false,
            trackNumber = 2,
            discNumber = 1,
            year = 2023,
            mimeType = "audio/mpeg",
            bitrate = 320,
            sampleRate = 44100,
        ),
        Song(
            id = "song-3",
            title = "Rain on Cedar",
            artist = "Nora Lin",
            artistId = 3L,
            artists = listOf(ArtistRef(3L, "Nora Lin", isPrimary = true)),
            album = "Paper Lanterns",
            albumId = 103L,
            albumArtist = "Nora Lin",
            path = "/storage/emulated/0/Music/Nora Lin/03 Rain on Cedar.m4a",
            contentUriString = "content://media/external/audio/media/1003",
            albumArtUriString = null,
            duration = 262_000L,
            genre = "Indie Folk",
            isFavorite = true,
            trackNumber = 3,
            discNumber = 1,
            year = 2025,
            mimeType = "audio/mp4",
            bitrate = 256,
            sampleRate = 44100,
        ),
        Song(
            id = "song-4",
            title = "Static Over Meridian",
            artist = "Kairo & Echo",
            artistId = 4L,
            artists = listOf(ArtistRef(4L, "Kairo & Echo", isPrimary = true)),
            album = "Analog Horizons",
            albumId = 104L,
            albumArtist = "Kairo & Echo",
            path = "/storage/emulated/0/Music/Kairo/04 Static Over Meridian.opus",
            contentUriString = "content://media/external/audio/media/1004",
            albumArtUriString = null,
            duration = 312_000L,
            genre = "Synthwave",
            isFavorite = false,
            trackNumber = 4,
            discNumber = 1,
            year = 2022,
            mimeType = "audio/opus",
            bitrate = 192,
            sampleRate = 48000,
        ),
        Song(
            id = "song-5",
            title = "Polaroid Echoes",
            artist = "Aether Waves",
            artistId = 1L,
            artists = listOf(ArtistRef(1L, "Aether Waves", isPrimary = true)),
            album = "Midnight Telemetry",
            albumId = 101L,
            albumArtist = "Aether Waves",
            path = "/storage/emulated/0/Music/Aether Waves/05 Polaroid Echoes.flac",
            contentUriString = "content://media/external/audio/media/1005",
            albumArtUriString = null,
            duration = 215_000L,
            genre = "Electronic",
            isFavorite = true,
            trackNumber = 5,
            discNumber = 1,
            year = 2024,
            mimeType = "audio/flac",
            bitrate = 1411,
            sampleRate = 96000,
        ),
    )

    val sampleGenres: ImmutableList<Genre> = persistentListOf(
        Genre(id = "Electronic", name = "Electronic", lightColorHex = "#D8E2FF", onLightColorHex = "#001A41", darkColorHex = "#1B3D6F", onDarkColorHex = "#D8E2FF", songCount = 24),
        Genre(id = "Ambient", name = "Ambient", lightColorHex = "#C8E6C9", onLightColorHex = "#002106", darkColorHex = "#1B5E20", onDarkColorHex = "#C8E6C9", songCount = 15),
        Genre(id = "Indie Folk", name = "Indie Folk", lightColorHex = "#FFE0B2", onLightColorHex = "#3E2723", darkColorHex = "#6D4C41", onDarkColorHex = "#FFE0B2", songCount = 19),
        Genre(id = "Synthwave", name = "Synthwave", lightColorHex = "#F8BBD0", onLightColorHex = "#3E001D", darkColorHex = "#880E4F", onDarkColorHex = "#F8BBD0", songCount = 12),
    )

    val samplePlaylists: ImmutableList<Playlist> = persistentListOf(
        Playlist(
            id = "pl-late-night",
            name = "Late Night Focus",
            songIds = sampleSongs.map { it.id },
            createdAt = 1_710_000_000L,
            lastModified = 1_720_000_000L,
            coverColorArgb = 0xFF3F51B5.toInt(),
            coverIconName = "MusicNote",
            coverShapeType = "SmoothRect",
        ),
        Playlist(
            id = "pl-roadtrip",
            name = "Highway Daylight",
            songIds = sampleSongs.take(3).map { it.id },
            createdAt = 1_708_000_000L,
            lastModified = 1_718_000_000L,
            coverColorArgb = 0xFF00796B.toInt(),
            coverIconName = "Headphones",
            coverShapeType = "Circle",
        ),
    )

    val sampleFolders: ImmutableList<MusicFolder> = persistentListOf(
        MusicFolder(
            path = "/storage/emulated/0/Music/Aether Waves",
            name = "Aether Waves",
            songs = persistentListOf(sampleSongs[0], sampleSongs[4]),
        ),
        MusicFolder(
            path = "/storage/emulated/0/Music/Solstice Drift",
            name = "Solstice Drift",
            songs = persistentListOf(sampleSongs[1]),
        ),
    )

    val sampleStablePlayerState = StablePlayerState(
        currentSong = sampleSongs.first(),
        isPlaying = true,
        totalDuration = sampleSongs.first().duration,
        isShuffleEnabled = false,
    )

    val sampleTransitionUiState = TransitionUiState(
        rule = TransitionRule(
            id = 1L,
            playlistId = "pl-late-night",
            settings = TransitionSettings(
                mode = TransitionMode.SMOOTH,
                durationMs = 4500,
                curveIn = Curve.S_CURVE,
                curveOut = Curve.EXP,
            ),
        ),
        globalSettings = TransitionSettings(
            mode = TransitionMode.OVERLAP,
            durationMs = 3000,
            curveIn = Curve.S_CURVE,
            curveOut = Curve.S_CURVE,
        ),
        isLoading = false,
        useGlobalDefaults = false,
        playlistId = "pl-late-night",
    )

    val sampleJellyfinLibraries: ImmutableList<JellyfinLibrary> = persistentListOf(
        JellyfinLibrary(id = "lib-music", name = "Lossless Music", collectionType = "music"),
        JellyfinLibrary(id = "lib-live", name = "Live Sessions", collectionType = "music"),
    )

    val sampleJellyfinPlaylists: ImmutableList<JellyfinPlaylistEntity> = persistentListOf(
        JellyfinPlaylistEntity(id = "jf-1", name = "Studio Favorites", songCount = 28, duration = 6_420_000L, lastSyncTime = 1_720_000_000L),
        JellyfinPlaylistEntity(id = "jf-2", name = "Weekend Synth", songCount = 16, duration = 3_890_000L, lastSyncTime = 1_719_500_000L),
    )

    val sampleNavidromeFolders: ImmutableList<NavidromeMusicFolder> = persistentListOf(
        NavidromeMusicFolder(id = "0", name = "FLAC Archive"),
        NavidromeMusicFolder(id = "1", name = "Podcasts & Ambient"),
    )

    val sampleNavidromePlaylists: ImmutableList<NavidromePlaylistEntity> = persistentListOf(
        NavidromePlaylistEntity(
            id = "nv-1",
            name = "Subsonic Mix",
            comment = "Curated evening tracks",
            owner = "demo-user",
            coverArtId = null,
            songCount = 32,
            duration = 7_540_000L,
            public = false,
            lastSyncTime = 1_720_000_000L,
        ),
        NavidromePlaylistEntity(
            id = "nv-2",
            name = "Acoustic Mornings",
            comment = null,
            owner = "demo-user",
            coverArtId = null,
            songCount = 14,
            duration = 3_120_000L,
            public = true,
            lastSyncTime = 1_719_000_000L,
        ),
    )

    val sampleCloudDownloadsState = CloudDownloadsUiState(
        completed = persistentListOf(
            OfflineDownload(
                downloadId = "dl-1",
                sourceUri = "navidrome://track/101",
                status = OfflineDownloadStatus.COMPLETE,
                bytesDownloaded = 32_450_000L,
                totalBytes = 32_450_000L,
                localPath = "/data/offline/orbiting_amber.flac",
                errorMessage = null,
                title = "Orbiting Amber",
                provider = "Navidrome",
            )
        ),
        active = persistentListOf(
            OfflineDownload(
                downloadId = "dl-2",
                sourceUri = "jellyfin://track/202",
                status = OfflineDownloadStatus.DOWNLOADING,
                bytesDownloaded = 11_200_000L,
                totalBytes = 24_800_000L,
                localPath = null,
                errorMessage = null,
                title = "Low Tide Signals",
                provider = "Jellyfin",
            )
        ),
        failed = persistentListOf(
            OfflineDownload(
                downloadId = "dl-3",
                sourceUri = "navidrome://track/303",
                status = OfflineDownloadStatus.FAILED,
                bytesDownloaded = 0L,
                totalBytes = 18_400_000L,
                localPath = null,
                errorMessage = "Server timed out",
                title = "Static Over Meridian",
                provider = "Navidrome",
            )
        ),
        usedBytes = 43_650_000L,
    )

    val sampleDuplicateSongsState = DuplicateSongsUiState(
        isLoading = false,
        groups = listOf(
            DuplicateFinder.DuplicateGroup(
                title = "Orbiting Amber",
                artist = "Aether Waves",
                songs = listOf(
                    sampleSongs[0],
                    sampleSongs[0].copy(
                        id = "song-1-dup",
                        path = "/storage/emulated/0/Download/Orbiting Amber.mp3",
                        mimeType = "audio/mpeg",
                    ),
                ),
            )
        ),
    )

    val sampleHistoryImportDone = HistoryImportState.Done(
        source = HistorySource.LASTFM,
        summary = HistoryImportSummary(
            imported = 412,
            duplicates = 34,
            unmatched = 18,
            belowRule = 9,
            unparseable = 2,
            unmatchedSample = listOf(
                UnmatchedTrack("Boards of Canada - Roygbiv", plays = 21),
                UnmatchedTrack("Nils Frahm - Says", plays = 14),
            ),
        ),
    )
}
