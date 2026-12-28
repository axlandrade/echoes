package com.echoes.music.ui.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.echoes.music.billing.SupporterManager
import com.echoes.music.billing.SupporterState
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.AppLanguage
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.ThemeMode
import com.echoes.music.domain.model.ThemePreferences
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val savedPreferences: ThemePreferences = ThemePreferences(),
    val isSupporter: Boolean = false,
    val supporterState: SupporterState = SupporterState()
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val supporterManager: SupporterManager,
    private val onApplyLauncherIcon: (AppIconVariant) -> Unit = {},
    private val onApplyAppLanguage: (AppLanguage) -> Unit = {}
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.themePreferences,
        supporterManager.isSupporter,
        supporterManager.state
    ) { prefs, isSupporter, supporterState ->
        SettingsUiState(
            savedPreferences = prefs,
            isSupporter = isSupporter,
            supporterState = supporterState.copy(isSupporter = isSupporter)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsUiState(
            isSupporter = supporterManager.isSupporter.value,
            supporterState = supporterManager.state.value
        )
    )

    fun selectAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setAppLanguage(language)
            onApplyAppLanguage(language)
        }
    }

    fun selectThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun selectPureBlackAmoled(enabled: Boolean) {
        if (supporterManager.isSupporter.value || !enabled) {
            viewModelScope.launch {
                preferencesRepository.setPureBlackAmoled(enabled)
            }
        }
    }

    fun selectAccentPalette(palette: AccentPalette) {
        if (supporterManager.isSupporter.value || !palette.requiresSupporter) {
            viewModelScope.launch {
                preferencesRepository.setAccentPalette(palette)
            }
        }
    }

    fun selectNowPlayingStyle(style: NowPlayingStyle) {
        if (supporterManager.isSupporter.value || !style.requiresSupporter) {
            viewModelScope.launch {
                preferencesRepository.setNowPlayingStyle(style)
            }
        }
    }

    fun selectAppIconVariant(variant: AppIconVariant) {
        if (supporterManager.isSupporter.value || !variant.requiresSupporter) {
            viewModelScope.launch {
                preferencesRepository.setAppIconVariant(variant)
                onApplyLauncherIcon(variant)
            }
        }
    }

    fun launchSupportPurchase(activity: Activity) {
        viewModelScope.launch {
            supporterManager.launchSupportFlow(activity)
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            supporterManager.restorePurchases()
        }
    }

    fun dismissStatusMessage() {
        supporterManager.clearStatusMessage()
    }

    companion object {
        fun factory(
            preferencesRepository: PreferencesRepository,
            supporterManager: SupporterManager,
            onApplyLauncherIcon: (AppIconVariant) -> Unit,
            onApplyAppLanguage: (AppLanguage) -> Unit = {}
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    preferencesRepository = preferencesRepository,
                    supporterManager = supporterManager,
                    onApplyLauncherIcon = onApplyLauncherIcon,
                    onApplyAppLanguage = onApplyAppLanguage
                ) as T
            }
        }
    }
}
