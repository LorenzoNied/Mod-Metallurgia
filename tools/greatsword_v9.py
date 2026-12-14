"""Individual Minecraft fantasy greatswords; V10 points and authored hilts.

Concept sheets and references: docs/ESPADAS_GRANDES_V9.md; V10 refinements in
docs/ESPADAS_GRANDES_V10.md. Crystal translucency remains edge-only.
Dimensions precede the generator's existing material scale. Every material has
an authored profile; none is a palette-only fallback. All surfaces are square.
"""
import math
from collections import defaultdict
from PIL import Image

# blade length, grip length, width, silhouette, guard, interior construction
DESIGNS = {
 'tin':(32,8,4,'taper','bar','plain'),
 'lead':(35,9,8,'cleaver','block','slot'),
 'zinc':(34,8.5,4.5,'spear','fork','glyph'),
 'silver':(39,9,4.5,'leaf','moon','glyph'),
 'nickel':(37,9.5,5,'shoulder','frame','fuller'),
 'cobalt':(45,10,5.5,'saber','wing','glyph'),
 'titanium':(48,11,4.5,'needle','fork','twin'),
 'platinum':(42,10,5,'diamond','crown','fuller'),
 'brasanium':(58,14,10,'fang','dragon','twin'),
 'umbralium':(51,12,6.5,'hook','moon','broken'),
 'tungsten':(62,15,11,'slab','block','portal'),
 'astralium':(67,16,8,'cathedral','star','portal'),
 'chromium':(40,9.5,4.5,'needle','frame','twin'),
 'bismuth':(43,10,7,'terrace','step','slot'),
 'orichalcum':(49,11.5,7,'wave','tide','glyph'),
 'mithril':(51,12,5,'needle','wing','fuller'),
 'adamantite':(56,13,10,'tooth','dragon','twin'),
 'luminium':(46,11,6,'leaf','branch','glyph'),
 'ignite':(64,15,11,'flame','dragon','twin'),
 'glacite':(61,14.5,7.5,'prism','ice','portal'),
 'umbrite':(59,14,8,'hook','moon','broken'),
 'solarite':(57,13.5,8,'radiant','sun','slot'),
 'fulgurite':(54,13,6.5,'lightning','bolt','broken'),
 'abyssite':(60,14,9,'wave','tide','twin'),
 'resolvite':(55,13,8.5,'shoulder','crown','portal'),
 'couragite':(53,12.5,9,'diamond','wing','glyph'),
 'furorite':(62,14.5,12,'tooth','dragon','slot'),
 'esperite':(52,12,6.5,'leaf','branch','twin'),
 'gold':(35,8.5,6,'diamond','sun','glyph'),
 'copper':(33,8,5.5,'leaf','bar','fuller'),
 'iron':(36,9,5,'taper','bar','glyph'),
 'bronze':(38,9.5,6,'leaf','tide','slot'),
 'brass':(37,9,5.5,'spear','frame','glyph'),
 'electrum':(41,10,6,'radiant','sun','twin'),
 'steel':(44,10.5,6,'shoulder','wing','fuller'),
 'nickel_steel':(50,12,8,'slab','fork','slot'),
 'tungsten_carbide':(66,16,13,'terrace','block','portal'),
 'aurorite':(69,16.5,8.5,'cathedral','star','twin'),
 'stainless_steel':(43,10,5,'spear','bar','twin'),
 'damascus_steel':(46,11,6,'shoulder','wing','glyph'),
 'vaporite':(65,15.5,9,'flame','duality','twin'),
 'eclipsite':(63,15,9.5,'hook','eclipse','broken'),
 'tempestite':(68,16,8,'lightning','bolt','twin'),
 'jade':(39,9.5,6,'leaf','step','glyph'),
 'ruby':(44,10.5,7,'diamond','crown','slot'),
 'sapphire':(47,11,6.5,'wave','tide','twin'),
 'topaz':(42,10,6.5,'spear','wing','glyph'),
 'emerald':(45,11,7,'terrace','branch','slot'),
 'amethyst':(40,10,7.5,'geode','crystal','glyph'),
 'quartz':(38,9.5,6.5,'prism','fork','fuller'),
 'ethereal_crystal':(70,17,9,'seraph','wing','twin'),
 'blood_crystal':(63,15,12,'executioner','dragon','glyph'),
 'void_crystal':(61,14.5,7.5,'broken','moon','broken'),
 'solar_crystal':(48,12,9,'radiant','sun','slot'),
 'glacial_crystal':(68,16,10,'prism','ice','portal'),
 'spirit_crystal':(66,16,9,'cathedral','torii','portal'),
}

from katana_v6 import ANIMATED
def magical(mat):
    return mat['id'] in ANIMATED or mat['legendary'] or mat['id'] in {'luminium','orichalcum','adamantite'}

def outline(shape, width, length):
    """Authored normalized sides; rasterization makes every visible edge square."""
    paths={
     'taper':[(-.48,0),(-.5,.18),(-.34,.78),(0,1),(.34,.78),(.5,.18),(.48,0)],
     'spear':[(-.30,0),(-.30,.12),(-.5,.20),(-.37,.68),(0,1),(.37,.68),(.5,.20),(.30,.12),(.30,0)],
     'needle':[(-.42,0),(-.48,.12),(-.32,.85),(0,1),(.32,.85),(.48,.12),(.42,0)],
     'saber':[(-.3,0),(-.48,.16),(-.38,.44),(-.24,.75),(.12,1),(.48,.80),(.42,.48),(.48,.18),(.3,0)],
     'shoulder':[(-.32,0),(-.32,.08),(-.5,.08),(-.5,.26),(-.36,.26),(-.36,.83),(0,1),(.36,.83),(.36,.26),(.5,.26),(.5,.08),(.32,.08),(.32,0)],
     'cleaver':[(-.32,0),(-.5,.10),(-.5,.91),(-.18,1),(.5,.96),(.5,.10),(.32,0)],
     'slab':[(-.32,0),(-.32,.08),(-.5,.08),(-.5,.85),(-.16,1),(.5,.88),(.5,.08),(.32,.08),(.32,0)],
     'leaf':[(-.28,0),(-.38,.12),(-.5,.38),(-.40,.70),(0,1),(.40,.70),(.5,.38),(.38,.12),(.28,0)],
     'diamond':[(-.25,0),(-.34,.15),(-.5,.57),(0,1),(.5,.57),(.34,.15),(.25,0)],
     'terrace':[(-.3,0),(-.3,.08),(-.5,.08),(-.5,.35),(-.4,.35),(-.4,.62),(-.3,.62),(-.3,.85),(0,1),(.3,.85),(.3,.62),(.4,.62),(.4,.35),(.5,.35),(.5,.08),(.3,.08),(.3,0)],
     'fang':[(-.28,0),(-.5,.1),(-.34,.18),(-.5,.24),(-.32,.32),(-.5,.38),(-.33,.44),(-.4,.86),(0,1),(.4,.86),(.33,.44),(.5,.38),(.32,.32),(.5,.24),(.34,.18),(.5,.1),(.28,0)],
     'tooth':[(-.3,0),(-.5,.12),(-.36,.20),(-.5,.30),(-.37,.38),(-.5,.48),(-.4,.80),(0,1),(.4,.80),(.5,.48),(.37,.38),(.5,.30),(.36,.20),(.5,.12),(.3,0)],
     'hook':[(-.30,0),(-.5,.16),(-.32,.32),(-.45,.70),(-.08,1),(.48,.84),(.18,.85),(.5,.58),(.4,.12),(.30,0)],
     'wave':[(-.3,0),(-.48,.12),(-.38,.30),(-.5,.48),(-.30,.65),(-.32,.82),(.1,1),(.42,.80),(.28,.65),(.48,.48),(.38,.28),(.45,.14),(.3,0)],
     'cathedral':[(-.3,0),(-.3,.07),(-.5,.07),(-.5,.23),(-.38,.23),(-.38,.87),(0,1),(.38,.87),(.38,.23),(.5,.23),(.5,.07),(.3,.07),(.3,0)],
     'prism':[(-.25,0),(-.5,.06),(-.5,.30),(-.35,.22),(-.35,.89),(0,1),(.35,.89),(.35,.22),(.5,.30),(.5,.06),(.25,0)],
     'geode':[(-.28,0),(-.5,.13),(-.42,.19),(-.5,.67),(-.18,.90),(0,1),(.2,.90),(.45,.72),(.45,.23),(.5,.16),(.28,0)],
     'radiant':[(-.28,0),(-.45,.12),(-.32,.20),(-.5,.27),(-.36,.35),(-.5,.58),(0,1),(.5,.58),(.36,.35),(.5,.27),(.32,.20),(.45,.12),(.28,0)],
     'flame':[(-.3,0),(-.5,.12),(-.3,.25),(-.46,.40),(-.3,.52),(-.5,.70),(-.20,.92),(0,1),(.30,.9),(.45,.72),(.29,.65),(.5,.48),(.30,.32),(.46,.18),(.30,0)],
     'lightning':[(-.25,0),(-.5,.18),(-.25,.32),(-.48,.46),(-.20,.58),(-.4,.78),(.22,1),(.12,.80),(.50,.65),(.3,.50),(.5,.35),(.28,.22),(.4,.10),(.25,0)],
     'executioner':[(-.20,0),(-.5,.12),(-.28,.20),(-.5,.30),(-.3,.38),(-.5,.48),(-.30,.56),(-.5,.76),(.5,1),(.5,.15),(.3,0)],
     'broken':[(-.28,0),(-.5,.12),(-.30,.25),(-.5,.44),(-.3,.54),(-.42,.86),(0,1),(.3,.85),(.5,.70),(.26,.56),(.5,.36),(.32,.24),(.45,.12),(.28,0)],
     'seraph':[(-.28,0),(-.5,.1),(-.32,.22),(-.48,.30),(-.30,.42),(-.43,.53),(-.27,.64),(-.33,.84),(0,1),(.33,.84),(.27,.64),(.43,.53),(.30,.42),(.48,.30),(.32,.22),(.5,.1),(.28,0)],
    }
    return [(8+x*width,y*length) for x,y in paths[shape]]

def extrude(w,name,cells,role,depth,grid=.5):
    """Emit disjoint material partitions without inventing bridges across the core.

    Together core+edge reproduce the connected whole. Boundary faces exist only
    on partition perimeters; all coordinates are aligned to the square grid.
    """
    if not cells:return
    rows=defaultdict(list)
    for x,y in cells:rows[y].append(x)
    active={};rects=[]
    for y in range(min(rows),max(rows)+2):
        runs=[]
        for x in sorted(rows[y]):
            if runs and runs[-1][1]==x:runs[-1]=(runs[-1][0],x+1)
            else:runs.append((x,x+1))
        nxt={}
        for run in runs:nxt[run]=active.pop(run,y)
        rects.extend((a,start,b,y) for (a,b),start in active.items());active=nxt
    surfaces=[];front=8-depth/2;back=8+depth/2
    for x,y,X,Y in rects:
        x,y,X,Y=[q*grid for q in (x,y,X,Y)]
        surfaces.extend([
         dict(side='north',vertices=[[x,y,front],[x,Y,front],[X,Y,front],[X,y,front]]),
         dict(side='south',vertices=[[x,y,back],[X,y,back],[X,Y,back],[x,Y,back]])])
    for x,y in sorted(cells):
        edges=[]
        if (x,y-1) not in cells:edges.append(((x,y),(x+1,y)))
        if (x+1,y) not in cells:edges.append(((x+1,y),(x+1,y+1)))
        if (x,y+1) not in cells:edges.append(((x+1,y+1),(x,y+1)))
        if (x-1,y) not in cells:edges.append(((x,y+1),(x,y)))
        for a,b in edges:
            ax,ay=a[0]*grid,a[1]*grid;bx,by=b[0]*grid,b[1]*grid
            surfaces.append(dict(side='edge',vertices=[[ax,ay,front],[bx,by,front],[bx,by,back],[ax,ay,back]]))
    w.meshes.append(dict(name=name,role=role,moving=False,cutouts=0,
        **{'from':[min(x for x,y in cells)*grid,min(y for x,y in cells)*grid,front],
           'to':[(max(x for x,y in cells)+1)*grid,(max(y for x,y in cells)+1)*grid,back]},
        surfaces=surfaces,voxel_grid=grid,voxel_cells=sorted(cells)))

def build(w):
    from weapon_mesh import Polygon,Point
    from weapon_fantasy_v5 import voxel
    from greatsword_hilts_v10 import build_grip,build_guard,blade_graft
    m=w.m;length,h,width,shape,gstyle,pattern=DESIGNS[m['id']]
    w.hilt=h;w.katana_grip=[8,h-2.25,8] # shared vanilla-anchor fitter
    build_grip(w,h)
    build_guard(w,h-.1,width)
    start=h+.75
    points=[(x,start+y) for x,y in outline(shape,width,length)]
    outer=Polygon(points);assert outer.is_valid,m['id']
    tip_start=tip_end=None
    if length>=50 or m['id']=='lead':
        from shapely.geometry import box,LineString
        # Keep the approved blade below the last shoulder. A long, centered
        # triangular point replaces the short offset cap on colossal profiles.
        tip_start=round((start+length*.82)*2)/2
        tip_end=round((start+length+max(2,width*.45))*2)/2
        section=outer.intersection(LineString([(-100,tip_start),(100,tip_start)]))
        left,_,right,_=section.bounds
        crown=Polygon([(left,tip_start),(8.25,tip_end),(right,tip_start)])
        outer=outer.intersection(box(-100,-100,100,tip_start)).union(crown)
        assert outer.geom_type=='Polygon' and outer.is_valid,m['id']
    region=outer;cuts=[]
    def cut(x,y,ww,hh):
        nonlocal region
        hole=Polygon([(x-ww/2,y),(x+ww/2,y),(x+ww/2,y+hh),(x-ww/2,y+hh)])
        if region.contains(hole.buffer(.65,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    if pattern in ('slot','portal','broken'):
        count=3 if pattern=='portal' else 2 if pattern=='broken' else 1
        for i in range(count):
            bottom=start+length*(.23+i*.19 if count>1 else .24)
            cut(8+(.5 if pattern=='broken' and i%2 else -.5 if pattern=='broken' else 0),bottom,
                min(1.8,width*.22),length*(.14 if count>1 else .28))
    elif pattern=='twin':
        for s in (-1,1):
            for i in range(2):cut(8+s*width*.18,start+length*(.24+i*.23),.6,length*.16)
    elif pattern=='glyph':
        for i in range(2 if width>=6 else 1):cut(8+(.5 if i%2 else 0),start+2.5+i*3,.75,1.5)
    depth=.85 if length<45 else 1 if length<58 else 1.2
    voxel(w,'g9_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();allcells=set(map(tuple,whole['voxel_cells']))
    # Fill the holes for outside-boundary detection: inner inscriptions stay
    # opaque, unlike the true exterior cutting edge.
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2))
        for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2))
        if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in allcells if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=start,length=length,width=width,shape=shape,pattern=pattern,
              tip_start=tip_start,tip_end=tip_end,tip_center=8.25 if tip_start else None)
    if m['gem']:
        for name,cells,role in [('g9_blade_core',allcells-edge,'crystal_blade'),('g9_cutting_edge',edge,'glass')]:
            extrude(w,name,cells,role,depth)
            w.meshes[-1].update(greatsword_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:
        whole.update(greatsword_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    # Shallow colored fuller or inscription strip on both sides, connected to
    # the body; limited to lower solid segment so no plate closes an aperture.
    for z in (8-depth/2-.04,8+depth/2+.04):
        w.c('g9_root_inscription',8,start+.8,.5,1.2,'rune' if magical(m) else 'engraved',z=z,d=.1)
    blade_graft(w,start,width,length,depth)
    w.greatsword_cells=allcells
    w.v2_role='v10_greatsword_'+shape+'_'+gstyle+'_'+pattern

def fit(weapon,display):
    from katana_v6 import fit as vanilla_fit
    vanilla_fit(weapon,display)

def paint(w,h,role,mat,face,frame,ident,part,hilt_profile=None):
    from generate_weapons import mix,bright
    p=mat['palette'];spec=part.get('greatsword_spec');index=list(DESIGNS).index(mat['id'])
    aliases={'binding':'cloth','engraved':'trim','blade':'metal','crystal_blade':'metal','glass':'metal','gem':'accent','rune':'accent'}
    base=p.get(aliases.get(role,role),p['metal'])
    if role=='wood':base=mix(p['cloth'],(89,65,38),.65)
    im=Image.new('RGBA',(w,h));pix=im.load();transform=part.get('voxel_transform',[1,1,0,0]);cells=set(map(tuple,part.get('voxel_cells',[])))
    for y in range(h):
        for x in range(w):
            color=base;tone=1;alpha=255
            if spec:
                xx=(part['from'][0]+x+.5-transform[2])/transform[0]
                yy=(part['to'][1]-y-.5-transform[3])/transform[1]
                across=(xx-8)/spec['width'];row=int(yy);col=int(xx)
                cell=(math.floor(xx/.5),math.floor(yy/.5))
                boundary=any((cell[0]+dx,cell[1]+dy) not in cells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
                color=mix(base,p['ivory'],.43) if boundary else mix(base,p['edge'],.20) if abs(across)<.12 else base
                if mat['gem']:
                    color=mix(color,p['accent'],.25)
                    tone=1.12 if (col//2+row//6+index)%4==0 else .85 if (col//3-row//5)%5==0 else 1
                elif mat['id']=='damascus_steel' and (row//3+col//2)%4==0:color=mix(color,p['edge'],.28)
                elif mat['id']=='bismuth':color=mix(color,[(206,138,188),(110,196,211),(213,177,99),(133,128,208)][(row//5+col//2)%4],.42)
                language=mat.get('weapon_language','forge')
                if not boundary and spec['start']+4<yy<spec['start']+spec['length']*.78:
                    # Material-specific quiet paneling: broad faces remain
                    # readable, with deliberately placed bands and square marks.
                    if language=='citadel':
                        if .28<abs(across)<.38:color=mix(color,p['edge'],.22)
                        if row%13 in (0,1) and .16<abs(across)<.29:color=mix(color,p['trim'],.30)
                    elif language=='relic' and row%15 in (0,1) and abs(across)<.27:color=mix(color,p['trim'],.35)
                    elif language=='winter' and (row+col//2)%17==0:color=mix(color,p['ivory'],.35)
                    elif language=='moon' and abs(across)>.24 and (row//4+col)%9==0:color=mix(color,p['accent'],.28)
                if spec['pattern']=='fuller' and abs(across)<.10 and spec['start']+3<yy<spec['start']+spec['length']*.8:color=mix(base,p['edge'],.48)
                if magical(mat) and abs(across)<.26:
                    motif=(row//2+index)%11
                    if motif in (1,2) and col%3==index%3:
                        pulse=.45+.4*math.sin((frame+row//11)*math.pi/8)**2
                        color=mix(base,mix(p['accent'],p['ivory'],.35),pulse)
                    if (row//2-frame)%15==0 and abs(across)<.10:color=mix(p['accent'],p['ivory'],.35)
                    # One small angular rune cluster near the root, then sparse
                    # repeats: visible at gameplay scale rather than noisy flecks.
                    gy=(row-int(spec['start'])-2)%17;gx=col-7
                    glyph=({(0,0),(1,0),(0,1),(0,2),(1,2)} if index%3==0 else
                           {(0,0),(0,1),(1,1),(1,2)} if index%3==1 else
                           {(0,0),(1,0),(1,1),(0,2),(1,2)})
                    if (gx,gy) in glyph and yy<spec['start']+spec['length']*.78:
                        color=mix(p['accent'],p['ivory'],.25+.20*math.sin(frame*math.pi/8)**2)
                if mat['id']=='vaporite':color=mix(color,(114,218,249) if xx<8 else (241,119,187),.35)
                if role=='glass':color=mix(color,p['ivory'],.25);alpha=228
            elif ident=='g9_grip':
                from greatsword_hilts_v10 import grip_color
                color=grip_color(p,x,y,w,h,mat,face,hilt_profile)
                if x==0:tone=1.10
            else:
                tone=1.14 if x==0 or y==0 else .76 if y==h-1 else .97
                if role in ('rune','gem'):tone*=1+.12*math.sin(frame*math.pi/4)**2
            tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
            pix[x,y]=(*bright(color,tone),alpha)
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    if 'greatsword_spec' not in part:return normal,specular
    for y in range(albedo.height):
        for x in range(albedo.width):
            r,g,b,a=specular.getpixel((x,y))
            if mat['gem']:r,g,b=238,12,90
            if magical(mat):
                # Moderate body emission, brighter moving pixel inscriptions.
                phase=(y//2-frame)%15
                a=round(60+25*math.sin((frame+y*.10)*math.pi/4)**2)
                if phase==0 or (x+y//2)%11==0:a=round(170+45*math.sin(frame*math.pi/8)**2)
                r=max(r,215)
            specular.putpixel((x,y),(r,g,b,a))
    return normal,specular
