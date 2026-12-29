#!/bin/sh
set -u
cd "$(dirname "$0")"
echo "CAPCUT LITE PROJECT CHECK"
for f in step1_core.py step2_audio_text.py step3_polish.py effects/dslr_look.py effects/video_enhance.py effects/menu.py; do
  if [ -s "$f" ]; then echo "OK $f"; else echo "MISSING $f"; fi
done
for f in out/test1.mp4 out/test2.mp4 out/test3.mp4 out/dslr_test.mp4 out/enhance_test.mp4; do
  if [ -s "$f" ]; then echo "OUTPUT_OK $f"; else echo "OUTPUT_MISSING $f"; fi
done
