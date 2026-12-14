"""Thin layered shields, feather plates and supported astral/void mechanisms.

These are actual square-grid model details taken from the approved concept,
with no external bitmap pasted onto the weapon.
"""
import math
from weapon_mesh import Polygon,Point
from shapely.geometry import LineString,box
from shapely.ops import unary_union
from weapon_fantasy_v5 import voxel

def mount_details(w,core,h,r,crest,depth,spine):
    from scythe_v19 import magical,crystal_sprout
    mid=w.m['id'];idx=list(__import__('scythe_v19').DESIGNS).index(mid);first=len(w.meshes)+len(w.boxes)
    sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length']
    # The escutcheon is supported at the blade root, on both faces.
    q=min(core,key=lambda p:abs((p[0]+.5)*.5-(8-r*.035))+abs((p[1]+.5)*.5-(h+crest*.40)))
    x,y=(q[0]+.5)*.5,(q[1]+.5)*.5
    width=(2.35+(idx%3)*.18)/sx;height=min(6.5,4.5+crest*.2)/sy;dd=min(1.45,depth*.55+.55)
    shield=Polygon([(x-width/2,y-height*.35),(x,y-height*.60),(x+width/2,y-height*.35),(x+width/2,y+height*.38),(x+width*.3,y+height*.5),(x-width*.3,y+height*.5),(x-width/2,y+height*.38)])
    voxel(w,'s19_mount_shield',shield,'trim',dd,grid=.25)
    inner=shield.buffer(-.30,join_style=2)
    voxel(w,'s19_mount_panel',inner,'metal',dd+.16,grid=.25)
    # One readable symbol, framed rather than a large featureless block.
    patterns=[[(0,-1),(0,0),(0,1),(-1,0),(1,0)],[(0,-2),(0,-1),(0,0),(0,1),(-1,1),(1,1)],[(0,-1),(-1,0),(0,0),(1,0),(0,1),(1,2)]]
    symbol=unary_union([box(x+a*.30-.15,y+b*.38-.15,x+a*.30+.15,y+b*.38+.15) for a,b in patterns[idx%3]])
    role='rune' if magical(w.m) else 'gem' if w.m['gem'] else 'trim'
    for sign in (-1,1):
        voxel(w,'s19_mount_symbol',symbol,role,.12,z=8+sign*(dd/2+.12),grid=.25)
    for dy in (-height*.32,height*.30):
        w.c('s19_mount_collar',x,y+dy,width+.55,.25,'engraved',d=dd+.30)
        for dx in (-width*.40,width*.40):w.c('s19_mount_bolt',x+dx,y+dy-.08,.3,.3,'trim',d=dd+.40)
    # Thin overlapping feathers/plates repeat the diagonal structure in the concept.
    language=w.m.get('weapon_language','forge')
    wing=mid in ('mithril','ethereal_crystal','cobalt','stainless_steel','couragite')
    for j,t in enumerate((.12,.22,.32) if wing else (.10,.20)):
        p=spine[round(t*48)];length=(4.4-j*.65 if wing else 2.2+j*.25)/sx
        pts=[(p[0]+.6,p[1]-.6),(p[0]+.3,p[1]+.45),(p[0]-length,p[1]+1.2+j*.15),(p[0]-length*.68,p[1]+.20),(p[0]-length*.30,p[1]-.10)]
        voxel(w,'s19_mount_feather' if wing else 's19_mount_dorsal_plate',Polygon(pts),'metal' if j%2 else 'trim',.55+j*.08,grid=.25)
    if wing:
        from scythe_v19 import components
        from greatsword_v9 import extrude
        # Long feather-shaped overlays stay inside the blade and its openings.
        for j in range(3):
            t=.13+j*.08;p=spine[round(t*48)];end=spine[round((.58+j*.07)*48)]
            poly=Polygon([(p[0]+.6,p[1]-.35-j*.30),(p[0]+.3,p[1]-1.15-j*.30),(end[0],end[1]-.75),(end[0]+r*.13,end[1]+.35),(p[0]-r*.12,p[1]-.30-j*.30)])
            cs={q for q in core if poly.covers(Point((q[0]+.5)*.5,(q[1]+.5)*.5))}
            for group in components(cs):extrude(w,'s19_mount_feather_lamella',group,'trim' if j%2==0 else 'metal',1.05+j*.13)
    if w.m['gem']:
        for j,dx in enumerate((-.7,.65)):
            crystal_sprout(w,x+dx,y+height*.3,(dx*.8,4.5+j*1.5,(-1 if j else 1)*2),j,prefix='s19_mount_crystal_')
    w.scythe_mount_detail_count=len(w.meshes)+len(w.boxes)-first

def frame_details(w,cells,rear,br,rh,h,depth):
    from scythe_v19 import magical
    mid=w.m['id'];rd=max(.65,depth*.45);first=len(w.meshes)+len(w.boxes)
    def at(u,v):
        q=min(cells,key=lambda q:abs((q[0]+.5)*.5-(8+u*br))+abs((q[1]+.5)*.5-(h+2+v*rh)))
        return ((q[0]+.5)*.5,(q[1]+.5)*.5)
    if rear in ('orbit','eclipse','sun','crown'):
        cx=8+br*.57;cy=h+rh*.13+2
        radius=max(1.0,min(br,rh)*.22)
        ring=Polygon([(cx+radius*math.cos(j*math.pi/4),cy+radius*math.sin(j*math.pi/4)) for j in range(8)])
        if rear!='orbit':ring=ring.difference(ring.buffer(-.5,join_style=2))
        # Radial supports visibly connect the inner mechanism to the outer rim.
        for u,v in ((.22,.50),(.86,.42),(.84,-.20),(.28,-.20)):
            end=at(u,v)
            dx,dy=end[0]-cx,end[1]-cy;length=math.hypot(dx,dy)
            start=(cx,cy) if rear=='orbit' else (cx+dx/length*radius*.8,cy+dy/length*radius*.8)
            line=LineString([start,end]).buffer(.23,cap_style=2,join_style=2)
            voxel(w,'s19_rear_concept_spoke',line,'engraved',.5,grid=.25)
        if rear=='orbit':
            r=radius;points=[(0,r),(r*.28,r*.28),(r,0),(r*.28,-r*.28),(0,-r),(-r*.28,-r*.28),(-r,0),(-r*.28,r*.28)]
            ring=Polygon([(cx+x,cy+y) for x,y in points])
        voxel(w,'s19_rear_concept_core',ring,'rune' if magical(w.m) else 'trim',.7,grid=.25)
        for sign in (-1,1):
            # A second raised border gives the mechanism layered edges.
            border=ring.difference(ring.buffer(-.25,join_style=2))
            voxel(w,'s19_rear_concept_core_rim',border,'trim',.16,z=8+sign*.39,grid=.25)
    elif rear in ('hammer','bastion','stairs','cage'):
        # Fine diagonal straps, a small riveted plate and an inset seal.
        a=at(.18,.25);b=at(.82,-.10)
        voxel(w,'s19_rear_concept_brace',LineString([a,b]).buffer(.22,cap_style=2),'metal',rd+.12,grid=.25)
        x,y=at(.70,.23)
        w.c('s19_rear_concept_plate',x,y-.6,1.05,1.2,'engraved',d=rd+.22)
        for dx in (-.35,.35):w.c('s19_rear_concept_rivet',x+dx,y-.1,.25,.25,'trim',d=rd+.36)
    elif rear in ('jaw','wing','fork','anchor','bolt','roots'):
        # Layered tapering fins follow the existing counterweight and stay thin.
        for j in range(3):
            x,y=at(.33+j*.20,.30-j*.15);span=1.6+j*.30
            poly=Polygon([(x-.4,y-.35),(x+.1,y+.45),(x+span,y+.8-j*.5),(x+span*.65,y-.25),(x+.3,y-.5)])
            voxel(w,'s19_rear_concept_fin',poly,'metal' if j%2 else 'trim',.45+j*.08,grid=.25)
    w.scythe_rear_concept_parts=len(w.meshes)+len(w.boxes)-first
