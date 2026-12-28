package com.echoes.music.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.echoes.music.data.repository.DataStorePreferencesRepository
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DataStorePreferencesRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `persists and reads back all theme, language onboarding, sort, icon and supporter preferences`() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { tempFolder.newFile("echoes_test.preferences_pb") }
        )
        val repository = DataStorePreferencesRepository(
            dataStore = dataStore,
            defaultSupporterUnlocked = false
        )

        // Default first-launch onboarding flag is false
        assertFalse(repository.themePreferences.first().hasSelectedLanguage)

        repository.completeLanguageOnboarding(AppLanguage.PORTUGUESE_BR)
        repository.setPureBlackAmoled(true)
        repository.setAccentPalette(AccentPalette.ROSE_NEBULA)
        repository.setNowPlayingStyle(NowPlayingStyle.MINIMAL_EDGE)
        repository.setAppIconVariant(AppIconVariant.AMOLED_AMBER)
        repository.setSortOrder(SortOrder.ALBUM_ORDER)
        repository.setThemeMode(ThemeMode.LIGHT)
        repository.setFolderExcluded("WhatsApp/Media/WhatsApp Audio", excluded = true)
        repository.setMinDurationFilterEnabled(true)
        repository.setMinDurationSeconds(60)
        repository.completeLibrarySetup(useDefaults = false)
        repository.setSupporterUnlocked(true)

        val saved = repository.themePreferences.first()
        assertTrue(saved.hasSelectedLanguage)
        assertEquals(AppLanguage.PORTUGUESE_BR, saved.appLanguage)
        assertTrue(saved.pureBlackAmoled)
        assertEquals(AccentPalette.ROSE_NEBULA, saved.accentPalette)
        assertEquals(NowPlayingStyle.MINIMAL_EDGE, saved.nowPlayingStyle)
        assertEquals(AppIconVariant.AMOLED_AMBER, saved.appIconVariant)
        assertEquals(SortOrder.ALBUM_ORDER, saved.sortOrder)
        assertEquals(ThemeMode.LIGHT, saved.themeMode)
        assertEquals(setOf("WhatsApp/Media/WhatsApp Audio"), saved.excludedFolders)
        assertTrue(saved.minDurationFilterEnabled)
        assertEquals(60, saved.minDurationSeconds)
        assertTrue(saved.hasCompletedLibrarySetup)
        assertTrue(saved.supporterUnlocked)
    }

    @Test
    fun `parseEnumOrDefault falls back safely on unknown or null stored values`() {
        assertEquals(
            AccentPalette.DYNAMIC_ALBUM,
            DataStorePreferencesRepository.parseEnumOrDefault("INVALID_VALUE", AccentPalette.DYNAMIC_ALBUM)
        )
        assertEquals(
            SortOrder.TITLE_ASC,
            DataStorePreferencesRepository.parseEnumOrDefault(null, SortOrder.TITLE_ASC)
        )
    }
}
