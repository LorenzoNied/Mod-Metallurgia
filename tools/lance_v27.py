"""Cavalry lances: tapered four-sided bodies, voxel vamplates and thin grips."""
import math
from greatsword_v9 import magical

# Forward point length, base width, depth, vamplate span, contour, openwork,
# guard theme and rear counterweight length. All are physical dimensions.
DESIGNS={
 'tin':(51,5,3.8,9,'taper','slot','rivets',9),
 'lead':(62,9,6.5,13,'bastion','bridges','bastion',12),
 'zinc':(55,5.5,4,10,'rail','glyph','fork',10),
 'silver':(61,6,4.2,12,'moon','eye','moon',11),
 'nickel':(58,6.5,4.8,11,'parallel','slot','rails',10),
 'cobalt':(66,6,4.5,13,'feather','glyph','wings',12),
 'titanium':(70,5,3.5,11,'needle','slot','fork',11),
 'platinum':(64,7,4.7,13,'royal','eye','crown',12),
 'brasanium':(79,9.5,6.4,18,'dragon','glyph','horns',15),
 'umbralium':(73,7,4.8,16,'moon','eye','moon',14),
 'tungsten':(80,10,7,17,'bastion','bridges','bastion',15),
 'astralium':(90,8,5,21,'astral','star','orbits',16),
 'chromium':(61,5.5,4,12,'needle','twin','rails',10),
 'bismuth':(67,8,5.5,15,'terrace','slot','steps',12),
 'orichalcum':(73,8,5.5,17,'tide','glyph','fins',14),
 'mithril':(78,6,4,16,'feather','eye','wings',13),
 'adamantite':(82,10,6.7,18,'dragon','twin','horns',15),
 'luminium':(67,7,4.6,15,'leaf','glyph','roots',12),
 'ignite':(86,10.5,7,19,'flame','bridges','flames',16),
 'glacite':(83,8,5.7,18,'prism','slot','crystals',15),
 'umbrite':(80,8,5.3,18,'shadow','eye','moon',15),
 'solarite':(78,9,6,18,'radiant','eye','rays',14),
 'fulgurite':(79,7,4.7,17,'bolt','glyph','bolts',14),
 'abyssite':(84,9.5,6,19,'tide','twin','fins',16),
 'resolvite':(75,9,6.5,17,'bastion','bridges','shield',14),
 'couragite':(73,8.5,5.7,17,'royal','glyph','crown',14),
 'furorite':(88,11,7,20,'fang','slot','horns',17),
 'esperite':(76,7.5,4.8,17,'leaf','glyph','roots',14),
 'gold':(57,6.5,4.5,12,'royal','eye','crown',10),
 'copper':(53,5.5,4,10,'leaf','slot','rivets',9),
 'iron':(59,6,4.6,11,'taper','slot','rivets',11),
 'bronze':(62,7,5,13,'tide','glyph','fins',11),
 'brass':(61,6.5,4.7,12.5,'rail','eye','lantern',11),
 'electrum':(68,7.5,5,15,'duality','twin','orbits',12),
 'steel':(69,7,5.2,14,'knight','slot','shield',12),
 'nickel_steel':(76,9,6.2,16,'parallel','bridges','rails',14),
 'tungsten_carbide':(94,12,8,21,'monolith','bridges','steps',18),
 'aurorite':(96,9,5.8,23,'astral','star','orbits',18),
 'stainless_steel':(67,6,4.4,13,'needle','twin','fork',11),
 'damascus_steel':(71,7.5,5.3,15,'tide','glyph','wings',13),
 'vaporite':(89,9,6.2,21,'duality','slot','crystals',16),
 'eclipsite':(87,9.5,6,22,'shadow','eye','moon',17),
 'tempestite':(93,8,5.4,22,'bolt','glyph','bolts',17),
 'jade':(63,7,5,14,'leaf','eye','roots',11),
 'ruby':(70,8,5.8,16,'royal','eye','crown',13),
 'sapphire':(74,7.5,5.5,17,'tide','slot','fins',13),
 'topaz':(68,7,5,15,'feather','glyph','wings',12),
 'emerald':(72,8,5.6,17,'terrace','slot','roots',13),
 'amethyst':(69,8.5,6,16,'geode','glyph','crystals',12),
 'quartz':(64,7,5,14,'prism','slot','crystals',11),
 'ethereal_crystal':(98,10,6.4,25,'seraph','star','wings',18),
 'blood_crystal':(90,11.5,7.6,23,'fang','glyph','horns',18),
 'void_crystal':(92,8.5,5.7,22,'shadow','eye','moon',17),
 'solar_crystal':(88,10,6.8,23,'radiant','star','rays',16),
 'glacial_crystal':(95,11,7,24,'prism','slot','crystals',18),
 'spirit_crystal':(91,9,5.8,22,'ritual','glyph','torii',17),
}

def build(w):
    from weapon_mesh import Polygon
    from shapely.geometry import box,LineString
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from pike_v15 import meshify
    m=w.m;mid=m['id'];L,W,D,span,shape,pattern,motif,rear=DESIGNS[mid]
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];idx=list(DESIGNS).index(mid)
    h=18/sy;length=L/sy;width=W/sx;span/=sx
    w.hilt=8/sy;w.katana_grip=[8,8/sy,8]
    w.c('l27_tang',8,-rear/sy,1,(rear+20)/sy,'wood',d=.8)
    w.c('p15_grip',8,2/sy,1.2,12/sy,'binding',d=1)
    for yy in (1.4,14):w.c('l27_grip_ferrule',8,yy/sy,1.65,.6/sy,'trim',d=1.35)
    for j in range(2+idx%3):
        yy=-rear+2+j*2
        w.c('l27_rear_band',8,yy/sy,1.7,.5/sy,'trim',d=1.4)
    # Individual lower counterweight, clear of the hand.
    by=(-rear+.7)/sy;pw=(2.5+idx%3*.4)/sx
    points=[(8-pw/2,by+1.2),(8-pw*.7,by),(8,by-3/sy),(8+pw*.7,by),(8+pw/2,by+1.2)]
    voxel(w,'l27_pommel_'+motif,points,'engraved',2,grid=.25)
    for z in (6.95,9.05):w.c('l27_pommel_seal',8,by-.2,.8,1,'rune' if magical(m) else 'gem' if m['gem'] else 'trim',z=z,d=.3)
    # Vamplate is a square stepped protective cup, broad in both X and Z.
    for j,(factor,depth) in enumerate(((.55,3),(.78,5),(1,7),(.83,5))):
        w.c('l27_vamplate_step',8,h+(-3+j*.8)/sy,span*factor,.85/sy,'trim' if j in (0,2) else 'metal',d=depth*(span*sx/16))
    w.c('l27_socket',8,h-.7/sy,width*.62,3/sy,'engraved',d=D*.8)
    def plate(name,points,role='trim',depth=.7,z=8):
        voxel(w,'l27_'+name,Polygon(points),role,depth,z=z,grid=.25)
    def line(name,points,wide=.6,role='trim',depth=1,z=8):
        voxel(w,'l27_'+name,LineString(points).buffer(wide/2,cap_style=3,join_style=2),role,depth,z=z,grid=.25)
    for side in (-1,1):
        xx=8+side*span*.36
        if motif in ('rivets','rails','bastion','steps','shield','fork','lantern','torii'):
            # Rails and square battlements rise from the guard, away from palm.
            line('guard_'+motif,[(8+side*.5,h),(xx,h),(xx,h+(2.5+idx%3*.5)/sy)],.8,'metal',1.5)
            if motif in ('fork','lantern','torii'):line('guard_window',[(xx,h),(xx+side*1.3,h+1),(xx+side*1.3,h+3),(xx,h+3),(xx,h)],.5,'trim',1.2)
            else:w.c('l27_guard_cap',xx,h+.6,1.5,1.2,'engraved',d=2)
        else:
            top=h+(10+idx%3)/sy
            if motif in ('orbits','moon','rays'):
                line('guard_orbit',[(8+side*.6,h),(xx,h+.6),(8+side*span*.53,h+3),(xx,top),(8+side*width*.30,top)],.65,'trim',1.3)
            elif motif in ('wings','crystals','horns','flames'):
                for j in range(3):
                    root=8+side*(.7+j*.8);tip=8+side*span*(.30+j*.09)
                    plate('guard_'+motif,[(root-side*.4,h),(root+side*.7,h-.2),(tip,top+j*.75),(tip-side*1.0,top-1.8)],'crystal_blade' if m['gem'] else 'metal',1.1)
                    line('guard_vein',[(root,h),(tip-side*.5,top-1+j*.7)],.35,'rune' if magical(m) else 'trim',1.3)
            else:
                line('guard_'+motif,[(8+side*.6,h),(xx,h+1.5),(8+side*span*.44,h+4),(xx,top)],.75,'trim',1.3)
                line('guard_twig',[(xx,h+2),(8+side*span*.54,h+3.5)],.45,'crystal_blade' if m['gem'] else 'metal',1.3)
        # Root ribs attach the blade to its handguard.
        for signz in (-1,1):
            z=8+signz*D*.35
            line('root_langet',[(8+side*.7,h-.5),(8+side*width*.27,h+3),(8+side*width*.23,h+7+idx%3)],.55,'trim',.45,z)
    # Taper profiles stay broad at the root and converge toward a single point.
    profiles={
      'taper':[1,.94,.72,.45,.20,.06], 'needle':[.75,.72,.57,.35,.16,.04],
      'bastion':[1,1,.82,.60,.32,.09], 'parallel':[.93,.93,.76,.52,.25,.07],
      'rail':[.85,1,.76,.47,.22,.06], 'moon':[.85,1,.73,.49,.24,.05],
      'royal':[.85,1,.80,.51,.22,.06], 'feather':[.82,1,.71,.43,.19,.04],
      'dragon':[1,1.13,.77,.51,.23,.05], 'fang':[1,1.17,.82,.56,.29,.07],
      'astral':[.92,1,.70,.44,.19,.04], 'terrace':[1,1,.75,.50,.25,.06],
      'monolith':[1.08,1.08,.88,.62,.34,.10], 'tide':[1,.91,.81,.47,.21,.05],
      'leaf':[.87,1,.76,.48,.20,.05], 'flame':[1,1.10,.73,.57,.24,.05],
      'prism':[1,1.12,.73,.52,.20,.05], 'shadow':[1,.84,.79,.46,.24,.04],
      'radiant':[1,1.12,.76,.49,.19,.05], 'bolt':[.95,1.08,.70,.54,.20,.05],
      'knight':[.95,1,.78,.47,.21,.05], 'duality':[1,1.08,.79,.46,.25,.05],
      'geode':[.9,1.12,.82,.49,.24,.06], 'seraph':[1,1.10,.75,.53,.22,.05],
      'ritual':[1,.98,.75,.47,.20,.04]}
    ts=[0,.10,.30,.60,.85,.97];factors=profiles[shape];pts=[]
    for side in (-1,1):
        rows=list(zip(ts,factors))
        if side>0:rows=rows[::-1]
        for t,f in rows:
            offset=(.20*math.sin(t*math.pi)*width if shape in ('moon','shadow','bolt') else 0)+.125*t
            xx=8+side*width*f/2+offset
            if shape in ('terrace','monolith','bastion') and pts and pts[-1][1]<h+length-1e-7:pts.append((xx,pts[-1][1]))
            pts.append((xx,h+t*length))
        if side<0:pts.append((8.125,h+length))
    outer=Polygon(pts).buffer(0);region=outer;cuts=0
    def carve(hole):
        nonlocal region,cuts
        if region.contains(hole.buffer(.7,join_style=2)):
            q=region.difference(hole)
            if q.geom_type=='Polygon':region=q;cuts+=1
    for j in range(2 if pattern in ('bridges','twin','glyph','star') else 1):
        yy=h+length*(.16+j*.22)
        if pattern in ('slot','bridges','twin'):carve(box(7.4,yy,8.6,yy+length*(.10 if pattern=='bridges' else .16)))
        elif pattern in ('star','eye'):
            r=min(1.3,width*.17);points=[(8,yy+r*1.6),(8+r,yy),(8,yy-r*1.6),(8-r,yy)]
            if pattern=='star':points=[(8,yy+r*1.8),(8+.4,yy+.4),(8+r*1.3,yy),(8+.4,yy-.4),(8,yy-r*1.8),(7.6,yy-.4),(8-r*1.3,yy),(7.6,yy+.4)]
            carve(Polygon(points))
        else:carve(unary_union([box(7.5+x*.5,yy+y*.5,8+x*.5,yy+(y+1)*.5) for x,y in ((0,0),(0,1),(1,1),(1,2))]))
    grid=.25
    voxel(w,'l27_temp',region,'blade',1,grid=grid);cells=set(map(tuple,w.meshes.pop()['voxel_cells']))
    rows={y:[x for x,yy in cells if yy==y] for y in {y for x,y in cells}}
    edge={(x,y) for y,xs in rows.items() for x in ((min(xs),max(xs)) if len(xs)>2 else (max(xs),))}
    bevel={(x+dx,y) for x,y in edge for dx in (-1,1) if len(rows[y])>=5 and (x+dx,y) in cells}-edge;core=cells-edge-bevel
    # Stepped Z depth creates a four-sided tapered body, not a flat spear sprite.
    for tier in range(6):
        cs={p for p in core if min(5,max(0,int((((p[1]+.5)*grid-h)/length)*6)))==tier}
        if not cs:continue
        depth=max(.85,D*(1-tier/7))
        extrude(w,'l27_core_'+str(tier),cs,'crystal_blade' if m['gem'] else 'blade',depth,grid=grid)
        w.meshes[-1].update(lance_spec=dict(start=h,length=length,width=width,shape=shape,pattern=pattern),edge_tier='core',cutouts=cuts if tier==0 else 0,light_emission=8 if magical(m) else 0)
    for name,cs,role,depth in [('bevel',bevel,'blade',.45),('cutting',edge,'glass' if m['gem'] else 'edge',.18)]:
        extrude(w,'l27_'+name,cs,role,depth,grid=grid)
        w.meshes[-1].update(lance_spec=dict(start=h,length=length,width=width,shape=shape,pattern=pattern),edge_tier=name,translucent=role=='glass',light_emission=8 if magical(m) else 0)
    # A narrow raised spine, collars and seals articulate the extended taper.
    for j in range(4+idx%3):
        row=math.floor((h+length*(.07+j*.115))/grid);yy=row*grid
        xs=rows[row];cx=(min(xs)+max(xs)+1)*grid/2;bandwidth=(max(xs)-min(xs)+1)*grid+.25
        factor=1-(yy-h)/length
        section=min(5,int((1-factor)*6));thickness=max(.85,D*(1-section/7))
        w.c('l27_point_band',cx,yy,bandwidth,.5,'trim',d=thickness+.2)
        if magical(m):
            for signz in (-1,1):w.c('l27_spine_rune',cx,yy+.1,.55,.8,'rune',z=8+signz*(thickness/2+.12),d=.3)
    for signz in (-1,1):
        z=8+signz*(D*.42+.3)
        plate('guard_boss',[(6.5,h+1),(8,h-1),(9.5,h+1),(8,h+4)],'trim',.65,z)
        plate('guard_gem',[(7.3,h+1),(8,h),(8.7,h+1),(8,h+2.7)],'rune' if magical(m) else 'gem' if m['gem'] else 'engraved',.3,z+signz*.4)
    meshify(w)
    for p in w.meshes:
        if p['name']=='p15_grip':p['name']='l27_grip'
    w.lance_cells=cells;w.lance_cutouts=cuts;w.v2_role='v27_lance_'+shape+'_'+motif+'_'+str(idx)

def fit(w,display):
    # The same local hand origin is used on foot and on horseback.
    for view,angle,scale in [('thirdperson',10,.85),('firstperson',67,.68)]:
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            # Native spear art points diagonally (-X,+Y); our mesh points +Y.
            # This is the vanilla first-person basis followed by that 45-degree correction.
            rotation=[-20,90*sign,10*sign] if view=='firstperson' else [0,-90*sign,angle*sign]
            display[view+'_'+hand]={'rotation':rotation,'translation':[0,0,0],'scale':[scale]*3}

def paint(w,h,role,mat,face,frame,ident,part):
    from war_axe_v25 import paint as base
    from double_blade_v26 import paint as blade
    from greatsword_hilts_v10 import HILTS,grip_color
    from generate_weapons import mix,bright
    from PIL import Image
    spec=part.get('lance_spec');local=dict(part)
    if spec:
        local['twinblade_spec']=dict(spec,sign=1)
        local['edge_tier']='body' if part['edge_tier']=='core' else part['edge_tier']
        return blade(w,h,role,mat,face,frame,'d26_'+ident[4:],local)
    if ident=='l27_grip':
        im=Image.new('RGBA',(w,h))
        for y in range(h):
            for x in range(w):im.putpixel((x,y),(*grip_color(mat['palette'],x,y,w,h,mat,face,HILTS[mat['id']]),255))
        return im
    im=base(w,h,role,mat,face,frame,'a25_'+ident[4:],part)
    if 'point_band' in ident:
        p=mat['palette']
        for y in range(h):
            for x in range(w):
                c=mix(p['metal'],p['trim'],.42)
                if x in (0,w-1) or x%4==1:c=mix(c,p['ivory'],.3)
                im.putpixel((x,y),(*bright(c,.9 if face in ('south','east') else 1),255))
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if 'lance_spec' in part or 'guard' in part['name'] or 'spine' in part['name']:
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular
