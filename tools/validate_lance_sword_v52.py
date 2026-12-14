"""Minimal transform-only sword edits and unchanged surrounding resources."""
from pathlib import Path
import json,hashlib,math
import numpy as np
from sword_grip_v52 import KINDS,LIFT
R=Path(__file__).resolve().parents[1];W=R/'work/lance_v52';models=0;materials=set();checks=0;max_error=0
def matrix(rot):
 x,y,z=map(math.radians,rot);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
 return np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
for before in (W/'before/src/main/resources/assets/metallurgia/models/item/weapons').rglob('*.json'):
 p=R/before.relative_to(W/'before');old=json.loads(before.read_text(encoding='utf8'));new=json.loads(p.read_text(encoding='utf8'))
 if 'display' not in old:assert old==new;continue
 od=old.pop('display');nd=new.pop('display');assert old==new,(p,'geometry/material/UV changed')
 for key,d in od.items():
  if not key.startswith('thirdperson_'):assert d==nd[key],(p,key,'other view changed');continue
  n=nd[key];assert d['rotation']==n['rotation'] and d['scale']==n['scale']
  r=list(d['rotation']);left=key.endswith('lefthand')
  if left:r[1]*=-1;r[2]*=-1
  delta=np.array(n['translation'])-d['translation']
  if left:delta[0]*=-1
  actual=np.linalg.solve(matrix(r),delta)/np.array(d['scale'])
  error=float(np.linalg.norm(actual-[0,LIFT,0]));assert error<.00002,(p,key,error)
  max_error=max(max_error,error);checks+=1
 materials.add((p.parent.name,p.stem.split('_phase')[0]));models+=1
assert models==320 and len(materials)==224
for file in ('preserved-assets.json','preserved-data.json'):
 saved=json.loads((W/file).read_text())
 assert all(hashlib.sha256((R/p).read_bytes()).hexdigest()==digest for p,digest in saved.items()),file
old=json.loads((W/'before/src/generated/resources/data/minecraft/tags/item/swords.json').read_text())
new=json.loads((R/'src/generated/resources/data/minecraft/tags/item/swords.json').read_text())
assert new['values']==[v for v in old['values'] if v!='metallurgia:forged_lance']
spears=json.loads((R/'src/generated/resources/data/minecraft/tags/item/spears.json').read_text())
assert spears=={'values':['metallurgia:forged_lance']}
native=json.loads((W/'native-validation.json').read_text());assert native['status']=='PASS'
result=dict(status='PASS',revision=52,sword_material_appearances=len(materials),sword_base_phase_models=models,
 sword_third_person_hands=checks,lift_model_units=LIFT,first_person_identical=True,
 sword_geometry_textures_uv_animations_unchanged=True,maximum_lift_error=max_error,
 preserved_assets=len(json.loads((W/'preserved-assets.json').read_text())),
 preserved_data_files=len(json.loads((W/'preserved-data.json').read_text())),
 native_validation=native,game_launched=False)
(W/'resource-validation.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps(result,indent=2))
