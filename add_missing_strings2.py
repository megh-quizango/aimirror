import os

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/res"
paths = {"en": "values", "hi": "values-hi", "es": "values-es", "de": "values-de"}

new_strings = {
    "en": {
        "dashboard_app_title_ai_mirror": "AI MIRROR",
        "dashboard_app_subtitle": "Screen Mirroring TV",
        "dashboard_wifi_warning": "Make sure your phone and TV are connected to the same Wi-Fi network.",
        "dashboard_click_to_connect": "Click to Connect with TV",
        "dashboard_screen_mirroring_desc": "Mirror all content from your phone to other devices",
        "dashboard_remote_tv_title": "Remote TV",
        "dashboard_remote_desc": "Control your TV devices easily and quickly",
        "dashboard_media_cast_title": "Media Cast",
        "dashboard_media_cast_desc": "Media tools support a lot of features",
        "dashboard_youtube_icon": "Youtube",
        "dashboard_video_icon": "Video",
        "dashboard_photos_icon": "Photos",
        
        "connect_wifi_warning": "Make sure your devices are on the same Wi-Fi",
        
        "screen_mirroring_title": "Screen Mirroring",
        "screen_mirroring_dont_leave": "Don't leave this page before connected.",
        
        "settings_languages": "Languages",
        "settings_share_app": "Share App",
        "settings_rate_app": "Rate App"
    },
    "hi": {
        "dashboard_app_title_ai_mirror": "AI MIRROR",
        "dashboard_app_subtitle": "स्क्रीन मिररिंग टीवी",
        "dashboard_wifi_warning": "सुनिश्चित करें कि आपका फ़ोन और टीवी एक ही वाई-फाई नेटवर्क से जुड़े हैं।",
        "dashboard_click_to_connect": "टीवी से कनेक्ट करने के लिए क्लिक करें",
        "dashboard_screen_mirroring_desc": "अपने फ़ोन की सभी सामग्री अन्य उपकरणों पर मिरर करें",
        "dashboard_remote_tv_title": "रिमोट टीवी",
        "dashboard_remote_desc": "आसानी और तेज़ी से अपने टीवी उपकरणों को नियंत्रित करें",
        "dashboard_media_cast_title": "मीडिया कास्ट",
        "dashboard_media_cast_desc": "मीडिया उपकरण कई सुविधाओं का समर्थन करते हैं",
        "dashboard_youtube_icon": "यूट्यूब",
        "dashboard_video_icon": "वीडियो",
        "dashboard_photos_icon": "तस्वीरें",
        
        "connect_wifi_warning": "सुनिश्चित करें कि आपके डिवाइस एक ही वाई-फाई पर हैं",
        
        "screen_mirroring_title": "स्क्रीन मिररिंग",
        "screen_mirroring_dont_leave": "कनेक्ट होने से पहले इस पृष्ठ को न छोड़ें।",
        
        "settings_languages": "भाषाएँ",
        "settings_share_app": "ऐप साझा करें",
        "settings_rate_app": "ऐप को रेट करें"
    },
    "es": {
        "dashboard_app_title_ai_mirror": "AI MIRROR",
        "dashboard_app_subtitle": "Duplicación de Pantalla de TV",
        "dashboard_wifi_warning": "Asegúrate de que tu teléfono y tu TV estén conectados a la misma red Wi-Fi.",
        "dashboard_click_to_connect": "Haz clic para conectar con la TV",
        "dashboard_screen_mirroring_desc": "Duplica todo el contenido de tu teléfono a otros dispositivos",
        "dashboard_remote_tv_title": "TV Remoto",
        "dashboard_remote_desc": "Controla tus dispositivos de TV de manera fácil y rápida",
        "dashboard_media_cast_title": "Transmisión de Medios",
        "dashboard_media_cast_desc": "Las herramientas multimedia admiten muchas funciones",
        "dashboard_youtube_icon": "Youtube",
        "dashboard_video_icon": "Video",
        "dashboard_photos_icon": "Fotos",
        
        "connect_wifi_warning": "Asegúrate de que tus dispositivos estén en la misma red Wi-Fi",
        
        "screen_mirroring_title": "Espejo de pantalla",
        "screen_mirroring_dont_leave": "No abandones esta página antes de conectarte.",
        
        "settings_languages": "Idiomas",
        "settings_share_app": "Compartir App",
        "settings_rate_app": "Calificar App"
    },
    "de": {
        "dashboard_app_title_ai_mirror": "AI MIRROR",
        "dashboard_app_subtitle": "Bildschirmspiegelung TV",
        "dashboard_wifi_warning": "Stellen Sie sicher, dass Ihr Telefon und Fernseher mit demselben WLAN verbunden sind.",
        "dashboard_click_to_connect": "Klicken, um mit TV zu verbinden",
        "dashboard_screen_mirroring_desc": "Spiegeln Sie alle Inhalte Ihres Telefons auf andere Geräte",
        "dashboard_remote_tv_title": "Fernbedienung TV",
        "dashboard_remote_desc": "Steuern Sie Ihre TV-Geräte einfach und schnell",
        "dashboard_media_cast_title": "Medien übertragen",
        "dashboard_media_cast_desc": "Medientools unterstützen viele Funktionen",
        "dashboard_youtube_icon": "Youtube",
        "dashboard_video_icon": "Video",
        "dashboard_photos_icon": "Fotos",
        
        "connect_wifi_warning": "Stellen Sie sicher, dass sich Ihre Geräte im selben WLAN befinden",
        
        "screen_mirroring_title": "Bildschirmspiegelung",
        "screen_mirroring_dont_leave": "Verlassen Sie diese Seite nicht, bevor Sie verbunden sind.",
        
        "settings_languages": "Sprachen",
        "settings_share_app": "App teilen",
        "settings_rate_app": "App bewerten"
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

print("Added missing strings for dashboard, connect, settings, screen_mirroring to xmls")
