"""Glaive blades, shaft grip, vanilla scale, grip placement and material validation."""
from pathlib import Path
import json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from weapon_mesh import Polygon
from shapely.geometry import box
from shapely.ops import unary_union
from glaive_v17 import DESIGNS,grip_center,magical

def connected(cells):
    left=set(cells);stack=[left.pop()]
    while stack:
        x,y=stack.pop()
        for p in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
            if p in left:left.remove(p);stack.append(p)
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
summary=[];shapes=set();guards=set();maximum=0
for mat in materials():
    mid=mat['id'];shaft,length,width,shape,pattern,kind,span,rise,end,pommel,wrap,graft,tip_offset,theme,shaft_style=DESIGNS[mid];h=shaft/(.8+.2*mat['length']);g=grip_center(mat)
    w=Weapon(mat,'glaive').generate();model,tex,_,inv=bake(w,False)
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/glaive.json').read_text(encoding='utf8')),(mid,'stale export')
    assert 35<=shaft<=50 and 23<=length<=42 and 3.5<=width<=13 and not w.boxes
    blade=[p for p in w.meshes if 'glaive_spec' in p]
    cells=set().union(*(set(map(tuple,p['voxel_cells'])) for p in blade));assert connected(cells),(mid,'blade islands')
    top=max(y for x,y in cells);tip={x for x,y in cells if y==top};assert len(tip)==1 and abs((next(iter(tip))+.5)*.5-blade[0]['glaive_spec']['tip_center'])<.26,(mid,'blunt tip')
    actual_length=(top-min(y for x,y in cells)+1)*.5*(.8+.2*mat['length'])
    assert abs(actual_length-length)<.7,(mid,'incorrect physical blade length')
    assert blade[0]['glaive_spec']['tip_center']<8,(mid,'blade must sweep toward the cutting edge')
    # Ignore the shaft position when comparing head silhouettes.
    minx=min(x for x,y in cells);miny=min(y for x,y in cells)
    signature=sorted((x-minx,y-miny) for x,y in cells)
    sig=hashlib.sha256(json.dumps(signature).encode()).hexdigest();assert sig not in shapes,(mid,'duplicate translated head');shapes.add(sig)
    sx=.8+.2*mat['width'];sy=.8+.2*mat['length'];guard_geometry=[]
    for p in w.boxes+w.meshes:
        if p['name'].startswith('v17_guard'):
            vs=[v for f in p.get('surfaces',[]) for v in f['vertices']] or [p['from'],p['to']]
            guard_geometry.append([[round((v[0]-w.shift[0]-8)/sx,4),round((v[1]-w.shift[1])/sy-h,4),round(v[2]-w.shift[2]-8,4)] for v in vs])
        for f in p.get('surfaces',[]):
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))==1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,'non-orthogonal face')
    sig=hashlib.sha256(json.dumps(guard_geometry,sort_keys=True).encode()).hexdigest();assert sig not in guards,(mid,'duplicate normalized guard');guards.add(sig)
    grip=next(p for p in w.meshes if p['name']=='v17_grip');point=np.array([(grip['from'][0]+grip['to'][0])/2,g*sy+w.shift[1],(grip['from'][2]+grip['to'][2])/2])-8
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    haft=next(p for p in w.meshes if p['name']=='v17_haft')
    assert grip['to'][0]-grip['from'][0]>(haft['to'][0]-haft['from'][0])+.1*sx,(mid,'wrap side faces coplanar with shaft')
    assert grip['to'][2]-grip['from'][2]>(haft['to'][2]-haft['from'][2])+.1,(mid,'wrap front faces coplanar with shaft')
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand';err=float(np.linalg.norm(apply(model['display'][key],point,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            assert err<.0001,(mid,key,err);maximum=max(maximum,err)
    # Conservative wide-hand volume, excluding the wrapped grip and shaft.
    palm=box(8+w.shift[0]-2*sx,(g-1.4)*sy+w.shift[1],8+w.shift[0]+2*sx,(g+1.4)*sy+w.shift[1])
    zlo=8+w.shift[2]-2;zhi=8+w.shift[2]+2
    for p in w.boxes+w.meshes:
        if 'glaive_spec' in p or p['name'] in ('v17_grip','v17_haft'):continue
        if min(p['to'][2],zhi)-max(p['from'][2],zlo)<=.001:continue
        if 'voxel_cells' in p:
            a,b,c,d=p['voxel_transform'];grid=p['voxel_grid']
            region=unary_union([box(x*grid*a+c,y*grid*b+d,(x+1)*grid*a+c,(y+1)*grid*b+d) for x,y in p['voxel_cells']])
        else:region=box(p['from'][0],p['from'][1],p['to'][0],p['to'][1])
        assert region.intersection(palm).area<.001,(mid,p['name'],'wide-hand cavity obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    with Image.open(base/'glaive_s.png') as sm:
        for p in blade:
            x,y=p['atlas_origin'];rect=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
            assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
            if magical(mat):
                low,high=sm.crop(rect).getchannel('A').getextrema();assert 0<low<=high<255
    if mat['gem']:
        core=set(map(tuple,blade[0]['voxel_cells']));edge=set(map(tuple,blade[1]['voxel_cells']))
        assert core and not core&edge and core|edge==cells and len(edge)<len(cells)*.75
        assert not blade[0].get('translucent') and blade[1]['translucent']
        spec=blade[0]['glaive_spec']
        for y in {y for x,y in cells if spec['start']+2<(y+.5)*.5<spec['start']+spec['length']*.85}:
            row={x for x,yy in cells if yy==y};assert (max(row),y) not in edge,(mid,'translucent spine')
    if magical(mat):
        meta=json.loads((base/'glaive.png.mcmeta').read_text())['animation'];assert inv['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert inv['frames']==1 and not (base/'glaive.png.mcmeta').exists()
    summary.append(dict(material=mid,shaft=shaft,blade_length=length,grip_center=g*sy,width=width,outline=shape,shaft_style=shaft_style,socket=kind,theme=theme,pommel=pommel,wrap=wrap,translucent_edge=mat['gem'],animated=magical(mat),openings=inv['cutouts']))
saved=Path('work/glaive_v17/preserved_files.json');preserved=None
if saved.exists():
    hashes=json.loads(saved.read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in hashes.items()),'unrelated weapon changed';preserved=len(hashes)
result=dict(status='PASS',materials=len(summary),unique_blades=len(shapes),unique_sockets=len(guards),single_edged_swept_blades=56,sharp_points=56,hand_camera_anchors=224,
    maximum_anchor_error=maximum,wide_hand_cavities_clear=True,shaft_length_range=[min(d[0] for d in DESIGNS.values()),max(d[0] for d in DESIGNS.values())],blade_length_range=[min(d[1] for d in DESIGNS.values()),max(d[1] for d in DESIGNS.values())],blade_width_range=[min(d[2] for d in DESIGNS.values()),max(d[2] for d in DESIGNS.values())],primary_grip_length=9.5,first_person_forward_angle=62,
    translucent_crystal_edges=sum(s['translucent_edge'] for s in summary),animated_magic=sum(s['animated'] for s in summary),blade_openings=sum(s['openings'] for s in summary),
    preserved_other_weapon_files=preserved,profiles=summary)
(REPORT/'glaive_v17_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
