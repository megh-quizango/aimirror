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

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        AnalyticsHelper.init(this)
        RemoteConfigHelper.init()
        RemoteConfigHelper.fetchAndActivate()
        
        // Initialize Facebook SDK for App Events
        FacebookSdk.fullyInitialize()
        AppEventsLogger.activateApp(this)
        
        // Initialize Audience Network for Ads
        AudienceNetworkAds.initialize(this)
        
        // Initialize Koin
        startKoin {
            androidLogger()
            androidContext(this@MyApplication)
            modules(com.screenmirror.remotetv.smartremotecontrol.core.di.appModule)
        }
    }
}
