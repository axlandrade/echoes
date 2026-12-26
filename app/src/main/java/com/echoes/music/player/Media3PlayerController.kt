package com.echoes.music.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.echoes.music.domain.model.Track
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Production [PlayerController] backed by AndroidX Media3 [MediaController]
 * connected to [EchoesPlaybackService].
 */
class Media3PlayerController(
    context: Context
) : PlayerController {

    private val appContext = context.applicationContext
    private val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var isConnecting = false
    private var positionTickerJob: Job? = null
    private var pendingPlayRequest: Pair<List<Track>, Int>? = null

    private val _playbackState = MutableStateFlow(PlaybackUiState())
    override val playbackState: StateFlow<PlaybackUiState> = _playbackState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncFullState()
            updatePositionTicker(isPlaying)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncFullState()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncFullState()
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) {
            syncFullState()
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            syncFullState()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            syncFullState()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            syncFullState()
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            syncPositionOnly()
        }
    }

    override fun connect() {
        if (mediaController != null || isConnecting) return
        isConnecting = true

        mainScope.launch {
            try {
                val sessionToken = SessionToken(
                    appContext,
                    ComponentName(appContext, EchoesPlaybackService::class.java)
                )
                val future = MediaController.Builder(appContext, sessionToken).buildAsync()
                controllerFuture = future

                val controller = future.await()
                mediaController = controller
                controller.addListener(playerListener)

                _playbackState.update { it.copy(isConnected = true) }
                syncFullState()
                updatePositionTicker(controller.isPlaying)

                pendingPlayRequest?.let { (tracks, startIndex) ->
                    pendingPlayRequest = null
                    executePlayTracks(controller, tracks, startIndex)
                }
            } catch (_: Exception) {
                _playbackState.update { it.copy(isConnected = false) }
            } finally {
                isConnecting = false
            }
        }
    }

    override fun playTracks(tracks: List<Track>, startIndex: Int) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)

        val controller = mediaController
        if (controller == null) {
            pendingPlayRequest = tracks to safeIndex
            connect()
            return
        }

        executePlayTracks(controller, tracks, safeIndex)
    }

    private fun executePlayTracks(
        controller: MediaController,
        tracks: List<Track>,
        startIndex: Int
    ) {
        val mediaItems = tracks.map(TrackMediaItemMapper::toMediaItem)
        controller.setMediaItems(mediaItems, startIndex, /* startPositionMs = */ 0L)
        controller.prepare()
        controller.play()
        syncFullState()
    }

    override fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_ENDED && controller.mediaItemCount > 0) {
                controller.seekToDefaultPosition(controller.currentMediaItemIndex.coerceAtLeast(0))
            } else if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                controller.prepare()
            }
            controller.play()
        }
    }

    override fun play() {
        val controller = mediaController ?: return
        if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
            controller.prepare()
        }
        controller.play()
    }

    override fun pause() {
        mediaController?.pause()
    }

    override fun skipToNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            controller.play()
        } else if (controller.mediaItemCount > 0 && controller.repeatMode == Player.REPEAT_MODE_ALL) {
            controller.seekToDefaultPosition(0)
            controller.play()
        }
    }

    override fun skipToPrevious() {
        val controller = mediaController ?: return
        controller.seekToPrevious()
        if (!controller.isPlaying && controller.mediaItemCount > 0) {
            controller.play()
        }
    }

    override fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val clamped = positionMs.coerceAtLeast(0L)
        controller.seekTo(clamped)
        _playbackState.update { it.copy(positionMs = clamped) }
    }

    override fun skipToQueueIndex(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekToDefaultPosition(index)
            controller.play()
        }
    }

    override fun removeFromQueue(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.removeMediaItem(index)
        }
    }

    override fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val controller = mediaController ?: return
        val count = controller.mediaItemCount
        if (fromIndex in 0 until count && toIndex in 0 until count && fromIndex != toIndex) {
            controller.moveMediaItem(fromIndex, toIndex)
        }
    }

    override fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
    }

    override fun cycleRepeatMode() {
        val controller = mediaController ?: return
        val currentOption = PlayerModeMapper.fromMedia3RepeatMode(controller.repeatMode)
        val nextOption = currentOption.next()
        controller.repeatMode = PlayerModeMapper.toMedia3RepeatMode(nextOption)
    }

    override fun release() {
        positionTickerJob?.cancel()
        positionTickerJob = null
        mediaController?.removeListener(playerListener)
        mediaController = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        _playbackState.update { it.copy(isConnected = false, isPlaying = false) }
    }

    private fun updatePositionTicker(isPlaying: Boolean) {
        positionTickerJob?.cancel()
        if (!isPlaying) return

        positionTickerJob = mainScope.launch {
            while (isActive) {
                syncPositionOnly()
                delay(POSITION_POLL_INTERVAL_MS)
            }
        }
    }

    private fun syncPositionOnly() {
        val controller = mediaController ?: return
        val pos = controller.currentPosition.coerceAtLeast(0L)
        val currentTrackDuration = _playbackState.value.currentTrack?.durationMs ?: 0L
        val resolvedDuration = controller.duration
            .takeIf { it > 0L && it != C.TIME_UNSET }
            ?: currentTrackDuration

        _playbackState.update { state ->
            state.copy(
                positionMs = pos,
                durationMs = resolvedDuration
            )
        }
    }

    private fun syncFullState() {
        val controller = mediaController ?: return

        val queueTracks = buildList {
            for (i in 0 until controller.mediaItemCount) {
                TrackMediaItemMapper.fromMediaItem(controller.getMediaItemAt(i))?.let(::add)
            }
        }

        val currentItem = controller.currentMediaItem
        val currentTrack = currentItem?.let(TrackMediaItemMapper::fromMediaItem)
        val currentIndex = if (controller.mediaItemCount > 0) {
            controller.currentMediaItemIndex.coerceIn(0, controller.mediaItemCount - 1)
        } else {
            -1
        }

        val resolvedDuration = controller.duration
            .takeIf { it > 0L && it != C.TIME_UNSET }
            ?: currentTrack?.durationMs
            ?: 0L

        _playbackState.update { state ->
            state.copy(
                isConnected = true,
                currentTrack = currentTrack,
                currentQueueIndex = currentIndex,
                queue = queueTracks,
                isPlaying = controller.isPlaying,
                isBuffering = controller.playbackState == Player.STATE_BUFFERING,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = resolvedDuration,
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatOption = PlayerModeMapper.fromMedia3RepeatMode(controller.repeatMode)
            )
        }
    }

    companion object {
        private const val POSITION_POLL_INTERVAL_MS = 250L
    }
}
