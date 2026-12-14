"""Scoped model, animation, hand-clearance and preservation audit for seven shields."""
from pathlib import Path
import argparse,collections,json,hashlib,math
import numpy as np
from PIL import Image
import generate_weapons as g
from fusion_weapons_v57 import FUSIONS
from fusion_shields_v59 import NAMES
W=g.ROOT/'work/shields_v59'
def read(p):return json.loads(p.read_text(encoding='utf8'))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def shape(model):return hashlib.sha256(json.dumps([f['vertices'] for f in model['mesh_faces']]).encode()).hexdigest()
def validate(root):
 A=root/'src/main/resources/assets/metallurgia';B=W/'before/src/main/resources/assets/metallurgia'
 mats={m['id']:m for m in g.materials()};entries=read(W/'manifest.json')['entries'];signatures=set()
 faces=models=animations=hand_checks=0;records=[]
 for mid in FUSIONS:
  base=read(A/f'models/item/weapons/{mid}/shield.json');old=read(B/f'models/item/weapons/{mid}/shield.json')
  assert shape(base)!=shape(old);sig=shape(base);assert sig not in signatures;signatures.add(sig)
  assert base['metallurgia:shield_title']==NAMES[mid]
  w=g.Weapon(mats[mid],'shield').generate()
  assert w.fusion_shield_v59 and not w.boxes
  body=[p for p in w.meshes if p['name']=='f59_continuous_armored_body'];assert len(body)==1
  cells=set(map(tuple,body[0]['voxel_cells']));assert len(cells)>500
  left=set(cells);todo=[left.pop()]
  while todo:
   x,y=todo.pop()
   for p in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
    if p in left:left.remove(p);todo.append(p)
  assert not left,(mid,'disconnected protective body')
  grip=next(p for p in w.meshes if p['name']=='e37_grip')
  assert all(grip['from'][i]<=v<=grip['to'][i] for i,v in enumerate((8,8,6)))
  assert grip['to'][0]-grip['from'][0]<=1.6
  # All decoration sits beyond the player's hand; only its hardware reaches the grip.
  assert all(p['from'][2]>=8.85 for p in w.meshes if not p['name'].startswith('e37_'))
  assert any(p['to'][2]>15 for p in w.meshes),(mid,'flat heraldry')
  entry=next(e for e in entries if e['material']==mid)
  oldinv=next(e for e in read(W/'before/art/weapons/inventory.json') if e['material']==mid and e['weapon']=='shield')
  assert entry['length_units']>oldinv['length_units']*1.15,(mid,'not meaningfully larger')
  floor=base['display']['ground'];assert abs(floor['translation'][1]+.3*(entry['bounds'][0][1]-8)-1)<1e-4
  for state in ('shield','shield_blocking'):
   model=read(A/f'models/item/weapons/{mid}/{state}.json');before=read(B/f'models/item/weapons/{mid}/{state}.json')
   assert not model['elements'];assert model['metallurgia:visual_revision']=='fusion-colossal-shields-v59'
   assert model['metallurgia:grip_anchor']==[8,8,6]
   for context in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
    assert model['display'][context]==before['display'][context],(mid,state,'approved hand transform changed');hand_checks+=1
   fs=model['mesh_faces'];v=np.array([f['vertices'][:3] for f in fs]);uv=np.array([p for f in fs for p in f['uv']])
   assert np.isfinite(v).all() and np.all((uv>=0)&(uv<=16.00001))
   assert np.all(np.linalg.norm(np.cross(v[:,1]-v[:,0],v[:,2]-v[:,0]),axis=1)>1e-7)
   assert any(f.get('light_emission')==15 for f in fs)
   assert any(f.get('texture')=='glass' for f in fs) if mid.endswith('_crystal') else True
   faces+=len(fs);models+=1
  for phase in range(4) if mid.endswith('_crystal') else ():
   model=read(A/f'models/item/weapons/{mid}/shield_phase{phase}.json')
   assert model=={'parent':f'metallurgia:item/weapons/{mid}/shield'};models+=1
  texture=A/f'textures/item/weapons/{mid}/shield.png'
  with Image.open(texture) as im:
   size=im.width;assert im.height==size*8
   assert len({hashlib.sha256(im.crop((0,i*size,size,(i+1)*size)).tobytes()).hexdigest() for i in range(8)})==8
   assert im.mode=='RGBA';animations+=1
   for suffix in ('','_n','_s'):
    p=texture.with_name('shield'+suffix+'.png');meta=read(p.with_suffix('.png.mcmeta'))['animation']
    assert meta['width']==meta['height']==size and not meta['interpolate']
    with Image.open(p) as effect:assert effect.size==im.size and effect.mode=='RGBA'
   with Image.open(texture.with_name('shield_s.png')) as spec:
    assert spec.getchannel('A').getextrema()[1]>150 and spec.getchannel('R').getextrema()[1]>=220
   # One physical texel per unit on all orthogonal planar surfaces; UVs were packed from actual dimensions.
   for f in base['mesh_faces']:
    if len(f['vertices'])<4:continue
    a,b=f['vertices'][:2];u,v=f['uv'][:2]
    if sum(abs(x-y)>1e-6 for x,y in zip(a,b))==1:
     physical=math.dist(a,b);pixels=math.dist(u,v)*size/16
     assert abs(physical-pixels)<.001,(mid,'UV density changed',physical,pixels)
  records.append(dict(material=mid,title=NAMES[mid],bounds=entry['bounds'],height=entry['length_units'],faces=len(base['mesh_faces']),atlas=size,animated_frames=8))
 # The item selector, recipes, armor and all other weapon families are protected.
 changed=[n for n,d in read(W/'preserved.json').items() if sha(g.ROOT/n)!=d]
 assert not changed,('unrelated changes',changed[:15])
 inventory=read(root/'art/weapons/inventory.json');before=read(W/'before/art/weapons/inventory.json')
 keep=lambda es:[e for e in es if not(e['material'] in FUSIONS and e['weapon']=='shield')]
 assert keep(inventory)==keep(before)
 result=dict(status='PASS',revision=59,shields=7,unique_constructions=7,models=models,mesh_faces=faces,
  animated_textures=animations,hand_transform_checks=hand_checks,body_connected=True,forearm_clearance=True,
  physical_texel_density=1,protected_files=len(read(W/'preserved.json')),other_appearances_preserved=True,
  game_launched=False,shields_info=records)
 g.dump(W/('validation-installed.json' if root==g.ROOT else 'validation-stage.json'),result);print(json.dumps(result,indent=2,ensure_ascii=False))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--installed',action='store_true');a=p.parse_args();validate(g.ROOT if a.installed else W/'stage')
