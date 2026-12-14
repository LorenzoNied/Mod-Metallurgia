"""V12 rapiers: authored three-dimensional guards with a clear hand cavity.

All bends are rasterized to square steps. Long slim grips place the vanilla
hand anchor lower than the other sword families so the guard remains visible.
"""
import math
from collections import defaultdict

# blade, grip, width, guard family, guard radius, ricasso layout, pommel, wrap, theme
DESIGNS={
 'tin':(39,9,1.75,'swept',3.1,'fuller','square','bands','Aros de rebites'),
 'lead':(40,9.5,2.5,'cup',3.6,'etched','block','double','Copo de contrapesos'),
 'zinc':(41,9.25,1.75,'shell',3.25,'glyph','fork','stitch','Conchas galvanizadas'),
 'silver':(45,9.75,1.75,'crescent',3.75,'glyph','crescent','chevron','Crescente lavrado'),
 'nickel':(43,9.5,2,'lattice',3.5,'fuller','cage','ladder','Gaiola acetinada'),
 'cobalt':(47,10,1.75,'swept',3.6,'etched','wing','diagonal','Asas do falcão'),
 'titanium':(51,10,1.5,'rings',3.0,'fuller','fork','rail','Órbitas leves'),
 'platinum':(46,9.75,2,'shell',3.8,'glyph','crown','diamond','Conchas da realeza'),
 'brasanium':(55,10.5,2.25,'crown',4.25,'glyph','fang','embers','Copo da fornalha'),
 'umbralium':(52,10.25,1.75,'crescent',4.0,'glyph','crescent','broken','Lua entrelaçada'),
 'tungsten':(50,10.25,2.5,'cup',4.0,'etched','block','double','Copo de bastião'),
 'astralium':(63,11,2,'orbit',4.4,'glyph','star','stars','Astrolábio estelar'),
 'chromium':(46,9.75,1.5,'rings',3.4,'fuller','cage','rail','Aros espelhados'),
 'bismuth':(47,10,2.25,'pappenheimer',3.8,'glyph','steps','terrace','Janelas iridescentes'),
 'orichalcum':(51,10,2.25,'shell',4.0,'glyph','anchor','wave','Concha das marés'),
 'mithril':(58,10.5,1.75,'feather',4.0,'etched','star','frost','Cesto de plumas'),
 'adamantite':(56,10.5,2.5,'talon',4.3,'glyph','fang','chevron','Garras do sentinela'),
 'luminium':(50,10,2,'roots',3.9,'glyph','seed','vine','Broto entrelaçado'),
 'ignite':(60,11,2.5,'crown',4.65,'glyph','crown','embers','Coroa de obsidiana'),
 'glacite':(59,10.75,2.25,'prism',4.3,'etched','fork','frost','Copo de presas frias'),
 'umbrite':(58,10.5,2,'crescent',4.6,'glyph','fang','broken','Aros do eclipse'),
 'solarite':(57,10.5,2.25,'sun',4.25,'glyph','sun','sun','Cálice da aurora'),
 'fulgurite':(59,10.75,1.75,'storm',4.0,'etched','bolt','lightning','Gaiola de relâmpagos'),
 'abyssite':(58,10.75,2.25,'shell',4.5,'glyph','anchor','wave','Concha abissal'),
 'resolvite':(55.5,10.5,2.25,'pappenheimer',4.2,'glyph','shield','ladder','Escudos da vontade'),
 'couragite':(54,10.25,2.25,'swept',4.15,'etched','shield','chevron','Cesto do leão'),
 'furorite':(60,11,2.75,'talon',4.75,'glyph','fang','embers','Mandíbula carmesim'),
 'esperite':(55,10.5,2,'roots',4.35,'glyph','seed','vine','Raízes da esperança'),
 'gold':(43.5,9.5,2,'sun',3.6,'etched','sun','sun','Cálice cerimonial'),
 'copper':(40,9,2,'shell',3.1,'glyph','seed','stitch','Concha de cobre'),
 'iron':(42,9.5,1.75,'swept',3.5,'fuller','shield','stitch','Aros do ferreiro'),
 'bronze':(44,9.5,2.25,'cup',3.75,'glyph','anchor','wave','Copo antigo'),
 'brass':(44,9.75,2,'pappenheimer',3.65,'etched','cage','ladder','Lanterna de latão'),
 'electrum':(48,10,2,'duality',3.9,'glyph','sun','double','Aros bicolores'),
 'steel':(49,10,1.75,'swept',3.85,'fuller','shield','diagonal','Entrelaçado de cavalaria'),
 'nickel_steel':(52,10.25,2.25,'lattice',4.1,'etched','block','rail','Gaiola reforçada'),
 'tungsten_carbide':(61,11,2.75,'pappenheimer',4.75,'glyph','steps','terrace','Cálice de cerco'),
 'aurorite':(65,11.25,2,'orbit',4.7,'glyph','star','stars','Órbitas da aurora'),
 'stainless_steel':(48,9.75,1.75,'rings',3.65,'fuller','fork','stitch','Aros polidos'),
 'damascus_steel':(52,10.25,2,'lattice',3.8,'glyph','wing','folded','Cesto de aço dobrado'),
 'vaporite':(63,11,2.25,'duality',4.7,'glyph','fork','duality','Cálice de duas estações'),
 'eclipsite':(64,11.25,2.25,'crescent',4.85,'glyph','sun','duality','Órbita de sol e sombra'),
 'tempestite':(66,11.5,2,'storm',4.65,'etched','bolt','lightning','Cesto da tormenta'),
 'jade':(46,9.75,2.5,'roots',3.65,'glyph','seed','vine','Ramos de jade'),
 'ruby':(50,10,2.5,'crown',3.9,'glyph','crown','diamond','Cálice do coração'),
 'sapphire':(51,10.25,2.25,'shell',4.15,'glyph','anchor','wave','Concha de safira'),
 'topaz':(48,9.75,2.25,'sun',3.85,'etched','wing','diamond','Cálice de âmbar'),
 'emerald':(50.5,10,2.5,'roots',4.1,'glyph','steps','vine','Cesto da floresta'),
 'amethyst':(49,10,2.5,'prism',3.95,'glyph','crown','diamond','Copo do geodo'),
 'quartz':(47,9.75,2.25,'prism',3.6,'etched','fork','rail','Cálice de quartzo'),
 'ethereal_crystal':(67,11.25,2.25,'feather',4.6,'glyph','star','stars','Asas do serafim'),
 'blood_crystal':(62,11,2.75,'talon',4.85,'glyph','fang','embers','Cálice dracônico'),
 'void_crystal':(66,11.25,2.25,'orbit',4.9,'glyph','crescent','broken','Órbita fraturada'),
 'solar_crystal':(61,10.75,2.75,'sun',4.65,'etched','sun','sun','Cálice imperial'),
 'glacial_crystal':(64,11,2.5,'prism',4.7,'glyph','fork','frost','Coroa glacial'),
 'spirit_crystal':(63,11,2.5,'torii',4.7,'glyph','cage','spirit','Portal entrelaçado'),
}

GRIP_DROP=3.25

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def hilt_profile(mid):
    l,h,w,kind,r,pattern,pommel,wrap,theme=DESIGNS[mid]
    return (theme,kind,2*r,2,'jewel',pommel,wrap,None)

def bar(w,name,a,b,thickness=.6,role='trim'):
    """Axis-aligned rectangular rails; all bends stay orthogonal."""
    assert sum(abs(x-y)>1e-5 for x,y in zip(a,b))<=1
    lo=[min(x,y)-thickness/2 for x,y in zip(a,b)];hi=[max(x,y)+thickness/2 for x,y in zip(a,b)]
    w.c(name,(lo[0]+hi[0])/2,lo[1],hi[0]-lo[0],hi[1]-lo[1],role,z=(lo[2]+hi[2])/2,d=hi[2]-lo[2])

def stair3(w,name,points,thickness=.6,role='trim'):
    """Rasterize a spatial ribbon into joined orthogonal rails, no cylinders."""
    walk=[]
    for a,b in zip(points,points[1:]):
        a=[round(q*2)/2 for q in a];b=[round(q*2)/2 for q in b]
        steps=max(1,round(max(abs(x-y) for x,y in zip(a,b))*2))
        cur=walk[-1] if walk else a;walk.append(cur)
        for i in range(1,steps+1):
            target=[round((a[j]+(b[j]-a[j])*i/steps)*2)/2 for j in range(3)]
            for axis in range(3):
                if target[axis]!=cur[axis]:
                    nxt=list(cur);nxt[axis]=target[axis];walk.append(nxt);cur=nxt
    if len(walk)<2:return
    start=walk[0];last=start;direction=None
    for p in walk[1:]:
        if p==last:continue
        axis=next(i for i in range(3) if p[i]!=last[i]);sign=1 if p[axis]>last[axis] else -1
        if direction is not None and direction!=(axis,sign):bar(w,name,start,last,thickness,role);start=last
        direction=(axis,sign);last=p
    if start!=last:bar(w,name,start,last,thickness,role)

def ring_cells(radius,inner,grid=.5):
    cells=set()
    for x in range(math.floor(-radius/grid),math.ceil(radius/grid)):
        for z in range(math.floor(-radius/grid),math.ceil(radius/grid)):
            a=abs((x+.5)*grid);b=abs((z+.5)*grid)
            outer=max(a,b)<=radius and a+b<=radius*1.65
            inside=max(a,b)<inner and a+b<inner*1.65
            if outer and not inside:cells.add((x,z))
    return cells

def plate_xz(w,name,cells,y,height,role='trim',grid=.5):
    """Native cuboid strips keep correct texel density on horizontal guards."""
    rows=defaultdict(list)
    for x,z in cells:rows[z].append(x)
    for z,xs in sorted(rows.items()):
        runs=[]
        for x in sorted(xs):
            if runs and runs[-1][1]==x:runs[-1]=(runs[-1][0],x+1)
            else:runs.append((x,x+1))
        for a,b in runs:w.c(name,8+(a+b)*grid/2,y,(b-a)*grid,height,role,z=8+(z+.5)*grid,d=grid)

def setting(w,x,y,z,role='gem'):
    w.c('r12_guard_setting',x,y-.4,.9,.8,'metal',z=z,d=.85)
    # The inset overlaps its mount, avoiding loose gems around the hand.
    w.c('r12_guard_inset',x,y-.22,.5,.45,role,z=z-.45,d=.16)

def loop(w,h,r,z,drop,mode='full',role='trim',name='r12_guard_sweep'):
    from weapon_fantasy_v5 import line
    cy=h-drop/2+.2;ry=drop/2+.3
    angles=[math.pi/2-i*math.pi/24 for i in range(25 if mode=='half' else 49)]
    pts=[]
    for a in angles:
        scale=.62 if mode=='crescent' and math.cos(a)<0 else 1
        pts.append((8+r*math.cos(a)*scale,cy+ry*math.sin(a)))
    line(w,name,pts,.65,role,.65,z=z,grid=.5)
    for yy in (h+.5,h-drop):bar(w,'r12_guard_depth_join',(8,yy,z),(8,yy,8),.65,'metal')

def cup(w,h,r,kind,index):
    top=None;wall=None
    for i,(ratio,inner) in enumerate(((.48,.6),(.70,r*.48-.4),(.90,r*.70-.4),(1,r*.90-.5))):
        cells=ring_cells(r*ratio,max(.6,inner))
        if i in (1,2) and kind in ('pappenheimer','prism','crown','sun','cup'):
            # Rectangular vents in the middle layer; the bottom and rim remain
            # continuous and connected through four broad corner supports.
            window=r*(.22 if index%2 else .28)
            cells={p for p in cells if not (abs((p[0]+.5)*.5)<window and abs((p[1]+.5)*.5)>r*.25 or abs((p[1]+.5)*.5)<window and abs((p[0]+.5)*.5)>r*.25)}
        plate_xz(w,'r12_guard_cup_'+str(i),cells,h+i*.85,.85,'trim' if i in (0,3) else 'metal')
        if i==2:wall=cells
        if i==3:top=cells
    # Attached rim jewels/prongs use actual occupied cells, not guessed bounds.
    targets=[(r-.6,0),(-r+.6,0),(0,-r+.6),(0,r-.6)]
    for j,(tx,tz) in enumerate(targets):
        x,z=min(top,key=lambda p:((p[0]+.5)*.5-tx)**2+((p[1]+.5)*.5-tz)**2)
        x=8+(x+.5)*.5;z=8+(z+.5)*.5
        if kind in ('crown','prism','sun'):
            height=(1.4+(index+j)%3*.55) if kind!='prism' else 2.3+(j%2)*.6
            w.c('r12_guard_rim_prong',x,h+3.25,.65,height,'crystal_blade' if kind=='prism' else 'trim',z=z,d=.65)
            tiprole='rune' if magical(w.m) else 'gem' if w.m['gem'] else 'trim'
            w.c('r12_guard_rim_tip',x,h+3.25+height,.4,.5,tiprole,z=z,d=.4)
        else:setting(w,x,h+3.45,z,'engraved')
    if kind in ('crown','prism','sun','duality'):
        for side in (-1,1):
            x,z=min(wall,key=lambda p:((p[0]+.5)*.5-side*r*.5)**2+((p[1]+.5)*.5+r*.5)**2)
            setting(w,8+(x+.5)*.5,h+2.12,8+(z+.5)*.5,'gem' if w.m['gem'] else 'rune' if magical(w.m) else 'engraved')
    return top

def build_guard(w):
    from weapon_fantasy_v5 import line,voxel
    l,h,width,kind,r,pattern,pommel,wrap,theme=DESIGNS[w.m['id']]
    index=list(DESIGNS).index(w.m['id']);drop=h-1.5
    primary='trim' if magical(w.m) or w.m['gem'] else 'metal'
    w.c('r12_guard_hub',8,h-.35,2.3,1.25,'engraved',d=2)
    # These top quillons bridge both sides of the 3D construction above the hand.
    bar(w,'r12_guard_quillons',(8-r-.4,h+.5,8),(8+r+.4,h+.5,8),.65,'trim')
    bar(w,'r12_guard_top_bridge',(8,h+.5,4.9),(8,h+.5,11.1),.65,'metal')
    cup_kinds={'cup','pappenheimer','crown','prism','sun','talon','duality'}
    if kind in cup_kinds:
        cup(w,h,r,kind,index)
        loop(w,h,r*.88,5,drop,'half',primary)
        if kind in ('pappenheimer','prism','talon'):loop(w,h,r*.88,11,drop,'half','metal')
    else:
        mode='crescent' if kind=='crescent' else 'full'
        loop(w,h,r,5,drop,mode,primary)
        loop(w,h,r*.93,11,drop,mode,primary,name='r12_guard_back_sweep')
    # Individual styles: crossing ribbons, pierced shell plates, roots, orbits.
    if kind in ('swept','lattice','feather','roots','storm','torii','talon'):
        ribs=2 if kind=='swept' else 4 if kind in ('feather','roots') else 3
        for face,z in enumerate((5,11)):
            for i in range(ribs):
                t=(i+1)/(ribs+1);yy=h-drop*t;cy=h-drop/2+.2;ry=drop/2+.3
                a=math.pi*(.60+i*.11);b=-math.pi*(.13+i*.12)
                start=(8+r*math.cos(a),cy+ry*math.sin(a));end=(8+r*math.cos(b),cy+ry*math.sin(b))
                if kind=='torii':pts=[start,(8-r*.45,yy),(8+r*.45,yy),end]
                elif kind=='storm':pts=[start,(8-r*.2,yy+1),(8+r*.1,yy-.5),end]
                else:
                    pts=[]
                    offset=(i-(ribs-1)/2)*1.0
                    for j in range(81):
                        u=-1+2*j/80;x=r*u
                        yy=cy-drop*.27*u*(1 if face==0 else -1)+offset+.45*math.sin(math.pi*u)
                        if (x/r)**2+((yy-cy)/ry)**2<=1.01:pts.append((8+x,yy))
                line(w,'r12_guard_'+kind+'_rib',pts,.5,primary,.55,z=z,grid=.5)
                if kind in ('feather','roots'):
                    ax,ay=pts[len(pts)//3] if i%2==0 else pts[len(pts)*2//3]
                    setting(w,ax,ay,z,'gem' if w.m['gem'] else 'rune' if magical(w.m) else 'engraved')
        if kind in ('feather','roots'):
            for side in (-1,1):
                for j in range(2):
                    a=math.pi*.68 if side<0 else math.pi*.32
                    anchor=(8+r*math.cos(a),h-drop/2+.2+(drop/2+.3)*math.sin(a))
                    line(w,'r12_guard_'+kind+'_sprig',[anchor,(8+side*r*.75,h+1.5+j*.6),(8+side*r,h+3+j*.75)],.6,'trim',.65,z=5 if side<0 else 11,grid=.5)
    if kind in ('rings','orbit','crescent','duality'):
        # A true horizontal orbit and side-plane rails interlock the front and
        # back sweeps. The central opening is wider than the Steve hand cavity.
        orbit=ring_cells(max(r,3.5),2.45)
        plate_xz(w,'r12_guard_orbit',orbit,h-3.25,.5,'metal')
        for side in (-1,1):
            x=8+side*max(r-.3,3)
            bar(w,'r12_guard_orbit_spoke',(x,h-3.25,5),(x,h-3.25,11),.6,'metal')
            cy=h-drop/2+.2;ry=drop/2+.3
            points=[(x,cy+ry*math.sin(math.pi/2-j*math.pi/16),8+3*math.cos(math.pi/2-j*math.pi/16)) for j in range(33)]
            stair3(w,'r12_guard_side_orbit',points,.55,primary)
        if kind in ('orbit','crescent'):
            line(w,'r12_guard_orbit_front',[(8-r,h-2),(8-r*.5,h-.5),(8+r*.5,h-5),(8+r,h-drop+1)],.55,'trim',.55,z=4.95,grid=.5)
            setting(w,8,h-3.25,4.8,'rune' if magical(w.m) else 'gem')
            if kind=='orbit' and w.m['id']!='void_crystal':
                bar(w,'r12_guard_navigation_star',(7.3,h-3.25,4.25),(8.7,h-3.25,4.25),.25,'rune')
                bar(w,'r12_guard_navigation_star',(8,h-3.95,4.25),(8,h-2.55,4.25),.25,'rune')
    if kind=='shell':
        for side,z in ((-1,5),(1,11)):
            x=8+side*r*.6
            poly=[(8,h+.4),(x,h-.8),(8+side*r,h+.5),(x,h+3),(8,h+2)]
            voxel(w,'r12_guard_shell',poly,'metal',.6,z=z,grid=.5,glyphs=True)
            line(w,'r12_guard_shell_spine',[(8,h+.5),(x,h+1),(x,h+2.5)],.5,'trim',.7,z=z,grid=.5)
            setting(w,x,h+1,z,'gem' if w.m['gem'] else 'engraved')
    if kind in ('talon','prism','torii','sun','orbit'):
        for side in (-1,1):
            if kind=='torii':
                anchor=h-drop/2+.2+(drop/2+.3)*math.sqrt(.5)
                bar(w,'r12_guard_torii_post',(8+side*r*.7,anchor,5),(8+side*r*.7,h+3.5,5),.65,'ivory')
                if side<0:bar(w,'r12_guard_torii_lintel',(8-r,h+3,5),(8+r,h+3,5),.6,'ivory')
            elif kind=='talon':
                line(w,'r12_guard_talon',[(8+side*r*.5,h+1.5),(8+side*r,h+3),(8+side*(r-.5),h+4)],.75,'metal',.85,z=8,grid=.5)
            elif kind=='sun':
                bar(w,'r12_guard_sun_ray',(8+side*r*.7,h+3.2,8),(8+side*(r+1.2),h+3.2,8),.65,'trim')
            elif kind=='orbit':
                anchor=h-drop/2+.2+(drop/2+.3)*math.sqrt(.5)
                setting(w,8+side*r*math.sqrt(.5),anchor,5,'rune')
    # Blade collar is narrow and is entirely above the upper hand boundary.
    w.c('r12_blade_collar',8,h+.9,1.8,1.5,'trim',d=1.5)

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from greatsword_hilts_v10 import build_grip
    m=w.m;mid=m['id'];length,h,width,kind,r,pattern,pommel,wrap,theme=DESIGNS[mid]
    w.hilt=h;w.katana_grip=[8,h-GRIP_DROP,8]
    build_grip(w,h,hilt_profile(mid));build_guard(w)
    start=h+1.3;top=round((start+length)*2)/2;root=max(width*1.3,2.75)
    stations=[(0,root*.44),(3,root*.5),(6,width*.46),(length*.72,width*.35)]
    left=[(8-half,start+t) for t,half in stations];right=[(8+half,start+t) for t,half in stations]
    outer=Polygon(left+[(8.25,top)]+right[::-1]);region=outer;cuts=[]
    if pattern=='glyph':
        yy=round((start+3.2)*2)/2
        glyph=unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in ((0,0),(0,1),(0,2),(1,0))])
        if region.contains(glyph.buffer(.5,join_style=2)):
            candidate=region.difference(glyph)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(glyph)
    depth=.5 if width<2.25 else .6
    voxel(w,'r12_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2))
        for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in cells if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=start,length=length,width=width,pattern=pattern,shape='rapier',tip_center=8.25)
    if m['gem']:
        for name,cs,role in [('r12_blade_core',cells-edge,'crystal_blade'),('r12_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth);w.meshes[-1].update(rapier_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:whole.update(rapier_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    for p in w.boxes+w.meshes:
        if p['name'].startswith('g9_'):p['name']='r12_'+p['name'][3:]
    w.rapier_cells=cells;w.v2_role='v12_rapier_'+kind+'_'+pattern

def fit(w,display):
    from katana_v6 import fit as vanilla_fit
    vanilla_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base
    local=dict(part)
    if 'rapier_spec' in part:local['greatsword_spec']=part['rapier_spec']
    return base(w,h,role,mat,face,frame,'g9_'+ident[4:],local,hilt_profile(mat['id']))

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    local=dict(part)
    if 'rapier_spec' in part:local['greatsword_spec']=part['rapier_spec']
    return base(albedo,normal,specular,mat,frame,local)
