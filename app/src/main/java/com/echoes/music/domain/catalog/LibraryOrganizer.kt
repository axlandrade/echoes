package com.echoes.music.domain.catalog

import com.echoes.music.domain.model.Album
import com.echoes.music.domain.model.Artist
import com.echoes.music.domain.model.MusicFolder
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.Track
import java.util.Locale

/**
 * Pure domain organizer for filtering, sorting, and grouping local audio tracks
 * into Songs, Albums, Artists, and Folders.
 */
object LibraryOrganizer {

    private val SUPPORTED_MIME_TYPES = setOf(
        "audio/mpeg",
        "audio/mp3",
        "audio/flac",
        "audio/x-flac",
        "audio/mp4",
        "audio/x-m4a",
        "audio/m4a",
        "audio/aac",
        "audio/wav",
        "audio/x-wav",
        "audio/vnd.wave",
        "audio/ogg",
        "application/ogg",
        "audio/vorbis"
    )

    private val SUPPORTED_EXTENSIONS = setOf(
        "mp3",
        "flac",
        "m4a",
        "aac",
        "wav",
        "ogg",
        "oga"
    )

    fun isSupportedAudioFormat(mimeType: String?, displayNameOrPath: String?): Boolean {
        val normalizedMime = mimeType?.trim()?.lowercase(Locale.ROOT)
        if (normalizedMime != null && normalizedMime in SUPPORTED_MIME_TYPES) {
            return true
        }
        val extension = displayNameOrPath
            ?.substringAfterLast('.', missingDelimiterValue = "")
            ?.trim()
            ?.lowercase(Locale.ROOT)
        return !extension.isNullOrEmpty() && extension in SUPPORTED_EXTENSIONS
    }

    /**
     * Resolves a human-readable folder name and normalized folder path from either
     * Android 10+ RELATIVE_PATH (e.g. "Music/Atmospheric/") or legacy DATA path.
     */
    fun extractFolderInfo(relativePath: String?, legacyDataPath: String?): Pair<String, String> {
        val cleanedRelative = relativePath
            ?.replace('\\', '/')
            ?.trim('/')
            ?.takeIf { it.isNotBlank() }

        if (cleanedRelative != null) {
            val folderName = cleanedRelative.substringAfterLast('/')
                .ifBlank { cleanedRelative }
            return folderName to cleanedRelative
        }

        val cleanedLegacy = legacyDataPath
            ?.replace('\\', '/')
            ?.substringBeforeLast('/', missingDelimiterValue = "")
            ?.trimEnd('/')
            ?.takeIf { it.isNotBlank() }

        if (cleanedLegacy != null) {
            val folderName = cleanedLegacy.substringAfterLast('/')
                .ifBlank { "Internal storage" }
            return folderName to cleanedLegacy
        }

        return "Music" to "Music"
    }

    fun normalizeMetadata(rawValue: String?, fallback: String): String {
        val trimmed = rawValue?.trim().orEmpty()
        return if (trimmed.isEmpty() || trimmed.equals("<unknown>", ignoreCase = true)) {
            fallback
        } else {
            trimmed
        }
    }

    fun filterAndSortTracks(
        tracks: List<Track>,
        query: String,
        sortOrder: SortOrder
    ): List<Track> {
        val normalizedQuery = query.trim()
        val filtered = if (normalizedQuery.isEmpty()) {
            tracks
        } else {
            tracks.filter { track ->
                track.title.contains(normalizedQuery, ignoreCase = true) ||
                    track.artist.contains(normalizedQuery, ignoreCase = true) ||
                    track.album.contains(normalizedQuery, ignoreCase = true)
            }
        }

        return when (sortOrder) {
            SortOrder.TITLE_ASC -> filtered.sortedWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            )
            SortOrder.DATE_ADDED_DESC -> filtered.sortedWith(
                compareByDescending<Track> { it.dateAddedEpochSeconds }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            )
            SortOrder.ALBUM_ORDER -> filtered.sortedWith(ALBUM_ORDER_COMPARATOR)
        }
    }

    /**
     * Album order: albums A–Z (then album id to keep same-named albums apart), and inside each
     * album disc number ascending → track number ascending, falling back to title A–Z when tags
     * are missing (untagged tracks are placed after tagged ones).
     */
    val ALBUM_ORDER_COMPARATOR: Comparator<Track> =
        compareBy<Track, String>(String.CASE_INSENSITIVE_ORDER) { it.album }
            .thenBy { it.albumId }
            .then(TRACK_POSITION_COMPARATOR)

    /** Orders tracks belonging to the same album by disc → track, with an alphabetical fallback. */
    val TRACK_POSITION_COMPARATOR: Comparator<Track>
        get() = compareBy<Track> { if (it.discNumber > 0) it.discNumber else Int.MAX_VALUE }
            .thenBy { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }

    fun sortByAlbumPosition(tracks: List<Track>): List<Track> =
        tracks.sortedWith(TRACK_POSITION_COMPARATOR)

    /**
     * Hides tracks stored in [excludedFolders] or shorter than [minDurationMs]
     * (voice notes, messaging app audio, ringtones). A [minDurationMs] of 0 disables the check.
     */
    fun applyLibraryFilters(
        tracks: List<Track>,
        excludedFolders: Set<String>,
        minDurationMs: Long
    ): List<Track> {
        if (excludedFolders.isEmpty() && minDurationMs <= 0L) return tracks
        return tracks.filter { track ->
            track.folderPath !in excludedFolders &&
                (minDurationMs <= 0L || track.durationMs >= minDurationMs)
        }
    }

    /**
     * Decodes Android's MediaStore TRACK column, which uses the `DTTT` format: the thousands
     * digit is the disc number and the last three digits are the track (e.g. 2003 = disc 2,
     * track 3). Explicit DISC_NUMBER / CD_TRACK_NUMBER tags (Android 11+, e.g. "2/3") take
     * precedence when present.
     *
     * @return a pair of (discNumber, trackNumber); 0 means unknown.
     */
    fun decodeTrackPosition(
        rawTrack: Int?,
        discNumberTag: String? = null,
        cdTrackNumberTag: String? = null
    ): Pair<Int, Int> {
        val raw = (rawTrack ?: 0).coerceAtLeast(0)
        var disc = if (raw >= 1000) raw / 1000 else 0
        var track = raw % 1000

        val explicitDisc = parseLeadingNumber(discNumberTag)
        if (explicitDisc > 0) disc = explicitDisc

        if (track == 0) {
            track = parseLeadingNumber(cdTrackNumberTag)
        }
        return disc to track
    }

    /** Parses the leading integer of tags such as "3", "03/12" or " 2 " (0 if absent). */
    fun parseLeadingNumber(raw: String?): Int {
        val digits = raw?.trim()?.takeWhile { it.isDigit() }.orEmpty()
        return digits.toIntOrNull()?.coerceAtLeast(0) ?: 0
    }

    fun groupAlbums(tracks: List<Track>, sortOrder: SortOrder = SortOrder.TITLE_ASC): List<Album> {
        val albums = tracks
            .groupBy { it.albumId to it.album.lowercase(Locale.ROOT) }
            .map { (_, albumTracks) ->
                val representative = albumTracks.first()
                Album(
                    id = representative.albumId,
                    title = representative.album,
                    artist = representative.artist,
                    albumArtUri = albumTracks.firstNotNullOfOrNull { it.albumArtUri },
                    trackCount = albumTracks.size
                )
            }

        return when (sortOrder) {
            SortOrder.TITLE_ASC, SortOrder.ALBUM_ORDER -> albums.sortedWith(
                compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }
            )
            SortOrder.DATE_ADDED_DESC -> {
                val latestByAlbum = tracks
                    .groupBy { it.albumId }
                    .mapValues { (_, list) -> list.maxOfOrNull { it.dateAddedEpochSeconds } ?: 0L }
                albums.sortedWith(
                    compareByDescending<Album> { latestByAlbum[it.id] ?: 0L }
                        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
                )
            }
        }
    }

    fun groupArtists(tracks: List<Track>): List<Artist> {
        return tracks
            .groupBy { it.artist.lowercase(Locale.ROOT) }
            .map { (_, artistTracks) ->
                val representative = artistTracks.first()
                Artist(
                    id = representative.artistId,
                    name = representative.artist,
                    albumCount = artistTracks.map { it.album.lowercase(Locale.ROOT) }.distinct().size,
                    trackCount = artistTracks.size
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }

    fun groupFolders(tracks: List<Track>): List<MusicFolder> {
        return tracks
            .groupBy { it.folderPath }
            .map { (path, folderTracks) ->
                MusicFolder(
                    path = path,
                    name = folderTracks.first().folderName,
                    trackCount = folderTracks.size
                )
            }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }
}
