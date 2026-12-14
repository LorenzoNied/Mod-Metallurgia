"""Validate the seven cape resources and protection of unrelated project assets."""
from pathlib import Path
from collections import deque
import json,hashlib,math,argparse
from zipfile import ZipFile
import numpy as np
from PIL import Image
from fusion_capes_v60 import PROFILES,R,A,W,read,write,sha

def validate(installed=False):
 root=R if installed else W/'stage';manifest=read(W/'manifest.json');shapes=set();reports=[]
 for name,digest in manifest.items():assert sha(root/name)==digest,name
 for mid,p in PROFILES.items():
  d=read(root/A/f'armor_adornments/armor_cape_{mid}.json');assert d['source_metal']==mid and d['cosmetic_category']=='cape'
  assert d['dye_materials']==['cloth'] and d['default_dye_color']==int(p[1][1:],16)
  assert d['animation']==dict(frames=16,ticks_per_frame=6)
  assert len({c['name'] for c in d['cubes']})==len(d['cubes'])
  width,height=d['texture_size'];gw,gh=d['emissive_texture_size'];cloth=[];light=0
  for c in d['cubes']:
   assert c['part']=='body' and c['slot']=='chest' and c['uv_density']==1 and not c['uv_floor']
   assert all(math.isfinite(v) for key in ('from','to','origin','rotation') for v in c[key])
   assert all(b>a for a,b in zip(c['from'],c['to']))
   assert all(0<=u<width and 0<=v<height for u,v in c['uv_faces'])
   if c['material']=='cloth':cloth.append((round(c['origin'][0]-.5),round(c['origin'][1]-.5)))
   if c['material']=='accent':
    light+=1;assert 'emissive_uv' in c and all(0<=u<gw and 0<=v<gh for u,v in c['emissive_uv_faces'])
  cells=set(cloth);queue=deque([next(iter(cells))]);seen=set(queue)
  while queue:
   x,y=queue.popleft()
   for n in ((x+1,y),(x-1,y),(x,y+1),(x,y-1)):
    if n in cells and n not in seen:seen.add(n);queue.append(n)
  assert seen==cells,'disconnected cloth '+mid
  signature=tuple(sorted(cells));assert signature not in shapes,'repeated cape silhouette';shapes.add(signature)
  assert max(y for x,y in cells)>=21 and light>=5
  folder=root/A/f'textures/entity/cosmetics/armor_cape_{mid}'
  for f in ('base.png','base_s.png','base_n.png'):
   with Image.open(folder/f) as im:assert im.mode=='RGBA' and im.size==(width,height)
  base=np.array(Image.open(folder/'base.png'));spec=np.array(Image.open(folder/'base_s.png'))
  assert np.any((spec[:,:,0]<40)&(base[:,:,3]>0)) and np.any(spec[:,:,1]>=230)
  hashes=[]
  for frame in range(16):
   with Image.open(folder/f'{frame}.png') as im:
    assert im.size==(gw,gh) and im.getbbox();hashes.append(hashlib.sha256(im.tobytes()).hexdigest())
   with Image.open(folder/f'{frame}_s.png') as im:assert im.size==(gw,gh)
  assert len(set(hashes))==16,'animation is not moving'
  name='accessory_armor_cape_'+mid;generated=root/'src/generated/resources'
  recipe=read(generated/f'data/metallurgia/recipe/{name}.json');assert recipe['result']['id']=='metallurgia:'+name
  assert recipe['key']['M']=='metallurgia:'+mid+'_ingot'
  assert recipe['key']['K']['components']['metallurgia:mold_shape']=='metallurgia:clasp'
  assert read(generated/f'assets/metallurgia/items/{name}.json')['model']['tints'][0]['default']==d['default_dye_color']
  for suffix in ('','_hardware'):
   with Image.open(root/A/f'textures/item/{name}{suffix}.png') as im:assert im.size==(32,32) and im.getbbox()
  reports.append(dict(material=mid,title=p[0],cubes=len(d['cubes']),cloth_cells=len(cells),luminous_cells=light,animated_frames=16))
 protected=read(W/'preserved.json');owned=set(manifest)
 for name,digest in protected.items():
  if name not in owned:assert sha(R/name)==digest,'unrelated project file changed: '+name
 with ZipFile(W/'baseline-v59.jar') as z:
  for lang in ('pt_br','en_us'):
   old=json.loads(z.read(f'assets/metallurgia/lang/{lang}.json'));new=read(root/'src/generated/resources/assets/metallurgia/lang'/f'{lang}.json')
   assert all(new.get(k)==v for k,v in old.items()),'existing language keys changed'
  old=json.loads(z.read('data/minecraft/tags/item/cauldron_can_remove_dye.json'));new=read(root/'src/generated/resources/data/minecraft/tags/item/cauldron_can_remove_dye.json')
  assert all(v in new['values'] for v in old['values'])
 result=dict(status='PASS',revision=60,capes=7,unique_silhouettes=7,files=len(manifest),animated_frames_per_cape=16,
  connected_cloth=True,native_cosmetic_rig=True,protected_files=len(protected)-len(owned&set(protected)),other_equipment_preserved=True,
  game_launched=False,sets=reports)
 write(W/('validation-installed.json' if installed else 'validation-stage.json'),result);print(json.dumps(result,indent=2,ensure_ascii=False))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--installed',action='store_true');a=p.parse_args();validate(a.installed)
