"""Validate the V25 cutting bows, open geometry and vanilla-aligned hand grips."""
from pathlib import Path
import json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from war_axe_v25 import DESIGNS,magical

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
heads=set();maximum=0;profiles=[]
for m in materials():
    mid=m['id'];d=DESIGNS[mid];w=Weapon(m,'war_axe').generate();model,tex,_,entry=bake(w,False)
    assert not w.boxes and len(w.axe_cells)==(2 if d[4] else 1)
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/war_axe.json').read_text(encoding='utf8')),(mid,'stale model')
    geometry=[]
    for i,cells in enumerate(w.axe_cells):
        assert connected(cells),(mid,i,'blade islands')
        parts=[p for p in w.meshes if p.get('axe_spec',{}).get('blade')==i]
        assert len(parts)==3 and {p['edge_tier'] for p in parts}=={'body','bevel','cutting'}
        assert set().union(*(set(map(tuple,p['voxel_cells'])) for p in parts))==cells
        for p in parts:
            target={'body':.9 if d[9]<2.2 else 1.1,'bevel':.45,'cutting':.18}[p['edge_tier']]
            assert abs(p['to'][2]-p['from'][2]-target)<.0001,(mid,p['name'],'thick edge')
            assert p.get('translucent',False)==(m['gem'] and p['edge_tier']=='cutting')
            if p['edge_tier']=='cutting':
                lip=p['voxel_cells'];assert all(sum(yy==y for x,yy in lip)==1 for x,y in lip),(mid,'broad cutting stripe')
        geometry.append(sorted(cells))
    sig=hashlib.sha256(json.dumps(geometry).encode()).hexdigest();assert sig not in heads,(mid,'duplicate head');heads.add(sig)
    assert bool([p for p in w.meshes if p['name'].startswith('a25_rear_')])==(not d[4])
    for p in w.meshes:
        if 'axe_spec' not in p:assert connected(p['voxel_cells']),(mid,p['name'],'disconnected ornament')
        for f in p['surfaces']:
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))<=1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,p['name'],'non-square face')
    grip=next(p for p in w.meshes if p['name']=='a25_grip');haft=next(p for p in w.meshes if p['name']=='a25_haft')
    sx=.8+.2*m['width']
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    assert grip['to'][0]-grip['from'][0]>haft['to'][0]-haft['from'][0]+.1*sx
    point=np.array(model['metallurgia:grip_anchor'])-8
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand';err=float(np.linalg.norm(apply(model['display'][key],point,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            assert err<.0001,(mid,key,err);maximum=max(maximum,err)
    for p in w.meshes:
        if p['name'] in ('a25_haft','a25_grip'):continue
        assert not (p['from'][1]<point[1]+9.5 and p['to'][1]>point[1]+6.5),(mid,p['name'],'palm obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    assert tex.tobytes()==Image.open(base/'war_axe.png').convert('RGBA').tobytes()
    specular=Image.open(base/'war_axe_s.png').convert('RGBA')
    for p in [p for p in w.meshes if 'axe_spec' in p]:
        x,y=p['atlas_origin'];rect=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
        assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
        if magical(m):assert 0<specular.crop(rect).getchannel('A').getextrema()[0]<255
    if magical(m):
        meta=json.loads((base/'war_axe.png.mcmeta').read_text())['animation'];assert entry['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,tex.width*2)).tobytes()
    else:assert entry['frames']==1 and not (base/'war_axe.png.mcmeta').exists()
    profiles.append(dict(material=mid,shaft=d[0],blade_reach=d[1],blade_height=d[2],outline=d[3],double_blade=d[4],rear=d[5] if not d[4] else None,rear_reach=d[6],crown=d[7],piercing=d[8],heel_depth=d[9],theme=d[10],cutouts=w.axe_cutouts,animated=magical(m),translucent_edge=m['gem']))
    print(mid,flush=True)
saved=json.loads(Path('work/war_axe_v25/preserved_files.json').read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in saved.items()),'other weapon changed'
report=dict(status='PASS',revision=25,materials=56,unique_heads=len(heads),blades=sum(2 if d[4] else 1 for d in DESIGNS.values()),single_blade=sum(not d[4] for d in DESIGNS.values()),double_blade=sum(d[4] for d in DESIGNS.values()),shaft_length_range=[25,60],long_shafts=sum(d[0]>=45 for d in DESIGNS.values()),cutting_depth=.18,bevel_depth=.45,one_cutting_cell_per_row=True,hand_camera_anchors=224,maximum_anchor_error=maximum,wide_hand_clear=True,grip_matches_vanilla=True,animated_magic=sum(p['animated'] for p in profiles),translucent_crystal_edges=sum(p['translucent_edge'] for p in profiles),blade_openings=sum(p['cutouts'] for p in profiles),preserved_other_weapon_files=len(saved),includes_warhammers_v24_unchanged=True,in_game_tests='Manual pelo usuário, conforme solicitado',profiles=profiles)
(REPORT/'war_axe_v25_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
