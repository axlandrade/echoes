package com.echoes.music.domain.repository

import com.echoes.music.domain.model.Track
import kotlinx.coroutines.flow.StateFlow

interface AudioLibraryRepository {
    val tracks: StateFlow<List<Track>>
    val isRefreshing: StateFlow<Boolean>
    suspend fun refreshLibrary()
}
