import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/SettingsActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    '"Settings"': 'androidx.compose.ui.res.stringResource(R.string.settings_title)',
    '"Rate Us"': 'androidx.compose.ui.res.stringResource(R.string.settings_rate_us)',
    '"Share"': 'androidx.compose.ui.res.stringResource(R.string.settings_share)',
    '"Privacy Policy"': 'androidx.compose.ui.res.stringResource(R.string.settings_privacy)',
    '"Terms of Service"': 'androidx.compose.ui.res.stringResource(R.string.settings_terms)',
    '"App Language"': 'androidx.compose.ui.res.stringResource(R.string.settings_app_language)',
    '"Version"': 'androidx.compose.ui.res.stringResource(R.string.settings_version)'
}

for k, v in reps.items():
    content = content.replace(k, v)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated SettingsActivity.kt")
