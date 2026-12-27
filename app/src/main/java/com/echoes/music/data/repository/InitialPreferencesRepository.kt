package com.echoes.music.data.repository

import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.SortOrder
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
}
