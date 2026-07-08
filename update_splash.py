import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/SplashActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    '"Cast to TV"': 'androidx.compose.ui.res.stringResource(R.string.splash_cast_to_tv)'
}

for k, v in reps.items():
    content = content.replace(k, v)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated SplashActivity.kt")

filepath_connect = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ConnectActivity.kt"

with open(filepath_connect, "r", encoding="utf-8") as f:
    content = f.read()

reps_connect = {
    '"Search Devices"': 'androidx.compose.ui.res.stringResource(R.string.connect_title)',
    '"Searching for devices..."': 'androidx.compose.ui.res.stringResource(R.string.connect_searching)',
    '"No devices found yet"': 'androidx.compose.ui.res.stringResource(R.string.connect_no_devices)'
}

for k, v in reps_connect.items():
    content = content.replace(k, v)

with open(filepath_connect, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated ConnectActivity.kt")
