package io.github.raghavsatyadev.openplayer.desktop.ui

import io.github.raghavsatyadev.openplayer.data.model.Song

/** Fake library data for the desktop previews. */
internal object PreviewFixtures {
  private fun song(n: Int, title: String, artist: String, album: String, ext: String = "mp3") =
    Song(
      id = "C:\\Music\\$album\\$title.$ext",
      title = title,
      artist = artist,
      artistId = artist.hashCode().toLong(),
      album = album,
      albumId = album.hashCode().toLong(),
      path = "C:\\Music\\$album\\$title.$ext",
      contentUriString = "",
      albumArtUriString = null,
      duration = 150_000L + n * 17_000L,
      trackNumber = n,
      mimeType = (if (ext == "mp4") "video/" else "audio/") + ext,
      bitrate = 320,
      sampleRate = 44_100,
    )

  val songs: List<Song> =
    listOf(
      song(1, "Northern Lights", "Aurora Fields", "Polar Nights"),
      song(2, "Tidal Glass", "Aurora Fields", "Polar Nights", "flac"),
      song(3, "Paper Lanterns", "Mira Sol", "Festival Season"),
      song(4, "Late Train Home", "The Quiet Hours", "Commuter"),
      song(5, "Saffron Skies", "Mira Sol", "Festival Season", "ogg"),
      song(6, "Static Bloom", "Neon Orchard", "Greenhouse"),
    )

  val videos: List<Song> =
    listOf(
      song(1, "Concert at the Pier", "", "Videos", "mp4"),
      song(2, "Studio Session", "", "Videos", "mp4"),
    )

  val folders: List<String> = listOf("C:\\Users\\Me\\Music", "D:\\Archive\\Live Sets")
}
