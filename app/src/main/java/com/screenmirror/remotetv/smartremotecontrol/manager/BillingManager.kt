package com.screenmirror.remotetv.smartremotecontrol.manager

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import androidx.core.content.edit

object BillingManager : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private lateinit var billingClient: BillingClient
    private lateinit var sharedPreferences: SharedPreferences
    
    // Placeholder SKUs - update these with actual Google Play product IDs
    const val PREMIUM_YEARLY = "premium_yearly"
    const val PREMIUM_LIFETIME = "premium_lifetime"

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()
    
    private val _productDetailsList = MutableStateFlow<List<ProductDetails>>(emptyList())
    val productDetailsList: StateFlow<List<ProductDetails>> = _productDetailsList.asStateFlow()

    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences("casttotv_prefs", Context.MODE_PRIVATE)
        _isPremium.value = sharedPreferences.getBoolean("is_premium", false)
        
        val pendingPurchasesParams = PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases(pendingPurchasesParams)
            .build()
            
        connectToPlayBilling()
    }

    private fun connectToPlayBilling() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails()
                    queryPurchases()
                }
            }
            override fun onBillingServiceDisconnected() {
                // Retry connection logic could go here
            }
        })
    }

    private fun queryProductDetails() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PREMIUM_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PREMIUM_LIFETIME)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        
        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()
        
        scope.launch {
            val result = billingClient.queryProductDetails(params)
            if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                _productDetailsList.value = result.productDetailsList ?: emptyList()
            }
        }
    }

    fun launchBillingFlow(activity: Activity, productDetails: ProductDetails) {
        val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: ""
        
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .apply {
                    if (productDetails.productType == BillingClient.ProductType.SUBS && offerToken.isNotEmpty()) {
                        setOfferToken(offerToken)
                    }
                }
                .build()
        )
        
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()
            
        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        }
    }
    
    private fun queryPurchases() {
        if (!billingClient.isReady) return
        
        scope.launch {
            val subsParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
            val subsResult = billingClient.queryPurchasesAsync(subsParams)
            
            var hasActiveSub = false
            if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                for (purchase in subsResult.purchasesList) {
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        hasActiveSub = true
                        handlePurchase(purchase)
                    }
                }
            }
            
            val inappParams = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
            val inappResult = billingClient.queryPurchasesAsync(inappParams)
            var hasActiveInapp = false
            if (inappResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                for (purchase in inappResult.purchasesList) {
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        hasActiveInapp = true
                        handlePurchase(purchase)
                    }
                }
            }
            
            val premium = hasActiveSub || hasActiveInapp
            setPremiumState(premium)
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            setPremiumState(true)
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                scope.launch {
                    billingClient.acknowledgePurchase(acknowledgePurchaseParams) { }
                }
            }
        }
    }
    
    private fun setPremiumState(isPremium: Boolean) {
        _isPremium.value = isPremium
        sharedPreferences.edit { putBoolean("is_premium", isPremium) }
    }
}
