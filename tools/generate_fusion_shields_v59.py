"""Isolated seven-shield batch; other appearances and recipes are preserved."""
from pathlib import Path
import json,hashlib,shutil,argparse
import generate_weapons as g
from fusion_weapons_v57 import FUSIONS
from fusion_shields_v59 import NAMES
W=g.ROOT/'work/shields_v59'
def read(p):return json.loads(p.read_text(encoding='utf8'))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def generate():
 stage=W/'stage';original=g.ASSETS;mats=[m for m in g.materials() if m['id'] in FUSIONS]
 g.ASSETS=stage/'src/main/resources/assets/metallurgia';entries=[]
 for m in mats:
  print(m['id'],NAMES[m['id']],flush=True)
  _,_,_,entry=g.bake(g.Weapon(m,'shield').generate());entries.append(entry)
 g.ASSETS=original
 old=read(g.REPORT/'inventory.json');updates={(e['material'],e['weapon']):e for e in entries}
 merged=[updates.pop((e['material'],e['weapon']),e) for e in old];merged.extend(updates.values())
 g.dump(stage/'art/weapons/inventory.json',merged)
 g.dump(stage/'src/main/resources/assets/metallurgia/weapon_gallery_bounds.json',{e['material']+'/'+e['weapon']:e['bounds'] for e in merged})
 files={p.relative_to(stage).as_posix():sha(p) for p in stage.rglob('*') if p.is_file()}
 g.dump(W/'manifest.json',dict(revision='V59',entries=entries,files=files));print('COMPLETE',len(files),'files')
def install():
 data=read(W/'manifest.json')
 for name,digest in data['files'].items():
  src=W/'stage'/name;assert sha(src)==digest,name
  dest=g.ROOT/name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
 print('INSTALLED',len(data['files']),'files')
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--install',action='store_true');a=p.parse_args()
 install() if a.install else generate()
