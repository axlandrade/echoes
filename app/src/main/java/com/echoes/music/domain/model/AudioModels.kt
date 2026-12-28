package com.echoes.music.domain.model

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val artistId: Long,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: String,
    val albumArtUri: String?,
    val folderName: String,
    val folderPath: String,
    val dateAddedEpochSeconds: Long,
    /** Track number within its disc (0 when the tag is missing). */
    val trackNumber: Int = 0,
    /** Disc number (0 when the tag is missing). */
    val discNumber: Int = 0
)

data class Album(
    val id: Long,
    val title: String,
    val artist: String,
    val albumArtUri: String?,
    val trackCount: Int
)

data class Artist(
    val id: Long,
    val name: String,
    val albumCount: Int,
    val trackCount: Int
)

data class MusicFolder(
    val path: String,
    val name: String,
    val trackCount: Int
)

enum class SortOrder {
    TITLE_ASC,
    DATE_ADDED_DESC,
    /** Albums A–Z, then disc number ascending, then track number ascending. */
    ALBUM_ORDER
}
