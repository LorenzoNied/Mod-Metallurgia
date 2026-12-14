"""Material-specific straight arrows, shared by inventory, bow and projectile."""
import copy,json,math,re
from pathlib import Path

# Length, head length/width, point profile, fletching profile.
DESIGNS={
 'tin':(18,3,1.6,'bodkin','square'),'lead':(28,5,3.2,'broad','barb'),
 'zinc':(19,3.5,1.8,'ridge','fork'),'silver':(23,4,2.1,'moon','wing'),
 'nickel':(21,3.8,2,'ridge','square'),'cobalt':(30,5,2.5,'leaf','wing'),
 'titanium':(25,4.8,1.5,'bodkin','razor'),'platinum':(27,4.5,2.4,'royal','crown'),
 'brasanium':(36,6.5,3.2,'fang','barb'),'umbralium':(33,6,2.6,'moon','crescent'),
 'tungsten':(35,6,3.5,'broad','square'),'astralium':(43,7.5,2.8,'star','wing'),
 'chromium':(23,4.5,1.7,'bodkin','razor'),'bismuth':(26,5,2.8,'terrace','fork'),
 'orichalcum':(31,5.5,2.8,'trident','wave'),'mithril':(38,6.5,2.1,'leaf','wing'),
 'adamantite':(38,7,3.6,'fang','barb'),'luminium':(28,5,2.3,'leaf','leaf'),
 'ignite':(40,7,3.4,'flame','barb'),'glacite':(39,7,2.8,'prism','prism'),
 'umbrite':(36,6.5,2.7,'moon','crescent'),'solarite':(37,6.5,3,'royal','crown'),
 'fulgurite':(35,6,2.2,'bolt','razor'),'abyssite':(39,7,3.2,'trident','wave'),
 'resolvite':(33,6,3,'ridge','square'),'couragite':(32,5.8,3,'royal','crown'),
 'furorite':(41,7.5,3.8,'fang','barb'),'esperite':(34,6,2.6,'leaf','leaf'),
 'gold':(20,3.8,2,'royal','crown'),'copper':(18.5,3.5,1.9,'leaf','leaf'),
 'iron':(21,4,2,'broad','square'),'bronze':(22,4.2,2.3,'leaf','wave'),
 'brass':(23,4,2.1,'ridge','fork'),'electrum':(28,5,2.5,'star','crown'),
 'steel':(26,5,2.3,'broad','razor'),'nickel_steel':(30,5.5,2.7,'ridge','fork'),
 'tungsten_carbide':(40,7,3.8,'terrace','square'),'aurorite':(42,7.3,2.8,'star','wing'),
 'stainless_steel':(24,4.6,1.8,'bodkin','razor'),'damascus_steel':(32,5.8,2.5,'leaf','wing'),
 'vaporite':(39,7,3,'prism','prism'),'eclipsite':(40,7.2,3.1,'moon','crescent'),
 'tempestite':(41,7,2.7,'bolt','wave'),'jade':(24,4.5,2.4,'leaf','leaf'),
 'ruby':(28,5.5,2.8,'royal','crown'),'sapphire':(30,5.8,2.7,'trident','wave'),
 'topaz':(26,5,2.2,'star','wing'),'emerald':(29,5.4,2.6,'terrace','leaf'),
 'amethyst':(31,6,2.9,'prism','prism'),'quartz':(23,4.8,2.4,'prism','fork'),
 'ethereal_crystal':(43.5,8,3,'leaf','wing'),'blood_crystal':(44,8,4,'fang','barb'),
 'void_crystal':(42,7.8,3.1,'moon','crescent'),'solar_crystal':(42.5,7.5,3.3,'royal','crown'),
 'glacial_crystal':(44,8,3.2,'prism','prism'),'spirit_crystal':(40,7,2.8,'ridge','fork'),
}


def build(w):
    from weapon_mesh import Polygon
    from shield_v37 import faceted_plate
    from pike_v15 import meshify
    from greatsword_v9 import magical
    m=w.m;L,H,W,shape,feather=DESIGNS[m['id']];idx=list(DESIGNS).index(m['id'])
    tail=8-L;root=8-H;w.hilt=2;w.arrow_length=L
    shaft=.5 if W<2.5 else .65
    w.c('f39_shaft',8,tail+.25,shaft,L-H+.3,'wood',d=shaft)
    for y in (tail+1,root-.7):w.c('f39_ferrule',8,y,shaft+.25,.55,'trim',d=shaft+.25)
    for s in (-1,1):w.c('f39_nock',8+s*.22,tail,.22,.75,'metal',d=.48)
    # A single pointed head with a fine edge. Broadheads, thorns, stars and
    # crystal facets vary geometrically; all share the exact same tip position.
    profiles={
      'bodkin':[(0,1),(.23,.15),(.17,0),(-.17,0),(-.23,.15)],
      'broad':[(0,1),(.5,.12),(.18,.22),(.12,0),(-.12,0),(-.18,.22),(-.5,.12)],
      'ridge':[(0,1),(.4,.45),(.4,.12),(.16,0),(-.16,0),(-.4,.12),(-.4,.45)],
      'leaf':[(0,1),(.3,.78),(.5,.42),(.35,.12),(0,0),(-.35,.12),(-.5,.42),(-.3,.78)],
      'moon':[(0,1),(.42,.55),(.5,.12),(.1,.3),(0,0),(-.1,.3),(-.5,.12),(-.42,.55)],
      'royal':[(0,1),(.25,.7),(.2,.45),(.5,.5),(.34,.1),(0,0),(-.34,.1),(-.5,.5),(-.2,.45),(-.25,.7)],
      'fang':[(0,1),(.5,.28),(.42,0),(.14,.2),(0,.1),(-.14,.2),(-.42,0),(-.5,.28)],
      'star':[(0,1),(.13,.55),(.5,.48),(.18,.26),(.26,0),(0,.15),(-.26,0),(-.18,.26),(-.5,.48),(-.13,.55)],
      'terrace':[(0,1),(.27,.6),(.27,.45),(.5,.45),(.5,.15),(.2,.15),(.2,0),(-.2,0),(-.2,.15),(-.5,.15),(-.5,.45),(-.27,.45),(-.27,.6)],
      'trident':[(0,1),(.15,.45),(.35,.35),(.5,.7),(.5,.14),(.2,0),(-.2,0),(-.5,.14),(-.5,.7),(-.35,.35),(-.15,.45)],
      'flame':[(0,1),(.2,.6),(.44,.75),(.4,.4),(.5,.27),(.25,0),(0,.1),(-.25,0),(-.5,.27),(-.4,.4),(-.44,.75),(-.2,.6)],
      'prism':[(0,1),(.4,.62),(.5,.26),(.24,0),(-.24,0),(-.5,.26),(-.4,.62)],
      'bolt':[(0,1),(.42,.45),(.18,.45),(.5,.12),(.12,0),(-.1,.28),(-.4,.2),(-.16,.6),(-.3,.6)],
    }
    def head(name,points,role,depth,z=8):
        faceted_plate(w,'f39_'+name,Polygon([(8+x*W,root+t*H) for x,t in points]),role,depth,z)
    head('head',profiles[shape],'crystal_blade' if m['gem'] else 'blade',.48)
    head('spine',[(0,.9),(.08,.45),(.06,.12),(-.06,.12),(-.08,.45)],'trim',.70)
    if magical(m):head('glyph',[(0,.68),(.09,.42),(0,.2),(-.09,.42)],'rune',.22,7.57)
    if m['gem']:head('crystal_facet',[(-.03,.78),(.30,.48),(.2,.22),(-.03,.16)],'glass',.2,8.32)
    # Four fletchings; the second opposed pair is rotated around the shaft.
    fL=3.4+idx%3*.45;fW=1.0+(idx%4)*.12
    fletch={
      'square':[(0,0),(1,0),(1,.75),(.1,1)],
      'fork':[(0,0),(1,.1),(.7,.35),(1,.65),(.1,1)],
      'wing':[(0,0),(1,.05),(.8,.5),(.25,1)],
      'barb':[(0,0),(1,-.15),(.65,.35),(1,.65),(.1,1)],
      'crown':[(0,0),(1,.1),(.55,.4),(1,.6),(.2,1)],
      'crescent':[(0,0),(1,.1),(.5,.5),(.65,.85),(.1,1)],
      'wave':[(0,0),(1,.1),(.7,.45),(.9,.65),(.15,1)],
      'leaf':[(0,0),(.8,.15),(1,.5),(.65,.8),(.1,1)],
      'prism':[(0,0),(1,.1),(.85,.65),(.1,1)],
      'razor':[(0,0),(.8,.05),(1,.25),(.1,1)],
    }
    for quarter in range(4):
        start=len(w.meshes)
        xy=[(8+.18+x*fW,tail+1.35+t*fL) for x,t in fletch[feather]]
        faceted_plate(w,'f39_fletching',Polygon(xy),'glass' if m['crystal'] and quarter%2 else 'ivory',.18,8)
        for part in w.meshes[start:]:
            a=quarter*math.pi/2
            for face in part['surfaces']:
                for v in face['vertices']:
                    x,z=v[0]-8,v[2]-8;v[0]=8+x*math.cos(a)-z*math.sin(a);v[2]=8+x*math.sin(a)+z*math.cos(a)
            # Give each rotated fin its own simple front mapping. Edge UVs are
            # authored separately so a fin turned into Z never has zero UV width.
            for face in part['surfaces']:
                vs=face['vertices'];origin=vs[0]
                if face['side']=='edge':
                    length=math.dist(vs[0],vs[1]);face['side']='north';face['uv_local']=[[0,0],[length,0],[length,.18],[0,.18]]
                else:
                    face['uv_local']=[[abs((v[0]-8)*math.cos(a)+(v[2]-8)*math.sin(a))-.18,(tail+1.35+fL)-v[1]] for v in vs]
                    face['side']='north'
            vertices=[v for f in part['surfaces'] for v in f['vertices']]
            part['from']=[min(v[j] for v in vertices) for j in range(3)];part['to']=[max(v[j] for v in vertices) for j in range(3)]
            part['uv_size']=[max(fL*1.3,fW+.4),fL*1.2+.2]
    if magical(m):
        for j in range(2):w.c('f39_shaft_rune',8,root-2-j*L*.2,.22,1.5,'rune',z=7.62,d=.12)
    meshify(w)
    sx=.8+.2*m['width'];sy=.8+.2*m['length']
    for part in w.meshes:
        for face in part['surfaces']:
            for v in face['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
            if 'uv_local' in face:face['uv_local']=[[u/sx,v/sy] for u,v in face['uv_local']]
        if 'uv_size' in part:part['uv_size']=[part['uv_size'][0]/sx,part['uv_size'][1]/sy]
        for key in ('from','to'):part[key][0]=8+(part[key][0]-8)/sx;part[key][1]/=sy
        if 'voxel_cells' in part:part['author_transform']=[1/sx,1/sy,8-8/sx,0]
    w.v2_role='v39_arrow_'+shape+'_'+feather+'_'+str(idx)


def paint(w,h,role,m,face,frame,ident,part):
    from generate_weapons import mix,bright
    from PIL import Image
    p=dict(m['palette']);idx=list(DESIGNS).index(m['id'])
    if m['id']=='astralium':p.update(metal=(31,47,86),trim=(183,202,227),accent=(125,189,255))
    if m['id']=='ethereal_crystal':p.update(metal=(225,221,210),trim=(222,186,108),accent=(198,140,247))
    alias={'blade':'metal','crystal_blade':'accent','binding':'cloth','wood':'cloth','glass':'accent','rune':'accent'}
    base=p.get(alias.get(role,role),p['metal']);im=Image.new('RGBA',(w,h))
    if role=='wood':base=mix(p['cloth'],(101,65,39),.7)
    for y in range(h):
        for x in range(w):
            c=base;tone=1.15 if x==0 or y==0 else .72 if x==w-1 else .95
            if role=='ivory':
                c=mix(p['ivory'],p['accent'],.16 if idx%2 else .06)
                if (y+idx)%3==0:c=mix(c,p['trim'],.42)
            if role in ('glass','crystal_blade','rune'):
                c=mix(base,p['ivory'],.28 if (x+y+frame)%7<2 else .08)
            if role=='wood' and y%5==0:c=mix(c,p['trim'],.22)
            im.putpixel((x,y),(*bright(c,tone),228 if role=='glass' else 255))
    return im


def fit_item(w,display):
    """The canonical tip origin must not leave the held/dropped item floating."""
    import numpy as np
    from generate_weapons import fit_first,fit_hands
    from bow_v29 import rotation
    L=w.arrow_length;grip=np.array([0,-L*.55,0]);basis=rotation([-90,180,0])
    fit_hands(w,display);fit_first(w,display)
    for hand,sign in (('righthand',1),('lefthand',-1)):
        d=display['thirdperson_'+hand];angles=list(d['rotation'])
        if sign<0:angles[1]*=-1;angles[2]*=-1
        matrix=rotation(angles)@np.diag(d['scale'])
        t=np.linalg.inv(basis)@np.array([-sign,8,0])-np.array([sign,2,-10])-matrix@grip
        if sign<0:t[0]*=-1
        d['translation']=[round(float(v),6) for v in t]
    scale=min(.85,18/L);r=rotation([0,0,-45]);t=-r@np.array([0,-L*.5,0])*scale
    display['gui']=dict(rotation=[0,0,-45],translation=[round(float(v),6) for v in t],scale=[scale]*3)
    display['ground']=dict(rotation=[0,0,90],translation=[-L*.2,1.5,0],scale=[.4]*3)


def write_nocked(model,mid,assets):
    from bow_v29 import fit
    L=DESIGNS[mid][0];nocked=copy.deepcopy(model)
    nocked.pop('metallurgia:arrow_item_grip',None)
    for f in nocked['mesh_faces']:
        f['vertices']=[[round(8-(y-8+L),5),x,round(z-4,5)] for x,y,z in f['vertices']]
    fit(type('Bow',(),{})(),nocked['display'])
    nocked['metallurgia:arrow_nock']=[8,8,4]
    nocked['metallurgia:arrow_length']=L
    nocked['metallurgia:arrow_tip']=[8-L,8,4]
    (assets/f'models/item/weapons/{mid}/arrow_nocked.json').write_text(json.dumps(nocked,separators=(',',':')),encoding='utf8')


def ammo_entries():
    from generate_weapons import ROOT
    text=(ROOT/'src/main/java/com/metallurgia/metal/Metal.java').read_text(encoding='utf8')
    ids=re.findall(r'^\s*[A-Z_]+\((?:Kind\.[A-Z_]+,\s*)?"([a-z_]+)"',text,re.M)
    entries=[]
    for code,mid in ((1,'vanilla'),(2,'tipped'),(3,'spectral')):
        entries.append({'threshold':code,'model':{'type':'minecraft:model','model':f'metallurgia:item/ammunition/{mid}'}})
    for mid in DESIGNS:
        entries.append({'threshold':100+ids.index(mid),'model':{'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/arrow_nocked'}})
    return sorted(entries,key=lambda e:e['threshold'])


def bow_stage(mid,stage):
    from bow_v29 import DESIGNS as BOWS
    body={'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/bow_pulling_{stage}'}
    dx=BOWS[mid][5]+.7+BOWS[mid][6]*stage/7
    ammo={'type':'minecraft:range_dispatch','property':'metallurgia:bow_ammunition','fallback':{'type':'minecraft:empty'},
          'transformation':{'translation':[dx/16,0,0],'left_rotation':[0,0,0,1],'right_rotation':[0,0,0,1],'scale':[1,1,1]},'entries':ammo_entries()}
    return {'type':'minecraft:composite','models':[body,ammo]}


def bow_node(mid):
    pulling={'type':'minecraft:range_dispatch','property':'metallurgia:bow_draw','fallback':bow_stage(mid,0),
             'entries':[{'threshold':i/7,'model':bow_stage(mid,i)} for i in range(1,8)]}
    return {'type':'minecraft:condition','property':'minecraft:using_item','on_false':{'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/bow'},'on_true':pulling}


def write_vanilla(assets):
    """Classic ammunition keeps the native projectile textures, including variants."""
    from bow_v29 import fit
    for mid,texture in (('vanilla','arrow'),('tipped','tipped_arrow'),('spectral','spectral_arrow')):
        faces=[]
        for a in (0,math.pi/2):
            vs=[]
            for x,side in ((8,-1),(8,1),(-8,1),(-8,-1)):
                vs.append([x,8+side*2*math.cos(a),4+side*2*math.sin(a)])
            uv=[[0,2.5],[0,0],[8,0],[8,2.5]]
            faces.append(dict(vertices=vs,uv=uv,texture='glass'))
            faces.append(dict(vertices=list(reversed(vs)),uv=list(reversed(uv)),texture='glass'))
        display={};fit(type('Bow',(),{})(),display)
        tex='minecraft:entity/projectiles/'+texture
        model=dict(parent='minecraft:block/block',ambientocclusion=False,display=display,elements=[],mesh_faces=faces,
                   textures=dict(atlas=tex,glass=dict(sprite=tex,force_translucent=True)),**{'fabric:type':'metallurgia:weapon_mesh'})
        path=assets/f'models/item/ammunition/{mid}.json';path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text(json.dumps(model,separators=(',',':')),encoding='utf8')
