import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/HowToUseActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    '"How to use?"': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_title)',
    '"I Got It"': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_got_it)',
    '"1. Make sure your phone and TV are connected to the same Wi-Fi network."': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_step_1)',
    '"2. Click the connect button."': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_step_2)',
    '"3. Look for the device you want to connect to."': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_step_3)',
    '"4. Select the feature you want to use: cast photos or cast video,. ."': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_step_4)',
    '"5. Select the image or video you want to show on your TV and start enjoying."': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_step_5)'
}
for k, v in reps.items():
    content = content.replace(k, v)
with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)


filepath_service = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/service/ScreenRecorderService.kt"
with open(filepath_service, "r", encoding="utf-8") as f:
    content_service = f.read()

content_service = content_service.replace('"Screen Mirroring"', 'getString(R.string.service_screen_mirroring_title)')
content_service = content_service.replace('"Sharing screen to Web Browser"', 'getString(R.string.service_screen_mirroring_text)')

with open(filepath_service, "w", encoding="utf-8") as f:
    f.write(content_service)

print("Updated leftover strings in HowToUse and Service")
