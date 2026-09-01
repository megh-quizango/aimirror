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

    val view = androidx.compose.ui.platform.LocalView.current
    val prefs = remember { view.context.getSharedPreferences("casttotv_prefs", android.content.Context.MODE_PRIVATE) }
    val isEnabled = prefs.getBoolean("haptic_feedback_enabled", true)
    
    androidx.compose.runtime.LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is androidx.compose.foundation.interaction.PressInteraction.Press) {
                if (isEnabled) {
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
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
