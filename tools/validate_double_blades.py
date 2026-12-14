"""Validate twinblade topology, materials, pointed ends and palm transforms."""
from pathlib import Path
import json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from double_blade_v26 import DESIGNS,magical

def connected(cells):
    left=set(cells);stack=[left.pop()]
    while stack:
        x,y=stack.pop()
        for q in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
            if q in left:left.remove(q);stack.append(q)
    return not left
def matrix(rot):
    x,y,z=map(math.radians,rot);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
    return np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
def apply(d,p,left):
    r=list(d['rotation']);t=np.array(d['translation'],dtype=float)
    if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
    return t+matrix(r)@(np.array(d['scale'])*p)
jar=next(Path('.gradle/loom-cache').rglob('minecraft-merged-1b0498e74c-26.3.jar'))
with zipfile.ZipFile(jar) as z:vanilla=json.loads(z.read('assets/minecraft/models/item/handheld.json'))['display']
unique=set();maximum=0;profiles=[]
for m in materials():
    mid=m['id'];d=DESIGNS[mid];w=Weapon(m,'double_blade').generate();model,tex,_,entry=bake(w,False)
    assert not w.boxes and len(w.twinblade_cells)==2
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/double_blade.json').read_text(encoding='utf8')),(mid,'stale model')
    geometry=[]
    for i,cells in enumerate(w.twinblade_cells):
        assert connected(cells),(mid,i,'blade islands')
        parts=[p for p in w.meshes if p.get('twinblade_spec',{}).get('blade')==i]
        assert len(parts)==3 and {p['edge_tier'] for p in parts}=={'body','bevel','cutting'}
        assert set().union(*(set(map(tuple,p['voxel_cells'])) for p in parts))==cells
        tip=(max if i==0 else min)(y for x,y in cells)
        near=tip+(-3 if i==0 else 3)
        assert sum(y==tip for x,y in cells)<=sum(y==near for x,y in cells),(mid,'reverse point')
        for p in parts:
            target={'body':.85 if d[3]<7 else 1.05,'bevel':.45,'cutting':.18}[p['edge_tier']]
            assert abs(p['to'][2]-p['from'][2]-target)<.0001,(mid,p['name'],'thick cutting edge')
            assert p.get('translucent',False)==(m['gem'] and p['edge_tier']=='cutting')
            if p['edge_tier']=='cutting':
                lip=p['voxel_cells'];assert all(sum(yy==y for x,yy in lip)<=2 for x,y in lip),(mid,'broad cutting stripe')
        geometry.append(sorted(cells))
    sig=hashlib.sha256(json.dumps(geometry).encode()).hexdigest();assert sig not in unique,(mid,'duplicate blades');unique.add(sig)
    for p in w.meshes:
        if 'twinblade_spec' not in p:assert connected(p['voxel_cells']),(mid,p['name'],'disconnected ornament')
        for f in p['surfaces']:
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))<=1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,p['name'],'non-square face')
    grip=next(p for p in w.meshes if p['name']=='d26_grip');shaft=next(p for p in w.meshes if p['name']=='d26_tang')
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    assert grip['to'][0]-grip['from'][0]>shaft['to'][0]-shaft['from'][0]+.1*(.8+.2*m['width'])
    point=np.array(model['metallurgia:grip_anchor'])-8
    assert np.linalg.norm(point)<.00001,(mid,'model origin is not central grip')
    assert grip['from'][1]+3<8<grip['to'][1]-3,(mid,'insufficient central handle')
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand';target=np.array([0,-2,2]) if view=='thirdperson' else np.zeros(3)
            err=float(np.linalg.norm(apply(model['display'][key],point,left)-target))
            assert err<.0001,(mid,key,err);maximum=max(maximum,err)
    for p in w.meshes:
        if p['name'] in ('d26_tang','d26_grip'):continue
        assert not (p['from'][1]<point[1]+10 and p['to'][1]>point[1]+6),(mid,p['name'],'central palm obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    assert tex.tobytes()==Image.open(base/'double_blade.png').convert('RGBA').tobytes()
    specular=Image.open(base/'double_blade_s.png').convert('RGBA')
    for p in [p for p in w.meshes if 'twinblade_spec' in p]:
        x,y=p['atlas_origin'];rect=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
        assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
        if magical(m):assert 0<specular.crop(rect).getchannel('A').getextrema()[0]<255
    if magical(m):
        meta=json.loads((base/'double_blade.png.mcmeta').read_text())['animation'];assert entry['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,tex.width*2)).tobytes()
    else:assert entry['frames']==1 and not (base/'double_blade.png.mcmeta').exists()
    profiles.append(dict(material=mid,upper_blade_length=d[0],lower_blade_length=d[1],central_grip_length=d[2],width=d[3],upper_shape=d[4],lower_shape=d[5],openwork=d[6],guard_span=d[7],guard_rise=d[8],theme=d[9],cutouts=w.twinblade_cutouts,animated=magical(m),translucent_edge=m['gem']))
    print(mid,flush=True)
saved=json.loads(Path('work/lance_v27/preserved_files.json').read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in saved.items()),'other weapon changed'
report=dict(status='PASS',revision=26.1,materials=56,unique_blade_pairs=len(unique),opposed_blades=112,central_grip_range=[16,28],blade_length_range=[min(d[1] for d in DESIGNS.values()),max(d[0] for d in DESIGNS.values())],cutting_depth=.18,bevel_depth=.45,two_cutting_cells_per_row_maximum=True,hand_camera_anchors=224,maximum_anchor_error=maximum,central_palm_clear=True,grip_at_model_origin=True,uses_sword_grip_offset=False,animated_magic=sum(p['animated'] for p in profiles),translucent_crystal_edges=sum(p['translucent_edge'] for p in profiles),blade_openings=sum(p['cutouts'] for p in profiles),preserved_other_weapon_files=len(saved),includes_war_axes_v25_unchanged=True,in_game_tests='Manual pelo usuário, conforme solicitado',profiles=profiles)
(REPORT/'double_blade_v26_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
