package io.github.raghavsatyadev.openplayer.data.genre

import io.github.raghavsatyadev.openplayer.data.database.GenreFillDao
import io.github.raghavsatyadev.openplayer.data.database.GenreLookupCacheEntity
import io.github.raghavsatyadev.openplayer.data.image.online.FolderArtists
import io.github.raghavsatyadev.openplayer.data.playlist.ArtistGenreLoader
import io.github.raghavsatyadev.openplayer.data.preferences.OnlineGenrePreferences
import io.github.raghavsatyadev.openplayer.utils.GenreParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import co.touchlab.kermit.Logger

/**
 * Gives local songs whose files carry no genre one, without touching the files:
 * 1. a genre found online earlier for the same album (kept in the lookup cache, so rescans
 *    restore it without the network);
 * 2. the bundled artist table (offline);
 * 3. if the user turned it on, an online lookup in the background ([GenreLookupWorker]).
 * Songs with a genre tag and songs whose genre the user edited are never changed.
 */
class GenreFiller(
    private val dao: GenreFillDao,
    private val artistGenres: ArtistGenreLoader,
    private val preferences: OnlineGenrePreferences,
    private val lookupScheduler: GenreLookupScheduler,
) {
    /** Runs after each library sync. Returns how many songs got a genre. */
    suspend fun fillAfterSync(): Int = withContext(Dispatchers.IO) {
        val (filled, missing) = fillOffline()
        if (preferences.enabled && filled < missing) {
            lookupScheduler.enqueue(preferences.wifiOnly, replace = false)
        }
        filled
    }

    /**
     * Fills what needs no network: cached online results, then the artist table. Returns how
     * many songs got a genre and how many were missing one.
     */
    suspend fun fillOffline(): Pair<Int, Int> = withContext(Dispatchers.IO) {
        purgeFolderArtistLookups()
        val songs = missingGenreSongs()
        if (songs.isEmpty()) return@withContext 0 to 0

        val cached = cachedLookups(songs.map { it.lookupKey }.distinct())
        val table = artistGenres.load(songs.flatMapTo(HashSet()) { it.artistKeys })
        val genres = HashMap<Long, String>()
        for (song in songs) {
            val genre = cached[song.lookupKey]?.genre
                ?: song.artistKeys.firstNotNullOfOrNull { table.genreFor(it) }?.let(BroadGenre::of)
            if (genre != null) genres[song.songId] = genre
        }
        dao.setInferredGenres(genres)
        Logger.withTag(TAG).d { "Filled ${genres.size} of ${songs.size} songs with no genre" }
        genres.size to songs.size
    }

    /**
     * Drops cached lookups keyed under a folder name ("download|album"). Those rows were saved
     * before [FolderArtists] existed, so their genre (or miss) belongs to no real artist and would
     * otherwise be served to every song in that folder. Returns how many rows went.
     */
    suspend fun purgeFolderArtistLookups(): Int {
        val stale = dao.getCachedLookupKeys().filter { FolderArtists.isFolderName(it.substringBefore('|')) }
        stale.chunked(SQL_CHUNK).forEach { dao.deleteCachedLookups(it) }
        if (stale.isNotEmpty()) Logger.withTag(TAG).d { "Dropped ${stale.size} folder-name genre lookups" }
        return stale.size
    }

    /** Local, never-edited songs that still have no genre and have an artist and title to look up. */
    suspend fun missingGenreSongs(): List<GenreSongKey> =
        dao.getGenreFillCandidates(GenreParser.noGenreCharacters)
            .filter { GenreParser.split(it.genre).isEmpty() }
            .mapNotNull { GenreSongKey.of(it) }

    suspend fun cachedLookups(keys: List<String>): Map<String, GenreLookupCacheEntity> =
        keys.chunked(SQL_CHUNK).flatMap { dao.getCachedLookups(it) }.associateBy { it.lookupKey }

    private companion object {
        const val TAG = "GenreFiller"
        const val SQL_CHUNK = 900
    }
}
