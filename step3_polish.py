import argparse
import subprocess
from pathlib import Path

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--clip1",required=True)
    p.add_argument("--clip2",required=True)
    p.add_argument("--out",required=True)
    p.add_argument("--duration",type=float,default=0.6)
    p.add_argument("--contrast",type=float,default=1.1)
    a=p.parse_args()

    if not 0.1<=a.duration<=3:
        p.error("Transition duration 0.1 से 3 सेकंड रखें")

    cmd=["ffmpeg","-nostdin","-y","-i",a.clip1,"-i",a.clip2,
         "-filter_complex",
         f"[0:v]scale=1080:1920,setsar=1,eq=contrast={a.contrast}[v0];"
         f"[1:v]scale=1080:1920,setsar=1,eq=contrast={a.contrast}[v1];"
         f"[v0][v1]xfade=transition=fade:duration={a.duration}:offset=1[v];"
         f"[0:a][1:a]acrossfade=d={a.duration}[a]",
         "-map","[v]","-map","[a]",
         "-c:v","libx264","-preset","ultrafast",
         "-c:a","aac","-pix_fmt","yuv420p","-shortest",a.out]

    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    subprocess.run(cmd,check=True)
    print("TRANSITION COMPLETE:",a.out)

if __name__=="__main__":
    main()
