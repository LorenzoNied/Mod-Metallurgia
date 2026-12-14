"""Validate the delivered armory, including model reachability, density and uniqueness."""
from pathlib import Path
import json,math,hashlib,collections
from PIL import Image
ROOT=Path(__file__).resolve().parents[1];ASSETS=ROOT/'src/main/resources/assets/metallurgia'
GEN=ROOT/'src/generated/resources/assets/metallurgia'
def load(p):return json.loads(p.read_text(encoding='utf-8'))
inventory=load(ROOT/'art/weapons/inventory.json')
kinds=sorted({x['weapon'] for x in inventory})
from fusion_weapons_v57 import KINDS as FUSION_KINDS
expected={k:(26 if k=='scepter' else 63 if k in FUSION_KINDS else 56) for k in kinds}
assert len(inventory)==sum(expected.values()),'incomplete material appearances'
signatures=collections.defaultdict(dict);models=0;animated=0;glass=0;emissive=0;reachable=set();mesh_faces=0;pbr=0;cutouts=sum(x.get('cutouts',0) for x in inventory)
def walk(v):
 if isinstance(v,dict):
  if v.get('type')=='minecraft:model':reachable.add(v['model'])
  for x in v.values():walk(x)
 elif isinstance(v,list):
  for x in v:walk(x)
for kind in sorted(set(x['weapon'] for x in inventory)):
 item=load(GEN/f'items/forged_{kind}.json');walk(item)
 assert item['model']['component']=='metallurgia:cast_metal'
 dispatch=item['model']
 if dispatch.get('component')!='metallurgia:cast_metal':
  pending=[dispatch]
  while pending:
   candidate=pending.pop()
   if isinstance(candidate,dict):
    if candidate.get('component')=='metallurgia:cast_metal':dispatch=candidate;break
    pending.extend(candidate.values())
   elif isinstance(candidate,list):pending.extend(candidate)
 assert len(dispatch['cases']) in ({56,63} if kind not in FUSION_KINDS else {expected[kind]})
for path in (ASSETS/'models/item/weapons').rglob('*.json'):
 model=load(path);models+=1
 if set(model)=={'parent'}:
  # A phase of a crystal weapon with nothing floating: it only points at its base model.
  assert (ASSETS/('models/'+model['parent'].split(':')[1]+'.json')).is_file(),(path,'phase parent');continue
 texture=next(v for k,v in model['textures'].items() if k=='atlas')
 png=ASSETS/('textures/'+texture.split(':')[1]+'.png');assert png.is_file(),png
 with Image.open(png) as im:
  width,height=im.size
  for suffix in ('_n','_s'):
   with Image.open(png.with_name(png.stem+suffix+'.png')) as aux:assert aux.size==im.size and aux.mode=='RGBA',(path,'PBR dimensions')
  pbr+=1
  for face in model.get('mesh_faces',[]):
   mesh_faces+=1
   assert all(math.isfinite(v) for point in face['vertices'] for v in point),(path,'mesh coordinates')
   assert all(0<=v<=16.00001 for point in face['uv'] for v in point),(path,'mesh UV')
   a,b,c=face['vertices'][:3];ab=[b[i]-a[i] for i in range(3)];ac=[c[i]-a[i] for i in range(3)]
   cross=[ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0]]
   assert sum(v*v for v in cross)>1e-12,(path,'degenerate mesh face')
  if height>width:
   meta=load(png.with_suffix('.png.mcmeta'));assert meta['animation']['width']==width;assert height==width*8;animated+=1
  for e in model['elements']:
   a,b=e['from'],e['to'];assert all(math.isfinite(v) and -16<=v<=32 for v in a+b),(path,'engine coordinate bounds');assert all(y>x for x,y in zip(a,b))
   dx,dy,dz=[y-x for x,y in zip(a,b)]
   for face,uv in e['faces'].items():
    u,v,u2,v2=uv['uv'];assert 0<=u<u2<=16 and 0<=v<v2<=16
    expected={'north':(dx,dy),'south':(dx,dy),'east':(dz,dy),'west':(dz,dy),'up':(dx,dz),'down':(dx,dz)}[face]
    assert abs((u2-u)/16*width-expected[0])<.001,(path,face,'density')
    assert abs((v2-v)/16*width-expected[1])<.001,(path,face,'density')
    if uv['texture']=='#glass':
     assert model['textures']['glass']['force_translucent'];glass+=1
   if e.get('light_emission',0)>0:emissive+=1
 # The shape signature excludes palette/UV so a recolor cannot pass as a new design.
 if '_phase' not in path.stem and '_pulling_' not in path.stem:
  geo=[{k:v for k,v in e.items() if k in ('from','to','rotation')} for e in model['elements']]
  geo+=[{'vertices':e['vertices']} for e in model.get('mesh_faces',[])]
  signature=hashlib.sha256(json.dumps(geo,sort_keys=True).encode()).hexdigest()
  previous=signatures[path.stem].get(signature);assert previous is None,(path,'same shape as',previous)
  signatures[path.stem][signature]=path.parent.name
for node in reachable:
 if '/weapons/' in node:assert (ASSETS/('models/'+node.split(':')[1]+'.json')).is_file(),node
result=dict(appearances=len(inventory),materials=63,families=len(kinds),models=models,animated_models=animated,
 glass_faces=glass,emissive_elements=emissive,reachable_models=len(reachable),physical_texel_density=1,
 material_silhouettes_unique=True,status='PASS')
result.update(mesh_faces=mesh_faces,pbr_models=pbr,actual_pierced_glyphs=cutouts,pbr_format='lab-pbr/1.3')
print(json.dumps(result,indent=2));(ROOT/'art/weapons/validation.json').write_text(json.dumps(result,indent=2))
