package com.screenmirror.remotetv.smartremotecontrol

import android.app.Application
import com.facebook.FacebookSdk
import com.facebook.appevents.AppEventsLogger
import com.facebook.ads.AudienceNetworkAds
import com.google.firebase.FirebaseApp
import com.screenmirror.remotetv.smartremotecontrol.utils.AnalyticsHelper
import com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase on main thread (required by some plugins)
        FirebaseApp.initializeApp(this)
        
        // Initialize Koin first so DI is ready
        startKoin {
            androidLogger()
            androidContext(this@MyApplication)
            modules(com.screenmirror.remotetv.smartremotecontrol.core.di.appModule)
        }

        // Run non-critical initializations in background
        CoroutineScope(Dispatchers.Default).launch {
            AnalyticsHelper.init(this@MyApplication)
            RemoteConfigHelper.init()
            RemoteConfigHelper.fetchAndActivate()
            
            // Initialize Facebook SDK for App Events
            FacebookSdk.fullyInitialize()
            AppEventsLogger.activateApp(this@MyApplication)
            
            // Initialize Audience Network for Ads
            AudienceNetworkAds.initialize(this@MyApplication)
        }
    }
}
