"""V11 resource, material, silhouette and vanilla hand-anchor verification."""
from pathlib import Path
import json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from longsword_v11 import DESIGNS,HILTS,magical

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
    rot=list(d['rotation']);t=np.array(d['translation'],dtype=float)
    if left:rot[1]*=-1;rot[2]*=-1;t[0]*=-1
    return t+matrix(rot)@(np.array(d['scale'])*p)
def normal_guard(w,mat):
    sx=.8+.2*mat['width'];sy=.8+.2*mat['length'];geom=[];h=DESIGNS[mat['id']][1]
    for p in w.boxes+w.meshes:
        if not p['name'].startswith('l11_guard_'):continue
        vs=[v for f in p.get('surfaces',[]) for v in f['vertices']] or [p['from'],p['to']]
        geom.append([[round((v[0]-w.shift[0]-8)/sx,4),round((v[1]-w.shift[1])/sy-h,4),round(v[2]-8-w.shift[2],4)] for v in vs])
    return hashlib.sha256(json.dumps(geom,sort_keys=True).encode()).hexdigest()

jar=next(Path('.gradle/loom-cache').rglob('minecraft-merged-1b0498e74c-26.3.jar'))
with zipfile.ZipFile(jar) as z:vanilla=json.loads(z.read('assets/minecraft/models/item/handheld.json'))['display']
summary=[];shapes=set();guards=set();max_error=0
for mat in materials():
    mid=mat['id'];w=Weapon(mat,'longsword').generate();model,tex,_,inv=bake(w,False)
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/longsword.json').read_text(encoding='utf8')),(mid,'stale export')
    length,h,width,shape,pattern=DESIGNS[mid]
    assert length>=44 and length/h>=4.7 and length/width>=6,(mid,'not elongated')
    blade=[p for p in w.meshes if 'longsword_spec' in p]
    cells=set().union(*(set(map(tuple,p['voxel_cells'])) for p in blade));assert connected(cells),(mid,'blade islands')
    top=max(y for x,y in cells);tip={x for x,y in cells if y==top}
    assert len(tip)==1 and abs((next(iter(tip))+.5)*.5-8.25)<1e-6,(mid,'blunt/offset point')
    sig=hashlib.sha256(json.dumps(sorted(cells)).encode()).hexdigest();assert sig not in shapes,(mid,'duplicate blade');shapes.add(sig)
    sig=normal_guard(w,mat);assert sig not in guards,(mid,'duplicate normalized guard');guards.add(sig)
    for p in w.meshes:
        for f in p['surfaces']:
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))==1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,'non-square mesh')
    grip=next(p for p in w.boxes if p['name']=='l11_grip');sy=.8+.2*mat['length'];sx=.8+.2*mat['width']
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    point=np.array([(grip['from'][0]+grip['to'][0])/2,grip['to'][1]-1.6*sy,(grip['from'][2]+grip['to'][2])/2])-8
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand'
            error=float(np.linalg.norm(apply(model['display'][key],point,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            assert error<.0001,(mid,key,error);max_error=max(max_error,error)
    # Actual voxel occupancy, rather than a crescent guard's empty bounding box.
    for p in w.boxes+w.meshes:
        if 'longsword_spec' in p or p['name']=='l11_grip':continue
        if 'voxel_cells' in p:
            a,b,c,d=p['voxel_transform'];gg=p['voxel_grid'];rects=[(x*gg*a+c,y*gg*b+d,(x+1)*gg*a+c,(y+1)*gg*b+d) for x,y in p['voxel_cells']]
        else:rects=[(p['from'][0],p['from'][1],p['to'][0],p['to'][1])]
        for x,y,X,Y in rects:
            assert not (min(X,8+w.shift[0]+.8*sx)>max(x,8+w.shift[0]-.8*sx)+.001 and min(Y,(h-1)*sy+w.shift[1])>max(y,(h-3.5)*sy+w.shift[1])+.001),(mid,p['name'],'palm obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    with Image.open(base/'longsword_s.png') as sm:
        for p in blade:
            x,y=p['atlas_origin'];rect=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
            assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
            if magical(mat):
                low,high=sm.crop(rect).getchannel('A').getextrema();assert 0<low<=high<255
    if mat['gem']:
        cc=set(map(tuple,blade[0]['voxel_cells']));ee=set(map(tuple,blade[1]['voxel_cells']))
        assert not cc&ee and cc|ee==cells and len(ee)<len(cells)*.55
        assert not blade[0].get('translucent') and blade[1]['translucent']
    if magical(mat):
        meta=json.loads((base/'longsword.png.mcmeta').read_text())['animation']
        assert inv['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert inv['frames']==1 and not (base/'longsword.png.mcmeta').exists()
    summary.append(dict(material=mid,blade=length,width=width,grip=h,shape=shape,hilt_theme=HILTS[mid][0],guard=HILTS[mid][1],pommel=HILTS[mid][5],wrap=HILTS[mid][6],cutouts=inv['cutouts'],translucent_edge=mat['gem'],animated=magical(mat)))
# The requested lead greatsword is a separate exception to the colossal limit.
lead=next(m for m in materials() if m['id']=='lead');lw=Weapon(lead,'greatsword').generate();ls=next(p['greatsword_spec'] for p in lw.meshes if 'greatsword_spec' in p)
rows={y for x,y in lw.greatsword_cells};assert len([x for x,y in lw.greatsword_cells if y==max(rows)])==1 and ls['tip_end']>ls['start']+ls['length']
saved_path=Path('work/longsword_v11/preserved_files.json');preserved=None
if saved_path.exists():
    saved=json.loads(saved_path.read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'out-of-scope asset changed';preserved=len(saved)
result=dict(status='PASS',materials=len(summary),unique_blade_shapes=len(shapes),unique_guards=len(guards),square_faces=True,connected_blades=True,
    sharp_centered_points=len(summary),hand_camera_anchors=224,maximum_anchor_error=max_error,palm_clear=True,
    translucent_crystal_edges=sum(s['translucent_edge'] for s in summary),animated_magic=sum(s['animated'] for s in summary),
    actual_openings=sum(s['cutouts'] for s in summary),lead_greatsword_tip_fixed=True,preserved_other_weapon_files=preserved,profiles=summary)
(REPORT/'longsword_v11_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8')
print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
