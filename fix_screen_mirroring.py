import re

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/ScreenMirroringActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

# Fix non-composable contexts using stringResource for Smart TV and Web Browser
# 1. intent.getStringExtra
content = content.replace('val initialTab = intent.getStringExtra("selectedTab") ?: androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv)', 'val initialTab = intent.getStringExtra("selectedTab") ?: "Smart TV"')
# 2. onClick checks
content = content.replace('if (tab == androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv))', 'if (tab == "Smart TV")')
# 3. Default parameter
content = content.replace('fun ScreenMirroringScreen(initialTab: String = androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv),', 'fun ScreenMirroringScreen(initialTab: String = "Smart TV",')
# 4. background conditions
content = content.replace('if (selectedTab == androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv))', 'if (selectedTab == "Smart TV")')
content = content.replace('if (selectedTab == androidx.compose.ui.res.stringResource(R.string.screen_mirroring_web_browser))', 'if (selectedTab == "Web Browser")')
# 5. clickable assignment
content = content.replace('clickable { selectedTab = androidx.compose.ui.res.stringResource(R.string.screen_mirroring_smart_tv) }', 'clickable { selectedTab = "Smart TV" }')
content = content.replace('clickable { selectedTab = androidx.compose.ui.res.stringResource(R.string.screen_mirroring_web_browser) }', 'clickable { selectedTab = "Web Browser" }')

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Fixed ScreenMirroringActivity")
