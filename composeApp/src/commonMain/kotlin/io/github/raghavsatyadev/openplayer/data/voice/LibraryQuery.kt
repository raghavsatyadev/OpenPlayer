package io.github.raghavsatyadev.openplayer.data.voice

/** What kind of library item a spoken or typed request names. */
enum class QueryFocus { ANY, SONG, ARTIST, ALBUM, PLAYLIST, GENRE }

/**
 * A play request worked out from free text ("shuffle songs by Queen") and the optional
 * structured hints Google Assistant sends beside it (the `MediaStore.EXTRA_MEDIA_*` extras).
 *
 * [text] is the cleaned free text with filler words ("play", "shuffle", "songs by") removed.
 * An empty [text] with no hints means "play anything".
 */
data class LibraryQuery(
    val text: String,
    val focus: QueryFocus = QueryFocus.ANY,
    val title: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val playlist: String? = null,
    val genre: String? = null,
    val shuffle: Boolean = false,
    /** The cleaned text before kind words ("album", "songs by") were stripped; the fallback search. */
    val fullText: String = text,
) {
    val isPlayAnything: Boolean
        get() = text.isBlank() && title.isNullOrBlank() && artist.isNullOrBlank() &&
            album.isNullOrBlank() && playlist.isNullOrBlank() && genre.isNullOrBlank()

    companion object {
        // Values of MediaStore.*.ENTRY_CONTENT_TYPE, which Assistant sends as EXTRA_MEDIA_FOCUS.
        const val FOCUS_SONG = "vnd.android.cursor.item/audio"
        const val FOCUS_ARTIST = "vnd.android.cursor.item/artist"
        const val FOCUS_ALBUM = "vnd.android.cursor.item/album"
        const val FOCUS_PLAYLIST = "vnd.android.cursor.item/playlist"
        const val FOCUS_GENRE = "vnd.android.cursor.item/genre"

        private val SHUFFLE_WORDS = Regex("""\b(shuffle|shuffled|shuffling|random|randomly)\b""")
        private val LEADING_PLAY = Regex("""^(please\s+)?(play|start|put on|listen to)\s+""")
        private val TRAILING_APP = Regex("""\s+(on|in|with|using)\s+open\s*player$""")
        private val LEADING_SOME = Regex("""^(me\s+)?(some|any|all|my)\s+""")

        /**
         * Builds a [LibraryQuery] from a raw query and Assistant hints. Any argument may be null.
         */
        fun parse(
            rawQuery: String?,
            focus: String? = null,
            title: String? = null,
            artist: String? = null,
            album: String? = null,
            playlist: String? = null,
            genre: String? = null,
        ): LibraryQuery {
            var text = rawQuery.orEmpty().trim().lowercase().replace(Regex("""\s+"""), " ")
            val shuffle = SHUFFLE_WORDS.containsMatchIn(text)
            text = text.replace(SHUFFLE_WORDS, " ").replace(Regex("""\s+"""), " ").trim()
            text = text.replace(LEADING_PLAY, "").replace(TRAILING_APP, "").trim()
            text = text.replace(LEADING_SOME, "").trim()

            val fullText = text
            var parsedFocus = focusOf(focus)
            var parsedArtist = artist?.takeIf { it.isNotBlank() }
            var parsedTitle = title?.takeIf { it.isNotBlank() }

            // Spoken shapes that name the kind of item.
            val typed = Regex("""^(?:the\s+)?(song|track|album|playlist|artist|genre)\s+(.+)$""")
                .find(text)
            val ownedPlaylist = Regex("""^(.+?)\s+playlist$""").find(text)
            val byArtist = Regex("""^(?:songs|music|tracks|stuff)\s+(?:by|from)\s+(.+)$""").find(text)
            when {
                byArtist != null -> {
                    if (parsedFocus == QueryFocus.ANY) parsedFocus = QueryFocus.ARTIST
                    text = byArtist.groupValues[1]
                }
                typed != null -> {
                    val kind = when (typed.groupValues[1]) {
                        "song", "track" -> QueryFocus.SONG
                        "album" -> QueryFocus.ALBUM
                        "playlist" -> QueryFocus.PLAYLIST
                        "artist" -> QueryFocus.ARTIST
                        else -> QueryFocus.GENRE
                    }
                    if (parsedFocus == QueryFocus.ANY) parsedFocus = kind
                    text = typed.groupValues[2]
                }
                ownedPlaylist != null -> {
                    if (parsedFocus == QueryFocus.ANY) parsedFocus = QueryFocus.PLAYLIST
                    text = ownedPlaylist.groupValues[1]
                }
            }
            // "<title> by <artist>" only for songs/albums/unknown; artist names can contain "by".
            if (parsedFocus != QueryFocus.ARTIST && parsedFocus != QueryFocus.PLAYLIST &&
                parsedArtist == null
            ) {
                val idx = text.lastIndexOf(" by ")
                if (idx > 0) {
                    parsedArtist = text.substring(idx + 4).trim().takeIf { it.isNotEmpty() }
                    if (parsedTitle == null) parsedTitle = text.substring(0, idx).trim()
                }
            }
            return LibraryQuery(
                text = text.trim(),
                focus = parsedFocus,
                title = parsedTitle,
                artist = parsedArtist,
                album = album?.takeIf { it.isNotBlank() },
                playlist = playlist?.takeIf { it.isNotBlank() },
                genre = genre?.takeIf { it.isNotBlank() },
                shuffle = shuffle,
                fullText = fullText,
            )
        }

        fun focusOf(focus: String?): QueryFocus = when (focus) {
            FOCUS_SONG -> QueryFocus.SONG
            FOCUS_ARTIST -> QueryFocus.ARTIST
            FOCUS_ALBUM -> QueryFocus.ALBUM
            FOCUS_PLAYLIST -> QueryFocus.PLAYLIST
            FOCUS_GENRE -> QueryFocus.GENRE
            else -> QueryFocus.ANY
        }
    }
}
