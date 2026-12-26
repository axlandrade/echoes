package com.echoes.music.ui.settings

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.echoes.music.billing.SupporterManager
import com.echoes.music.billing.SupporterState
import com.echoes.music.domain.model.AccentPalette
import com.echoes.music.domain.model.AppIconVariant
import com.echoes.music.domain.model.NowPlayingStyle
import com.echoes.music.domain.model.ThemePreferences
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CosmeticPreviewOverride(
    val pureBlackAmoled: Boolean? = null,
    val accentPalette: AccentPalette? = null,
    val nowPlayingStyle: NowPlayingStyle? = null
)

data class SettingsUiState(
    val savedPreferences: ThemePreferences = ThemePreferences(),
    val supporterState: SupporterState = SupporterState(),
    val previewPureBlackAmoled: Boolean = false,
    val previewAccentPalette: AccentPalette = AccentPalette.DYNAMIC_ALBUM,
    val previewNowPlayingStyle: NowPlayingStyle = NowPlayingStyle.ATMOSPHERIC_CLASSIC,
    val isShowingLockedPreview: Boolean = false
)

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val supporterManager: SupporterManager,
    private val onApplyLauncherIcon: (AppIconVariant) -> Unit = {}
) : ViewModel() {

    private val previewOverride = MutableStateFlow(CosmeticPreviewOverride())

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.themePreferences,
        supporterManager.state,
        previewOverride
    ) { prefs, supporter, override ->
        val isSupporter = supporter.isSupporter

        val effectivePreviewAmoled = if (isSupporter) {
            prefs.pureBlackAmoled
        } else {
            override.pureBlackAmoled ?: false
        }

        val effectivePreviewPalette = if (isSupporter) {
            prefs.accentPalette
        } else {
            override.accentPalette ?: prefs.accentPalette.takeIf { !it.requiresSupporter }
                ?: AccentPalette.DYNAMIC_ALBUM
        }

        val effectivePreviewStyle = if (isSupporter) {
            prefs.nowPlayingStyle
        } else {
            override.nowPlayingStyle ?: prefs.nowPlayingStyle.takeIf { !it.requiresSupporter }
                ?: NowPlayingStyle.ATMOSPHERIC_CLASSIC
        }

        val hasLockedPreview = !isSupporter && (
            effectivePreviewAmoled ||
                effectivePreviewPalette.requiresSupporter ||
                effectivePreviewStyle.requiresSupporter
            )

        SettingsUiState(
            savedPreferences = prefs,
            supporterState = supporter,
            previewPureBlackAmoled = effectivePreviewAmoled,
            previewAccentPalette = effectivePreviewPalette,
            previewNowPlayingStyle = effectivePreviewStyle,
            isShowingLockedPreview = hasLockedPreview
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SettingsUiState()
    )

    fun selectPureBlackAmoled(enabled: Boolean) {
        if (uiState.value.supporterState.isSupporter || !enabled) {
            previewOverride.update { it.copy(pureBlackAmoled = null) }
            viewModelScope.launch {
                preferencesRepository.setPureBlackAmoled(enabled)
            }
        } else {
            // Allow interactive visual preview even before unlocking
            previewOverride.update { it.copy(pureBlackAmoled = true) }
        }
    }

    fun selectAccentPalette(palette: AccentPalette) {
        if (uiState.value.supporterState.isSupporter || !palette.requiresSupporter) {
            previewOverride.update { it.copy(accentPalette = null) }
            viewModelScope.launch {
                preferencesRepository.setAccentPalette(palette)
            }
        } else {
            previewOverride.update { it.copy(accentPalette = palette) }
        }
    }

    fun selectNowPlayingStyle(style: NowPlayingStyle) {
        if (uiState.value.supporterState.isSupporter || !style.requiresSupporter) {
            previewOverride.update { it.copy(nowPlayingStyle = null) }
            viewModelScope.launch {
                preferencesRepository.setNowPlayingStyle(style)
            }
        } else {
            previewOverride.update { it.copy(nowPlayingStyle = style) }
        }
    }

    fun selectAppIconVariant(variant: AppIconVariant) {
        if (uiState.value.supporterState.isSupporter || !variant.requiresSupporter) {
            viewModelScope.launch {
                preferencesRepository.setAppIconVariant(variant)
                onApplyLauncherIcon(variant)
            }
        }
    }

    fun resetLockedPreview() {
        previewOverride.value = CosmeticPreviewOverride()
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
            onApplyLauncherIcon: (AppIconVariant) -> Unit
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(
                    preferencesRepository = preferencesRepository,
                    supporterManager = supporterManager,
                    onApplyLauncherIcon = onApplyLauncherIcon
                ) as T
            }
        }
    }
}
