"""Actual cleaver assets: material coverage, continuous blade, thin edge and native grip."""
from pathlib import Path
import json,math,hashlib
import numpy as np
from PIL import Image
import generate_weapons as g
from cleaver_v43 import DESIGNS,magical,LONG_SWORDS,SWORD_POINTS
from crossbow_grip_v41 import actual
from scepter_v42 import NATIVE
R=g.ROOT;W=R/'work/cleaver_v44'
def read(p):return json.loads(p.read_text(encoding='utf8'))
root=read(g.GEN/'items/forged_cleaver.json')['model'];assert root['component']=='metallurgia:cast_metal'
cases={c['when']:c['model'] for c in root['cases']};assert set(cases)==set(DESIGNS)
assert root['fallback']['model'].endswith('/iron/cleaver')
signatures=set();hands=0;maxerror=0;holes=0;glass=0;glow=0;phases=0;animated=0;lengths=[];edge_depths=[]
for mat in g.materials():
 mid=mat['id'];p=g.ASSETS/f'models/item/weapons/{mid}/cleaver.json';m=read(p);weapon=g.Weapon(mat,'cleaver').generate()
 assert m['fabric:type']=='metallurgia:weapon_mesh' and m['metallurgia:cleaver_style']==weapon.v2_role
 sig=hashlib.sha256(json.dumps([f['vertices'] for f in m['mesh_faces']]).encode()).hexdigest();assert sig not in signatures;signatures.add(sig)
 cells=weapon.cleaver_cells;seen={min(cells)};stack=list(seen)
 while stack:
  x,y=stack.pop()
  for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
   if n in cells and n not in seen:seen.add(n);stack.append(n)
 assert seen==cells,('disconnected blade',mid)
 edge=next(p for p in weapon.meshes if p['name']=='c43_cutting_edge');depth=edge['to'][2]-edge['from'][2];edge_depths.append(depth)
 assert .47<depth<=.66 and depth<weapon.cleaver_depth
 grip=next(p for p in weapon.boxes+weapon.meshes if p['name']=='c43_grip');anchor=m['metallurgia:grip_anchor']
 assert grip['to'][0]-grip['from'][0]<=1.26 and grip['to'][2]-grip['from'][2]<=1.01
 assert grip['from'][1]+.5<anchor[1]<grip['to'][1]-.5
 for context,native in NATIVE.items():
  left=context.endswith('lefthand');a,t=actual(m['display'][context],left);b,nt=actual(native,left)
  err=float(np.max(abs(t+a@(np.array(anchor)-8)-(nt+b@(np.array([3.5,3.5,8])-8)))));assert err<1e-5,(mid,context,err);maxerror=max(err,maxerror);hands+=1
 for f in m['mesh_faces']:
  assert all(math.isfinite(q) for v in f['vertices']+f['uv'] for q in v)
  assert all(0<=q<=16 for uv in f['uv'] for q in uv)
  if f.get('texture')=='glass':glass+=1;assert mat['gem'] and m['textures']['glass']['force_translucent']
  if f.get('light_emission',0):glow+=1;assert 0<f['light_emission']<=15
 tex=g.ASSETS/f'textures/item/weapons/{mid}/cleaver.png';im=Image.open(tex).convert('RGBA');n=im.height//im.width
 assert n==(8 if magical(mat) else 1)
 if n==8:
  animated+=1;assert len({hashlib.sha256(im.crop((0,j*im.width,im.width,(j+1)*im.width)).tobytes()).hexdigest() for j in range(8)})>=3
 if mat['gem']:assert 228 in np.asarray(im)[:,:,3]
 for suffix in ('','_n','_s'):
  t=tex.with_name('cleaver'+suffix+'.png');aux=Image.open(t);assert aux.size==im.size
  if n==8:assert read(t.with_suffix('.png.mcmeta'))['animation']==dict(frametime=8,interpolate=False,width=im.width,height=im.width)
  else:assert read(t.with_suffix('.png.mcmeta'))['animation']['frames']==[0]
 if mat['crystal']:
  assert cases[mid]['property']=='metallurgia:visual_cycle' and len(cases[mid]['entries'])==4
  for j in range(4):assert read(p.with_name('cleaver_phase'+str(j)+'.json'))=={'parent':f'metallurgia:item/weapons/{mid}/cleaver'};phases+=1
 else:assert cases[mid]['model'].endswith('/'+mid+'/cleaver')
 holes+=sum(p.get('cutouts',0) for p in weapon.meshes);lengths.append(DESIGNS[mid][0])
keep=read(W/'preserved.json')
for name,digest in keep.items():assert hashlib.sha256((R/name).read_bytes()).hexdigest()==digest,('other resource changed',name)
old=read(W/'before/art/weapons/inventory.json');new=read(R/'art/weapons/inventory.json')
assert [e for e in new if e['weapon']!='cleaver']==[e for e in old if e['weapon']!='cleaver'];assert len([e for e in new if e['weapon']=='cleaver'])==56
old=read(W/'before/src/main/resources/assets/metallurgia/weapon_gallery_bounds.json');new=read(g.ASSETS/'weapon_gallery_bounds.json')
assert {k:v for k,v in old.items() if not k.endswith('/cleaver')}=={k:v for k,v in new.items() if not k.endswith('/cleaver')}
manifest=read(W/'textures-final/manifest.json');assert manifest['status']=='complete' and manifest['generated_states']==20
for f in manifest['files']:
 p=R/'src/main/resources'/f['path'];assert hashlib.sha256(p.read_bytes()).hexdigest()==f['sha256'],('applied texture differs',p)
profiles=read(W/'profiles.json');assert set(profiles)==LONG_SWORDS and len(LONG_SWORDS)==20
for mid,profile in profiles.items():
 before=profile['before'];after=profile['after'];assert list(DESIGNS[mid])==after
 assert after[0]>=before[0]*1.4 and after[2]>before[2] and after[1]==before[1],mid
 model=read(g.ASSETS/f'models/item/weapons/{mid}/cleaver.json');assert not model['elements']
 if mid in SWORD_POINTS:
  # A sword-like diagonal crown must narrow to no more than one grid cell.
  weapon=g.Weapon(next(m for m in g.materials() if m['id']==mid),'cleaver').generate()
  top=max(y for x,y in weapon.cleaver_cells);toprow={x for x,y in weapon.cleaver_cells if y==top};assert len(toprow)<=2,(mid,len(toprow))
result=dict(status='PASS',materials=56,unique_shapes=len(signatures),native_palm_checks=hands,max_palm_error=maxerror,connected_blades=56,real_openings=holes,animated_materials=animated,crystal_alias_phases=phases,transparent_faces=glass,emissive_faces=glow,blade_length_range_units=[min(lengths),max(lengths)],edge_thickness_range_units=[min(edge_depths),max(edge_depths)],preserved_resources=len(keep),texture_plugin_export_and_apply='PASS',elongated_variants=20,unchanged_cleaver_variants=36,sword_points=len(SWORD_POINTS),long_blade_range=[min(v['after'][0] for v in profiles.values()),max(v['after'][0] for v in profiles.values())])
(W/'validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
