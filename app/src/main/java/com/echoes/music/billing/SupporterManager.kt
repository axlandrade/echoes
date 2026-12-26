package com.echoes.music.billing

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

object SupporterBillingConfig {
    const val PRODUCT_ID_SUPPORTER = "echoes_supporter_tier"
    const val GITHUB_REPO_URL = "https://github.com/axlandrade/echoes"
}

data class SupporterState(
    val isSupporter: Boolean = false,
    val formattedPrice: String? = null,
    val isBillingAvailable: Boolean = false,
    val isProcessing: Boolean = false,
    val distributionChannel: String = "foss",
    val statusMessage: String? = null
)

/**
 * Decouples cosmetic supporter unlocks from Google Play Billing so open-source
 * contributors can build and test Echoes without Play Console credentials.
 *
 * All audio and playback features remain 100% free regardless of this state.
 */
interface SupporterManager {
    val state: StateFlow<SupporterState>
    suspend fun refreshStatus()
    suspend fun launchSupportFlow(activity: Activity)
    suspend fun restorePurchases()
    fun clearStatusMessage()
}
