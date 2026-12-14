"""Apply V61 poses to existing art, preserving every texture and weapon mesh."""
from pathlib import Path
from zipfile import ZipFile
import json,math,hashlib,shutil,argparse
from equipment_pose_v61 import shield_first_person,trident_throwing,trident_node
R=Path(__file__).resolve().parents[1];W=R/'work/equipment_v61';S=W/'stage'
IDS=('astral_crystal','animic_crystal','prismatic_crystal','ascendite','valorite','cataclysmite','infernite')
def read(p):return json.loads(p.read_text(encoding='utf8'))
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,separators=(',',':')),encoding='utf8')
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def generate():
 with ZipFile(W/'baseline-v60.jar') as z:
  for mid in IDS:
   name=f'assets/metallurgia/armor_adornments/armor_cape_{mid}.json';d=json.loads(z.read(name))
   for c in d['cubes']:
    x,y,old=c['origin'];delta=0
    if c['name'].startswith('cape60_woven_drape') or c['name'].startswith('cape60_embroidered_'):
     new=4.10+max(0,y-3)*.10+.18*math.cos(x*math.pi/3.8)*min(1,max(0,(y-3)/8))
     if c['material']!='cloth':new+=.52
     delta=new-old
    elif c['name'].startswith('cape60_fixed_'):delta=-.45
    for key in ('from','to','origin'):c[key][2]=round(c[key][2]+delta,7)
   d['visual_revision']='fusion-fitted-mantles-v61';d['shared_render_pass_anchor']=True;d['pinned_upper_band']=3
   write(S/'src/main/resources'/name,d)
  shields=tridents=0
  for name in z.namelist():
   if not name.startswith('assets/metallurgia/models/item/weapons/') or not name.endswith('.json'):continue
   leaf=Path(name).stem
   if leaf in ('shield','shield_blocking'):
    d=json.loads(z.read(name));shield_first_person(d,leaf=='shield_blocking');write(S/'src/main/resources'/name,d);shields+=1
   if leaf=='trident':
    mid=Path(name).parent.name;d=json.loads(z.read(name));write(S/'src/main/resources'/name.replace('trident.json','trident_throwing.json'),trident_throwing(d,mid));tridents+=1
  name='assets/metallurgia/items/forged_trident.json';d=json.loads(z.read(name));selectors=0
  def walk(node):
   nonlocal selectors
   if not isinstance(node,dict):return
   if node.get('type')=='minecraft:select' and node.get('component')=='metallurgia:cast_metal':
    for case in node['cases']:case['model']=trident_node(case['model'],case['when'])
    node['fallback']=trident_node(node['fallback'],'iron');selectors+=1;return
   for value in node.values():
    if isinstance(value,dict):walk(value)
    elif isinstance(value,list):
     for child in value:walk(child)
  walk(d);assert selectors==1
  write(S/'src/generated/resources'/name,d)
 write(W/'manifest.json',{p.relative_to(S).as_posix():sha(p) for p in S.rglob('*') if p.is_file()})
 write(W/'generation-report.json',dict(capes=7,shield_models=shields,trident_throwing_models=tridents,textures_changed=0));print('Generated',shields,'shield poses,',tridents,'trident poses, 7 cape fits')
def install():
 for name,digest in read(W/'manifest.json').items():
  source=S/name;assert sha(source)==digest
  dest=R/name
  if dest.exists():
   backup=W/'before'/name;backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(dest,backup)
  dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,dest)
 print('INSTALLED')
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--install',action='store_true');a=p.parse_args();install() if a.install else generate()
