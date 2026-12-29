from pathlib import Path
import subprocess
import sys

ROOT=Path(__file__).resolve().parent.parent

TOOLS=[
    ("Video information","video_info.py"),
    ("Video cut / speed / ratio","step1_core.py"),
    ("Music and text","step2_audio_text.py"),
    ("Transition","step3_polish.py"),
    ("DSLR style","effects/dslr_look.py"),
    ("Video enhancement","effects/video_enhance.py"),
    ("Merge videos","merge_videos.py"),
    ("Export video","export_video.py"),
    ("Project manager","project_manager.py"),
]

print("\n========== CAPCUT LITE OFFLINE ==========")
for i,(name,file) in enumerate(TOOLS,1):
    status="OK" if (ROOT/file).is_file() else "MISSING"
    print(f"{i}. {name} [{status}]")

print("\nयह मेन्यू उपलब्ध टूल दिखाता है।")
print("हर टूल चलाने के लिए Python कमांड इस्तेमाल करें।")
