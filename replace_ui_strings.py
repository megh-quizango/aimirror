import os

def replace_in_file(filepath, reps):
    with open(filepath, "r", encoding="utf-8") as f:
        content = f.read()
    for k, v in reps.items():
        content = content.replace(k, v)
    with open(filepath, "w", encoding="utf-8") as f:
        f.write(content)

# MainActivity.kt
main_reps = {
    '"AI MIRROR"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_app_title_ai_mirror)',
    '"Screen Mirroring TV"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_app_subtitle)',
    '"Make sure your phone and TV are\\nconnected to the same Wi-Fi network."': 'androidx.compose.ui.res.stringResource(R.string.dashboard_wifi_warning)',
    '"Make sure your phone and TV are connected to the same Wi-Fi network."': 'androidx.compose.ui.res.stringResource(R.string.dashboard_wifi_warning)',
    '"Click to Connect with TV"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_click_to_connect)',
    '"Mirror all content from your phone\\nto other devices"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_screen_mirroring_desc)',
    '"Mirror all content from your phone to other devices"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_screen_mirroring_desc)',
    '"Remote TV"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_remote_tv_title)',
    '"Control your TV devices easily and\\nquickly"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_remote_desc)',
    '"Control your TV devices easily and quickly"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_remote_desc)',
    '"Media Cast"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_media_cast_title)',
    '"Media tools support a lot of features"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_media_cast_desc)',
    '"Youtube"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_youtube_icon)',
    '"Video"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_video_icon)',
    '"Photos"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_photos_icon)'
}
replace_in_file("c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/MainActivity.kt", main_reps)

# ConnectActivity.kt
connect_reps = {
    '"Make sure your devices are on the same Wi-Fi"': 'androidx.compose.ui.res.stringResource(R.string.connect_wifi_warning)'
}
replace_in_file("c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ConnectActivity.kt", connect_reps)

# ScreenMirroringActivity.kt
sm_reps = {
    'Text("Screen Mirroring"': 'Text(androidx.compose.ui.res.stringResource(R.string.screen_mirroring_title)',
    '"Don\'t leave this page before connected."': 'androidx.compose.ui.res.stringResource(R.string.screen_mirroring_dont_leave)',
    '"How to use?"': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_title)',
    '"Start"': 'androidx.compose.ui.res.stringResource(R.string.intro_start)'
}
replace_in_file("c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ScreenMirroringActivity.kt", sm_reps)

# SettingsActivity.kt
settings_reps = {
    '"Languages"': 'androidx.compose.ui.res.stringResource(R.string.settings_languages)',
    '"How to use?"': 'androidx.compose.ui.res.stringResource(R.string.how_to_use_title)',
    '"Share App"': 'androidx.compose.ui.res.stringResource(R.string.settings_share_app)',
    '"Rate App"': 'androidx.compose.ui.res.stringResource(R.string.settings_rate_app)',
    '"Privacy policy"': 'androidx.compose.ui.res.stringResource(R.string.settings_privacy)'
}
replace_in_file("c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/SettingsActivity.kt", settings_reps)

print("Updated ui files with string resources")
