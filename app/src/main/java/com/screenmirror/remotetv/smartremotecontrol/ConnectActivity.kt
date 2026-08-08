package com.screenmirror.remotetv.smartremotecontrol

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.connectsdk.device.ConnectableDevice
import com.connectsdk.discovery.DiscoveryManager
import com.connectsdk.discovery.DiscoveryManagerListener
import com.connectsdk.service.command.ServiceCommandError
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import kotlinx.coroutines.delay

class ConnectActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        
        try {
            DiscoveryManager.init(applicationContext)
            val discoveryManager = DiscoveryManager.getInstance()
            discoveryManager.registerDefaultDeviceTypes()
            // Explicitly register FireTV Service (requires Amazon Fling which is bundled in the AAR)
            discoveryManager.registerDeviceService(
                com.connectsdk.service.FireTVService::class.java,
                com.connectsdk.discovery.provider.FireTVDiscoveryProvider::class.java
            )
            discoveryManager.pairingLevel = DiscoveryManager.PairingLevel.ON
        } catch (e: Exception) {
            // DiscoveryManager might already be initialized
        }
        
        enableEdgeToEdge()
        setContent {
            CastToTVTheme {
                ConnectScreen(
                    onBackClick = { performBackPress() }
                )
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        try {
            DiscoveryManager.getInstance().stop()
        } catch (e: Exception) { }
    }
}

@Composable
fun ConnectScreen(onBackClick: () -> Unit) {
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    val context = LocalContext.current
    
    // hasSearchedOnce tracks whether the initial auto-search has completed at least once
    var hasSearchedOnce by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(true) } // Start searching immediately
    var devices by remember { mutableStateOf<List<ConnectableDevice>>(emptyList()) }
    var connectedDevice by remember { mutableStateOf(com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager.currentDevice) }

    LaunchedEffect(Unit) {
        com.screenmirror.remotetv.smartremotecontrol.manager.AdManager.loadNative(
            context,
            com.screenmirror.remotetv.smartremotecontrol.utils.RemoteConfigHelper.getConnectNativeAdUnit()
        ) { ad ->
            nativeAd = ad
        }
    }
    
    val wifiManager = context.applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager
    val multicastLock = remember { wifiManager.createMulticastLock("CastToTVMulticastLock") }

    LaunchedEffect(isSearching) {
        if (isSearching) {
            try {
                if (!multicastLock.isHeld) multicastLock.acquire()
                val discoveryManager = DiscoveryManager.getInstance()
                discoveryManager.start()
                
                val listener = object : DiscoveryManagerListener {
                    override fun onDeviceAdded(manager: DiscoveryManager, device: ConnectableDevice) {
                        android.util.Log.d("ConnectSDK", "Device Added: \${device.friendlyName}")
                        devices = manager.allDevices.values.toList()
                    }
                    override fun onDeviceUpdated(manager: DiscoveryManager, device: ConnectableDevice) {
                        android.util.Log.d("ConnectSDK", "Device Updated: \${device.friendlyName}")
                        devices = manager.allDevices.values.toList()
                    }
                    override fun onDeviceRemoved(manager: DiscoveryManager, device: ConnectableDevice) {
                        android.util.Log.d("ConnectSDK", "Device Removed: \${device.friendlyName}")
                        devices = manager.allDevices.values.toList()
                    }
                    override fun onDiscoveryFailed(manager: DiscoveryManager, error: ServiceCommandError) {
                        android.util.Log.e("ConnectSDK", "Discovery Failed: \${error.message}")
                        isSearching = false
                        hasSearchedOnce = true
                        if (multicastLock.isHeld) multicastLock.release()
                    }
                }
                
                discoveryManager.addListener(listener)
                
                // Keep searching for 10 seconds
                delay(10000)
                isSearching = false
                hasSearchedOnce = true
                discoveryManager.removeListener(listener)
                if (multicastLock.isHeld) multicastLock.release()
            } catch (e: Exception) {
                isSearching = false
                hasSearchedOnce = true
                if (multicastLock.isHeld) multicastLock.release()
            }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            if (multicastLock.isHeld) multicastLock.release()
        }
    }

    // Pulse animation for the wifi icon during search
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    // Radar ring animation
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    val radarScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF030412),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 8.dp, start = 16.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                    text = androidx.compose.ui.res.stringResource(R.string.connect_title),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Image(
                    painter = painterResource(id = R.drawable.refresh),
                    contentDescription = "Refresh",
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer {
                            // Spin the refresh icon while searching
                            if (isSearching) {
                                rotationZ = (System.currentTimeMillis() % 1000) / 1000f * 360f
                            }
                        }
                        .clickable(enabled = !isSearching) {
                            isSearching = true
                        }
                )
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                // Alternative Connect Section (Sticky)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 12.dp, bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = "Alternative connect",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Web Browser Cast Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .clickable {
                                val intent = Intent(context, ScreenMirroringActivity::class.java).apply {
                                    putExtra("selectedTab", "Web Browser")
                                }
                                context.startActivity(intent)
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cast),
                            contentDescription = "Cast",
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Web Browser Cast",
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Browser on TV, PC, PS4 & other boxes.",
                                color = Color.DarkGray,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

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
                            .height(300.dp)
                            .background(Color.White)
                            .padding(8.dp)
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
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Wi-Fi Icon with radar pulse ──
            item {
                Spacer(modifier = Modifier.height(24.dp))
                
                Box(
                    modifier = Modifier.size(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Radar rings behind the icon (only while searching)
                    if (isSearching) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .graphicsLayer {
                                    scaleX = radarScale
                                    scaleY = radarScale
                                    alpha = radarAlpha
                                }
                                .border(
                                    2.dp,
                                    Color(0xFF1E85FF),
                                    androidx.compose.foundation.shape.CircleShape
                                )
                        )
                    }
                    
                    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("wifi.json"))
                    LottieAnimation(
                        composition = composition,
                        iterations = LottieConstants.IterateForever,
                        modifier = Modifier
                            .size(60.dp)
                            .graphicsLayer {
                                if (isSearching) {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                    alpha = pulseAlpha
                                }
                            }
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // ── Status text ──
            item {
                if (isSearching) {
                    Text(
                        text = "Searching for devices…",
                        color = Color(0xFF1E85FF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.connect_wifi_warning),
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp
                    )
                } else if (devices.isNotEmpty()) {
                    Text(
                        text = "${devices.size} device${if (devices.size > 1) "s" else ""} found",
                        color = Color(0xFF4ADE80),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                // No text here if hasSearchedOnce && devices.isEmpty — the empty state card below handles it
                
                Spacer(modifier = Modifier.height(20.dp))
            }
            
            // ── Searching shimmer placeholders ──
            if (isSearching && devices.isEmpty()) {
                items(3) { index ->
                    val shimmerAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.15f,
                        targetValue = 0.35f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = 800,
                                delayMillis = index * 200,
                                easing = FastOutSlowInEasing
                            ),
                            repeatMode = RepeatMode.Reverse
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = shimmerAlpha))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Box(
                                modifier = Modifier
                                    .width(140.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(90.dp)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                            )
                        }
                    }
                }
            }
            
            // ── Device list ──
            if (devices.isNotEmpty()) {
                items(devices) { device ->
                    val isSelected = connectedDevice?.id == device.id
                    val isFullyConnected = isSelected && com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager.isFullyConnected()
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF4ADE80).copy(alpha = 0.2f),
                                            Color(0xFF4ADE80).copy(alpha = 0.1f)
                                        )
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF1E85FF).copy(alpha = 0.12f),
                                            Color(0xFF1E85FF).copy(alpha = 0.06f)
                                        )
                                    )
                                }
                            )
                            .border(
                                1.dp, 
                                if (isSelected) Color(0xFF4ADE80).copy(alpha = 0.4f) else Color(0xFF1E85FF).copy(alpha = 0.25f), 
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager.currentDevice = device
                                connectedDevice = device
                                device.connect()
                                com.screenmirror.remotetv.smartremotecontrol.utils.AnalyticsHelper.logEvent("connect_device", mapOf("device_name" to (device.friendlyName ?: "Unknown")))
                                // Connect Samsung remote WebSocket if this is a Samsung TV
                                com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager.connectSamsungRemote()
                                android.widget.Toast.makeText(context, "Connecting to ${device.friendlyName}…", android.widget.Toast.LENGTH_SHORT).show()
                                (context as? android.app.Activity)?.finish()
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(
                                    if (isSelected) Color(0xFF4ADE80).copy(alpha = 0.2f) else Color(0xFF1E85FF).copy(alpha = 0.15f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.sm),
                                contentDescription = "TV",
                                modifier = Modifier.size(24.dp),
                                colorFilter = ColorFilter.tint(if (isSelected) Color(0xFF4ADE80) else Color(0xFF1E85FF))
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device.friendlyName ?: "Unknown Device",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isSelected) (if (isFullyConnected) "Connected" else "Connecting...") else (device.modelName ?: "Smart TV"),
                                color = if (isSelected) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.55f),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(if (isSelected) Color(0xFF4ADE80) else Color(0xFF1E85FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isSelected) "✓" else "›",
                                color = Color.White,
                                fontSize = if (isSelected) 14.sp else 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            // ── Empty state (only after search completed with no results) ──
            if (!isSearching && hasSearchedOnce && devices.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No devices found",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Please check your Wi-Fi connection\nand make sure devices are turned on",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
            
            // ── Refresh button (shown after first search completes) ──
            if (!isSearching && hasSearchedOnce) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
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
                            .clickable {
                                isSearching = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Refresh",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // ── Alternative Connect section moved to BottomBar ──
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
