package com.screenmirror.remotetv.smartremotecontrol

import android.content.Context
import androidx.activity.ComponentActivity
import com.screenmirror.remotetv.smartremotecontrol.utils.LocaleHelper

open class BaseActivity : ComponentActivity() {
    
    open val shouldShowBackAd: Boolean = true

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                performBackPress()
            }
        })
    }

    companion object {
        private var backPressCount = 0
    }

    fun performBackPress() {
        if (shouldShowBackAd) {
            backPressCount++
            if (backPressCount % 6 == 0) {
                val adUnitId = com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getBackInterstitialAdUnit()
                com.screenmirror.remotetv.smartremotecontrol.manager.AdManager.showInterstitial(this, adUnitId) {
                    finish()
                }
            } else {
                finish()
            }
        } else {
            finish()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLocale(newBase))
    }

    override fun onResume() {
        super.onResume()
        com.screenmirror.remotetv.smartremotecontrol.utils.AnalyticsHelper.logScreenView(
            javaClass.simpleName,
            javaClass.simpleName
        )
    }
}
