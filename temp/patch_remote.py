import sys

filepath = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
skip = False
for i, line in enumerate(lines):
    if '// Row 6: Amazon, Netflix, YouTube' in line:
        skip = True
        
        # Insert our new Rows 6, 7 and the Bottom Sheets
        new_content = """                // Row 6: Amazon, Netflix, YouTube
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedPngButton(
                        R.drawable.ic_prime, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.launchApp("Amazon Prime Video", null) } else { showNoDeviceDialog = true } 
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedPngButton(
                        R.drawable.ic_netflix_red, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.launchApp("Netflix", null) } else { showNoDeviceDialog = true } 
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedPngButton(
                        R.drawable.ic_youtube, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.launchApp("YouTube", null) } else { showNoDeviceDialog = true } 
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(2f))

                // Row 7: Apps Grid, Cast, Keyboard
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExpandedPngButton(
                        R.drawable.ic_more_apps, R.drawable.btn_remote_horizontal_small_default, 44, modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { 
                                appsLoading = true
                                showAppsSheet = true
                                device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.getAppList(object : com.connectsdk.service.capability.Launcher.AppListListener {
                                    override fun onSuccess(list: MutableList<com.connectsdk.core.AppInfo>?) {
                                        appsList = list ?: emptyList()
                                        appsLoading = false
                                    }
                                    override fun onError(error: com.connectsdk.service.command.ServiceCommandError?) {
                                        appsLoading = false
                                    }
                                })
                            } else { showNoDeviceDialog = true } 
                        }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_cast.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { if (isConnected) {  } else { showNoDeviceDialog = true } }
                    )
                    Spacer(modifier = Modifier.width(15.sdp))
                    ExpandedSvgButton(
                        "file:///android_asset/svg/ic_prim_keyboard.svg", R.drawable.btn_remote_horizontal_small_default, 44, imageLoader, 
                        modifier = Modifier.weight(1f), onClick = { 
                            if (isConnected) { showKeypadSheet = true } else { showNoDeviceDialog = true } 
                        }
                    )
                }
            }
        }
    }

    // Bottom Sheets
    if (showKeypadSheet) {
        com.quizangomedia.casttotv.ui.components.KeypadBottomSheet(
            onDismissRequest = { showKeypadSheet = false },
            onNumberClick = { num ->
                if (isConnected) {
                    if (isSamsung) {
                        val samsungKey = when(num) {
                            0 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_0
                            1 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_1
                            2 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_2
                            3 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_3
                            4 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_4
                            5 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_5
                            6 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_6
                            7 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_7
                            8 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_8
                            9 -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_9
                            else -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_0
                        }
                        samsungRemote.sendKey(samsungKey)
                    } else {
                        val keyCode = when(num) {
                            0 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_0
                            1 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_1
                            2 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_2
                            3 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_3
                            4 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_4
                            5 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_5
                            6 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_6
                            7 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_7
                            8 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_8
                            9 -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_9
                            else -> com.connectsdk.service.capability.KeyControl.KeyCode.NUM_0
                        }
                        keyControl?.sendKeyCode(keyCode, null)
                    }
                }
            },
            onColorClick = { color ->
                if (isConnected) {
                    if (isSamsung) {
                        val samsungColorKey = when(color) {
                            "red" -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_RED
                            "green" -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_GREEN
                            "yellow" -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_YELLOW
                            "blue" -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_CYAN
                            else -> com.quizangomedia.casttotv.manager.SamsungRemoteController.KEY_RED
                        }
                        samsungRemote.sendKey(samsungColorKey)
                    }
                }
            }
        )
    }
    
    if (showAppsSheet) {
        com.quizangomedia.casttotv.ui.components.ApplicationsBottomSheet(
            apps = appsList,
            isLoading = appsLoading,
            onDismissRequest = { showAppsSheet = false },
            onAppClick = { appInfo ->
                showAppsSheet = false
                device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.launchAppWithInfo(appInfo, null)
            }
        )
    }
}
"""
        new_lines.append(new_content + '\n')
    
    if skip and line.startswith('fun SvgButton'):
        skip = False
    
    if not skip:
        new_lines.append(line)

with open(filepath, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)
print('Done!')
