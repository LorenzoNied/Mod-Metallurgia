"""V44: 20 sword-length cleavers alongside 36 compact and medium profiles."""
import math
from PIL import Image
from greatsword_v9 import magical
# Blade length, width, grip length, profile, openings, root ornament.
DESIGNS={
 'tin':(20,6.5,6.5,'butcher','hole','rivets'),
 'lead':(25,12,8,'slab','paired','bastion'),
 'zinc':(23,7,7,'clipped','stitch','fork'),
 'silver':(48, 8, 10.5, 'beak', 'glyph', 'moon'),
 'nickel':(24,8.5,7.5,'shoulder','gate','rails'),
 'cobalt':(54, 9, 12, 'falchion', 'stitch', 'feathers'),
 'titanium':(56, 7.5, 12, 'machete', 'gate', 'fins'),
 'platinum':(29,9.5,8.5,'royal','hole','crown'),
 'brasanium':(60, 13, 14, 'fang', 'glyph', 'claws'),
 'umbralium':(33,11,9.5,'reaper','paired','moon'),
 'tungsten':(58, 15, 14, 'slab', 'gate', 'bastion'),
 'astralium':(68, 12, 16, 'comet', 'paired', 'stars'),
 'chromium':(26,7.5,7.5,'clipped','fuller','rails'),
 'bismuth':(27,11,8,'terrace','stitch','steps'),
 'orichalcum':(32,11,9,'falchion','glyph','fins'),
 'mithril':(62, 8.5, 14, 'machete', 'paired', 'feathers'),
 'adamantite':(61, 14, 14, 'fang', 'stitch', 'claws'),
 'luminium':(30,9,8,'beak','hole','roots'),
 'ignite':(66, 15, 15.5, 'pyre', 'glyph', 'flame'),
 'glacite':(38,12,10.5,'prism','paired','prisms'),
 'umbrite':(37,12,10.5,'reaper','broken','moon'),
 'solarite':(35,12,10,'royal','gate','rays'),
 'fulgurite':(57, 10, 13, 'lightning', 'glyph', 'circuit'),
 'abyssite':(40,13,11,'tide','paired','fins'),
 'resolvite':(34,13,10,'shoulder','gate','bastion'),
 'couragite':(33,12,9.5,'royal','stitch','feathers'),
 'furorite':(41,16,11.5,'fang','broken','claws'),
 'esperite':(36,10.5,10,'falchion','glyph','roots'),
 'gold':(23,9,7,'royal','hole','rays'),
 'copper':(21,7,6.5,'butcher','stitch','rivets'),
 'iron':(24,8,7.5,'butcher','hole','rivets'),
 'bronze':(26,9.5,8,'beak','hole','fins'),
 'brass':(25,8.5,7.5,'shoulder','gate','fork'),
 'electrum':(29,10,8.5,'clipped','glyph','rays'),
 'steel':(48, 10, 11, 'shoulder', 'stitch', 'rails'),
 'nickel_steel':(32,12,9,'slab','paired','bastion'),
 'tungsten_carbide':(67, 17, 16, 'terrace', 'gate', 'steps'),
 'aurorite':(70, 12.5, 17, 'comet', 'paired', 'stars'),
 'stainless_steel':(27,8,8,'machete','hole','fork'),
 'damascus_steel':(55, 10.5, 12.5, 'falchion', 'fuller', 'feathers'),
 'vaporite':(41,13,11.5,'pyre','paired','duality'),
 'eclipsite':(40,14,11.5,'reaper','gate','moon'),
 'tempestite':(69, 12.5, 16, 'lightning', 'glyph', 'circuit'),
 'jade':(26,9,8,'terrace','hole','roots'),
 'ruby':(29,11,8.5,'royal','glyph','crown'),
 'sapphire':(32,10,9,'tide','stitch','fins'),
 'topaz':(28,9.5,8,'clipped','hole','rays'),
 'emerald':(30,10,8.5,'terrace','paired','roots'),
 'amethyst':(31,11.5,9,'prism','glyph','prisms'),
 'quartz':(25,9,7.5,'prism','hole','prisms'),
 'ethereal_crystal':(72, 13, 17, 'seraph', 'paired', 'feathers'),
 'blood_crystal':(68, 17, 16, 'fang', 'glyph', 'claws'),
 'void_crystal':(71, 14, 16.5, 'reaper', 'broken', 'fractures'),
 'solar_crystal':(41,15,11.5,'royal','gate','rays'),
 'glacial_crystal':(74, 14, 17.5, 'prism', 'paired', 'prisms'),
 'spirit_crystal':(69, 13, 16, 'ritual', 'glyph', 'torii'),
}

# Long variants keep the same single-edge language and native palm solver.
LONG_SWORDS={'damascus_steel', 'tungsten_carbide', 'astralium', 'tempestite', 'fulgurite', 'ignite', 'titanium', 'steel', 'adamantite', 'spirit_crystal', 'tungsten', 'mithril', 'cobalt', 'aurorite', 'ethereal_crystal', 'glacial_crystal', 'void_crystal', 'blood_crystal', 'brasanium', 'silver'}
SWORD_POINTS={'damascus_steel', 'mithril', 'astralium', 'tempestite', 'cobalt', 'fulgurite', 'aurorite', 'ethereal_crystal', 'glacial_crystal', 'adamantite', 'titanium', 'blood_crystal', 'steel', 'spirit_crystal', 'silver'}

def hilt_profile(mid):
 from greatsword_hilts_v10 import HILTS
 d=DESIGNS[mid];v=list(HILTS[mid]);v[0]='Cutelo — '+v[0]
 v[2]=round(4.5+d[1]*.55,2);v[3]*=.58;v[7]=None
 return tuple(v)

def silhouette(shape,L,W,y):
 from weapon_mesh import Polygon
 # Normalized spine, crown, single cutting edge and heel.
 P={
 'butcher':[(-.28,0),(-.28,.95),(-.12,1),(.72,1),(.72,.10),(.45,0)],
 'slab':[(-.28,0),(-.38,.12),(-.38,.92),(-.16,1),(.72,.98),(.72,.08),(.40,0)],
 'clipped':[(-.28,0),(-.28,.84),(.06,1),(.72,.97),(.72,.12),(.48,0)],
 'shoulder':[(-.20,0),(-.20,.12),(-.38,.12),(-.38,.91),(-.12,1),(.72,1),(.72,.15),(.50,.15),(.50,0)],
 'beak':[(-.25,0),(-.30,.78),(-.44,.95),(-.32,1),(.72,.99),(.80,.84),(.68,.64),(.66,.13),(.43,0)],
 'falchion':[(-.28,0),(-.26,.68),(-.40,.94),(-.18,1),(.65,1),(.80,.84),(.76,.60),(.62,.18),(.43,0)],
 'machete':[(-.26,0),(-.24,.84),(-.04,1),(.60,.98),(.76,.85),(.65,.28),(.45,0)],
 'royal':[(-.25,0),(-.32,.12),(-.32,.83),(-.44,.90),(-.20,1),(.55,1),(.76,.90),(.68,.14),(.44,0)],
 'fang':[(-.22,0),(-.45,.10),(-.28,.19),(-.44,.29),(-.28,.37),(-.43,.48),(-.30,.60),(-.42,.87),(-.18,1),(.76,.96),(.80,.80),(.72,.20),(.45,0)],
 'reaper':[(-.24,0),(-.30,.55),(-.44,.82),(-.36,1),(.62,1),(.80,.88),(.60,.91),(.72,.68),(.65,.20),(.44,0)],
 'comet':[(-.24,0),(-.30,.20),(-.30,.77),(-.43,.94),(-.06,1),(.78,.97),(.68,.78),(.70,.16),(.44,0)],
 'terrace':[(-.24,0),(-.24,.14),(-.40,.14),(-.40,.42),(-.31,.42),(-.31,.70),(-.21,.70),(-.21,1),(.71,1),(.71,.12),(.44,0)],
 'pyre':[(-.25,0),(-.43,.12),(-.27,.23),(-.40,.38),(-.23,.50),(-.38,.65),(-.22,.91),(-.30,1),(.66,.97),(.81,.83),(.70,.45),(.62,.12),(.44,0)],
 'prism':[(-.25,0),(-.35,.16),(-.28,.86),(-.13,1),(.45,1),(.72,.88),(.70,.14),(.42,0)],
 'lightning':[(-.24,0),(-.42,.20),(-.26,.32),(-.40,.48),(-.24,.60),(-.40,.82),(-.16,1),(.76,.96),(.69,.70),(.73,.42),(.63,.12),(.43,0)],
 'tide':[(-.25,0),(-.38,.18),(-.28,.40),(-.40,.68),(-.28,.94),(-.06,1),(.68,.97),(.78,.82),(.72,.55),(.67,.17),(.44,0)],
 'seraph':[(-.23,0),(-.41,.13),(-.26,.24),(-.41,.35),(-.26,.48),(-.38,.62),(-.26,.83),(-.10,1),(.63,.97),(.77,.85),(.70,.42),(.63,.14),(.43,0)],
 'ritual':[(-.25,0),(-.25,.12),(-.42,.12),(-.42,.84),(-.26,.84),(-.26,1),(.64,1),(.75,.88),(.69,.17),(.44,0)],
 }
 return Polygon([(8+x*W,y+t*L) for x,t in P[shape]])

def build(w):
 from weapon_mesh import Polygon,Point
 from weapon_fantasy_v5 import voxel,line,frame
 from greatsword_v9 import extrude
 from greatsword_hilts_v10 import build_grip,build_guard
 from shapely.geometry import box
 m=w.m;mid=m['id'];L,W,H,shape,pattern,ornament=DESIGNS[mid];idx=list(DESIGNS).index(mid)
 profile=hilt_profile(mid);build_grip(w,H,profile);build_guard(w,H-.25,W,profile)
 start=H+1;depth=1.45 if W<10 else 1.75 if W<14 else 2
 region=silhouette(shape,L,W,start)
 if mid in SWORD_POINTS:
  from shapely.geometry import LineString
  # Keep the authored shoulders and spine below the last 8-10 units, then
  # finish the monoblade with a long diagonal point at its cutting side.
  tip_length=min(10,max(7.5,W*.62));shoulder=start+L-tip_length
  section=region.intersection(LineString([(-100,shoulder),(100,shoulder)]))
  left,_,right,_=section.bounds
  crown=Polygon([(left,shoulder),(right-.25,start+L),(right,shoulder)])
  region=region.intersection(box(-100,-100,100,shoulder)).union(crown)
  assert region.geom_type=='Polygon' and region.is_valid,mid
 voxel(w,'c43_tmp',region,'blade',depth,grid=.5);cells=set(map(tuple,w.meshes.pop()['voxel_cells']));whole=cells.copy();cuts=0
 def connected(candidate):
  seen={min(candidate)};stack=list(seen)
  while stack:
   x,y=stack.pop()
   for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
    if n in candidate and n not in seen:seen.add(n);stack.append(n)
  return seen==candidate
 def cut(x,y,ww,hh,glyph=False):
  nonlocal cuts,cells
  hole={(int(round(x*2))+dx,int(round(y*2))+dy) for dx in range(max(1,round(ww*2))) for dy in range(max(1,round(hh*2)))}
  if glyph:hole={(a,b) for a,b in hole if a==min(q[0] for q in hole) or b==min(q[1] for q in hole)}
  rim={(a+dx,b+dy) for a,b in hole for dx in (-1,0,1) for dy in (-1,0,1)}
  if hole and rim<=cells and connected(cells-hole):cells-=hole;cuts+=1
 bx=8+W*.08
 if pattern=='hole':cut(8-W*.12,start+L*.78,1.7,1.7)
 elif pattern=='stitch':
  for t in (.48,.74):cut(8-W*.10,start+L*t,1,1.5)
 elif pattern in ('paired','gate'):
  for t in ((.34,.65) if pattern=='paired' else (.42,)):
   cut(bx,start+L*t,1.5 if W>=11 else 1,L*(.16 if pattern=='paired' else .30))
 elif pattern in ('glyph','broken'):
  for j in range(2 if pattern=='glyph' else 3):cut(8-W*.07,start+L*(.30+j*.20),1.6 if W>10 else 1.1,2.5,True)
 if pattern=='broken':
  notch={(x,y) for x,y in cells if start+L*.50<y*.5<start+L*.55 and x*.5<8-W*.07}
  if notch and connected(cells-notch):cells-=notch
 # One thin cutting side, separate from the thick spine and broad blade.
 rows={}
 for x,y in cells:rows.setdefault(y,[]).append(x)
 edge={(x,y) for x,y in cells if x>=max(rows[y])-1 or y>=max(rows)-1 and x*.5>8+W*.28}
 core=cells-edge;assert core and edge and connected(cells),mid
 spec=dict(start=start,length=L,width=W,pattern=pattern,index=idx)
 for name,partcells,role,d in [('blade',core,'blade',depth),('cutting_edge',edge,'glass' if m['gem'] else 'edge',.48 if W<12 else .65)]:
  extrude(w,'c43_'+name,partcells,role,d);p=w.meshes[-1];p['cleaver_spec']=spec;p['cutouts']=cuts if name=='blade' else 0
  if magical(m):p['light_emission']=5 if role!='glass' else 9
 # Chased spine with three rivets or theme-specific raised structures.
 for z in (8-depth/2-.18,8+depth/2+.18):
  # Relief remains inside the solid blade instead of covering the openings.
  x=8-W*.18
  line(w,'c43_spine_rail',[(x,start+2),(x,start+L*.72)],.5,'engraved',.22,z,grid=.5)
  for t in (.13,.38,.63):w.c('c43_spine_pin',x,start+L*t,.5,.5,'trim',z=z,d=.32)
  if magical(m):
   for j in range(3):
    yy=start+3+j*3.5
    line(w,'c43_root_rune',[(8+W*.26,yy),(8+W*.26+.8,yy),(8+W*.26+.8,yy+1),(8+W*.26,yy+1.5)],.4,'rune',.18,z,grid=.5)
  # The ornamental root occupies a short part of the blade and socket.
  for s in (-1,1):
   ax=8+s*W*.19;ay=start+.3;height=4.5+idx%3
   if ornament in ('roots','feathers','fins','claws','prisms','flame'):
    points=[(8+s*.8,start-.4),(ax,ay+1.5),(ax+s*.5,ay+height)]
    line(w,'c43_graft_'+ornament,points,.5,'trim',.25,z,grid=.5)
    for j in range(2):
     xx=ax+s*.2*j;yy=ay+2+j*1.7
     voxel(w,'c43_graft_tip',[(xx,yy),(xx+s*1.6,yy+1.2),(xx+s*.5,yy+2.6)],'glass' if ornament=='prisms' and m['gem'] else 'wood' if ornament=='roots' else 'trim',.3,z,grid=.5)
   elif ornament in ('moon','stars','rays','crown','torii','fork'):
    line(w,'c43_root_arm',[(8+s*.8,start-.4),(ax,ay+1),(ax,ay+height)],.5,'trim',.25,z,grid=.5)
    if ornament in ('stars','rays'):line(w,'c43_ray',[(ax,ay+2),(ax+s*1.2,ay+3),(ax,ay+4)],.5,'rune',.28,z,grid=.5)
    elif ornament=='moon':line(w,'c43_moon_hook',[(ax,ay+2),(ax+s*1.2,ay+3),(ax+s*.5,ay+4)],.5,'metal',.3,z,grid=.5)
    elif ornament=='torii':w.c('c43_torii_roof',8,ay+3,W*.65,.5,'ivory',z=z,d=.3)
   elif ornament in ('bastion','rails','steps'):
    w.c('c43_root_brace',ax,ay,1,height,'engraved',z=z,d=.35)
    for j in range(2):w.c('c43_brace_rivet',ax,ay+1+j*2,.5,.5,'trim',z=z-.2 if z<8 else z+.2,d=.15)
   elif ornament in ('circuit','duality','fractures'):
    line(w,'c43_runic_circuit',[(8+s*.8,start),(ax,start+2),(ax+s, start+2),(ax+s,start+6)],.5,'rune',.25,z,grid=.5)
 # A few blades have extra teeth on the SPINE, preserving a clean cutting edge.
 if ornament in ('claws','prisms','flame','feathers'):
  for j in range(2+idx%2):
   yy=start+L*(.40+j*.15);xx=8-W*.28
   voxel(w,'c43_spine_crest',[(xx+.3,yy),(xx-1.6-idx%2*.5,yy+1),(xx-.5,yy+3),(xx+.4,yy+2)],'glass' if ornament=='prisms' and m['gem'] else 'metal',.65,grid=.5)
 # Long variants exceed the cuboid coordinate span. Exact flat extrusions
 # preserve the original square-section fittings and grip at full size.
 if mid in LONG_SWORDS:
  from shield_v37 import faceted_plate
  old_boxes=w.boxes;w.boxes=[]
  for b in old_boxes:
   assert 'rotation' not in b,b['name']
   x,y,z=b['from'];X,Y,Z=b['to'];n=len(w.meshes)
   faceted_plate(w,b['name'],box(x,y,X,Y),b['role'],Z-z,(z+Z)/2)
   for part in w.meshes[n:]:
    if b['role']=='gem' and w.epic:part['light_emission']=5
 # Store physical blade cells for connectivity verification; keep native hand clear.
 w.cleaver_cells=cells;w.cleaver_edge=edge;w.cleaver_depth=depth;w.cleaver_head_start=start
 w.v2_role='v43_cleaver_'+shape+'_'+pattern+'_'+ornament
 sx=.8+.2*m['width'];sy=.8+.2*m['length'];w.katana_grip=[8,(H-3)/sy,8];w.hilt=H/sy
 for p in w.boxes+w.meshes:
  if p['name'].startswith('g9_'):p['name']='c43_'+p['name'][3:]
  if 'voxel_cells' in p:p['author_transform']=[1/sx,1/sy,8-8/sx,0]
  if 'uv_size' in p:p['uv_size']=[p['uv_size'][0]/sx,p['uv_size'][1]/sy]
  for f in p.get('surfaces',[]):
   for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
   if 'uv_local' in f:f['uv_local']=[[u/sx,v/sy] for u,v in f['uv_local']]
  for key in ('from','to'):p[key][0]=8+(p[key][0]-8)/sx;p[key][1]/=sy
  if 'rotation' in p:
   o=p['rotation']['origin'];o[0]=8+(o[0]-8)/sx;o[1]/=sy

def fit(w,display):
 from katana_v6 import fit as fit_native
 fit_native(w,display)

def paint(w,h,role,m,face,frame,ident,part):
 from generate_weapons import mix,bright
 from greatsword_hilts_v10 import grip_color
 p=m['palette'];idx=list(DESIGNS).index(m['id']);spec=part.get('cleaver_spec')
 base=p.get({'blade':'metal','binding':'cloth','engraved':'trim','gem':'accent','glass':'metal','rune':'accent'}.get(role,role),p['metal'])
 im=Image.new('RGBA',(w,h))
 for y in range(h):
  for x in range(w):
   color=base;alpha=228 if role=='glass' else 255
   tone=1.13 if x==0 or y==0 else .76 if y==h-1 else 1
   if spec:
    xx=part['from'][0]+x+.5;yy=part['to'][1]-y-.5
    if role in ('glass','edge'):color=mix(p['metal'],p['ivory'],.62 if x%3==0 else .44)
    else:
     color=mix(base,p['edge'],.16 if xx<8 else .05)
     if (int(xx)+int(yy)//6+idx)%9==0:color=mix(color,p['edge'],.15)
     if m['gem']:color=mix(color,p['accent'],.30 if (x//3+y//5)%3 else .46)
     if m['id']=='damascus_steel' and (x+y//2)%4==0:color=mix(color,p['edge'],.34)
     if m['id']=='bismuth':color=mix(color,[(208,144,179),(104,191,205),(219,178,97)][(x//3+y//4)%3],.32)
     if magical(m) and (int(xx)-int(yy)//4+idx)%9==0:color=mix(color,p['accent'],.45+.25*math.sin((frame+y*.1)*math.pi/4)**2)
    if m['id']=='vaporite':color=mix(color,(245,111,166) if x<w*.45 else (103,213,242),.35)
   elif ident=='c43_grip':color=grip_color(p,x,y,w,h,m,face,hilt_profile(m['id']));tone=1
   elif role=='rune':color=mix(base,p['ivory'],.25+.35*math.sin((frame+y*.1)*math.pi/4)**2)
   elif role=='wood':color=mix(p['cloth'],(79,69,38),.5)
   elif role=='engraved' and (x+y//3+idx)%4==0:color=mix(color,p['metal'],.4)
   tone*=dict(north=1,south=.93,east=.82,west=.9,up=1.06,down=.70)[face]
   im.putpixel((x,y),(*bright(color,tone),alpha))
 return im

def finish_pbr(albedo,normal,specular,m,frame,part):
 if 'cleaver_spec' not in part:return normal,specular
 for y in range(albedo.height):
  for x in range(albedo.width):
   r,g,b,a=specular.getpixel((x,y))
   if m['gem']:r,g,b=232,12,100
   if magical(m):a=round(60+25*math.sin((frame+y*.1)*math.pi/4)**2) if (x+y//4)%9 else round(170+40*math.sin(frame*math.pi/4)**2)
   specular.putpixel((x,y),(r,g,b,a))
 return normal,specular
