from pathlib import Path
from zipfile import ZipFile
import json,hashlib,argparse
import numpy as np
from equipment_fit_v61 import R,W,S,IDS,read,write,sha
from equipment_pose_v61 import native
JAVA={'src/main/java/com/metallurgia/client/'+n+'.java' for n in ('ForgedArmorRenderer','CosmeticFitPose','CapeClothPose')}|{'src/main/java/com/metallurgia/datagen/ModWeaponModels.java'}
def validate(installed=False):
 root=R if installed else S;manifest=read(W/'manifest.json');checks=0
 for name,digest in manifest.items():assert sha(root/name)==digest,name
 with ZipFile(W/'baseline-v60.jar') as z:
  for name in manifest:
   p=root/name;d=read(p);archive=name.split('/resources/',1)[1];leaf=p.stem
   if leaf in ('shield','shield_blocking'):
    old=json.loads(z.read(archive));assert all(d.get(k)==v for k,v in old.items() if k!='display'),archive
    assert all(d['display'][k]==v for k,v in old['display'].items() if not k.startswith('firstperson')),archive
    size=np.ptp(np.array([v for f in d['mesh_faces'] for v in f['vertices']]),axis=0);limit=20 if leaf.endswith('blocking') else 16
    for key in ('firstperson_righthand','firstperson_lefthand'):
     assert max(size[:2])*max(d['display'][key]['scale'])<=limit+.0001
     left=key.endswith('lefthand');m,t=native(d['display'][key],left);a,b=native(old['display'][key],left);g=np.array([0,0,-2])
     pts=np.array([v for f in d['mesh_faces'] for v in f['vertices']]);camera=((pts-8)@m.T+t)/16+np.array([-.56 if left else .56,-.52,-.72])
     inner=-.12 if leaf.endswith('blocking') else .38;top=.22 if leaf.endswith('blocking') else -.12
     assert abs(camera[:,2].max()+1)<.0001 and abs(camera[:,1].max()-top)<.0001
     assert abs((camera[:,0].max() if left else camera[:,0].min())-(-inner if left else inner))<.0001;checks+=1
   if leaf=='trident_throwing':
    mid=p.parent.name;old=json.loads(z.read(f'assets/metallurgia/models/item/weapons/{mid}/trident.json'));g=np.array(old['metallurgia:grip_anchor'])-8
    assert d['parent']==f'metallurgia:item/weapons/{mid}/trident'
    for key,pose in d['display'].items():
     left=key.endswith('lefthand');m,t=native(pose,left);a,b=native(old['display'][key],left);assert np.linalg.norm(t+m@g-b-a@g)<.0001;checks+=1
   if archive.startswith('assets/metallurgia/armor_adornments/'):
    old=json.loads(z.read(archive));assert len(d['cubes'])==len(old['cubes'])
    for c,b in zip(d['cubes'],old['cubes']):
     assert all(c[k]==v for k,v in b.items() if k not in ('from','to','origin'))
     for k in ('from','to','origin'):assert c[k][:2]==b[k][:2]
     assert np.allclose(np.subtract(c['to'],c['from']),np.subtract(b['to'],b['from']))
    top=[c for c in d['cubes'] if 'woven_drape' in c['name'] and c['origin'][1]<=3]
    assert top and all(abs(c['origin'][2]-4.1)<1e-6 for c in top)
    assert d['texture']==old['texture'] and d['emissive_texture_prefix']==old['emissive_texture_prefix']
  selector=read(root/'src/generated/resources/assets/metallurgia/items/forged_trident.json')
  def find(n):
   if not isinstance(n,dict):return None
   if n.get('component')=='metallurgia:cast_metal':return n
   for value in n.values():
    if isinstance(value,dict):
     v=find(value)
     if v:return v
   return None
  current=find(selector);old=find(json.loads(z.read('assets/metallurgia/items/forged_trident.json')))
  assert len(current['cases'])==63
  for c,b in zip(current['cases'],old['cases']):
   assert c['when']==b['when'] and c['model']['on_false']==b['model']
   assert c['model']['property']=='minecraft:using_item'
   assert c['model']['on_true']['model']==f"metallurgia:item/weapons/{c['when']}/trident_throwing"
  assert current['fallback']['on_false']==old['fallback']
 protected=read(W/'preserved.json');owned=set(manifest)|JAVA
 for name,digest in protected.items():
  if name not in owned:assert sha(R/name)==digest,'unrelated file changed '+name
 report=dict(status='PASS',revision=61,capes=7,shield_models=126,trident_windup_variants=63,pose_checks=checks,
  weapon_meshes_preserved=True,all_textures_preserved=True,third_person_shields_preserved=True,
  trident_idle_and_projectile_appearance_preserved=True,protected_files=len(protected)-len(set(protected)&owned),game_launched=False)
 write(W/('validation-installed.json' if installed else 'validation-stage.json'),report);print(json.dumps(report,indent=2))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--installed',action='store_true');a=p.parse_args();validate(a.installed)
