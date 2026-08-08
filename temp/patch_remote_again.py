import sys

filepath = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add showKeyboardSheet state variable
if "var showKeyboardSheet" not in content:
    content = content.replace(
        "var showKeypadSheet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }",
        "var showKeypadSheet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }\n    var showKeyboardSheet by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }"
    )

# 2. Add iconPaddingDp to ExpandedPngButton and ExpandedSvgButton
if "iconPaddingDp" not in content:
    content = content.replace(
        "fun ExpandedPngButton(pngRes: Int, bgRes: Int, heightDp: Int, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {",
        "fun ExpandedPngButton(pngRes: Int, bgRes: Int, heightDp: Int, modifier: Modifier = Modifier, enabled: Boolean = true, iconPaddingDp: Int = 12, onClick: () -> Unit) {"
    )
    content = content.replace(
        """        Image(
            painter = painterResource(id = pngRes),
            contentDescription = null,
            modifier = Modifier
                .padding(12.sdp)
                .fillMaxSize(),
            contentScale = ContentScale.Fit
        )""",
        """        Image(
            painter = painterResource(id = pngRes),
            contentDescription = null,
            modifier = Modifier
                .padding(iconPaddingDp.sdp)
                .fillMaxSize(),
            contentScale = ContentScale.Fit
        )"""
    )
    
# 3. Update Netflix Button to have smaller padding
content = content.replace(
    """                    ExpandedPngButton(
                        R.drawable.ic_netflix_red, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = {""",
    """                    ExpandedPngButton(
                        R.drawable.ic_netflix_red, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), iconPaddingDp = 6, onClick = {"""
)

# 4. Row 2: ic_controls.svg -> triggers Keypad Sheet
content = content.replace(
    """                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_controls.svg", R.drawable.btn_remote_horizontal_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )""",
    """                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_controls.svg", R.drawable.btn_remote_horizontal_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) { showKeypadSheet = true } else { showNoDeviceDialog = true } }
                    )"""
)

# 5. Row 7: ic_prim_keyboard.svg -> triggers Keyboard Sheet instead of Keypad Sheet
content = content.replace(
    """                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_prim_keyboard.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { showKeypadSheet = true } else { showNoDeviceDialog = true } 
                        }
                    )""",
    """                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_prim_keyboard.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { showKeyboardSheet = true } else { showNoDeviceDialog = true } 
                        }
                    )"""
)

# 6. Add KeyboardBottomSheet to the bottom of the Screen function
keyboard_sheet_call = """
    if (showKeyboardSheet) {
        com.quizangomedia.casttotv.ui.components.KeyboardBottomSheet(
            onDismissRequest = { showKeyboardSheet = false },
            onTextSubmit = { text ->
                if (isConnected) {
                    device?.getCapability(com.connectsdk.service.capability.TextInputControl::class.java)?.sendText(text)
                }
                showKeyboardSheet = false
            }
        )
    }
}
"""

if "if (showKeyboardSheet)" not in content:
    # Need to replace the final '}' of the RemoteScreen function. 
    # But wait, there might be multiple '}'. The easiest way is to look for the end of ApplicationsBottomSheet call.
    content = content.replace("""        )
    }
}""", """        )
    }""" + keyboard_sheet_call)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print('Done RemoteActivity.kt')
