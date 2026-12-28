<div align="center">

# OpenPlayer

**An offline-first Android music player for local files and self-hosted libraries.**

[![Latest Release](https://img.shields.io/github/v/release/raghavsatyadev/OpenPlayer?include_prereleases&style=flat-square&label=Release&color=3b4cca)](https://github.com/raghavsatyadev/OpenPlayer/releases/latest)
[![Android 11+](https://img.shields.io/badge/Platform-Android%2011%2B-1b6b46?style=flat-square)](#download)
[![License: MIT](https://img.shields.io/badge/License-MIT-d97706?style=flat-square)](LICENSE)

[Download APK](https://github.com/raghavsatyadev/OpenPlayer/releases/latest) | [All Releases](https://github.com/raghavsatyadev/OpenPlayer/releases)

</div>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: light)" srcset="docs/screenshots/songs-light.png">
    <img src="docs/screenshots/songs.png" width="23%" alt="Songs list with album covers and mini player">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: light)" srcset="docs/screenshots/albums-light.png">
    <img src="docs/screenshots/albums.png" width="23%" alt="Albums grid tinted by each album cover">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: light)" srcset="docs/screenshots/now-playing-light.png">
    <img src="docs/screenshots/now-playing.png" width="23%" alt="Now Playing screen with cover art, seek bar, and playback controls">
  </picture>
  <picture>
    <source media="(prefers-color-scheme: light)" srcset="docs/screenshots/online-services-light.png">
    <img src="docs/screenshots/online-services.png" width="23%" alt="Music Management settings with online cover, genre, lyrics, and artist photo lookups switched off">
  </picture>
</p>

## In action

<p align="center">
  <img src="docs/media/demo.gif" alt="OpenPlayer demo showing Songs, Albums, Now Playing, Settings, and Appearance" width="260">
</p>

## What It Does

OpenPlayer plays audio files stored on your phone and connects to your own Navidrome, Subsonic, or Jellyfin server when you want to stream or save tracks offline. A 7-step setup guide walks through features, music access, notifications, optional extras (excluded folders, music videos, online lyrics), servers, library scan, and summary, with direct backup restore from the same screen. Local playback data lives in an encrypted Room 3 / SQLCipher database with its key stored in Android Keystore.

OpenPlayer keeps to open-source components and leaves out proprietary cloud, tracking, and billing SDKs (no Telegram, NetEase, QQ Music, Google Drive, Gemini, Cast, Play Store billing, Firebase, Crashlytics, or Google Play Services).

| Area | Details |
| --- | --- |
| Playback | Media3 with FFmpeg decoder, gapless playback, crossfade, ReplayGain, sleep timer (and counted play), queue controls, shuffle, repeat, and external file playback |
| Library & tools | Scans MP3, FLAC, AAC, OGG, WAV, and M4A by song, album, artist, genre, or folder; playlists, favorites, listening stats, TagLib and JAudioTagger tag write-back, Duplicate tracks, Audio Bookmarks, Daily Mix, and DJ Mashup |
| Smart Mix | Offline mix engine backed by static Wikidata genre labels (`artist-genres.txt`, CC0) and a bundled concept table (`concepts.txt`); no network call or on-device AI model |
| Equalizer | Graphic EQ and parametric EQ engine with AutoEQ / Equalizer APO import and export |
| Video & integrations | Optional local music videos with Picture-in-Picture, Android Auto (`MediaLibraryService`), and 4 Glance home-screen widgets |
| Self-hosted & scrobbling | Navidrome/Subsonic and Jellyfin login, sync, streaming, cover art, and app-private offline downloads; ListenBrainz scrobbling (including self-hosted compatible servers such as Maloja) with per-source toggles |
| Lyrics | Reads embedded lyrics and local `.lrc` files, imports or edits lyrics, and optionally searches LRCLIB |
| Artwork and genres | Extracts colors from album covers, supports optional folder cover images, fetches missing covers (Deezer and iTunes), missing genres (iTunes and Deezer), and artist photos (Deezer) when switched on, and matches track IDs on MusicBrainz on request |
| Backup & setup | 7-step setup guide with direct backup restore; exports and restores settings, playlists, favorites, lyrics, and listening history |
| Storage & privacy | Room 3 database encrypted at rest via Sealite (SQLCipher) with the key kept in Android Keystore; migrates older plain databases automatically |
| Look, languages & speed | Light and Dark expressive theme (no Follow System) with a Home sun/moon toggle, 1000 ms circular reveal, and synced splash screen; shared-element container transitions; 13 languages; R8 strict shrinking with bundled baseline/startup profiles |
| Diagnostics & updates | Opt-in local crash and diagnostic logs (redacted on-device, never uploaded automatically) and optional GitHub Releases self-update on GitHub APK builds (`GitRelease`) |

## Online Services

Network features stay separate from local playback so the app does not contact outside servers unasked.

| Service | Purpose | Default |
| --- | --- | --- |
| Navidrome / Subsonic | Sync, stream, and download from your own server | Off until you sign in |
| Jellyfin | Sync, stream, and download from your own server | Off until you sign in |
| ListenBrainz | Scrobble plays to listenbrainz.org or a compatible server (per-source toggles for local, Navidrome, Jellyfin) | Off until you connect a token |
| MusicBrainz | Match recording, release, and artist IDs for a track | Runs only when you tap Lookup |
| LRCLIB | Search online lyrics when local or embedded lyrics are missing | Off |
| Deezer | Fetch missing artist photos, and help look up missing album covers and genres | Off (Wi-Fi only default on for covers and genres) |
| iTunes Search | Help look up missing album covers and missing song genres (rate-limited to 1 call per 3.2 s) | Off (Wi-Fi only default on) |

You can change the lookup toggles anytime under `Settings > Music Management`:
- **Find missing covers online** (Deezer and iTunes, sends title and artist)
- **Find missing genres online** (iTunes and Deezer, sends title and artist; files are not modified)
- **Optional online services > Online lyrics from LRCLIB**
- **Optional online services > Artist artwork from Deezer**

## Download

Requires **Android 11 or newer** (API 30+).

1. Open [GitHub Releases](https://github.com/raghavsatyadev/OpenPlayer/releases/latest) and download the APK for your phone:
   - **`arm64-v8a`**: fits almost all modern phones.
   - **`armeabi-v7a`**: for older 32-bit phones.
2. Open the downloaded APK on your phone to install it.

Tip: [ReleaseDeck](https://github.com/raghavsatyadev/ReleaseDeck) can keep OpenPlayer and your other GitHub-released apps updated.

Stable releases use tags like `v1.2.3`, while preview builds use `v1.2.3-alpha.N`. Both share the same signing key, so you can switch between them in `Settings > Updates` without uninstalling.

- **Package name / Obtainium ID:** `io.github.raghavsatyadev.openplayer` (enable "Include prereleases" in Obtainium if you want alpha updates).

## Permissions

- **Music and audio** (`READ_MEDIA_AUDIO` / storage): reads audio files on your device.
- **Notifications**: shows media playback controls while audio plays.
- **Video / Photos** (optional): only requested if you enable local music videos or folder cover images.
- **Internet**: checks GitHub Releases for app updates on `GitRelease` builds (can be turned off in `Settings > Updates`), and reaches your own server or optional lookups once enabled.

<details>
<summary>Build from source &amp; developer notes</summary>

### Project Structure

```text
composeApp/          Shared Compose Multiplatform module (commonMain, androidMain)
androidCMP/          Android app entry point, signing, build types, baseline profiles
baselineprofile/     Macrobenchmark and baseline profile generation
```

Inside `composeApp/src/`:
- `data/`: Room 3 encrypted database (Sealite / SQLCipher), repositories, DataStore preferences, Media3 services, workers
- `di/`: Koin dependency injection modules
- `presentation/`: Compose screens, player sheets, navigation, ViewModels, 7-step setup guide
- `ui/`: Material 3 Expressive theme, variable typography, and Glance home-screen widgets
- `utils/`: Audio metadata, artwork, and platform helpers

### Build

```bash
./gradlew --no-daemon -Pkotlin.compiler.execution.strategy=in-process :androidCMP:assembleDevDebug
```

Use `:androidCMP:assembleGitRelease` for signed GitHub release APKs (with self-updater) or `:androidCMP:assembleProdRelease` for Play builds (no self-updater). Signing reads from an untracked root `secret.properties`.

### Tech Stack

| Area | Technology |
| --- | --- |
| Language | Kotlin Multiplatform |
| UI & Design | Compose Multiplatform, Material 3 Expressive, Google Sans Flex |
| Playback | AndroidX Media3, ExoPlayer, FFmpeg decoder |
| Storage | Room 3 encrypted database (Sealite / SQLCipher), DataStore |
| DI & Async | Koin, Coroutines, WorkManager |
| Networking & Images | Ktor / Retrofit, OkHttp, Coil 3 |
| Metadata | TagLib, JAudioTagger, Vorbis Java |

### AI Agent Settings

Every app setting can be read or updated as a single JSON file over `adb`. See [docs/agent-settings.md](docs/agent-settings.md).

</details>

## Related Projects

| Project | What it does |
| --- | --- |
| [OpenEQ](https://github.com/raghavsatyadev/OpenEQ) | Parametric EQ studio for IEMs and USB, Bluetooth, or LAN DACs |
| [media-server-setup-kit](https://github.com/raghavsatyadev/media-server-setup-kit) | Local-network home media server setup for Windows and Android |
| [BulkYoutubeSearch](https://github.com/raghavsatyadev/BulkYoutubeSearch) | Find and review YouTube videos for a list of songs |
| [ReleaseDeck](https://github.com/raghavsatyadev/ReleaseDeck) | Keep GitHub-released apps updated in one list |
| [AppKit](https://github.com/raghavsatyadev/AppKit) | Shared Kotlin Multiplatform and Compose modules that OpenPlayer builds on |

## Credits

OpenPlayer is a fork of [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS) by [lostf1sh](https://github.com/lostf1sh), originally created by Theo Vilardo, with the logo designed by [Aureal](https://github.com/NPSummers).

## Support

My apps and tools are free and open source. If one saves you time, you can support the work:

| India (UPI) | International (GitHub Sponsors) |
| :---: | :---: |
| <a href="https://raghavsatyadev.github.io/donate/"><img src="https://raghavsatyadev.github.io/donate/upi-qr.png" width="136" alt="UPI QR code for satyadev@goaxb"></a><br>`satyadev@goaxb` · [Open donate page](https://raghavsatyadev.github.io/donate/) | [![Sponsor on GitHub](https://img.shields.io/badge/Sponsor_on_GitHub-raghavsatyadev-1b6b46?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/raghavsatyadev)<br>One-time or monthly via GitHub Sponsors |

## License

OpenPlayer is under the [MIT License](LICENSE). It is a fork of PixelPlayerOSS, and the original authors keep their copyright.

The APK also contains third-party libraries and fonts under their own licenses. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
