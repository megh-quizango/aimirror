import os
import re

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/res"
paths = {"en": "values", "hi": "values-hi", "es": "values-es", "de": "values-de"}

replacements = {
    "en": {
        "app_name": "AI Screen Mirror: Cast To TV",
        "splash_cast_to_tv": "AI Screen Mirror: Cast To TV",
        "dashboard_app_title_ai_mirror": "AI SCREEN MIRROR",
        "dashboard_app_subtitle": "Cast To TV"
    },
    "hi": {
        "app_name": "AI Screen Mirror: Cast To TV",
        "splash_cast_to_tv": "AI Screen Mirror: टीवी पर कास्ट करें",
        "dashboard_app_title_ai_mirror": "AI SCREEN MIRROR",
        "dashboard_app_subtitle": "टीवी पर कास्ट करें"
    },
    "es": {
        "app_name": "AI Screen Mirror: Cast To TV",
        "splash_cast_to_tv": "AI Screen Mirror: Transmitir a la TV",
        "dashboard_app_title_ai_mirror": "AI SCREEN MIRROR",
        "dashboard_app_subtitle": "Transmitir a la TV"
    },
    "de": {
        "app_name": "AI Screen Mirror: Cast To TV",
        "splash_cast_to_tv": "AI Screen Mirror: Auf TV übertragen",
        "dashboard_app_title_ai_mirror": "AI SCREEN MIRROR",
        "dashboard_app_subtitle": "Auf TV übertragen"
    }
}

for lang, vals in replacements.items():
    file_path = os.path.join(base_dir, paths[lang], "strings.xml")
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()
    
    for k, v in vals.items():
        # Replace the value inside the tags
        content = re.sub(f'<string name="{k}">.*?</string>', f'<string name="{k}">{v}</string>', content)
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

print("Updated app name and branding strings in all languages")
