package com.screenmirror.remotetv.smartremotecontrol.presentation.premium


import com.screenmirror.remotetv.smartremotecontrol.R
import com.screenmirror.remotetv.smartremotecontrol.BaseActivity

import com.screenmirror.remotetv.smartremotecontrol.presentation.main.MainActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.media.MediaControlActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.connect.ConnectActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.remote.RemoteActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.SettingsActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.LanguageActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.settings.HowToUseActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.splash.SplashActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.splash.IntroActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.premium.PremiumActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.browser.YoutubeBrowserActivity
import com.screenmirror.remotetv.smartremotecontrol.presentation.browser.ScreenMirroringActivity
import com.screenmirror.remotetv.smartremotecontrol.PermissionActivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screenmirror.remotetv.smartremotecontrol.manager.BillingManager
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme

class PremiumActivity : BaseActivity() {
    override val shouldShowBackAd: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CastToTVTheme {
                PremiumScreen(
                    onClose = { finish() },
                    onPurchase = { planType ->
                        val productDetails = BillingManager.productDetailsList.value.find { 
                            it.productId == if (planType == "yearly") BillingManager.PREMIUM_YEARLY else BillingManager.PREMIUM_LIFETIME
                        }
                        if (productDetails != null) {
                            BillingManager.launchBillingFlow(this, productDetails)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PremiumScreen(
    onClose: () -> Unit,
    onPurchase: (String) -> Unit
) {
    var selectedPlan by remember { mutableStateOf("yearly") } // "yearly" or "lifetime"
    val isPremium by BillingManager.isPremium.collectAsState()
    val products by BillingManager.productDetailsList.collectAsState()

    // Determine prices
    val yearlyProduct = products.find { it.productId == BillingManager.PREMIUM_YEARLY }
    val lifetimeProduct = products.find { it.productId == BillingManager.PREMIUM_LIFETIME }
    
    val yearlyPrice = yearlyProduct?.subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice ?: "29.99 US$"
    val lifetimePrice = lifetimeProduct?.oneTimePurchaseOfferDetails?.formattedPrice ?: "49.99 US$"

    // If successfully bought, automatically close
    LaunchedEffect(isPremium) {
        if (isPremium) {
            onClose()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background Image
        Image(
            painter = painterResource(id = R.drawable.bg_device_detected_blue),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Close Button
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .statusBarsPadding().padding(end = 16.dp).align(Alignment.TopEnd)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_large_cancel),
                contentDescription = "Close",
                modifier = Modifier.size(32.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding().padding(horizontal = 24.dp).padding(top = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Benefits List
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BenefitItem(icon = R.drawable.tv, text = stringResource(id = R.string.manage_all_your_samsung_devices_with_one_remote))
                BenefitItem(icon = R.drawable.no_ads, text = stringResource(id = R.string.no_ads_just_pure_functionality))
                BenefitItem(icon = R.drawable.user_friendly, text = stringResource(id = R.string.user_friendly_and_simple_navigation))
                BenefitItem(icon = R.drawable.full_access, text = stringResource(id = R.string.full_access_to_all_remote_features))
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Yearly Plan
            PlanItem(
                isSelected = selectedPlan == "yearly",
                onClick = { selectedPlan = "yearly" },
                title = "Yearly Plan",
                price = yearlyPrice,
                subtitle = stringResource(id = R.string.first_3_days_free)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lifetime Plan
            PlanItem(
                isSelected = selectedPlan == "lifetime",
                onClick = { selectedPlan = "lifetime" },
                title = "Lifetime",
                price = lifetimePrice,
                subtitle = stringResource(id = R.string.pay_once_use_forever)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Continue Button
            Button(
                onClick = { onPurchase(selectedPlan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF3C8CE7), Color(0xFF00EAFF))
                        )
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Text(
                    text = if (selectedPlan == "yearly") stringResource(id = R.string.start_free_connect_tv) else stringResource(id = R.string.upgrade_now),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer
            Text(
                text = stringResource(id = R.string.no_payments_now),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            
            Text(
                text = stringResource(id = R.string.auto_renew_cancel_anytime),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Row(
                modifier = Modifier.padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.terms),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { /* TODO: Open terms */ }
                )
                Text(
                    text = stringResource(id = R.string.privacy),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { /* TODO: Open privacy */ }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun BenefitItem(icon: Int, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun PlanItem(
    isSelected: Boolean,
    onClick: () -> Unit,
    title: String,
    price: String,
    subtitle: String
) {
    val borderColor = if (isSelected) Color(0xFF00EAFF) else Color.White.copy(alpha = 0.2f)
    val backgroundColor = if (isSelected) Color(0xFF00EAFF).copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Radio Button
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .border(2.dp, if (isSelected) Color(0xFF00EAFF) else Color.White.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00EAFF))
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }

        Text(
            text = price,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}






