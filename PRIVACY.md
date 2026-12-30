# Privacy Policy

OpenPlayer is local-first and does not include analytics, advertising SDKs, Firebase, Crashlytics, or Google Play Services runtime dependencies.

## Data Stored On Device

The app stores music library metadata, playlists, favorites, lyrics, preferences, playback state, artwork cache, and optional backup/restore data on the device.

## Network Access

Network features are optional and user-controlled:

- Navidrome/Subsonic and Jellyfin are used only after the user signs in to a self-hosted server. Those servers may receive the authentication, library, playback state, and play history requests needed for their protocols.
- MusicBrainz lookup runs only when the user requests enrichment for a track. The app sends that track's title and, when available, artist, album, and duration to the public MusicBrainz search API; applying a result stores the selected MusicBrainz identifiers locally.
- LRCLIB lyric lookup is used only when online lyrics are enabled.
- Offline lyrics transcription runs on the device; audio is never uploaded. The first use of a language downloads its speech model from Hugging Face (huggingface.co) after the user taps the download button.
- Deezer artist artwork lookup is used only when online artist images are enabled.
- ListenBrainz scrobbling is optional and disabled by default. It activates only after the user connects a ListenBrainz account with their own user token. While connected, the app submits listening activity (track title, artist, album, duration, listen timestamps, and MusicBrainz identifiers when available) to the configured ListenBrainz server for the playback sources the user has enabled — listenbrainz.org by default, or a user-supplied custom URL for self-hosted ListenBrainz-compatible servers such as Maloja; per-source toggles cover local files, Navidrome/Subsonic, and Jellyfin playback. Disconnecting stops submissions and deletes any queued listens. Last.fm is not supported.
- Development (debug) builds only, not the Google Play or release builds: update checks contact the GitHub Releases API (Stable and Alpha channels) when the user opens the Updates screen or taps Check, and once a day if automatic checks are enabled. Installing an update downloads the APK from GitHub. These requests carry no account or library data, only the standard request headers including the app version.

Server credentials and preferences are stored locally. The music library database (favorites, playlists, listening history and other library data) is encrypted on your device with a key protected by the Android Keystore. That key cannot leave the device, so this database is not part of Android cloud backup or device transfer. Use the backup and restore screen in the app to move it to another phone. The app does not sell or share user data.

## Files And Media

OpenPlayer requests media/file permissions to scan and play local music, read artwork, edit metadata, and export/import user backups. Optional Navidrome/Subsonic and Jellyfin downloads are stored in the app's private files area for offline playback and are excluded from Android cloud backup and device transfer.

## Crash Reports

Crash and diagnostic logs are off until you turn them on. When on, they are redacted and kept only on your device. Nothing is uploaded automatically: a bug report leaves the device only when you choose to open it as a GitHub issue, copy it or share it.

## Contact

Open a GitHub issue for privacy questions that do not contain sensitive personal data.
