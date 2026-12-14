"""Thin, supported rear heads adapted from Lorenzo's nine scythe images."""
import math
from weapon_mesh import Polygon,Point
from shapely.geometry import LineString,box
from weapon_fantasy_v5 import voxel

GROUPS={
 'jewelled':'platinum orichalcum sapphire topaz solar_crystal',
 'infernal':'brasanium ignite furorite blood_crystal ruby',
 'spectral':'astralium fulgurite tempestite spirit_crystal quartz',
 'organic':'umbrite abyssite eclipsite emerald amethyst void_crystal jade',
 'thorned':'adamantite tungsten bismuth vaporite glacite glacial_crystal',
 'lunar':'silver mithril titanium chromium stainless_steel electrum nickel',
 'relic':'tin lead zinc copper iron bronze brass steel nickel_steel tungsten_carbide resolvite',
 'raven':'cobalt umbralium couragite esperite damascus_steel',
 'seraph':'ethereal_crystal aurorite luminium gold solarite',
}
MOTIFS={mid:motif for motif,names in GROUPS.items() for mid in names.split()}
LABELS={'jewelled':'Caveira, filigrana e cristal engastado','infernal':'Gancho de contra-lâmina','spectral':'Três aletas espectrais','organic':'Nervuras e espinhos vazados','thorned':'Ganchos e filigrana angular','lunar':'Crescente traseiro vazado','relic':'Articulação bifurcada e rebites','raven':'Caveira e penas sobrepostas','seraph':'Joia central e asas vazadas'}

def rear_geometry(w,h,br,rh,depth):
    from scythe_v19 import DESIGNS,components,crystal_sprout,magical
    from greatsword_v9 import extrude
    mid=w.m['id'];motif=MOTIFS[mid];idx=list(MOTIFS).index(mid);first=len(w.meshes)+len(w.boxes)
    length=max(3.2,br*(.72 if motif in ('seraph','raven','organic','infernal') else .60))+(idx%4)*.12
    height=max(2.0,rh*.50)*(1+(idx%3)*.035);rd=max(.65,depth*.45)
    def poly(points):return Polygon([(8+u*length,h+1+v*height) for u,v in points])
    outlines={
     'jewelled':[(0,-.65),(0,.75),(.25,1),(.55,.7),(.85,.3),(.68,-.25),(.4,-.15),(.22,-.6)],
     'infernal':[(0,-.6),(0,.7),(.23,1.1),(.62,1.25),(1,.70),(.83,.63),(.60,.82),(.43,.55),(.46,.04),(.67,-.35),(.88,-.95),(.48,-.65),(.12,-.15)],
     'spectral':[(0,-.65),(0,.7),(.3,.85),(.52,.5),(.55,-.30),(.27,-.5)],
     'organic':[(0,-.7),(0,.75),(.23,1),(.53,1.25),(.40,.65),(1,.95),(.82,.35),(.53,.1),(.98,-.5),(.52,-.3),(.64,-1.1),(.18,-.65)],
     'thorned':[(0,-.6),(0,.7),(.25,1.1),(.55,1.2),(.42,.6),(.85,.85),(.68,.18),(.9,-.35),(.45,-.2),(.55,-.85),(.18,-.5)],
     'lunar':[(0,-.55),(0,.7),(.35,1),(.85,.8),(.58,.55),(.30,.35),(.40,-.3),(.78,-.75),(.32,-.6)],
     'relic':[(0,-.55),(0,.55),(.24,.7),(.40,.36),(.95,.40),(1,.12),(.42,.02),(.58,-.45),(.28,-.65)],
     'raven':[(0,-.6),(0,.75),(.28,1),(.58,.7),(.65,-.3),(.30,-.6)],
     'seraph':[(0,-.55),(0,.65),(.30,.85),(.58,.45),(.60,-.3),(.3,-.65)],
    }
    region=poly(outlines[motif])
    if motif in ('organic','relic','lunar'):
        cx=8+length*.27;cy=h+1+height*.25
        hole=Polygon([(cx-.6,cy),(cx,cy+.45),(cx+.65,cy),(cx,cy-.4)])
        if region.contains(hole.buffer(.35)):region=region.difference(hole)
    voxel(w,'s19_rear_'+DESIGNS[mid][7],region,'crystal_blade' if w.m['gem'] else 'metal',rd,grid=.5)
    cells=set(map(tuple,w.meshes[-1]['voxel_cells']))
    def at(u,v):
        target=(8+u*length,h+1+v*height)
        q=min(cells,key=lambda q:abs((q[0]+.5)*.5-target[0])+abs((q[1]+.5)*.5-target[1]))
        return ((q[0]+.5)*.5,(q[1]+.5)*.5)
    def strip(name,points,width=.24,dd=.55,role='trim',z=8):
        voxel(w,'s19_rear_detail_'+name,LineString(points).buffer(width,cap_style=2,join_style=2),role,dd,z=z,grid=.25)
    def local(points):return [(8+u*length,h+1+v*height) for u,v in points]
    def rim(name,shape,dd=.65):
        border=shape.difference(shape.buffer(-.30,join_style=2))
        voxel(w,'s19_rear_detail_'+name,border,'trim',dd,grid=.25)
    def leaf(name,start,end,width,dd=.55,hollow=False,role='metal'):
        dx,dy=end[0]-start[0],end[1]-start[1];dist=math.hypot(dx,dy);nx,ny=-dy/dist,dx/dist
        def p(t,offset):return (start[0]+dx*t+nx*offset,start[1]+dy*t+ny*offset)
        shape=Polygon([p(0,-.35),p(.35,-width*.5),p(.72,-width*.30),end,p(.64,width*.45),p(.24,width*.5),p(0,.35)])
        if hollow:
            hole=Polygon([p(.27,-width*.13),p(.69,0),p(.38,width*.18)])
            if shape.contains(hole.buffer(.18)):shape=shape.difference(hole)
        voxel(w,'s19_rear_detail_'+name,shape,role,dd,grid=.25)
        if hollow:rim(name+'_rim',shape,dd+.15)
        else:strip(name+'_quill',[start,p(.72,0)],.14,dd+.12,'trim')
    # A fine perimeter binds the ornament to the main blade's rear neck.
    boundary={q for q in cells if any((q[0]+a,q[1]+b) not in cells for a,b in ((1,0),(-1,0),(0,1),(0,-1)))}
    for group in components(boundary):extrude(w,'s19_rear_detail_root_rim',group,'trim',rd+.12)
    center=at(.20,.13)
    def skull(cx,cy,scale=1):
        outline=[(-1.25,-.35),(-1.15,.95),(-.7,1.45),(.7,1.45),(1.15,.95),(1.25,-.35),(.7,-.85),(.5,-1.35),(-.5,-1.35),(-.7,-.85)]
        shape=Polygon([(cx+x*scale,cy+y*scale) for x,y in outline])
        eyes=[box(cx+sign*.58*scale-.28*scale,cy+.15*scale,cx+sign*.58*scale+.28*scale,cy+.75*scale) for sign in (-1,1)]
        nose=Polygon([(cx,cy+.05*scale),(cx+.23*scale,cy-.4*scale),(cx-.23*scale,cy-.4*scale)])
        for hole in eyes+[nose]:shape=shape.difference(hole)
        for sign in (-1,1):
            voxel(w,'s19_rear_detail_skull',shape,'ivory',.25,z=8+sign*(rd/2+.07),grid=.25)
            for eye in eyes:voxel(w,'s19_rear_detail_eye_socket',eye,'wood',.12,z=8+sign*(rd/2+.02),grid=.25)
        for dx in (-.32,.32):w.c('s19_rear_detail_tooth',cx+dx*scale,cy-1.2*scale,.25,.45*scale,'ivory',d=rd+.28)
    def jewel(cx,cy,radius=1):
        shape=Polygon([(cx,cy+radius),(cx+radius*.75,cy),(cx,cy-radius),(cx-radius*.75,cy)])
        voxel(w,'s19_rear_detail_jewel_setting',shape,'trim',rd+.20,grid=.25)
        inner=shape.buffer(-max(.16,radius*.20),join_style=2)
        for sign in (-1,1):voxel(w,'s19_rear_detail_jewel',inner,'rune' if magical(w.m) else 'gem',.2,z=8+sign*(rd/2+.12),grid=.25)
    if motif=='jewelled':
        skull_x,skull_y=max(10.5,center[0]+.8),center[1]-.25
        skull(skull_x,skull_y,.92)
        a=at(.38,.48);b=at(.52,.15)
        strip('gilded_scroll', [a,(a[0]+.6,a[1]+.7),(a[0]+1.6,a[1]+.6),(a[0]+1.8,a[1]-.1),b],.20,.48)
        strip('lower_scroll',[center,(center[0]+1.1,center[1]-1),(center[0]+2.1,center[1]-.8),(center[0]+2.2,center[1]-.2)],.18,.50)
        jewel_pos=(skull_x,skull_y+2.3)
        strip('upper_jewel_stem',[at(.40,.50),jewel_pos],.22,.7)
        jewel(*jewel_pos,.65)
    elif motif=='infernal':
        # The large backward sickle from reference 2, with two small root horns.
        strip('hook_vein',local([(.08,.15),(.3,.7),(.60,.95),(.85,.7)]),.19,.72)
        for j in range(2):
            start=at(.18+j*.13,.45-j*.7)
            leaf('root_horn',start,(start[0]+1.1,start[1]+(1 if j==0 else -1)*2.5),.9,.55)
        jewel(*center,.75)
    elif motif=='spectral':
        # Three distinct curved, pierced energy vanes from reference 3.
        for j in range(3):
            start=at(.20,.40-j*.38)
            end=(8+length*(1.05-j*.08),h+1+height*(1.2-j*.95))
            leaf('spectral_vane',start,end,1.6-j*.12,.45+j*.08,True,'rune' if magical(w.m) else 'metal')
        jewel(*center,.9)
    elif motif=='organic':
        for j in range(4):
            start=at(.18+j*.12,.55-j*.32)
            end=(start[0]+length*(.55-j*.055),start[1]+height*(.65-j*.42))
            leaf('organic_spine',start,end,1.1,.45+j*.07,True)
        strip('organic_vein',local([(.05,-.3),(.25,.15),(.5,.35),(.82,.8)]),.19,.75,'rune' if magical(w.m) else 'trim')
    elif motif=='thorned':
        for j in range(3):
            start=at(.17+j*.14,.45-j*.35);sign=1 if j!=1 else -1
            strip('scroll_branch',[start,(start[0]+1,start[1]+sign*.5),(start[0]+1.6,start[1]+sign*1.5),(start[0]+.9,start[1]+sign*2)],.19,.48+j*.08)
            leaf('branch_tip',(start[0]+1,start[1]+sign*.5),(start[0]+2.6,start[1]+sign*1.9),.7,.45)
    elif motif=='lunar':
        strip('crescent_inlay',local([(.02,-.2),(.18,.45),(.45,.70),(.65,.67)]),.17,.70)
        start=at(.25,-.25)
        leaf('lower_crescent_tip',start,(start[0]+1.8,start[1]-2),.85,.5,True)
        jewel(*center,.65)
    elif motif=='relic':
        # A visible hinge axle and two diagonal reinforcing arms, reference 7.
        for sign in (-1,1):
            strip('hinge_brace',[center,at(.72,sign*.2)],.23,rd+.10,'metal')
        w.c('s19_rear_detail_axle',center[0],center[1]-.55,1.1,1.1,'trim',d=rd+.3)
        for j in range(3):
            x,y=at(.15+j*.23,.22-j*.11)
            w.c('s19_rear_detail_rivet',x,y-.15,.3,.3,'metal',d=rd+.38)
        for dy in (-.6,-1.15):w.c('s19_rear_detail_wrap',center[0]-.5,center[1]+dy,1.6,.25,'binding',d=rd+.2)
    elif motif=='raven':
        skull(max(10.4,center[0]+.8),center[1],.85)
        for j in range(5):
            start=at(.20,.5-j*.22)
            end=(8+length*(1.15-j*.055),h+1+height*(1.15-j*.53))
            leaf('raven_feather',start,end,1.0,.42+j*.07,False,'wood')
    elif motif=='seraph':
        jewel(*center,1.15)
        for j,(u,v) in enumerate(((1.05,1.5),(1.3,.55),(1.05,-.65))):
            start=at(.25,.4-j*.35)
            leaf('seraph_wing',start,(8+length*u,h+1+height*v),2.0-j*.18,.45+j*.07,True,'metal')
        for sign in (-1,1):
            start=at(.25,sign*.3)
            strip('seraph_scroll',[start,(start[0]+1,start[1]+sign*.8),(start[0]+1.8,start[1]+sign*.55)],.16,.5)
    # Small supported talismans echo the ribbons/cords without crossing the hand.
    if motif in ('raven','thorned','spectral'):
        x,y=at(.15,-.35);length_drop=1.7+(idx%3)*.2
        w.c('s19_rear_detail_tether',x,y-length_drop,.25,length_drop+.15,'binding',d=.35)
        w.c('s19_rear_detail_talisman',x,y-length_drop-.5,.6,.75,'rune' if magical(w.m) else 'trim',d=.5)
    if w.m['gem'] or motif=='jewelled':
        count=3 if w.m['gem'] else 1
        for j in range(count):
            x,y=at(.55 if j==0 else .22+j*.2,.3-j*.25)
            if motif=='jewelled' and j==0:
                anchor=at(.72,.50);x,y=anchor[0],anchor[1]+.8
                strip('crystal_collet',[anchor,(x,y)],.27,.7,'trim')
                vector=(4.3,1.2,1.6)
            elif motif=='jewelled':
                x,y=at(.85,.35 if j==1 else -.12)
                vector=(1.5,1.5 if j==1 else -1.6,-1.2 if j==1 else 1.3)
            else:
                size=2.5+(idx+j)%3*.45;vector=(size*.4,size*(.65 if j<2 else -.5),size*(.5 if j%2==0 else -.5))
            crystal_sprout(w,x,y,vector,j)
    w.scythe_rear_detail_count=len(w.meshes)+len(w.boxes)-first
    w.scythe_rear_concept_parts=0;w.scythe_rear_motif=motif
    return cells,rd
