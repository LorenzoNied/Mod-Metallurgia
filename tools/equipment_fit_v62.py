"""V62 changes only first-person poses and the visual shield recognition hook."""
from pathlib import Path
from zipfile import ZipFile
import json,hashlib,shutil,argparse
from equipment_pose_v62 import shield_first_person,lance_first_person
R=Path(__file__).resolve().parents[1];W=R/'work/equipment_v62';S=W/'stage'
def read(p):return json.loads(p.read_text(encoding='utf8'))
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,separators=(',',':')),encoding='utf8')
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def generate():
 shield=lance=0
 with ZipFile(W/'baseline-v61.jar') as z:
  for name in z.namelist():
   if not name.startswith('assets/metallurgia/models/item/weapons/') or not name.endswith('.json'):continue
   leaf=Path(name).stem
   if leaf.startswith(('shield','lance')):
    d=json.loads(z.read(name))
    if 'display' not in d:continue
    if leaf.startswith('shield'):
     shield_first_person(d,leaf=='shield_blocking');shield+=1
    else:lance_first_person(d);lance+=1
    write(S/'src/main/resources'/name,d)
  config=json.loads(z.read('metallurgia.mixins.json'));entry='client.FirstPersonShieldMixin'
  if entry not in config['client']:config['client'].append(entry)
  write(S/'src/main/resources/metallurgia.mixins.json',config)
 write(W/'manifest.json',{p.relative_to(S).as_posix():sha(p) for p in S.rglob('*') if p.is_file()})
 write(W/'generation-report.json',dict(shield_models=shield,lance_models=lance,capes_runtime_fit=7,textures_changed=0));print('Generated',shield,'shield and',lance,'lance poses')
def install():
 for name,digest in read(W/'manifest.json').items():
  source=S/name;assert sha(source)==digest;dest=R/name
  if dest.exists():
   backup=W/'before'/name
   if not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(dest,backup)
  dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,dest)
 print('INSTALLED')
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--install',action='store_true');a=p.parse_args();install() if a.install else generate()
