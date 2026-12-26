package com.echoes.music.player

import com.echoes.music.domain.model.Track
import kotlinx.coroutines.flow.StateFlow

/**
 * Unidirectional playback controller abstraction exposing immutable [PlaybackUiState]
 * and commands for library playback, transport controls, seekbar, and queue management.
 */
interface PlayerController {
    val playbackState: StateFlow<PlaybackUiState>

    fun connect()
    fun playTracks(tracks: List<Track>, startIndex: Int = 0)
    fun togglePlayPause()
    fun play()
    fun pause()
    fun skipToNext()
    fun skipToPrevious()
    fun seekTo(positionMs: Long)
    fun skipToQueueIndex(index: Int)
    fun removeFromQueue(index: Int)
    fun moveQueueItem(fromIndex: Int, toIndex: Int)
    fun toggleShuffle()
    fun cycleRepeatMode()
    fun release()
}
