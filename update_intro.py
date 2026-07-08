import os
import re

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/IntroActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

# Replace strings
content = content.replace('"Mirror your screen in just\\none tap"', 'androidx.compose.ui.res.stringResource(R.string.intro_slide_1_title)')
content = content.replace('"Stream effortlessly to any\\ndevice nearby"', 'androidx.compose.ui.res.stringResource(R.string.intro_slide_2_title)')
content = content.replace('"Cast and display all your\\nfiles instantly"', 'androidx.compose.ui.res.stringResource(R.string.intro_slide_3_title)')
content = content.replace('"Control TVs from every\\nmajor brand"', 'androidx.compose.ui.res.stringResource(R.string.intro_slide_4_title)')
content = content.replace('if (isLastPage) "Start" else "Next"', 'if (isLastPage) androidx.compose.ui.res.stringResource(R.string.intro_start) else androidx.compose.ui.res.stringResource(R.string.intro_next)')

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated IntroActivity.kt")
