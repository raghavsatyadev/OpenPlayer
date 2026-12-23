package io.github.raghavsatyadev.openplayer.data.database

import androidx.room3.ColumnInfo

data class SongIdAndPath(
    val id: Long,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "content_uri_string") val contentUriString: String,
)
