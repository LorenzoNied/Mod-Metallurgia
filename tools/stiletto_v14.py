"""V14 stilettos: slender needles, authored ricassos and square spine relief.

Own recipes; shared grip/guard primitives accept a local profile without
changing the recipes or appearance of any previously approved family.
"""
import math

# physical length, grip, blade width, outline, aperture, guard, span, rise,
# terminal, pommel, wrap, root ornament, tip offset, theme, section, ricasso width
DESIGNS={
 'tin':(17.5,7.25,2,'taper','fuller','straight',6,.2,'rivet','square','bands',None,0,'Agulha de rebites','ridge',3),
 'lead':(18,7.75,2.75,'buttress','slot','bastion',7.5,1,'weight','block','double',None,.25,'Espigão de contrapesos','paired',4.25),
 'zinc':(17.75,7.5,2.25,'shoulder','glyph','fork',6.75,1.4,'notch','fork','rail',None,.25,'Lanceta galvanizada','ridge',3.5),
 'silver':(18.5,7.75,1.75,'lunar','glyph','crescent',8,2,'moon','crescent','diamond','crescent',.5,'Agulha lunar','flat',3.25),
 'nickel':(18.25,7.75,2.5,'parallel','slot','frame',7,1.25,'plate','cage','ladder',None,0,'Ponte de níquel','paired',3.75),
 'cobalt':(18.75,8,2,'quill','etched','wing',7.75,1.7,'feather','wing','diagonal',None,.5,'Espinho do falcão','ridge',3.5),
 'titanium':(19,8,1.5,'lancet','fuller','fork',6.5,1.8,'blade','fork','stitch',None,.25,'Agulha leve','ridge',2.75),
 'platinum':(18.5,8,2,'obelisk','eye','crown',7.75,1.75,'jewel','crown','diamond',None,0,'Estilete palaciano','flat',3.5),
 'brasanium':(19.75,8.5,2.5,'ember','twin','talon',9.5,2.5,'fang','fang','embers','claws',.25,'Fagulha da fornalha','paired',4),
 'umbralium':(19.25,8.25,2,'lunar','offset','crescent',8.5,2.3,'moon','crescent','broken','crescent',-.5,'Espinho oculto','ridge',3.75),
 'tungsten':(19,8.5,3,'buttress','bridges','bastion',9,1.5,'weight','steps','rail',None,0,'Perfurador da muralha','ridge',4.5),
 'astralium':(20.25,8.75,2.25,'comet','star','orbit',9.75,2.25,'star','star','stars','constellation',0,'Agulha de navegação','ridge',4),
 'chromium':(18.25,7.75,1.75,'lancet','twin','frame',7.25,1.5,'notch','square','rail',None,-.25,'Lanceta cromada','paired',3.25),
 'bismuth':(18.75,8,2.75,'terrace','slot','stairs',8.25,1.75,'step','steps','terrace',None,.25,'Escala iridescente','terrace',4.25),
 'orichalcum':(19,8.25,2.5,'tide','glyph','tide',8.5,2,'fin','anchor','wave','fins',.25,'Espinho das marés','ridge',3.75),
 'mithril':(19.5,8.25,1.5,'quill','eye','wing',8.75,2,'feather','star','frost','feathers',0,'Pena élfica','ridge',3.25),
 'adamantite':(19.75,8.5,2.75,'thorn','twin','talon',9.75,2.5,'fang','shield','chevron','claws',-.25,'Dente da sentinela','paired',4.25),
 'luminium':(19,8,2,'sprout','glyph','roots',8,2.25,'leaf','seed','vine','roots',.25,'Acúleo luminoso','ridge',3.5),
 'ignite':(20.25,8.75,2.75,'ember','bridges','flame',10.25,2.75,'ember','fang','embers','flame',.5,'Agulha vulcânica','terrace',4.5),
 'glacite':(20,8.5,2.25,'ice','slot','ice',9.25,2.75,'prism','fork','frost','prisms',0,'Lança da geada','ridge',4),
 'umbrite':(19.75,8.5,2.25,'shade','offset','eclipse',9.5,2.5,'fang','crescent','broken','fractures',-.5,'Agulha do exílio','paired',3.75),
 'solarite':(19.25,8.25,2.5,'sunray','eye','sun',9,1.75,'sun','sun','sun','rays',0,'Raio do amanhecer','ridge',4),
 'fulgurite':(19.75,8.5,1.75,'lightning','offset','lightning',8.5,2.5,'bolt','bolt','lightning','circuit',.5,'Fio de relâmpago','paired',3.5),
 'abyssite':(19.5,8.5,2.5,'tide','twin','tide',9.5,2.25,'fin','anchor','wave','fins',-.25,'Agulhão abissal','ridge',4.25),
 'resolvite':(19.25,8.25,2.5,'obelisk','bridges','bastion',8.75,1.75,'shield','shield','ladder',None,.25,'Pilar da vontade','terrace',4),
 'couragite':(19,8.25,2.25,'quill','glyph','wing',9,1.5,'claw','sun','chevron',None,-.25,'Espinho do leão','ridge',3.75),
 'furorite':(20.25,8.75,3,'thorn','slot','talon',10.5,2.75,'fang','fang','embers','claws',.25,'Presa da fúria','paired',4.5),
 'esperite':(19.5,8.25,2,'sprout','glyph','roots',8.75,2.5,'leaf','seed','vine','roots',-.25,'Espinho da esperança','ridge',3.75),
 'gold':(17.75,7.5,2.5,'sunray','eye','sun',7.5,1.5,'jewel','sun','sun',None,.25,'Agulha votiva','flat',3.75),
 'copper':(17.75,7.25,2.25,'sprout','fuller','leaf',7,1.5,'leaf','seed','bands','roots',0,'Acúleo de cobre','ridge',3.25),
 'iron':(18,7.5,2.25,'taper','fuller','straight',6.75,.6,'cap','shield','stitch',None,.25,'Agulha do ferreiro','ridge',3.25),
 'bronze':(18.25,7.75,2.5,'obelisk','slot','tide',7.75,1.6,'rivet','anchor','wave',None,-.25,'Estilete do templo','flat',3.75),
 'brass':(18,7.75,2.25,'shoulder','glyph','frame',7.5,1.75,'notch','cage','ladder',None,0,'Lanterna de latão','terrace',3.75),
 'electrum':(18.75,8,2.25,'duality','twin','duality',8.25,1.75,'jewel','star','duality','duality',.25,'Agulha bicolor','paired',4),
 'steel':(18.75,8,2,'lancet','fuller','swept',8,1.5,'blade','shield','chevron',None,0,'Estilete de cavalaria','ridge',3.5),
 'nickel_steel':(19.25,8.25,2.75,'parallel','bridges','bastion',8.5,1.5,'weight','block','rail',None,-.25,'Espigão reforçado','paired',4.25),
 'tungsten_carbide':(20,8.75,3,'terrace','bridges','stairs',10,2,'weight','block','terrace',None,.25,'Agulhão do monólito','terrace',4.5),
 'aurorite':(20.5,8.75,2.25,'comet','twin','orbit',10.25,2.5,'star','cage','stars','constellation',-.25,'Agulha da aurora','paired',4.25),
 'stainless_steel':(18.5,7.75,1.75,'taper','glyph','straight',7.25,1,'blade','wing','diagonal',None,-.25,'Agulha polida','ridge',3),
 'damascus_steel':(19,8,2.25,'quill','etched','swept',8.25,1.75,'feather','crescent','folded',None,.25,'Agulha de aço dobrado','ridge',3.75),
 'vaporite':(20.25,8.75,2.5,'duality','twin','duality',9.75,2.25,'prism','fork','duality','duality',-.25,'Agulha de duas estações','paired',4.25),
 'eclipsite':(20.25,8.75,2.5,'shade','offset','eclipse',10.25,2.75,'moon','sun','duality','crescent',.5,'Ponte do eclipse','terrace',4),
 'tempestite':(20.5,9,2.25,'lightning','twin','lightning',10,3,'bolt','bolt','lightning','circuit',-.5,'Agulhão da tormenta','paired',4),
 'jade':(18.25,7.75,2.25,'sprout','eye','leaf',7.75,1.75,'leaf','seed','vine','roots',.5,'Acúleo de jade','flat',3.75),
 'ruby':(18.75,8,2.5,'prism','slot','crown',8.5,2,'jewel','crown','diamond',None,0,'Agulha do coração','ridge',4),
 'sapphire':(19.25,8.25,2.25,'tide','twin','tide',8.75,2,'fin','anchor','wave','fins',.5,'Agulhão real','paired',3.75),
 'topaz':(18.5,8,2,'quill','eye','wing',8.25,1.5,'jewel','sun','diamond',None,-.5,'Pena de âmbar','flat',3.5),
 'emerald':(19,8,2.5,'terrace','slot','roots',9,2.75,'leaf','steps','vine','roots',0,'Agulha dos terraços','terrace',4),
 'amethyst':(18.75,8.25,2.5,'geode','glyph','crystal',9,2.5,'prism','crown','diamond','prisms',.25,'Agulha do geodo','ridge',4),
 'quartz':(18.25,7.75,2,'prism','fuller','crystal',7.75,1.75,'prism','fork','rail',None,-.25,'Agulha leitosa','ridge',3.5),
 'ethereal_crystal':(20.5,8.75,1.75,'seraph','twin','wing',10,2.5,'feather','wing','stars','feathers',0,'Pena do firmamento','ridge',3.75),
 'blood_crystal':(20,8.75,2.75,'thorn','glyph','talon',10.75,3,'fang','fang','embers','claws',-.5,'Agulha dracônica','paired',4.5),
 'void_crystal':(20.5,9,2,'shade','offset','eclipse',10,2.75,'moon','crescent','broken','fractures',.5,'Agulha espectral','terrace',4),
 'solar_crystal':(19.75,8.5,2.75,'sunray','eye','sun',9.5,2.25,'sun','sun','sun','rays',0,'Agulha imperial','ridge',4.25),
 'glacial_crystal':(20.25,8.75,2.25,'ice','slot','ice',10.25,3.25,'prism','fork','frost','prisms',.25,'Estaca glacial','ridge',4.25),
 'spirit_crystal':(20,8.5,2.25,'ritual','glyph','torii',9.5,1.75,'talisman','cage','spirit','roots',-.25,'Agulha do santuário','flat',3.75),
}
GRIP_DROP=2.75

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def hilt_profile(mid):
    d=DESIGNS[mid]
    return (d[13],d[5],d[6],d[7],d[8],d[9],d[10],d[11])

def region_for(mat):
    from weapon_mesh import Polygon
    mid=mat['id'];d=DESIGNS[mid];physical,h,width,shape=d[:4];root=d[15]
    length=physical/(.8+.2*mat['length']);start=h+.75
    # The lower 30 percent carries the wider, individualized ricasso. The
    # remaining needle stays narrow, even on the heaviest fantasy materials.
    profiles={
     'taper':[(0,.34,.34,0),(.08,.50,.50,0),(.22,.39,.39,0)],
     'buttress':[(0,.32,.32,0),(.06,.52,.52,0),(.14,.52,.52,0),(.14,.40,.40,0),(.26,.38,.38,0)],
     'shoulder':[(0,.30,.30,0),(.07,.30,.30,0),(.07,.51,.51,0),(.20,.51,.51,0),(.28,.35,.35,0)],
     'lunar':[(0,.33,.32,0),(.12,.45,.44,-.04),(.25,.39,.35,.03)],
     'parallel':[(0,.30,.30,0),(.10,.47,.47,0),(.25,.47,.47,0)],
     'quill':[(0,.28,.28,0),(.08,.50,.50,0),(.14,.35,.35,0),(.20,.44,.44,0),(.28,.31,.31,0)],
     'lancet':[(0,.29,.29,0),(.13,.44,.44,0),(.26,.34,.34,0)],
     'obelisk':[(0,.29,.29,0),(.09,.48,.48,0),(.23,.48,.48,0),(.28,.34,.34,0)],
     'ember':[(0,.32,.32,0),(.08,.52,.48,0),(.15,.36,.38,0),(.22,.46,.50,0),(.29,.32,.34,0)],
     'comet':[(0,.31,.31,0),(.07,.50,.50,0),(.19,.50,.50,0),(.19,.37,.37,0),(.28,.34,.34,0)],
     'terrace':[(0,.29,.29,0),(.07,.51,.51,0),(.15,.51,.51,0),(.15,.43,.43,0),(.23,.43,.43,0),(.23,.34,.34,0)],
     'tide':[(0,.29,.29,0),(.10,.45,.48,-.03),(.20,.49,.42,.03),(.28,.34,.37,0)],
     'thorn':[(0,.29,.29,0),(.07,.52,.52,0),(.13,.35,.35,0),(.20,.49,.49,0),(.28,.34,.34,0)],
     'sprout':[(0,.27,.27,0),(.11,.40,.40,0),(.20,.50,.50,0),(.29,.34,.34,0)],
     'ice':[(0,.28,.28,0),(.10,.53,.48,0),(.20,.44,.44,0),(.29,.32,.32,0)],
     'shade':[(0,.30,.30,0),(.10,.45,.50,0),(.18,.39,.36,-.04),(.27,.35,.38,.02)],
     'sunray':[(0,.29,.29,0),(.08,.51,.51,0),(.14,.37,.37,0),(.21,.47,.47,0),(.29,.33,.33,0)],
     'lightning':[(0,.30,.30,0),(.09,.48,.40,-.03),(.17,.35,.43,.04),(.25,.44,.36,-.02)],
     'duality':[(0,.30,.30,0),(.10,.50,.40,0),(.18,.40,.50,0),(.28,.35,.35,0)],
     'prism':[(0,.28,.28,0),(.13,.50,.50,0),(.25,.40,.40,0)],
     'geode':[(0,.28,.28,0),(.08,.49,.45,0),(.16,.40,.42,0),(.22,.51,.48,0),(.29,.33,.34,0)],
     'seraph':[(0,.27,.27,0),(.07,.50,.50,0),(.13,.33,.33,0),(.20,.43,.43,0),(.28,.30,.30,0)],
     'ritual':[(0,.28,.28,0),(.07,.28,.28,0),(.07,.49,.49,0),(.24,.49,.49,0),(.28,.33,.33,0)],
    }
    tipx=math.floor((8+d[12])*2)/2+.25;top=round((start+length)*2)/2
    left=[(8+root*(c-a),start+length*t) for t,a,b,c in profiles[shape]]
    right=[(8+root*(c+b),start+length*t) for t,a,b,c in profiles[shape]]
    for t,r in ((.34,.45),(.58,.34),(.78,.23)):
        center=8+(tipx-8)*t
        left.append((center-width*r,start+length*t));right.append((center+width*r,start+length*t))
    return Polygon(left+[(tipx-.35,top-1),(tipx,top),(tipx+.35,top-1)]+right[::-1]),start,top,tipx,length

def relief(w,cells,start,length,depth,section):
    """Square central or paired ribs, clipped to occupied blade cells.

    Native strips split at apertures so the rib cannot cover any real hole.
    Every strip overlaps its blade face rather than floating above it.
    """
    if section=='flat':return
    from collections import defaultdict
    rows=defaultdict(list)
    for x,y in cells:
        yy=(y+.5)*.5
        if start+3<yy<start+length*(.65 if section=='terrace' else .78):rows[y].append(x)
    selected=defaultdict(list)
    for y,xs in sorted(rows.items()):
        center=(min(xs)+max(xs))/2
        candidates=([min(xs,key=lambda x:abs(x-center))] if section!='paired' else sorted({min(xs),max(xs)}))
        for x in candidates:
            # A minimum local body width keeps the tip clear and its silhouette fine.
            if len(xs)>=3:selected[x].append(y)
    for x,ys in selected.items():
        runs=[]
        for y in ys:
            if runs and runs[-1][1]==y:runs[-1]=(runs[-1][0],y+1)
            else:runs.append((y,y+1))
        for a,b in runs:
            if section=='terrace' and (a//3)%2:continue
            for z in (8-depth/2-.055,8+depth/2+.055):
                w.c('s14_blade_relief_'+section,(x+.5)*.5,a*.5,.5,(b-a)*.5,'crystal_blade' if w.m['gem'] else 'metal',z=z,d=.16)

def build(w):
    from weapon_mesh import Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from greatsword_hilts_v10 import build_grip
    from dagger_v13 import build_guard,root_ornament
    m=w.m;mid=m['id'];d=DESIGNS[mid];physical,h,width,shape,pattern=d[:5];profile=hilt_profile(mid)
    w.hilt=h;w.katana_grip=[8,h-GRIP_DROP,8]
    build_grip(w,h,profile);build_guard(w,h,width,profile)
    outer,start,top,tipx,length=region_for(m);assert outer.is_valid,mid
    region=outer;cuts=[]
    def carve(hole):
        nonlocal region
        if region.contains(hole.buffer(.5,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    # Keep perforations in the reinforced ricasso; the upper needle is solid.
    if pattern=='glyph':
        yy=round((start+length*.13)*2)/2
        carve(unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in ((0,0),(0,1),(1,1))]))
    elif pattern in ('slot','bridges','offset','twin'):
        count=1 if pattern=='slot' else 2
        for i in range(count):
            y=round((start+length*(.105+i*.105))*2)/2
            x=8+(.25 if i%2 else -.25) if pattern in ('offset','twin') else 8
            carve(box(x-.25,y,x+.25,y+length*(.13 if count==1 else .055)))
    elif pattern in ('star','eye'):
        yy=round((start+length*.14)*2)/2
        cs=[(0,-1),(-1,0),(0,0),(1,0),(0,1)] if pattern=='star' else [(0,0),(0,1)]
        carve(unary_union([box(7.75+x*.5,yy+y*.5,8.25+x*.5,yy+(y+1)*.5) for x,y in cs]))
    depth=.5 if width<2.5 else .6
    voxel(w,'s14_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in cells if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=start,length=length,width=d[15],shape=shape,pattern=pattern,tip_end=top,tip_center=tipx)
    if m['gem']:
        for name,cs,role in [('s14_blade_core',cells-edge,'crystal_blade'),('s14_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth)
            w.meshes[-1].update(stiletto_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:whole.update(stiletto_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    # Relief is clipped to opaque core cells on crystals: it never covers the
    # translucent cutting perimeter with an opaque strip.
    relief(w,cells-edge if m['gem'] else cells,start,length,depth,d[14])
    root_ornament(w,start,min(d[15],3.5),depth,profile)
    for p in w.boxes+w.meshes:
        if p['name'].startswith('g9_'):p['name']='s14_'+p['name'][3:]
        elif p['name'].startswith('d13_'):p['name']='s14_'+p['name'][4:]
    w.stiletto_cells=cells;w.v2_role='v14_stiletto_'+shape+'_'+d[14]+'_'+d[5]+'_'+pattern

def fit(w,display):
    from katana_v6 import fit as vanilla_fit
    vanilla_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base_paint
    local=dict(part)
    if 'stiletto_spec' in part:local['greatsword_spec']=part['stiletto_spec']
    name='g9_'+ident[4:] if ident.startswith('s14_') else ident
    return base_paint(w,h,role,mat,face,frame,name,local,hilt_profile(mat['id']))

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base_pbr
    local=dict(part)
    if 'stiletto_spec' in part:local['greatsword_spec']=part['stiletto_spec']
    return base_pbr(albedo,normal,specular,mat,frame,local)
