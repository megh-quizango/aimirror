import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/PermissionActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    '"Permission Required"': 'androidx.compose.ui.res.stringResource(R.string.permission_title)',
    '"To cast photos, videos, and audio to your TV, please grant storage permissions."': 'androidx.compose.ui.res.stringResource(R.string.permission_subtitle)',
    '"Continue"': 'androidx.compose.ui.res.stringResource(R.string.permission_continue)'
}

for k, v in reps.items():
    content = content.replace(k, v)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated PermissionActivity.kt")
