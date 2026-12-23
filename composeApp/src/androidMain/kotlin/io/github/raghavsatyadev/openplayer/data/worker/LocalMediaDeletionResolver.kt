package io.github.raghavsatyadev.openplayer.data.worker

import android.content.ContentResolver
import android.content.Context
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.MediaStore
import co.touchlab.kermit.Logger
import io.github.raghavsatyadev.openplayer.data.database.SongIdAndPath
import io.github.raghavsatyadev.openplayer.data.video.VideoLibraryIdSnapshot
import io.github.raghavsatyadev.openplayer.data.video.VideoSongs
import io.github.raghavsatyadev.openplayer.utils.DirectoryRuleResolver
import io.github.raghavsatyadev.openplayer.utils.buildLocalAudioSelection
import java.io.File
import java.util.Locale

internal class MediaStoreUnavailableException(message: String) : IllegalStateException(message)

internal data class MediaStoreIdSnapshot(
    val visibleIds: Set<Long>,
    val allPresentIds: Set<Long>,
    val visibleIdByPath: Map<String, Long> = emptyMap(),
)

internal data class LocalDeletionPartition(
    val trulyDeletedIds: List<Long>,
    val hiddenIds: List<Long>,
    val reindexedIdMap: Map<Long, Long> = emptyMap(),
    val skippedUnmountedCount: Int,
    val skippedUnavailableVideoCount: Int,
    val skippedExistingOnDiskCount: Int = 0,
    val skippedEmptySnapshot: Boolean,
)

private val MIDI_MIME_TYPES = setOf(
    "audio/midi",
    "audio/x-midi",
    "audio/sp-midi",
    "audio/x-mid",
)

private fun isMidiAudio(mimeType: String?, filePath: String?): Boolean {
    if (mimeType != null && mimeType.lowercase(Locale.ROOT) in MIDI_MIME_TYPES) return true
    if (filePath != null) {
        val lower = filePath.lowercase(Locale.ROOT)
        if (lower.endsWith(".mid") || lower.endsWith(".midi")) return true
    }
    return false
}

/**
 * Queries MediaStore audio IDs in a single pass, separating all present tracks from tracks
 * visible under the current duration and folder rules. Throws [MediaStoreUnavailableException]
 * if MediaStore returns a null cursor so the worker retries instead of wiping the library.
 */
internal fun fetchMediaStoreAudioIdSnapshot(
    contentResolver: ContentResolver,
    directoryResolver: DirectoryRuleResolver,
    minSongDurationMs: Int,
): MediaStoreIdSnapshot {
    val visibleIds = HashSet<Long>()
    val allPresentIds = HashSet<Long>()
    val visibleIdByPath = HashMap<String, Long>()
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.DATA,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.MIME_TYPE,
    )
    val (selection, selectionArgs) = buildLocalAudioSelection(minDurationMs = 0)

    val cursor = contentResolver.query(
        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
        projection,
        selection,
        selectionArgs,
        null,
    ) ?: throw MediaStoreUnavailableException("MediaStore audio query returned null cursor")

    cursor.use {
        val idCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val dataCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
        val durationCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val mimeCol = it.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
        while (it.moveToNext()) {
            val id = it.getLong(idCol)
            allPresentIds.add(id)

            val data = it.getString(dataCol)
            val mime = if (mimeCol >= 0) it.getString(mimeCol) else null
            val duration = it.getLong(durationCol)
            if (duration < minSongDurationMs && !isMidiAudio(mime, data)) continue

            if (data != null) {
                val parentPath = File(data).parent
                if (parentPath != null && directoryResolver.isBlocked(File(parentPath).absolutePath)) {
                    continue
                }
            }
            visibleIds.add(id)
            if (!data.isNullOrBlank()) {
                visibleIdByPath[data] = id
            }
        }
    }

    return MediaStoreIdSnapshot(
        visibleIds = visibleIds,
        allPresentIds = allPresentIds,
        visibleIdByPath = visibleIdByPath,
    )
}

/**
 * Partitions local DB rows into genuinely deleted files vs deliberately hidden files,
 * while ensuring that:
 * - an empty audio or video MediaStore snapshot while the DB still has rows of that type never deletes,
 * - a missing or partial video permission or unreadable video cursor ([videoSnapshot] == null) never deletes video rows,
 * - any row on an unmounted/ejected storage volume or whose file still exists on disk is never deleted,
 * - any row whose file was reindexed under a new visible MediaStore ID is queued for metadata migration.
 */
internal fun partitionLocalDeletions(
    context: Context,
    localSongs: List<SongIdAndPath>,
    audioSnapshot: MediaStoreIdSnapshot,
    videoSnapshot: VideoLibraryIdSnapshot?,
): LocalDeletionPartition {
    if (localSongs.isEmpty()) {
        return LocalDeletionPartition(
            trulyDeletedIds = emptyList(),
            hiddenIds = emptyList(),
            reindexedIdMap = emptyMap(),
            skippedUnmountedCount = 0,
            skippedUnavailableVideoCount = 0,
            skippedExistingOnDiskCount = 0,
            skippedEmptySnapshot = false,
        )
    }

    val (videoSongs, audioSongs) = localSongs.partition {
        VideoSongs.isVideoContentUri(it.contentUriString)
    }

    val volumeChecker = MountedVolumeChecker.from(context)
    val trulyDeletedIds = ArrayList<Long>()
    val hiddenIds = ArrayList<Long>()
    val reindexedIdMap = LinkedHashMap<Long, Long>()
    var skippedUnmounted = 0
    var skippedUnavailableVideo = 0
    var skippedExistingOnDisk = 0
    var skippedEmptySnapshot = false

    if (audioSongs.isNotEmpty()) {
        if (audioSnapshot.allPresentIds.isEmpty()) {
            Logger.withTag("LocalMediaDeletion").w {
                "MediaStore audio returned 0 items while DB has ${audioSongs.size} local audio songs; skipping audio deletions this run."
            }
            skippedEmptySnapshot = true
        } else {
            for (song in audioSongs) {
                if (song.id in audioSnapshot.visibleIds) continue
                if (volumeChecker.isOnUnmountedVolume(song.filePath)) {
                    skippedUnmounted++
                    continue
                }
                if (song.id in audioSnapshot.allPresentIds) {
                    hiddenIds.add(song.id)
                } else {
                    val reindexedId = song.filePath.takeIf { it.isNotBlank() }
                        ?.let { audioSnapshot.visibleIdByPath[it] }
                    if (reindexedId != null && reindexedId != song.id) {
                        reindexedIdMap[song.id] = reindexedId
                    } else if (song.filePath.isNotBlank() && File(song.filePath).exists()) {
                        skippedExistingOnDisk++
                    } else {
                        trulyDeletedIds.add(song.id)
                    }
                }
            }
        }
    }

    if (videoSongs.isNotEmpty()) {
        if (videoSnapshot == null) {
            Logger.withTag("LocalMediaDeletion").w {
                "Video MediaStore unavailable or permission missing while DB has ${videoSongs.size} video songs; skipping video deletions this run."
            }
            skippedUnavailableVideo = videoSongs.size
        } else if (videoSnapshot.allPresentIds.isEmpty()) {
            Logger.withTag("LocalMediaDeletion").w {
                "MediaStore video returned 0 items while DB has ${videoSongs.size} video songs; skipping video deletions this run."
            }
            skippedEmptySnapshot = true
        } else {
            for (song in videoSongs) {
                if (song.id in videoSnapshot.visibleIds) continue
                if (volumeChecker.isOnUnmountedVolume(song.filePath)) {
                    skippedUnmounted++
                    continue
                }
                if (song.id in videoSnapshot.allPresentIds) {
                    hiddenIds.add(song.id)
                } else {
                    val reindexedId = song.filePath.takeIf { it.isNotBlank() }
                        ?.let { videoSnapshot.visibleIdByPath[it] }
                    if (reindexedId != null && reindexedId != song.id) {
                        reindexedIdMap[song.id] = reindexedId
                    } else if (song.filePath.isNotBlank() && File(song.filePath).exists()) {
                        skippedExistingOnDisk++
                    } else {
                        trulyDeletedIds.add(song.id)
                    }
                }
            }
        }
    }

    return LocalDeletionPartition(
        trulyDeletedIds = trulyDeletedIds,
        hiddenIds = hiddenIds,
        reindexedIdMap = reindexedIdMap,
        skippedUnmountedCount = skippedUnmounted,
        skippedUnavailableVideoCount = skippedUnavailableVideo,
        skippedExistingOnDiskCount = skippedExistingOnDisk,
        skippedEmptySnapshot = skippedEmptySnapshot,
    )
}

private class MountedVolumeChecker(
    private val mountedRoots: List<String>,
    private val unmountedRoots: List<String>,
) {
    fun isOnUnmountedVolume(filePath: String): Boolean {
        if (filePath.isBlank()) return false
        if (mountedRoots.any { matchesRoot(filePath, it) }) return false
        if (unmountedRoots.any { matchesRoot(filePath, it) }) return true
        // Ejected removable volumes disappear from StorageManager.storageVolumes while
        // still having /storage/<UUID>/... paths (distinct from /storage/emulated/...).
        return filePath.startsWith("/storage/") && !filePath.startsWith("/storage/emulated/")
    }

    private fun matchesRoot(path: String, root: String): Boolean {
        if (root.isEmpty()) return false
        return path == root || path.startsWith("$root/")
    }

    companion object {
        fun from(context: Context): MountedVolumeChecker {
            val storageManager = context.getSystemService(StorageManager::class.java)
                ?: return MountedVolumeChecker(emptyList(), emptyList())
            val mounted = ArrayList<String>()
            val unmounted = ArrayList<String>()
            for (volume in storageManager.storageVolumes) {
                val root = volume.directory?.absolutePath?.trimEnd('/') ?: continue
                val isMounted = volume.state == Environment.MEDIA_MOUNTED ||
                    volume.state == Environment.MEDIA_MOUNTED_READ_ONLY
                if (isMounted) mounted.add(root) else unmounted.add(root)
            }
            return MountedVolumeChecker(mounted, unmounted)
        }
    }
}
