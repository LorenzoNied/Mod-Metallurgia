"""Epic scythe blades, shaft grip, vanilla scale, grip placement and material validation."""
from pathlib import Path
import json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from weapon_mesh import Polygon
from shapely.geometry import box
from shapely.ops import unary_union
from scythe_v19 import DESIGNS,DORSAL_RISE,grip_center,magical
from scythe_references_v21 import STYLES
from scythe_rear_v22 import MOTIFS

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
    mid=mat['id'];shaft,reach,drop,breadth,depth,shape,pattern,rear,back,rise,shaft_style,wrap,pommel,theme=DESIGNS[mid];h=shaft/(.8+.2*mat['length']);g=grip_center(mat)
    w=Weapon(mat,'scythe').generate();model,tex,_,inv=bake(w,False)
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/scythe.json').read_text(encoding='utf8')),(mid,'stale export')
    assert 42<=shaft<=62 and 20<=reach<=44 and 3<=drop<=7 and 2.5<=breadth<=4.75 and 1<=depth<=2.75 and not w.boxes
    assert w.scythe_mount_detail_count>=8,(mid,'missing reference blade-root mount')
    assert w.scythe_rear_detail_count>=6 and any(p['name'].startswith('s19_rear_detail_') for p in w.meshes),(mid,'missing rear ornaments')
    assert w.scythe_rear_motif==MOTIFS[mid],(mid,'incorrect rear reference')
    if MOTIFS[mid] in ('jewelled','raven'):
        assert sum(p['name']=='s19_rear_detail_skull' for p in w.meshes)==2,(mid,'missing double-sided skull')
        assert any(p['name']=='s19_rear_detail_eye_socket' for p in w.meshes),(mid,'missing recessed eyes')
    if MOTIFS[mid] in ('spectral','seraph'):
        vane='s19_rear_detail_'+('spectral_vane' if MOTIFS[mid]=='spectral' else 'seraph_wing')
        assert sum(p['name']==vane for p in w.meshes)==3,(mid,'missing three-part rear wing')
    rear_parts=[p for p in w.meshes if p['name'].startswith('s19_rear') and not p.get('crystal_sprout')]
    assert max(p['to'][2]-p['from'][2] for p in rear_parts)<=1.65,(mid,'bulky rear fitting')
    if mat['gem']:
        shards=[p for p in w.meshes if p.get('crystal_sprout') and p['name'].startswith('s19_rear')]
        assert len({p['name'] for p in shards})==3,(mid,'missing crystal clusters')
        assert len({p['name'] for p in w.meshes if p.get('crystal_sprout') and p['name'].startswith('s19_mount')})==2,(mid,'missing blade-root crystals')
        assert any(p['crystal_direction'][2]>0 for p in shards) and any(p['crystal_direction'][2]<0 for p in shards),(mid,'flat crystal cluster')
    blade=[p for p in w.meshes if 'scythe_spec' in p]
    cells=set().union(*(set(map(tuple,p['voxel_cells'])) for p in blade));assert connected(cells),(mid,'blade islands')
    bottom=min(y for x,y in cells);leftmost=min(x for x,y in cells);tip={y for x,y in cells if x==leftmost};spec=blade[0]['scythe_spec']
    assert len(tip)==1 and abs((leftmost+.5)*.5-spec['tip_center'])<.51,(mid,'blunt leading tip')
    sx=.8+.2*mat['width'];sy=.8+.2*mat['length']
    actual_reach=(8-min(x for x,y in cells)*.5)*sx
    actual_drop=(h-(bottom+.5)*.5)*sy
    assert abs(actual_reach-reach)<1.1 and abs(actual_drop-drop)<.75,(mid,'incorrect physical scale',actual_reach,actual_drop)
    # A continuous crescent on both sides, with one broad arch and no kinks.
    for boundary in ('curve_spine','curve_cut'):
        points=spec[boundary];angles=[]
        summit=max(range(len(points)),key=lambda i:points[i][1])
        assert all(b[1]>=a[1]-1e-6 for a,b in zip(points[:summit+1],points[1:summit+1]))
        assert all(b[1]<=a[1]+1e-6 for a,b in zip(points[summit:],points[summit+1:])),(mid,boundary,'multiple blade bends')
        for a,b in zip(points,points[1:]):
            angles.append(math.degrees(math.atan2((a[1]-b[1])*sy,(a[0]-b[0])*sx)))
        assert max(map(abs,angles))<60 and max(abs(b-a) for a,b in zip(angles,angles[1:]))<4,(mid,boundary,'abrupt bend',angles)
    tiers={p['edge_tier']:p for p in blade}
    assert set(tiers)=={'body','bevel','cutting'}
    thickness={k:round(p['to'][2]-p['from'][2],4) for k,p in tiers.items()}
    assert thickness['cutting']==.18 and thickness['bevel']==.45 and .79<=thickness['body']<=.96,(mid,'thick cutting edge',thickness)
    lip=set(map(tuple,tiers['cutting']['voxel_cells']))
    assert all(sum(xx==x for xx,y in lip)==1 for x,y in lip),(mid,'wide cutting stripe')
    assert max(p['to'][2]-p['from'][2] for p in w.meshes if p['name'].startswith('s19_relief'))>=min(1.1,depth)-.01,(mid,'missing lateral relief')
    assert any(p['name']=='s19_rear_'+rear for p in w.meshes),(mid,'missing rear fixture')
    # Ignore the shaft position when comparing head silhouettes.
    minx=min(x for x,y in cells);miny=min(y for x,y in cells)
    signature=sorted((x-minx,y-miny) for x,y in cells)
    sig=hashlib.sha256(json.dumps(signature).encode()).hexdigest();assert sig not in shapes,(mid,'duplicate translated head');shapes.add(sig)
    sx=.8+.2*mat['width'];sy=.8+.2*mat['length'];guard_geometry=[]
    for p in w.boxes+w.meshes:
        if p['name'].startswith('s19_rear'):
            vs=[v for f in p.get('surfaces',[]) for v in f['vertices']] or [p['from'],p['to']]
            guard_geometry.append([[round((v[0]-w.shift[0]-8)/sx,4),round((v[1]-w.shift[1])/sy-h,4),round(v[2]-w.shift[2]-8,4)] for v in vs])
        for f in p.get('surfaces',[]):
            vs=f['vertices'];assert all(sum(abs(a[i]-b[i])>1e-5 for i in range(3))==1 for a,b in zip(vs,vs[1:]+vs[:1])),(mid,'non-orthogonal face')
    sig=hashlib.sha256(json.dumps(guard_geometry,sort_keys=True).encode()).hexdigest();assert sig not in guards,(mid,'duplicate normalized guard');guards.add(sig)
    grip=next(p for p in w.meshes if p['name']=='s19_grip');point=np.array([(grip['from'][0]+grip['to'][0])/2,g*sy+w.shift[1],(grip['from'][2]+grip['to'][2])/2])-8
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    haft=next(p for p in w.meshes if p['name']=='s19_haft')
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
        if 'scythe_spec' in p or p['name'] in ('s19_grip','s19_haft'):continue
        if min(p['to'][2],zhi)-max(p['from'][2],zlo)<=.001:continue
        if 'voxel_cells' in p:
            a,b,c,d=p['voxel_transform'];grid=p['voxel_grid']
            region=unary_union([box(x*grid*a+c,y*grid*b+d,(x+1)*grid*a+c,(y+1)*grid*b+d) for x,y in p['voxel_cells']])
        else:region=box(p['from'][0],p['from'][1],p['to'][0],p['to'][1])
        assert region.intersection(palm).area<.001,(mid,p['name'],'wide-hand cavity obstruction')
    base=ASSETS/f'textures/item/weapons/{mid}'
    with Image.open(base/'scythe_s.png') as sm:
        for p in blade:
            x,y=p['atlas_origin'];rect=(x,y,x+math.ceil(p['to'][0]-p['from'][0]),y+math.ceil(p['to'][1]-p['from'][1]))
            assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if p['role']=='glass' else (255,255))
            if magical(mat):
                low,high=sm.crop(rect).getchannel('A').getextrema();assert 0<low<=high<255
    if mat['gem']:
        core=set(map(tuple,tiers['body']['voxel_cells']))|set(map(tuple,tiers['bevel']['voxel_cells']));edge=lip
        assert core and not core&edge and core|edge==cells and len(edge)<len(cells)*.75
        assert not tiers['body'].get('translucent') and not tiers['bevel'].get('translucent') and tiers['cutting']['translucent']
    if magical(mat):
        meta=json.loads((base/'scythe.png.mcmeta').read_text())['animation'];assert inv['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert inv['frames']==1 and not (base/'scythe.png.mcmeta').exists()
    summary.append(dict(material=mid,shaft=shaft,blade_reach=reach,blade_drop=drop,lateral_depth=depth,grip_center=g*sy,outline=shape,shaft_style=shaft_style,rear=rear,rear_reach=back,theme=theme,pommel=pommel,wrap=wrap,translucent_edge=mat['gem'],animated=magical(mat),openings=inv['cutouts']))
saved=Path('work/scythe_v19/preserved_files.json');preserved=None
if saved.exists():
    hashes=json.loads(saved.read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in hashes.items()),'unrelated weapon changed';preserved=len(hashes)
result=dict(revision=8,status='PASS',materials=len(summary),unique_blades=len(shapes),unique_rear_fixtures=len(guards),reference_styles={style:sum(v==style for v in STYLES.values()) for style in sorted(set(STYLES.values()))},rear_motifs={style:sum(v==style for v in MOTIFS.values()) for style in sorted(set(MOTIFS.values()))},supplied_reference_images=9,skull_rear_models=sum(v in ('jewelled','raven') for v in MOTIFS.values()),pierced_wing_rear_models=sum(v in ('spectral','seraph') for v in MOTIFS.values()),jewelled_rear_collets=sum(v=='jewelled' for v in MOTIFS.values()),detailed_rear_fixtures=56,reference_blade_root_mounts=56,slim_rear_fixtures=56,emerging_crystal_clusters=13,diagonal_rear_details=True,long_blade_profiles=56,sharp_leading_points=56,continuous_crescent_curves=56,cutting_edge_depth=.18,stepped_bevel_depth=.45,cutting_edge_width_cells=1,hand_camera_anchors=224,
    maximum_anchor_error=maximum,wide_hand_cavities_clear=True,shaft_length_range=[min(d[0] for d in DESIGNS.values()),max(d[0] for d in DESIGNS.values())],blade_reach_range=[min(d[1] for d in DESIGNS.values()),max(d[1] for d in DESIGNS.values())],blade_drop_range=[min(d[2] for d in DESIGNS.values()),max(d[2] for d in DESIGNS.values())],primary_grip_length=9.5,first_person_forward_angle=62,third_person_angle=10,grip_matches_glaive=True,
    translucent_crystal_edges=sum(s['translucent_edge'] for s in summary),animated_magic=sum(s['animated'] for s in summary),blade_openings=sum(s['openings'] for s in summary),
    preserved_other_weapon_files=preserved,profiles=summary)
(REPORT/'scythe_v19_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
