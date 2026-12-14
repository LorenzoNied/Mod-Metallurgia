"""V38 faceted shields: three sizes and a handle fitted in actual hand space."""
import copy
import json
import math
from pathlib import Path

# Outline, physical width/height, heraldic relief, peripheral architecture, title.
DESIGNS={
 'tin':('buckler',13,15,'anvil','rivets','Broquel do artesão'),
 'lead':('pavise',15.5,25,'portcullis','bastion','Muralha de chumbo'),
 'zinc':('heater',12.5,20,'fork','rails','Escudo galvanizado'),
 'silver':('tear',13,23,'moon','crescent','Custódia lunar'),
 'nickel':('octagon',14,19,'lattice','rails','Malha acetinada'),
 'cobalt':('kite',13.5,24,'hawk','wings','Asas do falcão'),
 'titanium':('spade',12,22,'lancet','fins','Égide da lanceta'),
 'platinum':('royal',14.5,24,'fleur','crown','Brasão imperial'),
 'brasanium':('dragon',16,24,'dragon','horns','Mandíbula da fornalha'),
 'umbralium':('crescent',14.5,23,'eclipse','crescent','Lua do subsolo'),
 'tungsten':('pavise',17,28,'hammer','bastion','Bastião de cerco'),
 'astralium':('star',16,25,'astrolabe','orbits','Carta das estrelas'),
 'chromium':('spade',13,23,'spear','fins','Espelho de lanceta'),
 'bismuth':('terrace',16,22,'terraces','steps','Cidadela iridescente'),
 'orichalcum':('shell',16,23,'trident','fins','Relíquia das marés'),
 'mithril':('leaf',13,26,'feather','wings','Folha dos elfos'),
 'adamantite':('dragon',17.5,26,'fang','horns','Garras do colosso'),
 'luminium':('leaf',14,23,'sprout','roots','Broto luminoso'),
 'ignite':('flame',16.5,25,'flame','flames','Fornalha de obsidiana'),
 'glacite':('prism',15,26,'snow','crystals','Coroa da geada'),
 'umbrite':('crescent',15,25,'eye','horns','Olhar do exílio'),
 'solarite':('sun',17,23,'sun','rays','Regalia da aurora'),
 'fulgurite':('bolt',14,24,'lightning','bolts','Vontade do trovão'),
 'abyssite':('shell',17,26,'kraken','fins','Sentinela abissal'),
 'resolvite':('pavise',16,25.5,'tower','bastion','Bastião da vontade'),
 'couragite':('royal',15.5,24.5,'lion','wings','Coração do leão'),
 'furorite':('dragon',18,25,'claw','horns','Fúria carmesim'),
 'esperite':('leaf',15,25,'tree','roots','Raízes da esperança'),
 'gold':('sun',14,19,'crown','crown','Disco do soberano'),
 'copper':('buckler',14,17,'leaf','roots','Folha de cobre'),
 'iron':('heater',13,22,'cross','rivets','Cavaleiro da forja'),
 'bronze':('octagon',15,19.5,'spiral','fins','Broquel das eras'),
 'brass':('lantern',14,21,'lantern','rails','Lanterna do guardião'),
 'electrum':('sun',15,22,'duality','orbits','Sol e lua de electrum'),
 'steel':('kite',14,24,'chevron','crown','Juramento do cavaleiro'),
 'nickel_steel':('pavise',15,26,'bridge','bastion','Portão de aço'),
 'tungsten_carbide':('terrace',18,29,'monolith','steps','Fortaleza monolítica'),
 'aurorite':('star',17,26,'comet','wings','Aurora boreal'),
 'stainless_steel':('heater',12.8,23,'sword','fins','Lâmina imaculada'),
 'damascus_steel':('lamellar',14.5,23.5,'torii','steps','Guardião de aço dobrado'),
 'vaporite':('prism',16,25.5,'twins','crystals','Fogo e geada'),
 'eclipsite':('crescent',16,26,'eclipse','rays','Coroa do eclipse'),
 'tempestite':('bolt',16,26,'vortex','bolts','Olho da tempestade'),
 'jade':('lantern',15,22,'bi','roots','Santuário de jade'),
 'ruby':('heart',15,22.5,'heart','crown','Coração rubro'),
 'sapphire':('tear',14.5,24,'droplet','fins','Safira das marés'),
 'topaz':('kite',14,22.5,'hawk','rays','Falcão de âmbar'),
 'emerald':('terrace',15,24,'vine','roots','Jardim esculpido'),
 'amethyst':('geode',16,23,'geode','crystals','Catedral de ametista'),
 'quartz':('prism',13.5,23,'prism','crystals','Quartzo lapidado'),
 'ethereal_crystal':('royal',17,26,'seraph','wings','Relicário do serafim'),
 'blood_crystal':('dragon',18,27,'dragon','horns','Coração do dragão'),
 'void_crystal':('crescent',16.5,27,'void','orbits','Relíquia do vazio'),
 'solar_crystal':('sun',18,25,'sun','rays','Coroa do imperador'),
 'glacial_crystal':('prism',16,28,'snow','crystals','Fortaleza glacial'),
 'spirit_crystal':('lamellar',16,26,'mask','torii','Guardião dos espíritos'),
}

# Keep the authored heraldry proportions while resizing the art around the
# handle. The handle and its two supports retain the same physical dimensions.
BASE_DESIGNS=DESIGNS.copy()
SMALL={
 'tin':(10,10.5),'zinc':(10,13),'nickel':(11.5,12),
 'titanium':(9.5,14),'chromium':(10,13.5),'copper':(11,11),
 'bronze':(12.5,12.5),'brass':(11.5,12.5),'stainless_steel':(10,14),
 'jade':(12,12),'topaz':(11.5,13),'amethyst':(12.5,14),
 'quartz':(10.5,13.5),'fulgurite':(11,14),
}
LARGE={'lead','tungsten','brasanium','adamantite','ignite','abyssite',
 'resolvite','furorite','nickel_steel','tungsten_carbide','ethereal_crystal',
 'blood_crystal','solar_crystal','glacial_crystal','spirit_crystal','glacite'}
for mid in ('nickel','brass','jade','topaz'):
    d=list(BASE_DESIGNS[mid]);d[0]='buckler';BASE_DESIGNS[mid]=tuple(d)
SIZE_CLASS={}
for mid,d in BASE_DESIGNS.items():
    W,H=SMALL[mid] if mid in SMALL else (d[1]*1.12,d[2]*1.18) if mid in LARGE else (max(12.1,min(15.3,d[1]*.94)),max(18,min(23,d[2]*.86)))
    DESIGNS[mid]=(d[0],round(W,2),round(H,2),*d[3:])
    SIZE_CLASS[mid]='small_parry' if mid in SMALL else 'large' if mid in LARGE else 'medium'

# The special vanilla renderer draws around zero, whereas an ordinary mesh
# draws around (8,8,8). ItemTransform subtracts (8,8,8) in BOTH paths.
# Copying the vanilla display values without this compensation displaced V37.
GRIP=[8,8,6]
_NATIVE=json.loads((Path(__file__).resolve().parent/'shield_v37_native.json').read_text(encoding='utf8'))


def fit(w,display,blocking=False):
    import numpy as np
    from bow_v29 import rotation
    source=_NATIVE['blocking' if blocking else 'idle']['display']
    for key in ('thirdperson_righthand','thirdperson_lefthand','firstperson_righthand','firstperson_lefthand'):
        d=copy.deepcopy(source[key]);left=key.endswith('lefthand');sign=-1 if left else 1
        angles=list(d['rotation']);t=np.array(d['translation'],dtype=float)
        if left:angles[1]*=-1;angles[2]*=-1;t[0]*=-1
        matrix=rotation(angles)@np.diag(d['scale'])
        if key.startswith('thirdperson'):
            # Reconstruct the adult ItemInHandLayer, then put the actual thin
            # grip in the four-pixel palm instead of the vanilla solid handle.
            basis=rotation([-90,180,0]);palm=np.array([-sign,8,0])
            t=np.linalg.inv(basis)@palm-np.array([sign,2,-10])-matrix@(np.array(GRIP)-8)
        else:
            # Native item position includes T(-8) before the special flip.
            # Our vertices already include the flip AND the +8 mesh origin.
            t-=matrix@np.array([8,8,8])
        if left:t[0]*=-1
        d['translation']=[round(float(v),6) for v in t]
        display[key]=d
    # Inventory, stands and dropped shields remain centered on their own size.
    display['gui']['rotation']=[12,155,-5]
    display['fixed']['rotation']=[0,180,0]
    display['ground']['rotation']=[0,0,0]


def outline(shape,W,H):
    from weapon_mesh import Polygon
    outlines={
      'heater':[(-1,1),(1,1),(1,.25),(.75,-.45),(0,-1),(-.75,-.45),(-1,.25)],
      'kite':[(0,1),(.78,.85),(1,.45),(.77,-.25),(0,-1),(-.77,-.25),(-1,.45),(-.78,.85)],
      'pavise':[(-.85,1),(-.22,1),(-.18,.88),(.18,.88),(.22,1),(.85,1),(1,.75),(1,-.78),(.7,-1),(-.7,-1),(-1,-.78),(-1,.75)],
      'tear':[(0,1),(.72,.83),(1,.35),(.88,-.25),(0,-1),(-.88,-.25),(-1,.35),(-.72,.83)],
      'spade':[(0,1),(.9,.65),(1,.10),(.58,-.60),(0,-1),(-.58,-.60),(-1,.10),(-.9,.65)],
      'royal':[(-.92,.82),(-.45,.82),(0,1),(.45,.82),(.92,.82),(1,.30),(.76,-.45),(0,-1),(-.76,-.45),(-1,.3)],
      'dragon':[(0,.78),(.4,1),(.7,.6),(1,.78),(.93,.05),(.63,-.55),(0,-1),(-.63,-.55),(-.93,.05),(-1,.78),(-.7,.6),(-.4,1)],
      'crescent':[(0,1),(.75,.85),(1,.45),(.88,-.3),(.48,-.7),(0,-1),(-.48,-.7),(-.88,-.3),(-1,.45),(-.75,.85)],
      'terrace':[(-.8,1),(.8,1),(.8,.78),(1,.78),(1,-.45),(.75,-.45),(.75,-.72),(.43,-.72),(.43,-1),(-.43,-1),(-.43,-.72),(-.75,-.72),(-.75,-.45),(-1,-.45),(-1,.78),(-.8,.78)],
      'shell':[(0,1),(.4,.87),(.7,.93),(1,.45),(.8,-.3),(.42,-.72),(0,-1),(-.42,-.72),(-.8,-.3),(-1,.45),(-.7,.93),(-.4,.87)],
      'leaf':[(0,1),(.6,.7),(.95,.25),(1,-.05),(.58,-.6),(0,-1),(-.58,-.6),(-1,-.05),(-.95,.25),(-.6,.7)],
      'flame':[(0,1),(.3,.64),(.65,.95),(.65,.5),(1,.55),(.87,-.18),(.54,-.65),(0,-1),(-.54,-.65),(-.87,-.18),(-1,.55),(-.65,.5),(-.65,.95),(-.3,.64)],
      'prism':[(0,1),(.7,.77),(1,.28),(.76,-.6),(0,-1),(-.76,-.6),(-1,.28),(-.7,.77)],
      'bolt':[(0,1),(.6,.7),(.5,.35),(1,.4),(.7,-.05),(.8,-.35),(0,-1),(-.8,-.35),(-.7,-.05),(-1,.4),(-.5,.35),(-.6,.7)],
      'lantern':[(-.65,1),(.65,1),(1,.55),(1,-.5),(.55,-1),(-.55,-1),(-1,-.5),(-1,.55)],
      'lamellar':[(-1,.83),(-.7,1),(.7,1),(1,.83),(1,-.15),(.9,-.15),(.9,-.65),(.6,-1),(-.6,-1),(-.9,-.65),(-.9,-.15),(-1,-.15)],
      'heart':[(0,.72),(.45,1),(.85,.78),(1,.3),(.74,-.28),(0,-1),(-.74,-.28),(-1,.3),(-.85,.78),(-.45,1)],
      'geode':[(0,1),(.6,.84),(1,.35),(.8,-.45),(.3,-.92),(-.3,-.92),(-.8,-.45),(-1,.35),(-.6,.84)],
    }
    if shape in ('buckler','octagon','sun','star'):
        count=20 if shape=='buckler' else 12 if shape in ('octagon','sun') else 12
        pts=[]
        for i in range(count):
            a=math.pi/2+2*math.pi*i/count
            r=1 if shape!='star' or i%2==0 else .83
            pts.append((math.cos(a)*r,math.sin(a)*r))
    else:pts=outlines[shape]
    poly=Polygon([(8+x*W/2,8+y*H/2) for x,y in pts])
    # Short flat facets soften the corners without smoothed normals, round
    # tubes or filtering the Minecraft pixel texture.
    radius=.65 if shape in ('pavise','terrace','lamellar','lantern') else .45
    return poly.buffer(-radius,quad_segs=2).buffer(radius,quad_segs=2)


def faceted_plate(w,name,region,role,depth,z):
    """Closed direct extrusion: continuous diagonal edge, physical pixel UVs."""
    from weapon_mesh import polygons,mesh_triangles,set_precision
    from shapely.geometry.polygon import orient
    region=set_precision(region,.01,mode='valid_output')
    for index,piece in enumerate(polygons(region)):
        piece=orient(piece,sign=1);surfaces=[]
        for tri in mesh_triangles(piece):
            xy=list(orient(tri,sign=1).exterior.coords)[:3]
            for sign in (-1,1):
                vertices=[[x,y,z+sign*depth/2] for x,y in xy]
                if sign<0:vertices.reverse()
                surfaces.append(dict(side='north' if sign<0 else 'south',vertices=vertices))
        loops=[list(ring.coords) for ring in (piece.exterior,*piece.interiors)]
        for loop in loops:
            for (x,y),(X,Y) in zip(loop,loop[1:]):
                surfaces.append(dict(side='edge',vertices=[[x,y,z-depth/2],[X,Y,z-depth/2],[X,Y,z+depth/2],[x,y,z+depth/2]]))
        x,y,X,Y=piece.bounds
        w.meshes.append(dict(name=name+('_'+str(index) if index else ''),role=role,moving=False,cutouts=0,
            surfaces=surfaces,shield_boundary=loops,faceted_shield_plate=True,
            **{'from':[x,y,z-depth/2],'to':[X,Y,z+depth/2]}))


def build(w):
    from weapon_mesh import Polygon,Point,LineString
    from weapon_fantasy_v5 import voxel,line
    from pike_v15 import meshify
    from greatsword_v9 import magical
    from shapely.geometry import box
    m=w.m;mid=m['id'];shape,W,H,motif,edge,title=BASE_DESIGNS[mid];idx=list(DESIGNS).index(mid)
    magic=magical(m);w.shield_grip=GRIP[:];w.katana_grip=[8,8/(.8+.2*m['length']),6]
    w.hilt=8/(.8+.2*m['length'])
    poly=outline(shape,W,H);inner=poly.buffer(-.95,join_style=2)
    def plate(name,region,role='metal',d=.45,z=10.6):
        before=len(w.meshes)
        if name in ('body','rim','recessed_face','inner_keyline'):
            faceted_plate(w,'e37_'+name,region,role,d,z)
        else:voxel(w,'e37_'+name,region,role,d,z=z,grid=.5)
        if len(w.meshes)>before:
            p=w.meshes[-1];p['shield_spec']=dict(shape=shape,motif=motif,index=idx)
            return p
    def path(name,points,thick=.55,role='trim',d=.35,z=10.8):
        return plate(name,LineString(points).buffer(thick/2,cap_style=3,join_style=2),role,d,z)
    def polygon(name,xy,role='trim',d=.5,z=10.8):
        return plate(name,Polygon([(8+x,8+y) for x,y in xy]),role,d,z)
    def disk(name,x,y,r,role='trim',d=.5,z=10.8,n=8):
        return plate(name,Polygon([(x+r*math.cos(i*2*math.pi/n),y+r*math.sin(i*2*math.pi/n)) for i in range(n)]),role,d,z)
    def star(name,x,y,r,role='rune',d=.4,z=10.9,n=4):
        return plate(name,Polygon([(x+math.cos(math.pi/2+i*math.pi/n)*r*(1 if i%2==0 else .36),y+math.sin(math.pi/2+i*math.pi/n)*r*(1 if i%2==0 else .36)) for i in range(n*2)]),role,d,z)
    def relpath(name,xy,**kw):return path(name,[(8+x,8+y) for x,y in xy],**kw)
    crest='rune' if magic else 'gem' if m['gem'] else 'trim'
    # The plate remains solid behind its heraldry. Decorative openings are in
    # the projecting ornaments; crystal windows have a solid opaque armature.
    body=plate('body',poly,'wood' if mid in ('tin','copper','iron','bronze','jade','esperite') else 'metal',1.2,9.5)
    plate('rim',poly.difference(inner),'trim',1.9,9.5)
    panel=inner.buffer(-.45,join_style=2)
    plate('recessed_face',panel,'crystal_blade' if m['gem'] else 'metal',.32,10.22)
    plate('inner_keyline',inner.difference(inner.buffer(-.35,join_style=2)),'engraved',.25,10.48)
    # Plate segmentation is material specific and not just a color replacement.
    if shape in ('pavise','lamellar','terrace'):
        for j in (-2,-1,1,2):
            y=8+j*H*.14
            plate('articulated_slat_'+str(j),panel.intersection(box(-20,y-.18,40,y+.18)),'trim',.42,10.52)
    elif mid in ('electrum','vaporite','eclipsite'):
        plate('split_panel',panel.intersection(box(8,-40,40,50)),'engraved',.4,10.45)
    elif shape in ('kite','leaf','spade','prism'):
        plate('axial_ridge',panel.intersection(Polygon([(7.5,-20),(8.5,-20),(8.9,36),(7.1,36)])),'engraved',.38,10.48)
    # Rivets lie on the inset perimeter, attached to its raised rim.
    rail=poly.buffer(-.6,join_style=2).exterior
    for i in range(8+(idx%3)*2):
        p=rail.interpolate(i/(8+(idx%3)*2),normalized=True)
        disk('rim_rivet_'+str(i),p.x,p.y,.36,'metal',.25,10.62,n=4)
    # Readable heraldry in physical raised pixels, each occupying most of the face.
    if motif in ('cross','sword','spear','lancet','fork'):
        polygon('blade_emblem',[(0,-4),(.65,-1),(.65,2),(0,4.5),(-.65,2),(-.65,-1)],crest)
        relpath('crossbar',[(-2.6,1.1),(2.6,1.1)],thick=.8)
        if motif=='cross':relpath('cross_foot',[(-1.7,-3),(1.7,-3)],thick=.65)
        if motif in ('fork','lancet'):
            for s in (-1,1):relpath('fork_'+str(s),[(0,-2),(s*2.4,0),(s*2.4,3.7)],role=crest)
    elif motif in ('moon','eclipse','duality','void','bi','astrolabe'):
        circle=Point(8,8.5).buffer(3.8,resolution=4)
        hole=Point(8.9 if motif=='moon' else 8,9 if motif=='moon' else 8.5).buffer(3.0 if motif=='moon' else 2.65,resolution=4)
        plate('orbital_relief',circle.difference(hole),'trim',.6,10.8)
        if motif=='astrolabe':
            relpath('orbit_axis',[(-4,-2),(4,3)],role=crest)
            star('navigation_star',8,8.5,2.7,crest)
        elif motif=='bi':polygon('bi_bridge',[(-.5,-4),(.5,-4),(.5,4),(-.5,4)],'metal')
        else:star('orbit_core',8.3,8.5,1.6,crest,n=4)
        if motif in ('eclipse','duality'):
            for i in range(6):
                a=i*math.pi/3;relpath('eclipse_ray_'+str(i),[(4*math.cos(a),.5+4*math.sin(a)),(5*math.cos(a),.5+5*math.sin(a))],role=crest,thick=.4)
    elif motif in ('hawk','feather','seraph','fleur'):
        for s in (-1,1):
            for j in range(3):
                x=s*(1+j*.85);y=2-j*.9
                polygon('heraldic_feather',[(s*.35,-2),(x,y),(s*(3.9-j*.45),y+1.6),(s*(2.5-j*.4),y+.2)],'ivory' if motif=='seraph' else 'trim',.5)
        polygon('wing_heart',[(0,-3),(1,0),(0,3),(-1,0)],crest,.55,11.12)
        if motif=='fleur':
            relpath('fleur_stem',[(0,-4),(0,3.5)],thick=.75)
            for s in (-1,1):relpath('fleur_curl',[(0,-1),(s*2.8,0),(s*3,2),(s*1.5,2.5)],role=crest)
    elif motif in ('dragon','fang','claw','lion','mask','eye'):
        polygon('beast_head',[(-2.8,2.8),(-1.6,3.4),(0,2.6),(1.6,3.4),(2.8,2.8),(2.5,-.5),(1,-3),(0,-3.7),(-1,-3),(-2.5,-.5)],'metal',.8,10.85)
        for s in (-1,1):
            polygon('beast_horn',[(s*1.3,2),(s*3.5,4.8),(s*3.1,1.2),(s*2,.3)],'ivory' if motif in ('lion','mask') else 'trim',.65,10.92)
            relpath('beast_eye',[(s*.65,.8),(s*1.8,1.25)],role=crest,thick=.6,z=11.38)
            polygon('beast_fang',[(s*.6,-1),(s*1.6,-.5),(s*.6,-3.3)],crest,.4,11.4)
        if motif=='lion':
            for s in (-1,1):
                for j in range(3):relpath('mane',[(s*2,2-j),(s*3.8,1-j*1.5),(s*2.5,-2-j*.5)],thick=.55)
        if motif=='eye':
            polygon('eye_lid',[(-3,0),(0,1.6),(3,0),(0,-1.6)],'trim',.4,11.55)
            polygon('eye_pupil',[(0,-1.2),(.5,0),(0,1.2),(-.5,0)],crest,.3,11.9)
    elif motif in ('leaf','sprout','tree','vine'):
        relpath('living_trunk',[(0,-4),(0,3.5)],thick=.75,role='wood')
        for s in (-1,1):
            for j in range(3):
                y=-2+j*1.6
                polygon('carved_leaf',[(0,y),(s*2.7,y+.3),(s*3.6,y+2),(s*.9,y+1.3)],'trim',.45,10.8)
                relpath('leaf_vein',[(0,y+.1),(s*2.4,y+1)],role=crest,thick=.35,z=11.1)
    elif motif in ('trident','kraken','droplet','spiral','vortex'):
        if motif=='droplet':polygon('water_drop',[(0,4),(-2.4,.4),(-2.1,-2),(0,-3),(2.1,-2),(2.4,.4)],'glass',.75,10.9)
        elif motif in ('spiral','vortex'):
            relpath('spiral',[(0,0),(1.5,0),(1.8,1.6),(.1,3.2),(-2.3,2),(-3,-.5),(-1.5,-3),(1.5,-3.5),(3.5,-1.5)],role=crest,thick=.75)
        else:
            relpath('sea_spear',[(0,-4),(0,4)],role=crest,thick=.75)
            for s in (-1,1):relpath('sea_tine',[(0,-1),(s*2.4,.6),(s*2.4,3.8),(s*1.4,2.8)],thick=.8)
        for s in (-1,1):relpath('tide_curl',[(s*.6,-3),(s*3.4,-2),(s*4,0)],role='trim',thick=.45)
    elif motif in ('sun','crown','comet'):
        if motif=='crown':
            polygon('royal_crown',[(-3,2),(-2,-1),(2,-1),(3,2),(1.3,.5),(0,3.8),(-1.3,.5)],'trim',.7)
            disk('crown_jewel',8,8,1.1,crest,.4,11.3,n=4)
        elif motif=='comet':
            star('comet_head',8,9.5,2.8,crest,n=4)
            for s in (-1,0,1):relpath('comet_tail',[(s*.7,0),(s*1.5,-4)],thick=.65)
        else:
            disk('sun_ring',8,8.5,2.6,'trim',.7)
            for i in range(8):
                a=i*math.pi/4;relpath('sun_ray',[(3*math.cos(a),.5+3*math.sin(a)),(4.6*math.cos(a),.5+4.6*math.sin(a))],thick=.6,role=crest)
            star('sun_core',8,8.5,1.7,crest,n=4,z=11.3)
    elif motif in ('flame','lightning','twins'):
        polygon('element_core',[(-.8,-3.5),(-2.7,-.7),(-1.7,2),(-.6,.6),(0,4),(2.6,1.2),(1.5,-2),(.4,-3.7)],crest,.6,10.9)
        if motif in ('lightning','twins'):
            polygon('bolt_inset',[(-.3,3),(-1.6,.2),(.2,.2),(-.4,-3),(2,1),(.4,1)],'trim',.4,11.3)
        for s in (-1,1):relpath('element_branch',[(s*1.2,-2),(s*3.6,0),(s*2.5,3)],role='trim',thick=.5)
    elif motif in ('prism','snow','geode','heart'):
        if motif=='heart':
            polygon('faceted_heart',[(0,-3.5),(-3,.1),(-2.5,2.8),(-1,3.4),(0,2.3),(1,3.4),(2.5,2.8),(3,.1)],'glass',1.0,10.9)
            relpath('heart_facet',[(-2.5,2.5),(0,-2.5),(2.5,2.5)],thick=.4,role=crest,z=11.5)
        elif motif=='snow':
            for i in range(6):
                a=i*math.pi/3;x,y=4*math.cos(a),4*math.sin(a)
                relpath('snow_branch',[(0,0),(x,y)],role=crest,thick=.6)
                for s in (-1,1):relpath('snow_barb',[(x*.6,y*.6),(x*.65+s*y*.25,y*.65-s*x*.25)],thick=.4)
            disk('ice_core',8,8,1.2,'glass',.7,11.1,n=6)
        else:
            polygon('central_prism',[(0,4.5),(-2.6,1.4),(-1.8,-3.2),(0,-4),(1.8,-3.2),(2.6,1.4)],'glass',.9,10.9)
            relpath('prism_facet',[(0,4),(0,-3.5)],role=crest,thick=.45,z=11.42)
            for s in (-1,1):relpath('prism_facet_side',[(0,-3.5),(s*2.1,1.2),(0,3.8)],thick=.45,z=11.42)
    else:
        # Forged heraldry: individually laid gates, anvils and stepped masonry.
        if motif in ('anvil','hammer'):
            polygon('anvil_emblem',[(-3,2.4),(3,2.4),(2.6,1),(1.3,.6),(1.3,-1.5),(2.5,-2.5),(-2.5,-2.5),(-1.3,-1.5),(-1.3,.6),(-3.5,1.3)],'trim',.6)
        elif motif in ('torii','lantern'):
            for s in (-1,1):relpath('gate_pillar',[(s*2,-3.5),(s*2,3)],thick=.75)
            relpath('gate_roof',[(-3.4,3.5),(0,3),(3.4,3.5)],role=crest,thick=.8)
            relpath('gate_lintel',[(-3,1.4),(3,1.4)],thick=.7)
            polygon('ritual_seal',[(-.7,.4),(.7,.4),(.7,-2),(-.7,-2)],crest,.5)
        elif motif=='chevron':
            for j in range(3):relpath('knightly_chevron',[(-3,2-j*1.8),(0,-j*1.8),(3,2-j*1.8)],thick=.85,role=crest if j==1 else 'trim')
        else:
            for j in range(3):
                y=-3+j*2
                relpath('masonry_course',[(-2.8,y),(2.8,y)],thick=.65)
                for s in (-1,1):relpath('gate_bars',[(s*(1+j*.3),-3.2),(s*(1+j*.3),3.2)],thick=.5,role=crest if j==1 else 'trim')
            if motif in ('tower','monolith','terraces'):
                for j in (-1,0,1):polygon('tower_crenel',[(j*1.8-.55,2.6),(j*1.8+.55,2.6),(j*1.8+.55,4),(j*1.8-.55,4)],'trim',.7)
    # Sculpted shoulders and tips. Rails start inside the plate, so projecting
    # leaves/crystals/horns have a physical socket instead of floating blocks.
    for s in (-1,1):
        x=8+s*W*.36;y=8+H*.27
        if edge in ('wings','roots','fins','horns','flames','crystals','bolts'):
            for j in range(3 if edge in ('wings','horns','crystals') else 2):
                rise=1.5+j*1.2;reach=(1.5+(idx%3)*.35)*(1-j*.13)
                pts=[(x,y-j*.9),(x+s*reach,y+rise),(x+s*(reach+.45),y+rise+1.1),(x+s*.35,y+.5-j*.4)]
                material='glass' if edge=='crystals' and m['gem'] else 'ivory' if edge=='wings' and mid=='ethereal_crystal' else 'metal'
                plate('shoulder_'+edge,Polygon(pts),material,.65,10.28)
                path('shoulder_vein',[(x,y-j*.9),(x+s*reach*.8,y+rise*.8)],.4,crest,.25,10.72)
        elif edge in ('crown','rays','steps','bastion','torii'):
            x=8+s*W*.27;y=8+H*.39
            path('upper_socket',[(x,y-1),(x,y+1.2)],.9,'metal',.8,10)
            if edge in ('crown','rays'):
                plate('crown_prong',Polygon([(x-.6,y),(x+.6,y),(x+s*.9,y+2.8)]),'trim',.75,10.1)
                disk('crown_collet',x,y+.3,.65,crest,.35,10.65,n=4)
            else:
                for j in range(2):
                    w.c('e37_upper_crenel',x+s*j*.8,y+j*.8,1.1,.85,'trim',z=10,d=.8)
        elif edge in ('orbits','crescent'):
            pts=[(x,y),(x+s*1.5,y+1),(x+s*2,y+3),(x+s*.7,y+3.8),(x,y+2)]
            path('crescent_crown',pts,.5,'trim',.5,10.1)
            star('crown_star',x+s*1.3,y+1.9,.75,crest,.35,10.55)
    # Lower seal, with a different stem and socket in every design.
    yy=8-H*.31
    path('lower_seal_stem',[(8,yy+1),(8,yy-1)],.55,'trim',.45,10.6)
    disk('lower_seal',8,yy,.8+(idx%3)*.15,crest,.45,10.92,n=4 if idx%2 else 8)
    if m['gem']:
        for s in (-1,1):
            x=8+s*W*.26;y=8-H*.12
            plate('crystal_window',Polygon([(x,y-2),(x+s*1.4,y-.4),(x+s*.8,y+2),(x-.2*s,y+.5)]),'glass',.5,10.52)
    # Rear wooden/metal braces stay at the back of the plate. The finger space
    # behind it is empty, except for the native-size vertical wrapped handle.
    for s in (-1,1):
        path('rear_brace',[(8+s*W*.30,8-H*.26),(8+s*1.4,8),(8+s*W*.30,8+H*.26)],.65,'wood' if mid in ('tin','iron','copper','bronze') else 'metal',.35,8.62)
    w.c('e37_grip',8,5,1.5,6,'binding',z=6,d=1.5)
    for y in (4.65,10.65):
        w.c('e37_grip_mount',8,y,1.8,.7,'metal',z=7.55,d=3.1)
        w.c('e37_grip_ferrule',8,y+.1,1.7,.45,'trim',z=6,d=1.7)
    meshify(w)
    # Resize the art around the palm; the rear handle stays hand-sized.
    targetW,targetH=DESIGNS[mid][1:3];resizeX=targetW/W;resizeY=targetH/H
    # Undo generic material scaling so the native handle coordinates stay exact.
    sx=.8+.2*m['width'];sy=.8+.2*m['length']
    for q in w.meshes:
        a,b=(1,1) if q['name'].startswith(('e37_grip','e37_grip_mount','e37_grip_ferrule')) else (resizeX,resizeY)
        for face in q['surfaces']:
            for v in face['vertices']:v[0]=8+(v[0]-8)*a/sx;v[1]=(8+(v[1]-8)*b)/sy
        for key in ('from','to'):q[key][0]=8+(q[key][0]-8)*a/sx;q[key][1]=(8+(q[key][1]-8)*b)/sy
        if 'voxel_cells' in q:q['author_transform']=[a/sx,b/sy,8-8*a/sx,(8-8*b)/sy]
        if 'shield_boundary' in q:q['shield_boundary']=[[[8+(x-8)*a,8+(y-8)*b] for x,y in loop] for loop in q['shield_boundary']]
    w.shield_title=title;w.shield_outline=shape;w.shield_motif=motif
    w.shield_size_class=SIZE_CLASS[mid]
    w.v2_role='v38_shield_'+SIZE_CLASS[mid]+'_'+shape+'_'+motif+'_'+str(idx)


def paint(w,h,role,m,face,frame,ident,part):
    from PIL import Image
    from generate_weapons import mix,bright
    from greatsword_v9 import magical
    palettes={
      'iron':{'metal':(96,106,119),'edge':(42,50,60),'trim':(169,177,189)},
      'lead':{'metal':(68,73,91),'trim':(131,140,164)},
      'silver':{'metal':(142,164,189),'trim':(208,224,239)},
      'nickel':{'metal':(113,126,132),'trim':(177,193,195)},
      'titanium':{'metal':(91,112,135),'trim':(181,204,222)},
      'chromium':{'metal':(113,132,153),'trim':(208,222,231)},
      'tungsten':{'metal':(49,55,65),'trim':(117,129,142)},
      'tungsten_carbide':{'metal':(35,42,53),'trim':(121,131,151)},
      'steel':{'metal':(89,105,121),'trim':(174,190,203)},
      'brasanium':{'metal':(48,29,30),'trim':(177,122,57),'accent':(255,107,19)},
      'astralium':{'metal':(31,47,86),'trim':(183,202,227),'accent':(125,189,255)},
      'glacial_crystal':{'metal':(110,188,218),'trim':(172,207,227),'accent':(101,222,251)},
      'ethereal_crystal':{'metal':(225,221,210),'trim':(222,186,108),'accent':(198,140,247)},
      'blood_crystal':{'metal':(67,30,51),'trim':(120,85,109),'accent':(247,71,108)},
    }
    p=dict(m['palette'],**palettes.get(m['id'],{}));idx=list(DESIGNS).index(m['id']);shape,W,H,motif,edge,title=DESIGNS[m['id']]
    aliases={'binding':'cloth','wood':'cloth','engraved':'trim','glass':'accent','gem':'accent','rune':'accent','crystal_blade':'metal'}
    base=p.get(aliases.get(role,role),p['metal']);im=Image.new('RGBA',(w,h));magic=magical(m)
    if role=='wood':base=mix(base,(102,64,39),.62)
    if role=='crystal_blade':base=mix(base,p['accent'],.35)
    for y in range(h):
        for x in range(w):
            gx=math.floor(part['from'][0]+x+.5);gy=math.floor(part['to'][1]-y-.5)
            c=base;tone=1;alpha=228 if role=='glass' else 255
            if ident=='e37_grip':
                c=mix(p['cloth'],p['edge'],.4 if (x+y)%3==0 else .1)
                if y%3==0:c=mix(c,p['trim'],.25)
                tone=1.1 if x==0 else .65 if x==w-1 else .9
            elif role in ('metal','crystal_blade','wood'):
                # Large flat steps and sparse readable incisions, no subpixel noise.
                lane=abs(gx-8)/max(1,W*.5)
                tone=1.08 if lane<.30 else .86 if lane<.65 else 1.0
                if role=='wood' and gx%3==0:tone*=.78
                if m['gem']:c=mix(c,p['accent'],.2 if (gx//3+gy//4)%3 else .4)
                if 'recessed_face' in ident:
                    c=mix(c,p['edge'],.13)
                    if (gy+idx)%7==0 and gx%4 in (1,2):c=mix(c,p['trim'],.34)
                if m['id']=='damascus_steel' and (gx+gy//2)%4==0:c=mix(c,p['edge'],.32)
                if m['id']=='bismuth':c=mix(c,[(206,145,191),(114,197,208),(220,180,95),(141,131,216)][(abs(gx-8)//2+gy//3)%4],.48)
                if m['id']=='vaporite':c=mix(c,(110,210,245) if gx<8 else (241,116,158),.38)
            elif role in ('trim','engraved','ivory'):
                tone=1.18 if x==0 or y==0 else .68 if y==h-1 else .92
                if role=='engraved' and (gx+gy*2+idx)%7 in (0,1):c=mix(c,p['edge'],.42)
            elif role in ('glass','gem','rune'):
                c=mix(base,p['ivory'],.28 if (gx+gy//2+frame)%8<2 else .08)
                tone=1.2 if x==0 or y==0 else .74 if x==w-1 else 1.0
                if role=='rune':c=mix(c,p['ivory'],.12+.15*math.sin((frame+gy*.15)*math.pi/8)**2)
                if role=='glass' and gx%5==0:c=mix(c,p['ivory'],.32)
            if magic and 'recessed_face' in ident and (gy+frame)%13==0 and gx%5==idx%5:c=mix(c,p['accent'],.55)
            tone*=dict(north=.91,south=1,east=.81,west=.9,up=1.08,down=.7)[face]
            im.putpixel((x,y),(*bright(c,tone),alpha))
    return im


def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if part.get('shield_spec'):return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular


def model_node(mid,blocking=False):
    return {'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/shield'+('_blocking' if blocking else '')}


def item_node(mid):
    # Shield logic already copies vanilla BLOCKS_ATTACKS. Native using_item
    # chooses the corresponding vanilla pose, without client mixins.
    return {'type':'minecraft:condition','property':'minecraft:using_item',
            'on_false':model_node(mid),'on_true':model_node(mid,True)}


def write_blocking(model,mid,assets):
    blocking=copy.deepcopy(model);fit(None,blocking['display'],True)
    from equipment_pose_v62 import shield_first_person
    shield_first_person(blocking,True)
    blocking['metallurgia:shield_state']='blocking'
    (assets/f'models/item/weapons/{mid}/shield_blocking.json').write_text(json.dumps(blocking,separators=(',',':')),encoding='utf8')
