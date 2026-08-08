package com.screenmirror.remotetv.smartremotecontrol.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.android.gms.ads.mediation.admob.AdMobAdapter
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import kotlinx.coroutines.flow.MutableStateFlow

fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

fun runOnMainThread(action: () -> Unit) {
    if (Looper.myLooper() == Looper.getMainLooper()) {
        action()
    } else {
        Handler(Looper.getMainLooper()).post(action)
    }
}

class CachedBanner(
    val adView: AdView,
    val isReady: MutableStateFlow<Boolean> = MutableStateFlow(false),
    var isReleased: Boolean = false,
    var isLoading: Boolean = false
)

@Composable
fun CollapsibleBannerComposable(
    modifier: Modifier = Modifier,
    adUnitId: String,
    collapsePosition: String = "bottom",
    isHomeScreen: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cachedBanner = remember(adUnitId) {
        if (isHomeScreen) {
            CollapsibleBannerCache.getHomeBanner(context, adUnitId, collapsePosition)
        } else {
            CollapsibleBannerCache.getOnboardingBanner(context, adUnitId, collapsePosition)
        }
    }

    val isReady by (cachedBanner?.isReady ?: MutableStateFlow(false)).collectAsState()

    DisposableEffect(lifecycleOwner, adUnitId, cachedBanner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                CollapsibleBannerCache.pauseAd(adUnitId)
            } else if (event == Lifecycle.Event.ON_RESUME) {
                CollapsibleBannerCache.resumeAd(adUnitId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            cachedBanner?.isReleased = true
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceColorInt = remember(surfaceColor) { surfaceColor.toArgb() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(surfaceColor)
            .animateContentSize()
    ) {
        if (cachedBanner != null) {
            val adView = cachedBanner.adView

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        setBackgroundColor(surfaceColorInt)
                    }
                },
                update = { frame ->
                    if (isReady) {
                        (adView.parent as? ViewGroup)?.removeView(adView)
                        if (adView.parent == null) {
                            adView.setBackgroundColor(surfaceColorInt)
                            frame.removeAllViews()
                            frame.addView(adView)
                        }
                        frame.requestLayout()
                        frame.invalidate()
                    }
                }
            )
        }
    }
}

object CollapsibleBannerCache {
    private var homeCachedBanner: CachedBanner? = null
    private val onboardingPool = mutableMapOf<String, CachedBanner?>()

    fun getHomeBanner(
        activityContext: Context,
        adUnitId: String,
        collapsePosition: String
    ): CachedBanner {
        val existing = homeCachedBanner
        if (existing != null) {
            if (existing.adView.context == activityContext) {
                (existing.adView.parent as? ViewGroup)?.removeView(existing.adView)
                return existing
            } else {
                existing.isReleased = true
                homeCachedBanner = null
            }
        }

        val banner = createAndLoadBanner(
            activityContext,
            adUnitId,
            collapsePosition
        )
        homeCachedBanner = banner
        return banner
    }

    fun getOnboardingBanner(
        activityContext: Context,
        adUnitId: String,
        collapsePosition: String
    ): CachedBanner {
        val preloaded = onboardingPool[adUnitId]

        preloaded?.adView?.let { (it.parent as? ViewGroup)?.removeView(it) }

        val slotBusy = preloaded?.isLoading == true
        if (!slotBusy) {
            onboardingPool[adUnitId] = createAndLoadBanner(
                activityContext, adUnitId, collapsePosition
            )
        }

        return preloaded ?: run {
            createAndLoadBanner(activityContext, adUnitId, collapsePosition)
        }
    }

    private fun createAndLoadBanner(
        activityContext: Context,
        adUnitId: String,
        collapsePosition: String
    ): CachedBanner {
        val isReady = MutableStateFlow(false)
        val adView = AdView(activityContext).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            )
            setBackgroundColor(android.graphics.Color.parseColor("#0F2C59"))
            resize(getAdaptiveAdSize(activityContext))
        }
        val cachedBanner = CachedBanner(adView, isReady)

        fun buildAdRequest(requestAdUnitId: String): BannerAdRequest {
            val extras = Bundle()
            extras.putString("collapsible", collapsePosition)
            extras.putString("collapsible_request_id", java.util.UUID.randomUUID().toString())
            return BannerAdRequest.Builder(requestAdUnitId, getAdaptiveAdSize(activityContext))
                .setGoogleExtrasBundle(extras)
                .build()
        }

        var loadBanner: ((String) -> Unit)? = null
        
        loadBanner = { requestAdUnitId ->
            if (!cachedBanner.isReleased && !cachedBanner.isLoading) {
                cachedBanner.isLoading = true

                adView.loadAd(buildAdRequest(requestAdUnitId), object : AdLoadCallback<BannerAd> {
                    override fun onAdLoaded(ad: BannerAd) {
                        runOnMainThread {
                            cachedBanner.isLoading = false
                            if (cachedBanner.isReleased) return@runOnMainThread

                            val activity = activityContext.findActivity()
                            if (activity != null) {
                                adView.apply { registerBannerAd(ad, activity) }
                                isReady.value = true
                            }
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        runOnMainThread {
                            cachedBanner.isLoading = false
                            if (cachedBanner.isReleased) return@runOnMainThread
                        }
                    }
                })
            }
        }

        loadBanner!!(adUnitId)
        return cachedBanner
    }

    fun pauseAd(adUnitId: String) {}
    fun resumeAd(adUnitId: String) {}
}

private fun getAdaptiveAdSize(context: Context): AdSize {
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    @Suppress("DEPRECATION")
    val display = windowManager.defaultDisplay
    val outMetrics = DisplayMetrics()
    @Suppress("DEPRECATION")
    display.getMetrics(outMetrics)

    val density = outMetrics.density
    val adWidthPixels = outMetrics.widthPixels.toFloat()
    val adWidth = (adWidthPixels / density).toInt()

    @Suppress("DEPRECATION")
    return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth)
}
