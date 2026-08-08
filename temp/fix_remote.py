import sys

filepath = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Fix the duplicate keyboard sheet injections
bad_injection = """    if (showKeyboardSheet) {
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
"""
# Count them
print(f"Found {content.count(bad_injection)} injections")

# Remove all of them
content = content.replace(bad_injection, "")

# Add it back ONLY ONCE at the end of RemoteScreen() which is right after the ApplicationsBottomSheet call
good_injection = """    if (showAppsSheet) {
        com.quizangomedia.casttotv.ui.components.ApplicationsBottomSheet(
            apps = appsList,
            isLoading = appsLoading,
            onDismissRequest = { showAppsSheet = false },
            onAppClick = { appInfo ->
                showAppsSheet = false
                device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.launchAppWithInfo(appInfo, null)
            },
            onAppNameClick = { appName ->
                showAppsSheet = false
                device?.getCapability(com.connectsdk.service.capability.Launcher::class.java)?.launchApp(appName, null)
            }
        )
    }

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

# Replace the ApplicationsBottomSheet block with the proper one including onAppNameClick and KeyboardSheet
old_apps_block = """    if (showAppsSheet) {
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
}"""

content = content.replace(old_apps_block, good_injection)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print('Done fixing RemoteActivity.kt')
