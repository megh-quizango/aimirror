package com.screenmirror.remotetv.smartremotecontrol.presentation.splash


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.LanguageActivity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.MobileAds
import com.google.android.libraries.ads.mobile.sdk.initialization.InitializationConfig
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import com.screenmirror.remotetv.smartremotecontrol.ui.components.ShimmerEffect
import com.screenmirror.remotetv.smartremotecontrol.manager.AdManager
import kotlinx.coroutines.launch

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {
    override val shouldShowBackAd: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        enableEdgeToEdge()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            MobileAds.initialize(this@SplashActivity, InitializationConfig.Builder("ca-app-pub-3940256099942544~3347511713").build())
            AdManager.isMobileAdsInitialized.value = true
            
            // Wait for main thread to start preloaders as they touch AdManager state
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                AdManager.initOnboardingPreloaders()
            }
            
            com.screenmirror.remotetv.smartremotecontrol.manager.BillingManager.initialize(this@SplashActivity)
        }
        
        setContent {
            BackHandler(enabled = true) {}
            CastToTVTheme {
                SplashScreen(
                    onTimeout = {
                        startActivity(Intent(this@SplashActivity, LanguageActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    var isAdLoaded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val isMobileAdsInitialized by AdManager.isMobileAdsInitialized.collectAsState()

    LaunchedEffect(Unit) {
        // Wait for interstitial and show, then call onTimeout
        val adUnitId = com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getMainInterstitialAdUnit()
        AdManager.waitForInterstitialAndShow(context as android.app.Activity, adUnitId, 3000L) {
            onTimeout()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF030412) // Very dark navy to blend with the image bottom
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Image(
                painter = painterResource(id = R.drawable.splash_bg),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                contentScale = ContentScale.FillWidth
            )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 50.dp), // Extra padding to avoid AdMob overlap
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(3.5f))
            
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.splash_cast_to_tv).replace(": ", "\n"),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 40.sp
            )

            Spacer(modifier = Modifier.weight(0.5f))

            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(8.dp),
                color = Color(0xFF007BFF),
                trackColor = Color.Gray.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Loading Ad...",
                color = Color.White,
                fontSize = 18.sp
            )
            
            Spacer(modifier = Modifier.weight(0.5f))
        }

        // AdMob Banner at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (!isAdLoaded) {
                ShimmerEffect(modifier = Modifier.fillMaxWidth().height(50.dp))
            }
            if (isMobileAdsInitialized) {
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        AdView(ctx).also { adView ->
                            adView.resize(AdSize.BANNER)
                            val adUnit = com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getSplashBannerAdUnit()
                            val adRequest = BannerAdRequest.Builder(adUnit, AdSize.BANNER).build()
                            adView.loadAd(adRequest, object : AdLoadCallback<BannerAd> {
                                override fun onAdLoaded(ad: BannerAd) {
                                    isAdLoaded = true
                                    adView.registerBannerAd(ad, ctx as android.app.Activity)
                                }
                                override fun onAdFailedToLoad(adError: LoadAdError) {}
                            })
                        }
                    }
                )
            }
        }
    }
    }
}



