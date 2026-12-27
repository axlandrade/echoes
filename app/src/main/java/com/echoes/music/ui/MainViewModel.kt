package com.echoes.music.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.echoes.music.billing.SupporterManager
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.ThemePreferences
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainAppUiState(
    val isPreferencesLoaded: Boolean = false,
    val themePreferences: ThemePreferences = ThemePreferences(),
    val isSupporter: Boolean = false
) {
    val effectivePureBlackAmoled: Boolean
        get() = isSupporter && themePreferences.pureBlackAmoled

    val effectiveAccentPalette: AccentPalette
        get() = if (isSupporter || !themePreferences.accentPalette.requiresSupporter) {
            themePreferences.accentPalette
        } else {
            AccentPalette.DYNAMIC_ALBUM
        }

    val effectiveNowPlayingStyle: NowPlayingStyle
        get() = if (isSupporter || !themePreferences.nowPlayingStyle.requiresSupporter) {
            themePreferences.nowPlayingStyle
        } else {
            NowPlayingStyle.ATMOSPHERIC_CLASSIC
        }
}

class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    supporterManager: SupporterManager,
    private val onApplyAppLanguage: (AppLanguage) -> Unit = {}
) : ViewModel() {

    val uiState: StateFlow<MainAppUiState> = combine(
        preferencesRepository.themePreferences,
        supporterManager.isSupporter
    ) { prefs, isSupporter ->
        MainAppUiState(
            isPreferencesLoaded = true,
            themePreferences = prefs,
            isSupporter = isSupporter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainAppUiState(
            isPreferencesLoaded = false,
            isSupporter = supporterManager.isSupporter.value
        )
    )

    fun completeLanguageOnboarding(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.completeLanguageOnboarding(language)
            onApplyAppLanguage(language)
        }
    }

    companion object {
        fun factory(
            preferencesRepository: PreferencesRepository,
            supporterManager: SupporterManager,
            onApplyAppLanguage: (AppLanguage) -> Unit
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(
                    preferencesRepository = preferencesRepository,
                    supporterManager = supporterManager,
                    onApplyAppLanguage = onApplyAppLanguage
                ) as T
            }
        }
    }
}
