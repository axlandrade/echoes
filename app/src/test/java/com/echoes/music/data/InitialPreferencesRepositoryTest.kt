package com.echoes.music.data

import com.echoes.music.data.repository.InitialPreferencesRepository
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.SortOrder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InitialPreferencesRepositoryTest {

    @Test
    fun `default theme preferences use atmospheric dark mode and A-Z sort`() = runTest {
        val repository = InitialPreferencesRepository()
        val prefs = repository.themePreferences.first()

        assertFalse(prefs.pureBlackAmoled)
        assertEquals(AccentPalette.DYNAMIC_ALBUM, prefs.accentPalette)
        assertEquals(SortOrder.TITLE_ASC, prefs.sortOrder)
    }

    @Test
    fun `updating AMOLED mode and palette emits new immutable state`() = runTest {
        val repository = InitialPreferencesRepository()
        repository.setPureBlackAmoled(true)
        repository.setAccentPalette(AccentPalette.AURORA_TEAL)

        val prefs = repository.themePreferences.first()
        assertTrue(prefs.pureBlackAmoled)
        assertEquals(AccentPalette.AURORA_TEAL, prefs.accentPalette)
    }
}
