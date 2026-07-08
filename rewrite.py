import re

with open('c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add showNoDeviceDialog state
dialog_state = '''    var showNoDeviceDialog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    if (showNoDeviceDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNoDeviceDialog = false },
            containerColor = Color(0xFF2C2C35),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.8f),
            title = { Text("No Device Connected", fontWeight = FontWeight.Bold) },
            text = { Text("Please connect to a device to use the remote.") },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = { 
                        showNoDeviceDialog = false
                        context.startActivity(Intent(context, ConnectActivity::class.java))
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFFF94D8A))
                ) {
                    Text("Connect", color = Color.White)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showNoDeviceDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    Scaffold('''

content = content.replace('    Scaffold(', dialog_state)

# 2. Fix the Upgrade Now button text
content = content.replace('text = if (isConnected) "Upgrade now" else "Connect now",', 'text = "Upgrade now",')

# 3. Remove enabled = isConnected, from button wrappers
content = re.sub(r'enabled = isConnected,\s*', '', content)

# 4. Modify onClick = { ... } to include the dialog check
def replace_onclick(match):
    inner = match.group(1).strip()
    return f'onClick = {{ if (isConnected) {{ {inner} }} else {{ showNoDeviceDialog = true }} }}'

content = re.sub(r'onClick = \{\s*(.*?)\s*\}', replace_onclick, content)

# 5. Modify .clickable(enabled = isConnected) { ... } for the D-Pad
def replace_clickable(match):
    inner = match.group(1).strip()
    return f'.clickable {{ if (isConnected) {{ {inner} }} else {{ showNoDeviceDialog = true }} }}'

content = re.sub(r'\.clickable\(enabled = isConnected\)\s*\{\s*(.*?)\s*\}', replace_clickable, content)

# 6. For the wrappers at the bottom, change their alpha so they are always 1f
content = content.replace('.alpha(if (enabled) 1f else 0.5f)', '.alpha(1f)')

with open('c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt', 'w', encoding='utf-8') as f:
    f.write(content)

print("Done")
