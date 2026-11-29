package io.github.raghavsatyadev.openplayer.data.image.online

import io.github.raghavsatyadev.openplayer.data.history.importer.MatchFolding

/**
 * Some media scanners fill an untagged file's artist with its folder name ("WhatsApp Documents",
 * "Download", "Camera"). Those names find wrong matches online, so lookups treat them as unknown.
 * Only app, system and genre folder names are listed: a library folder named after the real artist
 * ("Music/Linkin Park") must keep working.
 */
object FolderArtists {
    private val names = setOf(
        "download", "downloads", "documents", "document", "music", "audio", "audios",
        "media", "sounds", "recordings", "recording", "call", "call recordings",
        "voice recorder", "sound recorder", "screen recordings", "camera", "dcim", "movies",
        "video", "videos", "pictures", "ringtones", "notifications", "alarms", "podcasts",
        "audiobooks", "bluetooth", "sdcard", "emulated", "telegram", "whatsapp",
        // Genre folders used as artist ("Movies/BYS/Bollywood").
        "bollywood",
    )
    private val appPrefixes = listOf("whatsapp ", "telegram ", "signal ")

    /** True when [artist] is an app or system folder name, not a performer. */
    fun isFolderName(artist: String): Boolean {
        val folded = MatchFolding.fold(artist)
        return folded in names || appPrefixes.any { folded.startsWith(it) }
    }
}
