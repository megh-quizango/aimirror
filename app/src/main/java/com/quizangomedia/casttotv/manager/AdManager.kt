package com.quizangomedia.casttotv.manager

import android.app.Activity
import android.content.Context
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object AdManager {
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null

    private val _preloadedNativeAd = MutableStateFlow<NativeAd?>(null)
    val preloadedNativeAd: StateFlow<NativeAd?> = _preloadedNativeAd

    private var isInterstitialLoading = false
    private var isRewardedLoading = false
    private var isNativeLoading = false

    // Test Ad Units
    private const val INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
    private const val NATIVE_ID = "ca-app-pub-3940256099942544/2247696110"

    fun loadAds(context: Context) {
        loadInterstitial(context)
        loadRewarded(context)
        loadNative(context)
    }

    private fun loadInterstitial(context: Context) {
        if (interstitialAd != null || isInterstitialLoading) return
        isInterstitialLoading = true
        val adRequest = AdRequest.Builder(INTERSTITIAL_ID).build()
        InterstitialAd.load(
            adRequest,
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                    isInterstitialLoading = false
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isInterstitialLoading = false
                }
            })
    }

    private fun loadRewarded(context: Context) {
        if (rewardedAd != null || isRewardedLoading) return
        isRewardedLoading = true
        val adRequest = AdRequest.Builder(REWARDED_ID).build()
        RewardedAd.load(adRequest, object : AdLoadCallback<RewardedAd> {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                rewardedAd = null
                isRewardedLoading = false
            }

            override fun onAdLoaded(ad: RewardedAd) {
                rewardedAd = ad
                isRewardedLoading = false
            }
        })
    }

    fun loadNative(context: Context) {
        if (_preloadedNativeAd.value != null || isNativeLoading) return
        isNativeLoading = true
        val nativeAdRequest = NativeAdRequest.Builder(NATIVE_ID, listOf(NativeAd.NativeAdType.NATIVE)).build()
        NativeAdLoader.load(nativeAdRequest, object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(ad: NativeAd) {
                _preloadedNativeAd.value = ad
                isNativeLoading = false
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                isNativeLoading = false
            }
        })
    }

    fun consumeNativeAd(context: Context): NativeAd? {
        val ad = _preloadedNativeAd.value
        _preloadedNativeAd.value = null
        // Immediately start loading the next one
        loadNative(context)
        return ad
    }

    fun showInterstitial(activity: Activity, onAdDismissed: () -> Unit) {
        if (interstitialAd != null) {
            interstitialAd?.adEventCallback = object : InterstitialAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    loadInterstitial(activity)
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    interstitialAd = null
                    loadInterstitial(activity)
                    onAdDismissed()
                }
            }
            interstitialAd?.show(activity)
        } else {
            loadInterstitial(activity)
            onAdDismissed()
        }
    }

    fun showRewarded(activity: Activity, onUserEarnedReward: () -> Unit, onAdDismissed: () -> Unit) {
        if (rewardedAd != null) {
            rewardedAd?.adEventCallback = object : RewardedAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    loadRewarded(activity)
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    rewardedAd = null
                    loadRewarded(activity)
                    onAdDismissed()
                }
            }
            rewardedAd?.show(activity, object : OnUserEarnedRewardListener {
                override fun onUserEarnedReward(rewardItem: RewardItem) {
                    onUserEarnedReward()
                }
            })
        } else {
            loadRewarded(activity)
            onAdDismissed()
        }
    }
}
