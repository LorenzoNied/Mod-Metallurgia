"""Validate fusion geometry, exact density, atlas pixels, compact emission and scope."""
from pathlib import Path
import argparse,json,hashlib,math,sys
import numpy as np
from PIL import Image
from fusion_armor_v56 import ROOT,ASSET,PROFILES,KINDS,FINISHES
from fusion_armor_v53 import read,write,net_size,skin_coverage,fit_profile

def main(root):
 root=Path(root);a=root/ASSET;w=ROOT/'work/armor_v56';records=[];geometries={};native=read(w/'native-validation.json');assert native['status']=='PASS'
 for mid,p in PROFILES.items():
  d=read(a/f'armor_designs/{mid}.json');cs=d['cubes'];assert d['fusion_of']==list(p[1:3]);assert d['visual_revision']=='fusion-refined-v56'
  assert d['palette']['metal']==p[4] and d['palette']['secondary']==p[5]
  assert {k:d['color_hierarchy'][k] for k in ('plate','inlaid_detail','mirrored_color_roles')}=={'plate':p[4],'inlaid_detail':p[5],'mirrored_color_roles':True}
  assert d['color_hierarchy']['auxiliary_finishes']==FINISHES[mid]
  assert d['independent_outer_shells'] and not any('source_component' in c for c in cs)
  assert sum('paint_color' in c for c in cs)>=12, (mid,'missing auxiliary finishes')
  areas={}
  for c in cs:
   x,y,z=np.array(c['to'])-np.array(c['from']);areas[c['material']]=areas.get(c['material'],0)+2*(x*y+x*z+y*z)
  assert areas['metal']>areas.get('trim',0)*1.5,(mid,'secondary color dominates the plates')
  assert all(c.get('tone',0)==0 for c in cs),'Left/right sides must not alternate color families'
  for slot in KINDS.values():
   parts=[c for c in cs if c['slot']==slot];assert len(parts)>=10,(mid,slot)
   assert {'metal','trim'}<={c['material'] for c in parts},(mid,slot,'missing source color')
   sig=json.dumps([{k:c[k] for k in ('from','to','rotation','part','shape') if k in c} for c in parts],sort_keys=True)
   digest=hashlib.sha256(sig.encode()).hexdigest();assert digest not in geometries,(mid,slot,'reused geometry');geometries[digest]=(mid,slot)
  assert len({c['name'] for c in cs})==len(cs)
  for c in cs:
   assert all(math.isfinite(v) for field in ('from','to','origin','rotation') for v in c[field]);assert all(b>a for a,b in zip(c['from'],c['to']))
   assert c['uv_density']==1 and c['uv_floor'] is False
   assert not c.get('motion'), 'Armor crown/decorations must stay stationary'
   assert not any(n in c['name'] for n in ('cape','sashimono','wing_joint'))
   w0,h0,d0=net_size(c);sizes=[(w0,d0),(w0,d0),(d0,h0),(w0,h0),(d0,h0),(w0,h0)]
   for (u,v),(du,dv) in zip(c['uv_faces'],sizes):assert 0<=u<u+du<=d['texture_size'][0] and 0<=v<v+dv<=d['texture_size'][1]
   if c['material']=='accent':assert len(c['emissive_uv_faces'])==6
  assert all(c['material']!='crystal_glass' or ('wing55_' in c['name'] and c['from'][2]>4) for c in cs if c['slot']=='chest' and c['part']=='body'), 'Front of the chest must stay opaque'
  assert d['epic_silhouette']
  assert d['enlarged_fauld'] and d['texture_revision']=='moving-runes-polished-v56'
  assert d['animation']=={'frames':16,'ticks_per_frame':6}
  assert d['animation_pattern']
  assert all(any(c['slot']==slot and c['material']=='accent' for c in cs) for slot in KINDS.values()),(mid,'one armor slot has no animated detail')
  if mid in ('astral_crystal','ascendite','cataclysmite'):
   core=[c for c in cs if 'fusion56_upright_core_' in c['name'] and 'setting' not in c['name']]
   assert len(core)==2 and all(c['rotation']==[0,0,0] for c in core)
   assert {c['taper_min'] for c in core}=={True,False}
   assert all(abs((c['from'][0]+c['to'][0])/2)<1e-6 for c in core)
  if mid=='astral_crystal':
   assert not any('astral_diadem_arch' in c['name'] for c in cs)
   assert sum('astral56_helmet_pinion' in c['name'] for c in cs)==6
  if mid=='animic_crystal':
   gilded=[c for c in cs if c.get('gilded_metal')];assert len(gilded)>=20
   assert all(c['paint_color']=='#D7B556' for c in gilded)
  if mid=='prismatic_crystal':assert sum('prism56_skirt_facet' in c['name'] for c in cs)==8
  if mid=='infernite':assert sum('infernal56_great_tapered_horn' in c['name'] for c in cs)==2
  if mid not in ('animic_crystal','valorite'):
   assert sum(c['slot']=='chest' and c['part']=='body' and '56_' in c['name'] and 'wing55_' not in c['name'] and c['from'][2]>5 for c in cs)>=5

  wing=[c for c in cs if 'wing55_' in c['name']]
  assert bool(wing)==(mid not in ('animic_crystal','valorite'))
  assert len(wing)>=24 if wing else True
  assert sum(c['material']=='crystal_glass' for c in cs)>0 if mid in ('astral_crystal','prismatic_crystal') else True
  for layer in ('humanoid','humanoid_baby','humanoid_leggings'):
   folder=a/f'textures/entity/equipment/{layer}/armor_v4/{mid}'
   for mat in ('plate','mail'):
    images=[Image.open(folder/f'{mat}{s}.png').convert('RGBA') for s in ('','_n','_s')];assert all(list(im.size)==d['texture_size'] for im in images)
    assert np.count_nonzero(np.array(images[0])[:,:,3])>2000
    if mat=='plate':
     visible=np.array(images[0])[:,:,3]>0;maps=np.array(images[2]);norm=np.array(images[1])
     assert len(np.unique(maps[:,:,0][visible]))>=7,(mid,'reflection map lacks selective polish')
     assert np.any(maps[:,:,1][visible]>=230),(mid,'metallic response missing')
     assert np.any((norm[:,:,0][visible]!=128)|(norm[:,:,1][visible]!=128)),(mid,'engraving normals are flat')
  size=d['emissive_texture_size'];sigs=[]
  for i in range(16):
   path=a/f'textures/entity/armor_fx_v4/{mid}/{i}.png';im=Image.open(path).convert('RGBA');assert list(im.size)==size
   assert np.count_nonzero(np.array(im)[:,:,3])>0;sigs.append(hashlib.sha256(im.tobytes()).hexdigest())
  assert len(set(sigs))==16,(mid,'the animation must contain sixteen different frames')
  tex=np.array(Image.open(a/f'textures/entity/equipment/humanoid/armor_v4/{mid}/plate.png').convert('RGBA'))
  glow=Image.open(a/f'textures/entity/armor_fx_v4/{mid}/0.png')
  # Every compact glow face has the same physical texel footprint as its color face.
  for c in cs:
   if c['material']!='accent':continue
   w0,h0,d0=net_size(c)
   for (u,v),(gu,gv),(du,dv) in zip(c['uv_faces'],c['emissive_uv_faces'],[(w0,d0),(w0,d0),(d0,h0),(w0,h0),(d0,h0),(w0,h0)]):
    assert gu+du<=size[0] and gv+dv<=size[1]
    assert np.array(glow)[gv:gv+dv,gu:gu+du,3].min()>0,(mid,c['name'],'missing glow island')
  for kind,slot in KINDS.items():
   icon=Image.open(a/f'textures/item/armor_v4/{mid}/{kind}.png');assert icon.size==(32,32) and icon.getbbox()
   model=read(a/f'models/item/voxel_v4/{mid}/{kind}.json');assert model['textures']['layer0']==f'metallurgia:item/armor_v4/{mid}/{kind}'
   selector=read(root/f'src/generated/resources/assets/metallurgia/items/forged_{kind}.json')['model'];cases=[c for c in selector['cases'] if c['when']==mid];assert len(cases)==1 and cases[0]['model']['model']==f'metallurgia:item/voxel_v4/{mid}/{kind}'
  coverage=read(a/'armor_skin_coverage.json')['entries'][mid];assert coverage['plate']==skin_coverage(cs)
  fit=read(a/'armor_fit_profiles.json')['materials'][mid];assert fit['plate']==fit_profile(cs)
  records.append({'id':mid,'cubes':len(cs),'slots':4,'colors':p[4:6],'animated_frames':16,'uniform_texel_density':True})
 # Existing selector cases and profiles remain exact, including all source materials.
 for f,key in [('armor_fit_profiles.json','materials'),('armor_skin_coverage.json','entries')]:
  old=read(w/'before'/ASSET/f);new=read(a/f)
  assert {k:v for k,v in new[key].items() if k not in PROFILES}=={k:v for k,v in old[key].items() if k not in PROFILES}
 for kind in KINDS:
  rel=Path(f'src/generated/resources/assets/metallurgia/items/forged_{kind}.json');old=read(w/'before'/rel);new=read(root/rel)
  filtered=[c for c in new['model']['cases'] if c['when'] not in PROFILES];assert filtered==[c for c in old['model']['cases'] if c['when'] not in PROFILES];assert new['model']['fallback']==old['model']['fallback']
 # Against the installed tree after applying, this also protects every unrelated file.
 protected=read(w/'preserved.json');changed=[]
 for rel,digest in protected.items():
  if hashlib.sha256((ROOT/rel).read_bytes()).hexdigest()!=digest:changed.append(rel)
 assert not changed,changed[:10]
 out={'status':'PASS','revision':'V56','sets':records,'armor_pieces':28,'unique_slot_geometries':len(geometries),'protected_files':len(protected),'existing_profiles_preserved':True,'existing_item_cases_preserved':True,'native_validation':native,'game_launched':False}
 write(w/'resource-validation.json',out);print(json.dumps(out,ensure_ascii=False,indent=2))

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--root',type=Path,default=ROOT/'work/armor_v56/stage');main(p.parse_args().root)
