package com.echoes.music.billing

import android.app.Activity
import android.content.Context
import com.echoes.music.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pure Open Source (`foss`) implementation of [SupporterManager].
 * Zero proprietary dependencies; [isSupporter] is permanently `true` with all
 * cosmetic features unlocked by default.
 */
class FossSupporterManager : SupporterManager {

    private val _isSupporter = MutableStateFlow(true)
    override val isSupporter: StateFlow<Boolean> = _isSupporter.asStateFlow()

    private val _state = MutableStateFlow(
        SupporterState(
            isSupporter = true,
            formattedPrice = null,
            isBillingAvailable = false,
            isProcessing = false,
            statusMessage = null
        )
    )
    override val state: StateFlow<SupporterState> = _state.asStateFlow()

    override suspend fun refreshStatus() = Unit

    override suspend fun launchSupportFlow(activity: Activity) = Unit

    override suspend fun restorePurchases() = Unit

    override fun clearStatusMessage() = Unit
}

object BillingProvider {
    fun create(
        @Suppress("UNUSED_PARAMETER") context: Context,
        @Suppress("UNUSED_PARAMETER") preferencesRepository: PreferencesRepository
    ): SupporterManager {
        return FossSupporterManager()
    }
}
