package com.screenmirror.remotetv.smartremotecontrol

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.net.wifi.WifiManager
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.google.android.gms.ads.AdError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import kotlinx.coroutines.launch
import android.media.projection.MediaProjectionManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Context
import androidx.activity.compose.BackHandler
import com.screenmirror.remotetv.smartremotecontrol.service.ScreenRecorderService
import com.screenmirror.remotetv.smartremotecontrol.manager.AdManager

class ScreenMirroringActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        val initialTab = intent.getStringExtra("selectedTab") ?: "Smart TV"
        enableEdgeToEdge()
        setContent {
            BackHandler {
                performBackPress()
            }
            CastToTVTheme {
                ScreenMirroringScreen(
                    initialTab = initialTab,
                    onBackClick = {
                        performBackPress()
                    },
                    onStartClick = { tab ->
                        if (tab == "Smart TV") {
                            try {
                                startActivity(Intent("android.settings.CAST_SETTINGS"))
                            } catch (e: Exception) {
                                try {
                                    startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
                                } catch (e2: Exception) {
                                    // Ignore if not supported
                                }
                            }
                        } else {
                            // Web Browser Mirroring logic is handled inside Composable now
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ScreenMirroringScreen(initialTab: String = "Smart TV", onBackClick: () -> Unit, onStartClick: (String) -> Unit) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    var showHowToUseDialog by remember { mutableStateOf(false) }
    var showAdDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val serviceIntent = Intent(context, ScreenRecorderService::class.java).apply {
                putExtra("code", result.resultCode)
                putExtra("data", result.data)
            }
            context.startForegroundService(serviceIntent)
        }
    }

    LaunchedEffect(Unit) {
        com.screenmirror.remotetv.smartremotecontrol.manager.AdManager.loadNative(
            context,
            com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getScreenMirroringNativeAdUnit()
        ) { ad ->
            nativeAd = ad
        }
    }

    if (showHowToUseDialog) {
        HowToUseDialog(onDismiss = { showHowToUseDialog = false })
    }

    if (showAdDialog) {
        AdWatchDialog(
            onDismiss = { showAdDialog = false },
            onAdComplete = {
                showAdDialog = false
                if (selectedTab == "Smart TV") {
                    onStartClick(selectedTab)
                } else {
                    val projectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                    launcher.launch(projectionManager.createScreenCaptureIntent())
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF030412),
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(vertical = 16.dp, horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.back),
                        contentDescription = "Back",
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { onBackClick() }
                    )
                    
                    Text(
                        text = "Screen Mirroring",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.size(40.dp)) // For balancing center alignment
                }
                
                // Tabs
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selectedTab == "Smart TV") Color(0xFF1E85FF) else Color(0xFF2C2C35))
                            .clickable { selectedTab = "Smart TV" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(if (selectedTab == "Web Browser") Color(0xFF1E85FF) else Color(0xFF2C2C35))
                            .clickable { selectedTab = "Web Browser" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(androidx.compose.ui.res.stringResource(R.string.screen_mirroring_web_browser), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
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
                                adView.layoutParams = android.view.ViewGroup.LayoutParams(
                                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                                )
                                populateNativeAdView(nativeAd!!, adView)
                                adView
                            },
                            update = { adView ->
                                populateNativeAdView(nativeAd!!, adView)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Icon
            val composition by rememberLottieComposition(LottieCompositionSpec.Asset("screen_mirror.json"))
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Instructions
            if (selectedTab == "Smart TV") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    InstructionText(androidx.compose.ui.res.stringResource(R.string.screen_mirroring_instruction_1))
                    Spacer(modifier = Modifier.height(12.dp))
                    InstructionText(androidx.compose.ui.res.stringResource(R.string.screen_mirroring_instruction_2))
                    Spacer(modifier = Modifier.height(12.dp))
                    InstructionText(androidx.compose.ui.res.stringResource(R.string.screen_mirroring_instruction_3))
                }
            } else {
                val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                @Suppress("DEPRECATION")
                val ipAddress = android.text.format.Formatter.formatIpAddress(wifiManager.connectionInfo.ipAddress)
                val ipUrl = "http://$ipAddress:8080"

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(24.dp).background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("1", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Make sure your phone and cast device are connected to the same Wi-Fi.",
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier.size(24.dp).background(Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("2", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Open this website on the other device:",
                                color = Color.White,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ipUrl,
                                color = Color(0xFF1E85FF),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "The IP address may change every time you connect, so please make sure each number is entered correctly in the browser address bar.",
                                color = Color.Gray,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Buttons or Disclaimer
            if (selectedTab == "Smart TV") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, Color(0xFF1E85FF), RoundedCornerShape(100.dp))
                        .clip(RoundedCornerShape(100.dp))
                        .clickable { showHowToUseDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.how_to_use_title),
                        color = Color(0xFF1E85FF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(Color(0xFF1E85FF))
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.4f
                            )
                        )
                    }
                    .clickable { showAdDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.intro_start),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            if (selectedTab == "Web Browser") {
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.screen_mirroring_dont_leave),
                    color = Color.Gray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AdWatchDialog(onDismiss: () -> Unit, onAdComplete: () -> Unit) {
    val context = LocalContext.current
    var isRewarded = false

    val showAdAndComplete = {
        AdManager.showRewarded(
            activity = context as Activity,
            adUnitId = com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getScreenMirroringRewardedAdUnit(),
            onUserEarnedReward = { isRewarded = true },
            onAdDismissed = {
                if (isRewarded) {
                    onAdComplete()
                } else {
                    // Fallback if they closed early, usually don't proceed, 
                    // but we will let them close the dialog at least.
                    onDismiss()
                }
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                // Top close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Text(
                            text = "✕",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hu5),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.height(320.dp)) {
                        Text(
                            text = "Screen Mirroring",
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Please watch ads to use this feature!",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFF1E85FF))
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                        startY = 0f,
                                        endY = size.height * 0.4f
                                    )
                                )
                            }
                            .clickable { showAdAndComplete() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Watch Video to Mirroring",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HowToUseDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            val pagerState = rememberPagerState(pageCount = { 4 })
            val coroutineScope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                // Top close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, end = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Text(
                            text = "✕",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Image Area
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when (page) {
                                0 -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.hu1),
                                            contentDescription = null,
                                            modifier = Modifier.size(90.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Image(
                                            painter = painterResource(id = R.drawable.hu1a),
                                            contentDescription = null,
                                            modifier = Modifier.size(110.dp)
                                        )
                                    }
                                }
                                1 -> {
                                    Image(
                                        painter = painterResource(id = R.drawable.hu2),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp)
                                            .border(1.dp, Color(0xFF1E85FF), RoundedCornerShape(12.dp))
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                2 -> {
                                    Image(
                                        painter = painterResource(id = R.drawable.hu3),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp)
                                            .border(1.dp, Color(0xFF1E85FF), RoundedCornerShape(12.dp))
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                3 -> {
                                    Image(
                                        painter = painterResource(id = R.drawable.hu4),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize().padding(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Text Area
                        when (page) {
                            0 -> {
                                Text(
                                    text = "A application that helps you control TV & share pictures, video, music, the screen is easy",
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.height(320.dp)
                                )
                            }
                            1 -> {
                                Text(
                                    text = "Share fun content with family and friends via the TV screen.",
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.height(320.dp)
                                )
                            }
                            2 -> {
                                Text(
                                    text = "Connection application for device Chromecast, Roku, Xbox, Fire TV, LG TV, Samsung...",
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.height(320.dp)
                                )
                            }
                            3 -> {
                                Text(
                                    text = "Successfully Connect Your Device",
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp,
                                    modifier = Modifier.height(320.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Bottom Navigation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(48.dp),
                ) {
                    if (pagerState.currentPage > 0) {
                        Text(
                            text = "Previous",
                            color = Color(0xFF1E85FF),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .clickable {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                }
                                .padding(8.dp)
                        )
                    }

                    // Indicators
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(4) { index ->
                            val color = if (pagerState.currentPage == index) Color(0xFF1E85FF) else Color(0xFFA0CFFF)
                            val width = if (pagerState.currentPage == index) 16.dp else 8.dp
                            Box(
                                modifier = Modifier
                                    .padding(2.dp)
                                    .size(width = width, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                        }
                    }

                    Text(
                        text = "Next",
                        color = Color(0xFF1E85FF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clickable {
                                coroutineScope.launch {
                                    if (pagerState.currentPage == 3) {
                                        pagerState.animateScrollToPage(0)
                                    } else {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            }
                            .padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun InstructionText(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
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
