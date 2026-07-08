package com.quizangomedia.casttotv

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadCallback
import com.google.android.libraries.ads.mobile.sdk.common.LoadAdError
import com.google.android.gms.ads.mediation.admob.AdMobAdapter
import com.quizangomedia.casttotv.ui.theme.CastToTVTheme
import com.quizangomedia.casttotv.manager.AdManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.activity.compose.BackHandler
import com.quizangomedia.casttotv.service.LocalMediaServer
import java.net.URLEncoder

class MainActivity : BaseActivity() {
    private var localMediaServer: LocalMediaServer? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        
        try {
            localMediaServer = LocalMediaServer(applicationContext, 8081)
            localMediaServer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            CastToTVTheme {
                DashboardScreen()
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        localMediaServer?.stop()
    }
}

@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    
    val mediaPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val device = com.quizangomedia.casttotv.manager.DeviceManager.currentDevice
            if (device != null) {
                val wifiManager = context.applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager
                val ip = wifiManager.connectionInfo.ipAddress
                if (ip == 0) {
                    android.widget.Toast.makeText(context, context.getString(R.string.toast_connect_wifi), android.widget.Toast.LENGTH_SHORT).show()
                    return@rememberLauncherForActivityResult
                }
                
                val ipStr = String.format(
                    "%d.%d.%d.%d",
                    ip and 0xff,
                    ip shr 8 and 0xff,
                    ip shr 16 and 0xff,
                    ip shr 24 and 0xff
                )
                
                val encodedUri = URLEncoder.encode(uri.toString(), "UTF-8")
                val httpUrl = "http://$ipStr:8081/media?uri=$encodedUri"
                
                val mimeType = context.contentResolver.getType(uri) ?: "image/*"
                
                val mediaPlayer = device.mediaPlayer
                if (mediaPlayer != null) {
                    val intent = Intent(context, MediaControlActivity::class.java).apply {
                        putExtra("media_url", httpUrl)
                        putExtra("media_thumb", uri.toString())
                        putExtra("mime_type", mimeType)
                        putExtra("media_title", "CastToTV Media")
                        putExtra("media_type", if (mimeType.startsWith("image")) "image" else "video")
                    }
                    context.startActivity(intent)
                } else {
                    android.widget.Toast.makeText(context, context.getString(R.string.toast_tv_unsupported), android.widget.Toast.LENGTH_SHORT).show()
                }
            } else {
                android.widget.Toast.makeText(context, context.getString(R.string.toast_connect_tv_first), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var connectedDevice by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(com.quizangomedia.casttotv.manager.DeviceManager.currentDevice) }
    var isConnected by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(connectedDevice?.isConnected == true) }
    
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                connectedDevice = com.quizangomedia.casttotv.manager.DeviceManager.currentDevice
                isConnected = connectedDevice?.isConnected == true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    androidx.compose.runtime.LaunchedEffect(connectedDevice) {
        while (connectedDevice != null && !isConnected) {
            kotlinx.coroutines.delay(1000)
            isConnected = connectedDevice?.isConnected == true
        }
    }

    var showExitDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    BackHandler {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = Color(0xFF2C2C35),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f),
            title = { Text(androidx.compose.ui.res.stringResource(R.string.dashboard_exit_title), fontWeight = FontWeight.Bold) },
            text = { Text(androidx.compose.ui.res.stringResource(R.string.dashboard_exit_message)) },
            confirmButton = {
                Button(
                    onClick = { (context as? android.app.Activity)?.finishAffinity() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF94D8A))
                ) {
                    Text(androidx.compose.ui.res.stringResource(R.string.dashboard_exit_confirm), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(androidx.compose.ui.res.stringResource(R.string.dashboard_exit_cancel), color = Color.White)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            var isAdLoaded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            // AdMob Banner
            Box(modifier = Modifier.navigationBarsPadding()) {
                if (!isAdLoaded) {
                    com.quizangomedia.casttotv.ui.components.ShimmerEffect(modifier = Modifier.fillMaxWidth().height(50.dp))
                }
                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { context ->
                        AdView(context).apply {
                            val extras = Bundle().apply {
                                putString("collapsible", "bottom")
                            }
                            val adRequest = BannerAdRequest.Builder("ca-app-pub-3940256099942544/6300978111", AdSize.BANNER)
                                .putAdSourceExtrasBundle(AdMobAdapter::class.java, extras)
                                .build()
                            
                            resize(AdSize.BANNER)
                            loadAd(adRequest, object : AdLoadCallback<BannerAd> {
                                override fun onAdLoaded(ad: BannerAd) {
                                    isAdLoaded = true
                                }
                                override fun onAdFailedToLoad(error: LoadAdError) {}
                            })
                            layoutParams = LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT
                            )
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Dark Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF030412)) // Dark navy
                    .padding(top = 48.dp, bottom = 24.dp)
                    .padding(horizontal = 16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Settings Icon
                    Image(
                        painter = painterResource(id = R.drawable.settings),
                        contentDescription = "Settings",
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                context.startActivity(Intent(context, SettingsActivity::class.java))
                            }
                    )

                    // Title
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_app_title_ai_mirror),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_app_subtitle),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }

                    // Info Icon
                    Image(
                        painter = painterResource(id = R.drawable.info),
                        contentDescription = "Info",
                        modifier = Modifier
                            .size(40.dp)
                            .clickable {
                                context.startActivity(Intent(context, HowToUseActivity::class.java))
                            }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Info Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2C2C35))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.dashboard_wifi_warning),
                        color = Color.White,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Connect to TV Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (connectedDevice != null) {
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF4ADE80).copy(alpha = 0.2f),
                                        Color(0xFF4ADE80).copy(alpha = 0.1f)
                                    )
                                )
                            } else {
                                androidx.compose.ui.graphics.SolidColor(Color.White)
                            }
                        )
                        .border(
                            1.dp,
                            if (connectedDevice != null) Color(0xFF4ADE80).copy(alpha = 0.4f) else Color.Transparent,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            context.startActivity(Intent(context, ConnectActivity::class.java))
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.connect),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        colorFilter = if (connectedDevice != null) androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFF4ADE80)) else null
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    if (connectedDevice != null) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = connectedDevice?.friendlyName ?: "Smart TV",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isConnected) "Connected" else "Connecting...",
                                color = if (isConnected) Color(0xFF4ADE80) else Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_click_to_connect),
                            color = Color.Black,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (connectedDevice != null) Color(0xFF4ADE80) else Color(0xFF1E85FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (connectedDevice != null) "✓" else ">",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom White Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                // Screen Mirroring Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF94D8A)) // Pink
                        .clickable {
                            AdManager.showInterstitial(context as android.app.Activity) {
                                context.startActivity(Intent(context, ScreenMirroringActivity::class.java))
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mirror),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_screen_mirroring),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_screen_mirroring_desc),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Remote TV Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF9E4DF9)) // Purple
                        .clickable {
                            context.startActivity(Intent(context, RemoteActivity::class.java))
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.remote),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_remote_tv_title),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.dashboard_remote_desc),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Media Cast Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.dashboard_media_cast_title),
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.dashboard_media_cast_desc),
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.youtube),
                            contentDescription = androidx.compose.ui.res.stringResource(R.string.dashboard_youtube_icon),
                            modifier = Modifier.size(72.dp).clickable {
                                context.startActivity(Intent(context, YoutubeBrowserActivity::class.java))
                            },
                            contentScale = ContentScale.Fit
                        )
                        Image(
                            painter = painterResource(id = R.drawable.video),
                            contentDescription = androidx.compose.ui.res.stringResource(R.string.dashboard_video_icon),
                            modifier = Modifier.size(72.dp).clickable {
                                mediaPickerLauncher.launch("video/*")
                            },
                            contentScale = ContentScale.Fit
                        )
                        Image(
                            painter = painterResource(id = R.drawable.photos),
                            contentDescription = androidx.compose.ui.res.stringResource(R.string.dashboard_photos_icon),
                            modifier = Modifier.size(72.dp).clickable {
                                mediaPickerLauncher.launch("image/*")
                            },
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }
    }
}
