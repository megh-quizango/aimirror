import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ScreenMirroringActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    '"Smart TV"': 'androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv)',
    '"Web Browser"': 'androidx.compose.ui.res.stringResource(R.string.screen_mirroring_web_browser)',
    '"1. Make sure that your device and TV are connected to the same WIFI network."': 'androidx.compose.ui.res.stringResource(R.string.screen_mirroring_instruction_1)',
    '"2. Make sure that Miracast Display enabled and supported by your TV model."': 'androidx.compose.ui.res.stringResource(R.string.screen_mirroring_instruction_2)',
    '"3. Click Start button and Select your TV to begin Screen Mirroring."': 'androidx.compose.ui.res.stringResource(R.string.screen_mirroring_instruction_3)'
}
for k, v in reps.items():
    content = content.replace(k, v)
with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/YoutubeBrowserActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace('"Extracting video streams."', 'androidx.compose.ui.res.stringResource(R.string.youtube_extracting_video)')
with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ConnectActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace('"Connecting to ${device.friendlyName}."', 'context.getString(R.string.toast_connecting_to, device.friendlyName)')
with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/MainActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace('"Please connect to Wi-Fi"', 'context.getString(R.string.toast_connect_wifi)')
content = content.replace('"TV does not support media casting"', 'context.getString(R.string.toast_tv_unsupported)')
content = content.replace('"Please connect to a TV first"', 'context.getString(R.string.toast_connect_tv_first)')
with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/PermissionActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()
content = content.replace('"Permission is required to continue"', 'context.getString(R.string.toast_permission_required)')
with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated leftover strings")
