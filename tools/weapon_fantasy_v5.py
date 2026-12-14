"""V5: a Minecraft voxel armory, authored on a square grid.

No bevels, smoothed ribbons or round grips. The broad faces and the walls of
the pierced glyphs are orthogonal prisms. Ore profiles change actual outlines,
guard architecture, cutouts and proportions, as well as the existing palettes.
"""
import math
from collections import defaultdict
from weapon_fantasy_v3 import BY_ID
from weapon_mesh import Polygon, Point


def voxel(w, name, points, role='blade', depth=1, z=8, glyphs=False,
          split=False, grid=1):
    """Rasterize the silhouette before extrusion; snapping vertices isn't enough.

    Scan-convert at texel centers, carve whole texels, merge adjacent row runs,
    and emit flat front/back quads plus the perimeter and real hole walls.
    """
    region=points if hasattr(points,'geom_type') else Polygon(points)
    if not region.is_valid:region=region.buffer(0)
    if region.is_empty:return
    cells=set();lo=region.bounds
    for iy in range(math.floor(lo[1]/grid),math.ceil(lo[3]/grid)):
        for ix in range(math.floor(lo[0]/grid),math.ceil(lo[2]/grid)):
            if region.covers(Point((ix+.5)*grid,(iy+.5)*grid)):cells.add((ix,iy))
    if not cells:return
    # A one-pixel diagonal turn must have an elbow, rather than two cubes
    # touching only at an edge. Join raster islands before any holes are cut.
    remaining=set(cells);groups=[]
    while remaining:
        group={min(remaining)};remaining.difference_update(group);stack=list(group)
        while stack:
            x,y=stack.pop()
            for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                if n in remaining:remaining.remove(n);group.add(n);stack.append(n)
        groups.append(group)
    groups.sort(key=lambda a:(-len(a),min(a)))
    connected=groups[0]
    for group in groups[1:]:
        _,a,b=min((abs(a[0]-b[0])+abs(a[1]-b[1]),a,b) for a in connected for b in group)
        x,y=a
        while (x,y)!=b:
            candidates=[]
            if x!=b[0]:candidates.append((x+(1 if b[0]>x else -1),y))
            if y!=b[1]:candidates.append((x,y+(1 if b[1]>y else -1)))
            x,y=min(candidates,key=lambda p:(region.distance(Point((p[0]+.5)*grid,(p[1]+.5)*grid)),p))
            cells.add((x,y));connected.add((x,y))
        connected.update(group)
    vertical=(lo[3]-lo[1])>(lo[2]-lo[0])
    cut_count=0
    def carve(hole):
        nonlocal cut_count
        # A complete solid pixel rim must remain on all four sides.
        rim={(x+dx,y+dy) for x,y in hole for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))}-hole
        if hole and hole<=cells and rim<=cells:
            candidate=cells-hole
            seen={min(candidate)};stack=list(seen)
            while stack:
                x,y=stack.pop()
                for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                    if n in candidate and n not in seen:seen.add(n);stack.append(n)
            if len(seen)!=len(candidate):return False
            cells.difference_update(hole);cut_count+=1;return True
        return False
    axis=1 if vertical else 0
    rows=defaultdict(list)
    for x,y in cells:rows[(x,y)[axis]].append((x,y)[1-axis])
    keys=sorted(rows)
    if glyphs:
        count=3 if w.epic else 2
        for i in range(count):
            t=(.19,.32,.87)[i] if split else .25+i*.19
            a=keys[min(len(keys)-1,int(len(keys)*t))]
            cross=sorted(rows[a]);b=cross[len(cross)//2]
            mode=(w.index+i)%4
            # Square, vertical gate, stepped L, or cruciform rune.
            shape=([(0,0)] if len(cross)<5 else
                   [(0,0),(0,1)] if mode==0 else
                   [(0,0),(1,0),(0,1)] if mode==1 else
                   [(0,-1),(0,0),(0,1),(-1,0),(1,0)] if mode==2 and len(cross)>=7 else
                   [(0,0),(1,0),(0,1),(1,1)])
            hole={(b+dx,a+dy) if vertical else (a+dy,b+dx) for dx,dy in shape}
            carve(hole)
    if split and len(keys)>14:
        # Two slotted channels with solid bridges: connected blade halves.
        for low,high in ((.46,.60),(.68,.81)):
            slot=set()
            for a in keys[int(len(keys)*low):int(len(keys)*high)]:
                cross=sorted(rows[a]);b=cross[len(cross)//2]
                slot.add((b,a) if vertical else (a,b))
            carve(slot)
    rows=defaultdict(list)
    for x,y in cells:rows[y].append(x)
    active={};rects=[]
    for y in range(min(rows),max(rows)+2):
        xs=sorted(rows[y]);runs=[]
        for x in xs:
            if runs and runs[-1][1]==x:runs[-1]=(runs[-1][0],x+1)
            else:runs.append((x,x+1))
        nxt={}
        for run in runs:
            start=active.pop(run,y);nxt[run]=start
        rects.extend((a,start,b,y) for (a,b),start in active.items())
        active=nxt
    surfaces=[];front=z-depth/2;back=z+depth/2
    for x0,y0,x1,y1 in rects:
        x0,y0,x1,y1=[q*grid for q in (x0,y0,x1,y1)]
        surfaces.append(dict(side='north',vertices=[[x0,y0,front],[x0,y1,front],[x1,y1,front],[x1,y0,front]]))
        surfaces.append(dict(side='south',vertices=[[x0,y0,back],[x1,y0,back],[x1,y1,back],[x0,y1,back]]))
    # Boundary only: avoid emitting the internal faces of adjacent voxels.
    edges=[]
    for x,y in sorted(cells):
        if (x,y-1) not in cells:edges.append(((x,y),(x+1,y)))
        if (x+1,y) not in cells:edges.append(((x+1,y),(x+1,y+1)))
        if (x,y+1) not in cells:edges.append(((x+1,y+1),(x,y+1)))
        if (x-1,y) not in cells:edges.append(((x,y+1),(x,y)))
    for a,b in edges:
        ax,ay=a[0]*grid,a[1]*grid;bx,by=b[0]*grid,b[1]*grid
        surfaces.append(dict(side='edge',vertices=[[ax,ay,front],[bx,by,front],[bx,by,back],[ax,ay,back]]))
    x0=min(x for x,y in cells)*grid;y0=min(y for x,y in cells)*grid
    x1=(max(x for x,y in cells)+1)*grid;y1=(max(y for x,y in cells)+1)*grid
    w.meshes.append(dict(name=name,role=role,moving=False,cutouts=cut_count,
                         **{'from':[x0,y0,front],'to':[x1,y1,back]},surfaces=surfaces,
                         voxel_grid=grid,voxel_cells=sorted(cells)))


def plate(w,name,x,y,width,height,role='metal',depth=1,z=8):
    voxel(w,name,[(x-width/2,y),(x+width/2,y),(x+width/2,y+height),(x-width/2,y+height)],role,depth,z,grid=.5)


def line(w,name,points,width=1,role='trim',depth=.5,z=8,grid=.5):
    # Square path cells have overlapping area even at a stepped corner.
    from weapon_mesh import LineString
    region=LineString(points).buffer(width/2,cap_style=3,join_style=2)
    voxel(w,name,region,role,depth,z,grid=grid)


def frame(w,name,x,y,width,height,thickness=1,role='trim',depth=1,z=8):
    a=Polygon([(x-width/2,y-height/2),(x+width/2,y-height/2),
               (x+width/2,y+height/2),(x-width/2,y+height/2)])
    b=Polygon([(x-width/2+thickness,y-height/2+thickness),(x+width/2-thickness,y-height/2+thickness),
               (x+width/2-thickness,y+height/2-thickness),(x-width/2+thickness,y+height/2-thickness)])
    voxel(w,name,a.difference(b),role,depth,z,grid=.5)


def grip(w,height=6,pole=False):
    # One narrow rectangular hand zone, no nested sleeves or raised wraps.
    w.hilt=height
    w.c('v5_grip',8,0,1.25,height,'binding',d=1)
    w.c('v5_pommel',8,-.5,1.75,.75,'trim',d=1.25)
    w.c('v5_ferrule',8,height-.5,1.75,.75,'engraved',d=1.25)
    if pole:
        w.c('v5_haft_inlay',8,height*.68,.5,height*.22,'wood',z=7.45,d=.12)


def guard(w,y,span=7,katana=False,basket=False):
    span=round(span*2)/2;a=w.arch;v=w.variant
    if katana:
        # A square sukashi tsuba with an open middle and a physical habaki.
        frame(w,'v5_tsuba',8,y,4.5+(v%2)*.5,2.5,.5,'trim',.75)
        w.c('v5_habaki',8,y+.5,2.25,1,'engraved',d=1)
        return
    w.c('v5_guard_cross',8,y,span,.75,'trim',d=1.25)
    if basket:
        frame(w,'v5_knuckle_guard',8+span/2-1,y-1.75,2.5,4.5,.5,'engraved',.75)
    elif a in ('forge','citadel'):
        for s in (-1,1):
            w.c('v5_square_quillon',8+s*(span/2-.5),y-.5,1,1.5+(v%2)*.5,'metal',d=1.25)
    elif a in ('dragon','winter','storm'):
        for s in (-1,1):
            line(w,'v5_fang_quillon',[(8+s*(span/2-1),y+.5),(8+s*(span/2+.5),y+1.5),(8+s*(span/2+1),y+3)],1,'trim',1)
    elif a=='ritual':
        w.c('v5_torii_roof',8,y+1,span+1,.75,'trim',d=1)
        for s in (-1,1):w.c('v5_torii_pillar',8+s*(span/2-1),y-1,.75,2,'engraved',d=1)
    elif a in ('moon','tide'):
        for s in (-1,1):line(w,'v5_crescent_quillon',[(8+s*2,y),(8+s*(span/2),y-1),(8+s*(span/2+1),y+1)],.75,'trim',1)
    else:
        for s in (-1,1):w.c('v5_crown_tooth',8+s*(span/2-1),y+.5,1,1.5,'trim',d=1)
    if w.epic or w.m['gem']:
        w.c('v5_guard_signet',8,y+.75,1,1,'gem' if w.m['gem'] else 'rune',z=7.1,d=.25)


def blade_points(w,y,length,width,x=8,sign=1,katana=False,needle=False):
    shape=w.m['shape'];a=w.arch;v=w.variant;left=[];right=[]
    bend={'forge':0,'relic':.5,'citadel':0,'dragon':-2,'moon':3,'winter':-1,
          'tide':2,'storm':-1,'celestial':1,'solar':0,'ritual':2}[a]
    if katana:bend=3+(v%3)
    for i in range(13):
        t=i/12
        center=x+bend*t*t
        taper=1-.32*t
        if shape in ('leaf','diamond','seraph','radiant'):taper=.72+.42*math.sin(t*math.pi)
        elif shape in ('cleaver','terrace'):taper=1.12-.16*int(t*3)
        elif shape in ('taper','forked','prism'):taper=1-.48*t
        elif shape in ('serrated','fang','flame'):taper=.96+(.16 if i%3==0 else -.05)
        elif shape in ('wave','broken'):center+=.8*math.sin(t*math.pi*3)
        if needle:taper=1-.65*t
        if katana:taper=.94-.18*t
        # The final 20% makes a pointed staircase, not a rounded nib.
        if t>.80:taper*=max(.10,(1-t)/.20)
        half=max(.6,width*taper/2)
        left.append((center-half,y+sign*length*t));right.append((center+half,y+sign*length*t))
    return left+right[::-1]


def sword(w):
    k=w.kind;m=w.m;kat=k=='katana';two=k=='double_blade'
    h={'longsword':6,'greatsword':9,'katana':8,'rapier':6,'dagger':4,'stiletto':4,
       'throwing_knife':3,'double_blade':8}[k]
    # Identity comes from authored silhouette + real ore proportions.
    length=round({'longsword':35,'greatsword':43,'katana':39,'rapier':35,'dagger':18,
                  'stiletto':18,'throwing_knife':14,'double_blade':26}[k]*(.76+.24*m['length'])*2)/2
    width={'longsword':5,'greatsword':8,'katana':3,'rapier':2,'dagger':4,'stiletto':2,
           'throwing_knife':2.5,'double_blade':5}[k]*(.64+.36*m['width'])
    grip(w,h)
    if k!='throwing_knife':guard(w,h-.5,9 if k=='greatsword' else 6 if k in ('dagger','stiletto') else 7,kat,k=='rapier')
    start=h+.5
    role='crystal_blade' if m['gem'] else 'blade'
    split=m['shape'] in ('forked','broken','prism') or (k=='greatsword' and w.arch in ('citadel','celestial','ritual'))
    voxel(w,'v5_'+k+'_blade',blade_points(w,start,length,width,katana=kat,needle=k in ('rapier','stiletto')),role,
          1.5 if k=='greatsword' else 1,glyphs=k not in ('rapier','stiletto','throwing_knife'),split=split)
    # Broad enough to read as a groove at native density, kept away from cut glyphs.
    if k in ('longsword','greatsword','katana','double_blade'):
        x=round((8-width*.28)*2)/2
        line(w,'v5_blade_midrib',[(x,start+2),(x,start+length*.17)],.5,'engraved',.12,z=7.43 if k!='greatsword' else 7.18)
    if two:
        guard(w,-.5,7)
        voxel(w,'v5_reverse_blade',blade_points(w,-1,length*.84,width,sign=-1),role,1,glyphs=True,split=split)
    if m['crystal']:
        # Connected voxel shoulders + one small suspended cube clear of the hand.
        for s in (-1,1):
            plate(w,'v5_crystal_shoulder',8+s*(width/2+.5),start+2,1,2+(w.variant%3),'crystal_blade',.75)
        w.c('v5_orbiting_signet',8+width/2+1.5,start+6,1,1,'rune',d=.75,moving=True)


def scythe(w):
    # Long haft + broad heel + a deep downward swept point. One solid silhouette.
    a=w.arch;v=w.variant;m=w.m
    h=round(34*(.82+.18*m['length'])*2)/2;grip(w,10,True)
    w.c('v5_scythe_haft',8,9,1.25,h-9,'wood',d=1)
    for yy in (h*.52,h-2):w.c('v5_haft_band',8,yy,1.75,.75,'trim',d=1.25)
    reach=round((24 if a in ('forge','winter','ritual') else 28)*(.75+.25*m['width']))
    drop={'forge':9,'relic':11,'citadel':8,'dragon':14,'moon':15,'winter':12,
          'tide':13,'storm':10,'celestial':12,'solar':11,'ritual':10}[a]
    root=8;tip=8-reach;yy=h+1
    pts=[(root+1,yy-2),(root+1,yy+3),(root-3,yy+6),(root-10,yy+8),
         (tip+5,yy+7),(tip+1,yy+3),(tip-1,yy-drop),
         (tip+3,yy-drop+5),(tip+6,yy-1),(root-11,yy+2),(root-5,yy+2),(root-2,yy-1)]
    if a=='citadel':pts[3]=(root-10,yy+7);pts[4]=(tip+5,yy+7)
    if a=='winter':pts[5]=(tip,yy+2);pts[6]=(tip-3,yy-drop)
    if a=='dragon':pts[3]=(root-10,yy+10)
    voxel(w,'v5_reaper_blade',pts,'crystal_blade' if m['gem'] else 'blade',1.25,glyphs=True,
          split=a in ('winter','celestial','moon') and m['rank']>=5)
    w.c('v5_reaper_socket',8,h-1,2.5,5,'engraved',d=1.75)
    # Rear spike balances the crescent. Neither piece intersects the palm.
    voxel(w,'v5_reaper_rear_spike',[(9,yy+2),(14+v*.3,yy+2),(12,yy-1),(9,yy)],'metal',1)
    if a in ('dragon','storm','winter'):
        voxel(w,'v5_reaper_spine_fang',[(0,yy+5),(-1,yy+10),(-4,yy+6)],'trim',1)
    if w.epic:
        w.c('v5_reaper_signet',5,h+4,1,1,'gem' if m['gem'] else 'rune',z=7.2,d=.25)


def polearm(w):
    k=w.kind;m=w.m;a=w.arch;v=w.variant
    h=round({'pike':29,'halberd':26,'glaive':25,'lance':24,'trident':25}[k]*(.83+.17*m['length'])*2)/2
    grip(w,10,True);w.c('v5_long_haft',8,9,1.25,h-8,'wood',d=1)
    w.c('v5_pole_socket',8,h-1,2,3,'engraved',d=1.5)
    for yy in (h*.54,h-3):w.c('v5_haft_collar',8,yy,1.75,.5,'trim',d=1.25)
    y=h+1;role='crystal_blade' if m['gem'] else 'blade'
    if k in ('pike','lance'):
        length=round((23 if k=='lance' else 19)*(.8+.2*m['length']))
        width=(6 if k=='lance' else 5)*(.75+.25*m['width'])
        voxel(w,'v5_'+k+'_point',blade_points(w,y,length,width,needle=True),role,1.5 if k=='lance' else 1,glyphs=k=='pike',split=m['shape']=='forked')
        if k=='lance':
            # Square stepped vamplate and long four-sided point.
            plate(w,'v5_lance_guard',8,h-3,8,1,'trim',2)
            plate(w,'v5_lance_guard_step',8,h-2,5,1,'metal',1.5)
    elif k=='glaive':
        width=5*(.65+.35*m['width']);ln=26*(.8+.2*m['length'])
        voxel(w,'v5_glaive_blade',blade_points(w,y,ln,width,katana=True),role,1,glyphs=True,split=m['shape'] in ('forked','prism','broken'))
    elif k=='halberd':
        voxel(w,'v5_halberd_spear',blade_points(w,y,17+v*.25,3,needle=True),role,1)
        voxel(w,'v5_halberd_axe_blade',[(8,y+3),(3,y+8),(-3,y+9),(-8,y+6),(-10,y-2),(-7,y-5),(-4,y),(1,y+2),(8,y)],role,1.25,glyphs=True)
        voxel(w,'v5_halberd_beak',[(8,y+3),(15,y+7),(18,y+4),(12,y+1),(8,y)],'metal',1)
    else:
        line(w,'v5_trident_crossbar',[(2,y+3),(3,y),(13,y),(14,y+3)],1.5,'trim',1.25)
        for s in (-1,0,1):
            x=8+s*5;ln=(18 if s==0 else 12)+v*.25
            pts=[(x-1.5,y),(x-1.5,y+ln-3),(x,y+ln),(x+1.5,y+ln-3),(x+1.5,y)]
            voxel(w,'v5_trident_tine',pts,role,1)
        if m['id']=='topaz':
            for s in (-1,1):voxel(w,'v5_falcon_tine_barb',[(8+s,y+4),(8+s*4,y+8),(8+s,y+7)],'crystal_blade',.75)
    if w.m['crystal']:w.c('v5_pole_signet',8,h+2,1,1,'rune',z=7.15,d=.25)


def axe(w):
    small=w.kind=='throwing_axe';a=w.arch;v=w.variant;m=w.m
    h=8 if small else 23;h+=v*.25;grip(w,h,True);y=h+2
    r=(6 if small else 12)*(.72+.28*m['width']);rh=4 if small else 9
    pts=[(8,y-2),(8-r*.4,y-1),(8-r*.8,y-rh),(8-r-1,y-rh+2),
         (8-r-2,y+rh-2),(8-r*.6,y+rh),(8-r*.4,y+3),(8,y+2)]
    role='crystal_blade' if m['gem'] else 'blade'
    voxel(w,'v5_axe_blade',pts,role,1.25,glyphs=not small,split=not small and m['shape'] in ('forked','broken'))
    w.c('v5_axe_socket',8,y-3,2.5,7 if not small else 5,'engraved',d=1.75)
    if not small and a in ('citadel','dragon','solar'):
        voxel(w,'v5_reverse_axe_blade',[(16-x,yy) for x,yy in pts],role,1.25,glyphs=True)
    else:
        plate(w,'v5_axe_poll',10,y-1,3,2,'metal',1.75)


def hammer(w):
    thunder=w.kind=='thunder_hammer';a=w.arch;v=w.variant;m=w.m
    h=22+(v%3)*.5;grip(w,h,True);y=h-1
    span=round((17 if thunder else 14)*(.74+.26*m['width'])*2)/2;hh=8 if thunder else 7
    if thunder:
        # The window is actually empty, including at the back of the head.
        plate(w,'v5_thunder_top',8,y+hh,span,1.5,'metal',5)
        plate(w,'v5_thunder_bottom',8,y,span,1.5,'metal',5)
        for s in (-1,1):plate(w,'v5_thunder_post',8+s*(span/2-1),y+1,2,hh,'engraved',5)
        w.c('v5_thunder_core',8,y+3,3,3,'glass' if m['gem'] else 'rune',d=3,moving=True)
    else:
        plate(w,'v5_hammer_body',8,y,span-3,hh,'metal',5)
        for s in (-1,1):plate(w,'v5_striking_face',8+s*(span/2-1),y-.5,2,hh+1,'trim',6)
        if a in ('dragon','winter'):
            voxel(w,'v5_hammer_crown',[(2,y+hh),(3,y+hh+4),(6,y+hh),(10,y+hh),(13,y+hh+4),(14,y+hh)],'blade',1)
        if w.epic:w.c('v5_hammer_sigil',8,y+2,2,2,'rune',z=5.3,d=.25)
    if m['id']=='topaz':
        voxel(w,'v5_falcon_hammer_crest',[(5,y+4),(8,y+2),(11,y+4),(8,y+3)],'gem',.5,z=5)


def mace(w):
    flail=w.kind=='flail';a=w.arch;v=w.variant;m=w.m
    grip(w,14 if flail else 18,True)
    if flail:
        # Connected alternating square chain links, with the ball clear of the grip.
        pts=[(8,14.5),(10.5,17),(13,19),(16,19),(19,17)]
        for i,(x,y) in enumerate(pts):
            frame(w,'v5_chain_link',x,y,2.5,3,.5,'trim',.5 if i%2==0 else 1.5)
        x,y=20,12
    else:x,y=8,23
    radius=4+(.25*(v%3));plate(w,'v5_mace_core',x,y-radius,5,radius*2,'metal',5)
    for s in (-1,1):
        pts=[(x+s*1.5,y-radius-1),(x+s*(radius+1),y-radius+1),(x+s*(radius+2),y),
             (x+s*(radius+1),y+radius-1),(x+s*1.5,y+radius+1)]
        voxel(w,'v5_mace_flange',pts,'crystal_blade' if m['gem'] else 'blade',1.5)
        plate(w,'v5_mace_depth_flange',x,y-radius,1.5,radius*2,'blade',2,z=8+s*3)
    if w.epic:w.c('v5_mace_core_glyph',x,y-1,1.5,2,'rune',z=5.2,d=.25)
    if m['id']=='topaz':
        voxel(w,'v5_falcon_mace_crown',[(x-3,y+radius-1),(x,y+radius+4),(x+3,y+radius-1)],'crystal_blade',1)


def bow(w):
    m=w.m;a=w.arch;v=w.variant;p=max(0,(w.draw-1)/7);grip(w,6)
    extent=24*(.85+.15*m['length'])
    endx=11+(v%3)*.5+4*p
    tips=[]
    for s in (-1,1):
        pts=[(8,3+s*2),(5,3+s*6),(3,3+s*11),(4+p,3+s*17),
             (7+3*p,3+s*(extent-3*p)),(endx,3+s*(extent+4-3*p))]
        tips.append(pts[-1])
        line(w,'v5_bow_limb',pts,2,'crystal_blade' if m['gem'] else 'metal',1.25,grid=1)
        if a in ('dragon','winter','celestial'):
            voxel(w,'v5_bow_fin',[(4,3+s*12),(-1,3+s*14),(3,3+s*18)],'trim',.75)
        if m['id']=='topaz':
            voxel(w,'v5_falcon_bow_fin',[(4,3+s*14),(-1,3+s*17),(5,3+s*20)],'crystal_blade',.75)
        plate(w,'v5_limb_wrap',5,3+s*7,2,1,'binding',1.5)
    nock=(11+9*p,3)
    line(w,'v5_bowstring',[tips[0],nock,tips[1]],.5,'ivory',.5,z=7,grid=.5)
    if w.draw:
        x=nock[0]
        # Keep the shaft name/end semantics required by fit_bow_first.
        w.box('nocked_arrow_shaft',[x-30,2.75,6.2],[x,3.25,6.7],'wood')
        voxel(w,'v5_nocked_arrowhead',[(x-32,3),(x-27,1),(x-28,3),(x-27,5)],'blade',.5,z=6.5)
        for s in (-1,1):voxel(w,'v5_nocked_fletch',[(x-5,3),(x-1,3+s*2),(x,3+s*2),(x-2,3)],'ivory',.5,z=6.5)


def crossbow(w):
    m=w.m;v=w.variant;p=max(0,(w.draw-1)/2)
    grip(w,6);w.c('v5_crossbow_stock',8,5,2,14+(v%3)*.5,'wood',d=2)
    w.c('v5_crossbow_rail',8,6,1,16,'metal',z=6.5,d=.75)
    frame(w,'v5_trigger_guard',8,3,4,4,.5,'trim',.5,z=9.5)
    tips=[]
    for s in (-1,1):
        pts=[(8,15),(8+s*5,17-p),(8+s*10,16-p),(8+s*14,13-2*p)]
        line(w,'v5_crossbow_limb',pts,2,'crystal_blade' if m['gem'] else 'metal',1.5,grid=1);tips.append(pts[-1])
        if m['id']=='topaz':
            voxel(w,'v5_falcon_crossbow_fin',[(8+s*7,16-p),(8+s*11,21-p),(8+s*11,15-p)],'crystal_blade',1)
    line(w,'v5_crossbow_string',[tips[0],(8,12-6*p),tips[1]],.5,'ivory',.5,z=6,grid=.5)
    if w.kind in ('crossbow_arrow','crossbow_firework'):
        w.c('v5_loaded_bolt',8,9,.5,14,'wood',z=5.5,d=.5)
        if w.kind=='crossbow_arrow':voxel(w,'v5_loaded_bolt_head',[(7,21),(8,25),(9,21)],'blade',.5,z=5.5)
        else:
            w.c('v5_loaded_rocket_body',8,16,2,6,'cloth',z=5.5,d=2)
            w.c('v5_loaded_rocket_cap',8,22,2.5,1,'rune',z=5.5,d=2.5)


def chakram(w):
    a=w.arch;v=w.variant;m=w.m;r=7+(v%3)*.5
    # Squared annulus with an unmistakable central opening.
    outer=[(8-r+2,8-r),(8+r-2,8-r),(8+r,8-r+2),(8+r,8+r-2),
           (8+r-2,8+r),(8-r+2,8+r),(8-r,8+r-2),(8-r,8-r+2)]
    inner=Polygon([(4,4),(12,4),(12,12),(4,12)])
    region=Polygon(outer).difference(inner)
    voxel(w,'v5_chakram_ring',region,'crystal_blade' if m['gem'] else 'blade',1)
    for i in range(4 if a in ('forge','citadel','solar') else 6):
        t=i*math.tau/(4 if a in ('forge','citadel','solar') else 6)
        x=8+math.cos(t)*r;y=8+math.sin(t)*r
        voxel(w,'v5_chakram_tooth',[(x-1,y-1),(x+math.cos(t)*4,y+math.sin(t)*4),(x+2,y+2)],'blade',1)
    plate(w,'v5_chakram_grip',8,1,1.25,5,'binding',1.25)
    w.hilt=5


def claws(w):
    grip(w,5);v=w.variant;m=w.m
    w.c('v5_claw_handplate',8,4,7,2,'engraved',d=2)
    for i,x in enumerate((5,8,11)):
        length=(16 if i==1 else 13)+v*.25
        voxel(w,'v5_claw_blade',[(x-1,5),(x-1,10),(x,10+length*.6),
              (x+2,5+length),(x+2,10+length*.5),(x+1,8),(x+1,5)],'crystal_blade' if m['gem'] else 'blade',.75)


def anchor(w):
    v=w.variant;m=w.m;h=24+v*.25;grip(w,11,True)
    plate(w,'v5_anchor_shank',8,10,2,h-6,'metal',2)
    frame(w,'v5_anchor_eye',8,h+7,5,5,1,'trim',1.5)
    plate(w,'v5_anchor_crossbar',8,h,17,1.5,'trim',2)
    for s in (-1,1):
        pts=[(8,h-12),(8+s*5,h-10),(8+s*11,h-5),(8+s*12,h+1),
             (8+s*8,h-1),(8+s*7,h-5),(8+s*3,h-7)]
        voxel(w,'v5_anchor_fluke',pts,'crystal_blade' if m['gem'] else 'blade',1.5,glyphs=True)


def scepter(w):
    v=w.variant;m=w.m;grip(w,10,True);h=30+(v%3)
    w.c('v5_scepter_haft',8,9,1.25,h-10,'metal',d=1)
    frame(w,'v5_scepter_relic',8,h+3,9,10,1,'trim',1.5)
    if w.arch in ('dragon','winter','storm'):
        for s in (-1,1):voxel(w,'v5_scepter_fang',[(8+s*3,h),(8+s*6,h+9),(8+s*2,h+7)],'crystal_blade',1)
    w.c('v5_scepter_core',8,h+1,3,4,'glass' if m['gem'] else 'gem',d=2,moving=True)
    w.c('v5_scepter_light',8,h+2,1,2,'rune',z=6.8,d=.25,moving=True)


def arrow(w):
    v=w.variant;m=w.m;w.hilt=2
    ln=24+v*.25+(m['length']-1)*3
    w.c('v5_arrow_shaft',8,0,.75,ln,'wood',d=.75)
    for s in (-1,1):
        voxel(w,'v5_arrow_feather',[(8,1),(8+s*3,2),(8+s*3,5),(8,7)],'ivory',.5)
    voxel(w,'v5_arrow_point',blade_points(w,ln-1,7,3+(.5 if m['width']>1.2 else 0),needle=True),
          'crystal_blade' if m['gem'] else 'blade',.75)


def build(w):
    from tool_fantasy_v45 import is_tool,build as build_tool
    if is_tool(w.kind):
        build_tool(w)
        return True
    if w.kind=='shield':
        from fusion_weapons_v57 import FUSIONS
        if w.m['id'] in FUSIONS:
            from fusion_shields_v59 import build as build_fusion_shield
            build_fusion_shield(w)
            return True
        from shield_v37 import build as build_shield
        build_shield(w)
        return True
    w.arch,w.variant=BY_ID[w.m['id']]
    # A deterministic explicit material index chooses glyphs, never random noise.
    w.index=list(BY_ID).index(w.m['id']);w.m['weapon_language']=w.arch
    k=w.kind
    if k=='katana':
        from katana_v6 import build as build_katana
        build_katana(w)
    elif k=='greatsword':
        from greatsword_v9 import build as build_greatsword
        build_greatsword(w)
    elif k=='longsword':
        from longsword_v11 import build as build_longsword
        build_longsword(w)
    elif k=='rapier':
        from rapier_v12 import build as build_rapier
        build_rapier(w)
    elif k=='dagger':
        from dagger_v13 import build as build_dagger
        build_dagger(w)
    elif k=='stiletto':
        from stiletto_v14 import build as build_stiletto
        build_stiletto(w)
    elif k=='double_blade':
        from double_blade_v26 import build as build_twinblade
        build_twinblade(w)
    elif k=='cleaver':
        from cleaver_v43 import build as build_cleaver
        build_cleaver(w)
    elif k=='throwing_knife':sword(w)
    elif k=='scythe':
        from scythe_v19 import build as build_scythe
        build_scythe(w)
    elif k=='pike':
        from pike_v15 import build as build_pike
        build_pike(w)
    elif k=='halberd':
        from halberd_v16 import build as build_halberd
        build_halberd(w)
    elif k=='glaive':
        from glaive_v17 import build as build_glaive
        build_glaive(w)
    elif k=='trident':
        from trident_v23 import build as build_trident
        build_trident(w)
    elif k=='lance':
        from lance_v27 import build as build_lance
        build_lance(w)
    elif k=='war_axe':
        from war_axe_v25 import build as build_war_axe
        build_war_axe(w)
    elif k=='throwing_axe':axe(w)
    elif k=='warhammer':
        from warhammer_v24 import build as build_hammer
        build_hammer(w)
    elif k=='thunder_hammer':hammer(w)
    elif k=='flanged_mace':
        from mace_v18 import build as build_mace
        build_mace(w)
    elif k=='flail':mace(w)
    elif k=='bow':
        from bow_v29 import build as build_bow
        build_bow(w)
    elif k.startswith('crossbow'):
        from crossbow_v40 import build as build_crossbow
        build_crossbow(w)
    elif k=='chakram':chakram(w)
    elif k=='claws':claws(w)
    elif k=='anchor':anchor(w)
    elif k=='scepter':
        from scepter_v42 import build as build_scepter
        build_scepter(w)
    elif k=='arrow':
        from arrow_v39 import build as build_arrow
        build_arrow(w)
    else:raise ValueError('Unsupported V5 weapon: '+k)
    if not k.startswith('crossbow') and k not in ('katana','greatsword','longsword','rapier','dagger','stiletto','pike','halberd','glaive','flanged_mace','scythe','trident','warhammer','war_axe','double_blade','lance','bow','arrow','scepter','cleaver'):w.v2_role='v5_voxel_'+k+'_'+w.arch
    return True
