import sys

remote_path = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/screenmirror/remotetv/smartremotecontrol/RemoteActivity.kt'
with open(remote_path, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add drawWithContent import to RemoteActivity
if 'import androidx.compose.ui.draw.drawWithContent' not in content:
    content = content.replace('import androidx.compose.ui.graphics.Color', 'import androidx.compose.ui.graphics.Color\nimport androidx.compose.ui.draw.drawWithContent')

# 2. Replace AlertDialog with shiny Dialog
old_dialog = """    if (showNoDeviceDialog) {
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
    }"""

new_dialog = """    if (showNoDeviceDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showNoDeviceDialog = false }) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .background(Color(0xFF2C2C35))
                    .padding(24.sdp)
            ) {
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(androidx.compose.ui.res.stringResource(R.string.remote_no_device_title), fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.ssp)
                    Spacer(modifier = Modifier.height(8.sdp))
                    Text(androidx.compose.ui.res.stringResource(R.string.remote_no_device_message), color = Color.White.copy(alpha = 0.8f), fontSize = 14.ssp, androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(modifier = Modifier.height(24.sdp))
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(48.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(100.dp))
                            .background(Color(0xFF1E85FF))
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                        startY = 0f,
                                        endY = size.height * 0.4f
                                    )
                                )
                            }
                            .clickable { 
                                showNoDeviceDialog = false
                                context.startActivity(Intent(context, ConnectActivity::class.java))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = androidx.compose.ui.res.stringResource(R.string.remote_connect),
                            color = Color.White,
                            fontSize = 16.ssp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }"""

content = content.replace(old_dialog, new_dialog)

with open(remote_path, 'w', encoding='utf-8') as f:
    f.write(content)


# 3. Patch BottomSheets.kt
bottom_path = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/screenmirror/remotetv/smartremotecontrol/ui/components/BottomSheets.kt'
with open(bottom_path, 'r', encoding='utf-8') as f:
    bcontent = f.read()

if 'import androidx.compose.ui.draw.drawWithContent' not in bcontent:
    bcontent = bcontent.replace('import androidx.compose.ui.graphics.Color', 'import androidx.compose.ui.graphics.Color\nimport androidx.compose.ui.draw.drawWithContent\nimport androidx.compose.ui.graphics.Brush')

old_button = """                Button(
                    onClick = { onTextSubmit(text) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E85FF)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("DONE", color = Color.White)
                }"""

new_button = """                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFF1E85FF))
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                    startY = 0f,
                                    endY = size.height * 0.4f
                                )
                            )
                        }
                        .clickable { onTextSubmit(text) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("DONE", color = Color.White, fontWeight = FontWeight.SemiBold)
                }"""

bcontent = bcontent.replace(old_button, new_button)

with open(bottom_path, 'w', encoding='utf-8') as f:
    f.write(bcontent)

print("Done patching UI")
