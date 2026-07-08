import os
import re

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/res"

paths = {
    "en": "values",
    "hi": "values-hi",
    "es": "values-es",
    "de": "values-de"
}

for lang, val_dir in paths.items():
    file_path = os.path.join(base_dir, val_dir, "strings.xml")
    with open(file_path, "r", encoding="utf-8") as f:
        content = f.read()
    
    # fix %1\. to %1$s
    content = re.sub(r'%1\\\.', r'%1$s', content)
    # fix hindi %1\  to %1$s
    content = re.sub(r'%1\\\s', r'%1$s ', content)
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)
print("Fixed xmls")
