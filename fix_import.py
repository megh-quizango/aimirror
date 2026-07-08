import os

filepath = "c:/Users/megh/AndroidStudioProjects/CastToTV/app/src/main/java/com/quizangomedia/casttotv/service/ScreenRecorderService.kt"
with open(filepath, "r", encoding="utf-8") as f:
    content = f.read()

if "import com.quizangomedia.casttotv.R" not in content:
    content = content.replace("import android.app.Service", "import com.quizangomedia.casttotv.R\nimport android.app.Service")

with open(filepath, "w", encoding="utf-8") as f:
    f.write(content)

print("Added R import to ScreenRecorderService")
