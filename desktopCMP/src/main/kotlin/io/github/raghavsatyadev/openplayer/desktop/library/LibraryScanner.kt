package io.github.raghavsatyadev.openplayer.desktop.library

import io.github.raghavsatyadev.openplayer.data.model.Song
import io.github.raghavsatyadev.openplayer.data.model.SortOption
import java.io.File
import java.io.IOException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.jaudiotagger.audio.AudioFileIO
import org.jaudiotagger.tag.FieldKey

/** File types the desktop library lists, and the ones the built-in player decodes. */
internal object MediaFormats {
  val audio = setOf("mp3", "flac", "ogg", "oga", "wav", "aif", "aiff", "au", "m4a", "aac", "opus", "wma")
  val video = setOf("mp4", "mkv", "webm", "avi", "mov", "wmv", "m4v", "flv", "ts", "3gp")

  /** Decoded in-app through JavaSound and the pure-Java decoders; the rest open in the system player. */
  val playable = setOf("mp3", "flac", "ogg", "oga", "wav", "aif", "aiff", "au")

  fun extension(path: String): String = path.substringAfterLast('.', "").lowercase()
}

internal val Song.isVideo: Boolean get() = mimeType?.startsWith("video/") == true
internal val Song.isPlayableInApp: Boolean get() = MediaFormats.extension(path) in MediaFormats.playable
internal val Song.folderPath: String get() = File(path).parent.orEmpty()

/**
 * Walks the library folders and turns audio and video files into shared [Song] models. Emits the
 * file list first (names only, so the library shows at once), then again with tags read.
 */
internal class LibraryScanner {
  /** jaudiotagger logs every unusual frame through java.util.logging; held so JUL keeps the level. */
  private val tagLogger = Logger.getLogger("org.jaudiotagger").apply { level = Level.OFF }

  fun scan(folders: List<String>): Flow<List<Song>> =
    flow {
        val files = folders.flatMap { walk(File(it)) }.distinctBy { it.absolutePath }
        val basic = files.map(::basicSong)
        emit(basic)
        val tagged = ArrayList<Song>(basic.size)
        basic.forEachIndexed { index, song ->
          currentCoroutineContext().ensureActive()
          tagged += if (song.isVideo) song else readTags(song)
          if ((index + 1) % TAG_BATCH == 0) emit(tagged + basic.drop(tagged.size))
        }
        emit(tagged.toList())
      }
      .flowOn(Dispatchers.IO)

  /**
   * Collects media under [root], skipping hidden folders and anything it can't read (Windows'
   * access-denied junctions, `System Volume Information`) instead of giving up on the whole root.
   */
  private fun walk(root: File): List<File> {
    if (!root.isDirectory) return emptyList()
    val rootPath = root.toPath()
    val found = ArrayList<File>()
    val visitor =
      object : SimpleFileVisitor<Path>() {
        override fun preVisitDirectory(dir: Path, attrs: BasicFileAttributes): FileVisitResult =
          if (dir != rootPath && isHiddenSafe(dir)) FileVisitResult.SKIP_SUBTREE else FileVisitResult.CONTINUE

        override fun visitFile(file: Path, attrs: BasicFileAttributes): FileVisitResult {
          if (attrs.isRegularFile && !isHiddenSafe(file) && isMedia(file)) found += file.toFile()
          return FileVisitResult.CONTINUE
        }

        override fun visitFileFailed(file: Path, exc: IOException): FileVisitResult = FileVisitResult.CONTINUE
      }
    runCatching { Files.walkFileTree(rootPath, emptySet(), MAX_DEPTH, visitor) }
    return found
  }

  private fun isHiddenSafe(path: Path) = runCatching { Files.isHidden(path) }.getOrDefault(false)

  private fun isMedia(path: Path): Boolean {
    val ext = MediaFormats.extension(path.fileName.toString())
    return ext in MediaFormats.audio || ext in MediaFormats.video
  }

  private fun basicSong(file: File): Song {
    val ext = MediaFormats.extension(file.name)
    val kind = if (ext in MediaFormats.video) "video" else "audio"
    return Song(
      id = file.absolutePath,
      title = file.nameWithoutExtension,
      artist = "",
      artistId = 0L,
      album = file.parentFile?.name.orEmpty(),
      albumId = file.parent.orEmpty().hashCode().toLong(),
      path = file.absolutePath,
      contentUriString = file.toURI().toString(),
      albumArtUriString = null,
      duration = 0L,
      dateAdded = file.lastModified(),
      dateModified = file.lastModified(),
      mimeType = "$kind/$ext",
      bitrate = null,
      sampleRate = null,
    )
  }

  private fun readTags(song: Song): Song =
    runCatching {
        val audio = AudioFileIO.read(File(song.path))
        val header = audio.audioHeader
        val tag = audio.tag
        fun field(key: FieldKey) = tag?.let { runCatching { it.getFirst(key) }.getOrNull() }?.trim().orEmpty()
        val artist = field(FieldKey.ARTIST)
        val album = field(FieldKey.ALBUM)
        song.copy(
          title = field(FieldKey.TITLE).ifBlank { song.title },
          artist = artist,
          artistId = artist.lowercase().hashCode().toLong(),
          album = album.ifBlank { song.album },
          albumId = album.ifBlank { song.album }.lowercase().hashCode().toLong(),
          albumArtist = field(FieldKey.ALBUM_ARTIST).ifBlank { null },
          duration = (header.preciseTrackLength * 1000).toLong(),
          genre = field(FieldKey.GENRE).ifBlank { null },
          trackNumber = field(FieldKey.TRACK).substringBefore('/').toIntOrNull() ?: 0,
          year = field(FieldKey.YEAR).take(4).toIntOrNull() ?: 0,
          bitrate = header.bitRateAsNumber.toInt(),
          sampleRate = header.sampleRateAsNumber,
        )
      }
      .getOrDefault(song)

  private companion object {
    const val MAX_DEPTH = 16
    const val TAG_BATCH = 200
  }
}

/** Filters [songs] by [query] (title, artist, album) and orders them by [sort]. */
internal fun filterAndSort(songs: List<Song>, query: String, sort: SortOption): List<Song> {
  val q = query.trim()
  val filtered =
    if (q.isEmpty()) songs
    else songs.filter {
      it.title.contains(q, ignoreCase = true) ||
        it.artist.contains(q, ignoreCase = true) ||
        it.album.contains(q, ignoreCase = true)
    }
  val byTitle = compareBy<Song, String>(String.CASE_INSENSITIVE_ORDER) { it.title }
  val comparator: Comparator<Song> =
    when (sort) {
      SortOption.SongTitleZA -> byTitle.reversed()
      SortOption.SongArtist ->
        compareBy<Song, String>(String.CASE_INSENSITIVE_ORDER) { it.artist }.then(byTitle)
      SortOption.SongAlbum ->
        compareBy<Song, String>(String.CASE_INSENSITIVE_ORDER) { it.album }
          .thenBy { it.trackNumber }
          .then(byTitle)
      SortOption.SongDateAdded -> compareByDescending<Song> { it.dateAdded }.then(byTitle)
      SortOption.SongDuration -> compareByDescending<Song> { it.duration }.then(byTitle)
      else -> byTitle
    }
  return filtered.sortedWith(comparator)
}
