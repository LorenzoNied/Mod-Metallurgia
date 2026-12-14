"""V11 longswords: elongated silhouettes and material-authored hilts.

Concepts/references: docs/ESPADAS_LONGAS_V11.md. Minecraft square geometry,
vanilla grip anchor, edge-only crystal translucency and native animated atlases.
"""
import math
from collections import defaultdict

# blade length, handle length, width, outline, interior layout
DESIGNS={
 'tin':(44,8.5,3.5,'knight','fuller'),
 'lead':(50,10.5,7,'bastion','slot'),
 'zinc':(47,9,3.75,'ridge','glyph'),
 'silver':(53,9.5,3.5,'moon','glyph'),
 'nickel':(49,9.5,4.5,'knight','twin'),
 'cobalt':(58,10.5,4.25,'storm','glyph'),
 'titanium':(62,11,2.75,'estoc','fuller'),
 'platinum':(55,10,4,'leaf','fuller'),
 'brasanium':(68,13,7,'thorn','slot'),
 'umbralium':(64,12,4.75,'moon','offset'),
 'tungsten':(66,13,7.5,'bastion','bridges'),
 'astralium':(78,14.5,5.5,'astral','offset'),
 'chromium':(57,10.5,3.25,'estoc','twin'),
 'bismuth':(58,11,5.75,'terrace','slot'),
 'orichalcum':(63,11.5,5.25,'leaf','glyph'),
 'mithril':(70,12,3.25,'slender','fuller'),
 'adamantite':(69,13,7.25,'thorn','twin'),
 'luminium':(61,11.5,4,'leaf','glyph'),
 'ignite':(75,14,7.75,'flame','bridges'),
 'glacite':(74,13.5,5.5,'ice','bridges'),
 'umbrite':(73,13.5,5.25,'moon','offset'),
 'solarite':(71,12.5,6,'radiant','fuller'),
 'fulgurite':(72,13,4,'storm','offset'),
 'abyssite':(73,13.5,6.25,'wave','twin'),
 'resolvite':(68,12.5,5.75,'ridge','bridges'),
 'couragite':(67,12,6,'leaf','glyph'),
 'furorite':(74,14,8,'thorn','slot'),
 'esperite':(65,11.5,4.5,'leaf','glyph'),
 'gold':(48,9,5,'radiant','fuller'),
 'copper':(46,8.5,4.25,'leaf','glyph'),
 'iron':(46,9,4,'knight','fuller'),
 'bronze':(51,9.5,4.75,'leaf','slot'),
 'brass':(50,9.5,4.5,'ridge','glyph'),
 'electrum':(56,10.5,4.75,'radiant','twin'),
 'steel':(59,11,4.75,'knight','fuller'),
 'nickel_steel':(64,12,6.25,'bastion','twin'),
 'tungsten_carbide':(76,14.5,8.5,'terrace','bridges'),
 'aurorite':(80,14.5,5,'astral','twin'),
 'stainless_steel':(58,10.5,3.75,'slender','glyph'),
 'damascus_steel':(59,11,5,'ridge','glyph'),
 'vaporite':(78,14,6,'flame','twin'),
 'eclipsite':(79,14.5,5.75,'moon','offset'),
 'tempestite':(81,15,5.25,'storm','twin'),
 'jade':(53,10,4.75,'leaf','glyph'),
 'ruby':(59,11,5.75,'radiant','slot'),
 'sapphire':(62,11.5,4.75,'wave','twin'),
 'topaz':(57,10.5,4.5,'ridge','glyph'),
 'emerald':(61,11,5.25,'terrace','slot'),
 'amethyst':(56,10.5,5.5,'hexagon','glyph'),
 'quartz':(54,10,4.75,'crystal','fuller'),
 'ethereal_crystal':(82,14,4,'seraph','twin'),
 'blood_crystal':(76,14,7,'thorn','glyph'),
 'void_crystal':(81,14.5,4.5,'moon','offset'),
 'solar_crystal':(70,12.5,7,'radiant','fuller'),
 'glacial_crystal':(80,14,6.5,'ice','bridges'),
 'spirit_crystal':(77,13.5,5.5,'astral','bridges'),
}

# theme, guard family, span, rise, tip detail, pommel, grip texture, root detail
HILTS={
 'tin':('Cruz de rebites','straight',8.5,.5,'rivet','square','stitch',None),
 'lead':('Travessa de contrapesos','fortress',11.5,2,'weight','block','double',None),
 'zinc':('Forquilha de três dentes','fork',10.5,2.5,'notch','fork','rail',None),
 'silver':('Lua de prata','crescent',11.5,3.5,'moon','star','diamond',None),
 'nickel':('Ponte vazada','frame',10.5,2,'plate','shield','ladder',None),
 'cobalt':('Asas do vendaval','wing',12.5,-2.5,'feather','fork','diagonal',None),
 'titanium':('Lâminas leves','fork',11,3.5,'blade','wing','stitch',None),
 'platinum':('Diadema do guardião','crown',12.5,3,'jewel','cage','diamond',None),
 'brasanium':('Garras da fornalha','talon',16.5,4.5,'fang','fang','embers','claws'),
 'umbralium':('Crescente oculto','crescent',14.5,4,'moon','cage','broken','crescent'),
 'tungsten':('Portões da muralha','fortress',17,2.5,'plate','steps','rail',None),
 'astralium':('Rosa de navegação','star',17.5,4,'star','sun','stars','constellation'),
 'chromium':('Janelas espelhadas','frame',11.5,3,'notch','square','ladder',None),
 'bismuth':('Escadaria prismática','stairs',13.5,3.5,'step','cage','terrace',None),
 'orichalcum':('Três correntes','tide',14.5,4,'fin','anchor','wave','fins'),
 'mithril':('Plumas de inverno','wing',14.5,-4,'feather','star','frost','feathers'),
 'adamantite':('Presas do sentinela','talon',17.5,4,'fang','shield','chevron','claws'),
 'luminium':('Ramos da luz','roots',13.5,4,'leaf','sun','vine','roots'),
 'ignite':('Coroa da fornalha','talon',18.5,5.5,'ember','block','embers','flame'),
 'glacite':('Ramos de geada','ice',17,5,'prism','crown','frost','prisms'),
 'umbrite':('Lua do exílio','crescent',17.5,5.5,'fang','fork','chevron','fractures'),
 'solarite':('Oito raios','sun',16.5,4,'sun','crown','sun','rays'),
 'fulgurite':('Travessa do relâmpago','lightning',15.5,5,'bolt','star','lightning','circuit'),
 'abyssite':('Aletas do abismo','tide',18,4.5,'fin','cage','wave','fins'),
 'resolvite':('Escudos da vontade','fortress',16.5,3.5,'shield','crown','ladder',None),
 'couragite':('Leão vigilante','wing',16.5,-3,'claw','sun','chevron',None),
 'furorite':('Mandíbula da fúria','talon',19.5,5,'fang','crown','embers','claws'),
 'esperite':('Ramos entrelaçados','roots',15.5,4.5,'leaf','seed','vine','roots'),
 'gold':('Auréola cerimonial','sun',11.5,2.5,'jewel','crown','double',None),
 'copper':('Broto de cobre','leaf',10,2.5,'leaf','anchor','bands',None),
 'iron':('Cruz de guarda','straight',9.5,-.5,'cap','shield','stitch',None),
 'bronze':('Volutas do templo','tide',11.5,3,'rivet','steps','wave',None),
 'brass':('Cesto de janelas','frame',11,2.5,'jewel','sun','ladder',None),
 'electrum':('Coroa bicolor','duality',13,3.5,'jewel','star','duality',None),
 'steel':('Alas de cavalaria','wing',13.5,-2.5,'blade','fork','chevron',None),
 'nickel_steel':('Torres de aço','fortress',14.5,2.5,'weight','shield','rail',None),
 'tungsten_carbide':('Terraços da fortaleza','stairs',20,4,'weight','block','terrace',None),
 'aurorite':('Astrolábio da aurora','star',19,5,'star','cage','stars','constellation'),
 'stainless_steel':('Cruz polida','straight',10.5,1.5,'blade','wing','diagonal',None),
 'damascus_steel':('Penas de aço dobrado','wing',13,-3.5,'feather','cage','folded',None),
 'vaporite':('Asas de duas estações','duality',18.5,4.5,'prism','sun','duality','duality'),
 'eclipsite':('Órbita do eclipse','eclipse',19.5,5.5,'moon','star','duality','crescent'),
 'tempestite':('Crista do céu','lightning',19,6,'bolt','fork','lightning','circuit'),
 'jade':('Folhas de jade','leaf',12.5,3.5,'leaf','cage','vine','roots'),
 'ruby':('Coração coroado','crown',14.5,4,'jewel','seed','diamond',None),
 'sapphire':('Ondas de safira','tide',14,4.5,'fin','wing','wave','fins'),
 'topaz':('Plumas de âmbar','wing',14,-3,'jewel','sun','diamond',None),
 'emerald':('Raízes da floresta','roots',14.5,5,'leaf','fork','vine','roots'),
 'amethyst':('Geodo aberto','crystal',14.5,4.5,'prism','star','diamond',None),
 'quartz':('Prismas do templo','crystal',12.5,3.5,'prism','crown','rail',None),
 'ethereal_crystal':('Penas celestiais','wing',20,-4.5,'feather','wing','stars','feathers'),
 'blood_crystal':('Presas rubras','talon',21,6,'fang','block','embers','claws'),
 'void_crystal':('Lua fraturada','crescent',18.5,6,'moon','cage','broken','fractures'),
 'solar_crystal':('Coroa do amanhecer','sun',18,5,'sun','star','sun','rays'),
 'glacial_crystal':('Prismas da neve','ice',20,6,'prism','fork','frost','prisms'),
 'spirit_crystal':('Portal de talismãs','torii',19,4,'talisman','square','spirit','roots'),
}

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def region_for(design):
    from weapon_mesh import Polygon
    length,h,width,shape,pattern=design;start=h+.75
    # Stations: height ratio, half-width ratio, center shift. The upper taper
    # of each authored silhouette ends at a single half-grid cell center.
    profiles={
      'knight':[(0,.36,0),(.08,.5,0),(.64,.40,0),(.78,.32,0)],
      'slender':[(0,.36,0),(.08,.43,0),(.74,.32,0)],
      'estoc':[(0,.42,0),(.12,.48,0),(.78,.26,0)],
      'bastion':[(0,.32,0),(.07,.32,0),(.07,.5,0),(.70,.48,0),(.76,.43,0)],
      'ridge':[(0,.30,0),(.05,.30,0),(.05,.50,0),(.18,.50,0),(.18,.38,0),(.74,.36,0)],
      'leaf':[(0,.28,0),(.16,.40,0),(.36,.50,0),(.65,.42,0),(.78,.30,0)],
      'moon':[(0,.32,0),(.16,.46,-.04),(.45,.44,.08),(.74,.34,.10)],
      'wave':[(0,.32,0),(.15,.44,-.06),(.38,.48,.06),(.62,.40,-.02),(.77,.32,.04)],
      'thorn':[(0,.28,0),(.07,.5,0),(.12,.35,0),(.17,.50,0),(.23,.37,0),(.70,.42,0),(.78,.32,0)],
      'terrace':[(0,.28,0),(.06,.5,0),(.23,.5,0),(.23,.42,0),(.48,.42,0),(.48,.34,0),(.76,.34,0)],
      'radiant':[(0,.30,0),(.08,.50,0),(.14,.38,0),(.20,.50,0),(.38,.50,0),(.75,.34,0)],
      'astral':[(0,.32,0),(.06,.5,0),(.19,.5,0),(.19,.38,0),(.78,.38,0)],
      'ice':[(0,.28,0),(.08,.55,0),(.16,.46,0),(.23,.35,0),(.74,.38,0)],
      'hexagon':[(0,.30,0),(.12,.50,0),(.68,.50,0),(.79,.36,0)],
      'crystal':[(0,.30,0),(.14,.50,0),(.70,.38,0),(.78,.30,0)],
      'seraph':[(0,.28,0),(.08,.50,0),(.14,.34,0),(.21,.46,0),(.28,.34,0),(.76,.32,0)],
      'flame':[(0,.30,0),(.10,.50,0),(.19,.34,-.03),(.29,.48,.04),(.43,.38,-.03),(.74,.35,.03)],
      'storm':[(0,.30,0),(.14,.45,-.05),(.28,.35,.10),(.43,.45,-.04),(.60,.35,.08),(.77,.30,.02)],
    }
    left=[(8+width*(c-r),start+length*t) for t,r,c in profiles[shape]]
    right=[(8+width*(c+r),start+length*t) for t,r,c in profiles[shape]]
    top=round((start+length)*2)/2
    return Polygon(left+[(8.25,top)]+right[::-1]),start,top

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from greatsword_hilts_v10 import build_grip,build_guard,blade_graft
    m=w.m;mid=m['id'];length,h,width,shape,pattern=DESIGNS[mid];profile=HILTS[mid]
    w.hilt=h;w.katana_grip=[8,h-2.25,8]
    build_grip(w,h,profile);build_guard(w,h-.1,width,profile)
    outer,start,top=region_for(DESIGNS[mid]);assert outer.is_valid,mid
    region=outer;cuts=[]
    def carve(hole):
        nonlocal region
        if region.contains(hole.buffer(.6,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    if pattern=='glyph':
        for i in range(2):
            yy=round((start+3+i*4)*2)/2
            cells=([(0,0),(0,1),(1,1)] if (w.index+i)%2 else [(0,0),(0,1),(0,2),(1,0)])
            carve(unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in cells]))
    elif pattern in ('slot','bridges','offset'):
        count=1 if pattern=='slot' else 3
        for i in range(count):
            y=start+length*(.25 if count==1 else .22+i*.17)
            x=8+(.5 if i%2 else -.5) if pattern=='offset' else 8
            wide=min(1.25,width*.22);height=length*(.32 if count==1 else .115)
            carve(box(x-wide/2,y,x+wide/2,y+height))
    elif pattern=='twin':
        for i in range(2):
            x=8+(-1 if i==0 else 1)*width*.18;y=start+length*(.27+i*.16)
            carve(box(x-.25,y,x+.25,y+length*.22))
    depth=.65 if width<=4 else .8 if width<6 else .95
    voxel(w,'l11_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2))
        for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in cells if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=start,length=length,width=width,shape=shape,pattern=pattern,tip_end=top,tip_center=8.25)
    if m['gem']:
        for name,cs,role in [('l11_blade_core',cells-edge,'crystal_blade'),('l11_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth)
            w.meshes[-1].update(longsword_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:
        whole.update(longsword_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    blade_graft(w,start,width,length,depth,profile)
    # Reuse proven construction primitives with dedicated names and metadata;
    # no global greatsword recipe is changed while building a longsword.
    for p in w.boxes+w.meshes:
        if p['name'].startswith('g9_'):p['name']='l11_'+p['name'][3:]
    w.longsword_cells=cells;w.v2_role='v11_longsword_'+shape+'_'+profile[1]+'_'+pattern

def fit(w,display):
    from katana_v6 import fit as vanilla_fit
    vanilla_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base_paint
    local=dict(part)
    if 'longsword_spec' in part:local['greatsword_spec']=part['longsword_spec']
    name='g9_'+ident[4:] if ident.startswith('l11_') else ident
    return base_paint(w,h,role,mat,face,frame,name,local,HILTS[mat['id']])

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base_pbr
    local=dict(part)
    if 'longsword_spec' in part:local['greatsword_spec']=part['longsword_spec']
    return base_pbr(albedo,normal,specular,mat,frame,local)
