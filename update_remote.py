import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/RemoteActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    'Text("No Device Connected"': 'Text(androidx.compose.ui.res.stringResource(R.string.remote_no_device_title)',
    '"Please connect to a device to use the remote."': 'androidx.compose.ui.res.stringResource(R.string.remote_no_device_message)',
    'Text("Connect"': 'Text(androidx.compose.ui.res.stringResource(R.string.remote_connect)',
    'Text("Cancel"': 'Text(androidx.compose.ui.res.stringResource(R.string.remote_cancel)',
    '"Upgrade now"': 'androidx.compose.ui.res.stringResource(R.string.remote_upgrade_now)',
    '"GUIDE"': 'androidx.compose.ui.res.stringResource(R.string.remote_guide)',
    '"MENU"': 'androidx.compose.ui.res.stringResource(R.string.remote_menu)',
    '"OK"': 'androidx.compose.ui.res.stringResource(R.string.remote_ok)',
    '"CH"': 'androidx.compose.ui.res.stringResource(R.string.remote_ch)'
}

for k, v in reps.items():
    content = content.replace(k, v)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated RemoteActivity.kt")
