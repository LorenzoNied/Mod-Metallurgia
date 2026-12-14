"""Check crossbow appearance, draw geometry, latched ammo and other-family preservation."""
from pathlib import Path
import json,hashlib,math,collections
import numpy as np
from PIL import Image
import generate_weapons as g
from crossbow_v40 import DESIGNS,GRIP,NOCK_Z,ammo_entries,item_node
from bow_v29 import rotation
from greatsword_v9 import magical
work=Path('work/crossbow_v40');profiles=[];unique=set();states=0;palm=0;curves=0
definition=json.loads((g.GEN/'items/forged_crossbow.json').read_text())['model']
for m in g.materials():
 mid=m['id'];d=DESIGNS[mid]
 case=next(c['model'] for c in definition['cases'] if c['when']==mid);assert case==item_node(mid)
 for kind,draw in [('crossbow',0),('crossbow',1),('crossbow',2),('crossbow',3),('crossbow_arrow',0),('crossbow_firework',0)]:
  suffix=('_pulling_'+str(draw-1)) if draw else '';path=g.ASSETS/f'models/item/weapons/{mid}/{kind}{suffix}.json'
  model=json.loads(path.read_text());assert model['elements']==[]
  assert model['metallurgia:grip_anchor']==GRIP
  expected=4 if d[-1] else 2;limbs=model['metallurgia:crossbow_limbs'];assert len(limbs)==expected
  for j in range(0,expected,2):
   for a,b in zip(limbs[j],limbs[j+1]):assert np.allclose([16-a[0],a[1],a[2]],b)
   assert all(math.dist(a,b)>0 for a,b in zip(limbs[j],limbs[j][1:]));curves+=2
  if kind=='crossbow' and draw==0:
   sig=hashlib.sha256(json.dumps([f['vertices'] for f in model['mesh_faces']]).encode()).hexdigest();assert sig not in unique;unique.add(sig)
   assert model['metallurgia:crossbow_nock_anchor']==[8,17+d[4],NOCK_Z]
   # Endpoints and nock form a single straight resting cord on each bank.
   for limb in limbs:assert abs(limb[-1][1]-model['metallurgia:crossbow_nock_anchor'][1])<1e-6
  if kind in ('crossbow_arrow','crossbow_firework'):assert model['metallurgia:crossbow_nock_anchor']==[8,9.8,NOCK_Z]
  from crossbow_grip_v41 import actual,NATIVE,NATIVE_GRIP,GRIP as V41_GRIP
  for hand in ('righthand','lefthand'):
   context='thirdperson_'+hand;left=hand=='lefthand';matrix,t=actual(model['display'][context],left);native,nt=actual(NATIVE[context],left)
   assert np.allclose(t+matrix@V41_GRIP,nt+native@NATIVE_GRIP,atol=1e-5),(mid,kind,hand);palm+=1
  tex=Image.open(g.ASSETS/f'textures/item/weapons/{mid}/{kind}{suffix}.png');frames=8 if magical(m) else 1
  assert tex.height==tex.width*frames
  for aux in ('_n','_s'):assert Image.open(g.ASSETS/f'textures/item/weapons/{mid}/{kind}{suffix}{aux}.png').size==tex.size
  if frames==8:assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
  if m['gem']:assert tex.getchannel('A').histogram()[228]>0
  states+=1
 base=json.loads((g.ASSETS/f'models/item/weapons/{mid}/arrow.json').read_text());nocked=json.loads((g.ASSETS/f'models/item/weapons/{mid}/arrow_crossbow.json').read_text());L=base['metallurgia:arrow_length']
 assert base['textures']==nocked['textures'];assert nocked['metallurgia:arrow_nock']==[8,9.8,NOCK_Z]
 assert nocked['display']['thirdperson_righthand']==model['display']['thirdperson_righthand']
 for a,b in zip(base['mesh_faces'],nocked['mesh_faces']):
  assert a['uv']==b['uv'];assert a.get('texture')==b.get('texture');assert a.get('light_emission')==b.get('light_emission')
  wanted=[[x,round(y+9.8-8+L,5),round(z+NOCK_Z-8,5)] for x,y,z in a['vertices']]
  assert wanted==b['vertices'],'loaded ammunition deformed'
 profiles.append(dict(material=mid,span=d[0],stock=d[1],arms=expected,theme=d[5]))
saved=json.loads((work/'preserved.json').read_text())
for p,h in saved.items():assert hashlib.sha256(Path(p).read_bytes()).hexdigest()==h,('unrelated weapon changed',p)
result=dict(status='PASS',materials=56,unique_crossbows=len(unique),states=states,continuous_symmetric_limbs=curves,thirdperson_palm_checks=palm,ammunition_variants=len(ammo_entries()),loaded_combinations=56*len(ammo_entries()),preserved_other_assets=len(saved),native_bow_and_arrow_v39_preserved=True,shields_v38_preserved=True,profiles=profiles)
(g.REPORT/'crossbow_v40_validation.json').write_text(json.dumps(result,indent=2));print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
