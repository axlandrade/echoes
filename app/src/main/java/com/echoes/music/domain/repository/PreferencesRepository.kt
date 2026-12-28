package com.echoes.music.domain.repository

import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.SortOrder
import com.echoes.music.domain.model.ThemeMode
import com.echoes.music.domain.model.ThemePreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val themePreferences: Flow<ThemePreferences>
    suspend fun setPureBlackAmoled(enabled: Boolean)
    suspend fun setAccentPalette(palette: AccentPalette)
    suspend fun setNowPlayingStyle(style: NowPlayingStyle)
    suspend fun setAppIconVariant(variant: AppIconVariant)
    suspend fun setSortOrder(sortOrder: SortOrder)
    suspend fun setSupporterUnlocked(unlocked: Boolean)
    suspend fun setAppLanguage(language: AppLanguage)
    suspend fun completeLanguageOnboarding(language: AppLanguage)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setFolderExcluded(folderPath: String, excluded: Boolean)
    suspend fun setMinDurationFilterEnabled(enabled: Boolean)
    suspend fun setMinDurationSeconds(seconds: Int)

    /**
     * Marks the first-launch library setup as done. When [useDefaults] is true, folder
     * exclusions and the minimum-duration filter are reset to their recommended defaults.
     */
    suspend fun completeLibrarySetup(useDefaults: Boolean)
}
