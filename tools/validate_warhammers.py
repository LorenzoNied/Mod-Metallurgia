"""Physical hammer mass, connected geometry, material variety and hand alignment."""
from pathlib import Path
import math,json,hashlib,zipfile,argparse
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from warhammer_v24 import DESIGNS,magical,ANIMATION_TICKS

parser=argparse.ArgumentParser()
parser.add_argument('--preserved',default='work/warhammer_v24/preserved_files.json')
parser.add_argument('--report',default='warhammer_v24_validation.json')
parser.add_argument('--revision',type=int,default=24)
parser.add_argument('--only-rear',action='store_true')
args=parser.parse_args()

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
shapes=set();maximum=0;summary=[]
for m in materials():
    if args.only_rear and not DESIGNS[m['id']][5]:continue
    mid=m['id'];d=DESIGNS[mid];sx=.8+.2*m['width'];sy=.8+.2*m['length']
    w=Weapon(m,'warhammer').generate();model,tex,_,entry=bake(w,False)
    assert not w.boxes and model==json.loads((ASSETS/f'models/item/weapons/{mid}/warhammer.json').read_text(encoding='utf8')),(mid,'stale export')
    assert 21<=d[0]<=55 and 5.5<=d[3]<=12
    body=[p for p in w.meshes if p['name']=='h24_head_mass'];assert body and all(p['to'][2]-p['from'][2]>=4.2 for p in body),(mid,'flat hammer mass')
    assert len([p for p in w.meshes if p['name']=='h24_face_impact'])==(1 if d[5] else 2)
    assert bool([p for p in w.meshes if p['name']=='h24_beak'])==bool(d[5])
    signature=[]
    for p in w.meshes:
        assert connected(p['voxel_cells']),(mid,p['name'],'disconnected part')
        for f in p['surfaces']:
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))<=1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,p['name'],'diagonal face')
        if p['name'].startswith(('h24_head','h24_face','h24_crown','h24_beak')):
            signature.append([p['name'],[[round((v[0]-8-w.shift[0])/sx,4),round((v[1]-w.shift[1])/sy-d[0]/sy,4),round(v[2]-8-w.shift[2],4)] for f in p['surfaces'] for v in f['vertices']]])
    sig=hashlib.sha256(json.dumps(signature).encode()).hexdigest();assert sig not in shapes,(mid,'duplicate head');shapes.add(sig)
    grip=next(p for p in w.meshes if p['name']=='h24_grip');haft=next(p for p in w.meshes if p['name']=='h24_haft')
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    assert grip['to'][0]-grip['from'][0]>haft['to'][0]-haft['from'][0]+.1*sx
    point=np.array(model['metallurgia:grip_anchor'])-8
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand'
            err=float(np.linalg.norm(apply(model['display'][key],point,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            assert err<.0001,(mid,key,err);maximum=max(maximum,err)
    for p in w.meshes:
        if p['name'] in ('h24_grip','h24_haft'):continue
        assert not (p['from'][1]<point[1]+9.5 and p['to'][1]>point[1]+6.5),(mid,p['name'],'hand obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    assert tex.tobytes()==Image.open(base/'warhammer.png').convert('RGBA').tobytes()
    glass=[p for p in w.meshes if p['role']=='glass'];assert bool(glass)==m['gem']
    assert all(p['name']=='h24_face_impact' for p in glass)
    if glass:assert all(p['to'][0]-p['from'][0]<=.7 for p in glass)
    if magical(m):
        meta=json.loads((base/'warhammer.png.mcmeta').read_text())['animation']
        assert entry['frames']==8 and meta['frametime']==ANIMATION_TICKS and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert entry['frames']==1 and not (base/'warhammer.png.mcmeta').exists()
    summary.append(dict(material=mid,shaft=d[0],head_span=d[1],head_height=d[2],head_depth=d[3],style=d[4],rear_beak=d[5],crown=d[6],opening=d[7],theme=d[8],animated=magical(m),translucent_impact_faces=m['gem']))
    print(mid,flush=True)
saved=json.loads(Path(args.preserved).read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'unrelated weapon changed'
result=dict(status='PASS',revision=24,materials=56,unique_heads=len(shapes),three_dimensional_heads=56,head_depth_range=[5.5,12],shaft_length_range=[21,55],long_shafts=sum(d[0]>=40 for d in DESIGNS.values()),double_faced=sum(not d[5] for d in DESIGNS.values()),rear_beaks=sum(bool(d[5]) for d in DESIGNS.values()),hand_camera_anchors=224,maximum_anchor_error=maximum,grip_matches_vanilla=True,wide_hand_clear=True,animated_magic=sum(p['animated'] for p in summary),translucent_crystal_impact_faces=sum(p['translucent_impact_faces'] for p in summary),preserved_other_weapon_files=len(saved),includes_tridents_v23_unchanged=True,in_game_tests='Manual pelo usuário, conforme solicitado',profiles=summary)
result['revision']=args.revision
result.update(materials=len(summary),three_dimensional_heads=len(summary),
    hand_camera_anchors=4*len(summary),
    double_faced=sum(not p['rear_beak'] for p in summary),
    rear_beaks=sum(bool(p['rear_beak']) for p in summary))
(REPORT/args.report).write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
