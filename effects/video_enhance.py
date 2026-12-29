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
    vf=f"hqdn3d=1.2:1.2:3:3,eq=contrast={1+s*.12}:saturation={1+s*.08},unsharp=5:5:{.15+s*.55}:5:5:0"
    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    subprocess.run(["ffmpeg","-nostdin","-y","-i",a.input,"-vf",vf,
                    "-c:v","libx264","-preset","ultrafast","-crf","19",
                    "-c:a","copy","-movflags","+faststart",a.out],check=True)
    print("ENHANCEMENT COMPLETE:",a.out)

if __name__=="__main__":
    main()
