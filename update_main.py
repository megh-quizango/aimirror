import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/MainActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    '"Hi, Megh!"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_greeting)',
    '"Get Premium"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_premium)',
    '"Search Devices"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_search_devices)',
    '"Connect to TV"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_connect_tv)',
    '"Connected to"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_connected_to)',
    '"Disconnect"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_disconnect)',
    '"Recent Connected Devices"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_recent_connected)',
    '"Features"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_features)',
    '"Remote"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_remote)',
    '"Media Control"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_media_control)',
    '"Cast Photos"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_cast_photos)',
    '"Cast Videos"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_cast_videos)',
    '"Cast Audio"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_cast_audio)',
    '"Cast YouTube"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_cast_youtube)',
    '"Screen Mirroring"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_screen_mirroring)',
    '"Exit App"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_exit_title)',
    '"Are you sure you want to exit?"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_exit_message)',
    '"Exit"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_exit_confirm)',
    '"Cancel"': 'androidx.compose.ui.res.stringResource(R.string.dashboard_exit_cancel)'
}

for k, v in reps.items():
    content = content.replace(k, v)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated MainActivity.kt")
