package com.quizangomedia.casttotv

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
// Removed Icons import
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.quizangomedia.casttotv.ui.theme.CastToTVTheme
import com.quizangomedia.casttotv.manager.AdManager

class LanguageActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        enableEdgeToEdge()
        setContent {
            BackHandler(enabled = true) {}
            CastToTVTheme {
                LanguageScreen(
                    onSaveClick = { langName ->
                        val code = when(langName) {
                            "English" -> "en"
                            "Hindi" -> "hi"
                            "Español" -> "es"
                            "Deutsch" -> "de"
                            else -> ""
                        }
                        com.quizangomedia.casttotv.utils.LocaleHelper.setLanguage(this, code)
                        startActivity(Intent(this, IntroActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun LanguageScreen(onSaveClick: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentLangCode = com.quizangomedia.casttotv.utils.LocaleHelper.getLanguage(context)
    val defaultSelection = when(currentLangCode) {
        "en" -> "English"
        "hi" -> "Hindi"
        "es" -> "Español"
        "de" -> "Deutsch"
        else -> "System Default"
    }
    var selectedLanguage by remember { mutableStateOf(defaultSelection) }
    val languages = listOf("System Default", "English", "Hindi", "Español", "Deutsch")
    
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    
    LaunchedEffect(Unit) {
        nativeAd = AdManager.consumeNativeAd(context)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF030412),
        topBar = {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.language_title),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .statusBarsPadding()
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                if (nativeAd != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(8.dp)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                val adView = LayoutInflater.from(ctx).inflate(R.layout.ad_native_banner, null) as NativeAdView
                               val mediaView: com.google.android.libraries.ads.mobile.sdk.nativead.MediaView? = adView.findViewById(R.id.ad_media)
                        adView.registerNativeAd(nativeAd!!, mediaView)
                                adView
                            },
                            update = { adView ->
                                populateNativeAdView(nativeAd!!, adView)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(8.dp)
                    ) {
                        com.quizangomedia.casttotv.ui.components.ShimmerEffect(modifier = Modifier.fillMaxSize())
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFF1E85FF))
                        .drawWithContent {
                            drawContent()
                            // Simulate inset shadow / top glow: 0px 6px 10px 0px #FFFFFF40
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.4f
                                )
                            )
                        }
                        .clickable { onSaveClick(selectedLanguage) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(androidx.compose.ui.res.stringResource(R.string.language_save), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(languages) { language ->
                LanguageItem(
                    language = language,
                    isSelected = language == selectedLanguage,
                    onClick = { selectedLanguage = language }
                )
            }
        }
    }
}

@Composable
fun LanguageItem(language: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = language,
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(0xFF2196F3), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.White, fontSize = 14.sp)
            }
        } else {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(2.dp, Color.Gray, RoundedCornerShape(12.dp))
            )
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
