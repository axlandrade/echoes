package com.echoes.music.domain.catalog

import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryOrganizerTest {

    private val sampleTracks = listOf(
        Track(
            id = 1L,
            title = "Solaris",
            artist = "Lumen Drift",
            artistId = 10L,
            album = "Horizons",
            albumId = 100L,
            durationMs = 245_000L,
            contentUri = "content://media/external/audio/media/1",
            albumArtUri = "content://media/external/audio/albumart/100",
            folderName = "Ambient",
            folderPath = "Music/Ambient",
            dateAddedEpochSeconds = 1_700_000_100L
        ),
        Track(
            id = 2L,
            title = "Midnight Echo",
            artist = "Lumen Drift",
            artistId = 10L,
            album = "Horizons",
            albumId = 100L,
            durationMs = 198_000L,
            contentUri = "content://media/external/audio/media/2",
            albumArtUri = "content://media/external/audio/albumart/100",
            folderName = "Ambient",
            folderPath = "Music/Ambient",
            dateAddedEpochSeconds = 1_700_000_500L
        ),
        Track(
            id = 3L,
            title = "Aurora Borealis",
            artist = "Nordic Pulse",
            artistId = 20L,
            album = "Polar Night",
            albumId = 200L,
            durationMs = 312_000L,
            contentUri = "content://media/external/audio/media/3",
            albumArtUri = null,
            folderName = "FLAC",
            folderPath = "Music/FLAC",
            dateAddedEpochSeconds = 1_700_000_300L
        )
    )

    @Test
    fun `isSupportedAudioFormat accepts MP3, FLAC, M4A, WAV and OGG by mime or extension`() {
        assertTrue(LibraryOrganizer.isSupportedAudioFormat("audio/mpeg", "song.mp3"))
        assertTrue(LibraryOrganizer.isSupportedAudioFormat("audio/flac", null))
        assertTrue(LibraryOrganizer.isSupportedAudioFormat("audio/mp4", "track.m4a"))
        assertTrue(LibraryOrganizer.isSupportedAudioFormat(null, "master.WAV"))
        assertTrue(LibraryOrganizer.isSupportedAudioFormat("application/ogg", "ambient.ogg"))
        assertFalse(LibraryOrganizer.isSupportedAudioFormat("video/mp4", "clip.mp4"))
        assertFalse(LibraryOrganizer.isSupportedAudioFormat(null, "playlist.m3u"))
    }

    @Test
    fun `extractFolderInfo handles Android 10 relative path and legacy data path`() {
        assertEquals(
            "Synthwave" to "Music/Synthwave",
            LibraryOrganizer.extractFolderInfo("Music/Synthwave/", null)
        )
        assertEquals(
            "Lossless" to "/storage/emulated/0/Music/Lossless",
            LibraryOrganizer.extractFolderInfo(null, "/storage/emulated/0/Music/Lossless/track.flac")
        )
    }

    @Test
    fun `normalizeMetadata replaces blank or unknown tags with fallback`() {
        assertEquals("Artista desconhecido", LibraryOrganizer.normalizeMetadata("<unknown>", "Artista desconhecido"))
        assertEquals("Artista desconhecido", LibraryOrganizer.normalizeMetadata("   ", "Artista desconhecido"))
        assertEquals("Lumen Drift", LibraryOrganizer.normalizeMetadata(" Lumen Drift ", "Artista desconhecido"))
    }

    @Test
    fun `filterAndSortTracks searches across title, artist and album and applies sort order`() {
        val sortedAz = LibraryOrganizer.filterAndSortTracks(
            tracks = sampleTracks,
            query = "",
            sortOrder = SortOrder.TITLE_ASC
        )
        assertEquals(listOf("Aurora Borealis", "Midnight Echo", "Solaris"), sortedAz.map { it.title })

        val sortedRecent = LibraryOrganizer.filterAndSortTracks(
            tracks = sampleTracks,
            query = "",
            sortOrder = SortOrder.DATE_ADDED_DESC
        )
        assertEquals(listOf(2L, 3L, 1L), sortedRecent.map { it.id })

        val albumSearch = LibraryOrganizer.filterAndSortTracks(
            tracks = sampleTracks,
            query = "polar",
            sortOrder = SortOrder.TITLE_ASC
        )
        assertEquals(1, albumSearch.size)
        assertEquals("Aurora Borealis", albumSearch.first().title)
    }

    @Test
    fun `groupAlbums, groupArtists and groupFolders aggregate track counts accurately`() {
        val albums = LibraryOrganizer.groupAlbums(sampleTracks, SortOrder.TITLE_ASC)
        assertEquals(2, albums.size)
        assertEquals("Horizons", albums[0].title)
        assertEquals(2, albums[0].trackCount)

        val artists = LibraryOrganizer.groupArtists(sampleTracks)
        assertEquals(2, artists.size)
        assertEquals("Lumen Drift", artists[0].name)
        assertEquals(1, artists[0].albumCount)
        assertEquals(2, artists[0].trackCount)

        val folders = LibraryOrganizer.groupFolders(sampleTracks)
        assertEquals(2, folders.size)
        assertEquals("Ambient", folders[0].name)
        assertEquals(2, folders[0].trackCount)
    }
}
