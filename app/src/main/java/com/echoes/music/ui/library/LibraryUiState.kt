package com.echoes.music.ui.library

import com.echoes.music.domain.model.Album
import com.echoes.music.domain.model.Artist
import com.echoes.music.domain.model.MusicFolder
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.Track

enum class LibraryTab {
    SONGS,
    ALBUMS,
    ARTISTS,
    FOLDERS
}

sealed interface SelectedCollection {
    val title: String
    val subtitle: String
    val artworkUri: String?

    data class AlbumDetail(
        val albumId: Long,
        override val title: String,
        override val subtitle: String,
        override val artworkUri: String?
    ) : SelectedCollection

    data class ArtistDetail(
        val artistName: String,
        val albumCount: Int
    ) : SelectedCollection {
        override val title: String get() = artistName
        override val subtitle: String get() = ""
        override val artworkUri: String? get() = null
    }

    data class FolderDetail(
        val folderPath: String,
        val folderName: String
    ) : SelectedCollection {
        override val title: String get() = folderName
        override val subtitle: String get() = folderPath
        override val artworkUri: String? get() = null
    }
}

data class LibraryUiState(
    val isRefreshing: Boolean = false,
    val selectedTab: LibraryTab = LibraryTab.SONGS,
    val searchQuery: String = "",
    val isSearchVisible: Boolean = false,
    val sortOrder: SortOrder = SortOrder.TITLE_ASC,
    val allTracksCount: Int = 0,
    val tracks: List<Track> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val folders: List<MusicFolder> = emptyList(),
    val selectedCollection: SelectedCollection? = null,
    val collectionTracks: List<Track> = emptyList(),
    /** Every folder containing audio, before library filters (used by the folder picker). */
    val availableFolders: List<MusicFolder> = emptyList(),
    val excludedFolders: Set<String> = emptySet(),
    val minDurationFilterEnabled: Boolean = true,
    val minDurationSeconds: Int = 30
)
