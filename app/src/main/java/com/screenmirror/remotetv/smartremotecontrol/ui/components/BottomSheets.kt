package com.screenmirror.remotetv.smartremotecontrol.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.connectsdk.core.AppInfo
import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.utils.bounceClick
import com.screenmirror.remotetv.smartremotecontrol.utils.sdp
import com.screenmirror.remotetv.smartremotecontrol.utils.ssp
import kotlin.time.Duration.Companion.milliseconds
import androidx.core.content.edit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeypadBottomSheet(
    onDismissRequest: () -> Unit,
    onNumberClick: (Int) -> Unit,
    onColorClick: (String) -> Unit // "red", "green", "yellow", "blue"
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = Color(0xFF1E1F29),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.sdp, vertical = 10.sdp)
                .padding(bottom = 30.sdp)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.sdp),
                verticalArrangement = Arrangement.spacedBy(16.sdp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Row 1
                item { NumpadButton(text = "1") { onNumberClick(1) } }
                item { NumpadButton(text = "2") { onNumberClick(2) } }
                item { NumpadButton(text = "3") { onNumberClick(3) } }
                item { ColorButton(color = Color(0xFFFF3B30)) { onColorClick("red") } }
                
                // Row 2
                item { NumpadButton(text = "4") { onNumberClick(4) } }
                item { NumpadButton(text = "5") { onNumberClick(5) } }
                item { NumpadButton(text = "6") { onNumberClick(6) } }
                item { ColorButton(color = Color(0xFF4CD964)) { onColorClick("green") } }
                
                // Row 3
                item { NumpadButton(text = "7") { onNumberClick(7) } }
                item { NumpadButton(text = "8") { onNumberClick(8) } }
                item { NumpadButton(text = "9") { onNumberClick(9) } }
                item { ColorButton(color = Color(0xFFFFCC00)) { onColorClick("yellow") } }
                
                // Row 4
                item { Spacer(modifier = Modifier.fillMaxSize()) }
                item { NumpadButton(text = "0") { onNumberClick(0) } }
                item { Spacer(modifier = Modifier.fillMaxSize()) }
                item { ColorButton(color = Color(0xFF007AFF)) { onColorClick("blue") } }
            }
        }
    }
}

@Composable
fun NumpadButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1.2f)
            .bounceClick { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.btn_remote_default),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.ssp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ColorButton(color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1.2f)
            .bounceClick { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.btn_remote_default),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Box(
            modifier = Modifier
                .fillMaxSize(0.6f)
                .clip(RoundedCornerShape(8.dp))
                .background(color)
        )
    }
}


data class PreFilledApp(val name: String, val iconRes: Int, val appInfo: AppInfo? = null, val iconUrl: String? = null)

val preFilledApps = listOf(
    PreFilledApp("Netflix", R.drawable.app_netflix),
    PreFilledApp("YouTube", R.drawable.app_youtube),
    PreFilledApp("Amazon Prime Video", R.drawable.app_prime_video),
    PreFilledApp("Disney+", R.drawable.app_disney),
    PreFilledApp("Hulu", R.drawable.app_hulu),
    PreFilledApp("Spotify", R.drawable.app_spotify),
    PreFilledApp("HBO Max", R.drawable.app_hbo_max),
    PreFilledApp("Paramount+", R.drawable.app_paramount),
    PreFilledApp("Peacock", R.drawable.app_peacock),
    PreFilledApp("Plex", R.drawable.app_plex),
    PreFilledApp("Pluto", R.drawable.app_pluto),
    PreFilledApp("Tubi", R.drawable.app_tubi),
    PreFilledApp("Apple TV", R.drawable.app_apple_tv),
    PreFilledApp("Apple Music", R.drawable.app_apple_music),
    PreFilledApp("Discovery", R.drawable.app_discovery),
    PreFilledApp("Roku", R.drawable.app_roku),
    PreFilledApp("Sling", R.drawable.app_sling),
    PreFilledApp("Star", R.drawable.app_star),
    PreFilledApp("Browser", R.drawable.app_browser)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsBottomSheet(
    apps: List<AppInfo>,
//    isLoading: Boolean,
    onDismissRequest: () -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppNameClick: (String) -> Unit
) {
    var isCustomizeMode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
    var hiddenApps by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(prefs.getStringSet("hidden_apps", emptySet()) ?: emptySet()) }
    var appToRemove by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<PreFilledApp?>(null) }
    
    if (appToRemove != null) {
        AlertDialog(
            onDismissRequest = { appToRemove = null },
            title = { Text("Remove App", color = Color.White) },
            text = { Text("Are you sure you want to remove ${appToRemove?.name} from the list?", color = Color.LightGray) },
            confirmButton = {
                TextButton(onClick = {
                    val updated = hiddenApps.toMutableSet().apply { add(appToRemove!!.name) }
                    hiddenApps = updated
                    prefs.edit { putStringSet("hidden_apps", updated) }
                    appToRemove = null
                }) {
                    Text("Remove", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { appToRemove = null }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = Color(0xFF2C2C35)
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = Color(0xFF1E1F29),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.sdp, vertical = 10.sdp)
                .padding(bottom = 30.sdp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.applications),
                    color = Color.White,
                    fontSize = 18.ssp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isCustomizeMode) "Done" else stringResource(id = R.string.customize),
                    color = if (isCustomizeMode) Color(0xFF4ADE80) else Color.White,
                    fontSize = 12.ssp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (isCustomizeMode) Color(0xFF4ADE80).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f))
                        .clickable { isCustomizeMode = !isCustomizeMode }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            val displayApps = androidx.compose.runtime.remember(apps) {
                val list = mutableListOf<PreFilledApp>()
                
                // 1. Add all pre-filled apps first, merging with TV info if available
                preFilledApps.forEach { preFilled ->
                    val matchingAppInfo = apps.find { com.screenmirror.remotetv.smartremotecontrol.utils.RemoteAppMapper.isSameApp(preFilled.name, it.name) }
                    list.add(PreFilledApp(preFilled.name, preFilled.iconRes, matchingAppInfo))
                }
                
                // 2. Add any remaining apps from the TV that weren't in our pre-filled list
                apps.forEach { appInfo ->
                    if (list.none { com.screenmirror.remotetv.smartremotecontrol.utils.RemoteAppMapper.isSameApp(it.name, appInfo.name) }) {
                        list.add(PreFilledApp(appInfo.name, R.drawable.app_browser, appInfo))
                    }
                }
                list.filter { !hiddenApps.contains(it.name) }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.sdp)
            ) {
                items(displayApps) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick { 
                                if (isCustomizeMode) {
                                    appToRemove = app
                                } else {
                                    if (app.appInfo != null) {
                                        onAppClick(app.appInfo)
                                    } else {
                                        onAppNameClick(app.name)
                                    }
                                }
                            }
                            .padding(vertical = 5.sdp)
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .size(50.sdp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color(0xFF3A404C), Color(0xFF1F272E), Color(0xFF1F272E)),
                                            start = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                                            end = androidx.compose.ui.geometry.Offset(0f, 0f)
                                        ),
                                        shape = RoundedCornerShape(12.sdp)
                                    )
                                    .border(
                                        width = 2.sdp,
                                        color = Color(0xFF2B303A),
                                        shape = RoundedCornerShape(12.sdp)
                                    )
                                    .padding(horizontal = 6.sdp, vertical = 10.sdp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = app.iconRes),
                                    contentDescription = app.name,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            if (isCustomizeMode) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = 4.sdp, y = (-4).sdp)
                                        .size(16.sdp)
                                        .background(Color.Red, androidx.compose.foundation.shape.CircleShape)
                                        .border(1.sdp, Color.White, androidx.compose.foundation.shape.CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("-", color = Color.White, fontSize = 12.ssp, fontWeight = FontWeight.Bold, modifier = Modifier.offset(y = (-1).sdp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(3.sdp))
                        Text(
                            text = app.name,
                            color = Color(0xFFA9B3C1),
                            fontSize = 10.ssp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 3.sdp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyboardBottomSheet(
    onDismissRequest: () -> Unit,
    onTextSubmit: (String) -> Unit
) {
    var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("") }
    val focusRequester = androidx.compose.runtime.remember { FocusRequester() }
    
    androidx.compose.runtime.LaunchedEffect(Unit) {
        delay(100.milliseconds)
        focusRequester.requestFocus()
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = Color(0xFF161821),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color(0xFF4A4B56)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.sdp, vertical = 10.sdp)
                .padding(bottom = 20.sdp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.sdp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E85FF).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aa", color = Color(0xFF1E85FF), fontWeight = FontWeight.Bold, fontSize = 16.ssp)
                }
                Spacer(modifier = Modifier.width(12.sdp))
                Column {
                    Text(
                        text = "TV Keyboard",
                        color = Color.White,
                        fontSize = 14.ssp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Send text directly to your TV",
                        color = Color(0xFFA9B3C1),
                        fontSize = 10.ssp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.sdp))

            // Text input field
            androidx.compose.foundation.text.BasicTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = Color.White,
                    fontSize = 14.ssp
                ),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFF1E85FF)),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF222432))
                            .border(
                                width = 1.dp,
                                color = if(text.isNotEmpty()) Color(0xFF1E85FF).copy(alpha = 0.5f) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 16.sdp, vertical = 14.sdp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (text.isEmpty()) {
                                Text(
                                    text = "Type something...",
                                    color = Color(0xFF6B7280),
                                    fontSize = 14.ssp
                                )
                            }
                            innerTextField()
                        }
                        
                        if (text.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { text = "" }
                                    .background(Color(0xFF383A4A))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Clear", color = Color(0xFFA9B3C1), fontSize = 10.ssp)
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(18.sdp))

            // Full width send button
            val isEnabled = text.isNotBlank()
            val buttonColor by animateColorAsState(
                targetValue = if (isEnabled) Color(0xFF1E85FF) else Color(0xFF2C2C35),
                label = "buttonColor",
                animationSpec = tween(durationMillis = 300)
            )
            val textColor by animateColorAsState(
                targetValue = if (isEnabled) Color.White else Color(0xFF6B7280),
                label = "textColor",
                animationSpec = tween(durationMillis = 300)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.sdp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(buttonColor)
                    .clickable(enabled = isEnabled) { onTextSubmit(text) }
                    .drawWithContent {
                        drawContent()
                        if (isEnabled) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.4f
                                )
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Send to TV",
                    color = textColor,
                    fontSize = 14.ssp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
