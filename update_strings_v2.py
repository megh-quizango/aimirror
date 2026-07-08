import os

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/res"

new_strings = {
    "en": {
        "screen_mirroring_smart_tv": "Smart TV",
        "screen_mirroring_web_browser": "Web Browser",
        "screen_mirroring_instruction_1": "1. Make sure that your device and TV are connected to the same WIFI network.",
        "screen_mirroring_instruction_2": "2. Make sure that Miracast Display enabled and supported by your TV model.",
        "screen_mirroring_instruction_3": "3. Click Start button and Select your TV to begin Screen Mirroring.",
        "youtube_extracting_video": "Extracting video streams.",
        "toast_connecting_to": "Connecting to %1\.",
        "toast_connect_wifi": "Please connect to Wi-Fi",
        "toast_tv_unsupported": "TV does not support media casting",
        "toast_connect_tv_first": "Please connect to a TV first",
        "toast_permission_required": "Permission is required to continue"
    },
    "hi": {
        "screen_mirroring_smart_tv": "स्मार्ट टीवी",
        "screen_mirroring_web_browser": "वेब ब्राउज़र",
        "screen_mirroring_instruction_1": "1. सुनिश्चित करें कि आपका डिवाइस और टीवी एक ही वाईफ़ाई नेटवर्क से जुड़े हैं।",
        "screen_mirroring_instruction_2": "2. सुनिश्चित करें कि मिराकास्ट डिस्प्ले आपके टीवी मॉडल द्वारा सक्षम और समर्थित है।",
        "screen_mirroring_instruction_3": "3. स्क्रीन मिररिंग शुरू करने के लिए स्टार्ट बटन पर क्लिक करें और अपना टीवी चुनें।",
        "youtube_extracting_video": "वीडियो स्ट्रीम निकाली जा रही है।",
        "toast_connecting_to": "%1\ से कनेक्ट हो रहा है।",
        "toast_connect_wifi": "कृपया वाई-फाई से कनेक्ट करें",
        "toast_tv_unsupported": "टीवी मीडिया कास्टिंग का समर्थन नहीं करता है",
        "toast_connect_tv_first": "कृपया पहले टीवी से कनेक्ट करें",
        "toast_permission_required": "जारी रखने के लिए अनुमति आवश्यक है"
    },
    "es": {
        "screen_mirroring_smart_tv": "Smart TV",
        "screen_mirroring_web_browser": "Navegador Web",
        "screen_mirroring_instruction_1": "1. Asegúrate de que tu dispositivo y el televisor estén en la misma red WIFI.",
        "screen_mirroring_instruction_2": "2. Asegúrate de que Miracast Display esté habilitado y soportado por tu TV.",
        "screen_mirroring_instruction_3": "3. Haz clic en Iniciar y selecciona tu TV para duplicar la pantalla.",
        "youtube_extracting_video": "Extrayendo transmisiones de video.",
        "toast_connecting_to": "Conectando a %1\.",
        "toast_connect_wifi": "Por favor, conéctate al Wi-Fi",
        "toast_tv_unsupported": "El televisor no soporta transmisión de medios",
        "toast_connect_tv_first": "Por favor, conéctate a un televisor primero",
        "toast_permission_required": "Se requiere permiso para continuar"
    },
    "de": {
        "screen_mirroring_smart_tv": "Smart-TV",
        "screen_mirroring_web_browser": "Webbrowser",
        "screen_mirroring_instruction_1": "1. Stellen Sie sicher, dass Ihr Gerät und der Fernseher mit demselben WLAN verbunden sind.",
        "screen_mirroring_instruction_2": "2. Stellen Sie sicher, dass Miracast aktiviert ist und von Ihrem TV unterstützt wird.",
        "screen_mirroring_instruction_3": "3. Klicken Sie auf Start und wählen Sie Ihren TV, um die Bildschirmspiegelung zu beginnen.",
        "youtube_extracting_video": "Videostreams werden extrahiert.",
        "toast_connecting_to": "Verbinde mit %1\.",
        "toast_connect_wifi": "Bitte mit WLAN verbinden",
        "toast_tv_unsupported": "Fernseher unterstützt keine Medienübertragung",
        "toast_connect_tv_first": "Bitte zuerst mit einem Fernseher verbinden",
        "toast_permission_required": "Berechtigung erforderlich, um fortzufahren"
    }
}

paths = {
    "en": "values",
    "hi": "values-hi",
    "es": "values-es",
    "de": "values-de"
}

for lang, new_vals in new_strings.items():
    dir_path = os.path.join(base_dir, paths[lang])
    file_path = os.path.join(dir_path, "strings.xml")
    
    with open(file_path, "r", encoding="utf-8") as f:
        xml_content = f.read()
    
    # insert before </resources>
    insert_str = ""
    for k, v in new_vals.items():
        insert_str += f'    <string name="{k}">{v}</string>\n'
    
    xml_content = xml_content.replace('</resources>', insert_str + '</resources>')
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(xml_content)

print("Updated strings.xml files.")
