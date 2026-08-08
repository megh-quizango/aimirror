import sys

remote_path = 'c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/screenmirror/remotetv/smartremotecontrol/RemoteActivity.kt'
with open(remote_path, 'r', encoding='utf-8') as f:
    content = f.read()

if 'import androidx.compose.ui.draw.clip' not in content:
    content = content.replace('import androidx.compose.ui.draw.drawWithContent', 'import androidx.compose.ui.draw.drawWithContent\nimport androidx.compose.ui.draw.clip')

# Fix textAlign in the Dialog message
old_text = "fontSize = 14.ssp, androidx.compose.ui.text.style.TextAlign.Center)"
new_text = "fontSize = 14.ssp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)"
content = content.replace(old_text, new_text)

with open(remote_path, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done fixing RemoteActivity.kt")
