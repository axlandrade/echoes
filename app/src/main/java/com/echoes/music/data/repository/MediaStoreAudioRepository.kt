package com.echoes.music.data.repository

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.echoes.music.R
import com.echoes.music.domain.catalog.LibraryOrganizer
import com.echoes.music.domain.model.Track
import com.echoes.music.domain.repository.AudioLibraryRepository
import com.echoes.music.ui.permissions.AudioPermissionHelper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Queries local audio files (MP3, FLAC, M4A, WAV, OGG) from Android's [MediaStore]
 * without requiring internet access or external indexers.
 */
class MediaStoreAudioRepository(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : AudioLibraryRepository {

    private val appContext = context.applicationContext
    private val contentResolver: ContentResolver = appContext.contentResolver
    private val repositoryScope = CoroutineScope(SupervisorJob() + ioDispatcher)
    private val refreshMutex = Mutex()

    private val _tracks = MutableStateFlow<List<Track>>(emptyList())
    override val tracks: StateFlow<List<Track>> = _tracks.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    override val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var observerRegistered = false
    private val mediaObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            repositoryScope.launch {
                refreshLibrary()
            }
        }
    }

    override suspend fun refreshLibrary() {
        if (!AudioPermissionHelper.hasAudioPermission(appContext)) {
            _tracks.value = emptyList()
            return
        }

        ensureObserverRegistered()

        refreshMutex.withLock {
            _isRefreshing.value = true
            try {
                val loadedTracks = withContext(ioDispatcher) {
                    queryMediaStoreTracks()
                }
                _tracks.value = loadedTracks
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun ensureObserverRegistered() {
        if (observerRegistered) return
        runCatching {
            contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                true,
                mediaObserver
            )
            observerRegistered = true
        }
    }

    @Suppress("DEPRECATION")
    private fun queryMediaStoreTracks(): List<Track> {
        val collectionUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projectionList = mutableListOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ARTIST_ID,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.TRACK
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            projectionList.add(MediaStore.Audio.Media.RELATIVE_PATH)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            projectionList.add(MediaStore.Audio.Media.DISC_NUMBER)
            projectionList.add(MediaStore.Audio.Media.CD_TRACK_NUMBER)
        }

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        val results = mutableListOf<Track>()
        val albumArtBaseUri = Uri.parse("content://media/external/audio/albumart")

        contentResolver.query(
            collectionUri,
            projectionList.toTypedArray(),
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val displayNameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val artistIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST_ID)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val mimeTypeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
            val relativePathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
            } else {
                -1
            }
            val trackCol = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
            val discNumberCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.Audio.Media.DISC_NUMBER)
            } else {
                -1
            }
            val cdTrackNumberCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                cursor.getColumnIndex(MediaStore.Audio.Media.CD_TRACK_NUMBER)
            } else {
                -1
            }

            while (cursor.moveToNext()) {
                val displayName = cursor.getString(displayNameCol)
                val mimeType = cursor.getString(mimeTypeCol)
                val legacyDataPath = if (dataCol >= 0) cursor.getString(dataCol) else null

                if (!LibraryOrganizer.isSupportedAudioFormat(mimeType, displayName ?: legacyDataPath)) {
                    continue
                }

                val id = cursor.getLong(idCol)
                val rawTitle = cursor.getString(titleCol)
                val fallbackTitle = displayName?.substringBeforeLast('.')
                    ?: appContext.getString(R.string.unknown_track)
                val title = LibraryOrganizer.normalizeMetadata(rawTitle, fallbackTitle)
                val artist = LibraryOrganizer.normalizeMetadata(
                    cursor.getString(artistCol),
                    appContext.getString(R.string.unknown_artist)
                )
                val artistId = cursor.getLong(artistIdCol)
                val album = LibraryOrganizer.normalizeMetadata(
                    cursor.getString(albumCol),
                    appContext.getString(R.string.unknown_album)
                )
                val albumId = cursor.getLong(albumIdCol)
                val durationMs = cursor.getLong(durationCol)
                val dateAdded = cursor.getLong(dateAddedCol)
                val relativePath = if (relativePathCol >= 0) cursor.getString(relativePathCol) else null
                val (discNumber, trackNumber) = LibraryOrganizer.decodeTrackPosition(
                    rawTrack = if (trackCol >= 0 && !cursor.isNull(trackCol)) cursor.getInt(trackCol) else null,
                    discNumberTag = if (discNumberCol >= 0) cursor.getString(discNumberCol) else null,
                    cdTrackNumberTag = if (cdTrackNumberCol >= 0) cursor.getString(cdTrackNumberCol) else null
                )

                val (folderName, folderPath) = LibraryOrganizer.extractFolderInfo(
                    relativePath = relativePath,
                    legacyDataPath = legacyDataPath
                )

                val contentUri = ContentUris.withAppendedId(collectionUri, id).toString()
                val albumArtUri = if (albumId > 0L) {
                    ContentUris.withAppendedId(albumArtBaseUri, albumId).toString()
                } else {
                    null
                }

                results.add(
                    Track(
                        id = id,
                        title = title,
                        artist = artist,
                        artistId = artistId,
                        album = album,
                        albumId = albumId,
                        durationMs = durationMs,
                        contentUri = contentUri,
                        albumArtUri = albumArtUri,
                        folderName = folderName,
                        folderPath = folderPath,
                        dateAddedEpochSeconds = dateAdded,
                        trackNumber = trackNumber,
                        discNumber = discNumber
                    )
                )
            }
        }

        return results
    }
}
