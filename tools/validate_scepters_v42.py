"""Check the actual assets, vanilla palm position, phase coherence and preservation."""
from pathlib import Path
import json,math,hashlib,copy
import numpy as np
from PIL import Image
import generate_weapons as g
from scepter_v42 import DESIGNS,GRIP,NATIVE
from crossbow_grip_v41 import actual
R=g.ROOT;W=R/'work/scepter_v42'
def read(p):return json.loads(p.read_text(encoding='utf8'))
definition=read(g.GEN/'items/forged_scepter.json')['model'];cases={c['when']:c['model'] for c in definition['cases']}
assert set(cases)==set(DESIGNS)=={m['id'] for m in g.materials() if m['legendary']}
signatures=set();poses=0;phase_checks=0;max_error=0;totalfaces=0;glassfaces=0;glowfaces=0;lengths=[]
for mid in DESIGNS:
 p=g.ASSETS/f'models/item/weapons/{mid}/scepter.json';m=read(p)
 assert m['fabric:type']=='metallurgia:weapon_mesh' and not m['elements']
 assert m['metallurgia:grip_anchor']==GRIP and m['metallurgia:scepter_theme']==DESIGNS[mid][3]
 geo=[f['vertices'] for f in m['mesh_faces']];sig=hashlib.sha256(json.dumps(geo).encode()).hexdigest();assert sig not in signatures;signatures.add(sig)
 verts=[v for f in m['mesh_faces'] for v in f['vertices']];lengths.append(max(v[1] for v in verts)-min(v[1] for v in verts));totalfaces+=len(geo)
 # Exact native sword wrapped-handle centre, including native left-hand mirror.
 for context,native in NATIVE.items():
  left=context.endswith('lefthand');r,t=actual(m['display'][context],left);nr,nt=actual(native,left)
  error=float(np.max(abs(t+r@(np.array(GRIP)-8)-(nt+nr@(np.array([3.5,3.5,8])-8)))));assert error<1e-5,(mid,context,error)
  max_error=max(max_error,error);poses+=1
 for f in m['mesh_faces']:
  assert all(math.isfinite(q) for v in f['vertices']+f['uv'] for q in v)
  assert all(0<=q<=16 for uv in f['uv'] for q in uv)
  a,b,c=np.array(f['vertices'][:3]);assert np.linalg.norm(np.cross(b-a,c-a))>1e-7
  if f.get('texture')=='glass':glassfaces+=1;assert m['textures']['glass']['force_translucent']
  if f.get('light_emission',0):glowfaces+=1;assert 0<f['light_emission']<=15
 tex=g.ASSETS/f'textures/item/weapons/{mid}/scepter.png'
 im=Image.open(tex).convert('RGBA');size=im.width;assert im.height==8*size
 assert len({hashlib.sha256(im.crop((0,i*size,size,(i+1)*size)).tobytes()).hexdigest() for i in range(8)})>=3
 if mid.endswith('_crystal'):assert 228 in set(im.getchannel('A').getdata())
 for suffix in ('','_n','_s'):
  path=tex.with_name('scepter'+suffix+'.png');aux=Image.open(path);assert aux.size==im.size
  meta=read(path.with_suffix('.png.mcmeta'));assert meta['animation']==dict(frametime=8,interpolate=False,width=size,height=size)
  if suffix=='_s':assert max(aux.getchannel('A').getdata())>=155
 if mid.endswith('_crystal'):
  assert cases[mid]['property']=='metallurgia:visual_cycle' and len(cases[mid]['entries'])==4
  assert sum(bool(f.get('_scepter_floating')) for f in m['mesh_faces'])>0
  for phase in range(4):
   pm=read(p.with_name(f'scepter_phase{phase}.json'));assert pm['display']==m['display'];assert pm['textures']==m['textures'];assert len(pm['mesh_faces'])==len(m['mesh_faces'])
   for a,b in zip(m['mesh_faces'],pm['mesh_faces']):
    assert a['uv']==b['uv'];expected=math.sin(phase*math.pi/2)*.4 if a.get('_scepter_floating') else 0
    for va,vb in zip(a['vertices'],b['vertices']):assert np.allclose(np.array(vb)-va,[0,expected,0],atol=1e-5)
   phase_checks+=1
 else:assert cases[mid]['model'].endswith(mid+'/scepter')
keep=read(W/'preserved.json')
for name,digest in keep.items():assert hashlib.sha256((R/name).read_bytes()).hexdigest()==digest,('other family changed',name)
for name,key in [('art/weapons/inventory.json','weapon'),('src/main/resources/assets/metallurgia/weapon_gallery_bounds.json',None)]:
 old=read(W/'before'/name);new=read(R/name)
 if key:assert [e for e in old if e[key]!='scepter']==[e for e in new if e[key]!='scepter']
 else:assert {k:v for k,v in old.items() if not k.endswith('/scepter')}=={k:v for k,v in new.items() if not k.endswith('/scepter')}
result=dict(status='PASS',materials=len(DESIGNS),unique_shapes=len(signatures),native_palm_checks=poses,max_palm_error=max_error,crystal_phase_checks=phase_checks,base_mesh_faces=totalfaces,translucent_faces=glassfaces,emissive_faces=glowfaces,animation_frames=8,animation_ticks_per_frame=8,length_range_units=[round(min(lengths),2),round(max(lengths),2)],preserved_resources=len(keep),non_scepter_inventory_and_bounds='PASS')
(W/'validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
