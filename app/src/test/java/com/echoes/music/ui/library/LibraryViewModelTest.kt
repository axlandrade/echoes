package com.echoes.music.ui.library

import com.echoes.music.data.repository.InitialPreferencesRepository
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.Track
import com.echoes.music.domain.repository.AudioLibraryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeAudioLibraryRepository(
        initialTracks: List<Track>
    ) : AudioLibraryRepository {
        override val tracks: StateFlow<List<Track>> = MutableStateFlow(initialTracks)
        override val isRefreshing: StateFlow<Boolean> = MutableStateFlow(false)
        override suspend fun refreshLibrary() = Unit
    }

    private val tracks = listOf(
        Track(
            id = 1L,
            title = "Zenith",
            artist = "Aether",
            artistId = 11L,
            album = "Skylines",
            albumId = 101L,
            durationMs = 210_000L,
            contentUri = "content://media/external/audio/media/1",
            albumArtUri = null,
            folderName = "Chill",
            folderPath = "Music/Chill",
            dateAddedEpochSeconds = 100L
        ),
        Track(
            id = 2L,
            title = "Abyssal",
            artist = "Deep Current",
            artistId = 12L,
            album = "Oceanic",
            albumId = 102L,
            durationMs = 260_000L,
            contentUri = "content://media/external/audio/media/2",
            albumArtUri = null,
            folderName = "Deep",
            folderPath = "Music/Deep",
            dateAddedEpochSeconds = 300L
        )
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState aggregates tracks, albums, artists and folders and reacts to search and sort`() = runTest {
        val repo = FakeAudioLibraryRepository(tracks)
        val prefs = InitialPreferencesRepository()
        val viewModel = LibraryViewModel(repo, prefs)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        // Default A-Z sort
        assertEquals(listOf("Abyssal", "Zenith"), viewModel.uiState.value.tracks.map { it.title })
        assertEquals(2, viewModel.uiState.value.albums.size)
        assertEquals(2, viewModel.uiState.value.artists.size)
        assertEquals(2, viewModel.uiState.value.folders.size)

        // Toggle sort order to most recent
        viewModel.toggleSortOrder()
        assertEquals(SortOrder.DATE_ADDED_DESC, viewModel.uiState.value.sortOrder)
        assertEquals(listOf("Abyssal", "Zenith"), viewModel.uiState.value.tracks.map { it.title })

        // Real-time search filtering
        viewModel.toggleSearchVisibility()
        viewModel.onSearchQueryChange("Aether")
        assertEquals(1, viewModel.uiState.value.tracks.size)
        assertEquals("Zenith", viewModel.uiState.value.tracks.first().title)

        // Closing search resets query
        viewModel.toggleSearchVisibility()
        assertEquals("", viewModel.uiState.value.searchQuery)
        assertEquals(2, viewModel.uiState.value.tracks.size)
    }

    @Test
    fun `opening album populates collectionTracks and switching tabs clears collection`() = runTest {
        val repo = FakeAudioLibraryRepository(tracks)
        val prefs = InitialPreferencesRepository()
        val viewModel = LibraryViewModel(repo, prefs)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val targetAlbum = viewModel.uiState.value.albums.first { it.title == "Skylines" }
        viewModel.openAlbum(targetAlbum)

        assertEquals("Skylines", viewModel.uiState.value.selectedCollection?.title)
        assertEquals(1, viewModel.uiState.value.collectionTracks.size)
        assertEquals("Zenith", viewModel.uiState.value.collectionTracks.first().title)

        viewModel.selectTab(LibraryTab.ARTISTS)
        assertNull(viewModel.uiState.value.selectedCollection)
        assertEquals(LibraryTab.ARTISTS, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun `folder exclusion, minimum duration filter and album track order update reactively`() = runTest {
        val mixedTracks = listOf(
            tracks[0].copy(id = 1L, title = "Track Two", discNumber = 1, trackNumber = 2),
            tracks[0].copy(id = 2L, title = "Track One", discNumber = 1, trackNumber = 1),
            tracks[1].copy(id = 3L, title = "Voice Clip", durationMs = 12_000L, folderPath = "WhatsApp/Audio", folderName = "Audio")
        )
        val repo = FakeAudioLibraryRepository(mixedTracks)
        val prefs = InitialPreferencesRepository()
        val viewModel = LibraryViewModel(repo, prefs)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        // Default 30s min-duration filter hides 12s Voice Clip while availableFolders keeps all 2 folders
        assertEquals(2, viewModel.uiState.value.availableFolders.size)
        assertEquals(2, viewModel.uiState.value.tracks.size)

        // Album detail orders tracks by disc/track number by default (Track One -> Track Two)
        val skylines = viewModel.uiState.value.albums.first { it.title == "Skylines" }
        viewModel.openAlbum(skylines)
        assertEquals(listOf("Track One", "Track Two"), viewModel.uiState.value.collectionTracks.map { it.title })

        // Excluding "Music/Chill" hides its tracks immediately across tabs
        viewModel.setFolderIncluded("Music/Chill", included = false)
        assertEquals(0, viewModel.uiState.value.tracks.size)
    }
}
