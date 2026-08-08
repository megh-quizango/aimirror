package com.screenmirror.remotetv.smartremotecontrol

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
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
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import com.screenmirror.remotetv.smartremotecontrol.manager.AdManager

class LanguageActivity : BaseActivity() {
    override val shouldShowBackAd: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        
        enableEdgeToEdge()
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
        
        val isFromSettings = intent.getBooleanExtra("isFromSettings", false)
        
        setContent {
            androidx.activity.compose.BackHandler(enabled = !isFromSettings) {}
            CastToTVTheme {
                LanguageScreen(
                    isFromSettings = isFromSettings,
                    onBackClick = { finish() },
                    onSaveClick = { langName ->
                        val code = when(langName) {
                            "English" -> "en"
                            "Hindi" -> "hi"
                            "Español" -> "es"
                            "Deutsch" -> "de"
                            else -> ""
                        }
                        com.screenmirror.remotetv.smartremotecontrol.utils.LocaleHelper.setLanguage(this, code)
                        
                        if (isFromSettings) {
                            startActivity(Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            })
                        } else {
                            startActivity(Intent(this, IntroActivity::class.java))
                        }
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun LanguageScreen(
    isFromSettings: Boolean = false,
    onBackClick: () -> Unit = {},
    onSaveClick: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentLangCode = com.screenmirror.remotetv.smartremotecontrol.utils.LocaleHelper.getLanguage(context)
    val defaultSelection = when(currentLangCode) {
        "en" -> "English"
        "hi" -> "Hindi"
        "es" -> "Español"
        "de" -> "Deutsch"
        else -> "System Default"
    }
    var selectedLanguage by remember { mutableStateOf(defaultSelection) }
    val languages = listOf("System Default", "English", "Hindi", "Español", "Deutsch")
    
    var nativeAd by remember { mutableStateOf<com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd?>(null) }
    
    LaunchedEffect(Unit) {
        com.screenmirror.remotetv.smartremotecontrol.manager.AdManager.loadNative(
            context,
            com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getLanguageNativeAdUnit()
        ) { ad ->
            nativeAd = ad
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF030412),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isFromSettings) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.back),
                            contentDescription = "Back",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onBackClick() },

                        )
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.language_title),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                androidx.compose.material3.Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Save",
                    tint = Color.White,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onSaveClick(selectedLanguage) }
                )
            }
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
                            .background(Color.White)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                val adView = LayoutInflater.from(ctx).inflate(R.layout.ad_unified, null) as NativeAdView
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
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .background(Color.White)
                    ) {
                        com.screenmirror.remotetv.smartremotecontrol.ui.components.ShimmerEffect(modifier = Modifier.fillMaxSize())
                    }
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
