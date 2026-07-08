import os

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/res"
paths = {"en": "values", "hi": "values-hi", "es": "values-es", "de": "values-de"}

new_strings = {
    "en": {
        "media_stop": "Stop",
        "media_add_queue": "Add Queue",
        "media_cast_video": "Cast Video",
        "dashboard_unknown_device": "Unknown Device"
    },
    "hi": {
        "media_stop": "रोकें",
        "media_add_queue": "कतार में जोड़ें",
        "media_cast_video": "वीडियो कास्ट करें",
        "dashboard_unknown_device": "अज्ञात डिवाइस"
    },
    "es": {
        "media_stop": "Detener",
        "media_add_queue": "Agregar a la cola",
        "media_cast_video": "Transmitir video",
        "dashboard_unknown_device": "Dispositivo desconocido"
    },
    "de": {
        "media_stop": "Stopp",
        "media_add_queue": "Zur Warteschlange hinzufügen",
        "media_cast_video": "Video übertragen",
        "dashboard_unknown_device": "Unbekanntes Gerät"
    }
}

for lang, new_vals in new_strings.items():
    file_path = os.path.join(base_dir, paths[lang], "strings.xml")
    with open(file_path, "r", encoding="utf-8") as f:
        xml_content = f.read()
    
    insert_str = ""
    for k, v in new_vals.items():
        insert_str += f'    <string name="{k}">{v}</string>\n'
    
    xml_content = xml_content.replace('</resources>', insert_str + '</resources>')
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(xml_content)

print("Updated strings.xml for MediaControlActivity")

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/MediaControlActivity.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

reps = {
    'TopControlButton("Stop"': 'TopControlButton(androidx.compose.ui.res.stringResource(R.string.media_stop)',
    'TopControlButton("Add Queue"': 'TopControlButton(androidx.compose.ui.res.stringResource(R.string.media_add_queue)',
    'TopControlButton("Remote"': 'TopControlButton(androidx.compose.ui.res.stringResource(R.string.dashboard_remote)',
    'text = if (mediaType == "image") "Cast Photos" else if (mediaType == "youtube") "Cast YouTube" else "Cast Video"': 'text = if (mediaType == "image") androidx.compose.ui.res.stringResource(R.string.dashboard_cast_photos) else if (mediaType == "youtube") androidx.compose.ui.res.stringResource(R.string.dashboard_cast_youtube) else androidx.compose.ui.res.stringResource(R.string.media_cast_video)'
}
for k, v in reps.items():
    content = content.replace(k, v)

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

filepath_main = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/MainActivity.kt"
with open(filepath_main, "r", encoding="utf-8") as f:
    content_main = f.read()
content_main = content_main.replace('?: "Unknown Device"', '?: androidx.compose.ui.res.stringResource(R.string.dashboard_unknown_device)')
with open(filepath_main, "w", encoding="utf-8") as f:
    f.write(content_main)

print("Updated MediaControlActivity & MainActivity unknown device string")
