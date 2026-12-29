import argparse
import json
import subprocess

def main():
    p=argparse.ArgumentParser()
    p.add_argument("video")
    a=p.parse_args()
    result=subprocess.check_output([
        "ffprobe","-v","error","-show_format","-show_streams",
        "-of","json",a.video],text=True)
    data=json.loads(result)
    print(json.dumps(data,indent=2))

if __name__=="__main__":
    main()
