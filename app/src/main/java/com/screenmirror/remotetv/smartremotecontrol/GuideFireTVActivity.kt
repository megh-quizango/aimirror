package com.screenmirror.remotetv.smartremotecontrol

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.screenmirror.remotetv.smartremotecontrol.ui.theme.CastToTVTheme

class GuideFireTVActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CastToTVTheme {
                GuideScreen(onBackClick = { performBackPress() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideScreen(onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fire TV Setup Guide", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text("<", color = Color.White, fontSize = 24.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E24))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1E1E24))
                .padding(paddingValues)
                .padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "To use the remote with your Amazon Fire TV, you must enable ADB Debugging:",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            val steps = listOf(
                "1. On your Fire TV, go to Settings.",
                "2. Select 'My Fire TV' (or 'Device' / 'System').",
                "3. Select 'Developer Options'.",
                "   (If you don't see it, go to 'About', highlight your device name, and press the OK button 7 times).",
                "4. Turn ON 'ADB Debugging'.",
                "5. Try connecting from the app again. If a prompt appears on the TV asking to 'Allow USB debugging?', select 'Always allow from this computer' and click OK."
            )
            
            steps.forEach { step ->
                Text(
                    text = step,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(30.dp))
            
            Button(
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF94D8A))
            ) {
                Text("I Understand", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}

