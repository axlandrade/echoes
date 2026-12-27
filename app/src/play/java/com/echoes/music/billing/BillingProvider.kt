package com.echoes.music.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.echoes.music.R
import com.echoes.music.domain.repository.PreferencesRepository
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Google Play Store (`play`) implementation of [SupporterManager].
 * Manages the non-consumable one-time supporter purchase, automatic restoration
 * on startup, and offline caching in [PreferencesRepository].
 */
class PlaySupporterManager(
    context: Context,
    private val preferencesRepository: PreferencesRepository
) : SupporterManager {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val connectionMutex = Mutex()
    private var cachedProductDetails: ProductDetails? = null

    private val _isSupporter = MutableStateFlow(false)
    override val isSupporter: StateFlow<Boolean> = _isSupporter.asStateFlow()

    private val _state = MutableStateFlow(
        SupporterState(
            isSupporter = false,
            formattedPrice = null,
            isBillingAvailable = false,
            isProcessing = false
        )
    )
    override val state: StateFlow<SupporterState> = _state.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        scope.launch {
            handlePurchasesUpdated(billingResult, purchases.orEmpty())
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    init {
        scope.launch {
            preferencesRepository.themePreferences.collect { prefs ->
                if (prefs.supporterUnlocked) {
                    setUnlockedState(unlocked = true)
                }
            }
        }
        // Automatically query product price & restore existing purchase on startup
        scope.launch {
            refreshStatus()
        }
    }

    override suspend fun refreshStatus() {
        val connected = ensureConnected()
        _state.update { it.copy(isBillingAvailable = connected) }
        if (!connected) return

        querySupporterProductDetails()
        queryOwnedPurchases(showFeedback = false)
    }

    override suspend fun launchSupportFlow(activity: Activity) {
        _state.update { it.copy(isProcessing = true, statusMessage = null) }

        val connected = ensureConnected()
        if (!connected) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    isBillingAvailable = false,
                    statusMessage = appContext.getString(R.string.billing_unavailable)
                )
            }
            return
        }

        val details = cachedProductDetails ?: querySupporterProductDetails()
        if (details == null) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = appContext.getString(R.string.billing_item_unavailable)
                )
            }
            return
        }

        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .build()

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()

        val launchResult = billingClient.launchBillingFlow(activity, flowParams)
        if (launchResult.responseCode != BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = appContext.getString(
                        R.string.billing_launch_failed,
                        launchResult.responseCode
                    )
                )
            }
        }
    }

    override suspend fun restorePurchases() {
        _state.update { it.copy(isProcessing = true, statusMessage = null) }
        val connected = ensureConnected()
        if (!connected) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = appContext.getString(R.string.billing_no_connection)
                )
            }
            return
        }
        queryOwnedPurchases(showFeedback = true)
    }

    override fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun setUnlockedState(unlocked: Boolean, message: String? = null) {
        _isSupporter.value = unlocked
        _state.update { current ->
            current.copy(
                isSupporter = unlocked,
                isProcessing = false,
                statusMessage = message ?: current.statusMessage
            )
        }
    }

    private suspend fun ensureConnected(): Boolean = connectionMutex.withLock {
        if (billingClient.isReady) return@withLock true

        suspendCancellableCoroutine { continuation ->
            var resumed = false
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (!resumed && continuation.isActive) {
                        resumed = true
                        continuation.resume(billingResult.responseCode == BillingResponseCode.OK)
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(isBillingAvailable = false) }
                    if (!resumed && continuation.isActive) {
                        resumed = true
                        continuation.resume(false)
                    }
                }
            })
        }
    }

    private suspend fun querySupporterProductDetails(): ProductDetails? {
        val product = QueryProductDetailsParams.Product.newBuilder()
            .setProductId(SupporterBillingConfig.PRODUCT_ID_SUPPORTER)
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(listOf(product))
            .build()

        val result = billingClient.queryProductDetails(params)
        if (result.billingResult.responseCode != BillingResponseCode.OK) {
            return null
        }

        val details = result.productDetailsList?.firstOrNull()
        cachedProductDetails = details
        _state.update {
            it.copy(
                formattedPrice = details?.oneTimePurchaseOfferDetails?.formattedPrice,
                isBillingAvailable = true
            )
        }
        return details
    }

    private suspend fun queryOwnedPurchases(showFeedback: Boolean) {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val result = billingClient.queryPurchasesAsync(params)
        if (result.billingResult.responseCode != BillingResponseCode.OK) {
            _state.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = if (showFeedback) {
                        appContext.getString(R.string.billing_query_failed)
                    } else {
                        it.statusMessage
                    }
                )
            }
            return
        }

        val supporterPurchase = result.purchasesList.firstOrNull { purchase ->
            purchase.products.contains(SupporterBillingConfig.PRODUCT_ID_SUPPORTER) &&
                purchase.purchaseState == Purchase.PurchaseState.PURCHASED
        }

        if (supporterPurchase != null) {
            acknowledgeAndUnlock(supporterPurchase)
        } else {
            preferencesRepository.setSupporterUnlocked(false)
            _isSupporter.value = false
            _state.update {
                it.copy(
                    isSupporter = false,
                    isProcessing = false,
                    statusMessage = if (showFeedback) {
                        appContext.getString(R.string.billing_no_previous_purchase)
                    } else {
                        it.statusMessage
                    }
                )
            }
        }
    }

    private suspend fun handlePurchasesUpdated(
        billingResult: BillingResult,
        purchases: List<Purchase>
    ) {
        when (billingResult.responseCode) {
            BillingResponseCode.OK -> {
                val validPurchase = purchases.firstOrNull {
                    it.products.contains(SupporterBillingConfig.PRODUCT_ID_SUPPORTER)
                }
                if (validPurchase == null) {
                    _state.update { it.copy(isProcessing = false) }
                    return
                }
                when (validPurchase.purchaseState) {
                    Purchase.PurchaseState.PURCHASED -> acknowledgeAndUnlock(validPurchase)
                    Purchase.PurchaseState.PENDING -> {
                        _state.update {
                            it.copy(
                                isProcessing = false,
                                statusMessage = appContext.getString(R.string.billing_pending)
                            )
                        }
                    }
                    else -> _state.update { it.copy(isProcessing = false) }
                }
            }
            BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(isProcessing = false) }
            }
            BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryOwnedPurchases(showFeedback = false)
            }
            else -> {
                _state.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = appContext.getString(
                            R.string.billing_complete_failed,
                            billingResult.responseCode
                        )
                    )
                }
            }
        }
    }

    private suspend fun acknowledgeAndUnlock(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val ackParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            val ackResult = billingClient.acknowledgePurchase(ackParams)
            if (ackResult.responseCode != BillingResponseCode.OK) {
                _state.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = appContext.getString(R.string.billing_ack_failed)
                    )
                }
                return
            }
        }

        preferencesRepository.setSupporterUnlocked(true)
        setUnlockedState(unlocked = true, message = null)
    }
}

object BillingProvider {
    fun create(
        context: Context,
        preferencesRepository: PreferencesRepository
    ): SupporterManager {
        return PlaySupporterManager(
            context = context,
            preferencesRepository = preferencesRepository
        )
    }
}
