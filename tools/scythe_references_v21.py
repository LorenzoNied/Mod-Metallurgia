"""Minecraft adaptations of the six scythe reference images supplied by Lorenzo."""
import math
from weapon_mesh import Polygon,Point
from shapely.geometry import LineString,box
from shapely.ops import unary_union
from weapon_fantasy_v5 import voxel

GROUPS={
 'relic':'tin lead zinc bismuth nickel tungsten copper iron bronze brass steel nickel_steel tungsten_carbide resolvite',
 'lunar':'silver titanium platinum chromium mithril stainless_steel electrum orichalcum',
 'raven':'cobalt umbralium luminium couragite esperite damascus_steel gold',
 'crimson':'brasanium adamantite ignite furorite ruby blood_crystal solarite',
 'spectral':'astralium aurorite glacite fulgurite vaporite tempestite quartz ethereal_crystal solar_crystal glacial_crystal spirit_crystal topaz',
 'abyssal':'umbrite abyssite eclipsite emerald amethyst void_crystal sapphire jade',
}
STYLES={mid:style for style,names in GROUPS.items() for mid in names.split()}
LABELS={'relic':'Relíquia com nervuras','lunar':'Crescente lunar vazada','raven':'Máscara e penas de corvo','crimson':'Crescente com veios e ganchos','spectral':'Coroa e lâmina espectral','abyssal':'Nervuras e olhos abissais'}

def region_for(m):
    from scythe_v19 import DESIGNS,DORSAL_RISE
    d=DESIGNS[m['id']];shaft,reach,drop,breadth=d[:4];style=STYLES[m['id']]
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];h=shaft/sy;r=reach/sx
    factor={'relic':.075,'lunar':.125,'raven':.12,'crimson':.17,'spectral':.145,'abyssal':.17}[style]
    arch=reach*factor/sy
    b=(breadth+DORSAL_RISE.get(m['id'],0)*.35)/sy
    if style=='lunar':b*=.82
    if style=='abyssal':b*=1.12
    tx=math.floor((8-r)*2)/2+.25;ty=round((h-drop/sy)*2)/2+.25
    spine=[];cut=[]
    for j in range(65):
        t=j/64;x=8+(tx-8)*t
        lower=(h+1/sy)*(1-t)+ty*t+4*arch*t*(1-t)
        shoulder=.32 if style in ('abyssal','crimson') else .12
        width=b*(1-t*t)*(1+shoulder*math.sin(math.pi*t))
        cut.append((x,lower));spine.append((x,lower+width))
    poly=Polygon([(8+.7,spine[0][1])]+spine+[(tx-.02,ty-.02)]+cut[-2::-1]+[(8+.7,cut[0][1])])
    return poly,h,r,max(y for x,y in spine)-h,tx,ty,spine,cut

def openings(m,outer,h,r,crest,carve):
    style=STYLES[m['id']]
    count=4 if style=='abyssal' else 3 if style in ('lunar','spectral','crimson') else 2
    for j in range(count):
        t=.17+j*(.17 if count==4 else .20);x=8-r*t
        line=outer.intersection(LineString([(x,h-12),(x,h+crest+2)]));lo,hi=line.bounds[1],line.bounds[3];y=(lo+hi)/2
        span=min(r*.065,(hi-lo)*.45,2.2)
        if style=='abyssal':hole=Polygon([(x-span,y),(x-span*.25,y+.65),(x+span,y+.15),(x+span*.4,y-.7)])
        elif style=='lunar':hole=Polygon([(x-span,y-.3),(x+span,y-.3),(x+span*.5,y+.7)])
        elif style=='spectral':hole=unary_union([box(x-.25,y-.8,x+.25,y+.8),box(x-.8,y-.25,x+.8,y+.25)])
        elif style=='crimson':hole=Polygon([(x-span,y-.25),(x,y+.55),(x+span,y+.25),(x,y-.55)])
        elif style=='raven':hole=box(x-.35,y-.65,x+.35,y+.65)
        else:hole=box(x-span,y-.4,x+span,y+.4)
        carve(hole)

def mount_details(w,core,h,r,crest,depth,spine):
    from scythe_v19 import magical,components,crystal_sprout
    from greatsword_v9 import extrude
    style=STYLES[w.m['id']];first=len(w.meshes)+len(w.boxes)
    role='rune' if magical(w.m) else 'gem' if w.m['gem'] else 'trim'
    dd=max(1.25,min(1.7,depth*.45+1));x=8-r*.035;y=h+1.4
    # A forked collar instead of the old tall rectangular shield.
    fork=Polygon([(x-1.4,y-2),(x-1.05,y+.5),(x-2.7,y+2.5),(x-2.1,y+3),(x,y+1.1),(x+1.4,y+2.4),(x+1.8,y+1.7),(x+.7,y),(x+.8,y-2)])
    voxel(w,'s19_mount_fork',fork,'metal',dd,grid=.25)
    for dy in (-1.35,-.6):w.c('s19_mount_wrap',x,y+dy,2.4,.3,'binding',d=dd+.2)
    # Eyes/sigil: attached through a narrow solid setting on both faces.
    w.c('s19_mount_eye_setting',x,y+.25,1.45,1.35,'trim',d=dd+.22)
    for sign in (-1,1):
        w.c('s19_mount_symbol',x,y+.48,.55,.65,role,z=8+sign*(dd/2+.16),d=.16)
    # Curved-in-plan ribs are clipped to the blade so its holes stay open.
    for band in (0,1):
        guides=[]
        for j in range(5,53):
            t=j/64;s=spine[j];guides.append((s[0],s[1]-(.55+band*.8)*(1-t)))
        rib=LineString(guides).buffer(.18 if style!='relic' else .25,cap_style=2,join_style=2)
        cs={q for q in core if rib.covers(Point((q[0]+.5)*.5,(q[1]+.5)*.5))}
        for group in components(cs):extrude(w,'s19_mount_vein',group,'trim' if band==0 else 'metal',1.1+band*.12)
    if style=='raven':
        # Beak, brow, and tiered black feathers from reference 4.
        beak=Polygon([(x-.4,y+2),(x+1.0,y+2.5),(x+1.9,y+1.6),(x+.7,y+1.2),(x,y+.7)])
        voxel(w,'s19_mount_beak',beak,'trim',dd+.1,grid=.25)
        for j in range(4):
            xx=x+.6+j*.25;yy=y+1.3-j*.6
            feather=Polygon([(xx-.4,yy-.2),(xx+.1,yy+.6),(xx+3.8-j*.35,yy+1.4),(xx+2.0,yy-.2),(xx+.5,yy-.6)])
            voxel(w,'s19_mount_raven_feather',feather,'wood' if j%2 else 'metal',.45+j*.12,grid=.25)
    elif style in ('crimson','abyssal'):
        for j in range(3):
            xx=x-.9+j*.75;yy=y+1.4+j*.3
            horn=Polygon([(xx-.35,yy-.5),(xx-.25,yy+.7),(xx-1,yy+2.7+j*.25),(xx+.2,yy+2),(xx+.55,yy+.2)])
            voxel(w,'s19_mount_hook',horn,'metal',.65+j*.12,grid=.25)
        # A winding pair of angular straps above the hand, like references 1/6.
        for sign in (-1,1):
            line=LineString([(8,h-1),(8+sign*.8,h-3),(8-sign*.7,h-5.2),(8+sign*.5,h-7.3),(8,h-9)])
            voxel(w,'s19_mount_twined_strap',line.buffer(.20,cap_style=2,join_style=2),'metal',.9,grid=.25)
    elif style=='spectral':
        for j,dx in enumerate((-1.0,0,1.0)):
            crown=Polygon([(x+dx-.35,y+1),(x+dx-.3,y+2),(x+dx+.1,y+3.5+(j%2)),(x+dx+.35,y+2),(x+dx+.3,y+1)])
            voxel(w,'s19_mount_crown',crown,'trim',.65,grid=.25)
    if w.m['gem']:
        for j,dx in enumerate((-.6,.65)):
            crystal_sprout(w,x+dx,y+1,(dx*.8,2.8+j*1.1,(-1 if j else 1)*1.4),j,prefix='s19_mount_crystal_')
    # Small bolts are supported by the collar, not placed across the palm.
    for dx in (-.7,.7):w.c('s19_mount_bolt',x+dx,y+.4,.3,.3,'trim',d=dd+.3)
    w.scythe_mount_detail_count=len(w.meshes)+len(w.boxes)-first

def rear_geometry(w,h,br,rh,depth):
    from scythe_v19 import DESIGNS,magical,crystal_sprout,components
    from greatsword_v9 import extrude
    style=STYLES[w.m['id']];idx=list(STYLES).index(w.m['id']);first=len(w.meshes)+len(w.boxes)
    reach=br*(.65 if style in ('raven','abyssal') else .50);rise=max(2,rh*.42);rd=max(.65,depth*.45)
    shapes={
     'relic':[(0,-1),(0,2),(.28,2.4),(.38,1.2),(.95,1.3),(1,.6),(.45,.4),(.6,-1.1),(.34,-1.6)],
     'lunar':[(0,-1),(0,2),(.38,2.8),(.9,2.6),(.60,1.9),(.35,1),(.45,-.7),(.80,-2),(.36,-1.4)],
     'raven':[(0,-1),(0,2),(.3,2.8),(1,2.5),(.65,1.7),(.95,1),(.65,.5),(.85,-.5),(.4,-1)],
     'crimson':[(0,-1),(0,2),(.30,2.5),(.8,3),(.6,1.8),(.35,1),(.5,.1),(1,-.3),(.7,-1),(.35,-.8),(.55,-2.2),(.15,-1.5)],
     'spectral':[(0,-1),(0,2),(.25,2.4),(.45,3.3),(.5,1.7),(1,2.6),(.75,1),(.5,.7),(.9,-.4),(.5,-.2),(.4,-1.7)],
     'abyssal':[(0,-1),(0,2),(.25,2.4),(.55,3),(.4,1.6),(1,2.4),(.85,.8),(.50,.3),(.95,-1.2),(.50,-.8),(.6,-2.7),(.2,-1.7)],
    }
    region=Polygon([(8+u*reach,h+1+v*rise/2) for u,v in shapes[style]])
    # Eyes/openings in the organic rear are small and genuinely hollow.
    if style=='abyssal':
        x=8+reach*.35;y=h+1+rise*.25
        hole=Polygon([(x-.8,y),(x,y+.5),(x+.8,y),(x,y-.5)])
        if region.contains(hole.buffer(.4)):region=region.difference(hole)
    legacy=DESIGNS[w.m['id']][7]
    voxel(w,'s19_rear_'+legacy,region,'crystal_blade' if w.m['gem'] else 'metal',rd,grid=.5)
    cells=set(map(tuple,w.meshes[-1]['voxel_cells']))
    rim={q for q in cells if any((q[0]+a,q[1]+b) not in cells for a,b in ((1,0),(-1,0),(0,1),(0,-1)))}
    for group in components(rim):extrude(w,'s19_rear_detail_rim',group,'trim',rd+.15)
    def at(u,v):
        q=min(cells,key=lambda q:abs((q[0]+.5)*.5-(8+u*reach))+abs((q[1]+.5)*.5-(h+1+v*rise)))
        return ((q[0]+.5)*.5,(q[1]+.5)*.5)
    for j in range(3):
        x,y=at(.2+j*.24,.35-j*.20)
        if style=='raven':
            pts=[(x-.4,y-.2),(x+.2,y+.4),(x+3.2-j*.3,y+1.2),(x+1.8,y-.4),(x+.2,y-.5)]
        else:pts=[(x-.3,y-.3),(x-.3,y+.5),(x+.5,y+1.8),(x+.7,y+.7),(x+1.7,y+.4),(x+.6,y-.4)]
        voxel(w,'s19_rear_detail_feather' if style=='raven' else 's19_rear_detail_hook',Polygon(pts),'wood' if style=='raven' else 'metal',.45+j*.12,grid=.25)
    for j in range(2):
        x,y=at(.25+j*.45,.2-j*.20)
        w.c('s19_rear_detail_stud',x,y-.2,.5,.5,'trim',d=rd+.3)
        for sign in (-1,1):w.c('s19_rear_detail_eye',x,y-.12,.25,.25,'rune' if magical(w.m) else 'gem' if w.m['gem'] else 'metal',z=8+sign*(rd/2+.18),d=.16)
    if style in ('raven','crimson','spectral'):
        x,y=at(.2,-.30);length=1.8+(idx%3)*.3
        w.c('s19_rear_detail_tether',x,y-length,.25,length+.15,'binding',d=.35)
        w.c('s19_rear_detail_talisman',x,y-length-.65,.65,.9,'rune' if magical(w.m) else 'trim',d=.5)
    if w.m['gem']:
        for j,(u,v) in enumerate(((.2,.45),(.55,.4),(.75,-.2))):
            x,y=at(u,v);size=2.3+(idx+j)%3*.5
            crystal_sprout(w,x,y,(size*.4,size*(.7 if j<2 else -.5),size*(.55 if j%2==0 else -.5)),j)
    w.scythe_rear_detail_count=len(w.meshes)+len(w.boxes)-first
    w.scythe_rear_concept_parts=0
    return cells,rd
