"""Check native UV coverage, per-material details, leather dyes and scope."""
from pathlib import Path
from zipfile import ZipFile
import json,hashlib,io
import numpy as np
from PIL import Image
import horse_armor_v48 as h

R=h.ROOT;W=h.W;A=h.A
def read(p):return json.loads(Path(p).read_text(encoding='utf8'))
designs=read(W/'designs.json');assert len(designs)==69
native=read(R/'tools/horse_native_v48.json')
assert native['armor']==read(W/'native_armor.json') and native['horse']==read(W/'native_horse.json')
assert native['minecraft_version']=='26.3' and native['texture_size']==[64,64]
for model in ('horse','armor'):
 for f in native[model]['mesh_faces']:
  assert all(0<=v<=16 for q in f['uv'] for v in q)
  a,b,c=np.array(f['vertices'][:3]);assert np.linalg.norm(np.cross(b-a,c-a))>1e-8
z=ZipFile(r'C:/Users/Lorenzo/.gradle/caches/fabric-loom/26.3/minecraft-client.jar')
def vanilla_mask(mid):
 return np.array(Image.open(io.BytesIO(z.read('assets/minecraft/textures/entity/equipment/horse_body/'+mid+'.png'))).convert('RGBA'))[:,:,3]>0
layouts=set();textures=set();pbr=0
for d in designs:
 ns,mid=d['namespace'],d['material'];path=R/d['texture'];im=Image.open(path).convert('RGBA')
 assert im.size==(64,64) and im.getbbox(),d
 roles=np.array(Image.open(W/f'{ns}_{mid}_roles.png'));assert roles.shape==(64,64)
 sig=hashlib.sha256(roles.tobytes()).hexdigest();assert sig==d['detail_signature'] and sig not in layouts;layouts.add(sig)
 tex_hash=hashlib.sha256(im.tobytes()).hexdigest();assert tex_hash not in textures;textures.add(tex_hash)
 assert not any(s in d['name'] for s in ('Ã','Â')),d['name']
 alpha=np.array(im)[:,:,3]>0
 allowed=vanilla_mask(mid if ns=='minecraft' else 'iron')
 if ns=='minecraft' and mid=='leather':
  overlay=Image.open(path.with_name('leather_overlay.png')).convert('RGBA');assert overlay.getbbox()
  a=np.array(im);visible=a[:,:,3]>0;assert np.all(a[:,:,:3][visible,0]==a[:,:,:3][visible,1]) and np.all(a[:,:,:3][visible,1]==a[:,:,:3][visible,2]),'leather dye base must be neutral'
  alpha|=np.array(overlay)[:,:,3]>0;allowed|=vanilla_mask('leather_overlay')
  assert ((np.array(overlay)[:,:,3]>0)&(roles!=h.RID['binding'])).any()
 assert np.array_equal(alpha,roles>0),(mid,'coverage differs from painted roles')
 assert not (alpha&~allowed).any(),(mid,'changed eye/mouth/native coverage')
 for suffix in ('_n','_s'):
  aux=Image.open(path.with_name(path.stem+suffix+'.png'));assert aux.size==im.size and aux.mode=='RGBA';pbr+=1
 if ns=='metallurgia':
  eq=read(A/f'metallurgia/equipment/horse_v48/{mid}.json')
  assert eq=={'layers':{'horse_body':[{'texture':'metallurgia:horse_v48/'+mid}]}}
  icon=A/f'metallurgia/textures/item/horse_v48/{mid}.png';assert Image.open(icon).size==(16,16)
  m=read(A/f'metallurgia/models/item/horse_v48/{mid}.json');assert m['parent']=='minecraft:item/generated'
root=read(R/'src/generated/resources/assets/metallurgia/items/forged_horse_armor.json')['model']
assert root['component']=='metallurgia:cast_metal' and {c['when'] for c in root['cases']}==set(h.PROFILES)
def walk(v):
 if isinstance(v,dict):
  if v.get('type')=='minecraft:model':
   n,p=v['model'].split(':');assert (A/n/'models'/Path(p+'.json')).is_file(),v
  for q in v.values():walk(q)
 elif isinstance(v,list):
  for q in v:walk(q)
walk(root)
for mid in h.VANILLA:
 assert Image.open(A/f'minecraft/textures/item/{mid}_horse_armor.png').size==(16,16)
assert Image.open(A/'minecraft/textures/item/leather_horse_armor_overlay.png').size==(16,16)
for rel,digest in read(W/'preserved.json').items():
 assert hashlib.sha256((R/rel).read_bytes()).hexdigest()==digest,('unrelated resource changed',rel)
before=read(W/'before/src/main/resources/metallurgia.mixins.json');after=read(R/'src/main/resources/metallurgia.mixins.json')
assert after['client']==before['client']+['client.HorseArmorLayerMixin']
assert {k:v for k,v in after.items() if k!='client'}=={k:v for k,v in before.items() if k!='client'}
result=dict(status='PASS',revision=48,metallurgia_materials=63,vanilla_variants=6,unique_detail_layouts=len(layouts),
 unique_texture_images=len(textures),native_resolution=[64,64],native_mesh_and_uv_match=True,
 eye_and_mouth_coverage_preserved=True,leather_entity_and_item_dye_layers_preserved=True,
 pbr_maps_checked=pbr,preserved_other_resources=len(read(W/'preserved.json')),
 existing_weapon_and_player_armor_assets_unchanged=True,game_launched=False)
(W/'resource-validation.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps(result,indent=2))
