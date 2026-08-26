package com.screenmirror.remotetv.smartremotecontrol.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.screenmirror.remotetv.smartremotecontrol.ui.components.NoInternetDialog
import com.screenmirror.remotetv.smartremotecontrol.utils.NetworkMonitor

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun CastToTVTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val context = LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val originalDensity = androidx.compose.ui.platform.LocalDensity.current
    val widthPx = with(originalDensity) { configuration.screenWidthDp.dp.toPx() }
    val heightPx = with(originalDensity) { configuration.screenHeightDp.dp.toPx() }
    
    // Design baseline: 390dp width, 844dp height
    val targetDensity = minOf(widthPx / 390f, heightPx / 844f)
    
    val customDensity = androidx.compose.ui.unit.Density(
        density = targetDensity,
        fontScale = 1f // Prevents OS font scaling from breaking the layout
    )

    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides customDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = {
                content()
                
                val networkMonitor = remember { NetworkMonitor(context) }
                val isConnected by networkMonitor.isConnected.collectAsState()
                
                DisposableEffect(networkMonitor) {
                    onDispose {
                        networkMonitor.stopMonitoring()
                    }
                }
                
                if (!isConnected) {
                    NoInternetDialog(
                        onTryAgain = { networkMonitor.recheckConnection() },
                        onClose = { (context as? Activity)?.finishAffinity() }
                    )
                }
            }
        )
    }
}
