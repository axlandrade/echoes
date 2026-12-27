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
    val statusMessage: String? = null
)

/**
 * Common supporter contract shared across product flavors without leaking
 * Google Play Billing types into the main source set.
 *
 * - In `foss`: [isSupporter] is always `true` (100% unlocked out of the box).
 * - In `play`: [isSupporter] reflects the non-consumable Google Play purchase state.
 */
interface SupporterManager {
    val isSupporter: StateFlow<Boolean>
    val state: StateFlow<SupporterState>

    suspend fun refreshStatus()
    suspend fun launchSupportFlow(activity: Activity)
    suspend fun restorePurchases()
    fun clearStatusMessage()
}
