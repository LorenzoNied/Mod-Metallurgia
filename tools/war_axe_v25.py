"""V25 battle axes: individual bearded, crescent and twin voxel blades."""
import math
from greatsword_v9 import magical

# Head-center height, blade reach/height, outline, twin, rear type/reach,
# crown, piercing, heel depth, theme. Physical dimensions before material fit.
DESIGNS={
 'tin':(25,10,13,'bearded',False,'hammer',4,'rivets','slot',1.7,'Machado do artesão'),
 'lead':(35,14,19,'block',True,'hammer',0,'bastion','bridges',2.8,'Cutelos de contrapesos'),
 'zinc':(29,11,14,'channel',False,'fork',5,'rails','glyph',1.8,'Canais galvanizados'),
 'silver':(34,12.5,17,'moon',False,'moon',7,'crescent','eye',1.8,'Crescente de prata'),
 'nickel':(31,11.5,15,'parallel',True,'hammer',0,'rails','twin',2,'Duas faces acetinadas'),
 'cobalt':(36,13,18,'wing',False,'needle',7.5,'feathers','glyph',1.8,'Asa do falcão'),
 'titanium':(38,11.5,16,'slim',False,'needle',8,'fork','slot',1.6,'Gume da vanguarda'),
 'platinum':(35,13,18,'royal',True,'hammer',0,'crown','eye',2.2,'Lâminas palacianas'),
 'brasanium':(44,16,22,'dragon',False,'dragon',11,'horns','glyph',2.5,'Mandíbula da fornalha'),
 'umbralium':(42,14,20,'moon',False,'moon',9,'crescent','eye',2,'Lua oculta'),
 'tungsten':(46,17,24,'block',True,'hammer',0,'bastion','bridges',3,'Machado de cerco'),
 'astralium':(54,18,24,'astral',True,'comet',0,'orbits','star',2.3,'Asas da constelação'),
 'chromium':(33,11.5,15.5,'slim',False,'straight',6.5,'rails','twin',1.7,'Machado espelhado'),
 'bismuth':(40,14.5,21,'terrace',True,'stairs',0,'steps','slot',2.4,'Terraços iridescentes'),
 'orichalcum':(43,15.5,21,'wave',True,'anchor',0,'fins','glyph',2.3,'Marés antigas'),
 'mithril':(47,15,21,'feather',False,'branch',9,'feathers','eye',1.8,'Pluma do inverno'),
 'adamantite':(48,17.5,23,'thorn',False,'talon',11,'horns','twin',3,'Dentes da sentinela'),
 'luminium':(41,14,20,'leaf',True,'branch',0,'roots','glyph',2,'Broto luminoso'),
 'ignite':(50,18,25,'flame',False,'dragon',12,'flames','bridges',2.8,'Asa da caldeira'),
 'glacite':(49,16.5,23,'ice',True,'shard',0,'crystals','bridges',2.4,'Coroa da geada'),
 'umbrite':(48,16,22.5,'hook',False,'talon',10,'crescent','twin',2.1,'Garra do exílio'),
 'solarite':(47,17,23,'radiant',True,'ray',0,'rays','eye',2.5,'Raios da aurora'),
 'fulgurite':(48,15,22,'bolt',False,'bolt',10,'bolts','glyph',2,'Corte do relâmpago'),
 'abyssite':(49,17,24,'fin',True,'anchor',0,'fins','twin',2.6,'Barbatanas do abismo'),
 'resolvite':(44,16,22,'shield',True,'hammer',0,'bastion','bridges',2.7,'Bastião da vontade'),
 'couragite':(43,15.5,21,'royal',False,'talon',8,'crown','glyph',2.4,'Garra do leão'),
 'furorite':(52,19,26,'fang',False,'dragon',12.5,'horns','slot',3.1,'Mandíbula carmesim'),
 'esperite':(46,14.5,21.5,'willow',True,'branch',0,'roots','glyph',2.1,'Ramos da esperança'),
 'gold':(29,11.5,15,'royal',True,'hammer',0,'crown','eye',1.9,'Machado votivo'),
 'copper':(27,10.5,14,'leaf',False,'hammer',5,'roots','slot',1.8,'Folha de cobre'),
 'iron':(30,11.5,16,'bearded',False,'hammer',5.5,'rivets','slot',2,'Machado do ferreiro'),
 'bronze':(33,12.5,17,'ancient',True,'anchor',0,'fins','glyph',2.2,'Lâminas do templo'),
 'brass':(34,12,16.5,'lantern',False,'fork',6,'crown','eye',2.1,'Lanterna de latão'),
 'electrum':(40,14.5,20,'duality',True,'comet',0,'orbits','twin',2.3,'Duas ligas'),
 'steel':(37,13.5,18,'knight',False,'needle',7.5,'shield','slot',2.1,'Machado de cavalaria'),
 'nickel_steel':(44,16,22.5,'parallel',True,'hammer',0,'rails','bridges',2.7,'Duas lâminas reforçadas'),
 'tungsten_carbide':(56,20,28,'monolith',True,'hammer',0,'steps','bridges',3.4,'Monólito de cerco'),
 'aurorite':(58,19,25,'astral',True,'comet',0,'orbits','star',2.4,'Asas da aurora boreal'),
 'stainless_steel':(36,12.5,17,'slim',False,'needle',7,'feathers','glyph',1.8,'Gume polido'),
 'damascus_steel':(41,14,20,'wave',False,'moon',8.5,'crescent','glyph',2.1,'Ondas de aço dobrado'),
 'vaporite':(53,18,24.5,'duality',True,'shard',0,'crystals','twin',2.5,'Duas estações'),
 'eclipsite':(55,18,25,'hook',True,'moon',0,'crescent','eye',2.3,'Coroa do eclipse'),
 'tempestite':(57,17.5,24,'bolt',False,'bolt',12,'bolts','twin',2.3,'Machado da tormenta'),
 'jade':(36,13,18,'willow',False,'branch',7,'roots','eye',2,'Folha de jade'),
 'ruby':(40,14.5,20,'royal',True,'talon',0,'crown','eye',2.4,'Coração coroado'),
 'sapphire':(43,15,21,'fin',True,'anchor',0,'fins','twin',2.2,'Barbatanas reais'),
 'topaz':(39,13.5,19,'wing',False,'needle',8,'feathers','eye',2.1,'Garra de âmbar'),
 'emerald':(42,15,21,'terrace',True,'branch',0,'roots','slot',2.3,'Terraços da floresta'),
 'amethyst':(44,16,22,'geode',True,'shard',0,'crystals','glyph',2.5,'Geodo violeta'),
 'quartz':(38,13.5,19,'ice',False,'shard',8,'crystals','slot',2,'Prisma leitoso'),
 'ethereal_crystal':(60,19,25.5,'seraph',True,'branch',0,'wings','eye',2.4,'Asas do serafim'),
 'blood_crystal':(55,19,26,'dragon',False,'dragon',13,'horns','glyph',3.1,'Mandíbula dracônica'),
 'void_crystal':(59,18.5,25,'hook',True,'moon',0,'crescent','twin',2.4,'Lâminas espectrais'),
 'solar_crystal':(54,20,26,'radiant',True,'ray',0,'rays','star',2.9,'Sol imperial'),
 'glacial_crystal':(58,18.5,26,'ice',True,'shard',0,'crystals','bridges',2.7,'Asas do inverno eterno'),
 'spirit_crystal':(56,17.5,24,'ritual',True,'branch',0,'torii','glyph',2.3,'Portão das almas'),
}

def grip_center(m):return 5.5/(.8+.2*m['length'])

def region_for(shape,reach,height,h,side):
    """Broad convex cutting bow; structural beards and horns sit on the back."""
    from weapon_mesh import Polygon
    from halberd_v16 import AXES
    aliases={'bearded':'knight','channel':'notch','slim':'clip','royal':'crown','astral':'star','radiant':'sun','seraph':'feather'}
    key=aliases.get(shape,shape)
    if shape in ('block','terrace','monolith','parallel','channel','ritual'):
        profile=AXES[key]
    else:
        top=.75 if shape not in ('moon','hook','astral','seraph') else .87
        bottom=.73 if shape not in ('bearded','fang','dragon') else .83
        bulge=.24 if shape not in ('slim','feather','seraph') else .16
        profile=[(0,.64),(.28,.73),(.50,.91),(top,1)]
        for j in range(1,33):
            t=j/32;u=top+(bottom-top)*t+bulge*math.sin(math.pi*t)
            if shape in ('fang','dragon','flame','thorn'):u-=.035*max(0,math.sin(t*math.pi*6))
            profile.append((u,1-t))
        if shape in ('bearded','knight','ancient','fang','dragon'):profile +=[(.51,.10),(.46,.33),(.20,.39),(0,.36)]
        elif shape in ('wing','feather','seraph'):profile +=[(.55,.10),(.35,.29),(.24,.22),(.20,.41),(0,.36)]
        else:profile +=[(.51,.14),(.30,.35),(0,.36)]
    return Polygon([(8+side*u*reach,h+(v-.48)*height) for u,v in profile]).buffer(0)

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box,LineString
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from pike_v15 import meshify,butt,DESIGNS as PIKE
    from halberd_v16 import BEAKS
    m=w.m;mid=m['id'];haft,reach,H,shape,twin,rear,R,motif,pattern,depth,theme=DESIGNS[mid]
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];h=haft/sy;r=reach/sx;H/=sy;idx=list(DESIGNS).index(mid)
    w.hilt=grip_center(m);w.katana_grip=[8,w.hilt,8]
    w.c('a25_haft',8,-.75,1,h+H*.35+.75,'wood',d=.8)
    w.c('p15_grip',8,.75/sy,1.2,9.5/sy,'binding',d=1)
    if haft>=40:w.c('p15_second_grip',8,15/sy,1.2,7/sy,'binding',d=1)
    for yy in (.1,10.7):w.c('a25_grip_ferrule',8,yy/sy,1.65,.55/sy,'trim',d=1.35)
    if haft>=40:
        for yy in (14.5,22.3):w.c('a25_grip_ferrule',8,yy/sy,1.65,.55/sy,'trim',d=1.35)
    for j in range(2+idx%3):
        yy=12+(haft-18)*(j+1)/(3+idx%3)
        if haft>=40 and 14<yy<23:continue
        w.c('a25_haft_band',8,yy/sy,1.7,.55/sy,'trim',d=1.4)
        if magical(m):w.c('a25_haft_sigil',8,(yy+.1)/sy,.5,.45/sy,'rune',z=7.25,d=.2)
    w.c('a25_butt_ferrule',8,-.5,1.8,1.5,'metal',d=1.4);butt(w,PIKE[mid][9])
    w.c('a25_pommel',8,-2.1,2.2,2.3,'engraved',d=2)
    for z in (6.92,9.08):w.c('a25_pommel_seal',8,-1.4,.8,.9,'rune' if magical(m) else 'trim',z=z,d=.25)
    w.c('a25_socket',8,h-H*.26,2.4,H*.62,'engraved',d=depth+1.0)
    for yy in (h-H*.25,h+H*.22):w.c('a25_socket_ring',8,yy,3,.6,'trim',d=depth+1.35)
    def plate(name,region,role='trim',dd=.35,z=8,grid=.5):
        voxel(w,'a25_'+name,region,role,dd,z=z,grid=grid)
        return w.meshes[-1]
    def line(name,points,wide=.4,role='trim',dd=.3,z=8):
        return plate(name,LineString(points).buffer(wide/2,cap_style=3,join_style=2),role,dd,z,.25)
    allcells=[];cuts_total=0
    for blade,side in enumerate((-1,1) if twin else (-1,)):
        rr=r*(1 if side<0 else (.89 if mid in ('glacial_crystal','vaporite','electrum','abyssite') else 1))
        outer=region_for(shape,rr,H,h,side);region=outer;cuts=0
        def carve(hole):
            nonlocal region,cuts
            if region.contains(hole.buffer(.65,join_style=2)):
                candidate=region.difference(hole)
                if candidate.geom_type=='Polygon':region=candidate;cuts+=1
        cx=8+side*rr*.53;cy=h+H*.07
        if pattern in ('slot','bridges','twin'):
            for j in range(2 if pattern!='slot' else 1):
                yy=cy+(j-.5)*H*.28 if pattern!='slot' else cy
                hh=H*(.09 if pattern!='slot' else .13)
                carve(box(cx-.65,yy-hh,cx+.65,yy+hh))
        elif pattern in ('eye','star'):
            size=min(2.25,rr*.15)
            marks=[(cx,cy+size*1.6),(cx+size,cy),(cx,cy-size*1.6),(cx-size,cy)]
            if pattern=='star':marks=[(cx,cy+size*1.7),(cx+.45,cy+.45),(cx+size*1.4,cy),(cx+.45,cy-.45),(cx,cy-size*1.7),(cx-.45,cy-.45),(cx-size*1.4,cy),(cx-.45,cy+.45)]
            carve(Polygon(marks))
        elif pattern=='glyph':
            for j in range(2):
                yy=cy+j*H*.16-H*.08
                carve(unary_union([box(cx+x*.5,yy+y*.5,cx+(x+1)*.5,yy+(y+1)*.5) for x,y in ((0,0),(0,1),(1,1))]))
        plate('blade_temp',region,'blade',1)
        cells=set(map(tuple,w.meshes.pop()['voxel_cells']))
        outcells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)*.5,(y+.5)*.5))}|cells
        rows={y:[x for x,yy in outcells if yy==y] for y in {y for x,y in outcells}}
        extreme={y:(min(xs) if side<0 else max(xs)) for y,xs in rows.items()}
        edge={(x,y) for x,y in cells if x==extreme[y] and abs((x+.5)*.5-8)>rr*.5}
        bevel={(x-side,y) for x,y in edge if (x-side,y) in cells}-edge
        body=cells-edge-bevel;dd=.9 if depth<2.2 else 1.1
        for tier,cs,thickness,role in [('body',body,dd,'crystal_blade' if m['gem'] else 'blade'),('bevel',bevel,.45,'blade'),('cutting',edge,.18,'glass' if m['gem'] else 'edge')]:
            assert cs,(mid,tier)
            extrude(w,f'a25_blade_{blade}_{tier}',cs,role,thickness)
            w.meshes[-1].update(axe_spec=dict(blade=blade,side=side,shape=shape,start=h-H*.48,length=H,width=rr,rim_rows=extreme),edge_tier=tier,translucent=role=='glass',light_emission=8 if magical(m) else 0,cutouts=cuts if tier=='body' else 0)
        heel={p for p in body if abs((p[0]+.5)*.5-8)<rr*.4 and abs((p[1]+.5)*.5-h)<H*.17}
        if heel:extrude(w,'a25_heel_relief',heel,'engraved',depth)
        # Thin square straps advance over the root without filling blade holes.
        for z in (7.4,8.6):
            for j in range(2):
                pts=[(8+side*.7,h+(j-.5)*H*.16),(8+side*rr*.28,h+(j-.5)*H*.2),(8+side*rr*.43,h+(j-.5)*H*.23)]
                line('blade_root_rib',pts,.4,'trim',.3,z)
                xx=8+side*rr*.32;yy=h+(j-.5)*H*.22
                w.c('a25_blade_rivet',xx,yy,.4,.4,'trim',z=z,d=.45)
        for sign in (-1,1):
            for t in (-1,1):
                w.c('a25_heel_rivet',8+side*rr*.25,h+t*H*.10,.55,.55,'trim',z=8+sign*(depth/2+.1),d=.3)
        allcells.append(cells);cuts_total+=cuts
    if not twin:
        plate('rear_'+rear,Polygon([(8+u*R/sx,h+v*(1.2+H*.025)) for u,v in BEAKS[rear]]),'metal',max(1.2,depth*.7))
        for z in (8-depth*.32,8+depth*.32):line('rear_inlay',[(8,h),(9.5,h+.5),(8+R/sx*.7,h+.1)],.3,'rune' if magical(m) else 'trim',.25,z)
    # Engraved central boss on both faces, framed by orthogonal armor plates.
    for sign in (-1,1):
        z=8+sign*(depth/2+.7)
        boss=Polygon([(8,h+2.8),(9.8,h+1.1),(9.8,h-1.1),(8,h-2.8),(6.2,h-1.1),(6.2,h+1.1)])
        plate('boss',boss,'trim',.6,z)
        jewel=Polygon([(8,h+1.8),(9,h),(8,h-1.8),(7,h)])
        if motif=='orbits':jewel=Polygon([(8,h+2),(8.5,h+.5),(10,h),(8.5,h-.5),(8,h-2),(7.5,h-.5),(6,h),(7.5,h+.5)])
        plate('boss_inset',jewel,'rune' if magical(m) else 'gem' if m['gem'] else 'engraved',.3,z+sign*.35)
    # Crown and rear ornament silhouettes, distinct from the cutting fan.
    top=h+H*.35
    if motif in ('rivets','rails','bastion','steps','shield'):
        for j in range(2+idx%2):w.c('a25_crown_'+motif,8+(j-.5)*.65,top-.5,.55,1.2+j*.35,'metal',d=depth+1)
    else:
        for side in (-1,1):
            start=(8+side*.65,h+H*.17)
            end=(8+side*(2.5+idx%3*.5),h+H*.43+1.5)
            line('crown_'+motif,[start,(8+side*2,top),end],.6,'trim',.8)
            if motif in ('horns','flames','roots','feathers','wings','crystals','fins'):
                plate('crown_prong',Polygon([(end[0]-side*.7,end[1]-.7),(end[0]+side*1.5,end[1]+1.5),(end[0]+side*.35,end[1]-.7)]),'crystal_blade' if m['gem'] else 'metal',.8)
    if m['gem']:
        for sign in (-1,1):
            z=8+sign*(depth*.35)
            plate('crystal_sprout',Polygon([(7.5,top-1),(7,top+1),(8.4,top+4),(9,top+1),(8.5,top-1)]),'crystal_blade',1.3,z)
            w.c('a25_crystal_collet',8,top-1.4,2,.7,'trim',z=z,d=1.6)
    if magical(m):
        for side in (-1,1):
            xx=8+side*1.8
            line('charm_chain',[(8+side*.5,h-H*.22),(xx,h-H*.30)],.3,'trim',.5)
            plate('charm',Polygon([(xx-.55,h-H*.29),(xx+.55,h-H*.29),(xx+.55,h-H*.44),(xx,h-H*.48),(xx-.55,h-H*.44)]),'rune',.35)
    meshify(w)
    for p in w.meshes:
        if p['name'].startswith('p15_'):p['name']='a25_'+p['name'][4:]
    w.axe_cells=allcells;w.axe_cutouts=cuts_total;w.war_axe_head_start=h-H*.48
    w.v2_role='v25_war_axe_'+shape+'_'+motif+'_'+str(idx)

def fit(w,display):
    import numpy as np
    sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length'];x,y,z=w.katana_grip
    grip=np.array([(x-8)*sx+w.shift[0],y*sy+w.shift[1]-8,z-8+w.shift[2]])
    def ry(a):
        a=math.radians(a);return np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]])
    def rz(a):
        a=math.radians(a);return np.array([[math.cos(a),-math.sin(a),0],[math.sin(a),math.cos(a),0],[0,0,1]])
    for view,va,angle,t,scale in [('thirdperson',55,10,[0,4,.5],.85),('firstperson',25,58 if DESIGNS[w.m['id']][0]>=40 else 43,[1.13,3.2,1.13],.68)]:
        original=ry(-90)@rz(va);rotation=ry(-90)@rz(angle)
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            native=np.array(t,dtype=float);native[0]*=sign
            result=native+scale*(original@np.array([-4.5,-4.5,0]))-scale*(rotation@grip);result[0]*=sign
            display[view+'_'+hand]={'rotation':[0,-90*sign,angle*sign],'translation':[round(float(q),5) for q in result],'scale':[scale]*3}

def paint(w,h,role,mat,face,frame,ident,part):
    from mace_v18 import paint as base
    from generate_weapons import mix,bright
    from PIL import Image
    palettes={'iron':{'metal':(96,106,119),'edge':(42,50,60),'trim':(169,177,189)},'lead':{'metal':(78,81,99),'trim':(137,144,163)},'brasanium':{'metal':(48,29,30),'trim':(177,122,57),'accent':(255,107,19)},'astralium':{'metal':(31,47,86),'trim':(183,202,227),'accent':(125,189,255)},'glacial_crystal':{'metal':(110,188,218),'trim':(172,207,227),'accent':(101,222,251)},'ethereal_crystal':{'metal':(225,221,210),'trim':(222,186,108),'accent':(198,140,247)}}
    if mat['id'] in palettes:mat=dict(mat,palette=dict(mat['palette'],**palettes[mat['id']]))
    name='m18_'+ident[4:];im=base(w,h,role,mat,face,frame,name,part)
    spec=part.get('axe_spec');p=mat['palette'];idx=list(DESIGNS).index(mat['id'])
    if spec:
        tier=part['edge_tier'];im=Image.new('RGBA',(w,h))
        tr=part['voxel_transform']
        for yy in range(h):
            for xx in range(w):
                c=mix(p['metal'],p['ivory'],.73 if tier=='cutting' else .28 if tier=='bevel' else .04)
                if tier=='body':
                    ax=(part['from'][0]+xx+.5-tr[2])/tr[0];ay=(part['to'][1]-yy-.5-tr[3])/tr[1]
                    u=abs(ax-8)/spec['width'];v=(ay-spec['start'])/spec['length']
                    if mat['gem']:c=mix(c,p['accent'],.25 if (xx//3+yy//4)%3 else .42)
                    if mat['id']=='bismuth':c=mix(c,[(204,140,188),(112,195,208),(217,180,99)][(xx//3+yy//3)%3],.4)
                    if mat['id']=='damascus_steel' and (xx+yy//2)%4==0:c=mix(c,p['edge'],.28)
                    if magical(mat) and (xx+yy//2+idx)%9==0:c=mix(c,p['accent'],.3+.25*math.sin((frame+yy*.1)*math.pi/8)**2)
                    rim=spec['rim_rows'].get(math.floor(ay*2))
                    if rim is not None:
                        inward=(((rim+.5)*.5)-ax)*spec['side']
                        if 1.3<inward<2:c=mix(c,p['trim'],.58 if magical(mat) else .33)
                    if .18<u<.77 and (abs(v-(.60+.23*u))<.022 or abs(v-(.38-.22*u))<.022):c=mix(c,p['trim'],.66)
                    marks={(0,0),(1,0),(0,1),(0,2),(1,2),(1,3)}
                    if .32<u<.78 and .32<v<.68 and (math.floor(ax)%5,math.floor(ay+idx)%7) in marks:c=mix(p['accent'] if magical(mat) else p['edge'],p['ivory'],.25+.15*math.sin(frame*math.pi/8)**2)
                tone={'north':1,'south':.93,'east':.80,'west':.90,'up':1.08,'down':.65}[face]
                im.putpixel((xx,yy),(*bright(c,tone),228 if role=='glass' else 255))
    elif ident.startswith('a25_heel_relief'):
        for yy in range(h):
            for xx in range(w):
                c=mix(p['metal'],p['edge'],.20)
                if xx in (0,w-1) or yy in (0,h-1):c=mix(c,p['trim'],.65)
                if magical(mat) and (xx+yy+frame)%11==0:c=mix(c,p['accent'],.45)
                im.putpixel((xx,yy),(*c,255))
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if part['name'].startswith(('a25_blade','a25_boss','a25_rear','a25_crown','a25_crystal','a25_heel')):
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular
