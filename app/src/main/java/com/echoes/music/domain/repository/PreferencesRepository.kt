package com.echoes.music.domain.repository

import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.SortOrder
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
}
