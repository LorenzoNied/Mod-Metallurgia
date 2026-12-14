"""V40: mirrored continuous crossbow limbs and individually authored fantasy furniture."""
import math,copy,json
from pathlib import Path
from greatsword_v9 import magical
# Span, stock length, limb breadth, recurve, tip sweep, furniture, paired limbs.
DESIGNS={
 'tin':(22,24,1.15,2.0,-1,'rivets',False),
 'lead':(30,29,2.10,2.8,-2,'bastion',False),
 'zinc':(24,25,1.25,2.8,-.5,'fork',False),
 'silver':(30,28,1.35,3.6,-1.2,'moon',False),
 'nickel':(27,27,1.65,2.1,-1.5,'rails',False),
 'cobalt':(34,30,1.50,4.0,-1.8,'wing',False),
 'titanium':(31,28,1.15,3.5,-.5,'fins',True),
 'platinum':(32,29,1.65,3.4,-1.2,'crown',False),
 'brasanium':(40,33,2.20,4.3,-2.8,'dragon',False),
 'umbralium':(35,31,1.50,4.2,-2,'moon',True),
 'tungsten':(37,34,2.35,2.5,-2.2,'bastion',False),
 'astralium':(45,36,1.75,4.5,-1,'star',True),
 'chromium':(29,27,1.25,3.0,-.2,'fins',False),
 'bismuth':(33,29,1.80,2.7,-1.4,'terrace',True),
 'orichalcum':(35,31,1.75,4.2,-1.6,'tide',False),
 'mithril':(39,32,1.35,4.6,-.6,'wing',False),
 'adamantite':(39,34,2.00,3.8,-2.3,'dragon',True),
 'luminium':(30,28,1.45,3.8,-.6,'leaf',False),
 'ignite':(43,35,2.15,4.8,-3,'flame',True),
 'glacite':(41,34,1.85,4.2,-1,'prism',True),
 'umbrite':(38,33,1.65,4.5,-2.5,'moon',False),
 'solarite':(39,33,1.90,3.7,-.8,'sun',True),
 'fulgurite':(37,32,1.35,4.1,-1.3,'bolt',True),
 'abyssite':(42,35,2.00,4.7,-2,'tide',False),
 'resolvite':(36,32,1.95,2.8,-1,'bastion',True),
 'couragite':(37,31,1.85,3.7,-1.5,'crown',False),
 'furorite':(44,35,2.25,4.4,-3.2,'dragon',False),
 'esperite':(38,32,1.50,4.0,-.4,'leaf',True),
 'gold':(25,25,1.45,2.7,-.7,'sun',False),
 'copper':(23,24,1.30,2.4,-1.1,'leaf',False),
 'iron':(26,26,1.55,2.5,-1.3,'rivets',False),
 'bronze':(28,27,1.65,3.2,-1.4,'tide',False),
 'brass':(29,28,1.55,2.9,-.8,'cage',False),
 'electrum':(33,30,1.60,3.8,-.6,'sun',True),
 'steel':(32,30,1.70,3.1,-1.5,'knight',False),
 'nickel_steel':(34,31,1.90,2.6,-1.8,'rails',False),
 'tungsten_carbide':(43,36,2.50,2.8,-2.7,'terrace',True),
 'aurorite':(46,36,1.80,4.7,-.8,'star',True),
 'stainless_steel':(30,28,1.30,3.3,-.3,'fork',False),
 'damascus_steel':(36,31,1.65,4.0,-.9,'wing',False),
 'vaporite':(42,35,1.85,4.6,-1.6,'prism',True),
 'eclipsite':(41,34,1.75,4.8,-2.3,'moon',True),
 'tempestite':(44,35,1.70,4.6,-1.7,'bolt',True),
 'jade':(29,28,1.65,3.6,-1.1,'leaf',False),
 'ruby':(32,29,1.85,3.3,-1.8,'crown',False),
 'sapphire':(35,31,1.65,4.1,-.7,'tide',True),
 'topaz':(31,28,1.55,3.5,-.4,'wing',False),
 'emerald':(34,30,1.75,3.7,-1.2,'terrace',True),
 'amethyst':(33,30,1.80,3.8,-1.6,'prism',True),
 'quartz':(28,27,1.50,3.0,-.6,'prism',False),
 'ethereal_crystal':(47,37,1.90,4.9,-.6,'wing',True),
 'blood_crystal':(46,37,2.40,4.7,-3.1,'dragon',True),
 'void_crystal':(45,36,1.70,5.0,-2.4,'moon',True),
 'solar_crystal':(46,36,2.10,4.4,-.5,'sun',True),
 'glacial_crystal':(44,35,1.85,4.6,-1.2,'prism',True),
 'spirit_crystal':(43,35,1.75,4.2,-1.0,'ritual',True),
}
GRIP=[8,5,5];NOCK_Z=7.6

def build(w):
    from weapon_mesh import Polygon,LineString,Point
    from shield_v37 import faceted_plate
    from bow_curve_v35 import bar,plate
    from bow_symmetry_v33 import mirror_parts
    from pike_v15 import meshify
    m=w.m;mid=m['id'];span,stock,width,curve,sweep,theme,paired=DESIGNS[mid];idx=list(DESIGNS).index(mid)
    loaded=w.kind in ('crossbow_arrow','crossbow_firework')
    progress=1 if loaded else max(0,(w.draw-1)/2)
    nock_y=(17+sweep)*(1-progress)+9.8*progress
    w.crossbow_nock=[8,nock_y,NOCK_Z];w.crossbow_progress=progress;w.crossbow_limbs=[]
    w.hilt=10/(.8+.2*m['length']);w.katana_grip=[8,5/(.8+.2*m['length']),5]
    crest='rune' if magical(m) else 'gem' if m['gem'] else 'trim'
    def panel(name,xy,role='metal',depth=.5,z=5):
        faceted_plate(w,'x40_'+name,Polygon(xy),role,depth,z)
        return w.meshes[-1]
    def rib(name,points,thick=.32,role='trim',depth=.25):
        return bar(w,'x40_'+name,points,thick,depth,role,crossbow_detail=True)
    def ring(name,x,y,rx,ry,z=6.9,role='trim',thick=.36):
        points=[(x+rx*math.cos(a*math.tau/12),y+ry*math.sin(a*math.tau/12),z) for a in range(13)]
        return rib(name,points,thick,role)
    # Straight thin central handgrip; shaped butt and fore-end form one stock.
    rear=17-stock
    butt=2.0+width*.48
    contour=[(7.3,8),(8.7,8),(9.0,1.2),(8+butt,rear+2.1),(8+butt*.65,rear),
             (8-butt*.65,rear),(8-butt,rear+2.1),(7,1.2)]
    panel('stock',contour,'wood' if not m['gem'] else 'metal',1.9,5)
    panel('butt_cap',[(8-butt,rear+1.8),(8+butt,rear+1.8),(8+butt*.65,rear),(8-butt*.65,rear)],'trim',2.12,5)
    panel('fore_end',[(6.85,8),(9.15,8),(9.45,17),(9,19),(7,19),(6.55,17)],'wood' if theme in ('leaf','rivets','wing') and not m['gem'] else 'metal',2.15,5)
    panel('wrapped_grip',[(7.25,2.8),(8.75,2.8),(8.75,7.2),(7.25,7.2)],'binding',1.65,5)
    for y in (2.5,7.25):panel('grip_ferrule',[(7.05,y),(8.95,y),(8.95,y+.35),(7.05,y+.35)],'trim',1.9,5)
    # Raised twin rails and an open trigger loop; no sideways handle dogleg.
    for s in (-1,1):
        rib('rail',[(8+s*.80,8,6.35),(8+s*.80,18.5,6.35)],.33,'trim',.4)
        rib('stock_inlay',[(8+s*.50,1.5,6.04),(8+s*(butt*.45),rear+2.1,6.04)],.23,crest,.13)
    ring('trigger_guard',8,7.7,1.8,2.0,3.4,'trim',.36)
    rib('trigger',[(8,8.6,3.4),(8,7.7,3.4),(8.65,7.4,3.4)],.30,'metal',.35)
    # Shoulder collars, sights and lock housing, kept below the ammunition.
    panel('lock',[(6.6,9),(9.4,9),(9.1,11),(6.9,11)],'trim',2.3,5)
    panel('muzzle_socket',[(6.4,16),(9.6,16),(9.9,17.5),(9.1,19.4),(6.9,19.4),(6.1,17.5)],'trim',2.6,5)
    for s in (-1,1):
        panel('sight',[(8+s*1.4,12),(8+s*2,12),(8+s*1.7,13.1)],'trim',.65,6.2)
    for bank,z in enumerate((6.1,3.9) if paired else (6.1,)):
        start=len(w.meshes)
        points=[];widths=[];depths=[]
        for i in range(25):
            t=i/24
            x=8+span/2*t
            y=17+curve*math.sin(math.pi*t)*(.85+.12*math.sin(math.pi*t))+sweep*t-progress*1.55*t*t
            points.append((x,y,z));widths.append(width*(.8+.30*math.sin(math.pi*t))*(1-.48*t*t));depths.append(.88*(1-.23*t))
        core=bar(w,'x40_limb',points,widths,depths,'crystal_blade' if m['gem'] else 'wood' if mid in ('tin','copper','iron','bronze','jade','esperite') else 'blade',continuous_crossbow_bar=True)
        w.crossbow_limbs.append(points)
        for j in (6,17):
            bar(w,'x40_limb_band',points[j-1:j+2],[v+.16 for v in widths[j-1:j+2]],[v+.14 for v in depths[j-1:j+2]],'trim')
        rib('limb_inlay',[(x,y,z+.49) for x,y,z in points[2:-2]],.22,crest,.12)
        tip=points[-1];panel('cord_nock',[(tip[0]-.2,tip[1]-.2),(tip[0]+.2,tip[1]-.2),(tip[0]+.2,tip[1]+.2),(tip[0]-.2,tip[1]+.2)],'trim',NOCK_Z-z+.4,(NOCK_Z+z)/2)
        bar(w,'x40_string',[(*tip[:2],NOCK_Z),(8,nock_y,NOCK_Z)],.16,.16,'ivory',crossbow_string=True)
        # Independent silhouettes attach to the shoulder and to the outer limb.
        decoration_start=len(w.meshes)
        x,y,z=points[10];r=1.65+width*.35
        def leaf(name,xy,role='trim',d=.35):
            return panel(name,[(x+a,y+b) for a,b in xy],role,d,z+.10)
        if theme in ('wing','leaf','tide','fins'):
            for k in range(3 if theme=='wing' else 2):
                a=k*1.15
                leaf('feather',[(a,-.2),(a+r*.8,1),(a+r*1.1,3.7-k*.35),(a+.2,1.9)],'glass' if m['gem'] else 'trim')
                rib('feather_vein',[(x+a+.15,y+.3,z+.42),(x+a+r*.76,y+1.9-k*.2,z+.42)],.18,crest,.13)
        elif theme in ('dragon','flame','prism','bolt'):
            for k in range(3):
                a=k*1.6
                leaf('spine',[(a,-.2),(a+.8,.5),(a+r*.8,4.1-k*.4),(a-.15,1.6)],'glass' if theme=='prism' and m['gem'] else 'metal')
                rib('spine_light',[(x+a,y+.4,z+.46),(x+a+r*.7,y+3.3-k*.35,z+.46)],.19,crest,.13)
        elif theme in ('moon','star','sun'):
            ring('halo',x+1,y+1.8,1.6,1.75,z+.4,'trim',.32)
            leaf('seal',[(.5,1.6),(1,2.2),(1.5,1.6),(1,1.1)],crest,.23)
            if theme!='moon':
                for k in range(3):
                    a=k*.8
                    rib('rays',[(x+.1+a,y+3.3,z+.4),(x-.2+a,y+4.35+(k%2)*.5,z+.4)],.23,crest,.2)
        elif theme in ('cage','crown','knight','bastion','terrace','ritual'):
            rib('open_arch',[(x-.2,y,z+.3),(x-.1,y+2.4,z+.3),(x+2,y+3,z+.3),(x+3,y+.6,z+.3)],.4,'trim',.38)
            leaf('crest',[(.4,.5),(1.2,2),(2,.5),(1.2,-.2)],crest,.3)
            if theme in ('crown','ritual'):rib('crest_roof',[(x-.5,y+2.8,z+.3),(x+3,y+2.8,z+.3)],.4,'trim',.4)
        else:
            for t in (.28,.68,.85):
                q=points[round(t*24)]
                panel('rivet',[(q[0]-.24,q[1]-.24),(q[0]+.24,q[1]-.24),(q[0]+.24,q[1]+.24),(q[0]-.24,q[1]+.24)],'trim',.20,z+.55)
        # Ornament relief is visible on both faces of each structural limb.
        for source in list(w.meshes[decoration_start:]):
            q=copy.deepcopy(source);q['name']+='_reverse'
            q['from'][2],q['to'][2]=2*z-source['to'][2],2*z-source['from'][2]
            for f in q['surfaces']:
                f['vertices']=[[X,Y,2*z-Z] for X,Y,Z in reversed(f['vertices'])]
                if 'uv_local' in f:f['uv_local'].reverse()
            w.meshes.append(q)
        mirrored=mirror_parts(w,start,axis=0,plane=8)
        w.crossbow_limbs.extend(q['curve_centers'] for q in mirrored if q.get('continuous_crossbow_bar'))
    # Stock-side heraldry: actual open shapes with restrained thickness.
    furniture_start=len(w.meshes)
    sy=rear+4.1
    ring('butt_medallion',8,sy,1.05,1.25,6.12,'trim',.28)
    panel('butt_seal',[(8,sy+.68),(8.5,sy),(8,sy-.68),(7.5,sy)],'glass' if m['gem'] else crest,.2,6.27)
    if theme in ('dragon','prism','wing','leaf','moon','star','sun','ritual'):
        for s in (-1,1):
            rib('shoulder_filigree',[(8+s*1.25,14.4,6.3),(8+s*3.6,15.1,6.3),(8+s*4.4,17.6,6.3)],.32,'trim',.30)
            panel('shoulder_shard',[(8+s*2,15.7),(8+s*4.2,17.6),(8+s*3.9,20),(8+s*2.6,18)],'glass' if m['gem'] else 'trim',.55,5.8)
    # Open heraldic shoulder plates give each theme a distinct receiver outline.
    for side in (-1,1):
        if theme in ('dragon','flame','prism'):
            for j in range(2):
                yy=11+j*2
                panel('receiver_fang',[(8+side*1.2,yy),(8+side*4.2,yy-1),(8+side*3.2,yy+2.5),(8+side*2,yy+1)],'glass' if m['gem'] else 'metal',.65,5)
        elif theme in ('star','sun','moon','crown','ritual'):
            ring('receiver_halo',8+side*3.1,12.7,1.8,2.6,5,'trim',.4)
            panel('receiver_gem',[(8+side*3.1,13.5),(8+side*3.6,12.7),(8+side*3.1,11.9),(8+side*2.6,12.7)],crest,.65,5)
        elif theme in ('leaf','wing','tide'):
            panel('receiver_leaf',[(8+side*1.1,10),(8+side*4.4,12),(8+side*3.8,15.6),(8+side*2.2,13)],'trim',.55,5)
    # Reflect raised stock furniture around its midplane, leaving the rail clear.
    for source in list(w.meshes[furniture_start:]):
        if source['from'][2]<5.9:continue
        q=copy.deepcopy(source);q['name']+='_reverse'
        q['from'][2],q['to'][2]=10-source['to'][2],10-source['from'][2]
        for f in q['surfaces']:
            f['vertices']=[[X,Y,10-Z] for X,Y,Z in reversed(f['vertices'])]
            if 'uv_local' in f:f['uv_local'].reverse()
        w.meshes.append(q)
    if w.kind=='crossbow_firework':
        panel('rocket_body',[(7.25,9.8),(8.75,9.8),(8.75,15.8),(7.25,15.8)],'ivory',1.5,NOCK_Z)
        panel('rocket_tip',[(7.1,15.7),(8,17.3),(8.9,15.7)],'rocket',1.7,NOCK_Z)
        for y in (11,13.5):panel('rocket_stripe',[(7.2,y),(8.8,y),(8.8,y+.55),(7.2,y+.55)],'rocket',1.6,NOCK_Z)
    # Undo generic ore scaling; all grips/rails/ammunition share physical units.
    sx=.8+.2*m['width'];sy=.8+.2*m['length']
    for part in w.meshes:
        for f in part['surfaces']:
            for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
            if 'uv_local' in f:f['uv_local']=[[u/sx,v/sy] for u,v in f['uv_local']]
        if 'uv_size' in part:part['uv_size']=[part['uv_size'][0]/sx,part['uv_size'][1]/sy]
        for key in ('from','to'):part[key][0]=8+(part[key][0]-8)/sx;part[key][1]/=sy
    w.v2_role='v40_crossbow_'+theme+'_'+str(idx)

def fit(w,display):
    import numpy as np
    from bow_v29 import rotation
    # Common non-hand transforms keep the separate ammunition exactly on its rail
    # in inventory, on the ground and in item frames too.
    gr=[10,-25,-35];scale=.175;t=-rotation(gr)@np.array([0,9,-3])*scale
    display['gui']=dict(rotation=gr,translation=[round(float(v),6) for v in t],scale=[scale]*3)
    display['ground']=dict(rotation=[90,0,0],translation=[0,2,0],scale=[.32]*3)
    display['fixed']=dict(rotation=[0,0,0],translation=[0,-2.88,.96],scale=[.32]*3)
    from crossbow_grip_v41 import fit as native_grip
    native_grip(display)


def paint(w,h,role,m,face,frame,ident,part):
    from PIL import Image
    from generate_weapons import mix,bright
    from greatsword_hilts_v10 import HILTS,grip_color
    p=m['palette'];idx=list(DESIGNS).index(m['id']);theme=DESIGNS[m['id']][5]
    base=p.get({'blade':'metal','crystal_blade':'metal','binding':'cloth','glass':'accent','rune':'accent','rocket':'accent'}.get(role,role),p['metal'])
    if role=='wood':base=mix(p['cloth'],(92,57,34),.7)
    if role=='rocket':base=(175,40,43)
    if role=='ivory':base=(213,208,180)
    im=Image.new('RGBA',(w,h))
    for y in range(h):
        for x in range(w):
            c=base;tone=1.18 if x==0 or y==0 else .68 if x==w-1 or y==h-1 else 1
            if role=='binding':c=grip_color(p,x,y,w,h,m,face,HILTS[m['id']]);tone=1
            elif role=='wood':
                if (x*2+y//5+idx)%7==0:c=mix(c,p['edge'],.2)
                if y%9==0:c=mix(c,p['trim'],.25)
            elif role in ('metal','blade','crystal_blade'):
                if 'stock' in ident and (x+y//2+idx)%6==0:c=mix(c,p['trim'],.25)
                if role=='crystal_blade':c=mix(c,p['accent'],.38 if (x//2+y//3)%3 else .60)
                if m['id']=='damascus_steel' and (x+y//2)%4==0:c=mix(c,p['edge'],.28)
                if m['id']=='bismuth':c=mix(c,[(205,143,181),(113,194,203),(219,182,99)][(x+y//3)%3],.35)
            elif role in ('rune','glass'):
                pulse=.18+.32*math.sin((frame+y*.13)*math.pi/4)**2
                c=mix(base,p['ivory'],pulse if (x+y)%4 else pulse+.15)
            im.putpixel((x,y),(*bright(c,tone),228 if role=='glass' else 255))
    return im

def ammo_entries():
    from arrow_v39 import ammo_entries as source
    return json.loads(json.dumps(source()).replace('/arrow_nocked','/arrow_crossbow').replace('item/ammunition/','item/ammunition/crossbow_'))

def stage(mid,kind):
    return {'type':'minecraft:composite','models':[{'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/{kind}'},
        {'type':'minecraft:range_dispatch','property':'metallurgia:crossbow_ammunition','fallback':{'type':'minecraft:empty'},'entries':ammo_entries()}]}

def item_node(mid):
    plain=lambda k:{'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/{k}'}
    # Ammunition is visible only once latched; native loading is a hand motion.
    pull={'type':'minecraft:range_dispatch','property':'minecraft:crossbow/pull','fallback':plain('crossbow_pulling_0'),
          'entries':[{'threshold':.58,'model':plain('crossbow_pulling_1')},{'threshold':1,'model':plain('crossbow_pulling_2')}]}
    using={'type':'minecraft:condition','property':'minecraft:using_item','on_true':pull,'on_false':plain('crossbow')}
    return {'type':'minecraft:select','property':'minecraft:charge_type','fallback':using,'cases':[{'when':'arrow','model':stage(mid,'crossbow_arrow')},{'when':'rocket','model':plain('crossbow_firework')}]}

def write_ammunition(assets):
    from generate_weapons import dump
    # Canonical arrow tip stays unchanged; translate its nock to the fixed rail.
    for mid in DESIGNS:
        model=json.loads((assets/f'models/item/weapons/{mid}/arrow.json').read_text())
        length=model['metallurgia:arrow_length'];dy=9.8-(8-length)
        for face in model['mesh_faces']:
            for v in face['vertices']:v[1]=round(v[1]+dy,5);v[2]=round(v[2]+NOCK_Z-8,5)
        fit(None,model['display']);model.pop('metallurgia:arrow_item_grip',None)
        model['metallurgia:arrow_nock']=[8,9.8,NOCK_Z];model['metallurgia:arrow_tip']=[8,9.8+length,NOCK_Z]
        dump(assets/f'models/item/weapons/{mid}/arrow_crossbow.json',model)
    for mid in ('vanilla','tipped','spectral'):
        model=json.loads((assets/f'models/item/ammunition/{mid}.json').read_text())
        for face in model['mesh_faces']:
            face['vertices']=[[round(y,5),round(9.8+8-x,5),round(z+NOCK_Z-4,5)] for x,y,z in face['vertices']]
        fit(None,model['display']);dump(assets/f'models/item/ammunition/crossbow_{mid}.json',model)


