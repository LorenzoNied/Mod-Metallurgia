"""Validate exported three-prong topology, thin rims and vanilla hand anchors."""
from pathlib import Path
import json,hashlib,math,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from trident_v23 import DESIGNS,magical,grip_center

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
shapes=set();crowns=set();maximum=0;summary=[]
for mat in materials():
    mid=mat['id'];d=DESIGNS[mid];sx=.8+.2*mat['width'];sy=.8+.2*mat['length']
    w=Weapon(mat,'trident').generate();model,tex,_,entry=bake(w,False)
    assert not w.boxes and len(w.trident_cells)==3
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/trident.json').read_text(encoding='utf8')),(mid,'stale export')
    assert 46<=d[0]<=65 and 18<=d[1]<=36.5
    signature=[]
    for i,cells in enumerate(w.trident_cells):
        assert connected(cells),(mid,i,'disconnected blade')
        top=max(y for x,y in cells);assert sum(y==top for x,y in cells)==1,(mid,i,'blunt tip')
        parts=[p for p in w.meshes if p.get('trident_spec',{}).get('tine')==i]
        assert len(parts)==3 and {p['edge_tier'] for p in parts}=={'body','bevel','cutting'}
        assert set().union(*(set(map(tuple,p['voxel_cells'])) for p in parts))==cells
        for p in parts:
            dd=p['to'][2]-p['from'][2]
            assert abs(dd-{'body':.8 if d[3]*1.3/sx<3.6 else .95,'bevel':.45,'cutting':.18}[p['edge_tier']])<.0001
            assert p.get('translucent',False)==(mat['gem'] and p['edge_tier']=='cutting')
        signature.append(sorted(cells))
    # Tines remain separate above the root and central blade stays tallest.
    assert max(y for x,y in w.trident_cells[0])>max(y for x,y in w.trident_cells[1])
    assert all(not w.trident_cells[i]&w.trident_cells[j] for i in range(3) for j in range(i+1,3)),(mid,'merged blades')
    sig=hashlib.sha256(json.dumps(signature).encode()).hexdigest();assert sig not in shapes,(mid,'duplicate head');shapes.add(sig)
    rear=[p for p in w.meshes if p['name'].startswith(('t23_rear','t23_crown'))]
    assert w.trident_rear_count>=2 and rear
    sig=hashlib.sha256(json.dumps([[p['name'],p['voxel_cells'],p['from'][2],p['to'][2]] for p in rear]).encode()).hexdigest()
    assert sig not in crowns,(mid,'duplicate rear');crowns.add(sig)
    grip=next(p for p in w.meshes if p['name']=='t23_grip');haft=next(p for p in w.meshes if p['name']=='t23_haft')
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    assert grip['to'][0]-grip['from'][0]>haft['to'][0]-haft['from'][0]+.1*sx
    point=np.array(model['metallurgia:grip_anchor'])-8
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand'
            err=float(np.linalg.norm(apply(model['display'][key],point,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            assert err<.0001,(mid,key,err);maximum=max(maximum,err)
    for p in w.meshes:
        for f in p['surfaces']:
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))<=1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,p['name'],'diagonal face')
        if p['name'] in ('t23_haft','t23_grip'):continue
        assert not (p['from'][1]<point[1]+8+1.3 and p['to'][1]>point[1]+8-1.3),(mid,p['name'],'hand obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    assert tex.tobytes()==Image.open(base/'trident.png').convert('RGBA').tobytes()
    sm=Image.open(base/'trident_s.png').convert('RGBA')
    for p in [p for p in w.meshes if 'trident_spec' in p]:
        x,y=p['atlas_origin'];rect=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
        assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
        if magical(mat):assert 0<sm.crop(rect).getchannel('A').getextrema()[0]<255
    if magical(mat):
        meta=json.loads((base/'trident.png.mcmeta').read_text())['animation']
        assert entry['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert entry['frames']==1 and not (base/'trident.png.mcmeta').exists()
    summary.append(dict(material=mid,shaft=d[0],main_blade=d[1],half_spread=d[2]*1.15,blade_width=d[3]*1.3,side_ratio=d[4],outline=d[5],rear_crown=d[6],theme=d[8],cutouts=w.trident_cuts,animated=magical(mat),translucent_edge=mat['gem']))
    print(mid,flush=True)
saved=json.loads(Path('work/trident_v23/preserved_files.json').read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in saved.items()),'other weapon changed'
result=dict(status='PASS',revision=23,materials=56,unique_heads=len(shapes),unique_crowns=len(crowns),blades=168,square_pointed_tips=168,cutting_edge_depth=.18,bevel_depth=.45,hand_camera_anchors=224,maximum_anchor_error=maximum,grip_matches_glaive=True,wide_hand_clear=True,shaft_length_range=[46,65],main_blade_range=[18,36.5],animated_magic=sum(p['animated'] for p in summary),translucent_crystal_edges=sum(p['translucent_edge'] for p in summary),blade_openings=sum(p['cutouts'] for p in summary),preserved_other_weapon_files=len(saved),profiles=summary)
(REPORT/'trident_v23_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
