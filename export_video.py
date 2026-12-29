import argparse
import subprocess
from pathlib import Path

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--input",required=True)
    p.add_argument("--out",required=True)
    p.add_argument("--quality",choices=["high","medium","low"],default="high")
    a=p.parse_args()

    crf={"high":"18","medium":"23","low":"28"}[a.quality]
    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    subprocess.run(["ffmpeg","-nostdin","-y","-i",a.input,
                    "-c:v","libx264","-preset","ultrafast",
                    "-crf",crf,"-c:a","aac","-b:a","192k",
                    "-movflags","+faststart",a.out],check=True)
    print("EXPORT COMPLETE:",a.out)

if __name__=="__main__":
    main()
