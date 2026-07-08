import os
import glob

base_dir = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv"

for root, dirs, files in os.walk(base_dir):
    for file in files:
        if file.endswith(".kt") and "Activity" in file and file != "BaseActivity.kt":
            filepath = os.path.join(root, file)
            with open(filepath, "r", encoding="utf-8") as f:
                content = f.read()
            
            if "ComponentActivity()" in content:
                content = content.replace("ComponentActivity()", "BaseActivity()")
                with open(filepath, "w", encoding="utf-8") as f:
                    f.write(content)
print("Updated all activities to BaseActivity.")
