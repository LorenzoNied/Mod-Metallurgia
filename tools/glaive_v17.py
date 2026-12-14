"""V17 single-edged fantasy glaives, authored per mineral on long square hafts."""
import math

# physical haft, blade length, blade width, outline, aperture, socket family,
# socket span/rise, terminal, butt, wrap, blade graft, tip offset, theme, wood
DESIGNS={
 'tin':(35,23,4.0,'utility','fuller','straight',4.5,.4,'rivet','square','bands',None,0,'Glaive do artesão','ash'),
 'lead':(37,27,10.5,'cleaver','bridges','bastion',6.75,1.1,'weight','block','double',None,.25,'Cutelo de contrapesos','dark'),
 'zinc':(36,25,6,'channel','glyph','fork',5.5,1.3,'notch','fork','rail',None,0,'Canal galvanizado','ash'),
 'silver':(39,29,4.75,'naginata','moon','crescent',6.5,1.8,'moon','crescent','diamond','crescent',.25,'Lua de prata','ebony'),
 'nickel':(37,26,5.75,'parallel','twin','frame',5.75,1.1,'plate','cage','ladder',None,0,'Lâmina acetinada','dark'),
 'cobalt':(40,30,5.25,'hawk','glyph','wing',6.25,1.6,'feather','wing','diagonal','feathers',.5,'Asa do falcão','redwood'),
 'titanium':(42,31,3.5,'slim','fuller','fork',4.75,1.7,'blade','fork','stitch',None,.25,'Vanguarda leve','ash'),
 'platinum':(40,29.5,5.5,'royal','glyph','crown',6.75,1.5,'jewel','crown','diamond',None,0,'Insígnia palaciana','ivory'),
 'brasanium':(43,34,9.5,'fang','bridges','talon',7.75,2.2,'fang','fang','embers','claws',.5,'Presa da fornalha','charred'),
 'umbralium':(42,33,5.5,'recurve','offset','eclipse',7.25,2.1,'moon','crescent','broken','crescent',.75,'Lua oculta','ebony'),
 'tungsten':(41,32,11,'bastion','slot','bastion',7.5,1.3,'weight','block','rail',None,0,'Cutelo de campanha','dark'),
 'astralium':(47,39,8.5,'comet','star','orbit',8.5,2.4,'star','star','stars','constellation',.25,'Rastro das estrelas','astral'),
 'chromium':(39,28,4.25,'lancet','twin','frame',5.25,1.4,'notch','square','rail',None,-.25,'Glaive espelhado','ash'),
 'bismuth':(40,30,9,'terrace','slot','stairs',7,1.8,'step','steps','terrace',None,.25,'Terraços iridescentes','violet'),
 'orichalcum':(42,32,8,'wave','glyph','tide',7.25,1.9,'fin','anchor','wave','fins',.5,'Marés antigas','redwood'),
 'mithril':(45,36,4.5,'feather','eye','wing',7.5,2,'feather','star','frost','feathers',.25,'Pluma de inverno','ivory'),
 'adamantite':(44,35,10,'thorn','twin','talon',8.25,2.3,'fang','shield','chevron','claws',-.25,'Espinho da sentinela','charred'),
 'luminium':(42,31,5.5,'leaf','glyph','roots',6.75,2.1,'leaf','seed','vine','roots',.25,'Broto luminoso','forest'),
 'ignite':(46,38,11,'flame','bridges','flame',8.5,2.5,'ember','fang','embers','flame',.75,'Língua da caldeira','charred'),
 'glacite':(45,37,8.5,'ice','bridges','ice',8.25,2.7,'prism','fork','frost','prisms',0,'Geada em degraus','frost'),
 'umbrite':(45,37,7,'hook','offset','eclipse',8,2.5,'fang','crescent','broken','fractures',.75,'Glaive do exílio','ebony'),
 'solarite':(44,35,9,'radiant','eye','sun',7.75,2.1,'sun','sun','sun','rays',0,'Lâmina da aurora','redwood'),
 'fulgurite':(45,36,4.75,'bolt','offset','lightning',7,2.5,'bolt','bolt','lightning','circuit',.5,'Relâmpago violeta','violet'),
 'abyssite':(45,36.5,10,'fin','twin','tide',8,2.2,'fin','anchor','wave','fins',-.5,'Barbatana do abismo','abyss'),
 'resolvite':(43,34,9,'channel','bridges','bastion',7.5,1.8,'shield','shield','ladder',None,.25,'Bastião da vontade','ivory'),
 'couragite':(42,33.5,8.5,'royal','glyph','wing',7.75,1.7,'claw','sun','chevron','claws',0,'Garra do leão','redwood'),
 'furorite':(46,39,13,'barb','slot','talon',9,2.7,'fang','fang','embers','claws',.75,'Mandíbula carmesim','charred'),
 'esperite':(44,34.5,7.5,'willow','glyph','roots',7.5,2.4,'leaf','seed','vine','roots',.5,'Ramos da esperança','forest'),
 'gold':(36,25,5.5,'royal','eye','sun',5.75,1.3,'jewel','sun','sun',None,0,'Glaive votivo','redwood'),
 'copper':(35,24,6.5,'leaf','fuller','leaf',5,1.5,'leaf','seed','bands','roots',.25,'Folha de cobre','redwood'),
 'iron':(38,26,5.5,'utility','fuller','straight',5,.6,'cap','shield','stitch',None,.25,'Glaive do ferreiro','ash'),
 'bronze':(38,27.5,7.5,'ancient','slot','tide',6.25,1.5,'rivet','anchor','wave',None,0,'Lâmina do templo','dark'),
 'brass':(37,27,6.5,'channel','glyph','frame',6,1.5,'notch','cage','ladder',None,.5,'Lanterna de latão','dark'),
 'electrum':(41,31,7.5,'duality','twin','duality',6.75,1.8,'jewel','star','duality','duality',-.25,'Duas ligas','redwood'),
 'steel':(41,30,6,'knight','fuller','swept',6.5,1.5,'blade','shield','chevron',None,0,'Glaive de cavalaria','ash'),
 'nickel_steel':(43,33,9.5,'parallel','bridges','bastion',7.25,1.5,'weight','block','rail',None,.5,'Espinha reforçada','dark'),
 'tungsten_carbide':(46,40,12.5,'monolith','bridges','stairs',9,2.2,'weight','steps','terrace',None,0,'Monólito de ruptura','charred'),
 'aurorite':(49,40,8,'comet','twin','orbit',8.75,2.5,'star','cage','stars','constellation',-.5,'Aurora boreal','astral'),
 'stainless_steel':(40,29.5,4.5,'lancet','glyph','straight',5.5,1,'blade','wing','diagonal',None,-.25,'Glaive polido','ash'),
 'damascus_steel':(42,32,5.75,'saber','etched','swept',6.75,1.8,'feather','crescent','folded',None,.5,'Onda de aço dobrado','dark'),
 'vaporite':(48,39,9,'duality','twin','duality',8.5,2.3,'prism','fork','duality','duality',.5,'Duas estações','frost'),
 'eclipsite':(49,40,8,'recurve','offset','eclipse',8.75,2.7,'moon','sun','duality','crescent',-.75,'Crescente do eclipse','ebony'),
 'tempestite':(49,41,7,'bolt','twin','lightning',8.25,2.8,'bolt','bolt','lightning','circuit',-.5,'Tormenta em degraus','abyss'),
 'jade':(39,28,7.5,'willow','eye','leaf',6.5,1.8,'leaf','seed','vine','roots',-.25,'Folha de jade','forest'),
 'ruby':(41,31,9,'royal','slot','crown',7,2,'jewel','crown','diamond',None,.25,'Coração coroado','redwood'),
 'sapphire':(42,32.5,7.5,'fin','twin','tide',7.25,2.2,'fin','anchor','wave','fins',.25,'Barbatana real','abyss'),
 'topaz':(40,29.5,7,'hawk','eye','wing',6.75,1.8,'jewel','sun','diamond',None,-.5,'Garra de âmbar','redwood'),
 'emerald':(41,31.5,8.5,'terrace','slot','roots',7.75,2.4,'leaf','steps','vine','roots',.25,'Terraços da floresta','forest'),
 'amethyst':(41,31,9,'geode','glyph','crystal',7.5,2.4,'prism','crown','diamond','prisms',-.5,'Geodo violeta','violet'),
 'quartz':(39,28.5,7,'shard','fuller','crystal',6.5,1.8,'prism','fork','rail',None,.5,'Lâmina leitosa','ivory'),
 'ethereal_crystal':(50,42,5.0,'seraph','twin','wing',9,2.5,'feather','wing','stars','feathers',.25,'Asa do serafim','ivory'),
 'blood_crystal':(48,40,11,'dragon','glyph','talon',9.5,2.8,'fang','fang','embers','claws',-.75,'Presa dracônica','charred'),
 'void_crystal':(50,41,6.0,'hook','offset','eclipse',9,2.7,'moon','crescent','broken','fractures',-.75,'Glaive espectral','ebony'),
 'solar_crystal':(47,38,10.5,'radiant','eye','sun',8.5,2.2,'sun','sun','sun','rays',.25,'Gume imperial','redwood'),
 'glacial_crystal':(49,40,9.5,'ice','bridges','ice',9.25,3,'prism','fork','frost','prisms',.25,'Presa glacial','frost'),
 'spirit_crystal':(48,39,8,'ritual','glyph','torii',8.25,1.8,'talisman','cage','spirit','roots',0,'Glaive do santuário','forest'),
}

# Stations: height, cutting-side extent, spine-side extent, center sweep.
# Negative sweep bends toward the single cutting edge. The asymmetric tip
# joins the rear spine to the cutting face, rather than adding a second head.
PROFILES={
 'utility':([(0,.22,.20,0),(.12,.52,.24,0),(.60,.54,.26,-.02),(.78,.49,.22,-.08)],-.42),
 'cleaver':([(0,.25,.22,0),(.10,.60,.30,0),(.60,.63,.31,-.02),(.76,.60,.27,-.06)],-.58),
 'channel':([(0,.23,.23,0),(.10,.48,.26,0),(.24,.48,.32,0),(.24,.57,.32,0),(.60,.54,.29,-.03),(.78,.46,.24,-.10)],-.45),
 'naginata':([(0,.22,.16,0),(.15,.44,.19,-.03),(.42,.52,.22,-.08),(.66,.48,.21,-.18),(.82,.36,.17,-.28)],-.63),
 'parallel':([(0,.24,.22,0),(.12,.53,.28,0),(.62,.54,.28,-.01),(.80,.42,.24,-.06)],-.42),
 'hawk':([(0,.24,.20,0),(.15,.49,.25,0),(.38,.58,.28,-.06),(.58,.49,.25,-.16),(.78,.32,.19,-.26)],-.65),
 'slim':([(0,.23,.17,0),(.18,.44,.20,-.02),(.50,.46,.20,-.08),(.76,.33,.17,-.17)],-.46),
 'royal':([(0,.23,.22,0),(.14,.46,.27,0),(.33,.58,.31,-.02),(.58,.56,.29,-.08),(.78,.40,.23,-.16)],-.52),
 'fang':([(0,.24,.21,0),(.11,.53,.30,0),(.20,.52,.16,-.01),(.30,.59,.32,-.03),(.43,.55,.18,-.06),(.60,.51,.27,-.12),(.80,.35,.18,-.24)],-.65),
 'recurve':([(0,.24,.21,0),(.15,.47,.25,-.01),(.36,.55,.27,-.04),(.56,.48,.23,-.18),(.76,.35,.17,-.32)],-.72),
 'bastion':([(0,.24,.24,0),(.09,.61,.33,0),(.55,.61,.33,0),(.68,.56,.30,-.03),(.81,.42,.23,-.09)],-.50),
 'comet':([(0,.24,.19,0),(.12,.51,.28,0),(.24,.57,.28,-.03),(.24,.57,.18,-.03),(.60,.55,.25,-.10),(.80,.35,.18,-.24)],-.64),
 'lancet':([(0,.22,.17,0),(.14,.42,.22,0),(.45,.50,.24,-.03),(.78,.35,.18,-.15)],-.49),
 'terrace':([(0,.23,.23,0),(.12,.55,.30,0),(.29,.55,.30,0),(.29,.55,.20,0),(.52,.52,.20,-.05),(.52,.52,.12,-.05),(.78,.38,.12,-.19)],-.57),
 'wave':([(0,.24,.20,0),(.16,.49,.25,-.02),(.36,.54,.27,-.09),(.56,.49,.23,-.06),(.78,.37,.19,-.20)],-.60),
 'feather':([(0,.21,.17,0),(.17,.42,.25,-.01),(.30,.52,.27,-.03),(.36,.52,.14,-.05),(.46,.51,.24,-.10),(.54,.47,.12,-.14),(.64,.43,.20,-.18),(.80,.31,.15,-.25)],-.62),
 'thorn':([(0,.24,.22,0),(.12,.57,.35,0),(.20,.55,.15,-.02),(.30,.58,.32,-.04),(.38,.54,.14,-.06),(.62,.50,.28,-.12),(.80,.34,.18,-.23)],-.60),
 'leaf':([(0,.20,.16,0),(.20,.42,.24,-.01),(.43,.57,.29,-.05),(.64,.50,.25,-.13),(.81,.32,.18,-.22)],-.58),
 'flame':([(0,.23,.22,0),(.14,.50,.30,0),(.27,.57,.14,-.04),(.39,.56,.32,-.07),(.52,.50,.15,-.10),(.69,.43,.25,-.19),(.81,.30,.16,-.29)],-.69),
 'ice':([(0,.24,.20,0),(.14,.56,.29,0),(.30,.56,.29,-.03),(.34,.52,.17,-.05),(.63,.48,.22,-.12),(.79,.35,.17,-.23)],-.59),
 'hook':([(0,.23,.20,0),(.17,.45,.23,-.02),(.43,.53,.26,-.06),(.65,.46,.21,-.22),(.82,.29,.15,-.35)],-.74),
 'radiant':([(0,.24,.22,0),(.13,.57,.32,0),(.22,.55,.20,-.02),(.34,.58,.31,-.04),(.56,.53,.28,-.08),(.79,.36,.19,-.22)],-.59),
 'bolt':([(0,.23,.19,0),(.18,.48,.23,-.03),(.30,.51,.13,-.08),(.43,.55,.28,-.02),(.56,.44,.13,-.17),(.78,.31,.18,-.22)],-.62),
 'fin':([(0,.24,.20,0),(.12,.53,.32,0),(.24,.52,.17,-.02),(.38,.57,.32,-.05),(.62,.48,.25,-.13),(.80,.31,.18,-.25)],-.63),
 'barb':([(0,.24,.23,0),(.12,.61,.35,0),(.24,.60,.14,-.03),(.33,.62,.35,-.04),(.46,.55,.16,-.08),(.66,.50,.30,-.13),(.81,.33,.18,-.26)],-.67),
 'willow':([(0,.20,.17,0),(.22,.44,.23,-.02),(.47,.55,.27,-.06),(.68,.47,.22,-.17),(.82,.29,.15,-.29)],-.65),
 'ancient':([(0,.25,.23,0),(.17,.47,.26,0),(.40,.59,.32,-.02),(.62,.55,.28,-.07),(.79,.38,.21,-.18)],-.56),
 'duality':([(0,.24,.22,0),(.12,.55,.28,0),(.28,.56,.19,-.03),(.42,.52,.31,-.07),(.60,.52,.24,-.11),(.80,.33,.17,-.25)],-.63),
 'knight':([(0,.24,.20,0),(.13,.52,.26,0),(.52,.54,.27,-.03),(.73,.43,.22,-.13),(.82,.31,.17,-.21)],-.54),
 'monolith':([(0,.24,.24,0),(.10,.63,.34,0),(.30,.63,.34,0),(.30,.60,.23,0),(.54,.56,.23,-.06),(.54,.56,.14,-.06),(.79,.40,.14,-.20)],-.59),
 'saber':([(0,.23,.18,0),(.18,.46,.22,-.01),(.43,.51,.24,-.06),(.65,.47,.23,-.15),(.81,.32,.17,-.27)],-.64),
 'geode':([(0,.23,.22,0),(.14,.56,.28,0),(.27,.57,.19,-.03),(.39,.61,.32,-.06),(.58,.52,.25,-.12),(.79,.35,.18,-.24)],-.62),
 'shard':([(0,.23,.19,0),(.18,.54,.26,-.01),(.58,.53,.25,-.05),(.77,.37,.18,-.17)],-.53),
 'seraph':([(0,.21,.16,0),(.13,.51,.28,0),(.23,.49,.13,-.03),(.34,.52,.26,-.05),(.44,.49,.14,-.08),(.68,.43,.20,-.17),(.81,.29,.14,-.26)],-.62),
 'dragon':([(0,.24,.21,0),(.11,.60,.33,0),(.21,.58,.14,-.02),(.32,.62,.34,-.05),(.45,.55,.16,-.10),(.65,.50,.28,-.15),(.80,.32,.17,-.28)],-.68),
 'ritual':([(0,.23,.22,0),(.10,.30,.26,0),(.16,.54,.30,0),(.54,.55,.30,-.04),(.72,.44,.24,-.15),(.82,.31,.17,-.23)],-.58),
}

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def hilt_profile(mid):
    d=DESIGNS[mid]
    return (d[13],d[5],d[6],d[7],d[8],d[9],d[10],d[11])

def grip_center(mat):
    return DESIGNS[mat['id']][0]*.36/(.8+.2*mat['length'])

def region_for(mat):
    from weapon_mesh import Polygon
    d=DESIGNS[mat['id']];shaft,physical,width,shape=d[:4];sy=.8+.2*mat['length']
    start=shaft/sy+.75;length=physical/sy;stations,tip=PROFILES[shape]
    left=[(8+width*(c-a),start+t*length) for t,a,b,c in stations]
    right=[(8+width*(c+b),start+t*length) for t,a,b,c in stations]
    tx=math.floor((8+width*tip+d[12])*2)/2+.25;top=round((start+length)*2)/2
    return Polygon(left+[(tx-.35,top-1),(tx,top),(tx+.35,top-1)]+right[::-1]),start,top,tx,length

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box,LineString
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from dagger_v13 import build_guard,root_ornament
    from pike_v15 import butt,meshify
    m=w.m;d=DESIGNS[m['id']];shaft,physical,width,shape,pattern=d[:5]
    sy=.8+.2*m['length'];h=shaft/sy;g=grip_center(m);idx=list(DESIGNS).index(m['id'])
    w.hilt=g;w.katana_grip=[8,g,8]
    voxel(w,'v17_haft',Polygon([(7.5,-.75),(8.5,-.75),(8.5,h+1.5),(7.5,h+1.5)]),'wood',.8,grid=.5)
    # Keep the proven half-grid wrap conversion and its non-coplanar width.
    w.c('p15_grip',8,g-4.75,1.2,9.5,'binding',d=1)
    w.c('p15_second_grip',8,g+7.5,1.2,5,'binding',d=1)
    for y in (g-5.4,g+4.8,g+7,g+12.6):w.c('v17_grip_ferrule',8,y,1.6,.5,'trim',d=1.25)
    for i in range(3+idx%3):
        y=3+(h-14)*(i+1)/(4+idx%3)
        if abs(y-g)<6 or g+6.5<y<g+13.5:continue
        w.c('v17_haft_collar',8,y,1.65,.6,'metal' if i%2==0 else 'trim',d=1.3)
        if magical(m) and i%2==0:w.c('v17_haft_sigil',8,y+.1,.5,.4,'rune',z=7.27,d=.2)
    w.c('v17_butt_ferrule',8,-.4,1.8,1.5,'metal',d=1.4);butt(w,d[9])
    profile=hilt_profile(m['id']);build_guard(w,h,width,profile)
    w.c('v17_socket_tang',8,h-2.5,1.75,5,'engraved',d=1.35)
    for side in (-1,1):
        for z in (7.46,8.54):w.c('v17_socket_langet',8+side*.5,h-6.5-idx%3*.5,.5,7+idx%3*.5,'metal',z=z,d=.2)
        for yy in (h-5,h-2.5):w.c('v17_socket_rivet',8+side*.5,yy,.5,.5,'trim',z=7.28,d=.18)
    outer,start,top,tipx,length=region_for(m);assert outer.is_valid,m['id']
    region=outer;cuts=[]
    def center_at(y):
        cross=outer.intersection(LineString([(-30,y),(40,y)]));lo,_,hi,_=cross.bounds
        return (lo+hi)/2
    def carve(hole):
        nonlocal region
        if region.contains(hole.buffer(.65,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    if pattern in ('glyph','star','eye','moon'):
        for j in range(1 if pattern in ('star','eye','moon') else 2):
            yy=round((start+length*(.26+j*.17))*2)/2;cx=round(center_at(yy)*2)/2
            glyph={'glyph':[(0,0),(0,1),(1,1),(1,2)],'star':[(0,-1),(-1,0),(0,0),(1,0),(0,1)],'eye':[(0,0),(0,1),(0,2)],'moon':[(0,-1),(-1,0),(-1,1),(0,2)]}[pattern]
            carve(unary_union([box(cx-.25+x*.5,yy+y*.5,cx+.25+x*.5,yy+(y+1)*.5) for x,y in glyph]))
    elif pattern in ('slot','bridges','twin','offset'):
        count=3 if pattern=='bridges' else 1 if pattern=='slot' else 2
        for j in range(count):
            yy=round((start+length*(.24+j*.17))*2)/2;cx=round(center_at(yy)*2)/2
            if pattern=='offset':cx+=(-.25 if j%2 else .25)
            half=round(max(.5,width*(.11 if pattern=='bridges' else .13))*2)/2
            carve(box(cx-half,yy,cx+half,yy+length*(.24 if count==1 else .085)))
    depth=.8 if width<6 else 1.0
    voxel(w,'v17_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    # Only the LEFT cutting edge and the tip are glass; the right spine and
    # edges surrounding pierced glyphs remain opaque structural material.
    rowmin={y:min(x for x,yy in outercells if yy==y) for y in {y for x,y in outercells}}
    edge={p for p in cells if (p[0]==rowmin[p[1]] and (p[1]+.5)*.5>start+2) or ((p[1]+.5)*.5>start+length*.88 and any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1))))}
    spec=dict(start=start,length=length,width=width,shape=shape,pattern=pattern,tip_end=top,tip_center=tipx)
    if m['gem']:
        for name,cs,role in [('v17_blade_core',cells-edge,'crystal_blade'),('v17_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth);w.meshes[-1].update(glaive_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:whole.update(glaive_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    # A raised, clipped spine rail emphasizes the single-edged construction.
    stations,_=PROFILES[shape]
    rail=[(8+width*(c+b)-.65,start+t*length) for t,a,b,c in stations if .08<t<.81]
    if len(rail)>1:
        paths=[rail]
        if d[11]:
            paths.append([(8,start+1.5),(8-width*.15,start+length*.19),(8-width*.35,start+length*.37)])
            if d[11] in ('roots','feathers','prisms','claws','fins'):
                paths.append([(8-width*.15,start+length*.19),(8-width*.55,start+length*.29)])
        vein=unary_union([LineString(path).buffer(.28,cap_style=2,join_style=2) for path in paths])
        left={c for c in cells-edge if vein.covers(Point((c[0]+.5)*.5,(c[1]+.5)*.5))}
        while left:
            component={left.pop()};stack=list(component)
            while stack:
                x,y=stack.pop()
                for q in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                    if q in left:left.remove(q);component.add(q);stack.append(q)
            for sign in (-1,1):
                role='wood' if d[11]=='roots' else 'trim' if d[11] else 'metal'
                extrude(w,'v17_spine_'+(d[11] or 'rail'),component,role,.22)
                part=w.meshes[-1];dz=sign*(depth/2+.08)
                for f in part['surfaces']:
                    for v in f['vertices']:v[2]+=dz
                for key in ('from','to'):part[key][2]+=dz
    root_ornament(w,start,width,depth,profile)
    meshify(w)
    for p in w.meshes:
        for prefix in ('p15_','d13_'):
            if p['name'].startswith(prefix):p['name']='v17_'+p['name'][4:]
    w.glaive_cells=cells;w.v2_role='v17_glaive_'+shape+'_'+d[5]+'_'+pattern

def fit(w,display):
    from pike_v15 import fit as pole_fit
    pole_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base_paint
    from generate_weapons import bright
    from PIL import Image
    d=DESIGNS[mat['id']];local=dict(part)
    if 'glaive_spec' in part:local['greatsword_spec']=part['glaive_spec']
    if ident=='v17_haft':
        tones={'ash':(111,87,59),'dark':(64,47,35),'redwood':(112,58,37),'ebony':(33,29,43),'ivory':(164,158,126),'charred':(40,30,28),'forest':(44,65,43),'frost':(100,132,143),'astral':(36,39,68),'abyss':(31,49,63),'violet':(57,39,65)}
        base=tones[d[14]];im=Image.new('RGBA',(w,h));idx=list(DESIGNS).index(mat['id'])
        for y in range(h):
            for x in range(w):
                tone=1.08 if (y//(5+idx%3)+x)%5==0 else .90 if y%13==idx%6 else 1
                tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
                im.putpixel((x,y),(*bright(base,tone),255))
        return im
    name='g9_grip' if ident=='v17_second_grip' else 'g9_'+ident[4:]
    return base_paint(w,h,role,mat,face,frame,name,local,hilt_profile(mat['id']))

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base_pbr
    local=dict(part)
    if 'glaive_spec' in part:local['greatsword_spec']=part['glaive_spec']
    return base_pbr(albedo,normal,specular,mat,frame,local)
