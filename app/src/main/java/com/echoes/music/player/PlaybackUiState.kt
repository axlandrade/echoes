package com.echoes.music.player

import androidx.media3.common.Player
import com.echoes.music.domain.model.Track
import java.util.Locale

enum class RepeatOption {
    OFF,
    ALL,
    ONE;

    fun next(): RepeatOption = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }
}

object PlayerModeMapper {
    fun toMedia3RepeatMode(option: RepeatOption): Int = when (option) {
        RepeatOption.OFF -> Player.REPEAT_MODE_OFF
        RepeatOption.ALL -> Player.REPEAT_MODE_ALL
        RepeatOption.ONE -> Player.REPEAT_MODE_ONE
    }

    fun fromMedia3RepeatMode(repeatMode: Int): RepeatOption = when (repeatMode) {
        Player.REPEAT_MODE_ALL -> RepeatOption.ALL
        Player.REPEAT_MODE_ONE -> RepeatOption.ONE
        else -> RepeatOption.OFF
    }
}

object TimeFormatter {
    fun formatDurationMs(durationMs: Long): String {
        if (durationMs <= 0L) return "0:00"
        val totalSeconds = durationMs / 1_000L
        val hours = totalSeconds / 3_600L
        val minutes = (totalSeconds % 3_600L) / 60L
        val seconds = totalSeconds % 60L

        return if (hours > 0L) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
        }
    }
}

data class PlaybackUiState(
    val isConnected: Boolean = false,
    val currentTrack: Track? = null,
    val currentQueueIndex: Int = -1,
    val queue: List<Track> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatOption: RepeatOption = RepeatOption.OFF
) {
    val hasActiveTrack: Boolean
        get() = currentTrack != null

    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}
