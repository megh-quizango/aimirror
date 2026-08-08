package com.screenmirror.remotetv.smartremotecontrol.manager

import android.app.Activity
import android.content.Context
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.libraries.ads.mobile.sdk.common.AdRequest
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoadResult
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdLoaderCallback
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdPreloader
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdRequest
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.OnUserEarnedRewardListener
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardItem
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdPreloader
import com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper
import kotlinx.coroutines.flow.MutableStateFlow

object AdManager {
    val isMobileAdsInitialized = MutableStateFlow(false)

    fun loadAds(context: Context) {
        // Obsolete, use initOnboardingPreloaders for startup
    }

    fun initOnboardingPreloaders() {
        val mainIntId = RemoteConfigHelper.getMainInterstitialAdUnit()
        val languageId = RemoteConfigHelper.getLanguageNativeAdUnit()
        val introId = RemoteConfigHelper.getIntroNativeAdUnit()

        InterstitialAdPreloader.start(mainIntId, PreloadConfiguration(AdRequest.Builder(mainIntId).build(), 1))
        NativeAdPreloader.start(languageId, PreloadConfiguration(AdRequest.Builder(languageId).build(), 1))
        NativeAdPreloader.start(introId, PreloadConfiguration(AdRequest.Builder(introId).build(), 1))
    }

    fun initCoreAppPreloaders() {
        val backIntId = RemoteConfigHelper.getBackInterstitialAdUnit()
        InterstitialAdPreloader.start(backIntId, PreloadConfiguration(AdRequest.Builder(backIntId).build(), 1))
    }

    fun loadNative(context: Context, adUnitId: String, onLoaded: (NativeAd?) -> Unit) {
        val preloadResult = NativeAdPreloader.pollAd(adUnitId)
        if (preloadResult is NativeAdLoadResult.NativeAdSuccess) {
            onLoaded(preloadResult.ad)
            return
        }

        val nativeAdRequest = NativeAdRequest.Builder(adUnitId, listOf(NativeAd.NativeAdType.NATIVE)).build()
        NativeAdLoader.load(nativeAdRequest, object : NativeAdLoaderCallback {
            override fun onNativeAdLoaded(ad: NativeAd) {
                onLoaded(ad)
            }

            override fun onAdFailedToLoad(adError: LoadAdError) {
                onLoaded(null)
            }
        })
    }

    suspend fun waitForInterstitialAndShow(activity: Activity, adUnitId: String, timeoutMillis: Long = 10000L, onAdDismissed: () -> Unit) {
        val preloadedAd = InterstitialAdPreloader.pollAd(adUnitId)
        if (preloadedAd != null) {
            preloadedAd.adEventCallback = object : InterstitialAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    onAdDismissed()
                }
            }
            preloadedAd.show(activity)
            return
        }

        var interstitialAd: InterstitialAd? = null
        var isFinishedLoading = false

        val adRequest = AdRequest.Builder(adUnitId).build()
        InterstitialAd.load(
            adRequest,
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    isFinishedLoading = true
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    isFinishedLoading = true
                }
            })

        val startTime = System.currentTimeMillis()
        while (!isFinishedLoading && (System.currentTimeMillis() - startTime) < timeoutMillis) {
            kotlinx.coroutines.delay(100)
        }

        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            if (interstitialAd != null) {
                interstitialAd?.adEventCallback = object : InterstitialAdEventCallback {
                    override fun onAdDismissedFullScreenContent() {
                        onAdDismissed()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                        onAdDismissed()
                    }
                }
                interstitialAd?.show(activity)
            } else {
                onAdDismissed()
            }
        }
    }

    fun showInterstitial(activity: Activity, adUnitId: String, onAdDismissed: () -> Unit) {
        val preloadedAd = InterstitialAdPreloader.pollAd(adUnitId)
        if (preloadedAd != null) {
            preloadedAd.adEventCallback = object : InterstitialAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    onAdDismissed()
                }
            }
            preloadedAd.show(activity)
            return
        }

        val adRequest = AdRequest.Builder(adUnitId).build()
        InterstitialAd.load(
            adRequest,
            object : AdLoadCallback<InterstitialAd> {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    onAdDismissed()
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    ad.adEventCallback = object : InterstitialAdEventCallback {
                        override fun onAdDismissedFullScreenContent() {
                            onAdDismissed()
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                            onAdDismissed()
                        }
                    }
                    ad.show(activity)
                }
            })
    }

    fun showRewarded(activity: Activity, adUnitId: String, onUserEarnedReward: () -> Unit, onAdDismissed: () -> Unit) {
        val preloadedAd = RewardedAdPreloader.pollAd(adUnitId)
        if (preloadedAd != null) {
            preloadedAd.adEventCallback = object : RewardedAdEventCallback {
                override fun onAdDismissedFullScreenContent() {
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                    onAdDismissed()
                }
            }
            preloadedAd.show(activity, object : OnUserEarnedRewardListener {
                override fun onUserEarnedReward(rewardItem: RewardItem) {
                    onUserEarnedReward()
                }
            })
            return
        }

        val adRequest = AdRequest.Builder(adUnitId).build()
        RewardedAd.load(adRequest, object : AdLoadCallback<RewardedAd> {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                onAdDismissed()
            }

            override fun onAdLoaded(ad: RewardedAd) {
                ad.adEventCallback = object : RewardedAdEventCallback {
                    override fun onAdDismissedFullScreenContent() {
                        onAdDismissed()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError) {
                        onAdDismissed()
                    }
                }
                ad.show(activity, object : OnUserEarnedRewardListener {
                    override fun onUserEarnedReward(rewardItem: RewardItem) {
                        onUserEarnedReward()
                    }
                })
            }
        })
    }
}
