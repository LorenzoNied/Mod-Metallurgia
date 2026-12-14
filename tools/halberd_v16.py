"""V16 halberds: distinct axe, apical spear, beak, sockets and rectangular hafts.

Recipes are authored per mineral. All final surfaces follow an orthogonal voxel
contour; crystal translucency is confined to the external cutting perimeter.
"""
import math

# shaft, upper spike length, axe reach, axe height, axe outline, rear beak,
# piercing motif, spear outline, socket structure, wrap, butt, graft, wood, theme, tip offset
DESIGNS={
 'tin':(40,12,7,11,'square','straight','slot','spear','straight','bands','square',None,'ash','Alabarda do artesão',0),
 'lead':(42,13,9,12,'block','hammer','bridges','bastion','bastion','double','block',None,'dark','Baluarte de chumbo',.25),
 'zinc':(42,14,7.5,12,'notch','fork','glyph','ridge','fork','rail','fork',None,'ash','Dentes galvanizados',0),
 'silver':(45,15,9,15,'crescent','moon','moon','moon','crescent','diamond','crescent','crescent','ebony','Lua perfurada',.25),
 'nickel':(43,13.5,8,12.5,'parallel','straight','twin','parallel','frame','ladder','cage',None,'dark','Ponte acetinada',-.25),
 'cobalt':(46,16,9,14,'wing','talon','glyph','hawk','wing','diagonal','wing','feathers','redwood','Falcão de cobalto',.5),
 'titanium':(48,17,7,13,'clip','needle','slot','needle','fork','stitch','fork',None,'ash','Asa de vanguarda',0),
 'platinum':(46,16,9.5,14,'crown','talon','cross','royal','crown','diamond','crown',None,'ivory','Coroa palaciana',.25),
 'brasanium':(51,18,11.5,19,'fang','dragon','bridges','fang','talon','embers','fang','claws','charred','Mandíbula da fornalha',.5),
 'umbralium':(49,17,10.5,18,'crescent','moon','moon','hook','eclipse','broken','crescent','crescent','ebony','Crescente oculto',.75),
 'tungsten':(48,16,11,15,'block','hammer','slot','bastion','bastion','rail','block',None,'dark','Alabarda de cerco',0),
 'astralium':(57,21,12,20,'star','comet','star','comet','orbit','stars','star','constellation','astral','Cartografia celeste',.25),
 'chromium':(45,15.5,8,13,'clip','needle','twin','lancet','frame','rail','square',None,'ash','Gume espelhado',-.25),
 'bismuth':(47,16,10.5,16,'terrace','stairs','slot','terrace','stairs','terrace','steps',None,'violet','Espiral de terraços',.25),
 'orichalcum':(49,17,10,17,'wave','anchor','glyph','wave','tide','wave','anchor','fins','redwood','Relíquia das marés',.5),
 'mithril':(53,20,10.5,19,'feather','talon','eye','elven','wing','frost','star','feathers','ivory','Pluma de geada',.25),
 'adamantite':(54,19,12.5,18,'thorn','dragon','twin','thorn','talon','chevron','shield','claws','charred','Espinhos da fortaleza',-.25),
 'luminium':(50,17,10,17,'leaf','branch','leaf','bud','roots','vine','seed','roots','forest','Ramo luminoso',.25),
 'ignite':(55,20,13,21,'flame','dragon','bridges','flame','flame','embers','fang','flame','charred','Coroa da caldeira',.75),
 'glacite':(54,19.5,11.5,20,'ice','shard','bridges','ice','ice','frost','fork','prisms','frost','Lâmina da geada',0),
 'umbrite':(54,20,11,20,'hook','moon','offset','recurve','eclipse','broken','crescent','fractures','ebony','Gancho do exílio',.75),
 'solarite':(53,18,11.5,18,'sun','ray','eye','radiant','sun','sun','sun','rays','redwood','Estandarte da aurora',0),
 'fulgurite':(55,20,10,19,'bolt','bolt','offset','bolt','lightning','lightning','bolt','circuit','violet','Arco do trovão',.5),
 'abyssite':(54,19,12,20,'fin','anchor','twin','fin','tide','wave','anchor','fins','abyss','Gancho do abismo',-.5),
 'resolvite':(51,18,10.5,17,'shield','hammer','bridges','ridge','bastion','ladder','shield',None,'ivory','Vigília da vontade',.25),
 'couragite':(52,18.5,11,17,'wing','talon','cross','lion','wing','chevron','sun','claws','redwood','Leão da vanguarda',0),
 'furorite':(56,21,14,22,'fang','dragon','slot','barb','talon','embers','fang','claws','charred','Carniceira carmesim',.75),
 'esperite':(53,18,11.5,19,'willow','branch','leaf','willow','roots','vine','seed','roots','forest','Raízes da esperança',.5),
 'gold':(41,13.5,8.5,13,'sun','ray','eye','ceremonial','sun','sun','sun',None,'redwood','Insígnia votiva',0),
 'copper':(41,12.5,7.5,12,'leaf','branch','slot','leaf','leaf','bands','seed','roots','redwood','Folha de cobre',.25),
 'iron':(43,14,8,12.5,'square','straight','slot','spear','straight','stitch','shield',None,'ash','Alabarda do ferreiro',.25),
 'bronze':(44,15,9,14,'ancient','anchor','glyph','ancient','tide','wave','anchor',None,'dark','Lâmina do templo',0),
 'brass':(43,14.5,9,13.5,'lantern','fork','cross','ridge','frame','ladder','cage',None,'dark','Lanterna de latão',.5),
 'electrum':(47,16.5,10,15.5,'duality','moon','twin','duality','duality','duality','star','duality','redwood','Eclipse de duas ligas',-.25),
 'steel':(47,16,9.5,14.5,'knight','straight','slot','knight','swept','chevron','shield',None,'ash','Guarda de cavalaria',0),
 'nickel_steel':(50,17.5,11,15.5,'parallel','hammer','bridges','parallel','bastion','rail','block',None,'dark','Espinha reforçada',.5),
 'tungsten_carbide':(57,20,13.5,20,'monolith','stairs','bridges','monolith','stairs','terrace','steps',None,'charred','Monólito de ruptura',0),
 'aurorite':(59,22,12.5,21,'star','comet','twin','comet','orbit','stars','cage','constellation','astral','Aurora boreal',-.5),
 'stainless_steel':(46,15.5,8.5,14,'clip','talon','glyph','lancet','straight','diagonal','wing',None,'ash','Sentinela polida',-.25),
 'damascus_steel':(49,17,10,16,'wave','moon','glyph','saber','swept','folded','crescent',None,'dark','Aço de ondas dobradas',.5),
 'vaporite':(57,21,12,21,'duality','shard','twin','duality','duality','duality','fork','duality','frost','Duas estações',.5),
 'eclipsite':(59,21.5,12,22,'hook','moon','offset','recurve','eclipse','duality','sun','crescent','ebony','Crescente do eclipse',-.75),
 'tempestite':(60,22,11,21,'bolt','bolt','twin','bolt','lightning','lightning','bolt','circuit','abyss','Tormenta em degraus',-.5),
 'jade':(46,15,9.5,15,'willow','branch','leaf','willow','leaf','vine','seed','roots','forest','Jardim de jade',-.25),
 'ruby':(49,17,10.5,17,'crown','dragon','eye','ruby','crown','diamond','crown',None,'redwood','Coração rubro',.25),
 'sapphire':(50,18,10,17.5,'fin','anchor','twin','fin','tide','wave','anchor','fins','abyss','Barbatana real',.25),
 'topaz':(47,16,9.5,15.5,'wing','talon','eye','hawk','wing','diamond','sun',None,'redwood','Falcão de âmbar',-.5),
 'emerald':(49,17,11,18,'terrace','branch','leaf','terrace','roots','vine','steps','roots','forest','Terraços da floresta',.25),
 'amethyst':(49,17.5,11.5,18,'geode','shard','glyph','geode','crystal','diamond','crown','prisms','violet','Geodo coroado',-.5),
 'quartz':(46,15.5,9,15,'ice','shard','slot','shard','crystal','rail','fork',None,'ivory','Crescente leitoso',.5),
 'ethereal_crystal':(62,23,12,23,'feather','talon','twin','seraph','wing','stars','wing','feathers','ivory','Asas do serafim',.25),
 'blood_crystal':(59,22,14,23,'dragon','dragon','glyph','dragon','talon','embers','fang','claws','charred','Mandíbula dracônica',-.75),
 'void_crystal':(61,22.5,12.5,24,'hook','moon','offset','hook','eclipse','broken','crescent','fractures','ebony','Crescente espectral',-.75),
 'solar_crystal':(57,21,13.5,21,'sun','ray','star','radiant','sun','sun','sun','rays','redwood','Sol imperial',.25),
 'glacial_crystal':(60,22,13,23,'ice','shard','bridges','ice','ice','frost','fork','prisms','frost','Prisma glacial',.25),
 'spirit_crystal':(59,21.5,12,22,'ritual','branch','glyph','ritual','torii','spirit','cage','roots','forest','Portal dos espíritos',0),
}

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def hilt_profile(mid):
    d=DESIGNS[mid]
    ends={'straight':'cap','bastion':'shield','fork':'notch','frame':'plate','crescent':'moon','eclipse':'moon','wing':'feather','crown':'jewel','talon':'fang','orbit':'star','stairs':'step','tide':'fin','roots':'leaf','flame':'ember','ice':'prism','sun':'sun','lightning':'bolt','duality':'jewel','swept':'blade','leaf':'leaf','crystal':'prism','torii':'talisman'}
    return (d[13],d[8],3.5+d[2]*.18,.7+d[3]*.055,ends[d[8]],d[10],d[9],d[11])

def grip_center(mat):
    return DESIGNS[mat['id']][0]*.36/(.8+.2*mat['length'])

# Left axe contours in normalized head coordinates. Concave profiles are built
# with straight segments, then rasterized to half-unit stair steps.
AXES={
 'square':[(0,.28),(0,.72),(.35,.75),(.88,.9),(1,.82),(1,.10),(.78,.04),(.30,.25)],
 'block':[(0,.30),(0,.70),(.30,.72),(.40,.94),(1,.94),(1,.05),(.55,.05),(.40,.26)],
 'notch':[(0,.30),(0,.70),(.45,.72),(.60,1),(1,.90),(1,.62),(.87,.62),(.87,.46),(1,.46),(1,.08),(.55,.18),(.35,.29)],
 'crescent':[(0,.35),(0,.65),(.32,.68),(.72,.95),(1,1),(.82,.73),(.77,.5),(.84,.24),(1,0),(.66,.08),(.32,.32)],
 'parallel':[(0,.30),(0,.70),(.38,.73),(.55,.90),(1,.90),(1,.10),(.55,.10),(.38,.27)],
 'wing':[(0,.30),(0,.72),(.30,.8),(.65,1),(1,.96),(.90,.79),(.98,.64),(.88,.48),(.96,.34),(.80,.16),(.38,.22)],
 'clip':[(0,.30),(0,.70),(.30,.76),(.66,1),(1,.74),(1,.04),(.68,.14),(.32,.27)],
 'crown':[(0,.30),(0,.70),(.30,.80),(.42,1),(.60,.86),(.80,1),(1,.82),(1,.10),(.7,.04),(.38,.26)],
 'fang':[(0,.30),(0,.72),(.32,.76),(.60,.96),(.88,1),(1,.78),(.88,.66),(1,.52),(.85,.36),(.93,.12),(.69,0),(.45,.25)],
 'star':[(0,.30),(0,.70),(.28,.75),(.56,1),(.68,.84),(.96,.96),(.9,.72),(1,.50),(.88,.31),(.96,.05),(.65,.18),(.46,.02),(.30,.26)],
 'terrace':[(0,.28),(0,.72),(.28,.72),(.28,.86),(.55,.86),(.55,1),(1,1),(1,.08),(.75,.08),(.75,.18),(.5,.18),(.5,.28)],
 'wave':[(0,.30),(0,.70),(.32,.82),(.52,.76),(.76,1),(1,.92),(.88,.68),(.96,.42),(.87,.20),(1,0),(.70,.10),(.35,.27)],
 'feather':[(0,.33),(0,.69),(.3,.80),(.52,1),(.72,.96),(1,.82),(.84,.72),(.97,.61),(.80,.51),(.93,.40),(.76,.25),(.56,.08),(.36,.27)],
 'thorn':[(0,.27),(0,.72),(.40,.76),(.62,1),(.8,.79),(1,.87),(.92,.65),(1,.45),(.85,.30),(.92,0),(.65,.12),(.38,.25)],
 'leaf':[(0,.34),(0,.68),(.38,.82),(.78,1),(1,.84),(.94,.52),(.82,.22),(.60,.02),(.32,.26)],
 'flame':[(0,.30),(0,.74),(.34,.8),(.53,1),(.72,.82),(.88,1),(1,.80),(.86,.63),(.98,.45),(.83,.20),(.64,0),(.49,.23)],
 'ice':[(0,.30),(0,.72),(.31,.77),(.55,1),(.70,.85),(.91,.98),(1,.75),(.88,.65),(1,.40),(.88,.18),(.67,0),(.39,.25)],
 'hook':[(0,.34),(0,.69),(.32,.78),(.67,.96),(1,1),(.86,.76),(.8,.52),(.86,.28),(.99,.1),(.82,0),(.66,.17),(.32,.27)],
 'sun':[(0,.30),(0,.7),(.30,.76),(.48,1),(.65,.84),(.84,.96),(1,.78),(.93,.60),(1,.46),(.90,.24),(.76,.02),(.56,.16),(.40,.25)],
 'bolt':[(0,.30),(0,.70),(.42,.74),(.70,1),(.62,.72),(1,.78),(.83,.51),(.96,.37),(.67,0),(.72,.30),(.38,.27)],
 'fin':[(0,.30),(0,.72),(.34,.80),(.56,1),(.76,.82),(1,.84),(.90,.61),(1,.36),(.75,.10),(.50,.02),(.35,.27)],
 'shield':[(0,.30),(0,.70),(.35,.80),(.74,.93),(1,.74),(1,.32),(.72,.03),(.38,.25)],
 'willow':[(0,.32),(0,.70),(.38,.82),(.73,1),(1,.83),(.91,.60),(.84,.38),(.94,.12),(.77,0),(.45,.22)],
 'ancient':[(0,.30),(0,.70),(.35,.76),(.70,.94),(1,.83),(1,.35),(.87,.12),(.65,.02),(.32,.25)],
 'lantern':[(0,.30),(0,.70),(.30,.72),(.55,1),(1,.87),(1,.12),(.65,.02),(.30,.28)],
 'duality':[(0,.3),(0,.7),(.34,.77),(.66,1),(1,.85),(.88,.61),(.98,.50),(.85,.32),(.98,.08),(.69,.15),(.48,0),(.31,.26)],
 'knight':[(0,.30),(0,.70),(.35,.8),(.66,.97),(1,.85),(1,.31),(.85,.06),(.59,.13),(.35,.26)],
 'monolith':[(0,.30),(0,.70),(.35,.70),(.35,.86),(.65,.86),(.65,1),(1,1),(1,.04),(.70,.04),(.70,.16),(.36,.30)],
 'geode':[(0,.30),(0,.72),(.32,.82),(.54,1),(.69,.82),(.86,.96),(1,.78),(.92,.55),(1,.36),(.83,.15),(.60,0),(.36,.28)],
 'dragon':[(0,.28),(0,.74),(.36,.79),(.58,1),(.78,.86),(1,.94),(.90,.69),(1,.57),(.86,.40),(.99,.15),(.73,0),(.5,.25)],
 'ritual':[(0,.30),(0,.70),(.34,.76),(.34,.93),(.70,.93),(.80,1),(1,.87),(1,.09),(.80,0),(.56,.18),(.34,.28)],
}
BEAKS={
 'straight':[(0,-.9),(0,1.2),(.45,1), (1,-.5),(.48,-.1)],
 'needle':[(0,-.7),(0,1),(.45,.8),(1,-.1),(.45,-.1)],
 'hammer':[(0,-.9),(0,1),(.58,1),(.58,1.8),(1,1.8),(1,-1.7),(.58,-1.7),(.58,-.8)],
 'fork':[(0,-.9),(0,1),(.45,1.1),(1,1.6),(.8,.2),(1,-1.4),(.45,-.6)],
 'moon':[(0,-.8),(0,1),(.5,1.7),(1,.5),(.80,-1.3),(.4,-2.5),(.56,-.7),(.5,.05)],
 'talon':[(0,-.8),(0,1),(.55,1.2),(1,.3),(.73,-1.8),(.4,-2.6),(.5,-.5)],
 'dragon':[(0,-1),(0,1),(.4,1.6),(.8,1.1),(1,-.1),(.78,-2.3),(.5,-3.4),(.57,-1.4),(.25,-.5)],
 'comet':[(0,-.8),(0,1),(.38,1.6),(.72,1.25),(1,.1),(.73,-.5),(.5,-1.8),(.32,-.6)],
 'stairs':[(0,-.9),(0,1),(.4,1),(.4,1.6),(.75,1.6),(1,.5),(.75,-.7),(.45,-.7),(.45,-1.2)],
 'anchor':[(0,-.9),(0,1),(.5,1.5),(1,.8),(.85,-1.5),(.4,-2.4),(.55,-.5)],
 'branch':[(0,-.8),(0,1),(.45,1.45),(.72,2.5),(.8,.8),(1,.1),(.75,-1.1),(.4,-2),(.5,-.5)],
 'shard':[(0,-.9),(0,1),(.45,1.8),(.62,.8),(1,.4),(.8,-1.3),(.55,-2.1),(.45,-.5)],
 'ray':[(0,-.9),(0,1),(.4,1),(.6,2.2),(.7,.7),(1,.1),(.7,-.5),(.6,-1.8),(.38,-.6)],
 'bolt':[(0,-.8),(0,1),(.65,1.7),(.45,.4),(1,.3),(.52,-2.5),(.55,-.7)],
}

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel,line
    from greatsword_v9 import extrude
    from dagger_v13 import region_for,build_guard,root_ornament
    from pike_v15 import butt,meshify
    m=w.m;d=DESIGNS[m['id']];shaft,spike,reach,ah,shape,beak,pattern,tipshape=d[:8]
    sy=.8+.2*m['length'];h=shaft/sy;g=grip_center(m);idx=list(DESIGNS).index(m['id'])
    w.hilt=g;w.katana_grip=[8,g,8]
    voxel(w,'h16_haft',Polygon([(7.5,-.75),(8.5,-.75),(8.5,h+3),(7.5,h+3)]),'wood',.8,grid=.5)
    w.c('p15_grip',8,g-4.75,1.2,9.5,'binding',d=1)
    w.c('p15_second_grip',8,g+7.5,1.2,5,'binding',d=1)
    for y in (g-5.4,g+4.8,g+7,g+12.6):w.c('h16_grip_ferrule',8,y,1.6,.5,'trim',d=1.25)
    for i in range(3+idx%3):
        y=3+(h-14)*(i+1)/(4+idx%3)
        if abs(y-g)<6 or g+6.5<y<g+13.5:continue
        w.c('h16_haft_collar',8,y,1.7,.6,'metal' if i%2==0 else 'trim',d=1.3)
        if magical(m) and i%2==0:w.c('h16_haft_sigil',8,y+.1,.5,.4,'rune',z=7.27,d=.2)
    w.c('h16_butt_ferrule',8,-.4,1.8,1.5,'metal',d=1.4);butt(w,d[10])
    profile=hilt_profile(m['id']);build_guard(w,h-1,2,profile)
    # Metal spine connects all three head elements and carries the inset seal.
    w.c('h16_head_spine',8,h-4,1.8,12,'engraved',d=1.4)
    for side in (-1,1):
        for z in (7.46,8.54):w.c('h16_socket_langet',8+side*.5,h-7-idx%3*.5,.5,8+idx%3*.5,'metal',z=z,d=.2)
        for yy in (h-5.5,h-3):w.c('h16_socket_rivet',8+side*.5,yy,.5,.5,'trim',z=7.28,d=.18)
    for z in (7.20,8.80):w.c('h16_socket_seal',8,h+2.5,.9,1.5,'gem' if m['gem'] else 'rune' if magical(m) else 'trim',z=z,d=.2)
    aheight=ah/sy;ystart=h-2.5
    axe=Polygon([(8-u*reach,ystart+v*aheight) for u,v in AXES[shape]])
    backreach=3.5+reach*.18+(idx%3)*.25
    rear=Polygon([(8+u*backreach,h+3.2+v*(1.1+ah*.025)) for u,v in BEAKS[beak]])
    sd=[spike,h+5,2.1+reach*.065,tipshape,pattern,0,0,0,0,0,0,0,d[14]]
    spear,start,top,tipx,length=region_for(m,sd)
    assert axe.is_valid and rear.is_valid,(m['id'],'invalid head region')
    axis=box(7.25,h-3.5,8.75,h+9)
    outer=unary_union([axe,rear,spear,axis]);assert outer.geom_type=='Polygon',m['id']
    region=outer;cuts=[]
    def carve(hole):
        nonlocal region
        if outer.contains(hole.buffer(.65,join_style=2)):
            result=region.difference(hole)
            if result.geom_type=='Polygon':region=result;cuts.append(hole)
    # Motifs sit inside the broad cheek. Half-grid apertures are genuine holes.
    cx=round((8-reach*.57)*2)/2;cy=round((ystart+aheight*.53)*2)/2
    if pattern in ('glyph','cross','star','leaf','moon','eye'):
        glyph={'glyph':[(0,0),(0,1),(0,2),(1,1),(2,1)],'cross':[(-1,0),(0,-1),(0,0),(0,1),(1,0)],'star':[(0,-2),(0,-1),(-1,0),(0,0),(1,0),(0,1),(0,2)],'leaf':[(0,-1),(0,0),(0,1),(1,1),(1,2)],'moon':[(0,-1),(-1,0),(-1,1),(0,2)],'eye':[(-1,0),(0,0),(1,0),(0,1)]}[pattern]
        carve(unary_union([box(cx+x*.5,cy+y*.5,cx+(x+1)*.5,cy+(y+1)*.5) for x,y in glyph]))
    else:
        count=3 if pattern=='bridges' else 2 if pattern in ('twin','offset') else 1
        for j in range(count):
            yy=round((ystart+aheight*(.3+j*.18))*2)/2;xx=cx+(.5*(-1 if j%2 else 1) if pattern=='offset' else 0)
            carve(box(xx-.5,yy,xx+.5,yy+(aheight*.22 if count==1 else 1.0)))
    depth=.85 if reach<10 else 1.0
    voxel(w,'h16_head',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in cells if (p[0]+.5)*.5<8-reach*.50 or (p[1]+.5)*.5>h+9 or (p[0]+.5)*.5>8+backreach*.65}
    edge={p for p in edge if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=ystart,length=top-ystart,width=reach+backreach,shape=shape,pattern=pattern,tip_end=top,tip_center=tipx)
    if m['gem']:
        for name,cs,role in [('h16_head_core',cells-edge,'crystal_blade'),('h16_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth);w.meshes[-1].update(halberd_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:whole.update(halberd_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    # Raised reinforcing rails follow occupied cheek cells, stopping before the
    # translucent outer edge and never jumping across a pierced symbol.
    def occupied(x,y):return (math.floor(x*2),math.floor(y*2)) in cells-edge
    for t in (.20,.45,.70):
        xx=8-reach*t;yy=ystart+aheight*(.45+.10*t)
        if occupied(xx,yy):
            for z in (8-depth/2-.13,8+depth/2+.13):w.c('h16_cheek_rivet',xx,yy,.55,.55,'trim',z=z,d=.28)
    # Root/wing/circuit relief extends across the axe cheek. Masking each
    # branch to solid core cells preserves every hole and the transparent edge.
    if d[11]:
        from shapely.geometry import LineString
        paths=[[(7.6,h+2),(8-reach*.35,ystart+aheight*.45),(8-reach*.72,ystart+aheight*.65)]]
        if d[11] in ('roots','feathers','prisms','claws','rays','constellation'):
            paths.append([(8-reach*.35,ystart+aheight*.45),(8-reach*.48,ystart+aheight*.68),(8-reach*.65,ystart+aheight*.80)])
        if d[11] in ('circuit','fractures','duality'):
            paths=[[(7.7,h+2),(8-reach*.32,h+2),(8-reach*.32,ystart+aheight*.65),(8-reach*.72,ystart+aheight*.65)]]
        vein=unary_union([LineString(path).buffer(.3,cap_style=2,join_style=2) for path in paths])
        left={c for c in cells-edge if vein.covers(Point((c[0]+.5)*.5,(c[1]+.5)*.5))}
        while left:
            component={left.pop()};stack=list(component)
            while stack:
                x,y=stack.pop()
                for c in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                    if c in left:left.remove(c);component.add(c);stack.append(c)
            for sign in (-1,1):
                extrude(w,'h16_cheek_'+d[11],component,'wood' if d[11]=='roots' else 'trim',.22)
                part=w.meshes[-1];dz=sign*(depth/2+.08)
                for f in part['surfaces']:
                    for v in f['vertices']:v[2]+=dz
                for k in ('from','to'):part[k][2]+=dz
    root_ornament(w,h-1,2,1.4,profile)
    meshify(w)
    for p in w.meshes:
        for prefix in ('p15_','d13_'):
            if p['name'].startswith(prefix):p['name']='h16_'+p['name'][4:]
    w.halberd_cells=cells;w.v2_role='v16_halberd_'+shape+'_'+beak+'_'+d[8]+'_'+pattern

def fit(w,display):
    from pike_v15 import fit as pole_fit
    pole_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base_paint
    from generate_weapons import bright
    from PIL import Image
    d=DESIGNS[mat['id']];local=dict(part)
    if 'halberd_spec' in part:local['greatsword_spec']=part['halberd_spec']
    if ident=='h16_haft':
        tones={'ash':(111,87,59),'dark':(64,47,35),'redwood':(112,58,37),'ebony':(33,29,43),'ivory':(164,158,126),'charred':(40,30,28),'forest':(44,65,43),'frost':(100,132,143),'astral':(36,39,68),'abyss':(31,49,63),'violet':(57,39,65)}
        base=tones[d[12]];im=Image.new('RGBA',(w,h));idx=list(DESIGNS).index(mat['id'])
        for y in range(h):
            for x in range(w):
                tone=1.08 if (y//(5+idx%3)+x)%5==0 else .90 if y%13==idx%6 else 1
                tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
                im.putpixel((x,y),(*bright(base,tone),255))
        return im
    name='g9_grip' if ident=='h16_second_grip' else 'g9_'+ident[4:]
    im=base_paint(w,h,role,mat,face,frame,name,local,hilt_profile(mat['id']))
    if 'halberd_spec' in part and role!='glass':
        from generate_weapons import mix
        tr=part['voxel_transform'];idx=list(DESIGNS).index(mat['id']);p=mat['palette'];sy=.8+.2*mat['length']
        shaft,_,reach,ah=d[:4];start=shaft/sy-2.5;pixels=im.load()
        for y in range(h):
            for x in range(w):
                xx=(part['from'][0]+x+.5-tr[2])/tr[0];yy=(part['to'][1]-y-.5-tr[3])/tr[1]
                u=(8-xx)/reach;v=(yy-start)/(ah/sy);row=math.floor(v*ah);col=math.floor(u*reach)
                if .25<u<.83 and .22<v<.80:
                    marks=((row+col//2+idx)%9==0 if idx%3==0 else (col+row//3+idx)%7==0 if idx%3==1 else row%7==idx%4 and col%3==0)
                    if marks:
                        strength=.25+.18*math.sin((frame+row*.3)*math.pi/8)**2 if magical(mat) else .20
                        pixels[x,y]=(*mix(pixels[x,y][:3],p['accent'] if magical(mat) else p['edge'],strength),255)
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base_pbr
    local=dict(part)
    if 'halberd_spec' in part:local['greatsword_spec']=part['halberd_spec']
    return base_pbr(albedo,normal,specular,mat,frame,local)
