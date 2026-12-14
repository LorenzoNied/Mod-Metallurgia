"""V10: pointed colossal crowns, individual hilts and protected grip clearance."""
from pathlib import Path
import json,math,hashlib
from generate_weapons import Weapon,materials,REPORT
from greatsword_v9 import DESIGNS
from greatsword_hilts_v10 import HILTS

snapshot=Path('work/greatsword_v10/blades.before.json')
before=json.loads(snapshot.read_text()) if snapshot.exists() else None
guard_signatures=set();hilt_signatures=set();retipped=extended=0
for mat in materials():
    mid=mat['id'];w=Weapon(mat,'greatsword').generate();length,h,width,*_=DESIGNS[mid]
    sx=.8+.2*mat['width'];sy=.8+.2*mat['length'];shift=w.shift
    blades=[p for p in w.meshes if 'greatsword_spec' in p];spec=blades[0]['greatsword_spec']
    cells=set().union(*(set(map(tuple,p['voxel_cells'])) for p in blades))
    if length>=50 or mid=='lead':
        retipped+=1;top=max(y for x,y in cells);row={x for x,y in cells if y==top}
        assert len(row)==1,(mid,'blunt colossal point')
        assert abs((next(iter(row))+.5)*.5-spec['tip_center'])<1e-6
        assert spec['tip_end']>spec['start']+length and spec['tip_end']-spec['tip_start']>=width
        rows={}
        for x,y in cells:
            if y*.5>=spec['tip_start']:rows.setdefault(y,set()).add(x)
        # Every row toward the crown shrinks inside the one below it; no hooks,
        # broad top cap or reverse step is allowed in the final tapered region.
        last=None
        for y,xs in sorted(rows.items()):
            if last is not None:assert xs<=last,(mid,'tip widens toward apex')
            last=xs
        if before:
            old=set(map(tuple,before[mid]['cells']));cut=spec['tip_start']
            assert {p for p in cells if (p[1]+.5)*.5<cut}=={p for p in old if (p[1]+.5)*.5<cut},(mid,'approved lower blade changed')
    elif before:assert cells==set(map(tuple,before[mid]['cells'])),(mid,'short blade changed')
    def signature(parts):
        geometry=[]
        for p in parts:
            vs=[v for f in p.get('surfaces',[]) for v in f['vertices']] or [p['from'],p['to']]
            geometry.append([[round((v[0]-shift[0]-8)/sx,4),round((v[1]-shift[1])/sy-h,4),round(v[2]-shift[2]-8,4)] for v in vs])
        return hashlib.sha256(json.dumps(geometry,sort_keys=True).encode()).hexdigest()
    guards=[p for p in w.boxes+w.meshes if p['name'].startswith('g9_guard_v10')]
    sig=signature(guards);assert sig not in guard_signatures,(mid,'duplicate normalized guard');guard_signatures.add(sig)
    hilts=[p for p in w.boxes+w.meshes if 'greatsword_spec' not in p and 'graft' not in p['name']]
    sig=signature(hilts);assert sig not in hilt_signatures,(mid,'duplicate normalized hilt');hilt_signatures.add(sig)
    # A narrow box surrounding the actual hand anchor must contain only the
    # grip. Large roots and side arms can extend below the guard at the sides.
    palm_y=((h-3.5)*sy+shift[1],(h-1)*sy+shift[1])
    for p in hilts:
        if p['name']=='g9_grip':continue
        # Test actual voxel cells for meshes, not a crescent's large empty bbox.
        rectangles=[]
        if 'voxel_cells' in p:
            a,b,c,d=p['voxel_transform'];g=p['voxel_grid']
            rectangles=[(x*g*a+c,y*g*b+d,(x+1)*g*a+c,(y+1)*g*b+d) for x,y in p['voxel_cells']]
        else:rectangles=[(p['from'][0],p['from'][1],p['to'][0],p['to'][1])]
        for x,y,X,Y in rectangles:
            assert not (min(X,8+shift[0]+.8*sx)>max(x,8+shift[0]-.8*sx)+.001 and min(Y,palm_y[1])>max(y,palm_y[0])+.001),(mid,p['name'],'palm obstruction')
    grafts=[p for p in w.meshes if 'graft' in p['name']]
    if HILTS[mid][-1]:
        assert grafts,(mid,'missing blade-root details');extended+=1
        assert max(p['to'][1] for p in grafts)>(h+4)*sy+shift[1]
result=dict(status='PASS',unique_guards=len(guard_signatures),unique_hilts=len(hilt_signatures),
    sharper_centered_colossal_tips=retipped,blade_root_ornaments=extended,palm_clear=True,
    unchanged_lower_blades=bool(before),short_blades_preserved=bool(before),
    reference='User annotated colossal sword screenshot; square Minecraft geometry')
(REPORT/'greatsword_v10_details_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8')
print(json.dumps(result,indent=2))
