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
        assertEquals("Unknown artist", LibraryOrganizer.normalizeMetadata("<unknown>", "Unknown artist"))
        assertEquals("Unknown artist", LibraryOrganizer.normalizeMetadata("   ", "Unknown artist"))
        assertEquals("Lumen Drift", LibraryOrganizer.normalizeMetadata(" Lumen Drift ", "Unknown artist"))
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
    fun `decodeTrackPosition handles Android DTTT format and explicit disc or track tags`() {
        assertEquals(2 to 3, LibraryOrganizer.decodeTrackPosition(rawTrack = 2003))
        assertEquals(1 to 12, LibraryOrganizer.decodeTrackPosition(rawTrack = 1012))
        assertEquals(0 to 7, LibraryOrganizer.decodeTrackPosition(rawTrack = 7))
        assertEquals(0 to 0, LibraryOrganizer.decodeTrackPosition(rawTrack = null))
        assertEquals(
            3 to 5,
            LibraryOrganizer.decodeTrackPosition(
                rawTrack = 0,
                discNumberTag = "3/4",
                cdTrackNumberTag = "05/14"
            )
        )
    }

    @Test
    fun `ALBUM_ORDER sorts albums A-Z then disc and track ascending with title fallback`() {
        val multiAlbumTracks = listOf(
            sampleTracks[0].copy(id = 10L, album = "Zenith", albumId = 300L, discNumber = 1, trackNumber = 2, title = "B"),
            sampleTracks[0].copy(id = 11L, album = "Zenith", albumId = 300L, discNumber = 1, trackNumber = 1, title = "Z"),
            sampleTracks[0].copy(id = 12L, album = "Alpha", albumId = 100L, discNumber = 2, trackNumber = 1, title = "Intro D2"),
            sampleTracks[0].copy(id = 13L, album = "Alpha", albumId = 100L, discNumber = 1, trackNumber = 3, title = "Outro D1"),
            sampleTracks[0].copy(id = 14L, album = "Alpha", albumId = 100L, discNumber = 0, trackNumber = 0, title = "Bonus Untagged")
        )

        val ordered = LibraryOrganizer.filterAndSortTracks(
            tracks = multiAlbumTracks,
            query = "",
            sortOrder = SortOrder.ALBUM_ORDER
        )
        assertEquals(listOf(13L, 12L, 14L, 11L, 10L), ordered.map { it.id })
    }

    @Test
    fun `applyLibraryFilters excludes hidden folders and short voice clips`() {
        val tracksWithNoise = sampleTracks + listOf(
            sampleTracks[0].copy(
                id = 90L,
                title = "PTT-20261227-WA0001",
                durationMs = 12_000L,
                folderName = "WhatsApp Voice Notes",
                folderPath = "Android/media/com.whatsapp/Voice Notes"
            ),
            sampleTracks[0].copy(
                id = 91L,
                title = "Long Podcast Note",
                durationMs = 120_000L,
                folderName = "WhatsApp Audio",
                folderPath = "Android/media/com.whatsapp/WhatsApp Audio"
            )
        )

        val filtered = LibraryOrganizer.applyLibraryFilters(
            tracks = tracksWithNoise,
            excludedFolders = setOf("Android/media/com.whatsapp/WhatsApp Audio"),
            minDurationMs = 30_000L
        )
        assertEquals(listOf(1L, 2L, 3L), filtered.map { it.id })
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
