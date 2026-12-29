import argparse
import subprocess
import tempfile
from pathlib import Path

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--inputs",nargs="+",required=True)
    p.add_argument("--out",required=True)
    a=p.parse_args()

    with tempfile.NamedTemporaryFile("w",suffix=".txt",delete=False) as f:
        listing=f.name
        for item in a.inputs:
            path=Path(item).resolve()
            if not path.is_file():
                p.error(f"File नहीं मिली: {path}")
            f.write("file '"+str(path).replace("'","'\\''")+"'\n")

    Path(a.out).parent.mkdir(parents=True,exist_ok=True)
    try:
        subprocess.run(["ffmpeg","-nostdin","-y","-f","concat","-safe","0",
                        "-i",listing,"-c:v","libx264","-preset","ultrafast",
                        "-c:a","aac",a.out],check=True)
    finally:
        Path(listing).unlink(missing_ok=True)
    print("MERGE COMPLETE:",a.out)

if __name__=="__main__":
    main()
