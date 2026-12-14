"""V26 twinblades: two opposed voxel blades and a clear central grip."""
import math
from greatsword_v9 import magical

# Upper/lower blade length, central grip, width, upper/lower outlines,
# openwork, guard span, guard rise, theme. Dimensions are physical units.
DESIGNS={
 'tin':(25,23,16,4,'taper','needle','slot',7,1,'Duas pontas da oficina'),
 'lead':(32,29,20,8,'cleaver','slab','bridges',10,1.5,'Cutelos de contrapesos'),
 'zinc':(28,25,17,4.5,'spear','shoulder','glyph',8,2,'Forquilhas galvanizadas'),
 'silver':(32,30,19,5,'leaf','saber','eye',10,3,'Luas de prata'),
 'nickel':(29,28,18,5,'shoulder','taper','slot',9,1.5,'Duas faces acetinadas'),
 'cobalt':(35,31,20,5.5,'saber','needle','glyph',11,2.5,'Asas do falcão'),
 'titanium':(37,34,21,4.5,'needle','spear','slot',9,3,'Agulhas da vanguarda'),
 'platinum':(33,32,20,6,'diamond','leaf','eye',11,2,'Regalia de platina'),
 'brasanium':(42,39,24,10,'fang','flame','glyph',17,4,'Presas da fornalha'),
 'umbralium':(38,34,23,6.5,'hook','saber','eye',12,3.5,'Duas luas ocultas'),
 'tungsten':(42,38,24,9,'slab','cleaver','bridges',14,2,'Gumes de cerco'),
 'astralium':(48,43,26,9.5,'cathedral','needle','star',19,4,'Astrolábio gêmeo'),
 'chromium':(31,29,18,4.5,'needle','taper','slot',9,2,'Pontes espelhadas'),
 'bismuth':(33,30,20,7,'terrace','shoulder','slot',12,3,'Terraços iridescentes'),
 'orichalcum':(38,35,23,7,'wave','leaf','glyph',13,3,'Marés antigas'),
 'mithril':(40,36,23,5,'needle','saber','eye',12,3.5,'Penas do inverno'),
 'adamantite':(41,38,24,8.5,'tooth','fang','slot',14,4,'Dentes da sentinela'),
 'luminium':(34,32,21,6,'leaf','diamond','glyph',11,3,'Broto luminoso'),
 'ignite':(45,41,25,9,'flame','fang','bridges',15,4.5,'Duas crateras'),
 'glacite':(43,40,25,7.5,'prism','needle','slot',14,4,'Presas da geada'),
 'umbrite':(42,37,24,7,'hook','broken','eye',14,4,'Garras do exílio'),
 'solarite':(40,37,24,7.5,'radiant','spear','eye',14,3.5,'Raios da aurora'),
 'fulgurite':(41,35,23,6.5,'lightning','needle','glyph',12,4,'Duas descargas'),
 'abyssite':(44,38,25,8,'wave','hook','slot',14,3.5,'Barbatanas abissais'),
 'resolvite':(38,36,23,7.5,'shoulder','slab','bridges',13,2.5,'Portões da vontade'),
 'couragite':(37,34,22,7,'diamond','spear','glyph',13,3,'Asas do leão'),
 'furorite':(46,40,26,10,'tooth','executioner','slot',16,4.5,'Presas carmesins'),
 'esperite':(39,35,23,6.5,'leaf','wave','glyph',13,3.5,'Ramos da esperança'),
 'gold':(28,25,18,5.5,'diamond','radiant','eye',10,2,'Duas luzes votivas'),
 'copper':(26,24,16,5,'leaf','taper','slot',8,1.5,'Folhas de cobre'),
 'iron':(29,27,18,5,'taper','shoulder','longslot',9,1,'Cruz do ferreiro'),
 'bronze':(31,28,19,6,'leaf','spear','glyph',10,2.5,'Lâminas do templo'),
 'brass':(30,27,18,5.5,'spear','diamond','eye',10.5,2,'Janelas de latão'),
 'electrum':(34,30,21,6,'radiant','leaf','slot',11,3,'Duas ligas'),
 'steel':(35,32,20,6,'shoulder','spear','longslot',11,2.5,'Asas do cavaleiro'),
 'nickel_steel':(39,35,22,7.5,'slab','shoulder','bridges',12,2,'Gumes reforçados'),
 'tungsten_carbide':(47,42,26,10.5,'terrace','slab','bridges',16,3,'Monólitos opostos'),
 'aurorite':(49,45,27,7.5,'cathedral','radiant','star',16,4.5,'Auroras gêmeas'),
 'stainless_steel':(34,31,20,5,'spear','needle','slot',10,1.5,'Agulhas polidas'),
 'damascus_steel':(36,33,21,6,'shoulder','wave','glyph',12,3,'Ondas de aço dobrado'),
 'vaporite':(46,40,26,8,'flame','prism','slot',15,4,'Duas estações'),
 'eclipsite':(44,39,25,8,'hook','radiant','eye',16,4.5,'Sol e sombra'),
 'tempestite':(48,41,26,7,'lightning','wave','glyph',15,4.5,'Gumes da tormenta'),
 'jade':(31,28,20,6,'leaf','saber','eye',11,3,'Ramos de jade'),
 'ruby':(35,32,21,7,'diamond','fang','eye',12,3,'Corações coroados'),
 'sapphire':(37,34,22,6.5,'wave','spear','slot',12,3.5,'Duas marés reais'),
 'topaz':(34,30,20,6.5,'spear','diamond','glyph',11,2.5,'Asas de âmbar'),
 'emerald':(36,33,22,7,'terrace','leaf','slot',13,3.5,'Terraços da floresta'),
 'amethyst':(33,31,21,7.5,'geode','prism','glyph',12,3.5,'Geodos violetas'),
 'quartz':(30,28,20,6,'prism','spear','slot',10,3,'Prismas leitosos'),
 'ethereal_crystal':(50,45,28,10,'seraph','cathedral','star',21,4.5,'Asas do serafim'),
 'blood_crystal':(46,41,27,10,'executioner','fang','glyph',17,5,'Mandíbulas dracônicas'),
 'void_crystal':(45,39,26,7.5,'broken','hook','eye',15,4.5,'Órbitas fraturadas'),
 'solar_crystal':(43,39,25,9,'radiant','diamond','star',15,4,'Sóis imperiais'),
 'glacial_crystal':(48,44,27,11,'prism','geode','slot',20,4.5,'Prismas do inverno eterno'),
 'spirit_crystal':(47,42,26,8,'cathedral','saber','glyph',16,3.5,'Portões das almas'),
}

def build(w):
    from weapon_mesh import Polygon
    from shapely.geometry import box,LineString
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import outline,extrude
    from greatsword_hilts_v10 import HILTS,build_guard
    from pike_v15 import meshify
    m=w.m;mid=m['id'];L,l,H,W,shape,second,pattern,span,rise,theme=DESIGNS[mid]
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];h=H/sy;idx=list(DESIGNS).index(mid)
    w.hilt=h/2;w.katana_grip=[8,h/2,8]
    w.c('d26_tang',8,-.8,1,h+1.6,'wood',d=.8)
    w.c('p15_grip',8,.6,1.2,h-1.2,'binding',d=1)
    # Ferrules and lower wrapping braces remain far outside the central palm.
    for yy in (.1,h-.65):w.c('d26_ferrule',8,yy,1.7,.6,'trim',d=1.4)
    for j in range(1+idx%2):
        for yy in (1.3+j*.7,h-1.7-j*.7):w.c('d26_wrap_brace',8,yy,1.45,.25,'trim',d=1.2)
    allcells=[];holes=0
    profile=list(HILTS[mid]);profile[2]=span/sx;profile[3]=rise/sy
    for blade,(length,kind,sign,offset) in enumerate(((L,shape,1,h),(l,second,-1,0))):
        start=1.5;length/=sy;width=W/sx*(1 if blade==0 else (.94 if idx%3 else 1.04))
        def xy(x,y):return (8+sign*(x-8),offset+sign*y)
        # Both end guards face away from the hand. Their arms use square strokes.
        nb=len(w.boxes);nm=len(w.meshes);local=list(profile)
        local[2]*=1 if blade==0 else .92;local[3]*=1 if blade==0 else .85
        build_guard(w,0,width,local)
        for b in w.boxes[nb:]:
            a,bottom,z=b['from'];b2,top,Z=b['to'];pts=[xy(a,bottom),xy(b2,top)]
            b['from']=[min(p[0] for p in pts),min(p[1] for p in pts),z];b['to']=[max(p[0] for p in pts),max(p[1] for p in pts),Z]
            b['name']='d26_'+str(blade)+'_'+b['name'][3:]
        for p in w.meshes[nm:]:
            # Upper guard is translated by the final material-scaled grip.
            # Record this separately so voxel contact checks retain exact cells.
            for f in p['surfaces']:
                for v in f['vertices']:v[0],v[1]=xy(v[0],v[1])
            pts=[xy(p['from'][0],p['from'][1]),xy(p['to'][0],p['to'][1])]
            p['from'][:2]=[min(q[i] for q in pts) for i in (0,1)];p['to'][:2]=[max(q[i] for q in pts) for i in (0,1)]
            if sign<0:p['voxel_cells']=sorted((int(16/p['voxel_grid'])-1-x,-1-y) for x,y in p['voxel_cells'])
            else:p['author_transform']=[1,1,0,offset]
            p['name']='d26_'+str(blade)+'_'+p['name'][3:]
        def ornament(name,points,role='trim',depth=.65,z=8):
            voxel(w,'d26_'+str(blade)+'_'+name,Polygon([xy(x,y) for x,y in points]),role,depth,z=z,grid=.25)
        def stroke(name,points,width=.55,role='trim',depth=1.1,z=8):
            voxel(w,'d26_'+str(blade)+'_'+name,LineString([xy(x,y) for x,y in points]).buffer(width/2,join_style=2,cap_style=3),role,depth,z=z,grid=.25)
        # Open frames and attached fins give the magical guards actual volume.
        family=local[1];half=local[2]/2
        if magical(m) or m['gem']:
            for side in (-1,1):
                if family in ('star','sun','eclipse','crescent','frame'):
                    stroke('orbit',[(8+side*.7,.5),(8+side*half*.72,.8),(8+side*half,3),(8+side*half*.67,5.4),(8+side*width*.30,5.4)],.65)
                    for z in (7.35,8.65):ornament('orbit_seal',[(8+side*half-.4,2.6),(8+side*half,3.5),(8+side*half+.4,2.6),(8+side*half,2)],'rune',.35,z)
                elif family in ('ice','crystal','wing'):
                    for j in range(3):
                        rootx=8+side*(.7+j*.8);tipx=8+side*(half*(.55+j*.17));rooty=.8+j*.45
                        ornament('feather' if family=='wing' else 'prism',[(rootx-side*.4,rooty),(rootx+side*.65,rooty-.2),(tipx,rooty+3.8+j*.9),(tipx-side*1.1,rooty+2.2)],'crystal_blade' if m['gem'] else 'metal',.85)
                        stroke('feather_vein',[(rootx,rooty),(tipx-side*.45,rooty+2.6+j*.6)],.3,'trim',1)
                elif family=='talon':
                    for j in range(2):
                        rootx=8+side*(1.1+j*1.1)
                        ornament('horn',[(rootx-side*.6,.2),(rootx+side*1.6,1.6),(8+side*(half*.7+j*.9),6+j),(rootx+side*.8,2.3)],'metal',1.2)
                        stroke('ember_seam',[(rootx,.5),(rootx+side*.7,2),(8+side*(half*.7+j*.9),5+j)],.35,'rune',1.3)
                elif family in ('roots','leaf','tide','lightning','duality','torii'):
                    stroke('graft',[(8+side*.6,.5),(8+side*half*.5,2),(8+side*half*.7,4),(8+side*half*.5,6.5)],.65,'trim',1.1)
                    stroke('graft_twig',[(8+side*half*.6,3),(8+side*half*.95,4.5)],.45,'crystal_blade' if m['gem'] else 'metal',1.1)
            for signz in (-1,1):
                ornament('root_boss',[(6.5,1.8),(8,.2),(9.5,1.8),(8,3.8)],'trim',.6,8+signz*.85)
                ornament('root_gem',[(7.3,1.9),(8,1),(8.7,1.9),(8,3)],'rune' if magical(m) else 'gem',.3,8+signz*1.2)
        localouter=Polygon([(x,start+y) for x,y in outline(kind,width,length)]).buffer(0)
        # A deliberate taper finishes the broad blades; no flat shelf at the tip.
        if kind in ('cleaver','slab','executioner'):
            yy=start+length*.82;cut=localouter.intersection(LineString([(-50,yy),(60,yy)]));a,_,b,_=cut.bounds
            tipx=8+(.22*width if kind=='executioner' else -.08*width)
            localouter=unary_union([localouter.intersection(box(-50,-50,60,yy)),Polygon([(a,yy),(b,yy),(tipx,start+length)])]).buffer(0)
        region=localouter;cutouts=0
        def carve(hole):
            nonlocal region,cutouts
            if region.contains(hole.buffer(.65,join_style=2)):
                result=region.difference(hole)
                if result.geom_type=='Polygon':region=result;cutouts+=1
        if pattern in ('slot','longslot','bridges'):
            if pattern=='longslot':carve(box(7.5,start+length*.18,8.5,start+length*.72))
            else:
                for j in range(2 if pattern=='bridges' else 1):
                    yy=start+length*(.27+j*.28);carve(box(7.4,yy,8.6,yy+length*(.13 if pattern=='bridges' else .22)))
        elif pattern in ('eye','star'):
            for frac in ((.30,.62) if pattern=='star' else (.37,)):
                yy=start+length*frac;r=min(width*.18,1.3)
                pts=[(8,yy+r*1.6),(8+r,yy),(8,yy-r*1.6),(8-r,yy)]
                if pattern=='star':pts=[(8,yy+r*1.8),(8+.4,yy+.4),(8+r*1.3,yy),(8+.4,yy-.4),(8,yy-r*1.8),(7.6,yy-.4),(8-r*1.3,yy),(7.6,yy+.4)]
                carve(Polygon(pts))
        else:
            for j in range(2):
                yy=start+length*(.25+j*.21)
                carve(unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in ((0,0),(0,1),(1,1),(1,2))]))
        outer=Polygon([xy(x,y) for x,y in localouter.exterior.coords])
        region=Polygon([xy(x,y) for x,y in region.exterior.coords],[[xy(x,y) for x,y in hole.coords] for hole in region.interiors])
        voxel(w,'d26_temp',region,'blade',1,grid=.5);cells=set(map(tuple,w.meshes.pop()['voxel_cells']))
        # Cutting stripes are the outermost cells per row, away from holes.
        rows={y:[x for x,yy in cells if yy==y] for y in {y for x,y in cells}}
        edge={(x,y) for y,xs in rows.items() for x in (min(xs),max(xs))}
        bevel={(x+dx,y) for x,y in edge for dx in (-1,1) if (x+dx,y) in cells}-edge
        body=cells-edge-bevel;dd=.85 if W<7 else 1.05
        for tier,cs,depth,role in [('body',body,dd,'crystal_blade' if m['gem'] else 'blade'),('bevel',bevel,.45,'blade'),('cutting',edge,.18,'glass' if m['gem'] else 'edge')]:
            assert cs,(mid,blade,tier)
            extrude(w,f'd26_blade_{blade}_{tier}',cs,role,depth)
            w.meshes[-1].update(twinblade_spec=dict(blade=blade,shape=kind,start=offset+sign*start,length=length,width=width,sign=sign,pattern=pattern),edge_tier=tier,translucent=role=='glass',light_emission=8 if magical(m) else 0,cutouts=cutouts if tier=='body' else 0)
        # Fine armor ribs and square settings climb the blade root, on both sides.
        for z in (7.45,8.55):
            for side in (-1,1):
                pts=[xy(8+side*.7,.8),xy(8+side*width*.29,3),xy(8+side*width*.23,5.5+idx%3*.5)]
                voxel(w,'d26_root_rib',LineString(pts).buffer(.25,cap_style=3,join_style=2),'trim',.3,z=z,grid=.25)
            x,y=xy(8,2.6)
            w.c('d26_root_setting',x,y-.45,1.2,.9,'trim',z=z,d=.4)
            w.c('d26_root_jewel',x,y-.25,.6,.5,'rune' if magical(m) else 'gem' if m['gem'] else 'engraved',z=z+(-.2 if z<8 else .2),d=.25)
        allcells.append(cells);holes+=cutouts
    meshify(w)
    for p in w.meshes:
        if p['name']=='p15_grip':p['name']='d26_grip'
    # A twinblade pivots around its central handle, including animations which
    # use the model origin. Do not inherit a sword's end-of-hilt origin.
    delta=8/sy-h/2
    for p in w.meshes:
        for f in p['surfaces']:
            for v in f['vertices']:v[1]+=delta
        p['from'][1]+=delta;p['to'][1]+=delta
        tr=list(p.get('author_transform',[1,1,0,0]));tr[3]+=delta;p['author_transform']=tr
    w.hilt=8/sy;w.katana_grip=[8,8/sy,8]
    w.twinblade_cells=allcells;w.twinblade_cutouts=holes;w.v2_role='v26_twinblade_'+shape+'_'+second+'_'+str(idx)

def fit(w,display):
    # ItemInHandLayer applies Rx(-90), Ry(180), then (+/-1,2,-10)/16.
    # The adult palm is (+/-1,8,0) in arm space, so item-space correction
    # (0,-2,+2)/16 places the central grip inside it. A vertical mesh needs
    # Rz(10) to match the long axis of vanilla's diagonal sword at Rz(55).
    # First-person presentation is retained independently.
    for view,angle,scale in [('thirdperson',10,.85),('firstperson',66,.68)]:
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            display[view+'_'+hand]={'rotation':[0,-90*sign,angle*sign],'translation':[0,-2,2] if view=='thirdperson' else [0,0,0],'scale':[scale]*3}

def paint(w,h,role,mat,face,frame,ident,part):
    from war_axe_v25 import paint as base
    from greatsword_hilts_v10 import grip_color,HILTS
    from generate_weapons import mix,bright
    from PIL import Image
    im=base(w,h,role,mat,face,frame,'a25_'+ident[4:],part)
    p=mat['palette'];idx=list(DESIGNS).index(mat['id']);spec=part.get('twinblade_spec')
    palettes={'iron':((96,106,119),(169,177,189)),'lead':((78,81,99),(137,144,163)),'brasanium':((48,29,30),(177,122,57)),'astralium':((31,47,86),(183,202,227)),'glacial_crystal':((110,188,218),(172,207,227)),'ethereal_crystal':((225,221,210),(222,186,108))}
    if mat['id'] in palettes:p=dict(p,metal=palettes[mat['id']][0],trim=palettes[mat['id']][1])
    if spec:
        im=Image.new('RGBA',(w,h));tier=part['edge_tier'];tr=part['voxel_transform']
        for yy in range(h):
            for xx in range(w):
                ax=(part['from'][0]+xx+.5-tr[2])/tr[0];ay=(part['to'][1]-yy-.5-tr[3])/tr[1]
                u=(ax-8)*spec['sign']/spec['width'];v=(ay-spec['start'])*spec['sign']/spec['length']
                c=mix(p['metal'],p['ivory'],.73 if tier=='cutting' else .28 if tier=='bevel' else .03)
                if tier=='body':
                    if abs(u)<.12:c=mix(c,p['edge'],.4)
                    if .23<abs(u)<.33:c=mix(c,p['trim'],.45)
                    if mat['gem']:c=mix(c,p['accent'],.28 if (xx//2+yy//5)%3 else .45)
                    if mat['id']=='bismuth':c=mix(c,[(204,140,188),(112,195,208),(217,180,99)][(xx//2+yy//4)%3],.4)
                    if mat['id']=='damascus_steel' and (xx+yy//2)%4==0:c=mix(c,p['edge'],.32)
                    if .18<v<.8 and abs(u)<.20 and (math.floor(ax)%3,math.floor(ay+idx)%9) in {(0,0),(1,0),(0,1),(0,2),(1,2)}:c=mix(p['accent'] if magical(mat) else p['trim'],p['ivory'],.25)
                    if magical(mat) and abs(u)<.23 and (yy//2-frame)%13==0:c=mix(p['accent'],p['ivory'],.35)
                    if mat['id']=='vaporite':c=mix(c,(114,218,249) if u<0 else (241,119,187),.32)
                tone={'north':1,'south':.93,'east':.80,'west':.90,'up':1.08,'down':.65}[face]
                im.putpixel((xx,yy),(*bright(c,tone),228 if role=='glass' else 255))
    elif ident=='d26_grip':
        for yy in range(h):
            for xx in range(w):im.putpixel((xx,yy),(*grip_color(p,xx,yy,w,h,mat,face,HILTS[mat['id']]),255))
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if 'twinblade_spec' in part or 'guard' in part['name'] or 'root' in part['name']:
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular
