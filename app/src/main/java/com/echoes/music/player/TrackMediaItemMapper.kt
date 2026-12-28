package com.echoes.music.player

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.echoes.music.domain.model.Track

/**
 * Converts between domain [Track] objects and Media3 [MediaItem] instances,
 * preserving local content URIs across Binder IPC via [MediaItem.RequestMetadata]
 * and embedding full domain metadata in [MediaMetadata.extras].
 */
object TrackMediaItemMapper {

    private const val EXTRA_TRACK_ID = "echoes.extra.TRACK_ID"
    private const val EXTRA_ARTIST_ID = "echoes.extra.ARTIST_ID"
    private const val EXTRA_ALBUM_ID = "echoes.extra.ALBUM_ID"
    private const val EXTRA_DURATION_MS = "echoes.extra.DURATION_MS"
    private const val EXTRA_CONTENT_URI = "echoes.extra.CONTENT_URI"
    private const val EXTRA_ALBUM_ART_URI = "echoes.extra.ALBUM_ART_URI"
    private const val EXTRA_FOLDER_NAME = "echoes.extra.FOLDER_NAME"
    private const val EXTRA_FOLDER_PATH = "echoes.extra.FOLDER_PATH"
    private const val EXTRA_DATE_ADDED = "echoes.extra.DATE_ADDED"
    private const val EXTRA_TRACK_NUMBER = "echoes.extra.TRACK_NUMBER"
    private const val EXTRA_DISC_NUMBER = "echoes.extra.DISC_NUMBER"

    fun toMediaItem(track: Track): MediaItem {
        val contentUri = Uri.parse(track.contentUri)
        val artworkUri = track.albumArtUri?.let(Uri::parse)

        val extras = Bundle().apply {
            putLong(EXTRA_TRACK_ID, track.id)
            putLong(EXTRA_ARTIST_ID, track.artistId)
            putLong(EXTRA_ALBUM_ID, track.albumId)
            putLong(EXTRA_DURATION_MS, track.durationMs)
            putString(EXTRA_CONTENT_URI, track.contentUri)
            putString(EXTRA_ALBUM_ART_URI, track.albumArtUri)
            putString(EXTRA_FOLDER_NAME, track.folderName)
            putString(EXTRA_FOLDER_PATH, track.folderPath)
            putLong(EXTRA_DATE_ADDED, track.dateAddedEpochSeconds)
            putInt(EXTRA_TRACK_NUMBER, track.trackNumber)
            putInt(EXTRA_DISC_NUMBER, track.discNumber)
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .setArtworkUri(artworkUri)
            .setIsPlayable(true)
            .setIsBrowsable(false)
            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
            .setExtras(extras)
            .build()

        val requestMetadata = MediaItem.RequestMetadata.Builder()
            .setMediaUri(contentUri)
            .build()

        return MediaItem.Builder()
            .setMediaId(track.id.toString())
            .setUri(contentUri)
            .setRequestMetadata(requestMetadata)
            .setMediaMetadata(metadata)
            .build()
    }

    fun fromMediaItem(mediaItem: MediaItem): Track? {
        val metadata = mediaItem.mediaMetadata
        val extras = metadata.extras

        val contentUriString = extras?.getString(EXTRA_CONTENT_URI)
            ?: mediaItem.localConfiguration?.uri?.toString()
            ?: mediaItem.requestMetadata.mediaUri?.toString()
            ?: return null

        val id = extras?.getLong(EXTRA_TRACK_ID)
            ?: mediaItem.mediaId.toLongOrNull()
            ?: 0L

        val albumArtUriString = extras?.getString(EXTRA_ALBUM_ART_URI)
            ?: metadata.artworkUri?.toString()

        return Track(
            id = id,
            title = metadata.title?.toString().orEmpty().ifBlank { "Untitled track" },
            artist = metadata.artist?.toString().orEmpty().ifBlank { "Unknown artist" },
            artistId = extras?.getLong(EXTRA_ARTIST_ID) ?: 0L,
            album = metadata.albumTitle?.toString().orEmpty().ifBlank { "Unknown album" },
            albumId = extras?.getLong(EXTRA_ALBUM_ID) ?: 0L,
            durationMs = extras?.getLong(EXTRA_DURATION_MS) ?: 0L,
            contentUri = contentUriString,
            albumArtUri = albumArtUriString,
            folderName = extras?.getString(EXTRA_FOLDER_NAME).orEmpty().ifBlank { "Music" },
            folderPath = extras?.getString(EXTRA_FOLDER_PATH).orEmpty().ifBlank { "Music" },
            dateAddedEpochSeconds = extras?.getLong(EXTRA_DATE_ADDED) ?: 0L,
            trackNumber = extras?.getInt(EXTRA_TRACK_NUMBER) ?: 0,
            discNumber = extras?.getInt(EXTRA_DISC_NUMBER) ?: 0
        )
    }
}
