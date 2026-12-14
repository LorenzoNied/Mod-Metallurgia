"""Validate real native relief meshes, UV density, preserved art and clearances."""
from pathlib import Path
import json,hashlib,math,itertools
import numpy as np
from PIL import Image
import horse_relief_v49 as h

R=h.R;W=h.W;A=h.A
def read(p):return json.loads(p.read_text(encoding='utf8'))
data=read(A/'metallurgia/horse_armor_relief_v49.json');profiles=data['profiles']
native=read(W/'native-validation.json');assert native['status']=='PASS'
assert data['atlas_size']==128 and data['base_atlas_size']==64 and len(profiles)==69
def bounds(cube):
 a=np.array(cube['from']);b=np.array(cube['to']);points=np.array(list(itertools.product(*zip(a,b))))
 if 'rotation' in cube:
  x,y,z=map(math.radians,cube['rotation']);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
  rot=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
  o=np.array(cube['origin']);points=(points-o)@rot.T+o
 return points.min(axis=0),points.max(axis=0)
def intersects(box,a,b):
 lo,hi=box;return bool(np.all(hi>np.array(a)+1e-5) and np.all(lo<np.array(b)-1e-5))
faces=0;density_error=0;volumes=0
for key,profile in profiles.items():
 ns,mid=key.split(':');cubes=profile['cubes'];assert cubes
 for c in cubes:
  assert c['parent'] in ('body','head_parts/head','head_parts/upper_mouth','right_front_leg','left_front_leg','right_hind_leg','left_hind_leg')
  size=np.array(c['to'])-np.array(c['from']);assert np.all(size>.06);volumes+=1
  bb=bounds(c)
  if c['parent']=='body':
   assert not intersects(bb,[-4,-20,-12],[4,-7.6,2]),(key,c['name'],'saddle area occupied')
  if c['parent']=='head_parts/head':
   for s in (-1,1):
    x,X=(2.8,3.65) if s>0 else (-3.65,-2.8)
    assert not intersects(bb,[x,-9.8,-1.8],[X,-7.8,.8]),(key,c['name'],'eye window occupied')
    x,X=(.5,2.65) if s>0 else (-2.65,-.5)
    assert not intersects(bb,[x,-13.1,3.9],[X,-9.9,5.1]),(key,c['name'],'ear occupied')
  if 'leg' in c['parent']:assert bb[1][1]<7.3,(key,'hoof area occupied')
 model=read(W/'models'/f'{ns}_{mid}.json')
 additions=[f for f in model['mesh_faces'] if 'relief49_' in f['part']]
 assert len(additions)==6*len(cubes)
 for f in additions:
  index=int(f['part'].rsplit('_',1)[-1]);c=cubes[index];u,v=h.TILES[c['role']]
  uv=np.array(f['uv'])*8
  assert np.all(uv[:,0]>=u) and np.all(uv[:,0]<=u+h.SIZE) and np.all(uv[:,1]>=v) and np.all(uv[:,1]<=v+h.SIZE),(key,'UV escaped material swatch')
  world=np.array(f['vertices'])
  for i in range(4):
   j=(i+1)%4;error=abs(np.linalg.norm(uv[j]-uv[i])-np.linalg.norm(world[j]-world[i])/1.1)
   assert error<.002,(key,'physical texel density',error);density_error=max(density_error,float(error))
  a,b,c0=world[:3];assert np.linalg.norm(np.cross(b-a,c0-a))>1e-8;faces+=1
 # Original alpha/art is untouched, including leather's two separate dye layers.
 rel=f'src/main/resources/assets/{ns}/textures/entity/equipment/horse_body/'+(mid if ns=='minecraft' else 'horse_v48/'+mid)
 for suffix in ('','_n','_s'):
  p=R/(rel+suffix+'.png');before=W/'before'/(rel+suffix+'.png');im=Image.open(p).convert('RGBA');old=Image.open(before).convert('RGBA')
  assert im.size==(128,128) and im.crop((0,0,64,64)).tobytes()==old.tobytes(),(key,'V48 artwork changed')
 if key=='minecraft:leather':
  base=Image.open(R/(rel+'.png')).convert('RGBA');overlay=Image.open((R/(rel+'.png')).with_name('leather_overlay.png')).convert('RGBA')
  arr=np.array(base);mask=arr[:,:,3]>0
  assert np.all(arr[:,:,:3][mask,0]==arr[:,:,:3][mask,1]) and np.all(arr[:,:,:3][mask,1]==arr[:,:,:3][mask,2])
  for role,(u,v) in h.TILES.items():
   b=base.crop((u,v,u+h.SIZE,v+h.SIZE)).getchannel('A').getbbox();o=overlay.crop((u,v,u+h.SIZE,v+h.SIZE)).getchannel('A').getbbox()
   assert (not b and o) if role in ('trim','ivory','gem','rune') else (b and not o),(role,'dyeable/fixed color swatches mixed')
for old in (W/'before/src/main/resources/assets').rglob('*.png'):
 p=R/old.relative_to(W/'before');im=Image.open(p).convert('RGBA');base=Image.open(old).convert('RGBA')
 assert im.size==(128,128) and im.crop((0,0,64,64)).tobytes()==base.tobytes(),p
keep=read(W/'preserved.json')
for rel,digest in keep.items():assert hashlib.sha256((R/rel).read_bytes()).hexdigest()==digest,rel
report=dict(status='PASS',revision=49,profiles=69,additional_cuboids=volumes,additional_native_faces=faces,
 native_validation=native,original_v48_pixels_and_pbr_preserved=True,base_texture_size=64,atlas_size=128,
 physical_texel_density_preserved=True,max_texel_density_error=density_error,leather_dye_layers_preserved=True,
 eye_ear_hoof_and_upper_saddle_clearances=True,preserved_other_assets=len(keep),game_launched=False)
(W/'resource-validation.json').write_text(json.dumps(report,indent=2),encoding='utf8');print(json.dumps(report,indent=2))
