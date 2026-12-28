package com.echoes.music.data.repository

import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.LibraryFilterDefaults
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.ThemeMode
import com.echoes.music.domain.model.ThemePreferences
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Lightweight in-memory implementation of [PreferencesRepository] useful for unit tests and previews.
 */
class InitialPreferencesRepository(
    initialPreferences: ThemePreferences = ThemePreferences()
) : PreferencesRepository {
    private val state = MutableStateFlow(initialPreferences)
    override val themePreferences: Flow<ThemePreferences> = state

    override suspend fun setPureBlackAmoled(enabled: Boolean) {
        state.update { it.copy(pureBlackAmoled = enabled) }
    }

    override suspend fun setAccentPalette(palette: AccentPalette) {
        state.update { it.copy(accentPalette = palette) }
    }

    override suspend fun setNowPlayingStyle(style: NowPlayingStyle) {
        state.update { it.copy(nowPlayingStyle = style) }
    }

    override suspend fun setAppIconVariant(variant: AppIconVariant) {
        state.update { it.copy(appIconVariant = variant) }
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        state.update { it.copy(sortOrder = sortOrder) }
    }

    override suspend fun setSupporterUnlocked(unlocked: Boolean) {
        state.update { it.copy(supporterUnlocked = unlocked) }
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        state.update { it.copy(appLanguage = language) }
    }

    override suspend fun completeLanguageOnboarding(language: AppLanguage) {
        state.update {
            it.copy(
                appLanguage = language,
                hasSelectedLanguage = true
            )
        }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }

    override suspend fun setFolderExcluded(folderPath: String, excluded: Boolean) {
        state.update {
            it.copy(
                excludedFolders = if (excluded) {
                    it.excludedFolders + folderPath
                } else {
                    it.excludedFolders - folderPath
                }
            )
        }
    }

    override suspend fun setMinDurationFilterEnabled(enabled: Boolean) {
        state.update { it.copy(minDurationFilterEnabled = enabled) }
    }

    override suspend fun setMinDurationSeconds(seconds: Int) {
        state.update { it.copy(minDurationSeconds = seconds.coerceAtLeast(0)) }
    }

    override suspend fun completeLibrarySetup(useDefaults: Boolean) {
        state.update {
            if (useDefaults) {
                it.copy(
                    excludedFolders = emptySet(),
                    minDurationFilterEnabled = LibraryFilterDefaults.MIN_DURATION_ENABLED,
                    minDurationSeconds = LibraryFilterDefaults.MIN_DURATION_SECONDS,
                    hasCompletedLibrarySetup = true
                )
            } else {
                it.copy(hasCompletedLibrarySetup = true)
            }
        }
    }
}
