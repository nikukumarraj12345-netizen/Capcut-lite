import json
from pathlib import Path
from datetime import datetime

ROOT=Path(__file__).resolve().parent
PROJECTS=ROOT/"projects"
PROJECTS.mkdir(exist_ok=True)

def create(name):
    folder=PROJECTS/name
    folder.mkdir(parents=True,exist_ok=True)
    data={"name":name,"created":datetime.now().isoformat(),"clips":[]}
    (folder/"project.json").write_text(json.dumps(data,indent=2))
    print("PROJECT CREATED:",folder)

def show():
    for f in sorted(PROJECTS.iterdir()):
        if f.is_dir():
            print(f.name)

if __name__=="__main__":
    import argparse
    p=argparse.ArgumentParser()
    p.add_argument("action",choices=["create","list"])
    p.add_argument("--name",default="MyProject")
    a=p.parse_args()
    create(a.name) if a.action=="create" else show()
