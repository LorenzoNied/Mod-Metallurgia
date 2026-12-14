"""V15 pikes: long thin shafts, individual heads, sockets and butt ferrules.

All final geometry is orthogonal custom mesh. This permits long hafts without
violating the native cuboid coordinate limit or shrinking the physical pole.
"""
import math

# physical shaft, head length, head width, outline, aperture, socket family,
# socket span/rise, terminal, butt, wrap, root ornament, tip offset, theme,
# shaft material treatment, decorative collar count
DESIGNS={
 'tin':(48,12,3.5,'spear','fuller','straight',5,.25,'rivet','square','bands',None,0,'Pique do artesão','ash',2),
 'lead':(50,14,5.75,'bastion','slot','bastion',7,1,'weight','block','double',None,.25,'Cabeça de contrapesos','dark',3),
 'zinc':(51,13.5,3.75,'ridge','glyph','fork',6,1.5,'notch','fork','rail',None,.25,'Nervura galvanizada','ash',3),
 'silver':(54,16,3.5,'moon','glyph','crescent',7.5,2,'moon','crescent','diamond','crescent',.5,'Pique lunar','ebony',3),
 'nickel':(52,14.5,4.25,'parallel','twin','frame',6.5,1.25,'plate','cage','ladder',None,0,'Ponte acetinada','dark',3),
 'cobalt':(56,17,4,'hawk','etched','wing',7.25,1.75,'feather','wing','diagonal',None,.75,'Pique do falcão','redwood',3),
 'titanium':(58,16.5,3,'needle','fuller','fork',5.75,1.75,'blade','fork','stitch',None,.25,'Agulha de campo','ash',2),
 'platinum':(55,16,4.5,'royal','glyph','crown',7.5,1.75,'jewel','crown','diamond',None,0,'Pique palaciano','ivory',4),
 'brasanium':(62,20,5.5,'fang','bridges','talon',9.25,2.5,'fang','fang','embers','claws',.5,'Presa da fornalha','charred',4),
 'umbralium':(60,18.5,4.5,'hook','offset','crescent',8.5,2.5,'moon','crescent','broken','crescent',.75,'Lua oculta','ebony',3),
 'tungsten':(60,18,6.25,'bastion','slot','bastion',8.75,1.5,'weight','block','rail',None,0,'Bastião de campanha','dark',4),
 'astralium':(70,23,5,'comet','star','orbit',10,2.5,'star','star','stars','constellation',.25,'Pique de navegação','astral',4),
 'chromium':(54,15.5,3.25,'lancet','twin','frame',6.75,1.5,'notch','square','rail',None,-.25,'Lanceta espelhada','ash',3),
 'bismuth':(56,16,5.5,'terrace','slot','stairs',8,2,'step','steps','terrace',None,.25,'Terraços iridescentes','violet',4),
 'orichalcum':(59,18,5,'wave','glyph','tide',8.25,2.25,'fin','anchor','wave','fins',.5,'Marés antigas','redwood',4),
 'mithril':(64,20.5,3.5,'elven','eye','wing',9,2.25,'feather','star','frost','feathers',.25,'Pluma de inverno','ivory',3),
 'adamantite':(64,21,6.5,'thorn','twin','talon',10,2.75,'fang','shield','chevron','claws',-.25,'Dente da sentinela','charred',4),
 'luminium':(60,18,4.25,'bud','glyph','roots',8,2.5,'leaf','seed','vine','roots',.25,'Broto luminoso','forest',3),
 'ignite':(68,22,6.5,'flame','bridges','flame',10.5,3,'ember','fang','embers','flame',.75,'Fornalha de obsidiana','charred',5),
 'glacite':(67,21.5,5,'ice','bridges','ice',10,3,'prism','fork','frost','prisms',0,'Pique da geada','frost',4),
 'umbrite':(66,21,4.75,'recurve','offset','eclipse',9.75,2.75,'fang','crescent','broken','fractures',.75,'Aguilhão do exílio','ebony',4),
 'solarite':(65,20,5.5,'radiant','eye','sun',9.25,2.25,'sun','sun','sun','rays',0,'Pique da aurora','redwood',4),
 'fulgurite':(66,20.5,3.75,'bolt','offset','lightning',8.5,2.75,'bolt','bolt','lightning','circuit',.5,'Relâmpago violeta','violet',4),
 'abyssite':(67,21,5.75,'fin','twin','tide',10,2.5,'fin','anchor','wave','fins',-.5,'Dente do abismo','abyss',4),
 'resolvite':(63,19.5,5.25,'ridge','bridges','bastion',9,2,'shield','shield','ladder',None,.25,'Bastião da vontade','ivory',4),
 'couragite':(62,19,5.5,'lion','glyph','wing',9.25,2,'claw','sun','chevron',None,0,'Garra do leão','redwood',3),
 'furorite':(68,22.5,7.25,'barb','slot','talon',11,3.25,'fang','fang','embers','claws',.75,'Mandíbula carmesim','charred',5),
 'esperite':(64,19.5,4.75,'willow','glyph','roots',9,2.75,'leaf','seed','vine','roots',.5,'Ramos da esperança','forest',4),
 'gold':(50,14,4.5,'ceremonial','eye','sun',6.75,1.5,'jewel','sun','sun',None,0,'Pique votivo','redwood',4),
 'copper':(49,13,4.25,'leaf','fuller','leaf',6,1.75,'leaf','seed','bands','roots',.25,'Folha de cobre','redwood',3),
 'iron':(52,14,3.75,'spear','fuller','straight',5.5,.5,'cap','shield','stitch',None,.25,'Pique do ferreiro','ash',3),
 'bronze':(53,15.5,5,'ancient','slot','tide',7.25,1.75,'rivet','anchor','wave',None,0,'Folha do templo','dark',3),
 'brass':(52,15,4.5,'ridge','glyph','frame',7,1.75,'notch','cage','ladder',None,.5,'Lanterna de latão','dark',4),
 'electrum':(57,17,4.75,'duality','twin','duality',8,2,'jewel','star','duality','duality',-.25,'Duas ligas','redwood',4),
 'steel':(57,16.5,4.25,'knight','fuller','swept',7.5,1.75,'blade','shield','chevron',None,0,'Pique de cavalaria','ash',3),
 'nickel_steel':(60,18.5,5.75,'parallel','bridges','bastion',8.5,1.75,'weight','block','rail',None,.5,'Espinha reforçada','dark',4),
 'tungsten_carbide':(69,22,7,'monolith','bridges','stairs',10.75,2.5,'weight','steps','terrace',None,0,'Monólito de cerco','charred',5),
 'aurorite':(72,23,5.25,'comet','twin','orbit',10.5,2.75,'star','cage','stars','constellation',-.5,'Pique da aurora boreal','astral',5),
 'stainless_steel':(56,16,3.5,'lancet','glyph','straight',6.25,1,'blade','wing','diagonal',None,-.25,'Pique polido','ash',3),
 'damascus_steel':(59,17.5,4.75,'saber','etched','swept',7.75,2,'feather','crescent','folded',None,.5,'Onda de aço dobrado','dark',4),
 'vaporite':(70,22.5,5.75,'duality','twin','duality',10.25,2.5,'prism','fork','duality','duality',.5,'Pique de duas estações','frost',5),
 'eclipsite':(71,22.5,5.25,'recurve','offset','eclipse',10.5,3,'moon','sun','duality','crescent',-.75,'Pique do eclipse','ebony',5),
 'tempestite':(72,23.5,4.75,'bolt','twin','lightning',10.25,3.25,'bolt','bolt','lightning','circuit',-.5,'Pique da tormenta','abyss',5),
 'jade':(55,16,4.75,'willow','eye','leaf',7.5,2,'leaf','seed','vine','roots',-.25,'Folha de jade','forest',3),
 'ruby':(58,18,5.5,'ruby','slot','crown',8.25,2.25,'jewel','crown','diamond',None,.25,'Coração coroado','redwood',4),
 'sapphire':(60,18.5,4.75,'fin','twin','tide',8.75,2.5,'fin','anchor','wave','fins',.25,'Barbatana real','abyss',4),
 'topaz':(57,17,4.5,'hawk','eye','wing',8,2,'jewel','sun','diamond',None,-.5,'Garra de âmbar','redwood',3),
 'emerald':(59,18,5.25,'terrace','slot','roots',9,2.75,'leaf','steps','vine','roots',.25,'Terraços da floresta','forest',4),
 'amethyst':(58,17.5,5.75,'geode','glyph','crystal',8.75,2.75,'prism','crown','diamond','prisms',-.5,'Geodo violeta','violet',4),
 'quartz':(55,16.5,4.5,'shard','fuller','crystal',7.5,2,'prism','fork','rail',None,.5,'Pique leitoso','ivory',3),
 'ethereal_crystal':(74,24,4,'seraph','twin','wing',11,2.75,'feather','wing','stars','feathers',.25,'Pique do serafim','ivory',5),
 'blood_crystal':(71,23,6.75,'dragon','glyph','talon',11.5,3.25,'fang','fang','embers','claws',-.75,'Presa dracônica','charred',5),
 'void_crystal':(74,23.5,4.75,'hook','offset','eclipse',10.75,3,'moon','crescent','broken','fractures',-.75,'Pique espectral','ebony',4),
 'solar_crystal':(69,22,6.25,'radiant','eye','sun',10.25,2.5,'sun','sun','sun','rays',.25,'Pique imperial','redwood',5),
 'glacial_crystal':(73,23,5.5,'ice','bridges','ice',11,3.5,'prism','fork','frost','prisms',.25,'Presa glacial','frost',5),
 'spirit_crystal':(72,22.5,5,'ritual','glyph','torii',10,2,'talisman','cage','spirit','roots',0,'Pique do santuário','forest',4),
}

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def hilt_profile(mid):
    d=DESIGNS[mid]
    return (d[13],d[5],d[6],d[7],d[8],d[9],d[10],d[11])

def grip_center(mat):
    return DESIGNS[mat['id']][0]*.36/(.8+.2*mat['length'])

def meshify(w):
    """Convert small cuboids to square extrusions before coordinate rebasing.

    A pike's fittings span more than the native 48-unit cuboid range. Custom
    meshes keep that physical length, with ordinary orthogonal geometry.
    """
    from weapon_mesh import Polygon
    from weapon_fantasy_v5 import voxel
    originals=w.boxes;w.boxes=[]
    for b in originals:
        assert 'rotation' not in b,b['name']
        x,y,z=b['from'];X,Y,Z=b['to']
        voxel(w,b['name'],Polygon([(x,y),(X,y),(X,Y),(x,Y)]),b['role'],Z-z,z=(z+Z)/2,grid=.25)
        part=w.meshes[-1];part['from_cuboid']=True
        if b['name'] in ('p15_grip','p15_second_grip'):
            # Preserve the authored wrap width instead of snapping it flush
            # with the wooden shaft. This also avoids coplanar side faces.
            factor=(X-x)/(part['to'][0]-part['from'][0])
            part['author_transform']=[factor,1,8-8*factor,0]
            for face in part['surfaces']:
                for vertex in face['vertices']:vertex[0]=8+(vertex[0]-8)*factor
            for key in ('from','to'):part[key][0]=8+(part[key][0]-8)*factor

def butt(w,kind):
    from weapon_fantasy_v5 import voxel
    silhouettes={
     'square':[(-.8,.3),(-.8,-1.3),(0,-2.2),(.8,-1.3),(.8,.3)],
     'block':[(-1,.3),(-1,-1.7),(0,-2.4),(1,-1.7),(1,.3)],
     'fork':[(-.65,.3),(-1.35,-1),(-.85,-2.6),(0,-1.5),(.85,-2.6),(1.35,-1),(.65,.3)],
     'crescent':[(-.6,.3),(-1.5,-.5),(-1.1,-1.6),(.4,-2.1),(1.5,-.6),(.6,-.9),(-.4,-1),(-.6,-.1),(.6,.3)],
     'cage':[(-.7,.3),(-1.2,-.6),(-.9,-2),(0,-2.7),(.9,-2),(1.2,-.6),(.7,.3)],
     'wing':[(-.6,.3),(-1.5,-.4),(-.8,-1.5),(0,-2.8),(.8,-1.5),(1.5,-.4),(.6,.3)],
     'crown':[(-.6,.3),(-1.4,-.6),(-1,-1.7),(-.4,-1.2),(0,-2.7),(.4,-1.2),(1,-1.7),(1.4,-.6),(.6,.3)],
     'fang':[(-.6,.3),(-1.2,-.5),(-.8,-1.7),(0,-3),(.9,-1.5),(1.2,-.5),(.6,.3)],
     'star':[(-.6,.3),(-1.5,-.7),(-.6,-1.2),(0,-2.7),(.6,-1.2),(1.5,-.7),(.6,.3)],
     'steps':[(-.6,.3),(-1.2,-.3),(-1.2,-1),(-.7,-1),(-.7,-1.7),(0,-2.7),(.7,-1.7),(.7,-1),(1.2,-1),(1.2,-.3),(.6,.3)],
     'seed':[(-.6,.3),(-1,-.6),(-.7,-1.8),(0,-2.6),(.7,-1.8),(1,-.6),(.6,.3)],
     'anchor':[(-.6,.3),(-.6,-.7),(-1.4,-.4),(-1.2,-1.6),(0,-2.4),(1.2,-1.6),(1.4,-.4),(.6,-.7),(.6,.3)],
     'sun':[(-.6,.3),(-1.3,-.4),(-.8,-1),(-1.1,-1.8),(-.4,-1.6),(0,-2.7),(.4,-1.6),(1.1,-1.8),(.8,-1),(1.3,-.4),(.6,.3)],
     'bolt':[(-.6,.3),(-1,-.9),(-.2,-.9),(-.6,-2.6),(1,-1),(.3,-1),(.6,.3)],
     'shield':[(-.9,.3),(-1,-1.1),(0,-2.6),(1,-1.1),(.9,.3)],
    }
    voxel(w,'p15_butt_'+kind,[(8+x,y) for x,y in silhouettes[kind]],'engraved',1.25,grid=.5)
    p=w.meshes[-1];x,y=min(p['voxel_cells'],key=lambda a:abs((a[0]+.5)*.5-8)+abs((a[1]+.5)*.5+.75))
    for z in (7.31,8.69):w.c('p15_butt_seal',(x+.5)*.5,(y+.5)*.5-.2,.4,.4,'gem' if w.m['gem'] else 'trim',z=z,d=.18)

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from dagger_v13 import region_for,build_guard,root_ornament
    from stiletto_v14 import relief
    m=w.m;d=DESIGNS[m['id']];shaft,head,width,shape,pattern=d[:5];sy=.8+.2*m['length'];h=shaft/sy;g=grip_center(m)
    w.hilt=g;w.katana_grip=[8,g,8]
    voxel(w,'p15_haft',Polygon([(7.5,-.75),(8.5,-.75),(8.5,h),(7.5,h)]),'wood',.8,grid=.5)
    w.c('p15_grip',8,g-4.75,1.2,9.5,'binding',d=1.0)
    w.c('p15_second_grip',8,g+7.5,1.2,5,'binding',d=1.0)
    for y in (g-5.4,g+4.8,g+7,g+12.6):w.c('p15_grip_ferrule',8,y,1.6,.5,'trim',d=1.25)
    idx=list(DESIGNS).index(m['id'])
    for i in range(d[15]):
        y=3+(h-13)*(i+1)/(d[15]+1)+(idx%3-1)*.3
        if abs(y-g)<6 or g+6.5<y<g+13.5:continue
        w.c('p15_haft_collar',8,y,1.65,.6,'metal' if i%2==0 else 'trim',d=1.3)
        if magical(m) and i%2==0:w.c('p15_haft_sigil',8,y+.1,.5,.4,'rune',z=7.27,d=.2)
    w.c('p15_butt_ferrule',8,-.4,1.8,1.5,'metal',d=1.4)
    butt(w,d[9])
    profile=hilt_profile(m['id']);build_guard(w,h,width,profile)
    # Long langets reinforce the socket without entering either grip zone.
    for side in (-1,1):
        for z in (7.46,8.54):
            w.c('p15_socket_langet',8+side*.5,h-6.5-(idx%3)*.5,.5,7+(idx%3)*.5,'metal',z=z,d=.2)
        for yy in (h-5,h-2.5):w.c('p15_socket_rivet',8+side*.5,yy,.5,.5,'trim',z=7.31,d=.16)
    head_design=list(d);head_design[0]=head;head_design[1]=h
    outer,start,top,tipx,length=region_for(m,head_design);assert outer.is_valid,m['id']
    region=outer;cuts=[]
    def carve(hole):
        nonlocal region
        if region.contains(hole.buffer(.6,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    if pattern=='glyph':
        for i in range(2):
            yy=round((start+length*(.25+i*.18))*2)/2
            carve(unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in ((0,0),(0,1),(1,1))]))
    elif pattern in ('slot','bridges','offset','twin'):
        count=1 if pattern=='slot' else 3 if pattern=='bridges' else 2
        for i in range(count):
            y=round((start+length*(.27+i*.14))*2)/2
            x=8+(.5 if i%2 else -.5) if pattern in ('offset','twin') else 8
            wide=min(1.25,width*.20)
            carve(box(x-wide/2,y,x+wide/2,y+length*(.25 if count==1 else .07)))
    elif pattern in ('star','eye'):
        yy=round((start+length*.35)*2)/2
        cs=[(0,-1),(-1,0),(0,0),(1,0),(0,1)] if pattern=='star' else [(0,0),(0,1),(0,2)]
        carve(unary_union([box(7.75+x*.5,yy+y*.5,8.25+x*.5,yy+(y+1)*.5) for x,y in cs]))
    depth=.75 if width<5 else .9
    voxel(w,'p15_blade',region,'crystal_blade' if m['gem'] else 'blade',depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    outercells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)/2,(y+.5)/2))}
    edge={p for p in cells if any((p[0]+dx,p[1]+dy) not in outercells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))}
    spec=dict(start=start,length=length,width=width,shape=shape,pattern=pattern,tip_end=top,tip_center=tipx)
    if m['gem']:
        for name,cs,role in [('p15_blade_core',cells-edge,'crystal_blade'),('p15_cutting_edge',edge,'glass')]:
            extrude(w,name,cs,role,depth);w.meshes[-1].update(pike_spec=spec,translucent=role=='glass',light_emission=8 if magical(m) else 0)
        w.meshes[-2]['cutouts']=len(cuts)
    else:whole.update(pike_spec=spec,light_emission=8 if magical(m) else 0,cutouts=len(cuts));w.meshes.append(whole)
    relief(w,cells-edge if m['gem'] else cells,start,length,depth,'ridge' if idx%3 else 'paired')
    root_ornament(w,start,width,depth,profile)
    for p in w.boxes+w.meshes:
        if p['name'].startswith('d13_'):p['name']='p15_'+p['name'][4:]
        elif p['name'].startswith('s14_'):p['name']='p15_'+p['name'][4:]
    meshify(w)
    w.pike_cells=cells;w.v2_role='v15_pike_'+shape+'_'+d[5]+'_'+d[14]+'_'+pattern

def fit(w,display):
    """Vanilla hand location, with a forward presentation for the long pole."""
    import numpy as np
    sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length'];x,y,z=w.katana_grip
    grip=np.array([(x-8)*sx+w.shift[0],y*sy+w.shift[1]-8,z-8+w.shift[2]])
    def ry(a):
        a=math.radians(a);return np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]])
    def rz(a):
        a=math.radians(a);return np.array([[math.cos(a),-math.sin(a),0],[math.sin(a),math.cos(a),0],[0,0,1]])
    for view,vanangle,angle,t,scale in [('thirdperson',55,10,[0,4,.5],.85),('firstperson',25,62,[1.13,3.2,1.13],.68)]:
        vanilla=ry(-90)@rz(vanangle);rotation=ry(-90)@rz(angle)
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            native=np.array(t,dtype=float);native[0]*=sign
            anchor=native+scale*(vanilla@np.array([-4.5,-4.5,0]));result=anchor-scale*(rotation@grip);result[0]*=sign
            display[view+'_'+hand]={'rotation':[0,-90*sign,angle*sign],'translation':[round(float(q),5) for q in result],'scale':[scale]*3}

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base_paint
    from generate_weapons import mix,bright
    from PIL import Image
    d=DESIGNS[mat['id']];local=dict(part)
    if 'pike_spec' in part:local['greatsword_spec']=part['pike_spec']
    if ident=='p15_haft':
        tones={'ash':(111,87,59),'dark':(64,47,35),'redwood':(112,58,37),'ebony':(33,29,43),'ivory':(164,158,126),'charred':(40,30,28),'forest':(44,65,43),'frost':(100,132,143),'astral':(36,39,68),'abyss':(31,49,63),'violet':(57,39,65)}
        base=tones[d[14]];im=Image.new('RGBA',(w,h));idx=list(DESIGNS).index(mat['id'])
        for y in range(h):
            for x in range(w):
                tone=1.08 if (y//(5+idx%3)+x)%5==0 else .90 if y%13==idx%6 else 1
                tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
                im.putpixel((x,y),(*bright(base,tone),255))
        return im
    name='g9_grip' if ident=='p15_second_grip' else 'g9_'+ident[4:] if ident.startswith('p15_') else ident
    return base_paint(w,h,role,mat,face,frame,name,local,hilt_profile(mat['id']))

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base_pbr
    local=dict(part)
    if 'pike_spec' in part:local['greatsword_spec']=part['pike_spec']
    return base_pbr(albedo,normal,specular,mat,frame,local)
