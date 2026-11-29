package io.github.raghavsatyadev.openplayer.presentation.preview

import io.github.raghavsatyadev.openplayer.data.equalizer.EqualizerPreset
import io.github.raghavsatyadev.openplayer.data.equalizer.parametric.ParametricBand
import io.github.raghavsatyadev.openplayer.data.equalizer.parametric.ParametricBandType
import io.github.raghavsatyadev.openplayer.data.equalizer.parametric.ParametricEqProfile
import io.github.raghavsatyadev.openplayer.data.listenbrainz.ListenBrainzProfileStats
import io.github.raghavsatyadev.openplayer.data.service.player.ActiveDecoderInfo
import io.github.raghavsatyadev.openplayer.data.stats.ListeningPersonality
import io.github.raghavsatyadev.openplayer.data.stats.PlaybackStatsRepository
import io.github.raghavsatyadev.openplayer.data.stats.StatsTimeRange
import io.github.raghavsatyadev.openplayer.presentation.recap.RecapArtistItem
import io.github.raghavsatyadev.openplayer.presentation.recap.RecapSlide
import io.github.raghavsatyadev.openplayer.presentation.recap.RecapSongItem
import io.github.raghavsatyadev.openplayer.presentation.recap.RecapUiModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AccountsUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AudioCapabilities
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AudioOutputCategory
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.AudioOutputInfo
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.CodecInfo
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DeckState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DeviceCapabilitiesState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.DirectoryEntry
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.EqualizerUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ExoPlayerInfo
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ExternalAccountUiModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ExternalServiceAccount
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.FormatSupportInfo
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ListenBrainzStatsUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ListenBrainzUiModel
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.LocalMusicStorageSummary
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.MashupUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.MemorySummary
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.ParametricEqUiState
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.PlaybackCompatibilitySummary
import io.github.raghavsatyadev.openplayer.presentation.viewmodel.SettingsUiState
import io.github.raghavsatyadev.openplayer.utils.StorageInfo
import io.github.raghavsatyadev.openplayer.utils.StorageType
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import java.io.File

object AndroidPreviewFixtures {
    val sampleSettingsUiState = SettingsUiState()

    val sampleAccountsUiState = AccountsUiState(
        connectedAccounts = listOf(
            ExternalAccountUiModel(
                service = ExternalServiceAccount.NAVIDROME,
                title = "Navidrome",
                accountLabel = "listener@music.example",
                syncedContentLabel = "18 playlists synced",
                isLoggingOut = false,
            ),
            ExternalAccountUiModel(
                service = ExternalServiceAccount.LISTENBRAINZ,
                title = "ListenBrainz",
                accountLabel = "demo-user",
                syncedContentLabel = "All scrobbles synced",
                isLoggingOut = false,
            ),
        ),
        disconnectedServices = persistentListOf(ExternalServiceAccount.JELLYFIN),
        listenBrainz = ListenBrainzUiModel(
            userName = "demo-user",
            pendingCount = 2,
            needsReauth = false,
            serverUrl = "https://api.listenbrainz.org",
            statsState = ListenBrainzStatsUiState.Loaded(
                ListenBrainzProfileStats(
                    listenCount = 12_480L,
                    playingNowAvailable = true,
                    nowPlayingTrack = "Orbiting Amber",
                    nowPlayingArtist = "Aether Waves",
                )
            ),
            scrobbleLocal = true,
            scrobbleNavidrome = true,
            scrobbleJellyfin = false,
        ),
    )

    val sampleEqualizerUiState = EqualizerUiState(
        isEnabled = true,
        currentPreset = EqualizerPreset.ROCK,
        bandLevels = EqualizerPreset.ROCK.bandLevels.toImmutableList(),
        bassBoostEnabled = true,
        bassBoostStrength = 420f,
        virtualizerEnabled = false,
        loudnessEnhancerEnabled = true,
        loudnessEnhancerStrength = 250f,
        pinnedPresetsNames = persistentListOf("flat", "rock", "pop", "bass_boost", "vocal"),
    )

    val sampleParametricEqUiState = ParametricEqUiState(
        enabled = true,
        available = true,
        profile = ParametricEqProfile(
            name = "Studio Neutral",
            preampDb = -2.5f,
            bands = listOf(
                ParametricBand(ParametricBandType.LOW_SHELF, 85f, 3.0f, 0.7f, true),
                ParametricBand(ParametricBandType.PEAK, 1200f, -1.5f, 1.4f, true),
                ParametricBand(ParametricBandType.HIGH_SHELF, 9500f, 2.0f, 0.8f, true),
            ),
        ),
    )

    val sampleMashupUiState = MashupUiState(
        deck1 = DeckState(
            song = PreviewFixtures.sampleSongs[0],
            isPlaying = true,
            progress = 0.38f,
            volume = 0.85f,
            speed = 1.0f,
        ),
        deck2 = DeckState(
            song = PreviewFixtures.sampleSongs[1],
            isPlaying = false,
            progress = 0.14f,
            volume = 0.72f,
            speed = 1.02f,
        ),
        crossfaderValue = -0.2f,
        allSongs = PreviewFixtures.sampleSongs,
    )

    val sampleDeviceCapabilitiesState = DeviceCapabilitiesState(
        deviceInfo = mapOf(
            "Model" to "Galaxy S25 Ultra",
            "Android" to "16 (API 36)",
            "Architecture" to "arm64-v8a",
        ),
        audioCapabilities = AudioCapabilities(
            outputSampleRate = 48_000,
            outputFramesPerBuffer = 192,
            isLowLatencySupported = true,
            isProAudioSupported = true,
            isPcmFloatSupported = true,
            offloadSupportedFormats = listOf("MP3", "AAC", "FLAC", "OPUS"),
            outputRoutes = listOf(
                AudioOutputInfo("Built-in Speakers", AudioOutputCategory.BuiltIn),
                AudioOutputInfo("LDAC Wireless Headphones", AudioOutputCategory.Bluetooth),
            ),
            supportedCodecs = listOf(
                CodecInfo("c2.android.flac.decoder", listOf("audio/flac"), false, 32),
                CodecInfo("c2.android.opus.decoder", listOf("audio/opus"), false, 32),
            ),
        ),
        exoPlayerInfo = ExoPlayerInfo(
            version = "Media3 1.12.0",
            renderers = "FFmpeg + MediaCodecAudioRenderer",
            decoderCounters = "Active hardware & lossless pipeline",
        ),
        storageSummary = LocalMusicStorageSummary(
            localSongCount = 420,
            cloudSongCount = 86,
            knownLocalFileCount = 420,
            unavailableLocalFileCount = 0,
            localMusicBytes = 14_200_000_000L,
            deviceAvailableBytes = 128_000_000_000L,
            deviceTotalBytes = 256_000_000_000L,
        ),
        playbackCompatibility = PlaybackCompatibilitySummary(
            supportedLibrarySongCount = 506,
            unsupportedLibrarySongCount = 0,
            unknownFormatSongCount = 0,
            unsupportedFormats = emptyList(),
            localHiResSongCount = 112,
            resampledLocalSongCount = 18,
            maxLocalSampleRate = 192_000,
            maxLocalBitrate = 2_822_000,
        ),
        formatSupport = persistentListOf(
            FormatSupportInfo("FLAC", "audio/flac", true, false, true, 164),
            FormatSupportInfo("MP3", "audio/mpeg", true, true, true, 198),
            FormatSupportInfo("Opus", "audio/opus", true, false, true, 58),
        ),
        memorySummary = MemorySummary(
            availableRamBytes = 6_400_000_000L,
            totalRamBytes = 12_000_000_000L,
            memoryClassMb = 512,
            isLowRamDevice = false,
            isSystemLowMemory = false,
        ),
        decoderInfo = ActiveDecoderInfo("c2.android.flac.decoder", isHardware = false),
        isLoading = false,
    )

    val sampleRecapUiModel = RecapUiModel(
        year = 2026,
        isSoFar = true,
        slides = persistentListOf(
            RecapSlide.Intro(year = 2026, isSoFar = true),
            RecapSlide.Minutes(
                year = 2026,
                totalMs = 1_420_000_000L,
                activeDays = 214,
                averageDailyMs = 6_635_000L,
            ),
            RecapSlide.Summary(
                year = 2026,
                isSoFar = true,
                totalMs = 1_420_000_000L,
                topArtist = RecapArtistItem("Aether Waves", 420_000_000L, 14, null),
                topSong = RecapSongItem("song-1", "Orbiting Amber", "Aether Waves", null, 48_000_000L, 142),
                topGenre = "Electronic",
                topAlbum = null,
                personality = ListeningPersonality.NIGHT_OWL,
                canPlayTopSongs = true,
            ),
        ),
    )

    val sampleStatsSummary = PlaybackStatsRepository.PlaybackStatsSummary(
        range = StatsTimeRange.WEEK,
        startTimestamp = 1_719_400_000L,
        endTimestamp = 1_720_000_000L,
        totalDurationMs = 18_400_000L,
        totalPlayCount = 94,
        uniqueSongs = 42,
        averageDailyDurationMs = 2_628_000L,
        songs = listOf(
            PlaybackStatsRepository.SongPlaybackSummary(
                songId = "song-1",
                title = "Orbiting Amber",
                artist = "Aether Waves",
                albumArtUri = null,
                totalDurationMs = 4_212_000L,
                playCount = 18,
            ),
            PlaybackStatsRepository.SongPlaybackSummary(
                songId = "song-2",
                title = "Low Tide Signals",
                artist = "Solstice Drift",
                albumArtUri = null,
                totalDurationMs = 2_376_000L,
                playCount = 12,
            ),
        ),
        topSongs = listOf(
            PlaybackStatsRepository.SongPlaybackSummary(
                songId = "song-1",
                title = "Orbiting Amber",
                artist = "Aether Waves",
                albumArtUri = null,
                totalDurationMs = 4_212_000L,
                playCount = 18,
            ),
        ),
        topGenres = listOf(
            PlaybackStatsRepository.GenrePlaybackSummary(
                genre = "Electronic",
                totalDurationMs = 8_400_000L,
                playCount = 34,
                uniqueArtists = 6,
            ),
            PlaybackStatsRepository.GenrePlaybackSummary(
                genre = "Ambient",
                totalDurationMs = 5_100_000L,
                playCount = 22,
                uniqueArtists = 4,
            ),
        ),
        timeline = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").mapIndexed { idx, label ->
            PlaybackStatsRepository.TimelineEntry(
                label = label,
                totalDurationMs = 1_800_000L + idx * 450_000L,
                playCount = 8 + idx * 2,
            )
        },
        topArtists = listOf(
            PlaybackStatsRepository.ArtistPlaybackSummary(
                artist = "Aether Waves",
                totalDurationMs = 6_400_000L,
                playCount = 26,
                uniqueSongs = 4,
            ),
            PlaybackStatsRepository.ArtistPlaybackSummary(
                artist = "Solstice Drift",
                totalDurationMs = 4_100_000L,
                playCount = 17,
                uniqueSongs = 3,
            ),
        ),
        topAlbums = listOf(
            PlaybackStatsRepository.AlbumPlaybackSummary(
                album = "Midnight Telemetry",
                albumArtUri = null,
                totalDurationMs = 5_200_000L,
                playCount = 22,
                uniqueSongs = 5,
            ),
            PlaybackStatsRepository.AlbumPlaybackSummary(
                album = "Glass Harbor",
                albumArtUri = null,
                totalDurationMs = 3_600_000L,
                playCount = 15,
                uniqueSongs = 4,
            ),
        ),
        activeDays = 7,
        longestStreakDays = 14,
        totalSessions = 16,
        averageSessionDurationMs = 1_150_000L,
        longestSessionDurationMs = 3_400_000L,
        averageSessionsPerDay = 2.3,
        dayListeningDistribution = null,
        peakTimeline = null,
        peakDayLabel = "Saturday",
        peakDayDurationMs = 4_050_000L,
    )

    val sampleStorageRoot: File = File("/storage/emulated/0")

    val sampleExcludedDirectoryEntries = persistentListOf(
        DirectoryEntry(
            file = File("/storage/emulated/0/Music"),
            directAudioCount = 12,
            totalAudioCount = 86,
            canonicalPath = "/storage/emulated/0/Music",
            isBlocked = false,
        ),
        DirectoryEntry(
            file = File("/storage/emulated/0/Podcasts"),
            directAudioCount = 4,
            totalAudioCount = 14,
            canonicalPath = "/storage/emulated/0/Podcasts",
            isBlocked = true,
        ),
        DirectoryEntry(
            file = File("/storage/emulated/0/Recordings"),
            directAudioCount = 9,
            totalAudioCount = 9,
            canonicalPath = "/storage/emulated/0/Recordings",
            isBlocked = true,
        ),
    )

    val sampleExcludedStorages = persistentListOf(
        StorageInfo(
            path = sampleStorageRoot,
            displayName = "Internal Storage",
            storageType = StorageType.INTERNAL,
            isRemovable = false,
        )
    )
}
