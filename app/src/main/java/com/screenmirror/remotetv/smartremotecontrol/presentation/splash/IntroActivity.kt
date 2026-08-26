package com.screenmirror.remotetv.smartremotecontrol.presentation.splash


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import com.screenmirror.remotetv.smartremotecontrol.presentation.main.MainActivity
import com.screenmirror.remotetv.smartremotecontrol.PermissionActivity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import kotlinx.coroutines.launch

class IntroActivity : BaseActivity() {
    override val shouldShowBackAd: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        enableEdgeToEdge()
        setContent {
            BackHandler(enabled = true) {}
            CastToTVTheme {
                IntroScreen(
                    onFinish = {
                        val permissionsToCheck = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            arrayOf(
                                Manifest.permission.READ_MEDIA_IMAGES,
                                Manifest.permission.READ_MEDIA_VIDEO,
                                Manifest.permission.READ_MEDIA_AUDIO
                            )
                        } else {
                            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }

                        val allGranted = permissionsToCheck.all {
                            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
                        }

                        if (allGranted) {
                            startActivity(Intent(this, MainActivity::class.java))
                        } else {
                            startActivity(Intent(this, PermissionActivity::class.java))
                        }
                        finish()
                    }
                )
            }
        }
    }
}

data class IntroSlide(val title: String, val imageRes: Int)

@Composable
fun IntroScreen(onFinish: () -> Unit) {
    val slides = listOf(
        IntroSlide(androidx.compose.ui.res.stringResource(R.string.intro_slide_1_title), R.drawable.t1),
        IntroSlide(androidx.compose.ui.res.stringResource(R.string.intro_slide_2_title), R.drawable.t2),
        IntroSlide(androidx.compose.ui.res.stringResource(R.string.intro_slide_3_title), R.drawable.t3),
        IntroSlide(androidx.compose.ui.res.stringResource(R.string.intro_slide_4_title), R.drawable.t4)
    )

    val totalPages = slides.size + 1
    val pagerState = rememberPagerState(pageCount = { totalPages })
    val coroutineScope = rememberCoroutineScope()
    
//    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(Unit) {
        com.screenmirror.remotetv.smartremotecontrol.manager.AdManager.loadNative(
            com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getIntroNativeAdUnit()
        ) { ad ->
            nativeAd = ad
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF010119) // Dark background to match gradient bottom
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                if (page == 2) {
                    if (nativeAd != null) {
                        AndroidView(
                            factory = { ctx ->
                                val adView = LayoutInflater.from(ctx).inflate(R.layout.ad_unified_fullscreen, null) as NativeAdView
                                adView.layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                populateNativeAdView(nativeAd!!, adView)
                                adView
                            },
                            update = { adView ->
                                populateNativeAdView(nativeAd!!, adView)
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                        ) {
                            com.screenmirror.remotetv.smartremotecontrol.ui.components.ShimmerEffect(modifier = Modifier.fillMaxSize())
                        }
                    }
                } else {
                    val slideIndex = if (page < 2) page else page - 1
                    val slide = slides[slideIndex]
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Image at the top
                        Image(
                            painter = painterResource(id = slide.imageRes),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter),
                            contentScale = ContentScale.FillWidth
                        )

                        // Gradient overlay to ensure text legibility
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.45f)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        0.085f to Color(0x00060B10),
                                        0.5425f to Color(0xFF010119),
                                        1.0f to Color(0xFF010119)
                                    )
                                )
                        )

                        // Text Content
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 88.dp) // Leave less space for tighter vertical spacing
                        ) {
                            Text(
                                text = slide.title,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.W500,
                                lineHeight = 32.sp
                            )
                        }
                    }
                }
            }

            // Bottom Bar (Indicators and Next/Start Button)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Page Indicators
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(totalPages) { iteration ->
                        val isSelected = pagerState.currentPage == iteration
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 24.dp else 8.dp, 8.dp)
                                .clip(if (isSelected) RoundedCornerShape(4.dp) else CircleShape)
                                .background(if (isSelected) Color.White else Color.Gray.copy(alpha = 0.5f))
                        )
                    }
                }

                // Next / Start Button
                val isLastPage = pagerState.currentPage == totalPages - 1
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .border(1.dp, Color.White, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable {
                            if (isLastPage) {
                                onFinish()
                            } else {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        }
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLastPage) androidx.compose.ui.res.stringResource(R.string.intro_start) else androidx.compose.ui.res.stringResource(R.string.intro_next),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun populateNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
    adView.headlineView = adView.findViewById(R.id.ad_headline)
    adView.bodyView = adView.findViewById(R.id.ad_body)
    adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
    adView.iconView = adView.findViewById(R.id.ad_app_icon)

    (adView.headlineView as TextView).text = nativeAd.headline
    
    if (nativeAd.body == null) {
        adView.bodyView?.visibility = android.view.View.INVISIBLE
    } else {
        adView.bodyView?.visibility = android.view.View.VISIBLE
        (adView.bodyView as TextView).text = nativeAd.body
    }

    if (nativeAd.callToAction == null) {
        adView.callToActionView?.visibility = android.view.View.INVISIBLE
    } else {
        adView.callToActionView?.visibility = android.view.View.VISIBLE
        (adView.callToActionView as Button).text = nativeAd.callToAction
    }

    if (nativeAd.icon == null) {
        adView.iconView?.visibility = android.view.View.GONE
    } else {
        (adView.iconView as ImageView).setImageDrawable(nativeAd.icon?.drawable)
        adView.iconView?.visibility = android.view.View.VISIBLE
    }

    val mediaView: com.google.android.libraries.ads.mobile.sdk.nativead.MediaView? = adView.findViewById(R.id.ad_media)
    adView.registerNativeAd(nativeAd, mediaView)
}



