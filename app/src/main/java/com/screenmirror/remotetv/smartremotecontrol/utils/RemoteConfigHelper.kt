package com.screenmirror.remotetv.smartremotecontrol.utils

import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings

object RemoteConfigHelper {
    private val remoteConfig: FirebaseRemoteConfig by lazy {
        FirebaseRemoteConfig.getInstance()
    }

    fun init() {
        val configSettings = FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(3600)
            .build()
        remoteConfig.setConfigSettingsAsync(configSettings)

        // Set default values (Test IDs)
        val defaults = mapOf(
            "ad_unit_splash_banner" to "ca-app-pub-3940256099942544/6300978111",
            "ad_unit_main_banner" to "ca-app-pub-3940256099942544/2014213617",
            "ad_unit_connect_native" to "ca-app-pub-3940256099942544/2247696110",
            "ad_unit_how_to_use_native" to "ca-app-pub-3940256099942544/2247696110",
            "ad_unit_intro_native" to "ca-app-pub-3940256099942544/2247696110",
            "ad_unit_language_native" to "ca-app-pub-3940256099942544/2247696110",
            "ad_unit_screen_mirroring_native" to "ca-app-pub-3940256099942544/2247696110",
            "ad_unit_main_interstitial" to "ca-app-pub-3940256099942544/1033173712",
            "ad_unit_screen_mirroring_interstitial" to "ca-app-pub-3940256099942544/1033173712",
            "ad_unit_screen_mirroring_rewarded" to "ca-app-pub-3940256099942544/5224354917",
            "ad_unit_back_interstitial" to "ca-app-pub-3940256099942544/1033173712"
        )
        remoteConfig.setDefaultsAsync(defaults)
    }

    fun fetchAndActivate() {
        remoteConfig.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d("RemoteConfig", "Config params updated: $updated")
                } else {
                    Log.d("RemoteConfig", "Fetch failed")
                }
            }
    }

    fun getSplashBannerAdUnit(): String = remoteConfig.getString("ad_unit_splash_banner")
    fun getMainBannerAdUnit(): String = remoteConfig.getString("ad_unit_main_banner")
    fun getConnectNativeAdUnit(): String = remoteConfig.getString("ad_unit_connect_native")
    fun getHowToUseNativeAdUnit(): String = remoteConfig.getString("ad_unit_how_to_use_native")
    fun getIntroNativeAdUnit(): String = remoteConfig.getString("ad_unit_intro_native")
    fun getLanguageNativeAdUnit(): String = remoteConfig.getString("ad_unit_language_native")
    fun getScreenMirroringNativeAdUnit(): String = remoteConfig.getString("ad_unit_screen_mirroring_native")
    fun getMainInterstitialAdUnit(): String = remoteConfig.getString("ad_unit_main_interstitial")
//    fun getScreenMirroringInterstitialAdUnit(): String = remoteConfig.getString("ad_unit_screen_mirroring_interstitial")
    fun getScreenMirroringRewardedAdUnit(): String = remoteConfig.getString("ad_unit_screen_mirroring_rewarded")
    fun getBackInterstitialAdUnit(): String = remoteConfig.getString("ad_unit_back_interstitial")
}
