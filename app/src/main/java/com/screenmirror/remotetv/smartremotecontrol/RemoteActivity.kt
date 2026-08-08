package com.screenmirror.remotetv.smartremotecontrol

import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import com.screenmirror.remotetv.smartremotecontrol.utils.bounceClick
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.DisposableEffect
import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import kotlinx.coroutines.launch
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.window.Dialog
import com.screenmirror.remotetv.smartremotecontrol.manager.DeviceManager
import com.connectsdk.service.capability.PowerControl
import com.connectsdk.service.capability.VolumeControl
import com.connectsdk.service.capability.KeyControl
import com.connectsdk.service.capability.TVControl
import com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController

val Int.sdp: Dp
    @Composable
    get() {
        val screenWidth = LocalConfiguration.current.screenWidthDp
        val ratio = screenWidth / 300f
        return (this * ratio).dp
    }

val Int.ssp: TextUnit
    @Composable
    get() {
        val screenWidth = LocalConfiguration.current.screenWidthDp
        val ratio = screenWidth / 300f
        return (this * ratio).sp
    }

class RemoteActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        enableEdgeToEdge()
        setContent {
            CastToTVTheme {
                RemoteScreen()
            }
        }
    }
}

@Composable
fun RemoteScreen() {
    val context = LocalContext.current
    val isPremium by com.screenmirror.remotetv.smartremotecontrol.manager.BillingManager.isPremium.collectAsState()
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }

    var isConnected by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(DeviceManager.isFullyConnected()) }
    
    DisposableEffect(Unit) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isConnected = DeviceManager.isFullyConnected()
            }
        }
        (context as ComponentActivity).lifecycle.addObserver(observer)
        onDispose {
            (context as ComponentActivity).lifecycle.removeObserver(observer)
        }
    }

    val device = if (isConnected) DeviceManager.currentDevice else null
    val isSamsung = DeviceManager.isSamsungTV()
    val isLG = DeviceManager.isLGTV()
    val samsungRemote = DeviceManager.samsungRemote
    val lgRemote = DeviceManager.lgRemote
    val powerControl = device?.powerControl
    val volumeControl = device?.volumeControl
    val keyControl = device?.keyControl
    val tvControl = device?.tvControl

    // Initialize LG remote controller
    LaunchedEffect(Unit) {
        DeviceManager.initLGRemote(context)
    }
    
    var isMuted by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    var showNoDeviceDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    
    var showAppsSheet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showKeypadSheet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showKeyboardSheet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var appsList by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<com.connectsdk.core.AppInfo>>(emptyList()) }
    var appsLoading by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    // Store the LG TV's native app entries for dynamic ID lookup
    var lgAppEntries by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<List<com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.AppEntry>>(emptyList()) }

    // Fetch LG app list when connected to an LG TV
    LaunchedEffect(isConnected, isLG) {
        if (isConnected && isLG) {
            lgRemote?.fetchAppList { entries ->
                lgAppEntries = entries
            }
        } else if (!isConnected) {
            appsList = emptyList()
            lgAppEntries = emptyList()
        }
    }

    var launchingAppText by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    val handleAppLaunch = { appName: String, appInfo: com.connectsdk.core.AppInfo? ->
        if (!isConnected) {
            showNoDeviceDialog = true
        } else {
            launchingAppText = "Launching $appName..."
            coroutineScope.launch {
                kotlinx.coroutines.delay(3000)
                launchingAppText = null
            }

            if (isSamsung) {
                // Samsung: try fallback IDs sequentially
                if (appInfo?.id != null) {
                    samsungRemote.launchApp(appInfo.id) { success ->
                        if (!success) {
                            (context as? android.app.Activity)?.runOnUiThread {
                                android.widget.Toast.makeText(context, "Failed to launch $appName", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    val ids = com.screenmirror.remotetv.smartremotecontrol.utils.RemoteAppMapper.getSamsungAppIds(appName)
                    if (ids.isNotEmpty()) {
                        fun tryLaunch(index: Int) {
                            if (index >= ids.size) {
                                (context as? android.app.Activity)?.runOnUiThread {
                                    android.widget.Toast.makeText(context, "Failed to launch $appName", android.widget.Toast.LENGTH_SHORT).show()
                                }
                                return
                            }
                            samsungRemote.launchApp(ids[index]) { success ->
                                if (!success) tryLaunch(index + 1)
                            }
                        }
                        tryLaunch(0)
                    } else {
                        android.widget.Toast.makeText(context, "Unknown App ID for $appName", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            } else if (isLG) {
                // LG: use dynamically discovered app ID first, then static mapper
                val lgEntry = lgAppEntries.find {
                    com.screenmirror.remotetv.smartremotecontrol.utils.RemoteAppMapper.isSameApp(it.title, appName)
                }
                val appId = appInfo?.id ?: lgEntry?.id ?: com.screenmirror.remotetv.smartremotecontrol.utils.RemoteAppMapper.getLgAppId(appName)
                if (appId != null) {
                    lgRemote?.launchApp(appId) { success ->
                        if (!success) {
                            (context as? android.app.Activity)?.runOnUiThread {
                                android.widget.Toast.makeText(context, "Failed to launch $appName", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    android.widget.Toast.makeText(context, "Unknown App ID for $appName", android.widget.Toast.LENGTH_SHORT).show()
                }
            } else {
                // Fallback: ConnectSDK Launcher
                val launcher = device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)
                if (launcher != null) {
                    if (appInfo != null) {
                        launcher.launchAppWithInfo(appInfo, null)
                    } else {
                        val appId = com.screenmirror.remotetv.smartremotecontrol.utils.RemoteAppMapper.getLgAppId(appName) ?: appName
                        launcher.launchApp(appId, object : com.connectsdk.service.capability.Launcher.AppLaunchListener {
                            override fun onSuccess(result: com.connectsdk.service.sessions.LaunchSession?) {}
                            override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {
                                (context as? android.app.Activity)?.runOnUiThread {
                                    android.widget.Toast.makeText(context, "Failed to launch $appName", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        })
                    }
                } else {
                    android.widget.Toast.makeText(context, "App launcher not supported on this TV", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showNoDeviceDialog) {
        Dialog(
            onDismissRequest = { showNoDeviceDialog = false }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF2C2C35))
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.remote_no_device_title),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = androidx.compose.ui.res.stringResource(R.string.remote_no_device_message),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(30.dp))

                    val infiniteTransition = rememberInfiniteTransition()
                    val shimmerTranslateX by infiniteTransition.animateFloat(
                        initialValue = -500f,
                        targetValue = 1000f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                durationMillis = 1500,
                                easing = LinearEasing
                            )
                        )
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color(0xFF1E85FF)) // Same as language button
                            .clickable {
                                showNoDeviceDialog = false
                                context.startActivity(Intent(context, ConnectActivity::class.java))
                            }
                            .drawWithContent {
                                drawContent()
                                // Inset shadow / top glow
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                        startY = 0f,
                                        endY = size.height * 0.4f
                                    )
                                )
                                // Shimmer effect
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0x50FFFFFF),
                                            Color.Transparent
                                        ),
                                        start = Offset(shimmerTranslateX, 0f),
                                        end = Offset(shimmerTranslateX + 200f, size.height)
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.remote_connect),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            var isAdLoaded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            // AdMob Banner
            Box(modifier = Modifier.navigationBarsPadding()) {
                // Ad removed
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0D1B32), Color(0xFF080D16))
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.sdp, vertical = 10.sdp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Row 1: Power, Upgrade Now, Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SvgButton(
                        "file:///android_asset/svg/ic_power_off.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_POWER) else powerControl?.powerOff(null) } else { showNoDeviceDialog = true } }
                    )
                    
                    if (launchingAppText != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.sdp)
                                .height(45.sdp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = launchingAppText!!,
                                color = Color.White,
                                fontSize = 13.ssp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        val statusText = if (device == null) {
                            androidx.compose.ui.res.stringResource(R.string.remote_no_device_title)
                        } else if (isConnected) {
                            device.friendlyName ?: "Smart TV"
                        } else {
                            "Connecting..."
                        }
                        
                        val statusColor = if (isConnected) Color(0xFF4ADE80) else if (device != null) Color(0xFFFFB800) else Color.White.copy(alpha = 0.5f)

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.sdp)
                                .height(45.sdp)
                                .clip(RoundedCornerShape(22.sdp))
                                .background(Color(0xFF2C2C35))
                                .border(1.dp, statusColor.copy(alpha = 0.3f), RoundedCornerShape(22.sdp))
                                .clickable {
                                    context.startActivity(Intent(context, ConnectActivity::class.java))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 8.sdp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.sdp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(statusColor)
                                )
                                Spacer(modifier = Modifier.width(6.sdp))
                                Text(
                                    text = statusText,
                                    color = Color.White,
                                    fontSize = 10.ssp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    SvgButton(
                        "file:///android_asset/svg/ic_settings.svg", R.drawable.btn_remote_default, 48, imageLoader,
                        onClick = { if (isConnected) { context.startActivity(Intent(context, SettingsActivity::class.java)) } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 2: Mute, NumControl
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_vol_mute.svg", R.drawable.btn_remote_horizontal_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) {
                                if (isSamsung) {
                                    samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_MUTE)
                                } else if (isLG) {
                                    lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_MUTE)
                                } else {
                                    isMuted = !isMuted
                                    volumeControl?.setMute(isMuted, null)
                                }
                            } else {
                                showNoDeviceDialog = true
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_controls.svg", R.drawable.btn_remote_horizontal_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { showKeypadSheet = true } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 3: Info, Guide, Menu
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_info_filled.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_INFO) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_INFO) } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedTextButton(
                        androidx.compose.ui.res.stringResource(R.string.remote_guide), R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_GUIDE) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_GUIDE) } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedTextButton(
                        androidx.compose.ui.res.stringResource(R.string.remote_menu), R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_MENU) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_MENU) } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(3f))

                // Center Controls
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_remote_center_bg),
                        contentDescription = null,
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.FillBounds
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 15.sdp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Vol Rocker
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SvgButton(
                                "file:///android_asset/svg/ic_add.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_VOLUP) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_VOLUMEUP) else volumeControl?.volumeUp(null) } else { showNoDeviceDialog = true } }
                            )
                            Spacer(modifier = Modifier.height(12.sdp))
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_volume.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier.size(24.sdp)
                            )
                            Spacer(modifier = Modifier.height(12.sdp))
                            SvgButton(
                                "file:///android_asset/svg/ic_remove.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_VOLDOWN) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_VOLUMEDOWN) else volumeControl?.volumeDown(null) } else { showNoDeviceDialog = true } }
                            )
                        }

                        // D-Pad
                        Box(
                            modifier = Modifier
                                .size(160.sdp)
                                .alpha(if (isConnected) 1f else 0.5f),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.bg_directional_view),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_up.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .bounceClick(useCircleHighlight = true) { if (isConnected) { if (isSamsung) samsungRemote.sendKey(
                                        SamsungRemoteController.KEY_UP) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_UP) else keyControl?.up(null) } else { showNoDeviceDialog = true } }
                                    .align(Alignment.TopCenter)
                                    .padding(16.sdp)

                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_down.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .bounceClick(useCircleHighlight = true) { if (isConnected) { if (isSamsung) samsungRemote.sendKey(SamsungRemoteController.KEY_DOWN) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_DOWN) else keyControl?.down(null) } else { showNoDeviceDialog = true } }
                                    .align(Alignment.BottomCenter)
                                    .padding(16.sdp)

                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_left.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .bounceClick(useCircleHighlight = true) { if (isConnected) { if (isSamsung) samsungRemote.sendKey(SamsungRemoteController.KEY_LEFT) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_LEFT) else keyControl?.left(null) } else { showNoDeviceDialog = true } }
                                    .align(Alignment.CenterStart)
                                    .padding(16.sdp)

                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_right.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .align(Alignment.CenterEnd)
                                    .padding(16.sdp)
                                    .bounceClick(useCircleHighlight = true) { if (isConnected) { if (isSamsung) samsungRemote.sendKey(SamsungRemoteController.KEY_RIGHT) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_RIGHT) else keyControl?.right(null) } else { showNoDeviceDialog = true } }
                            )
                            Text(
                                text = androidx.compose.ui.res.stringResource(R.string.remote_ok),
                                color = Color.White,
                                fontSize = 16.ssp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_ENTER) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_ENTER) else keyControl?.ok(null) } else { showNoDeviceDialog = true } }
                                    .padding(16.sdp)
                            )
                        }

                        // CH Rocker
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SvgButton(
                                "file:///android_asset/svg/ic_add.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_CHUP) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_CHANNELUP) else tvControl?.channelUp(null) } else { showNoDeviceDialog = true } }
                            )
                            Spacer(modifier = Modifier.height(16.sdp))
                            Text(
                                text = androidx.compose.ui.res.stringResource(R.string.remote_ch),
                                color = Color.White,
                                fontSize = 14.ssp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(16.sdp))
                            SvgButton(
                                "file:///android_asset/svg/ic_remove.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_CHDOWN) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_CHANNELDOWN) else tvControl?.channelDown(null) } else { showNoDeviceDialog = true } }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(3f))

                // Row 5: Back, Home, Source
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_return.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_RETURN) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_BACK) else keyControl?.back(null) } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_home.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_HOME) else if (isLG) lgRemote?.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_HOME) else keyControl?.home(null) } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_source.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_SOURCE) } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 6: Amazon, Netflix, YouTube
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedPngButton(
                        R.drawable.ic_prime, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { handleAppLaunch("Amazon Prime Video", null) } else { showNoDeviceDialog = true } 
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedPngButton(
                        R.drawable.ic_netflix_red, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), iconPaddingDp = 6, onClick = { 
                            if (isConnected) { handleAppLaunch("Netflix", null) } else { showNoDeviceDialog = true } 
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedPngButton(
                        R.drawable.ic_youtube, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { handleAppLaunch("YouTube", null) } else { showNoDeviceDialog = true } 
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 7: Apps Grid, Cast, Keyboard
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedPngButton(
                        R.drawable.ic_more_apps, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            showAppsSheet = true
                            if (isConnected) { 
                                appsLoading = true
                                device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.getAppList(object : com.connectsdk.service.capability.Launcher.AppListListener {
                                    override fun onSuccess(list: MutableList<com.connectsdk.core.AppInfo>?) {
                                        appsList = list ?: emptyList()
                                        appsLoading = false
                                    }
                                    override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {
                                        appsLoading = false
                                    }
                                })
                            } 
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_cast.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_prim_keyboard.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { 
                                showKeyboardSheet = true 
                            } else { 
                                showNoDeviceDialog = true 
                            } 
                        }
                    )
                }
            }
        }
    }

    // Bottom Sheets
    if (showKeypadSheet) {
        com.screenmirror.remotetv.smartremotecontrol.ui.components.KeypadBottomSheet(
            onDismissRequest = { showKeypadSheet = false },
            onNumberClick = { num ->
                if (isConnected) {
                    if (isSamsung) {
                        val samsungKey = when(num) {
                            0 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_0
                            1 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_1
                            2 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_2
                            3 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_3
                            4 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_4
                            5 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_5
                            6 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_6
                            7 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_7
                            8 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_8
                            9 -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_9
                            else -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_0
                        }
                        samsungRemote.sendKey(samsungKey)
                    } else if (isLG) {
                        val lgKey = when(num) {
                            0 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_0
                            1 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_1
                            2 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_2
                            3 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_3
                            4 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_4
                            5 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_5
                            6 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_6
                            7 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_7
                            8 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_8
                            9 -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_9
                            else -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_0
                        }
                        lgRemote?.sendKey(lgKey)
                    } else {
                        val keyCode = when(num) {
                            0 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_0
                            1 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_1
                            2 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_2
                            3 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_3
                            4 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_4
                            5 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_5
                            6 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_6
                            7 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_7
                            8 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_8
                            9 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_9
                            else -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_0
                        }
                        keyControl?.sendKeyCode(keyCode, null)
                    }
                }
            },
            onColorClick = { color ->
                if (isConnected) {
                    if (isSamsung) {
                        val samsungColorKey = when(color) {
                            "red" -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_RED
                            "green" -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_GREEN
                            "yellow" -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_YELLOW
                            "blue" -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_CYAN
                            else -> com.screenmirror.remotetv.smartremotecontrol.manager.SamsungRemoteController.KEY_RED
                        }
                        samsungRemote.sendKey(samsungColorKey)
                    } else if (isLG) {
                        val lgColorKey = when(color) {
                            "red" -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_RED
                            "green" -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_GREEN
                            "yellow" -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_YELLOW
                            "blue" -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_BLUE
                            else -> com.screenmirror.remotetv.smartremotecontrol.manager.LGRemoteController.KEY_RED
                        }
                        lgRemote?.sendKey(lgColorKey)
                    }
                }
            }
        )
    }
    
    if (showAppsSheet) {
        com.screenmirror.remotetv.smartremotecontrol.ui.components.ApplicationsBottomSheet(
            apps = appsList,
            isLoading = appsLoading,
            onDismissRequest = { showAppsSheet = false },
            onAppClick = { appInfo ->
                showAppsSheet = false
                handleAppLaunch(appInfo.name, appInfo)
            },
            onAppNameClick = { appName ->
                showAppsSheet = false
                handleAppLaunch(appName, null)
            }
        )
    }

    if (showKeyboardSheet) {
        com.screenmirror.remotetv.smartremotecontrol.ui.components.KeyboardBottomSheet(
            onDismissRequest = { showKeyboardSheet = false },
            onTextSubmit = { text ->
                if (isConnected) {
                    device?.getCapability(com.connectsdk.service.capability.TextInputControl::class.java)?.sendText(text)
                }
                showKeyboardSheet = false
            }
        )
    }
}



@Composable
fun SvgButton(svgAsset: String, bgRes: Int, sizeDp: Int, imageLoader: ImageLoader, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(sizeDp.sdp)
            .alpha(1f)
            .bounceClick(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        AsyncImage(
            model = svgAsset,
            imageLoader = imageLoader,
            contentDescription = null,
            modifier = Modifier
                .padding(12.sdp)
                .fillMaxSize()
        )
    }
}


@Composable
fun ExpandedSvgButton(svgAsset: String, bgRes: Int, heightDp: Int, imageLoader: ImageLoader, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(heightDp.sdp)
            .alpha(1f)
            .bounceClick(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        AsyncImage(
            model = svgAsset,
            imageLoader = imageLoader,
            contentDescription = null,
            modifier = Modifier
                .padding(12.sdp)
                .fillMaxSize()
        )
    }
}


@Composable
fun ExpandedPngButton(pngRes: Int, bgRes: Int, heightDp: Int, modifier: Modifier = Modifier, enabled: Boolean = true, iconPaddingDp: Int = 12, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(heightDp.sdp)
            .alpha(1f)
            .bounceClick(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Image(
            painter = painterResource(id = pngRes),
            contentDescription = null,
            modifier = Modifier
                .padding(iconPaddingDp.sdp)
                .fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}


@Composable
fun ExpandedTextButton(text: String, bgRes: Int, heightDp: Int, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(heightDp.sdp)
            .alpha(1f)
            .bounceClick(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 14.ssp,
            fontWeight = FontWeight.Medium
        )
    }
}

