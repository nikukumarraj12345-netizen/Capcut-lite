import argparse
import subprocess
from pathlib import Path

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--video",required=True)
    p.add_argument("--out",required=True)
    p.add_argument("--music",default="")
    p.add_argument("--volume",type=float,default=0.3)
    p.add_argument("--text",default="")
    a=p.parse_args()

    if not 0<=a.volume<=1:
        p.error("Volume 0 से 1 के बीच रखें")

    cmd=["ffmpeg","-nostdin","-y","-i",a.video]
    if a.music:
        cmd += ["-i",a.music]
        cmd += ["-filter_complex",
                f"[1:a]volume={a.volume}[music];[0:a][music]amix=inputs=2:duration=first[a]"]
        maps=["-map","0:v","-map","[a]"]
    else:
        maps=["-map","0:v","-map","0:a?"]

    if a.text:
        safe=a.text.replace("\\","\\\\").replace(":","\\:").replace("'","\\'").replace("%","\\%")
        maps += ["-vf",f"drawtext=text='{safe}':fontcolor=white:fontsize=48:box=1:boxcolor=black@0.5:x=(w-text_w)/2:y=h*0.8"]

    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    cmd += maps+["-c:v","libx264","-preset","ultrafast","-c:a","aac","-shortest",a.out]
    subprocess.run(cmd,check=True)
    print("MUSIC TEXT COMPLETE:",a.out)

if __name__=="__main__":
    main()
