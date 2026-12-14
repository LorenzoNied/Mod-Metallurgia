"""V47 bows: approved mirrored bars with attached material-specific RPG fittings."""
import math
from collections import defaultdict
from greatsword_v9 import magical

# Total limb height, number of arms, X-fan half-span, limb width, recurve,
# brace distance, draw travel, shape, decoration. Dimensions are physical.
DESIGNS={
 'tin':(18,2,0,1.7,3,3.5,5.5,'plain','rivets'),
 'lead':(25,2,0,2.7,4.2,4.5,7,'block','bastion'),
 'zinc':(20,2,0,1.8,3.1,3.6,6,'rail','fork'),
 'silver':(26,2,0,2,4.6,4,7,'moon','crescent'),
 'nickel':(22,2,0,2,3.6,3.8,6.5,'parallel','rails'),
 'cobalt':(29,2,0,2.1,5,4.2,7.5,'wing','feathers'),
 'titanium':(25,4,4,1.7,4,4,7,'needle','fins'),
 'platinum':(26,2,0,2.3,4.8,4.5,7.5,'royal','crown'),
 'brasanium':(33,2,0,3,5.5,5,9,'dragon','horns'),
 'umbralium':(30,4,5.5,2.2,5.2,4.8,8.5,'moon','crescent'),
 'tungsten':(32,2,0,3.2,4.4,5,8,'block','bastion'),
 'astralium':(33,4,8.5,2.7,5.3,5.2,9.5,'star','orbits'),
 'chromium':(24,2,0,1.8,4.2,3.7,6.5,'needle','rails'),
 'bismuth':(27,4,5,2.5,4.5,4.5,7.5,'terrace','steps'),
 'orichalcum':(28,2,0,2.5,5.4,4.6,8,'tide','fins'),
 'mithril':(32,2,0,2,5,4.3,8.5,'wing','feathers'),
 'adamantite':(32,4,7,3,4.8,5,9,'dragon','horns'),
 'luminium':(25,2,0,2.3,4.8,4,7,'leaf','roots'),
 'ignite':(34,4,7.5,3.1,5.8,5.2,9.5,'flame','flames'),
 'glacite':(32,4,7,2.8,4.8,4.8,9,'prism','crystals'),
 'umbrite':(31,2,0,2.4,5.5,4.7,8.5,'hook','crescent'),
 'solarite':(31,4,7,2.8,5.4,4.8,8.5,'sun','rays'),
 'fulgurite':(29,4,6,2.1,4.8,4.5,8.5,'bolt','bolts'),
 'abyssite':(33,2,0,3,5.8,5.2,9.5,'tide','fins'),
 'resolvite':(28,4,6,2.8,4.2,4.6,8,'shield','bastion'),
 'couragite':(29,2,0,2.5,5,4.5,8,'royal','crown'),
 'furorite':(34,2,0,3.3,5.8,5.5,10,'fang','horns'),
 'esperite':(30,4,6.5,2.4,5.3,4.6,8.5,'leaf','roots'),
 'gold':(20,2,0,2,3.6,3.8,6,'royal','crown'),
 'copper':(19,2,0,1.8,3.3,3.5,5.8,'leaf','rivets'),
 'iron':(20,2,0,2,3.4,3.6,6,'plain','rivets'),
 'bronze':(22,2,0,2.2,4.1,3.9,6.5,'tide','fins'),
 'brass':(23,2,0,2.1,3.8,4,6.8,'frame','cage'),
 'electrum':(26,4,5.5,2.2,4.7,4.3,7.5,'duality','orbits'),
 'steel':(25,2,0,2.3,4.2,4.1,7,'knight','shield'),
 'nickel_steel':(28,2,0,2.8,4.5,4.7,8,'parallel','rails'),
 'tungsten_carbide':(34,4,8,3.5,4.8,5.6,10,'monolith','steps'),
 'aurorite':(34,4,9,2.7,5.7,5.5,10,'star','orbits'),
 'stainless_steel':(24,2,0,1.9,4.3,3.9,6.8,'needle','fork'),
 'damascus_steel':(27,2,0,2.3,4.9,4.3,7.5,'wave','feathers'),
 'vaporite':(33,4,8,2.8,5.4,5,9.5,'duality','crystals'),
 'eclipsite':(33,4,8.5,2.6,5.8,5.3,9.5,'hook','crescent'),
 'tempestite':(34,4,8,2.4,5.3,5.1,10,'bolt','bolts'),
 'jade':(24,2,0,2.3,4.6,3.9,7,'leaf','roots'),
 'ruby':(27,2,0,2.6,4.7,4.3,7.5,'royal','crown'),
 'sapphire':(28,4,6,2.4,4.9,4.4,8,'tide','fins'),
 'topaz':(25,2,0,2.2,4.5,4.1,7,'wing','feathers'),
 'emerald':(27,4,5.8,2.5,4.8,4.2,7.8,'terrace','roots'),
 'amethyst':(26,4,6.5,2.7,4.3,4.3,7.5,'geode','crystals'),
 'quartz':(22,2,0,2.2,3.7,3.8,6.5,'prism','crystals'),
 'ethereal_crystal':(34,4,9.5,2.9,5.8,5.5,10,'seraph','feathers'),
 'blood_crystal':(34,4,8.5,3.4,5.6,5.6,10,'fang','horns'),
 'void_crystal':(33,4,9,2.6,5.9,5.3,9.5,'hook','crescent'),
 'solar_crystal':(33,4,8.5,3,5.6,5.3,9.5,'sun','rays'),
 'glacial_crystal':(27,4,6.8,2.7,4.7,4.6,8,'prism','crystals'),
 'spirit_crystal':(32,2,0,2.7,5.1,4.8,9,'ritual','talismans'),
}

from bow_shapes_v31 import FORMS,design,offset as silhouette_offset
DESIGNS={mid:design(mid,d) for mid,d in DESIGNS.items()}

def connected(cells):
    left=set(cells)
    if not left:return False
    stack=[left.pop()]
    while stack:
        p=stack.pop()
        for axis in range(3):
            for sign in (-1,1):
                q=list(p);q[axis]+=sign;q=tuple(q)
                if q in left:left.remove(q);stack.append(q)
    return not left

def stroke(points,width=1.8,depth=1.1,grid=.5):
    """Orthogonal 3D cells, with Manhattan elbows even on very fine strings."""
    cells=set();last=None
    for a,b in zip(points,points[1:]):
        steps=max(1,math.ceil(math.dist(a,b)/(grid*.45)))
        for i in range(steps+1):
            t=i/steps;p=[a[j]+t*(b[j]-a[j]) for j in range(3)];center=tuple(math.floor(v/grid) for v in p)
            if last:
                q=list(last)
                while tuple(q)!=center:
                    axis=max(range(3),key=lambda j:abs(center[j]-q[j]));q[axis]+=1 if center[axis]>q[axis] else -1;cells.add(tuple(q))
            last=center
            spans=[]
            for j,diameter in enumerate((width,grid*1.5,depth)):
                ids=[k for k in range(math.floor((p[j]-diameter/2)/grid),math.ceil((p[j]+diameter/2)/grid)) if abs((k+.5)*grid-p[j])<=diameter/2+1e-7]
                spans.append(ids or [center[j]])
            cells.update((x,y,z) for x in spans[0] for y in spans[1] for z in spans[2]);cells.add(center)
    return cells

def mesh(w,name,cells,role,grid=.5,**extra):
    from mace_v18 import rectangles
    groups=defaultdict(set)
    for p in cells:
        for axis in range(3):
            remaining=[j for j in range(3) if j!=axis]
            for sign in (-1,1):
                q=list(p);q[axis]+=sign
                if tuple(q) not in cells:groups[(axis,sign,p[axis]+(sign>0))].add((p[remaining[0]],p[remaining[1]]))
    faces=[]
    for (axis,sign,plane),pixels in sorted(groups.items()):
        remaining=[j for j in range(3) if j!=axis]
        for u,v,U,V in rectangles(pixels):
            vertices=[]
            for a,b in ((u,v),(U,v),(U,V),(u,V)):
                q=[0,0,0];q[axis]=plane*grid;q[remaining[0]]=a*grid;q[remaining[1]]=b*grid;vertices.append(q)
            if (axis==1 and sign>0) or (axis!=1 and sign<0):vertices.reverse()
            faces.append(dict(side=('north' if sign<0 else 'south') if axis==2 else 'edge',vertices=vertices))
    p=dict(name=name,role=role,moving=False,cutouts=extra.pop('cutouts',0),surfaces=faces,voxel3d_cells=sorted(cells),voxel3d_grid=grid,
           **{'from':[min(q[j] for q in cells)*grid for j in range(3)],'to':[(max(q[j] for q in cells)+1)*grid for j in range(3)]},**extra)
    w.meshes.append(p);return p

def build(w):
    from weapon_fantasy_v5 import voxel
    from pike_v15 import meshify
    from bow_curve_v35 import bar,ornament
    from bow_symmetry_v33 import mirror_parts
    m=w.m;mid=m['id'];H,arms,fan,width,recurve,brace,travel,shape,decor=DESIGNS[mid];idx=list(DESIGNS).index(mid)
    p=max(0,(w.draw-1)/7);w.hilt=3.75/(.8+.2*m['length']);w.katana_grip=[8,w.hilt,4]
    axis_z=4
    w.bow_arms=arms
    w.c('p15_grip',8,3.25,1.2,9.5,'binding',z=axis_z,d=1)
    for y in (3.75,11.75):w.c('b29_grip_ferrule',8,y,1.65,.4,'trim',z=axis_z,d=1.35)
    nock=(8+brace+.7+travel*p,8,4)
    tips=[];limbs=[]
    def point(t):
        smooth=t*t*(3-2*t)
        x=8+silhouette_offset(mid,smooth,1,recurve,brace)+travel*p*.30*t*t
        y=8+(4+(H*.5-4)*t)*(1-.12*p*t)
        z=4+fan*smooth*(1-.08*p*t) if arms==4 else 4
        return (x,y,z)
    meshify(w)
    upper_start=len(w.meshes)
    count=24 if H>=40 else 18
    ts=[i/count for i in range(count+1)]
    points=[(8,8,axis_z),(8,10,axis_z)]+[point(t) for t in ts]
    root_width=1.03;maximum=min(2.25,max(1.3,width*.72))
    widths=[root_width]*2+[(root_width+(maximum-root_width)*math.sin(math.pi*t)**.8)*(1-.35*t*t) for t in ts]
    depths=[.84]*2+[.84*(1-.20*t) for t in ts]
    core=bar(w,'b29_limb_curve',points,widths,depths,'crystal_blade' if m['gem'] else 'wood' if mid in ('copper','tin','iron','bronze','jade','esperite') else 'blade',bow_spec=dict(shape=shape,decor=decor),limb_signs=[1,1 if arms==4 else 0],continuous_bow_bar=True)
    limbs.append(core['curve_centers']);tip=points[-1];tips.append(tip)
    ornament(w,m,point,core,maximum)
    from bow_details_v47 import add as add_rpg_details,add_riser
    add_rpg_details(w,m,point,core)
    add_riser(w,m)
    from fusion_weapons_v57 import bow_crest
    bow_crest(w,m,point,core)
    if m['gem']:
        from bow_curve_v35 import plate
        x,y,z=tip
        plate(w,'b29_curve_crystal_tip',[(x-.35,y-.35,z),(x+.35,y-.35,z),(x,y+.65,z)],.6,'glass',bow_detail=True)
    cord=stroke([tip,nock],.25,.25,.25)
    mesh(w,'b29_string',cord,'rune' if magical(m) else 'ivory',.25,string=True,tip=list(tip),nock=list(nock))
    if arms==4:
        for q in w.meshes[upper_start:]:q['bow_lateral_source']=True
    mirrored=mirror_parts(w,upper_start)
    limbs.extend(q['curve_centers'] for q in mirrored if q.get('continuous_bow_bar'))
    tips.append((tip[0],16-tip[1],tip[2]))
    if arms==4:
        lateral=mirror_parts(w,upper_start,axis=2,plane=4)
        limbs.extend(q['curve_centers'] for q in lateral if q.get('continuous_bow_bar'))
        tips.extend((X,Y,8-Z) for X,Y,Z in list(tips))
    w.bow_root_axis=[8,axis_z]
    # V39: ammunition is an independent model layer selected from the actual
    # projectile stack, not a generic arrow baked into the bow material.
    meshify(w)
    sx=.8+.2*m['width'];sy=.8+.2*m['length']
    for q in w.meshes:
        if q['name']=='p15_grip':q['name']='b29_grip'
        for f in q['surfaces']:
            for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
            if 'uv_local' in f:f['uv_local']=[[u/sx,v/sy] for u,v in f['uv_local']]
        if 'uv_size' in q:q['uv_size']=[q['uv_size'][0]/sx,q['uv_size'][1]/sy]
        for key in ('from','to'):q[key][0]=8+(q[key][0]-8)/sx;q[key][1]/=sy
        if 'voxel_cells' in q:
            ax,ay,tx,ty=q.get('author_transform',[1,1,0,0]);q['author_transform']=[ax/sx,ay/sy,8+(tx-8)/sx,ty/sy]
    w.bow_tips=tips;w.bow_nock=list(nock);w.bow_limbs=limbs;w.bow_openings=0;w.bow_progress=p
    w.bow_family=FORMS[mid][0];w.bow_height=H;w.bow_upper_fraction=.5
    w.v2_role=f'v47_rpg_bow_{arms}_{w.bow_family}_{decor}_{idx}'

def rotation(r):
    import numpy as np
    x,y,z=map(math.radians,r);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
    return np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])

def fit(w,display):
    import numpy as np
    align=rotation([0,0,-45])
    for hand,sign in [('righthand',1),('lefthand',-1)]:
        native=rotation([-80,260 if sign>0 else 280,-40]);r=native@align
        angles=[math.degrees(math.atan2(-r[1,2],r[2,2])),math.degrees(math.asin(max(-1,min(1,r[0,2])))),math.degrees(math.atan2(-r[0,1],r[0,0]))]
        if sign<0:angles[1]*=-1;angles[2]*=-1
        display['thirdperson_'+hand]=dict(rotation=[round(a,6) for a in angles],translation=[0,-2,2],scale=[.9]*3)
        # Match the wrapped grip center (6,10,8) of the vanilla bow sprite.
        target=np.array([sign*1.13,3.2,1.13])+.68*rotation([0,-90,25])@np.array([-2,2,0]);target[0]*=sign
        display['firstperson_'+hand]=dict(rotation=[0,-90*sign,-20*sign],translation=[round(float(v),6) for v in target],scale=[.68]*3)


    if w is not None:
        delta=np.array([0,-4.25,-4])
        for key in ('thirdperson_righthand','thirdperson_lefthand','firstperson_righthand','firstperson_lefthand'):
            d=display[key];left=key.endswith('lefthand');angles=list(d['rotation']);t=np.array(d['translation'],dtype=float)
            if left:angles[1]*=-1;angles[2]*=-1;t[0]*=-1
            t-=rotation(angles)@np.diag(d['scale'])@delta
            if left:t[0]*=-1
            d['translation']=[round(float(v),6) for v in t]

def paint(w,h,role,mat,face,frame,ident,part):
    from war_axe_v25 import paint as base
    from greatsword_hilts_v10 import HILTS,grip_color
    from generate_weapons import mix,bright
    from PIL import Image
    palettes={'brasanium':{'metal':(53,25,27),'trim':(163,106,51),'accent':(255,98,20)},'iron':{'metal':(101,111,123),'trim':(166,176,187)},'lead':{'metal':(72,77,96),'trim':(133,140,158)},'astralium':{'metal':(30,47,86),'trim':(179,202,227),'accent':(123,184,255)},'glacial_crystal':{'metal':(95,178,207),'trim':(168,210,226),'accent':(107,228,250)},'ethereal_crystal':{'metal':(222,217,207),'trim':(221,181,101),'accent':(194,137,241)}}
    if mat['id'] in palettes:mat=dict(mat,palette=dict(mat['palette'],**palettes[mat['id']]))
    im=base(w,h,role,mat,face,frame,'a25_'+ident[4:],part)
    p=mat['palette'];idx=list(DESIGNS).index(mat['id'])
    if ident=='b29_grip':
        for y in range(h):
            for x in range(w):im.putpixel((x,y),(*grip_color(p,x,y,w,h,mat,face,HILTS[mat['id']]),255))
    elif 'limb_' in ident and not any(s in ident for s in ('collar','inlay')):
        for y in range(h):
            for x in range(w):
                c=mix(p['cloth'],(95,68,42),.6) if role=='wood' else p['metal']
                if mat['gem']:c=mix(c,p['accent'],.3 if (x//2+y//3)%3 else .48)
                if x==0 or x==w-1:c=mix(c,p['trim'],.65)
                if x==w//2 and y%9 in (1,2,4):c=mix(c,p['accent'] if magical(mat) else p['edge'],.50)
                if mat['id']=='damascus_steel' and (x+y//2)%4==0:c=mix(c,p['edge'],.25)
                if mat['id']=='bismuth':c=mix(c,[(204,140,188),(112,195,208),(217,180,99)][(x//2+y//3)%3],.4)
                if magical(mat) and (y//2-frame)%13==0:c=mix(c,p['accent'],.65)
                tone=1 if face=='north' else .85
                im.putpixel((x,y),(*bright(c,tone),255))
    if role=='glass':im.putalpha(228)
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if part.get('bow_spec') or part.get('bow_detail'):
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular
