import argparse
import subprocess
from pathlib import Path

def run(cmd):
    subprocess.run(cmd, check=True)

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--input",required=True)
    p.add_argument("--out",required=True)
    p.add_argument("--start",type=float,default=0)
    p.add_argument("--duration",type=float,default=0)
    p.add_argument("--speed",type=float,default=1)
    p.add_argument("--ratio",default="9:16",choices=["9:16","16:9","1:1"])
    a=p.parse_args()

    sizes={"9:16":"1080:1920","16:9":"1920:1080","1:1":"1080:1080"}
    if not 0.5 <= a.speed <= 2:
        p.error("Speed 0.5 से 2.0 के बीच रखें")

    w,h=sizes[a.ratio].split(":")
    vf=f"scale={w}:{h}:force_original_aspect_ratio=decrease,pad={w}:{h}:(ow-iw)/2:(oh-ih)/2"

    cmd=["ffmpeg","-nostdin","-y","-ss",str(a.start),"-i",a.input]
    if a.duration>0:
        cmd += ["-t",str(a.duration)]
    vf += f",setpts={1/a.speed}*PTS"
    cmd += ["-vf",vf,"-af",f"atempo={a.speed}",
            "-c:v","libx264","-preset","ultrafast",
            "-crf","23","-c:a","aac","-b:a","128k",a.out]
    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    run(cmd)
    print("VIDEO CUT COMPLETE:",a.out)

if __name__=="__main__":
    main()
