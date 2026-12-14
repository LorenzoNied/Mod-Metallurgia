"""V13 fantasy daggers. Each ore has its own blade, guard and hilt recipe.

Lengths are modestly above the vanilla sword, rather than the colossal sword
families. Real square apertures, opaque crystal cores and translucent edges.
"""
import math

# physical blade length, grip, width, outline, aperture, guard, span, rise,
# terminal, pommel, wrap, root ornament, tip offset, individual theme
DESIGNS={
 'tin':(16.75,7.25,3.5,'spear','fuller','straight',6.5,-.3,'rivet','square','bands',None,0,'Ponta do artesão'),
 'lead':(17.5,8,5.5,'clip','slot','bastion',8,1.2,'weight','block','double',None,.5,'Punhal de contrapesos'),
 'zinc':(17.25,7.5,3.75,'ridge','glyph','fork',7.25,1.6,'notch','fork','rail',None,0,'Nervura galvanizada'),
 'silver':(18.25,8,3.5,'moon','glyph','crescent',8.5,2.3,'moon','crescent','diamond','crescent',.75,'Crescente do caçador'),
 'nickel':(17.5,7.75,4,'parallel','twin','frame',7.5,1.25,'plate','cage','ladder',None,0,'Ponte acetinada'),
 'cobalt':(18.25,8,4.25,'hawk','etched','wing',8.25,1.6,'feather','wing','diagonal',None,1,'Falcão azul'),
 'titanium':(18.75,8,2.75,'needle','fuller','fork',7,2,'blade','fork','stitch',None,.25,'Agulha aerada'),
 'platinum':(18,7.75,4.25,'royal','glyph','crown',8.25,2,'jewel','crown','diamond',None,0,'Diadema de platina'),
 'brasanium':(19.25,8.75,5.5,'fang','bridges','talon',10.25,2.5,'fang','fang','embers','claws',.5,'Presa da fornalha'),
 'umbralium':(18.5,8.25,4.5,'hook','offset','crescent',9,2.6,'moon','crescent','broken','crescent',1,'Unha da lua oculta'),
 'tungsten':(18.25,8.5,6,'bastion','slot','bastion',9.5,1.5,'weight','block','rail',None,0,'Punhal de bastião'),
 'astralium':(19.5,9,4.25,'comet','star','orbit',10.5,2.4,'star','star','stars','constellation',.25,'Cometa de navegação'),
 'chromium':(17.75,7.75,3.25,'lancet','twin','frame',7.75,1.75,'notch','square','rail',None,.25,'Lanceta espelhada'),
 'bismuth':(18.25,8,5.25,'terrace','slot','stairs',8.75,2,'step','steps','terrace',None,-.25,'Escada iridescente'),
 'orichalcum':(18.5,8.25,4.75,'wave','glyph','tide',9,2.1,'fin','anchor','wave','fins',.5,'Barbatana das marés'),
 'mithril':(19,8.25,3.5,'elven','eye','wing',9.25,2.25,'feather','star','frost','feathers',.25,'Pluma de inverno'),
 'adamantite':(19.25,8.75,6,'thorn','twin','talon',10.5,2.75,'fang','shield','chevron','claws',-.25,'Dente do sentinela'),
 'luminium':(18.25,8.25,4.25,'bud','glyph','roots',8.5,2.5,'leaf','seed','vine','roots',.25,'Broto de luz'),
 'ignite':(19.75,9,5.75,'flame','bridges','flame',11,3,'ember','fang','embers','flame',1,'Fagulha de obsidiana'),
 'glacite':(19,8.5,4.75,'ice','bridges','ice',9.75,3,'prism','fork','frost','prisms',-.25,'Lascas de geada'),
 'umbrite':(19.25,8.75,5,'recurve','offset','eclipse',10,2.75,'fang','crescent','broken','fractures',1.25,'Unha do exílio'),
 'solarite':(18.75,8.25,5,'radiant','eye','sun',9.5,2,'sun','sun','sun','rays',0,'Folha da aurora'),
 'fulgurite':(19.25,8.5,3.75,'bolt','offset','lightning',9,2.75,'bolt','bolt','lightning','circuit',.75,'Faísca violeta'),
 'abyssite':(19,8.5,5.5,'fin','twin','tide',10,2.5,'fin','anchor','wave','fins',-.5,'Dente do abismo'),
 'resolvite':(18.75,8.5,4.75,'ridge','bridges','bastion',9.25,2,'shield','shield','ladder',None,.25,'Selo da vontade'),
 'couragite':(18.5,8.25,5.25,'lion','glyph','wing',9.5,1.75,'claw','sun','chevron',None,0,'Garra do leão'),
 'furorite':(19.5,9,6.5,'barb','slot','talon',11.25,3,'fang','fang','embers','claws',.75,'Mandíbula carmesim'),
 'esperite':(18.75,8.25,4.5,'willow','glyph','roots',9.25,2.75,'leaf','seed','vine','roots',.5,'Ramos de esperança'),
 'gold':(17.25,7.5,4.75,'ceremonial','eye','sun',8,1.75,'jewel','sun','sun',None,0,'Folha votiva'),
 'copper':(17,7.25,4.5,'leaf','fuller','leaf',7.5,1.75,'leaf','seed','bands','roots',.25,'Broto de cobre'),
 'iron':(17.5,7.5,3.75,'spear','fuller','down',7.25,-1.2,'cap','shield','stitch',None,.25,'Lança do ferreiro'),
 'bronze':(17.75,7.75,5,'ancient','slot','tide',8.25,1.8,'rivet','anchor','wave',None,0,'Folha do templo'),
 'brass':(17.5,7.75,4.25,'ridge','glyph','shell',8,1.5,'jewel','cage','ladder',None,.5,'Lanterna de latão'),
 'electrum':(18,8,4.5,'duality','twin','duality',8.75,2,'jewel','star','duality','duality',-.25,'Duas ligas'),
 'steel':(18.25,8,4.25,'knight','fuller','swept',8.5,1.5,'blade','shield','chevron',None,0,'Punhal de cavalaria'),
 'nickel_steel':(18.5,8.25,5.25,'parallel','bridges','bastion',9,1.75,'weight','block','rail',None,.5,'Espinha reforçada'),
 'tungsten_carbide':(19.5,9,6.25,'monolith','bridges','stairs',10.75,2.25,'weight','steps','terrace',None,0,'Dente do monólito'),
 'aurorite':(19.75,9,4.5,'comet','twin','orbit',11,2.75,'star','cage','stars','constellation',-.5,'Estilhaço da aurora'),
 'stainless_steel':(18,7.75,3.5,'lancet','glyph','straight',7.75,.5,'blade','wing','diagonal',None,-.25,'Ponta polida'),
 'damascus_steel':(18.5,8,4.75,'saber','etched','swept',8.75,1.75,'feather','crescent','folded',None,.75,'Onda de aço dobrado'),
 'vaporite':(19.5,8.75,5.25,'duality','twin','duality',10.5,2.5,'prism','fork','duality','duality',.5,'Duas estações'),
 'eclipsite':(19.5,9,5.25,'recurve','offset','eclipse',11,3,'moon','sun','duality','crescent',-.75,'Estilhaço do eclipse'),
 'tempestite':(19.75,9,4.75,'bolt','twin','lightning',10.75,3.25,'bolt','bolt','lightning','circuit',-.5,'Dente da tormenta'),
 'jade':(17.75,7.75,4.75,'willow','eye','leaf',8.25,2,'leaf','seed','vine','roots',-.25,'Folha de jade'),
 'ruby':(18.25,8,5,'ruby','slot','crown',9,2.25,'jewel','crown','diamond',None,.25,'Coração coroado'),
 'sapphire':(18.5,8.25,4.5,'fin','twin','tide',9.25,2.25,'fin','anchor','wave','fins',.25,'Aleta real'),
 'topaz':(18,8,4.75,'hawk','eye','wing',8.75,1.75,'jewel','sun','diamond',None,-.5,'Garra de âmbar'),
 'emerald':(18.5,8,5,'terrace','slot','roots',9.5,3,'leaf','steps','vine','roots',.25,'Terraços da floresta'),
 'amethyst':(18.25,8.25,5.5,'geode','glyph','crystal',9.5,2.75,'prism','crown','diamond','prisms',-.5,'Geodo violeta'),
 'quartz':(17.75,7.75,4.25,'shard','fuller','crystal',8.25,2,'prism','fork','rail',None,.5,'Estilhaço leitoso'),
 'ethereal_crystal':(19.75,8.75,3.75,'seraph','twin','wing',10.75,2.75,'feather','wing','stars','feathers',.25,'Pena do serafim'),
 'blood_crystal':(19.5,9,6,'dragon','glyph','talon',11.5,3.25,'fang','fang','embers','claws',-.75,'Presa dracônica'),
 'void_crystal':(19.75,9,4.75,'hook','offset','eclipse',10.75,3,'moon','crescent','broken','fractures',-1,'Fragmento espectral'),
 'solar_crystal':(19.25,8.5,5.75,'radiant','eye','sun',10.25,2.5,'sun','sun','sun','rays',.25,'Folha imperial'),
 'glacial_crystal':(19.75,8.75,5,'ice','bridges','ice',11,3.5,'prism','fork','frost','prisms',.25,'Presa glacial'),
 'spirit_crystal':(19.25,8.5,4.75,'ritual','glyph','torii',10,2,'talisman','cage','spirit','roots',0,'Punhal do santuário'),
}
GRIP_DROP=2.75

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def hilt_profile(mid):
    l,h,w,shape,pattern,kind,span,rise,end,pommel,wrap,graft,tip,theme=DESIGNS[mid]
    return (theme,kind,span,rise,end,pommel,wrap,graft)

def region_for(mat,design=None):
    from weapon_mesh import Polygon
    design=design or DESIGNS[mat['id']]
    l,h,width,shape,pattern,*_=design
    length=l/(.8+.2*mat['length']);start=h+.75;tip=design[12]
    # station: height fraction, left extent, right extent, lateral center.
    profiles={
     'spear':[(0,.29,.29,0),(.10,.50,.50,0),(.48,.43,.43,0),(.73,.27,.27,0)],
     'clip':[(0,.29,.29,0),(.08,.48,.48,0),(.60,.48,.48,0),(.74,.46,.24,0)],
     'ridge':[(0,.28,.28,0),(.08,.28,.28,0),(.08,.50,.50,0),(.27,.50,.50,0),(.27,.38,.38,0),(.70,.30,.30,0)],
     'moon':[(0,.30,.30,0),(.15,.43,.42,0),(.42,.47,.36,.08),(.71,.31,.22,.16)],
     'parallel':[(0,.29,.29,0),(.12,.50,.50,0),(.64,.50,.50,0),(.76,.32,.32,0)],
     'hawk':[(0,.32,.30,0),(.14,.54,.44,0),(.34,.43,.42,.02),(.58,.32,.38,.10),(.75,.17,.28,.19)],
     'needle':[(0,.32,.32,0),(.14,.49,.49,0),(.55,.30,.30,0),(.80,.17,.17,0)],
     'royal':[(0,.28,.28,0),(.16,.44,.44,0),(.40,.50,.50,0),(.66,.38,.38,0),(.78,.22,.22,0)],
     'fang':[(0,.29,.29,0),(.10,.50,.46,0),(.18,.36,.39,0),(.29,.49,.48,0),(.58,.40,.37,.04),(.77,.24,.23,.08)],
     'hook':[(0,.31,.31,0),(.15,.46,.48,0),(.49,.40,.42,.07),(.70,.27,.30,.14),(.84,.17,.20,.28)],
     'bastion':[(0,.27,.27,0),(.08,.50,.50,0),(.58,.49,.49,0),(.69,.40,.40,0),(.80,.25,.25,0)],
     'comet':[(0,.30,.30,0),(.09,.48,.48,0),(.21,.48,.48,0),(.21,.36,.36,0),(.62,.40,.40,0),(.78,.22,.22,0)],
     'lancet':[(0,.25,.25,0),(.10,.44,.44,0),(.46,.50,.50,0),(.76,.26,.26,0)],
     'terrace':[(0,.29,.29,0),(.07,.50,.50,0),(.27,.50,.50,0),(.27,.41,.41,0),(.50,.41,.41,0),(.50,.32,.32,0),(.76,.32,.32,0)],
     'wave':[(0,.30,.30,0),(.20,.47,.45,-.04),(.43,.42,.46,.07),(.65,.37,.32,-.02),(.78,.22,.24,.06)],
     'elven':[(0,.27,.27,0),(.15,.43,.43,0),(.32,.50,.50,0),(.56,.39,.39,.02),(.77,.24,.22,.04)],
     'thorn':[(0,.29,.29,0),(.09,.52,.52,0),(.16,.35,.35,0),(.23,.50,.50,0),(.32,.36,.36,0),(.65,.39,.39,0),(.78,.24,.24,0)],
     'bud':[(0,.27,.27,0),(.20,.39,.39,0),(.43,.50,.50,0),(.65,.36,.36,0),(.79,.20,.20,0)],
     'flame':[(0,.30,.30,0),(.10,.48,.51,0),(.23,.35,.36,-.02),(.35,.47,.46,.04),(.50,.35,.38,0),(.72,.29,.27,.09)],
     'ice':[(0,.28,.28,0),(.14,.54,.48,0),(.28,.46,.45,0),(.34,.33,.33,0),(.69,.32,.32,0),(.80,.22,.22,0)],
     'recurve':[(0,.30,.29,0),(.16,.46,.48,0),(.38,.42,.39,-.08),(.57,.31,.34,.03),(.76,.24,.22,.20)],
     'radiant':[(0,.30,.30,0),(.10,.50,.50,0),(.17,.39,.39,0),(.28,.50,.50,0),(.46,.50,.50,0),(.74,.28,.28,0)],
     'bolt':[(0,.30,.30,0),(.15,.47,.41,-.04),(.30,.33,.36,.11),(.46,.43,.44,-.04),(.65,.27,.28,.11),(.79,.19,.19,.04)],
     'fin':[(0,.29,.30,0),(.09,.47,.49,0),(.22,.35,.43,0),(.34,.47,.50,0),(.61,.33,.39,.03),(.78,.18,.22,.05)],
     'lion':[(0,.30,.30,0),(.15,.52,.52,0),(.27,.44,.44,0),(.52,.48,.48,0),(.76,.25,.25,0)],
     'barb':[(0,.28,.28,0),(.09,.51,.51,0),(.20,.38,.38,0),(.28,.52,.48,0),(.43,.36,.40,0),(.65,.41,.37,0),(.79,.23,.23,0)],
     'willow':[(0,.25,.25,0),(.21,.43,.42,-.02),(.47,.50,.46,.02),(.66,.34,.32,.05),(.80,.19,.20,.08)],
     'ceremonial':[(0,.28,.28,0),(.17,.43,.43,0),(.42,.50,.50,0),(.61,.42,.42,0),(.79,.24,.24,0)],
     'leaf':[(0,.26,.26,0),(.20,.43,.43,0),(.40,.50,.50,0),(.64,.39,.39,0),(.78,.24,.24,0)],
     'ancient':[(0,.32,.32,0),(.16,.44,.44,0),(.39,.50,.50,0),(.58,.47,.47,0),(.76,.28,.28,0)],
     'duality':[(0,.29,.29,0),(.10,.50,.46,0),(.24,.42,.50,0),(.41,.48,.40,0),(.60,.35,.40,0),(.78,.23,.23,0)],
     'knight':[(0,.30,.30,0),(.11,.48,.48,0),(.50,.42,.42,0),(.72,.31,.31,0),(.80,.23,.23,0)],
     'monolith':[(0,.29,.29,0),(.10,.50,.50,0),(.29,.50,.50,0),(.29,.43,.43,0),(.52,.43,.43,0),(.52,.35,.35,0),(.77,.35,.35,0)],
     'saber':[(0,.30,.30,0),(.17,.45,.43,0),(.44,.42,.43,.05),(.68,.31,.31,.13),(.80,.20,.23,.18)],
     'ruby':[(0,.28,.28,0),(.16,.50,.50,0),(.56,.48,.48,0),(.71,.33,.33,0),(.81,.20,.20,0)],
     'geode':[(0,.28,.28,0),(.13,.50,.46,0),(.23,.43,.43,0),(.35,.54,.48,0),(.56,.43,.44,0),(.75,.27,.25,0)],
     'shard':[(0,.29,.27,0),(.16,.49,.47,0),(.61,.40,.37,0),(.76,.27,.23,.03)],
     'seraph':[(0,.26,.26,0),(.09,.50,.50,0),(.17,.32,.32,0),(.25,.45,.45,0),(.34,.33,.33,0),(.72,.27,.27,0)],
     'dragon':[(0,.30,.28,0),(.08,.53,.48,0),(.19,.37,.35,0),(.29,.51,.47,0),(.43,.37,.42,.03),(.67,.38,.33,.08),(.80,.24,.20,.13)],
     'ritual':[(0,.30,.30,0),(.08,.30,.30,0),(.08,.49,.49,0),(.56,.47,.47,0),(.71,.35,.35,0),(.82,.24,.24,0)],
    }
    stations=profiles[shape];left=[(8+width*(c-a),start+length*t) for t,a,b,c in stations]
    right=[(8+width*(c+b),start+length*t) for t,a,b,c in stations]
    # Each point ends at a half-grid cell center, including asymmetric daggers.
    tipx=math.floor((8+tip)*2)/2+.25;top=round((start+length)*2)/2
    return Polygon(left+[(tipx-.35,top-1),(tipx,top),(tipx+.35,top-1)]+right[::-1]),start,top,tipx,length

def build_guard(w,h,width,profile=None):
    from weapon_fantasy_v5 import line,voxel,frame
    theme,kind,span,rise,end,pommel,wrap,graft=profile or hilt_profile(w.m['id'])
    idx=list(DESIGNS).index(w.m['id']);half=span/2
    primary='trim' if w.m['gem'] or magical(w.m) else 'metal'
    w.c('d13_guard_hub',8,h-.3,2.15,1.2,'engraved',d=1.8)
    for side in (-1,1):
        s=side
        if kind in ('straight','down'):pts=[(0,.2),(.70,rise*.55),(1,rise)]
        elif kind=='bastion':pts=[(0,.2),(.62,.2),(.62,rise),(1,rise)]
        elif kind=='stairs':pts=[(0,.2),(.34,.2),(.34,rise*.45),(.68,rise*.45),(.68,rise),(1,rise)]
        elif kind=='frame':pts=[(0,.2),(.46,.2),(.46,rise),(1,rise)]
        elif kind=='torii':pts=[(0,.2),(1,.2)]
        elif kind in ('crescent','eclipse'):pts=[(0,.2),(.40,-.2),(.77,rise*.3),(1,rise*(1.1 if s<0 else .58))]
        elif kind=='tide':pts=[(0,.2),(.35,rise*.6),(.65,.1),(1,rise*.65)]
        elif kind=='lightning':pts=[(0,.2),(.35,rise*.60),(.61,rise*.35),(.68,rise),(1,rise)]
        elif kind in ('talon','flame'):pts=[(0,.2),(.40,-.2),(.72,rise*.3),(1,rise)]
        elif kind=='roots':pts=[(0,.2),(.35,rise*.55),(.63,rise*.42),(1,rise*(1 if s<0 else .70))]
        elif kind=='duality':pts=[(0,.2),(.50,rise*(.60 if s<0 else .15)),(1,rise*(1 if s<0 else .55))]
        elif kind=='orbit':pts=[(0,.2),(.48,.2),(.80,rise*.25),(1,rise*.60)]
        else:pts=[(0,.2),(.40,rise*.30),(.76,rise*.55),(1,rise)]
        path=[(8+s*x*half,h+y) for x,y in pts]
        line(w,'d13_guard_'+kind,path,.75,primary,1.05,grid=.5)
        tx,ty=path[-1]
        if end in ('weight','plate','shield'):
            w.c('d13_guard_terminal_'+end,tx,ty-.5,1.3,1.3,primary,d=1.3)
        elif end=='notch':frame(w,'d13_guard_window',tx,ty+.1,1.5,1.5,.5,primary,1.15)
        elif end in ('feather','prism','fang','leaf','fin','blade','claw'):
            for j in range(2 if end in ('feather','prism','fang') else 1):
                base=path[1+j%2]
                line(w,'d13_guard_prong_'+end,[base,(base[0]+s*(.75+j*.25),base[1]+1),(base[0]+s*(1+j*.25),base[1]+1.75+j*.5)],.5,'crystal_blade' if end=='prism' else primary,1.2,grid=.5)
        elif end in ('sun','star','ember','bolt'):
            base=path[1];line(w,'d13_guard_ray',[base,(base[0]+s*.25,base[1]+1.5+(idx%3)*.25)],.5,primary,1.2,grid=.5)
        elif end=='moon':line(w,'d13_guard_hook',[path[-2],path[-1],(tx-s*.9,ty+.75)],.5,primary,1.15,grid=.5)
        if kind in ('roots','leaf'):
            base=path[-2];line(w,'d13_guard_twig',[base,(base[0]-s*.4,base[1]+1),(base[0]+s*.1,base[1]+1.75)],.5,'wood' if w.m['id'] in ('jade','emerald','esperite') else primary,1.2,grid=.5)
        if kind=='torii':
            w.c('d13_guard_post',8+s*half*.70,h-.1,.6,2.5,primary,d=1.2)
            # Short talismans hang outside the conservative hand volume.
            w.c('d13_guard_talisman',8+s*half*.70,h-1.2,.9,1.3,'ivory',d=.65)
        # A mounted pixel setting on an actual rail station; opaque and joined.
        ax,ay=path[1]
        w.c('d13_guard_setting',ax,ay-.3,.8,.65,primary,d=1.4)
        for z in (7.24,8.76):w.c('d13_guard_inset',ax,ay-.15,.4,.35,'gem' if w.m['gem'] else 'rune' if magical(w.m) else 'engraved',z=z,d=.16)
    if kind=='torii':w.c('d13_guard_roof',8,h+2,span+.75,.5,'ivory',d=1.3)
    if kind=='orbit':
        for z in (7.25,8.75):
            line(w,'d13_guard_orbit',[(8-half*.80,h+.6),(8-half*.50,h+2.6),(8,h+3.2),(8+half*.50,h+2.6),(8+half*.80,h+.6)],.5,primary,.35,z=z,grid=.5)
    if kind in ('shell','swept'):
        # An open side shell above the fist, front/back mounted at the hub.
        for z in (6.9,9.1):
            line(w,'d13_guard_side_ring',[(8,h+.5),(8-2.5,h+.8),(8-3,h+2.5),(8-1.5,h+3),(8,h+.5)],.5,primary,.4,z=z,grid=.5)
        w.c('d13_guard_ring_join',8,h+.1,.7,.9,'metal',d=2.8)
    w.c('d13_blade_collar',8,h+.55,2.25,1.2,'trim',d=1.5)
    for z in (7.04,8.96):w.c('d13_guard_seal',8,h,.9,.75,'gem' if w.m['gem'] else 'rune' if magical(w.m) else 'engraved',z=z,d=.18)

def root_ornament(w,start,width,depth,profile=None):
    from weapon_fantasy_v5 import line
    graft=(profile or hilt_profile(w.m['id']))[7]
    if not graft:return
    idx=list(DESIGNS).index(w.m['id']);height=3.5+(idx%3)*.5;margin=max(.9,width*.23)
    for z in (8-depth/2-.035,8+depth/2+.035):
        for s in (-1,1):
            root=(8+s*.6,start-.4)
            if graft=='roots':path=[root,(8+s*margin,start+.7),(8+s*(margin-.25),start+2),(8+s*(margin+.25),start+height)]
            elif graft in ('claws','flame'):path=[root,(8+s*(margin+.75),start+.6),(8+s*(margin+.25),start+height)]
            elif graft in ('crescent','fractures'):path=[root,(8+s*(margin+.5),start+.8),(8+s*(margin-.25),start+2.5),(8+s*margin,start+height)]
            elif graft=='circuit':path=[root,(8+s*margin,start+.6),(8+s*margin,start+2),(8+s*(margin+.5),start+2),(8+s*(margin+.5),start+height)]
            else:path=[root,(8+s*margin,start+1),(8+s*(margin+.25),start+height)]
            role='wood' if graft=='roots' and w.m['id'] in ('jade','emerald','esperite') else 'trim'
            line(w,'d13_root_'+graft,path,.5,role,.18,z=z,grid=.5)
            if graft in ('roots','feathers','claws','prisms','fins'):
                base=path[1];line(w,'d13_root_branch',[base,(base[0]+s*.75,base[1]+.75),(base[0]+s*.75,base[1]+1.5)],.5,role,.18,z=z,grid=.5)

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from greatsword_hilts_v10 import build_grip
    m=w.m;mid=m['id'];l,h,width,shape,pattern,*_=DESIGNS[mid]
    w.hilt=h;w.katana_grip=[8,h-GRIP_DROP,8]
    build_grip(w,h,hilt_profile(mid));build_guard(w,h,width)
    outer,start,top,tipx,length=region_for(m);assert outer.is_valid,mid
    region=outer;cuts=[]
    def carve(hole):
        nonlocal region
        if region.contains(hole.buffer(.6,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    if pattern=='glyph':
        for i in range(2):
            yy=round((start+5+i*2.75)*2)/2
            cells=[(0,0),(0,1),(1,1)] if (w.index+i)%2 else [(0,0),(0,1),(0,2),(1,0)]
            carve(unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in cells]))
    elif pattern in ('slot','bridges','offset','twin'):
        count=1 if pattern=='slot' else 3 if pattern in ('bridges','offset') else 2
        for i in range(count):
            y=round((start+length*(.30 if count==1 else .28+i*.14))*2)/2
            x=8+(.5 if i%2 else -.5) if pattern in ('offset','twin') else 8
            wide=min(1,width*.20);height=length*(.24 if count==1 else .085)
            carve(box(x-wide/2,y,x+wide/2,y+height))
    elif pattern in ('star','eye'):
        yy=round((start+length*.40)*2)/2
        cells=[(0,-1),(-1,0),(0,0),(1,0),(0,1)] if pattern=='star' else [(0,0),(0,1),(0,2)]
        carve(unary_union([box(7.75+x*.5,yy+y*.5,8.25+x*.5,yy+(y+1)*.5) for x,y in cells]))
    depth=.65 if width<4.5 else .75 if width<5.5 else .85
    voxel(w,'d13_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in cells if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=start,length=length,width=width,shape=shape,pattern=pattern,tip_end=top,tip_center=tipx)
    if m['gem']:
        for name,cs,role in [('d13_blade_core',cells-edge,'crystal_blade'),('d13_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth)
            w.meshes[-1].update(dagger_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:whole.update(dagger_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    root_ornament(w,start,width,depth)
    for p in w.boxes+w.meshes:
        if p['name'].startswith('g9_'):p['name']='d13_'+p['name'][3:]
    w.dagger_cells=cells;w.v2_role='v13_dagger_'+shape+'_'+DESIGNS[mid][5]+'_'+pattern

def fit(w,display):
    from katana_v6 import fit as vanilla_fit
    vanilla_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base_paint
    local=dict(part)
    if 'dagger_spec' in part:local['greatsword_spec']=part['dagger_spec']
    name='g9_'+ident[4:] if ident.startswith('d13_') else ident
    return base_paint(w,h,role,mat,face,frame,name,local,hilt_profile(mat['id']))

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base_pbr
    local=dict(part)
    if 'dagger_spec' in part:local['greatsword_spec']=part['dagger_spec']
    return base_pbr(albedo,normal,specular,mat,frame,local)
