import argparse
import subprocess
from pathlib import Path

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--input",required=True)
    p.add_argument("--out",required=True)
    p.add_argument("--strength",type=float,default=0.5)
    a=p.parse_args()

    if not 0<=a.strength<=1:
        p.error("Strength 0 से 1 रखें")

    s=a.strength
    vf=f"eq=contrast={1+s*.25}:saturation={1+s*.2}:brightness={s*.02},unsharp=5:5:{s*.6}:5:5:0,vignette=PI/5"
    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    subprocess.run(["ffmpeg","-nostdin","-y","-i",a.input,"-vf",vf,
                    "-c:v","libx264","-preset","ultrafast","-crf","20",
                    "-c:a","copy","-movflags","+faststart",a.out],check=True)
    print("DSLR LOOK COMPLETE:",a.out)

if __name__=="__main__":
    main()
