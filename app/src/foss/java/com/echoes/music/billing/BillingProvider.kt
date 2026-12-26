package com.echoes.music.billing

import android.app.Activity
import android.content.Context
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pure open-source implementation of [SupporterManager] for GitHub / FOSS builds.
 * Contains zero proprietary dependencies and persists local supporter preview toggles
 * in [PreferencesRepository].
 */
class FossSupporterManager(
    private val preferencesRepository: PreferencesRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate
) : SupporterManager {

    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    private val _state = MutableStateFlow(
        SupporterState(
            isSupporter = true,
            formattedPrice = null,
            isBillingAvailable = false,
            isProcessing = false,
            distributionChannel = "foss",
            statusMessage = null
        )
    )
    override val state: StateFlow<SupporterState> = _state.asStateFlow()

    init {
        scope.launch {
            preferencesRepository.themePreferences.collect { prefs ->
                _state.update { current ->
                    current.copy(isSupporter = prefs.supporterUnlocked)
                }
            }
        }
    }

    override suspend fun refreshStatus() {
        val unlocked = preferencesRepository.themePreferences.first().supporterUnlocked
        _state.update { it.copy(isSupporter = unlocked) }
    }

    override suspend fun launchSupportFlow(activity: Activity) {
        toggleLocalSupporterMode()
    }

    override suspend fun restorePurchases() {
        preferencesRepository.setSupporterUnlocked(true)
        _state.update {
            it.copy(
                isSupporter = true,
                statusMessage = "Extras cosméticos ativados na build Open Source."
            )
        }
    }

    override fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private suspend fun toggleLocalSupporterMode() {
        val nextUnlocked = !_state.value.isSupporter
        preferencesRepository.setSupporterUnlocked(nextUnlocked)
        _state.update {
            it.copy(
                isSupporter = nextUnlocked,
                statusMessage = if (nextUnlocked) {
                    "Modo Apoiador ativado (build FOSS)."
                } else {
                    "Modo Padrão ativado para pré-visualização."
                }
            )
        }
    }
}

object BillingProvider {
    fun create(
        @Suppress("UNUSED_PARAMETER") context: Context,
        preferencesRepository: PreferencesRepository
    ): SupporterManager {
        return FossSupporterManager(preferencesRepository = preferencesRepository)
    }
}
