"""V23: three real blades, long Minecraft shafts and material-specific crowns.

Units are physical before the existing material scale; voxel extrusions keep
the stepped silhouettes, holes and cutting rims orthogonal on every face.
"""
import math
from greatsword_v9 import magical

# shaft, main blade, half-spread, width, side length ratio, blade outline,
# rear crown, outward bend, theme. Each material is authored independently.
DESIGNS={
 'tin':(46,18,5,2.5,.76,'spear','rivets',.1,'Forquilha do artesão'),
 'lead':(48,22,6,4.5,.80,'shoulder','bastion',.15,'Fortaleza de chumbo'),
 'zinc':(47,20,5.5,2.75,.86,'cathedral','rails',.25,'Canais galvanizados'),
 'silver':(51,24,6,2.75,.83,'needle','moon',.8,'Três luas de prata'),
 'nickel':(49,21,5.75,3,.91,'taper','rails',.15,'Arcos acetinados'),
 'cobalt':(53,25,6.5,3.25,.80,'saber','feathers',.65,'Garras da águia'),
 'titanium':(54,26,5.25,2.5,.88,'needle','rails',.25,'Agulhas da vanguarda'),
 'platinum':(51,24.5,6.75,3.5,.82,'diamond','royal',.5,'Coroa palaciana'),
 'brasanium':(57,30,8,4.5,.87,'fang','dragon',1.4,'Mandíbula da fornalha'),
 'umbralium':(55,28,7,3.5,.79,'hook','moon',1.2,'Crescente oculto'),
 'tungsten':(56,27,7.5,5,.88,'shoulder','bastion',.35,'Bastião das profundezas'),
 'astralium':(61,34,8,3.75,.84,'diamond','orbit',.9,'Cometas de navegação'),
 'chromium':(50,22.5,5.5,2.5,.90,'taper','rails',.2,'Lanças espelhadas'),
 'bismuth':(52,25,7,4,.78,'terrace','terraces',.4,'Coroa de terraços'),
 'orichalcum':(56,29,7.75,4,.86,'wave','tide',1.1,'Soberano das marés'),
 'mithril':(58,31,6.75,2.75,.85,'leaf','feathers',.9,'Plumas do inverno'),
 'adamantite':(59,30,8.25,4.75,.90,'tooth','dragon',.6,'Garras da sentinela'),
 'luminium':(55,27,7,3.25,.83,'leaf','roots',1,'Ramos luminosos'),
 'ignite':(60,33,8.75,4.75,.88,'flame','dragon',1.6,'Três chamas de obsidiana'),
 'glacite':(59,32,7.5,3.75,.86,'prism','crystal',.6,'Coroa da geada'),
 'umbrite':(58,31,7.75,3.5,.80,'broken','eclipse',1.5,'Três sombras do exílio'),
 'solarite':(58,30,8,4,.82,'radiant','sun',.8,'Raios da aurora'),
 'fulgurite':(59,31.5,7,3,.90,'lightning','storm',.65,'Relâmpagos violetas'),
 'abyssite':(60,32,8.25,4.25,.89,'wave','tide',1.4,'Presas do oceano escuro'),
 'resolvite':(56,28,7.25,4.25,.91,'cathedral','bastion',.35,'Fortaleza da vontade'),
 'couragite':(55,27.5,7.5,4,.85,'spear','royal',.75,'Insígnia do leão'),
 'furorite':(60,34,9,5.25,.85,'tooth','dragon',1.7,'Três presas carmesins'),
 'esperite':(57,29,7.25,3.5,.87,'leaf','roots',1.1,'Galhos da esperança'),
 'gold':(48,21,6.25,3.25,.78,'radiant','sun',.4,'Tridente votivo'),
 'copper':(47,20.5,5.75,3,.84,'leaf','roots',.4,'Folhas de cobre'),
 'iron':(50,22,5.75,3.25,.81,'spear','rivets',.2,'Tridente do ferreiro'),
 'bronze':(51,23,6.75,3.75,.88,'shoulder','tide',.65,'Relíquia do templo submerso'),
 'brass':(50,23.5,6.5,3.5,.85,'cathedral','royal',.3,'Lanterna de latão'),
 'electrum':(54,26,7.25,3.75,.83,'diamond','orbit',.55,'Aliança de duas coroas'),
 'steel':(54,25.5,6.5,3.25,.89,'taper','rails',.4,'Coroa do cavaleiro'),
 'nickel_steel':(57,28.5,7.5,4.5,.91,'cathedral','bastion',.25,'Arcos reforçados'),
 'tungsten_carbide':(62,34,9,5.5,.88,'terrace','bastion',.4,'Portão de cerco'),
 'aurorite':(63,35,8.5,3.75,.87,'diamond','orbit',1,'Coroa boreal'),
 'stainless_steel':(53,25,5.75,2.75,.92,'needle','feathers',.3,'Plumas polidas'),
 'damascus_steel':(56,27,7,3.5,.86,'saber','moon',.9,'Ondas de aço dobrado'),
 'vaporite':(62,34.5,8,4.25,.84,'wave','crystal',1.2,'Maré de duas estações'),
 'eclipsite':(63,35,8.25,4,.81,'hook','eclipse',1.4,'Coroa do eclipse'),
 'tempestite':(64,36,8.5,3.5,.91,'lightning','storm',1,'Soberano da tormenta'),
 'jade':(52,24.5,6.75,3.5,.84,'leaf','roots',.75,'Lótus de jade'),
 'ruby':(55,28,7.5,4.25,.82,'diamond','royal',.7,'Coroa de rubis'),
 'sapphire':(56,29.5,8,3.75,.89,'wave','tide',1.15,'Soberano de safira'),
 'topaz':(54,26.5,7,3.5,.80,'radiant','sun',.55,'Raios de âmbar'),
 'emerald':(56,28.5,7.75,4,.87,'terrace','roots',.9,'Jardim esmeralda'),
 'amethyst':(55,28,7.5,4.5,.85,'geode','crystal',.65,'Coroa do geodo'),
 'quartz':(52,25.5,6.5,3.25,.90,'prism','crystal',.4,'Três prismas leitosos'),
 'ethereal_crystal':(65,36,8.5,3.25,.86,'seraph','seraph',1.1,'Coroa do serafim'),
 'blood_crystal':(63,35,9.25,5,.88,'fang','dragon',1.8,'Mandíbula dracônica'),
 'void_crystal':(65,36.5,8.75,3.75,.80,'broken','eclipse',1.6,'Três fendas do vazio'),
 'solar_crystal':(61,33,9,4.75,.85,'radiant','sun',.9,'Coroa imperial'),
 'glacial_crystal':(64,35.5,8.5,4.25,.90,'prism','crystal',.8,'Presas do inverno eterno'),
 'spirit_crystal':(63,34,8,3.75,.83,'cathedral','ritual',.7,'Portão das três almas'),
}

def grip_center(m):return DESIGNS[m['id']][0]*.36/(.8+.2*m['length'])

def hilt_profile(mid):
    from pike_v15 import hilt_profile as profile
    return profile(mid)

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box,LineString
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude,outline
    from pike_v15 import butt,meshify,DESIGNS as PIKE
    m=w.m;mid=m['id'];d=DESIGNS[mid];shaft,L,spread,width,ratio,shape,crown,bend,theme=d
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];h=shaft/sy;L/=sy;spread=spread*1.15/sx;width=width*1.3/sx
    idx=list(DESIGNS).index(mid);g=grip_center(m);w.hilt=g;w.katana_grip=[8,g,8]
    voxel(w,'t23_haft',box(7.5,-.75,8.5,h+1),'wood',.8,grid=.5)
    # Retain the approved flat glaive wrap; meshify preserves its exact width.
    w.c('p15_grip',8,g-4.75,1.2,9.5,'binding',d=1)
    w.c('p15_second_grip',8,g+7.5,1.2,5,'binding',d=1)
    for y in (g-5.4,g+4.8,g+7,g+12.6):w.c('t23_grip_ferrule',8,y,1.65,.5,'trim',d=1.3)
    for j in range(3+idx%3):
        y=3+(h-8)*(j+1)/(4+idx%3)
        if abs(y-g)<6 or g+6.5<y<g+13.5:continue
        w.c('t23_haft_band',8,y,1.75,.5,'trim',d=1.35)
        if magical(m):w.c('t23_haft_sigil',8,y+.15,.5,.45,'rune',z=7.28,d=.2)
    w.c('t23_butt_ferrule',8,-.5,1.8,1.5,'metal',d=1.4);butt(w,PIKE[mid][9])
    w.c('t23_socket',8,h-5,2,7,'engraved',d=1.6)
    for z in (7.1,8.9):
        w.c('t23_socket_langet',8,h-8,.6,9,'metal',z=z,d=.25)
        for y in (h-6,h-3):w.c('t23_socket_rivet',8,y,.4,.4,'trim',z=z-.12 if z<8 else z+.12,d=.22)
    def poly(name,points,role='trim',depth=1.1,z=8,grid=.5):
        region=Polygon(points)
        voxel(w,'t23_'+name,region,role,depth,z=z,grid=grid)
        return w.meshes[-1]
    def line(name,points,wide=.55,role='trim',depth=1.1,z=8):
        region=LineString(points).buffer(wide/2,join_style=2,cap_style=3)
        voxel(w,'t23_'+name,region,role,depth,z=z,grid=.25)
        return w.meshes[-1]
    # An open U-shaped yoke supports all three independent blades.
    line('yoke',[(8-spread,h+3),(8-spread,h),(8,h-2),(8+spread,h),(8+spread,h+3)],1.25,'engraved',1.5)
    allcells=[];cuts_total=0;depth=.8 if width<3.6 else .95
    for tine,side in enumerate((0,-1,1)):
        length=L if side==0 else L*ratio
        rootx=8+side*spread;start=h if side==0 else h+.5
        points=[]
        for x,y in outline(shape,width*(1 if side==0 else .83),length):
            t=y/length;curve=0 if side==0 else side*((bend/sx)*math.sin(t*math.pi*.86)+spread*.15*t)
            points.append((rootx+x-8+curve,start+y))
        outer=Polygon(points);region=outer;cuts=0
        # True square windows and small glyph-like cutouts, never painted holes.
        if width>=3.2:
            for j in range(1+idx%2):
                yy=start+length*(.28+j*.16);xx=rootx+(side*bend/sx*math.sin((yy-start)/length*math.pi*.86) if side else 0)
                hole=box(xx-.28,yy,xx+.28,yy+1.4+(idx%3)*.35)
                if region.contains(hole.buffer(.6,join_style=2)):
                    candidate=region.difference(hole)
                    if candidate.geom_type=='Polygon':region=candidate;cuts+=1
        voxel(w,'t23_tine_temp',region,'blade',depth,grid=.5)
        cells=set(map(tuple,w.meshes.pop()['voxel_cells']))
        # A spear tip terminates with one cell and a small square elbow.
        tipx=points[max(range(len(points)),key=lambda j:points[j][1])][0]
        top=max(y for x,y in cells);tx=min((x for x,y in cells if y==top),key=lambda x:abs((x+.5)*.5-tipx))
        cells={p for p in cells if p[1]!=top or p[0]==tx};cells.add((tx,top-1))
        outcells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)*.5,(y+.5)*.5))}|cells
        edge={p for p in cells if p[1]*.5>start+1 and ((p[0]-1,p[1]) not in outcells or (p[0]+1,p[1]) not in outcells)}
        bevel={q for x,y in edge for q in ((x-1,y),(x+1,y)) if q in cells}-edge
        body=cells-edge-bevel
        spec=dict(start=start,length=length,width=width,shape=shape,tine=tine,root=rootx,pattern=crown)
        for tier,cs,dd,role in [('body',body,depth,'crystal_blade' if m['gem'] else 'blade'),('bevel',bevel,.45,'blade'),('cutting',edge,.18,'glass' if m['gem'] else 'edge')]:
            if not cs:continue
            extrude(w,f't23_tine_{tine}_{tier}',cs,role,dd)
            w.meshes[-1].update(trident_spec=spec,edge_tier=tier,translucent=role=='glass',light_emission=8 if magical(m) else 0,cutouts=cuts if tier=='body' else 0)
        allcells.append(cells);cuts_total+=cuts
        # A slim ridge follows the blade rather than covering the cutting rim.
        for z in (8-depth/2-.08,8+depth/2+.08):
            length_ridge=length*.25
            line('blade_root_ridge',[(rootx,start+.5),(rootx+side*bend*.3,start+length_ridge)],.3,'trim',.18,z)
    # Each rear crown lives behind the three blades; front and back face inlays
    # remain distinct from the thin cutting surfaces.
    z=8.95;rear_count=0
    for side in (-1,1):
        root=(8+side*.65,h-2)
        span=spread*(.78 if crown in ('rivets','rails') else 1.32)
        rise=4+(idx%4)*.75
        if crown in ('dragon','eclipse','moon','tide'):
            points=[root,(8+side*span*.5,h-3.5),(8+side*span,h-1),(8+side*(span+1.5),h+3),(8+side*span,h+1),(8+side*span*.62,h-1.5),(8+side*.7,h-.6)]
            poly('rear_hook_'+crown,points,'metal',.75,z);rear_count+=1
            line('rear_hook_inlay',[(8+side*1.2,h-1.8),(8+side*span*.65,h-2),(8+side*span,h+.5)],.3,'rune' if magical(m) else 'trim',.18,z+.48)
        elif crown in ('seraph','feathers','roots','crystal','storm'):
            for j in range(3 if crown in ('seraph','crystal') else 2):
                x=8+side*(span*(.55+j*.21));yy=h+(3-j*2.5)
                leaf=Polygon([root,(x-side*.85,yy+1),(x+side*.3,yy+rise),(x+side*1.1,yy+.3)]).buffer(0)
                hole=Polygon([(8+side*1.6,h-1.2),(x-side*.4,yy),(x+side*.3,yy+1.4)])
                if crown in ('seraph','feathers','roots') and leaf.contains(hole.buffer(.35)):leaf=leaf.difference(hole)
                rib=LineString([root,(x,yy+rise-1)]).buffer(.35,cap_style=3,join_style=2)
                leaf=unary_union([leaf,rib])
                voxel(w,'t23_rear_vane_'+crown,leaf,'crystal_blade' if crown=='crystal' and m['gem'] else 'metal',.65,z=z+j*.3,grid=.5);rear_count+=1
                line('rear_vane_vein',[root,(x,yy+rise-1)],.35,'rune' if magical(m) else 'trim',.2,z+.35+j*.3)
                # Root pins tie the layered rear vanes together in depth.
                w.c('t23_vane_root_pin',root[0],root[1],.6,.75,'trim',z=9.25,d=1.6)
        else:
            points=[root,(8+side*span,h-1),(8+side*span,h+rise),(8+side*(span-.8),h+rise),(8+side*(span-.8),h),(8+side*.7,h-.3)]
            poly('rear_arch_'+crown,points,'engraved',.8,z);rear_count+=1
            for j in range(2+idx%3):
                xx=8+side*(1.5+j*(span-1.5)/(2+idx%3));yy=h-2+(xx-8)*side/span
                w.c('t23_rear_rivet',xx,yy,.4,.4,'trim',z=z+.5,d=.22)
        # Structural depth brace ties the rear assembly to the yoke.
        w.c('t23_rear_depth_brace',8+side*.6,h-2.3,.55,2.3,'metal',z=8.6,d=1.7)
    # Medallion setting with an inset jewel, and short diagonal scroll supports.
    poly('crown_medallion',[(8,h-3),(6.5,h-1.5),(6.5,h+.5),(8,h+2),(9.5,h+.5),(9.5,h-1.5)],'trim',1.8)
    for zz in (6.98,9.02):
        poly('crown_jewel',[(8,h-2.1),(7.2,h-1),(8,h+.3),(8.8,h-1)],'rune' if magical(m) else 'gem' if m['gem'] else 'engraved',.28,zz)
    if crown in ('orbit','sun','ritual'):
        for side in (-1,1):
            line('rear_orbit',[(8+side*.8,h-1),(8+side*spread*.6,h-4),(8+side*(spread+1),h-1),(8+side*spread*.7,h+3)],.5,'trim',.65,9.4)
            if crown=='sun':
                for j in range(3):
                    x=8+side*(spread*.5+j*1.25)
                    poly('rear_ray',[(x,h-2),(x+side*.8,h-4-j*.5),(x+side*.9,h-1)],'metal',.55,9.4)
            rear_count+=1
    if m['gem']:
        # Three faceted sprouts on the back and sides, with collets; no
        # unsupported floating pieces or thick opaque cutting surfaces.
        for side,zz in [(-1,9.4),(1,9.4),(0,10.0)]:
            xx=8+side*spread*.55;yy=h-1.2
            line('crystal_sprout_stem',[(8,h-1),(xx,yy)],.6,'trim',1,9)
            poly('rear_crystal_sprout',[(xx-.55,yy-1),(xx-.85,yy+.7),(xx+side*.7,yy+4),(xx+.85,yy+.7),(xx+.55,yy-1)],'crystal_blade',.9,zz)
            w.c('t23_crystal_collet',xx,yy-1.1,1.4,.65,'trim',z=zz,d=1.1)
    # Supported charms and engraved pennants echo the rear crown. Their lower
    # ends remain above the secondary hand wrap on the shortest shaft.
    if magical(m) or crown in ('royal','tide','ritual'):
        for side in (-1,1):
            x=8+side*(2.5+idx%3*.5)
            line('charm_chain',[(8+side,h-2),(x,h-4),(x,h-6)],.3,'trim',.4,7.7)
            poly('charm_plate',[(x-.8,h-5.8),(x+.8,h-5.8),(x+.8,h-9),(x,h-10),(x-.8,h-9)],'binding',.35,7.7)
            line('charm_glyph',[(x-.3,h-7),(x+.3,h-7),(x,h-7),(x,h-8.6)],.25,'rune' if magical(m) else 'trim',.15,7.45)
    # Distinct pommel seal on the reverse of the butt fitting.
    if magical(m) or m['gem']:
        poly('butt_crest',[(8,-.3),(6.7,-1.5),(8,-4.5-idx%3*.25),(9.3,-1.5)],'metal',1.1)
        poly('butt_jewel',[(8,-1),(7.5,-1.7),(8,-2.6),(8.5,-1.7)],'rune' if magical(m) else 'gem',.2,7.35)
    meshify(w)
    for p in w.meshes:
        if p['name'].startswith('p15_'):p['name']='t23_'+p['name'][4:]
    w.trident_cells=allcells;w.trident_rear_count=rear_count;w.trident_cuts=cuts_total
    w.v2_role='v23_trident_'+shape+'_'+crown+'_'+str(idx)

def fit(w,display):
    from pike_v15 import fit as pole_fit
    pole_fit(w,display)

def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base
    from pike_v15 import paint as pole_paint
    from generate_weapons import mix,bright
    from PIL import Image
    if ident=='t23_haft':return pole_paint(w,h,role,mat,face,frame,'p15_haft',part)
    spec=part.get('trident_spec')
    if spec:
        palette=mat['palette'];tier=part['edge_tier'];im=Image.new('RGBA',(w,h));idx=list(DESIGNS).index(mat['id'])
        for y in range(h):
            for x in range(w):
                c=palette['metal'];tone=1
                if tier=='cutting':c=mix(c,palette['ivory'],.75)
                elif tier=='bevel':c=mix(c,palette['ivory'],.25)
                else:
                    if mat['gem']:c=mix(c,palette['accent'],.25 if (x//3+y//4+idx)%3 else .4)
                    elif mat['id']=='damascus_steel' and (x//2+y//3)%3==0:c=mix(c,palette['edge'],.24)
                    elif mat['id']=='bismuth':c=mix(c,[(208,143,190),(108,197,209),(215,181,99)][(x//3+y//3)%3],.35)
                    if magical(mat) and (x+y//2+idx)%9==0:c=mix(c,palette['accent'],.3+.2*math.sin((frame+y*.1)*math.pi/8)**2)
                tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
                im.putpixel((x,y),(*bright(c,tone),228 if role=='glass' else 255))
        return im
    name='g9_grip' if ident in ('t23_grip','t23_second_grip') else 'g9_'+ident[4:]
    return base(w,h,role,mat,face,frame,name,part,hilt_profile(mat['id']))

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec=part.get('trident_spec',{})))
