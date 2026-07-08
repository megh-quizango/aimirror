package com.quizangomedia.casttotv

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.DisposableEffect
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import com.quizangomedia.casttotv.ui.theme.CastToTVTheme
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.quizangomedia.casttotv.manager.DeviceManager
import com.connectsdk.service.capability.PowerControl
import com.connectsdk.service.capability.VolumeControl
import com.connectsdk.service.capability.KeyControl
import com.connectsdk.service.capability.TVControl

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
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }

    var isConnected by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(DeviceManager.currentDevice != null) }
    
    DisposableEffect(Unit) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isConnected = DeviceManager.currentDevice != null
            }
        }
        (context as ComponentActivity).lifecycle.addObserver(observer)
        onDispose {
            (context as ComponentActivity).lifecycle.removeObserver(observer)
        }
    }

    val device = if (isConnected) DeviceManager.currentDevice else null
    val isSamsung = DeviceManager.isSamsungTV()
    val samsungRemote = DeviceManager.samsungRemote
    val powerControl = device?.powerControl
    val volumeControl = device?.volumeControl
    val keyControl = device?.keyControl
    val tvControl = device?.tvControl
    
    var isMuted by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    var showNoDeviceDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    if (showNoDeviceDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNoDeviceDialog = false },
            containerColor = Color(0xFF2C2C35),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f),
            title = { Text(androidx.compose.ui.res.stringResource(R.string.remote_no_device_title), fontWeight = FontWeight.Bold) },
            text = { Text(androidx.compose.ui.res.stringResource(R.string.remote_no_device_message)) },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = { 
                        showNoDeviceDialog = false
                        context.startActivity(Intent(context, ConnectActivity::class.java))
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFF94D8A))
                ) {
                    Text(androidx.compose.ui.res.stringResource(R.string.remote_connect), color = Color.White)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showNoDeviceDialog = false }) {
                    Text(androidx.compose.ui.res.stringResource(R.string.remote_cancel), color = Color.White)
                }
            }
        )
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
                        "file:///android_asset/svg/ic_power_off.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_POWER) else powerControl?.powerOff(null) } else { showNoDeviceDialog = true } }
                    )
                    
                    Box(
                        modifier = Modifier
                            .width(135.sdp)
                            .height(45.sdp)
                            .clickable {
                                if (!isConnected) {
                                    context.startActivity(Intent(context, ConnectActivity::class.java))
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.btn_update_now),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.remote_upgrade_now),
                            color = Color.White,
                            fontSize = 14.ssp,
                            fontWeight = FontWeight.Medium
                        )
                        if (isConnected) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_crown_blue),
                                contentDescription = null,
                                modifier = Modifier
                                    .width(80.sdp)
                                    .height(28.sdp)
                                    .align(Alignment.TopCenter)
                                    .offset(y = (-12).sdp)
                            )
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
                                    samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_MUTE)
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
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 3: Info, Guide, Menu
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_info_filled.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedTextButton(
                        androidx.compose.ui.res.stringResource(R.string.remote_guide), R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedTextButton(
                        androidx.compose.ui.res.stringResource(R.string.remote_menu), R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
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
                                "file:///android_asset/svg/ic_add.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_VOLUP) else volumeControl?.volumeUp(null) } else { showNoDeviceDialog = true } }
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
                                "file:///android_asset/svg/ic_remove.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_VOLDOWN) else volumeControl?.volumeDown(null) } else { showNoDeviceDialog = true } }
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
                                    .align(Alignment.TopCenter)
                                    .padding(16.sdp)
                                    .clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_UP) else keyControl?.up(null) } else { showNoDeviceDialog = true } }
                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_down.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .align(Alignment.BottomCenter)
                                    .padding(16.sdp)
                                    .clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_DOWN) else keyControl?.down(null) } else { showNoDeviceDialog = true } }
                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_left.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .align(Alignment.CenterStart)
                                    .padding(16.sdp)
                                    .clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_LEFT) else keyControl?.left(null) } else { showNoDeviceDialog = true } }
                            )
                            AsyncImage(
                                model = "file:///android_asset/svg/ic_arrow_right.svg",
                                imageLoader = imageLoader,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(50.sdp)
                                    .align(Alignment.CenterEnd)
                                    .padding(16.sdp)
                                    .clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_RIGHT) else keyControl?.right(null) } else { showNoDeviceDialog = true } }
                            )
                            Text(
                                text = androidx.compose.ui.res.stringResource(R.string.remote_ok),
                                color = Color.White,
                                fontSize = 16.ssp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clickable { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_ENTER) else keyControl?.ok(null) } else { showNoDeviceDialog = true } }
                                    .padding(16.sdp)
                            )
                        }

                        // CH Rocker
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            SvgButton(
                                "file:///android_asset/svg/ic_add.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_CHUP) else tvControl?.channelUp(null) } else { showNoDeviceDialog = true } }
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
                                "file:///android_asset/svg/ic_remove.svg", R.drawable.btn_remote_default, 48, imageLoader, onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_CHDOWN) else tvControl?.channelDown(null) } else { showNoDeviceDialog = true } }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(3f))

                // Row 5: Back, Home, Source
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_return.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_RETURN) else keyControl?.back(null) } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_home.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_HOME) else keyControl?.home(null) } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_source.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { if (isSamsung) samsungRemote.sendKey(com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_SOURCE) } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 6: Amazon, Netflix, YouTube
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedPngButton(
                        R.drawable.ic_prime, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedPngButton(
                        R.drawable.ic_netflix_red, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_youtube.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 7: Apps Grid, Cast, Keyboard
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedPngButton(
                        R.drawable.ic_more_apps, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_cast.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_prim_keyboard.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                }
            }
        }
    }
}

@Composable
fun SvgButton(svgAsset: String, bgRes: Int, sizeDp: Int, imageLoader: ImageLoader, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(sizeDp.sdp)
            .alpha(1f)
            .clickable(enabled = enabled) { onClick() },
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
            .clickable(enabled = enabled) { onClick() },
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
fun ExpandedPngButton(pngRes: Int, bgRes: Int, heightDp: Int, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(heightDp.sdp)
            .alpha(1f)
            .clickable(enabled = enabled) { onClick() },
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
                .padding(12.sdp)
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
            .clickable(enabled = enabled) { onClick() },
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
