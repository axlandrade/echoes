package com.echoes.music.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.echoes.music.domain.catalog.LibraryOrganizer
import com.echoes.music.domain.model.Album
import com.echoes.music.domain.model.Artist
import com.echoes.music.domain.model.MusicFolder
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.repository.AudioLibraryRepository
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val audioLibraryRepository: AudioLibraryRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private data class FilterInput(
        val selectedTab: LibraryTab = LibraryTab.SONGS,
        val searchQuery: String = "",
        val isSearchVisible: Boolean = false,
        val selectedCollection: SelectedCollection? = null
    )

    private val filterInput = MutableStateFlow(FilterInput())

    val uiState: StateFlow<LibraryUiState> = combine(
        audioLibraryRepository.tracks,
        audioLibraryRepository.isRefreshing,
        preferencesRepository.themePreferences,
        filterInput
    ) { rawTracks, isRefreshing, themePrefs, input ->
        val sortOrder = themePrefs.sortOrder
        val libraryTracks = LibraryOrganizer.applyLibraryFilters(
            tracks = rawTracks,
            excludedFolders = themePrefs.excludedFolders,
            minDurationMs = themePrefs.minDurationMs
        )
        val filteredTracks = LibraryOrganizer.filterAndSortTracks(
            tracks = libraryTracks,
            query = input.searchQuery,
            sortOrder = sortOrder
        )

        val collectionTracks = when (val collection = input.selectedCollection) {
            null -> emptyList()
            is SelectedCollection.AlbumDetail -> LibraryOrganizer.sortByAlbumPosition(
                filteredTracks.filter { track ->
                    track.albumId == collection.albumId &&
                        track.album.equals(collection.title, ignoreCase = true)
                }
            )
            is SelectedCollection.ArtistDetail -> filteredTracks.filter { track ->
                track.artist.equals(collection.artistName, ignoreCase = true)
            }
            is SelectedCollection.FolderDetail -> filteredTracks.filter { track ->
                track.folderPath == collection.folderPath
            }
        }

        LibraryUiState(
            isRefreshing = isRefreshing,
            selectedTab = input.selectedTab,
            searchQuery = input.searchQuery,
            isSearchVisible = input.isSearchVisible,
            sortOrder = sortOrder,
            allTracksCount = libraryTracks.size,
            tracks = filteredTracks,
            albums = LibraryOrganizer.groupAlbums(filteredTracks, sortOrder),
            artists = LibraryOrganizer.groupArtists(filteredTracks),
            folders = LibraryOrganizer.groupFolders(filteredTracks),
            selectedCollection = input.selectedCollection,
            collectionTracks = collectionTracks,
            availableFolders = LibraryOrganizer.groupFolders(rawTracks),
            excludedFolders = themePrefs.excludedFolders,
            minDurationFilterEnabled = themePrefs.minDurationFilterEnabled,
            minDurationSeconds = themePrefs.minDurationSeconds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LibraryUiState()
    )

    fun selectTab(tab: LibraryTab) {
        filterInput.update { current ->
            current.copy(
                selectedTab = tab,
                selectedCollection = null
            )
        }
    }

    fun toggleSearchVisibility() {
        filterInput.update { current ->
            val nextVisible = !current.isSearchVisible
            current.copy(
                isSearchVisible = nextVisible,
                searchQuery = if (nextVisible) current.searchQuery else ""
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        filterInput.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        filterInput.update { it.copy(searchQuery = "") }
    }

    fun toggleSortOrder() {
        val nextOrder = when (uiState.value.sortOrder) {
            SortOrder.TITLE_ASC -> SortOrder.DATE_ADDED_DESC
            SortOrder.DATE_ADDED_DESC -> SortOrder.ALBUM_ORDER
            SortOrder.ALBUM_ORDER -> SortOrder.TITLE_ASC
        }
        selectSortOrder(nextOrder)
    }

    fun selectSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch {
            preferencesRepository.setSortOrder(sortOrder)
        }
    }

    fun setFolderIncluded(folderPath: String, included: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setFolderExcluded(folderPath, excluded = !included)
        }
    }

    fun setMinDurationFilterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setMinDurationFilterEnabled(enabled)
        }
    }

    fun setMinDurationSeconds(seconds: Int) {
        viewModelScope.launch {
            preferencesRepository.setMinDurationSeconds(seconds)
        }
    }

    fun completeLibrarySetup(useDefaults: Boolean) {
        viewModelScope.launch {
            preferencesRepository.completeLibrarySetup(useDefaults)
        }
    }

    fun openAlbum(album: Album) {
        filterInput.update {
            it.copy(
                selectedCollection = SelectedCollection.AlbumDetail(
                    albumId = album.id,
                    title = album.title,
                    subtitle = album.artist,
                    artworkUri = album.albumArtUri
                )
            )
        }
    }

    fun openArtist(artist: Artist) {
        filterInput.update {
            it.copy(
                selectedCollection = SelectedCollection.ArtistDetail(
                    artistName = artist.name,
                    albumCount = artist.albumCount
                )
            )
        }
    }

    fun openFolder(folder: MusicFolder) {
        filterInput.update {
            it.copy(
                selectedCollection = SelectedCollection.FolderDetail(
                    folderPath = folder.path,
                    folderName = folder.name
                )
            )
        }
    }

    fun closeCollection() {
        filterInput.update { it.copy(selectedCollection = null) }
    }

    fun refreshLibrary() {
        viewModelScope.launch {
            audioLibraryRepository.refreshLibrary()
        }
    }

    companion object {
        fun factory(
            audioLibraryRepository: AudioLibraryRepository,
            preferencesRepository: PreferencesRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LibraryViewModel(
                    audioLibraryRepository = audioLibraryRepository,
                    preferencesRepository = preferencesRepository
                ) as T
            }
        }
    }
}
