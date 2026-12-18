<div align="center">

# OpenPlayer

**An offline-first Android music player for local files and self-hosted libraries.**

[![Latest Release](https://img.shields.io/github/v/release/raghavsatyadev/OpenPlayer?include_prereleases&style=flat-square&label=Release&color=3b4cca)](https://github.com/raghavsatyadev/OpenPlayer/releases/latest)
[![Android 11+](https://img.shields.io/badge/Platform-Android%2011%2B-1b6b46?style=flat-square)](#download)
[![License: GPLv3](https://img.shields.io/badge/License-GPLv3-d97706?style=flat-square)](LICENSE)

[Download APK](https://github.com/raghavsatyadev/OpenPlayer/releases/latest) · [All Releases](https://github.com/raghavsatyadev/OpenPlayer/releases)

</div>

<p align="center">
  <img src="docs/screenshots/songs.png" width="23%" alt="Songs list with album covers and the mini player">
  <img src="docs/screenshots/albums.png" width="23%" alt="Albums grid with cover colors behind each album name">
  <img src="docs/screenshots/now-playing.png" width="23%" alt="Now Playing screen with large cover, seek bar, and playback controls">
  <img src="docs/screenshots/online-services.png" width="23%" alt="Music Management settings with online cover and genre lookups switched off">
</p>

## In action

<p align="center">
  <img src="docs/media/demo.gif" alt="OpenPlayer demo walking through theme, library layout, and navigation setup" width="260" />
</p>

## What It Does

OpenPlayer plays music stored on your phone and connects to your own Navidrome, Subsonic, or Jellyfin server when you want to stream or download tracks for offline listening. The setup guide asks for music access, lets you leave folders out and sign in to a server, then scans your songs; you can restore an existing backup from the same screen. On a computer it asks for your music folders and scans them. Online metadata lookups stay off until you turn them on.

OpenPlayer keeps to open-source components and leaves out proprietary cloud, tracking, and billing SDKs (such as Telegram, NetEase, QQ Music, Google Drive, Gemini, Cast, Play Store billing, Firebase, Crashlytics, and Google Play Services).

| Area | Details |
| --- | --- |
| Playback | Media3 and FFmpeg engine, focused Home screen for immediate playback, gapless playback, crossfade, queue controls, shuffle, repeat, sleep timer, external file playback |
| Library | Scans MP3, FLAC, AAC, OGG, WAV, and M4A by song, album, artist, genre, or folder, with playlists, favorites, listening stats, and tag editing |
| Self-hosted | Navidrome/Subsonic and Jellyfin login, sync, streaming, cover art, and app-private offline downloads |
| Lyrics | Reads embedded lyrics and local `.lrc` files, imports or edits lyrics, and optionally searches LRCLIB |
| Artwork and tags | Extracts colors from album covers, fetches artist photos from Deezer when enabled, and matches track IDs on MusicBrainz on request |
| Backup & setup | Setup guide with direct backup restore; exports and restores settings, playlists, favorites, lyrics, and listening history |
| Look and speed | Light/Dark expressive theme with a Home sun/moon toggle, circular reveal, and synced Android splash screen; shared-element container transitions; bundled Android baseline/startup profiles; and a Windows desktop companion build with class-cache startup |
| Diagnostics & updates | Opt-in local crash and diagnostic logs (redacted on-device, never uploaded automatically) and optional GitHub Releases self-update on GitHub APK builds |

## Online Services

Network features are separated from local playback so the app never contacts outside servers unasked.

| Service | Purpose | Default |
| --- | --- | --- |
| Navidrome / Subsonic | Sync, stream, and download from your own server | Off until you sign in |
| Jellyfin | Sync, stream, and download from your own server | Off until you sign in |
| MusicBrainz | Match recording, release, and artist IDs for a track | Runs only when you tap Lookup |
| LRCLIB | Search online lyrics when local or embedded lyrics are missing | Off |
| Deezer | Download missing artist photos and cache them on your phone | Off |

You can turn LRCLIB and Deezer on or off anytime under `Settings > Music Management > Optional online services`.

## Download

Requires **Android 11 or newer** (API 30+).

1. Open [GitHub Releases](https://github.com/raghavsatyadev/OpenPlayer/releases/latest) and download the APK for your phone:
   - **`arm64-v8a`**: fits almost all modern phones.
   - **`armeabi-v7a`**: for older 32-bit phones.
2. Open the downloaded APK on your phone to install it.

Stable releases use tags like `v1.2.3`, while preview builds use `v1.2.3-alpha.N`. Both share the same signing key, so you can switch between them in `Settings > Updates` without uninstalling.

- **Package name / Obtainium ID:** `io.github.raghavsatyadev.openplayer` (turn on "Include prereleases" in Obtainium if you want alpha updates).

<details>
<summary>For developers</summary>

### Project Structure

```text
composeApp/          Shared Compose Multiplatform module (commonMain, androidMain, jvmMain)
androidCMP/          Android app entry point, signing, build types, baseline profiles
desktopCMP/          Desktop app entry point
baselineprofile/     Macrobenchmark and baseline profile generation
```

Inside `composeApp/src/`:
- `data/`: Room 3 database, repositories, DataStore preferences, Media3 services, workers
- `di/`: Koin dependency injection modules
- `presentation/`: Compose screens, player sheets, navigation, ViewModels
- `ui/`: Material 3 Expressive theme, variable typography, and Glance home-screen widgets
- `utils/`: Audio metadata, artwork, and platform helpers

### Tech Stack

| Area | Technology |
| --- | --- |
| Language | Kotlin Multiplatform |
| UI & Design | Compose Multiplatform, Material 3 Expressive, Google Sans Flex |
| Playback | AndroidX Media3, ExoPlayer, FFmpeg |
| Storage | Room 3, DataStore |
| DI & Async | Koin, Coroutines, WorkManager |
| Networking & Images | Ktor / Retrofit, OkHttp, Coil 3 |
| Metadata | TagLib |

### AI Agent Settings

Every app setting can be read or updated as a single JSON file over `adb`. See [docs/agent-settings.md](docs/agent-settings.md).

</details>

## Credits

OpenPlayer is a fork of [PixelPlayerOSS](https://github.com/PixelPlayerHQ/PixelPlayerOSS) by [lostf1sh](https://github.com/lostf1sh), originally created by Theo Vilardo, with the logo designed by [Aureal](https://github.com/NPSummers).

## Support

My apps and tools are free and open source. If one saves you time, you can support the work:

| India (UPI) | International (GitHub Sponsors) |
| :---: | :---: |
| <a href="https://raghavsatyadev.github.io/donate/"><img src="https://raghavsatyadev.github.io/donate/upi-qr.png" width="136" alt="UPI QR code for satyadev@goaxb" /></a><br />`satyadev@goaxb` · [Open donate page](https://raghavsatyadev.github.io/donate/) | [![Sponsor on GitHub](https://img.shields.io/badge/Sponsor_on_GitHub-raghavsatyadev-1b6b46?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/raghavsatyadev)<br />One-time or monthly via GitHub Sponsors |

## License

OpenPlayer is licensed under the [GNU General Public License v3.0](LICENSE) (`SPDX-License-Identifier: GPL-3.0-or-later`).

```text
OpenPlayer
Copyright (C) 2026 Theo Vilardo

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
```

Distributed APKs include third-party components under their own licenses. In particular, the FFmpeg decoder dependency `org.jellyfin.media3:media3-ffmpeg-decoder` is GPL-3.0; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
