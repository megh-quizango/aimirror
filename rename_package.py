import os
import shutil

old_pkg_path = os.path.join('com', 'quizangomedia', 'casttotv')
new_pkg_path = os.path.join('com', 'screenmirror', 'remotetv', 'smartremotecontrol')
old_pkg = "com.quizangomedia.casttotv"
new_pkg = "com.screenmirror.remotetv.smartremotecontrol"

base_dirs = [
    os.path.join('app', 'src', 'main', 'java'),
    os.path.join('app', 'src', 'androidTest', 'java'),
    os.path.join('app', 'src', 'test', 'java')
]

# 1. Search and replace in all files in the project
for root, dirs, files in os.walk('.'):
    # Exclude common generated/tool directories
    if any(exclude in root for exclude in ['\\build', '\\.git', '\\temp', '\\.gradle', '\\.idea', '/build', '/.git', '/temp', '/.gradle', '/.idea']):
        continue
    for file in files:
        if file.endswith(('.kt', '.java', '.xml', '.pro')):
            filepath = os.path.join(root, file)
            try:
                with open(filepath, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                if old_pkg in content:
                    new_content = content.replace(old_pkg, new_pkg)
                    with open(filepath, 'w', encoding='utf-8') as f:
                        f.write(new_content)
                    print(f"Updated {filepath}")
            except Exception as e:
                print(f"Failed to read/write {filepath}: {e}")

# 2. Move directories
for base in base_dirs:
    if os.path.exists(base):
        old_dir = os.path.join(base, 'com', 'quizangomedia', 'casttotv')
        new_dir = os.path.join(base, 'com', 'screenmirror', 'remotetv', 'smartremotecontrol')
        
        if os.path.exists(old_dir):
            os.makedirs(new_dir, exist_ok=True)
            # move all contents of old_dir to new_dir
            for item in os.listdir(old_dir):
                shutil.move(os.path.join(old_dir, item), os.path.join(new_dir, item))
            print(f"Moved files from {old_dir} to {new_dir}")
            
            # remove old empty directories if possible
            try:
                os.rmdir(old_dir)
                os.rmdir(os.path.join(base, 'com', 'quizangomedia'))
            except Exception as e:
                print(f"Could not remove old directory: {e}")
