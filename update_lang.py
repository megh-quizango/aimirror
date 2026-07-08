import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/LanguageActivity.kt"

with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

# Replace texts
content = content.replace('"App Languages"', 'androidx.compose.ui.res.stringResource(R.string.language_title)')
content = content.replace('"Save"', 'androidx.compose.ui.res.stringResource(R.string.language_save)')
content = content.replace('Text("System Default"', 'Text(androidx.compose.ui.res.stringResource(R.string.language_system_default)')

# Update Language logic
logic_old = '''    var selectedLanguage by remember { mutableStateOf("System Default") }
    val languages = listOf("System Default", "English", "Hindi", "Español", "Deutsch")'''

logic_new = '''    val context = androidx.compose.ui.platform.LocalContext.current
    val currentLangCode = com.quizangomedia.casttotv.utils.LocaleHelper.getLanguage(context)
    val defaultSelection = when(currentLangCode) {
        "en" -> "English"
        "hi" -> "Hindi"
        "es" -> "Español"
        "de" -> "Deutsch"
        else -> "System Default"
    }
    var selectedLanguage by remember { mutableStateOf(defaultSelection) }
    val languages = listOf("System Default", "English", "Hindi", "Español", "Deutsch")'''

content = content.replace(logic_old, logic_new)

# Update Save logic
save_old = '''                LanguageScreen(
                    onSaveClick = {
                        startActivity(Intent(this, IntroActivity::class.java))
                        finish()
                    }
                )'''

save_new = '''                LanguageScreen(
                    onSaveClick = { langName ->
                        val code = when(langName) {
                            "English" -> "en"
                            "Hindi" -> "hi"
                            "Español" -> "es"
                            "Deutsch" -> "de"
                            else -> ""
                        }
                        com.quizangomedia.casttotv.utils.LocaleHelper.setLanguage(this, code)
                        startActivity(Intent(this, IntroActivity::class.java))
                        finish()
                    }
                )'''

content = content.replace(save_old, save_new)
content = content.replace('fun LanguageScreen(onSaveClick: () -> Unit) {', 'fun LanguageScreen(onSaveClick: (String) -> Unit) {')
content = content.replace('.clickable { onSaveClick() }', '.clickable { onSaveClick(selectedLanguage) }')

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Updated LanguageActivity.kt")
