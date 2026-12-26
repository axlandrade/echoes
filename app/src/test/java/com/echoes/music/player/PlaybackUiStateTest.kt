package com.echoes.music.player

import androidx.media3.common.Player
import com.echoes.music.domain.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackUiStateTest {

    private val demoTrack = Track(
        id = 42L,
        title = "Nocturne in Graphite",
        artist = "Echo Ensemble",
        artistId = 7L,
        album = "Silent Waves",
        albumId = 14L,
        durationMs = 200_000L,
        contentUri = "content://media/external/audio/media/42",
        albumArtUri = null,
        folderName = "Music",
        folderPath = "Music",
        dateAddedEpochSeconds = 1_700_000_000L
    )

    @Test
    fun `RepeatOption cycles OFF to ALL to ONE and back to OFF`() {
        assertEquals(RepeatOption.ALL, RepeatOption.OFF.next())
        assertEquals(RepeatOption.ONE, RepeatOption.ALL.next())
        assertEquals(RepeatOption.OFF, RepeatOption.ONE.next())
    }

    @Test
    fun `PlayerModeMapper maps RepeatOption bidirectionally with Media3 constants`() {
        for (option in RepeatOption.entries) {
            val media3Mode = PlayerModeMapper.toMedia3RepeatMode(option)
            assertEquals(option, PlayerModeMapper.fromMedia3RepeatMode(media3Mode))
        }
        assertEquals(Player.REPEAT_MODE_OFF, PlayerModeMapper.toMedia3RepeatMode(RepeatOption.OFF))
        assertEquals(Player.REPEAT_MODE_ALL, PlayerModeMapper.toMedia3RepeatMode(RepeatOption.ALL))
        assertEquals(Player.REPEAT_MODE_ONE, PlayerModeMapper.toMedia3RepeatMode(RepeatOption.ONE))
    }

    @Test
    fun `TimeFormatter formats milliseconds into clean mm-ss and h-mm-ss strings`() {
        assertEquals("0:00", TimeFormatter.formatDurationMs(0L))
        assertEquals("0:00", TimeFormatter.formatDurationMs(-500L))
        assertEquals("0:09", TimeFormatter.formatDurationMs(9_400L))
        assertEquals("3:45", TimeFormatter.formatDurationMs(225_000L))
        assertEquals("1:02:05", TimeFormatter.formatDurationMs(3_725_000L))
    }

    @Test
    fun `PlaybackUiState computes hasActiveTrack and clamped progressFraction safely`() {
        val idle = PlaybackUiState()
        assertFalse(idle.hasActiveTrack)
        assertEquals(0f, idle.progressFraction, 0.0001f)

        val halfway = PlaybackUiState(
            currentTrack = demoTrack,
            positionMs = 100_000L,
            durationMs = 200_000L
        )
        assertTrue(halfway.hasActiveTrack)
        assertEquals(0.5f, halfway.progressFraction, 0.0001f)

        val overflow = halfway.copy(positionMs = 250_000L)
        assertEquals(1f, overflow.progressFraction, 0.0001f)
    }
}
