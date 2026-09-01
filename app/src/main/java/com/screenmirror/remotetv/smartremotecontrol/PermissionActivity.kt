package com.screenmirror.remotetv.smartremotecontrol

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import com.screenmirror.remotetv.smartremotecontrol.presentation.main.MainActivity
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme

class PermissionActivity : BaseActivity() {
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
                PermissionScreen(
                    onContinue = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun PermissionScreen(onContinue: () -> Unit) {
    val context = LocalContext.current
    val toastPermissionRequired = androidx.compose.ui.res.stringResource(R.string.toast_permission_required)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        val allGranted = permissionsMap.values.all { it }
        if (allGranted) {
            onContinue()
        } else {
            Toast.makeText(context, toastPermissionRequired, Toast.LENGTH_SHORT).show()
        }
    }

    val requestPermissions = {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.NEARBY_WIFI_DEVICES
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
        permissionLauncher.launch(permissions)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF010119)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Image(
                painter = painterResource(id = R.drawable.ps),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Grant Permission",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Please grant the following permission\nto connect to nearby devices",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            AnimatedPermissionCard(onClick = requestPermissions)

            Spacer(modifier = Modifier.weight(1f))

            // Shimmer Transition
            val shimmerTransition = rememberInfiniteTransition(label = "shimmer")
            val translateAnim = shimmerTransition.animateFloat(
                initialValue = -1000f,
                targetValue = 3000f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "shimmer_translate"
            )

            // Continue Button (Styled exactly like the Language screen Save button, now with Shimmer)
            Box(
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
                        // Shimmer effect
                        val shimmerBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0f),
                                Color.White.copy(alpha = 0.4f),
                                Color.White.copy(alpha = 0f)
                            ),
                            start = Offset(translateAnim.value - 200f, 0f),
                            end = Offset(translateAnim.value, size.height)
                        )
                        drawRect(brush = shimmerBrush)
                    }
                    .clickable { requestPermissions() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.permission_continue),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun AnimatedPermissionCard(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "hand_anim")

    val progressState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    val isOn by androidx.compose.runtime.derivedStateOf { (progressState.value in 0.25f..0.75f) }

    fun lerp(start: Float, stop: Float, fraction: Float): Float {
        return (1 - fraction) * start + fraction * stop
    }
    
    val trackColor = if (isOn) Color(0xFF1E85FF).copy(alpha = 0.5f) else Color(0xFF9A999F).copy(alpha = 0.5f)
    val thumbColor = if (isOn) Color(0xFF1E85FF) else Color(0xFF9A999F)

    val thumbOffsetTarget = if (isOn) 14f else 0f
    val thumbOffsetAnim = animateFloatAsState(
        targetValue = thumbOffsetTarget,
        animationSpec = tween(durationMillis = 200),
        label = "thumb_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Device Permission",
                color = Color.Black,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(60.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                // Toggle implementation matching toggle.svg
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(28.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Track
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(20.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(trackColor)
                    )
                    // Thumb
                    Box(
                        modifier = Modifier
                            .offset { androidx.compose.ui.unit.IntOffset(thumbOffsetAnim.value.dp.roundToPx(), 0) }
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(thumbColor)
                    )
                }
                
                // Hand Image (Clicking the toggle)
                Image(
                    painter = painterResource(id = R.drawable.hand),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(top = 16.dp, end = 8.dp) // adjust position to align with toggle
                        .size(40.dp)
                        .graphicsLayer {
                            val progress = progressState.value
                            val handOffsetX = when {
                                progress < 0.2f -> lerp(50f, 0f, progress / 0.2f)
                                progress < 0.4f -> 0f
                                progress < 0.5f -> lerp(0f, 50f, (progress - 0.4f) / 0.1f)
                                progress < 0.7f -> lerp(50f, 0f, (progress - 0.5f) / 0.2f)
                                progress < 0.9f -> 0f
                                else -> lerp(0f, 50f, (progress - 0.9f) / 0.1f)
                            }

                            val handOffsetY = when {
                                progress < 0.2f -> lerp(50f, 0f, progress / 0.2f)
                                progress < 0.4f -> 0f
                                progress < 0.5f -> lerp(0f, 50f, (progress - 0.4f) / 0.1f)
                                progress < 0.7f -> lerp(50f, 0f, (progress - 0.5f) / 0.2f)
                                progress < 0.9f -> 0f
                                else -> lerp(0f, 50f, (progress - 0.9f) / 0.1f)
                            }

                            val handScale = when (progress) {
                                in 0.2f..0.3f -> lerp(1f, 0.85f, (progress - 0.2f) / 0.1f)
                                in 0.3f..0.4f -> lerp(0.85f, 1f, (progress - 0.3f) / 0.1f)
                                in 0.7f..0.8f -> lerp(1f, 0.85f, (progress - 0.7f) / 0.1f)
                                in 0.8f..0.9f -> lerp(0.85f, 1f, (progress - 0.8f) / 0.1f)
                                else -> 1f
                            }
                            translationX = handOffsetX.dp.toPx()
                            translationY = handOffsetY.dp.toPx()
                            scaleX = handScale
                            scaleY = handScale
                        }
                )
            }
        }
    }
}






