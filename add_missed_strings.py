import os

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/res"
paths = {"en": "values", "hi": "values-hi", "es": "values-es", "de": "values-de"}

new_strings = {
    "en": {
        "how_to_use_title": "How to use?",
        "how_to_use_got_it": "I Got It",
        "how_to_use_step_1": "1. Make sure your phone and TV are connected to the same Wi-Fi network.",
        "how_to_use_step_2": "2. Click the connect button.",
        "how_to_use_step_3": "3. Look for the device you want to connect to.",
        "how_to_use_step_4": "4. Select the feature you want to use: cast photos or cast video.",
        "how_to_use_step_5": "5. Select the image or video you want to show on your TV and start enjoying.",
        "service_screen_mirroring_title": "Screen Mirroring",
        "service_screen_mirroring_text": "Sharing screen to Web Browser"
    },
    "hi": {
        "how_to_use_title": "कैसे उपयोग करें?",
        "how_to_use_got_it": "समझ गया",
        "how_to_use_step_1": "1. सुनिश्चित करें कि आपका फ़ोन और टीवी एक ही वाई-फाई नेटवर्क से जुड़े हैं।",
        "how_to_use_step_2": "2. कनेक्ट बटन पर क्लिक करें।",
        "how_to_use_step_3": "3. उस डिवाइस को खोजें जिससे आप कनेक्ट करना चाहते हैं।",
        "how_to_use_step_4": "4. वह सुविधा चुनें जिसका आप उपयोग करना चाहते हैं: तस्वीरें कास्ट करें या वीडियो कास्ट करें।",
        "how_to_use_step_5": "5. वह छवि या वीडियो चुनें जिसे आप अपने टीवी पर दिखाना चाहते हैं और आनंद लेना शुरू करें।",
        "service_screen_mirroring_title": "स्क्रीन मिररिंग",
        "service_screen_mirroring_text": "वेब ब्राउज़र पर स्क्रीन साझा की जा रही है"
    },
    "es": {
        "how_to_use_title": "¿Cómo utilizar?",
        "how_to_use_got_it": "Entendido",
        "how_to_use_step_1": "1. Asegúrate de que tu teléfono y tu TV estén conectados a la misma red Wi-Fi.",
        "how_to_use_step_2": "2. Haz clic en el botón de conectar.",
        "how_to_use_step_3": "3. Busca el dispositivo al que deseas conectarte.",
        "how_to_use_step_4": "4. Selecciona la función que deseas utilizar: transmitir fotos o videos.",
        "how_to_use_step_5": "5. Selecciona la imagen o el video que deseas mostrar en tu televisor y comienza a disfrutar.",
        "service_screen_mirroring_title": "Espejo de pantalla",
        "service_screen_mirroring_text": "Compartiendo pantalla con el navegador web"
    },
    "de": {
        "how_to_use_title": "Wie benutzt man?",
        "how_to_use_got_it": "Verstanden",
        "how_to_use_step_1": "1. Stellen Sie sicher, dass Ihr Telefon und Fernseher mit demselben WLAN verbunden sind.",
        "how_to_use_step_2": "2. Klicken Sie auf die Verbindungstaste.",
        "how_to_use_step_3": "3. Suchen Sie das Gerät, mit dem Sie sich verbinden möchten.",
        "how_to_use_step_4": "4. Wählen Sie die Funktion aus, die Sie verwenden möchten: Fotos oder Videos übertragen.",
        "how_to_use_step_5": "5. Wählen Sie das Bild oder Video aus, das Sie auf Ihrem Fernseher anzeigen möchten, und genießen Sie es.",
        "service_screen_mirroring_title": "Bildschirmspiegelung",
        "service_screen_mirroring_text": "Bildschirm wird im Webbrowser freigegeben"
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

print("Updated strings.xml for missed texts")
