"""Material-authored, solid 3D fantasy hammers following the V24 concept board."""
import math
from greatsword_v9 import magical

# Preserve the timing of the approved hammer textures when regenerating geometry.
ANIMATION_TICKS=4

# shaft, head span/height/depth, construction, rear beak length (0=twin faces),
# crown motif, head opening, theme. Dimensions are physical before material fit.
DESIGNS={
 'tin':(21,14,7,5.5,'riveted',5,'studs',False,'Martelo do artesão'),
 'lead':(32,23,12,9,'fortress',0,'weights',False,'Malho de contrapesos'),
 'zinc':(24,16,8,6,'channel',6,'rails',False,'Canais galvanizados'),
 'silver':(29,17,8.5,6,'moon',7,'crescent',False,'Bico da lua'),
 'nickel':(27,18,8,6.5,'channel',0,'rails',False,'Duas faces acetinadas'),
 'cobalt':(30,18,9,6.5,'wing',7.5,'feathers',False,'Bico do falcão'),
 'titanium':(33,16,7.5,5.5,'lancet',8,'rails',False,'Bico da vanguarda'),
 'platinum':(30,20,10,7,'royal',0,'crown',True,'Coroa palaciana'),
 'brasanium':(40,23,12,8,'dragon',11,'horns',False,'Mandíbula da fornalha'),
 'umbralium':(37,21,10,6.5,'moon',9.5,'crescent',True,'Lua oculta'),
 'tungsten':(43,27,14,10.5,'fortress',0,'weights',False,'Malho de cerco'),
 'astralium':(49,30,14,9,'astral',0,'orbits',True,'Astrolábio de impacto'),
 'chromium':(28,17,8.5,6,'lancet',6.5,'rails',False,'Face espelhada'),
 'bismuth':(35,23,12,8,'terrace',0,'steps',True,'Terraços iridescentes'),
 'orichalcum':(38,24,11,8,'tide',0,'fins',True,'Malho das marés'),
 'mithril':(42,24,10,7,'wing',8.5,'feathers',True,'Plumas de inverno'),
 'adamantite':(44,27,13,9.5,'dragon',10,'horns',False,'Garras da sentinela'),
 'luminium':(36,22,10.5,7.5,'roots',0,'leaves',True,'Broto luminoso'),
 'ignite':(46,28,14,10,'dragon',12,'flames',False,'Caldeira de obsidiana'),
 'glacite':(45,27,13,9,'prism',0,'crystals',False,'Malho da geada'),
 'umbrite':(43,24,12,7.5,'eclipse',10,'crescent',True,'Garra do exílio'),
 'solarite':(43,27,12,8.5,'solar',0,'rays',True,'Sol de impacto'),
 'fulgurite':(44,23,10.5,7,'storm',9,'bolts',True,'Relâmpago violeta'),
 'abyssite':(45,27,13,9,'tide',9.5,'fins',False,'Âncora do abismo'),
 'resolvite':(40,25,13,9.5,'fortress',0,'shield',False,'Bastião da vontade'),
 'couragite':(38,24,12,8.5,'royal',8,'crown',False,'Garras do leão'),
 'furorite':(47,29,15,10.5,'dragon',12.5,'horns',False,'Presa carmesim'),
 'esperite':(41,23,11,8,'roots',0,'leaves',True,'Ramos da esperança'),
 'gold':(24,17,9,6.5,'royal',0,'crown',False,'Malho votivo'),
 'copper':(23,16,8,6,'roots',5.5,'leaves',False,'Folhas de cobre'),
 'iron':(26,17,9,7,'riveted',8,'studs',False,'Martelo do ferreiro'),
 'bronze':(28,19,10,7.5,'tide',0,'fins',False,'Relíquia do templo'),
 'brass':(29,19.5,9.5,7,'royal',0,'crown',True,'Lanterna de latão'),
 'electrum':(35,23,11.5,8,'astral',0,'orbits',True,'Duas ligas'),
 'steel':(32,20,10,7.5,'riveted',8.5,'shield',False,'Martelo de cavalaria'),
 'nickel_steel':(39,25,12.5,9,'fortress',0,'rails',False,'Malho reforçado'),
 'tungsten_carbide':(51,32,16,12,'fortress',0,'steps',False,'Monólito de cerco'),
 'aurorite':(53,32,15,10,'astral',0,'orbits',True,'Aurora boreal'),
 'stainless_steel':(31,18.5,8.5,6,'lancet',7.5,'feathers',False,'Bico polido'),
 'damascus_steel':(36,22,10.5,7.5,'moon',9,'crescent',False,'Ondas de aço dobrado'),
 'vaporite':(48,29,14,9.5,'prism',0,'crystals',True,'Duas estações'),
 'eclipsite':(50,30,14,8.5,'eclipse',11,'crescent',True,'Coroa do eclipse'),
 'tempestite':(52,28,13,9,'storm',11.5,'bolts',True,'Malho da tormenta'),
 'jade':(31,21,10,7.5,'roots',0,'leaves',True,'Lótus de jade'),
 'ruby':(35,23,11.5,8.5,'royal',0,'crown',True,'Coração coroado'),
 'sapphire':(38,25,12,8,'tide',0,'fins',True,'Coroa das marés'),
 'topaz':(34,22,10.5,7.5,'wing',7,'feathers',False,'Garra de âmbar'),
 'emerald':(37,24,12,8.5,'terrace',0,'leaves',True,'Terraços da floresta'),
 'amethyst':(39,26,13,9,'prism',0,'crystals',True,'Geodo de impacto'),
 'quartz':(33,22,11,7.5,'prism',0,'crystals',False,'Prisma leitoso'),
 'ethereal_crystal':(55,32,15,9.5,'seraph',0,'wings',True,'Asas do serafim'),
 'blood_crystal':(50,30,15,10.5,'dragon',13,'horns',False,'Mandíbula dracônica'),
 'void_crystal':(54,30,14,9,'eclipse',11.5,'crescent',True,'Malho espectral'),
 'solar_crystal':(49,32,15,11,'solar',0,'rays',True,'Sol imperial'),
 'glacial_crystal':(53,31,15.5,10.5,'prism',0,'crystals',False,'Fortaleza glacial'),
 'spirit_crystal':(51,29,13.5,9,'ritual',0,'torii',True,'Portão do santuário'),
}

def grip_center(m):return 5.5/(.8+.2*m['length'])

def hilt_profile(mid):
    from pike_v15 import hilt_profile as profile
    return profile(mid)

def build(w):
    from weapon_mesh import Polygon
    from shapely.geometry import box,LineString
    from pike_v15 import butt,meshify,DESIGNS as PIKE
    from weapon_fantasy_v5 import voxel
    m=w.m;mid=m['id'];haft,span,H,D,style,beak,motif,opening,theme=DESIGNS[mid]
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];h=haft/sy;W=span/sx;H/=sy;idx=list(DESIGNS).index(mid)
    w.hilt=grip_center(m);w.katana_grip=[8,w.hilt,8]
    gate=opening and style in ('astral','seraph','eclipse','ritual','royal','solar')
    shaft_end=h-H/2+.6 if gate else h+1.25
    w.c('h24_haft',8,-.75,1,shaft_end+.75,'wood',d=.8)
    w.c('p15_grip',8,.75/sy,1.2,9.5/sy,'binding',d=1)
    if haft>=36:w.c('p15_second_grip',8,14/sy,1.2,6/sy,'binding',d=1)
    for y in (.1,10.7,13.5 if haft>=36 else haft-4,20.3 if haft>=36 else haft-1.5):w.c('h24_wrap_ferrule',8,y/sy,1.65,.55/sy,'trim',d=1.35)
    for j in range(2+idx%3):
        y=12+(haft-16)*(j+1)/(3+idx%3)
        if haft>=36 and 13<y<21:continue
        w.c('h24_haft_band',8,y/sy,1.7,.55/sy,'trim',d=1.4)
        if magical(m):w.c('h24_haft_sigil',8,(y+.15)/sy,.5,.45/sy,'rune',z=7.24,d=.2)
    w.c('h24_butt_ferrule',8,-.6,1.8,1.4,'metal',d=1.4);butt(w,PIKE[mid][9])
    y=h;left=8-W/2;right=8+W/2 if not beak else 10.5;bottom=y-H/2;top=y+H/2
    w.c('h24_neck',8,bottom-3 if gate else h-5,2.1,4.1 if gate else 6,'engraved',d=2.2)
    w.c('h24_neck_ring',8,bottom-1 if gate else h-4.5,2.8,.6,'trim',d=2.8)
    def block(name,x,Y,wide,tall,deep,role='metal',z=8):
        w.c('h24_'+name,x,Y,wide,tall,role,z=z,d=deep)
        if magical(m) and name.startswith(('head','face','crown','beak','panel','crystal')):w.boxes[-1]['light_emission']=8
    def plate(name,region,role='trim',depth=.35,z=8,grid=.5):
        voxel(w,'h24_'+name,region,role,depth,z=z,grid=grid)
        return w.meshes[-1]
    def line(name,points,wide=.45,role='trim',depth=.35,z=8):
        return plate(name,LineString(points).buffer(wide/2,cap_style=3,join_style=2),role,depth,z,grid=.25)
    bodyrole='crystal_blade' if m['gem'] else 'metal'
    # Thick hammer bodies with stepped corners. Faces are physical blocks,
    # separate from the broad front/back engraving panels.
    intervals=[(left,5.5)] if beak else [(left,3.75 if gate else 5.25),(12.25 if gate else 10.75,right)]
    for k,(a,b) in enumerate(intervals):
        cx=(a+b)/2;ww=b-a
        block('head_mass',cx,bottom+.65,ww,H-1.3,D-1.2,bodyrole)
        block('head_central_slab',cx,bottom+1.4,ww+.5,H-2.8,D,bodyrole)
        block('head_top_band',cx,top-1.25,ww+.4,.8,D+.35,'trim')
        block('head_bottom_band',cx,bottom+.45,ww+.4,.8,D+.35,'trim')
        if style in ('fortress','terrace','prism'):
            for t in (0,1):
                block('head_stepped_weight',cx,bottom+.5+t*(H-2),ww-.7,1.5,D+.9,'engraved')
        # Chunky rimmed outer striking face; crystal transmission is limited
        # to the slim exterior end plate, not the load-bearing housing.
        face_x=a-.3 if k==0 else b+.3
        block('face_rim',face_x,bottom-.25,1.4,H+.5,D+1,'trim')
        outer_x=face_x+(-.78 if k==0 else .78)
        block('face_impact',outer_x,bottom+.5,.28,H-1,D-.25,'glass' if m['gem'] else 'blade')
        for t in ((.2,.8) if m['gem'] else (.2,.5,.8)):
            for q in ((-.28,.28) if m['gem'] else (-.28,0,.28)):
                block('face_boss',outer_x+(-.16 if k==0 else .16),bottom+H*t,.4,.45,.45,'trim',8+D*q)
        block('face_spine',face_x+(1 if k==0 else -1)*1.15,bottom-.45,.65,H+.9,D+.8,'trim')
        for z in (8-D/2-.22,8+D/2+.22):
            outer=box(a+.7,bottom+1.5,b-.7,top-1.5)
            inner=box(a+1.25,bottom+2.05,b-1.25,top-2.05)
            if inner.is_valid and inner.area>0 and outer.contains(inner):outer=outer.difference(inner)
            plate('panel_frame',outer,'trim',.35,z)
            for xx in (a+.9,b-.9):
                for yy in (bottom+1.7,top-2.3):block('panel_rivet',xx,yy,.55,.55,.55,'trim',z)
            # Distinct geometric surface emblems, paired on front and back.
            ey=(bottom+top)/2;emblem='rune' if magical(m) else 'gem' if m['gem'] else 'trim'
            ex=cx;size=min(ww*.22,H*.18)
            line('panel_emblem',[(ex-size,ey),(ex+size,ey)],.5,emblem,.3,z+(.12 if z<8 else -.12))
            line('panel_emblem',[(ex,ey-size),(ex,ey+size)],.5,emblem,.3,z+(.12 if z<8 else -.12))
            if style=='astral':
                for sign in (-1,1):line('panel_star',[(ex-size*.7,ey-sign*size*.7),(ex+size*.7,ey+sign*size*.7)],.3,emblem,.3,z+(.12 if z<8 else -.12))
            if motif not in ('studs','rails','weights'):
                plate('panel_diamond',Polygon([(ex,ey+size),(ex+size*.5,ey),(ex,ey-size),(ex-size*.5,ey)]),emblem,.3,z+(.12 if z<8 else -.12))
    # The middle is an actual open cage on astral and ethereal weapons.
    if gate:
        for yy in (bottom,top-.9):block('head_cage_bar',8,yy,9.2,.9,D*.65,'trim')
        for xx in (4.15,11.85):block('head_cage_pillar',xx,bottom,1,H,D*.65,'engraved')
        block('head_core_stem',8,bottom+.6,.65,H*.42,1,'trim')
        crystal=Polygon([(8,bottom+H*.25),(9.35,y),(8,top-1.1),(6.65,y)])
        if style=='astral':crystal=Polygon([(8,y+2.8),(8.65,y+.65),(10.25,y),(8.65,y-.65),(8,y-2.8),(7.35,y-.65),(5.75,y),(7.35,y+.65)])
        plate('head_core_jewel',crystal,'rune' if magical(m) else 'gem',1.4,8)
        if style in ('astral','seraph'):
            # Two large supported, pierced arches match the preview cage.
            for z in (8-D*.3,8+D*.3):
                line('crown_cage_arch',[(3.9,y),(3.9,top-1),(8,top+3),(12.1,top-1),(12.1,y)],.55,'trim',.6,z)
                line('crown_lower_arch',[(3.9,y),(3.9,bottom+1),(8,bottom-2.5),(12.1,bottom+1),(12.1,y)],.55,'trim',.6,z)
    else:
        block('head_hub',8,bottom-.5,5.5,H+1,D+.55,'engraved')
        for z in (8-D/2-.45,8+D/2+.45):
            plate('panel_hub_frame',box(5.5,bottom+.8,10.5,top-.8).difference(box(6.15,bottom+1.45,9.85,top-1.45)),'trim',.4,z)
            line('panel_hub_sigil',[(7,y-.8),(9,y-.8),(8,y-.8),(8,y+1)],.45,'rune' if magical(m) else 'trim',.3,z+(.15 if z<8 else -.15))
    if beak:
        # V50: a substantial rear head, sized against the actual hammer body.
        # The old fixed four-unit root read as a tiny spike on the large heads.
        # Keep each material's existing motif and grip; enlarge only the rear.
        rear_profiles={
            'riveted':(1.30,.62,.72),'channel':(1.28,.60,.68),
            'moon':(1.32,.66,.68),'wing':(1.32,.58,.66),
            'lancet':(1.34,.58,.66),'dragon':(1.36,.72,.76),
            'eclipse':(1.34,.68,.72),'storm':(1.34,.62,.68),
            'tide':(1.32,.66,.74),'royal':(1.34,.70,.74),
            'roots':(1.30,.62,.70),
        }
        length_factor,height_factor,depth_factor=rear_profiles[style]
        reach=beak*length_factor/sx;rear_height=H*height_factor
        rear_depth=D*depth_factor;end=10.5+reach
        tip_drop=H*(.20 if style in ('dragon','moon','eclipse') else .07)
        points=[(9.8,y-rear_height*.46),(11.5,y-rear_height*.5),
                (10.5+reach*.5,y-rear_height*.34),(end,y-tip_drop),
                (10.5+reach*.57,y+rear_height*.30),
                (11.8,y+rear_height*.5),(9.8,y+rear_height*.46)]
        plate('beak',Polygon(points),'crystal_blade' if m['gem'] else 'blade',rear_depth)
        # A solid collar joins the larger beak to the original central housing.
        block('beak_socket',10.5,y-rear_height*.5,.85,rear_height,D*.82,'trim')
        if style in ('dragon','storm','eclipse'):
            for j in range(3):
                xx=10.5+reach*(.18+j*.17);yy=y+rear_height*(.40-j*.06)-.4
                plate('beak_tooth',Polygon([(xx-.65,yy),(xx+.6,yy),
                    (xx+.25,yy+H*(.18+j*.025))]),'metal',rear_depth*.56)
        for z in (8-rear_depth/2-.07,8+rear_depth/2+.07):
            line('beak_inlay',[(10.5,y),(10.5+reach*.42,y+rear_height*.07),
                 (end-1/sx,y-tip_drop+.3/sy)],.45,
                 'rune' if magical(m) else 'trim',.22,z)
    # Reinforcing ribs, horns, foliage and prism clusters are distinct motifs.
    for side in (-1,1):
        cx=8+side*(W*.23 if not beak or side<0 else 2)
        if motif in ('horns','flames','feathers','wings','leaves','fins','bolts'):
            for j in range(3 if motif in ('wings','feathers','leaves') else 2):
                xx=cx+side*j*.7;rise=2+(idx%3)*.4+j*.45
                points=[(xx-.7,top-1),(xx+side*(2+j*.35),top+rise),(xx+side*.65,top+.5),(xx+.7,top-1)]
                plate('crown_'+motif,Polygon(points).buffer(0),'metal',.8,z=8)
                if magical(m):line('crown_vein',[(xx,top-.7),(xx+side*(1.4+j*.2),top+rise-.6)],.3,'rune',.2,7.5)
        elif motif in ('studs','weights','steps','shield','rails'):
            for j in range(2+idx%2):block('crown_'+motif,cx+j*.65-.65,top-.8,.5,1.4+(j%2)*.5,D*.55,'trim')
        elif motif in ('orbits','rays','torii','crown','crescent'):
            line('crown_diagonal',[(cx-side*1.5,top-.5),(cx,top+2.4),(cx+side*2,top+.2)],.55,'trim',.7,8)
            if motif=='rays':
                for j in range(2):block('crown_ray',cx+side*j*1.2,top-.2,.55,2.1+j,D*.25,'metal')
    if motif=='crystals' or m['gem']:
        for j in range(3):
            xx=8+(j-1)*(W*.23 if not beak or j==0 else 1.2);yy=top-.6;zz=8+(j%2-.5)*D*.45;rise=(3+j%2*2)/sy
            plate('crystal_sprout',Polygon([(xx-.75,yy),(xx-1,yy+rise*.55),(xx+.35,yy+rise),(xx+.85,yy+.65),(xx+.65,yy)]),'crystal_blade',1.3,zz)
            block('crystal_collet',xx,yy-.3,1.8,.8,1.8,'trim',zz)
    # Rune collars and pendants stay above both hand positions.
    if magical(m):
        for side in (-1,1):
            xx=8+side*2
            line('charm_chain',[(8+side*.8,bottom+.25),(xx,bottom-2.5)],.3,'trim',.5,8)
            plate('charm',Polygon([(xx-.6,bottom-2),(xx+.6,bottom-2),(xx+.6,bottom-4.2),(xx,bottom-5),(xx-.6,bottom-4.2)]),'rune',.35,8)
    # A squared, rimmed pommel block echoes the concept's small head-shaped butt.
    block('pommel_core',8,-2.2,2.5,2.5,2.4,'engraved')
    for yy in (-2.4,-.15):block('pommel_rim',8,yy,2.9,.45,2.8,'trim')
    for zz in (6.75,9.25):block('pommel_seal',8,-1.7,1,1.1,.25,'rune' if magical(m) else 'gem' if m['gem'] else 'trim',zz)
    meshify(w)
    for p in w.meshes:
        if p['name'].startswith('p15_'):p['name']='h24_'+p['name'][4:]
    w.warhammer_head_start=bottom;w.v2_role='v24_warhammer_'+style+'_'+motif+'_'+str(idx)

def fit(w,display):
    import numpy as np
    sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length'];x,y,z=w.katana_grip
    grip=np.array([(x-8)*sx+w.shift[0],y*sy+w.shift[1]-8,z-8+w.shift[2]])
    def ry(a):
        a=math.radians(a);return np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]])
    def rz(a):
        a=math.radians(a);return np.array([[math.cos(a),-math.sin(a),0],[math.sin(a),math.cos(a),0],[0,0,1]])
    for view,va,angle,t,scale in [('thirdperson',55,10,[0,4,.5],.85),('firstperson',25,55 if DESIGNS[w.m['id']][0]>=36 else 40,[1.13,3.2,1.13],.68)]:
        native_rotation=ry(-90)@rz(va);rotation=ry(-90)@rz(angle)
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            native=np.array(t,dtype=float);native[0]*=sign
            anchor=native+scale*(native_rotation@np.array([-4.5,-4.5,0]));result=anchor-scale*(rotation@grip);result[0]*=sign
            display[view+'_'+hand]={'rotation':[0,-90*sign,angle*sign],'translation':[round(float(q),5) for q in result],'scale':[scale]*3}

def paint(w,h,role,mat,face,frame,ident,part):
    from mace_v18 import paint as base
    from generate_weapons import mix,bright
    # The approved six reference weapons have distinct metalwork treatments.
    palettes={
      'iron':{'metal':(89,99,112),'edge':(39,47,59),'trim':(166,175,187)},
      'lead':{'metal':(77,81,98),'edge':(39,43,56),'trim':(132,142,162)},
      'brasanium':{'metal':(47,28,27),'edge':(24,19,22),'trim':(171,119,54),'accent':(255,112,19)},
      'astralium':{'metal':(28,44,83),'edge':(17,26,47),'trim':(179,197,223),'accent':(124,185,255)},
      'glacial_crystal':{'metal':(105,184,212),'trim':(169,202,221),'accent':(96,218,250)},
      'ethereal_crystal':{'metal':(224,219,207),'trim':(218,184,105),'accent':(195,137,246)},
    }
    if mat['id'] in palettes:mat=dict(mat,palette=dict(mat['palette'],**palettes[mat['id']]))
    im=base(w,h,role,mat,face,frame,'m18_'+ident[4:],part)
    p=mat['palette'];idx=list(DESIGNS).index(mat['id'])
    if ident.startswith(('h24_head','h24_face','h24_panel','h24_beak','h24_crystal','h24_crown')):
        for y in range(h):
            for x in range(w):
                c=im.getpixel((x,y))[:3]
                if role in ('metal','blade','crystal_blade','glass','edge'):
                    c=mix(p['metal'],p['ivory'],.35 if role in ('glass','edge') else .08)
                    if x==0 or y==0:c=bright(c,1.1)
                    if (x//3+y//3+idx)%7==0:c=mix(c,p['edge'],.2)
                    if mat['gem']:c=mix(c,p['accent'],.25 if (x//3+y//4)%3 else .42)
                    if mat['id']=='bismuth':c=mix(c,[(204,137,183),(112,194,207),(216,177,97)][(x//3+y//3)%3],.4)
                    if mat['id']=='damascus_steel' and (x+y//2)%4==0:c=mix(c,p['edge'],.32)
                    if magical(mat) and (x+y//2+idx)%8==0:c=mix(c,p['accent'],.35+.25*math.sin((frame+y*.1)*math.pi/8)**2)
                if ident=='h24_head_mass' and magical(mat) and x in (w//2,w//2+1) and (y+frame)%7<3:c=mix(p['accent'],p['ivory'],.25)
                if ident.startswith('h24_face_impact') and mat['id']=='brasanium':
                    c=mix(p['metal'],(12,16,21),.55)
                    if (x+y//3)%5==0 or (y+x//4)%7==1:c=mix(p['accent'],(255,210,84),.25+.2*math.sin(frame*math.pi/8)**2)
                if ident.startswith('h24_face_boss') and mat['id']=='iron':c=(181,145,75)
                im.putpixel((x,y),(*c,228 if role=='glass' else 255))
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if part['name'].startswith(('h24_head','h24_face','h24_panel','h24_beak','h24_crystal','h24_crown')):
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular
