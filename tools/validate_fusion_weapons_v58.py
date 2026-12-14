"""Validate authored fusion geometry, effects, dispatch and established hand anchors."""
from pathlib import Path
import argparse,collections,copy,hashlib,json,math
import numpy as np
from PIL import Image
import generate_weapons as g
from fusion_weapons_v58 import FUSIONS,KINDS,register
from bow_v29 import rotation
W=g.ROOT/'work/weapons_v58'
def read(p):return json.loads(p.read_text(encoding='utf8'))
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def sig(m):
 data=[{k:v for k,v in e.items() if k in ('from','to','rotation')} for e in m.get('elements',[])]
 data.extend(f['vertices'] for f in m.get('mesh_faces',[]))
 return hashlib.sha256(json.dumps(data,sort_keys=True).encode()).hexdigest()
def apply(d,p,left):
 r=list(d['rotation']);t=np.array(d['translation'],dtype=float)
 if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
 return t+rotation(r)@(np.array(d['scale'])*p)
def walk(v):
 if isinstance(v,dict):
  yield v
  for value in v.values():yield from walk(value)
 elif isinstance(v,list):
  for value in v:yield from walk(value)
def facekey(f,axis=None,plane=8):
 vs=[tuple(round((2*plane-a if axis==j else a),4) for j,a in enumerate(v)) for v in f['vertices']]
 return tuple(sorted(vs))

def validate(root):
 register();A=root/'src/main/resources/assets/metallurgia';G=root/'src/generated/resources/assets/metallurgia'
 actualA=g.ASSETS;manifest=read(W/'manifest.json');mats={m['id']:m for m in g.materials()}
 assert len(manifest['appearances'])==154
 signatures=collections.defaultdict(set);models=faces=animated=glass=anchors=mirrors=0;maxerror=0
 previous_signatures={k:{sig(read(old)) for old in (actualA/'models/item/weapons').glob('*/'+k+'.json') if old.parent.name not in FUSIONS} for k in KINDS}
 for mid in FUSIONS:
  for path in sorted((A/f'models/item/weapons/{mid}').glob('*.json')):
   m=read(path);models+=1
   if set(m)=={'parent'}:
    assert (A/('models/'+m['parent'].split(':')[1]+'.json')).is_file();continue
   assert m['metallurgia:visual_revision']=='fusion-grand-regalia-v58'
   tex=A/('textures/'+m['textures']['atlas'].split(':')[1]+'.png')
   with Image.open(tex) as im:
    width,height=im.size;assert height==width*8,(path,'not animated');assert im.mode=='RGBA'
    assert len({hashlib.sha256(im.crop((0,i*width,width,(i+1)*width)).tobytes()).digest() for i in range(8)})==8,(path,'repeated frames')
    for suffix in ('','_n','_s'):
     p=tex.with_name(tex.stem+suffix+'.png')
     with Image.open(p) as effect:assert effect.size==im.size and effect.mode=='RGBA'
     meta=read(p.with_suffix('.png.mcmeta'))['animation']
     assert meta['width']==meta['height']==width and not meta['interpolate']
    with Image.open(tex.with_name(tex.stem+'_s.png')) as sm:
     assert sm.getchannel('A').getextrema()[1]>0,(path,'no emissive PBR')
     assert sm.getchannel('R').getextrema()[1]>180,(path,'no polished surfaces')
    animated+=1
    for e in m['elements']:
     a,b=e['from'],e['to'];assert all(math.isfinite(v) and -16<=v<=32 for v in a+b),(path,e['name'],a,b)
     assert all(B>a for a,B in zip(a,b));dx,dy,dz=[B-a for a,B in zip(a,b)]
     dims=dict(north=(dx,dy),south=(dx,dy),east=(dz,dy),west=(dz,dy),up=(dx,dz),down=(dx,dz))
     for side,f in e['faces'].items():
      u,v,U,V=f['uv'];assert 0<=u<U<=16 and 0<=v<V<=16
      assert np.allclose([(U-u)*width/16,(V-v)*width/16],dims[side],atol=.001)
    fs=m['mesh_faces'];assert all(3<=len(f['vertices'])<=4 for f in fs)
    vs=np.array([f['vertices'][:3] for f in fs]);assert np.isfinite(vs).all()
    assert np.all(np.linalg.norm(np.cross(vs[:,1]-vs[:,0],vs[:,2]-vs[:,0]),axis=1)>1e-7),(path,'degenerate')
    allv=np.array([v for f in fs for v in f['vertices']]);assert np.isfinite(allv).all()
    uv=np.array([u for f in fs for u in f['uv']]);assert np.all((uv>=0)&(uv<=16.00001)),(path,'UV outside atlas')
    transparent=sum(f.get('texture')=='glass' for f in fs)
    if transparent:assert m['textures']['glass']['force_translucent']
    glass+=transparent;faces+=len(fs)
   if path.stem in KINDS:
    shape=sig(m);assert shape not in signatures[path.stem],(path,'same geometry as another fusion')
    signatures[path.stem].add(shape)
    assert shape not in previous_signatures[path.stem],(path,'recolored existing weapon')
   if path.stem.startswith('bow'):
    assert m['metallurgia:bow_symmetry_plane']==8
    body=m['mesh_faces']
    for j in range(0,m['metallurgia:bow_body_faces'],2):
     a,b=body[j:j+2]
     assert b['vertices']==[[x,round(16-y,5),z] for x,y,z in reversed(a['vertices'])],(path,'upper/lower asymmetry')
     assert b['uv']==list(reversed(a['uv']))
    mirrors+=1
    from bow_v29 import DESIGNS
    if DESIGNS[mid][1]==4:
     for j in range(0,m['metallurgia:bow_body_faces'],4):
      a,b,c,d=body[j:j+4]
      assert c['vertices']==[[x,y,round(8-z,5)] for x,y,z in reversed(a['vertices'])],(path,'unequal X sides')
      assert c['uv']==list(reversed(a['uv']))
     mirrors+=1
    # No baked-in generic arrow; separate actual-ammunition layer remains straight.
    assert not any(f.get('_bow_arrow') for f in body)
  for k in KINDS:
   p=A/f'models/item/weapons/{mid}/{k}.json';m=read(p);w=g.Weapon(mats[mid],k).generate()
   before=read(W/'before/src/main/resources/assets/metallurgia/models/item/weapons'/mid/(k+'.json'))
   assert sig(m)!=sig(before),(mid,k,'no new geometry')
   assert any(q['name'].startswith('f58_') for q in w.meshes),(mid,k,'missing large V58 details')
   for context in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
    assert m['display'][context]==before['display'][context],(mid,k,context,'approved grip changed')
   if k=='shield':assert all(q['from'][2]>9 for q in w.meshes if q['name'].startswith('f58_')),(mid,'shield crest is on the arm side')
   if k not in ('arrow',):assert any(q['name'].startswith('f57_') for q in w.meshes),(mid,k,'missing original furniture')
   if mid.endswith('_crystal'):assert any(f.get('texture')=='glass' for f in m['mesh_faces']) or any(e['role']=='glass' for e in w.boxes),(mid,k,'no crystal transparency')
   if k=='double_blade':
    assert m['metallurgia:grip_anchor']==[8,8,8]
    grip=next(p for p in w.meshes if p['name']=='d26_grip')
    assert grip['from'][1]+3<8<grip['to'][1]-3
    assert all(not(q['from'][1]<10 and q['to'][1]>6) for q in w.meshes if q['name'].startswith('f57_'))
    for view in ('firstperson','thirdperson'):
     for hand in ('righthand','lefthand'):
      d=m['display'][view+'_'+hand];target=[0,-2,2] if view=='thirdperson' else [0,0,0]
      error=float(np.linalg.norm(apply(d,np.zeros(3),hand=='lefthand')-target))
      assert error<1e-4;maxerror=max(maxerror,error);anchors+=1
   # Corresponding real family fitting must reproduce the stored first/third-person transforms.
   fitting={'katana':'katana_v6','greatsword':'greatsword_v9','longsword':'longsword_v11','rapier':'rapier_v12',
    'dagger':'dagger_v13','stiletto':'stiletto_v14','pike':'pike_v15','halberd':'halberd_v16','glaive':'glaive_v17',
    'flanged_mace':'mace_v18','scythe':'scythe_v19','trident':'trident_v23','warhammer':'warhammer_v24',
    'war_axe':'war_axe_v25','lance':'lance_v27','double_blade':'double_blade_v26','bow':'bow_v29','crossbow':'crossbow_v40',
    'shield':'shield_v37','cleaver':'cleaver_v43','scepter':'scepter_v42'}
   if k in fitting:
    import importlib
    expected=copy.deepcopy(m['display']);importlib.import_module(fitting[k]).fit(w,expected)
    for context in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
     assert expected[context]==m['display'][context],(mid,k,context,'fit mismatch');anchors+=1
   if k=='katana':
    from katana_v6 import DESIGNS
    assert DESIGNS[mid][3]/DESIGNS[mid][0]<.025
   if k=='greatsword':
    cells=w.greatsword_cells;top=max(y for x,y in cells)
    assert sum(y==top for x,y in cells)<=2,(mid,'blunt greatsword tip')
   if k=='arrow':
    assert m['metallurgia:arrow_length']>=44
    nocked=read(p.with_name('arrow_nocked.json'))
    assert nocked['metallurgia:arrow_nock']==[8,8,4]
    assert nocked['metallurgia:arrow_tip']==[8-m['metallurgia:arrow_length'],8,4]
 # Every new item node is reachable and all old ammunition dispatches include fusions.
 references=0;ammo=0
 for k in KINDS:
  node=read(G/f'items/forged_{k}.json');selects=[n for n in walk(node) if n.get('component')=='metallurgia:cast_metal']
  assert len(selects)==1
  cases={c['when']:c['model'] for c in selects[0]['cases']};assert FUSIONS.keys()<=cases.keys()
  for mid in FUSIONS:assert any('/weapons/'+mid+'/' in n.get('model','') for n in walk(cases[mid]) if isinstance(n.get('model'),str))
  for n in walk(node):
   if n.get('type')=='minecraft:model' and '/weapons/' in n.get('model',''):
    relative='models/'+n['model'].split(':')[1]+'.json'
    assert (A/relative).is_file() or (actualA/relative).is_file(),relative;references+=1
   if n.get('property') in ('metallurgia:bow_ammunition','metallurgia:crossbow_ammunition'):
    assert len(n['entries'])==66;assert len({e['threshold'] for e in n['entries']})==66;ammo+=1
 # Check all existing unrelated sources/assets are unchanged, including the approved armor.
 saved=read(W/'preserved.json')
 external=read(W/'external-edits.json') if (W/'external-edits.json').exists() else {}
 armor=read(W/'authorized-armor-changes.json') if (W/'authorized-armor-changes.json').exists() else {}
 changed=[n for n,d in saved.items() if not (g.ROOT/n).is_file() or digest(g.ROOT/n)!=armor.get(n,external.get(n,{}).get('observed',d))]
 assert not changed,('unrelated changes',changed[:12])
 result=dict(status='PASS',revision=58,materials=7,families=22,appearances=154,models=models,
  runtime_mesh_faces=faces,animated_models=animated,translucent_faces=glass,pose_checks=anchors,
  maximum_central_grip_error=maxerror,bow_reflection_checks=mirrors,reachable_references=references,
  ammunition_selectors=ammo,unique_fusion_geometry=True,existing_weapons_unchanged=True,
  protected_files=len(saved),simultaneous_external_java_edits=len(external),authorized_armor_correction_files=len(armor),game_launched=False)
 write=W/('validation-installed.json' if root==g.ROOT else 'validation-stage.json')
 write.write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps(result,indent=2))

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--installed',action='store_true');a=p.parse_args()
 validate(g.ROOT if a.installed else W/'stage')
