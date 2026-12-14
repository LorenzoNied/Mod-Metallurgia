"""Generate the complete fusion weapon batch in isolation, then optionally install."""
from pathlib import Path
import argparse,copy,json,re,shutil,time,hashlib
import generate_weapons as g
from fusion_weapons_v58 import FUSIONS,KINDS,register

WORK=g.ROOT/'work/weapons_v58'
def write(p,v):g.dump(p,v)
def read(p):return json.loads(p.read_text(encoding='utf8'))

def update_cases(node,material,appearance):
 if isinstance(node,dict):
  if node.get('component')=='metallurgia:cast_metal':
   cases=node['cases'];old=next((q for q in cases if q['when']==material),None)
   if old:old['model']=copy.deepcopy(appearance)
   else:cases.append(dict(when=material,model=copy.deepcopy(appearance)))
   return
  for v in node.values():update_cases(v,material,appearance)
 elif isinstance(node,list):
  for v in node:update_cases(v,material,appearance)

def refresh_ammo(node):
 from arrow_v39 import ammo_entries
 from crossbow_v40 import ammo_entries as crossbow_ammo
 if isinstance(node,dict):
  p=node.get('property')
  if p in ('metallurgia:bow_ammunition','metallurgia:crossbow_ammunition'):
   entries=ammo_entries() if p=='metallurgia:bow_ammunition' else crossbow_ammo()
   # Keep existing entries byte-equivalent, only insert the newly supported codes.
   old={e['threshold']:e for e in node['entries']}
   for e in entries:
    if e['threshold'] not in old:node['entries'].append(e)
   node['entries'].sort(key=lambda e:e['threshold'])
  for v in node.values():refresh_ammo(v)
 elif isinstance(node,list):
  for v in node:refresh_ammo(v)

def generate(stage,only=None):
 register();mats=[m for m in g.materials() if m['id'] in FUSIONS]
 original_assets=g.ASSETS;original_gen=g.GEN
 g.ASSETS=stage/'src/main/resources/assets/metallurgia'
 g.GEN=stage/'src/generated/resources/assets/metallurgia'
 entries=[];nodes={};started=time.time()
 for m in mats:
  for k in KINDS:
   if only and (m['id']+'/'+k) not in only:continue
   print(m['id'],k,flush=True)
   model,texture,node,entry=g.bake(g.Weapon(m,k).generate());entries.append(entry)
   if k in ('bow','crossbow'):
    node=g.ranged_node(m['id'],k)
    for draw in range(1,9 if k=='bow' else 4):g.bake(g.Weapon(m,k,draw=draw).generate())
    if k=='crossbow':
     for loaded in ('crossbow_arrow','crossbow_firework'):g.bake(g.Weapon(m,loaded).generate())
   nodes[(m['id'],k)]=node
 if only:return
 # Preserve exact current shaft-to-rail conversion, only for the seven new arrows.
 from crossbow_v40 import NOCK_Z,fit
 for mid in FUSIONS:
  path=g.ASSETS/f'models/item/weapons/{mid}/arrow.json';model=read(path)
  L=model['metallurgia:arrow_length'];dy=9.8-(8-L)
  for face in model['mesh_faces']:
   for v in face['vertices']:v[1]=round(v[1]+dy,5);v[2]=round(v[2]+NOCK_Z-8,5)
  fit(None,model['display']);model.pop('metallurgia:arrow_item_grip',None)
  model['metallurgia:arrow_nock']=[8,9.8,NOCK_Z];model['metallurgia:arrow_tip']=[8,9.8+L,NOCK_Z]
  write(path.with_name('arrow_crossbow.json'),model)
 for k in KINDS:
  node=read(original_gen/f'items/forged_{k}.json')
  for mid in FUSIONS:update_cases(node,mid,nodes[(mid,k)])
  refresh_ammo(node);write(g.GEN/f'items/forged_{k}.json',node)
 old=read(g.REPORT/'inventory.json');pairs={(e['material'],e['weapon']) for e in entries}
 merged=[e for e in old if (e['material'],e['weapon']) not in pairs]+entries
 write(stage/'art/weapons/inventory.json',merged)
 write(g.ASSETS/'weapon_gallery_bounds.json',{e['material']+'/'+e['weapon']:e['bounds'] for e in merged})
 oldm=read(g.REPORT/'materials.json');oldm=[e for e in oldm if e['id'] not in FUSIONS]
 write(stage/'art/weapons/materials.json',oldm+[{k:v for k,v in m.items() if k!='palette'} for m in mats])
 for mid in FUSIONS:
  rel=Path('src/generated/resources/data/metallurgia/recipe')/(mid+'_mix.json');write(stage/rel,read(g.ROOT/rel))
 files={str(p.relative_to(stage)).replace('\\','/'):hashlib.sha256(p.read_bytes()).hexdigest() for p in stage.rglob('*') if p.is_file()}
 write(WORK/'manifest.json',dict(revision='V58',appearances=entries,files=files,elapsed_seconds=round(time.time()-started,1)))
 g.ASSETS=original_assets;g.GEN=original_gen
 print('COMPLETE',len(entries),'appearances',len(files),'files',flush=True)

def install(stage):
 manifest=read(WORK/'manifest.json')
 for name,digest in manifest['files'].items():
  src=stage/name
  if hashlib.sha256(src.read_bytes()).hexdigest()!=digest:raise ValueError(('Stage changed',name))
  dest=g.ROOT/name;backup=WORK/'before'/name
  if dest.exists() and not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(dest,backup)
  dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
 print('INSTALLED',len(manifest['files']),'files')

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--install',action='store_true');p.add_argument('--only',default='');args=p.parse_args()
 stage=WORK/'stage'
 if args.install:install(stage)
 else:generate(stage,set(args.only.split(',')) if args.only else None)
