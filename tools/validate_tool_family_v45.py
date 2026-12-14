"""Family-level geometry, texture, UV and vanilla-palm checks of actual tool assets."""
from pathlib import Path
import argparse,json,hashlib,math
import numpy as np
from PIL import Image
import generate_weapons as g
from tool_fantasy_v45 import KINDS,NATIVE,GRIP,magical
from crossbow_grip_v41 import actual
p=argparse.ArgumentParser();p.add_argument('family',choices=KINDS);p.add_argument('--workdir',default='work/tools_v45');a=p.parse_args();kind=a.family;W=g.ROOT/a.workdir
def read(p):return json.loads(p.read_text(encoding='utf8'))
root=read(g.GEN/f'items/forged_{kind}.json')['model'];cases={c['when']:c['model'] for c in root['cases']}
assert set(cases)=={m['id'] for m in g.materials()};signatures=set();palms=0;maxerror=0;faces=0;animated=0;glass=0
for mat in g.materials():
 mid=mat['id'];model=read(g.ASSETS/f'models/item/weapons/{mid}/{kind}.json');weapon=g.Weapon(mat,kind).generate()
 assert model['fabric:type']=='metallurgia:weapon_mesh' and not model['elements'] and model['metallurgia:grip_anchor']==GRIP
 sig=hashlib.sha256(json.dumps([f['vertices'] for f in model['mesh_faces']]).encode()).hexdigest();assert sig not in signatures;signatures.add(sig);faces+=len(model['mesh_faces'])
 if hasattr(weapon,'tool_cells'):
  cells=weapon.tool_cells;seen={min(cells)};stack=list(seen)
  while stack:
   x,y=stack.pop()
   for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
    if n in cells and n not in seen:seen.add(n);stack.append(n)
  assert seen==cells,(kind,mid,'head disconnected')
 for context,native in NATIVE['mace' if kind=='smith_hammer' else 'handheld'].items():
  left=context.endswith('lefthand');r,t=actual(model['display'][context],left);nr,nt=actual(native,left)
  err=float(np.max(abs(t+r@(np.array(GRIP)-8)-(nt+nr@(np.array([3.5,3.5,8])-8)))));assert err<1e-5,(mid,context,err);maxerror=max(maxerror,err);palms+=1
 for f in model['mesh_faces']:
  assert all(math.isfinite(q) for v in f['vertices']+f['uv'] for q in v)
  assert all(0<=q<=16.000001 for uv in f['uv'] for q in uv)
  aa,bb,cc=np.array(f['vertices'][:3]);assert np.linalg.norm(np.cross(bb-aa,cc-aa))>1e-7
  if f.get('texture')=='glass':glass+=1;assert mat['gem']
 tex=g.ASSETS/f'textures/item/weapons/{mid}/{kind}.png';im=Image.open(tex).convert('RGBA');n=im.height//im.width;assert n==(8 if magical(mat) else 1)
 if n>1:animated+=1
 for suffix in ('','_n','_s'):
  path=tex.with_name(kind+suffix+'.png');assert Image.open(path).size==im.size
 if mat['gem']:assert 228 in np.asarray(im)[:,:,3]
manifest=read(W/(kind+'-textures/manifest.json'));assert manifest['status']=='complete' and manifest['generated_states']>0
for f in manifest['files']:assert hashlib.sha256((g.ROOT/'src/main/resources'/f['path']).read_bytes()).hexdigest()==f['sha256']
result=dict(status='PASS',family=kind,materials=56,unique_models=len(signatures),native_hand_checks=palms,max_hand_error=maxerror,base_mesh_faces=faces,animated_materials=animated,transparent_faces=glass,texture_plugin='PASS')
(W/(kind+'-validation.json')).write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
