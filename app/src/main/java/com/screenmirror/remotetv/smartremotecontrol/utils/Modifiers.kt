package com.screenmirror.remotetv.smartremotecontrol.utils

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer


@Composable
fun Modifier.bounceClick(
    enabled: Boolean = true,
    useCircleHighlight: Boolean = false,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "bounce"
    )

    val highlightAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.35f else 0f,
        animationSpec = tween(durationMillis = 100),
        label = "highlight"
    )

    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("casttotv_prefs", android.content.Context.MODE_PRIVATE) }
    
    androidx.compose.runtime.LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is androidx.compose.foundation.interaction.PressInteraction.Press) {
                val isEnabled = prefs.getBoolean("haptic_feedback_enabled", true)
                android.util.Log.d("HapticDebug", "Button pressed. Haptic enabled in prefs: " + isEnabled)
                
                if (isEnabled) {
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                            val vibratorManager = context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
                            val vibrator = vibratorManager.defaultVibrator
                            vibrator.vibrate(android.os.VibrationEffect.createOneShot(100, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                            android.util.Log.d("HapticDebug", "Vibrated using API 31+ VibratorManager")
                        } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
                            vibrator.vibrate(android.os.VibrationEffect.createOneShot(100, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
                            android.util.Log.d("HapticDebug", "Vibrated using API 26+ Vibrator")
                        } else {
                            val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as android.os.Vibrator
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(100)
                            android.util.Log.d("HapticDebug", "Vibrated using legacy Vibrator")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("HapticDebug", "Failed to vibrate: " + e.message, e)
                    }
                }
            }
        }
    }

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            if (highlightAlpha > 0f && !useCircleHighlight) {
                colorFilter = ColorFilter.tint(
                    Color.White.copy(alpha = highlightAlpha),
                    BlendMode.SrcAtop
                )
            }
        }
        .drawWithContent {
            if (useCircleHighlight && highlightAlpha > 0f) {
                drawCircle(
                    color = Color.White,
                    alpha = highlightAlpha
                )
            }
            drawContent()
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
