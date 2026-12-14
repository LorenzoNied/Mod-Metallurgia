"""Check the requested enlargement against the saved, approved V24 geometry."""
from pathlib import Path
import json,hashlib,math
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,ASSETS
from warhammer_v24 import DESIGNS

ROOT=Path(__file__).resolve().parents[1];WORK=ROOT/'work/warhammer_v50'
before=json.loads((WORK/'geometry-before.json').read_text(encoding='utf8'))
summary=[];density_error=0;controls=0;held=0
def parts(w):
 return [dict(name=p['name'],role=p['role'],vertices=[[[round(v[i]-w.shift[i],5) for i in range(3)] for v in f['vertices']] for f in p['surfaces']]) for p in w.meshes]
def bounds(p):
 v=np.array([v for f in p['vertices'] for v in f]);return v.max(0)-v.min(0)
def stable(parts):return [p for p in parts if not p['name'].startswith('h24_beak')]
for m in materials():
 mid=m['id'];w=Weapon(m,'warhammer').generate();now=parts(w);old=before[mid]
 assert stable(now)==stable(old),(mid,'unrelated part changed')
 p=ASSETS/f'models/item/weapons/{mid}/warhammer.json'
 model=json.loads(p.read_text(encoding='utf8'))
 previous=json.loads((WORK/'before'/p.relative_to(ROOT)).read_text(encoding='utf8'))
 assert model['metallurgia:grip_anchor']==previous['metallurgia:grip_anchor']
 for view in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
  assert model['display'][view]==previous['display'][view],(mid,view,'changed grip');held+=1
 if not DESIGNS[mid][5]:
  assert now==old,(mid,'changed twin-face geometry')
  for folder in ('models/item/weapons','textures/item/weapons'):
   for f in (WORK/'before/src/main/resources/assets/metallurgia'/folder/mid).glob('warhammer*'):
    assert f.read_bytes()==(ASSETS/folder/mid/f.name).read_bytes(),f
  controls+=1;continue
 a=bounds(next(p for p in old if p['name']=='h24_beak'))
 b=bounds(next(p for p in now if p['name']=='h24_beak'))
 assert b[0]>a[0]*1.15 and b[1]>=a[1] and b[2]>a[2]*1.5,(mid,a,b)
 assert b[1]>=DESIGNS[mid][2]*.48,(mid,'rear still undersized')
 texture=ASSETS/f'textures/item/weapons/{mid}/warhammer.png'
 with Image.open(texture) as im:
  size=im.width;shape=im.size
  for suffix in ('_n','_s'):
   with Image.open(texture.with_name('warhammer'+suffix+'.png')) as aux:assert aux.size==shape
  if im.height>size:
   for suffix in ('','_n','_s'):
    meta=json.loads(texture.with_name('warhammer'+suffix+'.png.mcmeta').read_text())['animation']
    assert meta['frametime']==4 and not meta['interpolate'] and meta['width']==meta['height']==size
 for face in model['mesh_faces']:
  v=face['vertices'];uv=face['uv'];assert all(0<=q<=16 for xy in uv for q in xy)
  for i in range(len(v)):
   j=(i+1)%len(v);error=abs(math.dist(v[i],v[j])-math.dist(uv[i],uv[j])*size/16)
   density_error=max(density_error,error);assert error<.001,(mid,'UV density',error)
 summary.append(dict(material=mid,old_rear_dimensions=a.tolist(),new_rear_dimensions=b.tolist(),volume_factor=float(np.prod(b)/np.prod(a))))
saved=json.loads((WORK/'preserved.json').read_text())
assert all(hashlib.sha256((ROOT/p).read_bytes()).hexdigest()==h for p,h in saved.items())
oldbounds=json.loads((WORK/'before/src/main/resources/assets/metallurgia/weapon_gallery_bounds.json').read_text())
newbounds=json.loads((ASSETS/'weapon_gallery_bounds.json').read_text())
assert {k:v for k,v in oldbounds.items() if not k.endswith('/warhammer')}=={k:v for k,v in newbounds.items() if not k.endswith('/warhammer')}
result=dict(status='PASS',revision=50,adjusted_rears=len(summary),unchanged_double_faced=controls,
 all_other_hammer_parts_identical=True,unchanged_hand_transforms=held,
 minimum_rear_enclosing_volume_increase=min(p['volume_factor'] for p in summary),
 maximum_texel_density_error=density_error,animation_timing_preserved=True,
 preserved_other_assets=len(saved),profiles=summary)
(WORK/'rear-validation.json').write_text(json.dumps(result,indent=2),encoding='utf8')
print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
