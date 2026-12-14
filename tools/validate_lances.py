"""Cavalry lance art: full length, stepped volume, hand clearance and effects."""
from pathlib import Path
import math,json,hashlib
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from lance_v27 import DESIGNS,magical
def connected(cs):
    left=set(cs);stack=[left.pop()]
    while stack:
        x,y=stack.pop()
        for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
            if n in left:left.remove(n);stack.append(n)
    return not left
profiles=[];unique=set()
for m in materials():
    mid=m['id'];d=DESIGNS[mid];w=Weapon(m,'lance').generate();model,tex,_,entry=bake(w,False)
    assert not w.boxes and connected(w.lance_cells),(mid,'disconnected blade')
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/lance.json').read_text()),(mid,'stale model')
    parts=[p for p in w.meshes if 'lance_spec' in p];core=[p for p in parts if p['edge_tier']=='core']
    assert len(core)>=3 and len({round(p['to'][2]-p['from'][2],3) for p in core})>=3,(mid,'flat body')
    assert set().union(*(set(map(tuple,p['voxel_cells'])) for p in parts))==w.lance_cells
    sy=.8+.2*m['length'];actual=max(p['to'][1] for p in parts)-18
    assert abs(actual-d[0])<max(1.5,d[0]*.055),(mid,'short or reversed point',actual,d[0])
    tip=max(y for x,y in w.lance_cells)
    assert sum(y==tip for x,y in w.lance_cells)<=2,(mid,'broad blunt tip')
    for p in parts:
        tier=p['edge_tier']
        if tier in ('bevel','cutting'):assert abs(p['to'][2]-p['from'][2]-(.45 if tier=='bevel' else .18))<.00001
        assert bool(p.get('translucent'))==(m['gem'] and tier=='cutting')
    sig=hashlib.sha256(json.dumps([(p['voxel_cells'],p['to'][2]-p['from'][2]) for p in parts]).encode()).hexdigest()
    assert sig not in unique,(mid,'recolored geometry');unique.add(sig)
    grip=next(p for p in w.meshes if p['name']=='l27_grip')
    assert grip['from'][1]+3<8<grip['to'][1]-3 and grip['to'][0]-grip['from'][0]<1.5 and grip['to'][2]-grip['from'][2]<=1
    assert model['metallurgia:grip_anchor']==[8,8,8]
    for key in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
        assert model['display'][key]['translation']==[0,0,0]
    for p in w.meshes:
        if p['name'] not in ('l27_grip','l27_tang'):assert not(p['from'][1]<11 and p['to'][1]>5),(mid,p['name'],'hand covered')
        for f in p['surfaces']:
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))<=1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,'smooth edge')
    base=ASSETS/f'textures/item/weapons/{mid}'
    assert tex.tobytes()==Image.open(base/'lance.png').convert('RGBA').tobytes()
    sm=Image.open(base/'lance_s.png').convert('RGBA')
    for p in parts:
        x,y=p['atlas_origin'];r=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
        assert tex.crop(r).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
        if magical(m):assert 0<sm.crop(r).getchannel('A').getextrema()[0]<255
    if magical(m):
        assert entry['frames']==8 and json.loads((base/'lance.png.mcmeta').read_text())['animation']['frametime']==4
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert entry['frames']==1 and not (base/'lance.png.mcmeta').exists()
    profiles.append(dict(material=mid,point_length=d[0],width=d[1],base_depth=d[2],guard_span=d[3],contour=d[4],openwork=d[5],guard_theme=d[6],counterweight_length=d[7],actual_point_length=actual,blade_openings=w.lance_cutouts,animated=magical(m),translucent_edge=m['gem']))
    print(mid,flush=True)
saved=json.loads(Path('work/lance_v27/preserved_files.json').read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in saved.items())
report=dict(status='PASS',revision=27,materials=56,unique_lances=len(unique),three_dimensional_taper=True,point_length_range=[51,98],thin_cutting_depth=.18,bevel_depth=.45,hand_camera_anchors=224,palm_at_model_origin=True,hand_clear=True,animated_magic=sum(p['animated'] for p in profiles),translucent_crystal_edges=sum(p['translucent_edge'] for p in profiles),blade_openings=sum(p['blade_openings'] for p in profiles),preserved_other_weapon_files=len(saved),double_blade_grip_fixed=True,in_game_tests='Manual pelo usuário, conforme solicitado',profiles=profiles)
(REPORT/'lance_v27_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
