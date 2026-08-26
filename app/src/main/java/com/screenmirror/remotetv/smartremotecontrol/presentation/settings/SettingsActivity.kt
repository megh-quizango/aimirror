package com.screenmirror.remotetv.smartremotecontrol.presentation.settings


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme
import androidx.core.content.edit
import androidx.core.net.toUri

class SettingsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        enableEdgeToEdge()
        setContent {
            CastToTVTheme {
                SettingsScreen(onBackClick = { performBackPress() })
            }
        }
    }
}

@Composable
fun SettingsScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val versionName = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    } catch (_: PackageManager.NameNotFoundException) {
        "1.0"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFF04061A)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.back),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(36.dp)
                        .align(Alignment.CenterStart)
                        .clickable { onBackClick() }
                )
                
                Text(
                    text = androidx.compose.ui.res.stringResource(R.string.settings_title),
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            val context = LocalContext.current
            val prefs = androidx.compose.runtime.remember { context.getSharedPreferences("casttotv_prefs", android.content.Context.MODE_PRIVATE) }
            val hapticState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(prefs.getBoolean("haptic_feedback_enabled", true)) }

            // Haptic Feedback
            SettingsToggleItem(
                iconResId = R.drawable.remotecontrol,
                title = androidx.compose.ui.res.stringResource(R.string.settings_haptic_feedback),
                checked = hapticState.value,
                onCheckedChange = { isEnabled ->
                    hapticState.value = isEnabled
                    prefs.edit { putBoolean("haptic_feedback_enabled", isEnabled) }
                }
            )

            // Languages
            SettingsItem(
                iconResId = R.drawable.language,
                title = androidx.compose.ui.res.stringResource(R.string.settings_languages),
                onClick = {
                    val intent = Intent(context, LanguageActivity::class.java).apply {
                        putExtra("isFromSettings", true)
                    }
                    context.startActivity(intent)
                }
            )

            // How to use?
            SettingsItem(
                iconResId = R.drawable.howto,
                title = androidx.compose.ui.res.stringResource(R.string.how_to_use_title),
                onClick = {
                    context.startActivity(Intent(context, HowToUseActivity::class.java))
                }
            )

            // Share App
            SettingsItem(
                iconResId = R.drawable.share,
                title = androidx.compose.ui.res.stringResource(R.string.settings_share_app),
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Cast to TV")
                        putExtra(Intent.EXTRA_TEXT, "Check out this app: https://play.google.com/store/apps/details?id=${context.packageName}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                }
            )

            // Rate App
            SettingsItem(
                iconResId = R.drawable.rate,
                title = androidx.compose.ui.res.stringResource(R.string.settings_rate_app),
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW,
                            "market://details?id=${context.packageName}".toUri()))
                    } catch (_: Exception) {
                        context.startActivity(Intent(Intent.ACTION_VIEW,
                            "https://play.google.com/store/apps/details?id=${context.packageName}".toUri()))
                    }
                }
            )

            // Privacy policy
            SettingsItem(
                iconResId = R.drawable.pripol,
                title = androidx.compose.ui.res.stringResource(R.string.settings_privacy),
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW,
                        "https://policies.google.com/privacy".toUri())
                    context.startActivity(intent)
                }
            )

            // Version
            SettingsItem(
                iconResId = R.drawable.version,
                title = androidx.compose.ui.res.stringResource(R.string.settings_version),
                trailingText = versionName,
                onClick = null
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SettingsItem(
    iconResId: Int,
    title: String,
    trailingText: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = title,
            modifier = Modifier.size(28.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
        
        if (trailingText != null) {
            Text(
                text = trailingText,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp
            )
        } else {
            // Chevron
            Text(
                text = ">",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SettingsToggleItem(
    iconResId: Int,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconResId),
            contentDescription = title,
            modifier = Modifier.size(28.dp)
        )
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
        
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}



