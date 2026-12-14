"""Check exported greatswords: shape, grip, material separation and edit scope."""
from pathlib import Path
import sys,json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from greatsword_v9 import DESIGNS,magical
from greatsword_hilts_v10 import HILTS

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

def apply(d,point,left):
    r=list(d['rotation']);t=np.array(d['translation'],dtype=float)
    if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
    return t+matrix(r)@(np.array(d['scale'])*point)

jar=next(Path('.gradle/loom-cache').rglob('minecraft-merged-1b0498e74c-26.3.jar'))
with zipfile.ZipFile(jar) as z:vanilla=json.loads(z.read('assets/minecraft/models/item/handheld.json'))['display']
summary=[];signatures=set();max_error=0
for m in materials():
    mid=m['id'];w=Weapon(m,'greatsword').generate();model,atlas,_,entry=bake(w,False)
    exported=json.loads((ASSETS/f'models/item/weapons/{mid}/greatsword.json').read_text(encoding='utf8'))
    assert exported==model,(mid,'export differs from generator')
    blade=[p for p in w.meshes if 'greatsword_spec' in p]
    whole=set().union(*(set(map(tuple,p['voxel_cells'])) for p in blade))
    assert connected(whole),(mid,'disconnected whole blade')
    for p in w.meshes:
        for f in p['surfaces']:
            vs=f['vertices']
            assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))==1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,'nonorthogonal edge')
    signature=hashlib.sha256(json.dumps([p['vertices'] for p in model['mesh_faces']],sort_keys=True).encode()).hexdigest()
    assert signature not in signatures,(mid,'recolored duplicate geometry')
    signatures.add(signature)
    grip=next(p for p in model['elements'] if p['name']=='g9_grip');sy=.8+.2*m['length']
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    point=np.array([(grip['from'][0]+grip['to'][0])/2,grip['to'][1]-1.6*sy,(grip['from'][2]+grip['to'][2])/2])-8
    for view in ('firstperson','thirdperson'):
        for side in ('righthand','lefthand'):
            key=view+'_'+side;left=side=='lefthand'
            error=float(np.linalg.norm(apply(model['display'][key],point,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            max_error=max(max_error,error);assert error<.0001,(mid,key,error)
    texbase=ASSETS/f'textures/item/weapons/{mid}'
    with Image.open(texbase/'greatsword_s.png') as sm:
        for p in blade:
            x,y=p['atlas_origin'];ww=math.ceil(p['to'][0]-p['from'][0]);hh=math.ceil(p['to'][1]-p['from'][1]);rect=(x,y,x+ww,y+hh)
            alpha=atlas.crop(rect).getchannel('A').getextrema()
            assert alpha==((228,228) if p['role']=='glass' else (255,255)),(mid,p['name'],alpha)
            if magical(m):
                low,high=sm.crop(rect).getchannel('A').getextrema();assert 0<low<=high<255
    if m['gem']:
        core,edge=blade;cc=set(map(tuple,core['voxel_cells']));ee=set(map(tuple,edge['voxel_cells']))
        assert not cc&ee and cc|ee==whole,(mid,'edge/core overlap or gap')
        assert len(ee)<len(whole)*.55,(mid,'translucent band too wide')
        assert not core.get('translucent') and edge['translucent'] and model['textures']['glass']['force_translucent']
        assert any(f['texture']=='glass' for f in model['mesh_faces'])
    else:assert all(f['texture']=='atlas' for f in model['mesh_faces'])
    for p in w.boxes:
        if p['name']=='g9_grip':
            for face,f in p['faces'].items():
                u,v,U,V=f['uv'];size=atlas.width
                assert atlas.crop((round(u/16*size),round(v/16*size),max(round(u/16*size)+1,math.ceil(U/16*size)),max(round(v/16*size)+1,math.ceil(V/16*size)))).getchannel('A').getextrema()==(255,255)
    if magical(m):
        meta=json.loads((texbase/'greatsword.png.mcmeta').read_text())['animation']
        assert entry['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert atlas.crop((0,0,atlas.width,atlas.width)).tobytes()!=atlas.crop((0,atlas.width,atlas.width,atlas.width*2)).tobytes(),(mid,'static animation')
    else:
        assert entry['frames']==1 and not (texbase/'greatsword.png.mcmeta').exists()
    summary.append(dict(material=mid,blade=DESIGNS[mid][0],grip=DESIGNS[mid][1],shape=DESIGNS[mid][3],
        guard=HILTS[mid][1],hilt_theme=HILTS[mid][0],pommel=HILTS[mid][5],grip_pattern=HILTS[mid][6],
        cutouts=entry['cutouts'],edge_translucent=m['gem'],animated=magical(m)))
snapshot=Path('work/longsword_v11/preserved_files.json');preserved=None
if not snapshot.exists():snapshot=Path('work/greatsword_v10/preserved_files.json')
if not snapshot.exists():snapshot=Path('work/greatsword_v9/preserved_files.json')
if snapshot.exists():
    saved=json.loads(snapshot.read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'unrelated weapon changed'
    preserved=len(saved)
result=dict(status='PASS',materials=len(summary),unique_geometries=len(signatures),connected_blades=True,square_edges=True,
    hand_camera_anchors=4*len(summary),maximum_anchor_error=max_error,opaque_crystal_cores=True,
    translucent_cutting_edges=sum(s['edge_translucent'] for s in summary),animated_magic=sum(s['animated'] for s in summary),
    real_openings=sum(s['cutouts'] for s in summary),preserved_other_weapon_files=preserved,profiles=summary)
(REPORT/'greatsword_v9_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8')
print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
