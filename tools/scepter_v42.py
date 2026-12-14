"""Nineteen authored arcane scepters: pixel textures, square grips, faceted relics."""
import math,json
from pathlib import Path
# Shaft length, head radius, head rise, architectural motif, Portuguese title.
DESIGNS={
 'ignite':(31,6.0,14,'pyre','Coroa da fornalha'),
 'glacite':(35,5.2,15,'icicles','Agulhas do inverno'),
 'umbrite':(33,6.4,14,'crescent','Lua da penumbra'),
 'solarite':(30,6.0,14,'sun','Astrolábio do sol'),
 'fulgurite':(34,5.8,15,'lightning','Condutor das centelhas'),
 'abyssite':(37,6.2,15,'depths','Pérola das profundezas'),
 'resolvite':(29,5.6,13,'sanctum','Selo da vontade'),
 'couragite':(31,6.5,13,'lion','Asas do coração valente'),
 'furorite':(32,6.5,15,'maw','Mandíbula da fúria'),
 'esperite':(36,6.6,15,'tree','Árvore da esperança'),
 'vaporite':(38,6.0,16,'duality','Relicário de fogo e geada'),
 'eclipsite':(35,7.0,15,'eclipse','Olho do eclipse'),
 'tempestite':(39,6.2,16,'vortex','Espiral da tempestade'),
 'ethereal_crystal':(40,7.8,17,'seraph','Relicário do serafim'),
 'blood_crystal':(36,7.0,16,'dragon','Coração do dragão'),
 'void_crystal':(41,7.2,17,'void','Constelação do vazio'),
 'solar_crystal':(38,7.6,17,'imperial','Coroa da estrela solar'),
 'glacial_crystal':(39,6.8,18,'snowflake','Prisma do inverno eterno'),
 'spirit_crystal':(37,7.0,16,'shrine','Santuário das almas'),
}
GRIP=[8,8,8]
NATIVE=json.loads(Path(__file__).with_name('scepter_native_v42.json').read_text())['display']

def build(w):
 from weapon_mesh import Polygon,LineString
 from shield_v37 import faceted_plate
 from bow_curve_v35 import bar
 from shapely.geometry import box
 m=w.m;mid=m['id'];shaft,r,rise,theme,title=DESIGNS[mid];idx=list(DESIGNS).index(mid)
 w.v2_role='v42_scepter_'+theme;w.katana_grip=[8,8/(.8+.2*m['length']),8];w.hilt=16/(.8+.2*m['length'])
 cy=shaft+rise*.49
 def panel(name,points,role='trim',d=.65,z=8,moving=False):
  region=points if hasattr(points,'geom_type') else Polygon(points)
  start=len(w.meshes);faceted_plate(w,'s42_'+name,region,role,d,z)
  for p in w.meshes[start:]:
   p['moving']=moving;p['cutouts']=len(getattr(region,'interiors',[]))
   if role in ('glass','gem'):p['light_emission']=9
  return w.meshes[-1]
 def path(name,points,width=.7,role='trim',d=.65,z=8):
  return panel(name,LineString(points).buffer(width/2,cap_style=3,join_style=2),role,d,z)
 def diamond(name,x,y,rx,ry,role='glass',d=1.8,z=8,moving=False):
  points=[(x,y+ry),(x+rx*.85,y+ry*.3),(x+rx,y-ry*.18),(x,y-ry),(x-rx,y-ry*.18),(x-rx*.85,y+ry*.3)]
  if name=='focus':
   shapes={
    'pyre':[(0,1.35),(.45,.55),(.7,.8),(1,0),(.5,-.8),(0,-1),(-.8,-.5),(-1,.2),(-.4,.8)],
    'depths':[(math.cos(a*math.tau/12),math.sin(a*math.tau/12)*.65) for a in range(12)],
    'lion':[(0,.6),(.5,1),(1,.5),(.8,-.2),(0,-1),(-.8,-.2),(-1,.5),(-.5,1)],
    'dragon':[(0,.65),(.6,1),(1,.35),(.65,-.4),(0,-1.2),(-.65,-.4),(-1,.35),(-.6,1)],
    'maw':[(0,1),(1,.4),(.7,-.3),(0,-1.25),(-.7,-.3),(-1,.4)],
    'shrine':[(-.7,1),(.7,1),(1,.4),(.85,-.7),(0,-1),(-.85,-.7),(-1,.4)],
    'sanctum':[(-.6,1),(.6,1),(1,.65),(1,-.65),(.6,-1),(-.6,-1),(-1,-.65),(-1,.65)],
    'eclipse':[(math.cos(a*math.tau/10),math.sin(a*math.tau/10)*.8) for a in range(10)],
    'imperial':[(0,1.2),(.35,.5),(1,.4),(.5,-.2),(.65,-.9),(0,-.55),(-.65,-.9),(-.5,-.2),(-1,.4),(-.35,.5)],
   }
   if theme in shapes:points=[(x+a*rx,y+b*ry) for a,b in shapes[theme]]
  panel(name,points,role,d,z,moving)
  # Separate flat facets and a narrow emissive centre; physical opaque bezel.
  for sign in (-1,1):
   zz=z+sign*(d/2+.07)
   panel(name+'_facet',[(x,y+ry*.85),(x+rx*.55,y+ry*.2),(x,y-ry*.72)],'rune',.09,zz,moving)
 def ring(name,x,y,rx,ry,width=.7,start=0,end=math.tau,role='trim',z=8):
  count=max(4,round((end-start)/math.tau*16))
  pts=[(x+rx*math.cos(start+(end-start)*i/count),y+ry*math.sin(start+(end-start)*i/count)) for i in range(count+1)]
  return path(name,pts,width,role,.8,z)
 def leaf(name,x,y,dx,dy,role='trim',z=8):
  return panel(name,[(x,y),(x+dx*.18-dy*.17,y+dy*.45+dx*.17),(x+dx,y+dy),(x+dx*.6+dy*.16,y+dy*.5-dx*.16)],role,.55,z)
 def rays(count,long=2.5):
  for j in range(count):
   a=math.tau*j/count;cs,sn=math.cos(a),math.sin(a)
   panel('ray',[(8+cs*(r-.2)-sn*.5,cy+sn*(r-.2)+cs*.5),(8+cs*(r+long),cy+sn*(r+long)),(8+cs*(r-.2)+sn*.5,cy+sn*(r-.2)-cs*.5)],'trim',.8)
   diamond('ray_gem',8+cs*r,cy+sn*r,.38,.6,'rune',.5)
 # Square-section shaft and wrapped hand zone remain straight and narrow.
 panel('shaft',box(7.5,-1,8.5,shaft+1),'wood' if theme in ('tree','shrine','depths') else 'metal',1)
 panel('grip',box(7.36,3,8.64,13),'binding',1.15)
 for y in (2.5,13):panel('grip_ferrule',box(7.15,y,8.85,y+.55),'trim',1.5)
 panel('butt_cap',[(7.15,1),(8.85,1),(9,-1),(8,-3.2-idx%3*.25),(7,-1)],'engraved',1.5)
 diamond('butt_seal',8,-.5,.48,1.1,'rune',.3,7.13)
 for j in range(3+idx%3):
  y=15+(shaft-19)*j/(2+idx%3)
  panel('haft_band',box(7.1,y,8.9,y+.5),'trim',1.4)
  for z in (7.42,8.58):
   path('haft_inlay',[(7.75,y+.8),(7.75,y+2.5),(8.25,y+3),(8.25,y+3.8)],.23,'rune',.13,z)
 # Long socket with runic plates on BOTH faces.
 panel('socket',[(6.8,shaft-3),(7.2,shaft+1.2),(8,shaft+2.4),(8.8,shaft+1.2),(9.2,shaft-3),(8,shaft-5)],'engraved',1.65)
 for z in (7.06,8.94):
  diamond('socket_sigil',8,shaft-1.4,.65,1.5,'rune',.12,z)
  for s in (-1,1):path('socket_border',[(8+s*.6,shaft-3),(8+s*.8,shaft-.3),(8+s*.45,shaft+1)],.25,'trim',.18,z)
 # A different open head architecture for every compatible material.
 if theme=='pyre':
  for s in (-1,1):
   path('obsidian_crown',[(8,shaft),(8+s*r*.7,shaft+2),(8+s*r,shaft+7),(8+s*r*.68,shaft+10),(8+s*r*.85,shaft+rise)],1.25,'metal',1.5)
   leaf('flame',8+s*r*.7,shaft+5,-s*2,8,'rune')
  leaf('central_flame',8,cy-3,1,8,'gem')
 elif theme=='icicles':
  path('frost_yoke',[(8-r,shaft+5),(8-r*.6,shaft+1),(8+r*.6,shaft+1),(8+r,shaft+5)],1.1)
  for j in (-1,0,1):diamond('icicle',8+j*r*.72,cy+abs(j),1.1 if j else 1.6,6.7 if not j else 4.5,'glass',1.4)
 elif theme in ('crescent','eclipse','void'):
  ring('crescent',8,cy,r,rise*.47,1.25,math.pi*.27,math.pi*1.82,'metal')
  ring('crescent_inlay',8,cy,r-.75,rise*.47-.75,.25,math.pi*.28,math.pi*1.78,'rune',7.25)
  path('crescent_stem',[(8,shaft),(8-r*.65,shaft+2),(8-r*.92,cy-2)],1)
  if theme=='eclipse':
   ring('solar_half',8,cy,r+1,rise*.47+1,.65,-math.pi*.4,math.pi*.4)
   for j in range(3):leaf('eclipse_ray',8+r*.8,cy+(j-1)*3,3.4,1.4*(j-1))
  if theme=='void':
   for j in range(3):diamond('orbit_shard',8+r*.75,cy+(j-1)*5,.85,1.8,'glass',1,moving=True)
   ring('broken_orbit',8,cy,r*.7,r*.7,.4,math.pi*1.1,math.pi*1.95,'trim',9)
 elif theme in ('sun','imperial'):
  ring('sun_halo',8,cy,r,r,.85)
  ring('inner_halo',8,cy,r-1.3,r-1.3,.35,role='rune',z=7.3)
  rays(8 if theme=='sun' else 12,2 if theme=='sun' else 3)
  path('sun_pedestal',[(8-r*.5,shaft+1),(8,shaft-1),(8+r*.5,shaft+1)],1)
 elif theme=='lightning':
  for s in (-1,1):path('lightning_rod',[(8+s*.7,shaft),(8+s*r,shaft+5),(8+s*r*.5,shaft+7),(8+s*r*.85,shaft+11),(8+s*.5,shaft+rise)],.85,'metal',1)
  path('lightning_arc',[(6,shaft+4),(9,shaft+7),(7,shaft+9),(10,shaft+12)],.4,'rune',.3,6.8)
 elif theme=='depths':
  for s in (-1,1):
   path('tentacle',[(8,shaft),(8+s*r*.85,shaft+2),(8+s*r,cy+2),(8+s*r*.65,cy+5),(8+s*2,cy+4)],.95,'metal',1.3)
   for j in range(3):leaf('abyssal_fin',8+s*r*.9,shaft+3+j*2.5,s*2.5,2.3,'trim')
  ring('pearl_ring',8,cy,r*.6,r*.6,.5,z=9.2)
 elif theme=='sanctum':
  shape=[(8-r,shaft+1),(8-r,shaft+10),(8-r*.5,shaft+rise),(8+r*.5,shaft+rise),(8+r,shaft+10),(8+r,shaft+1),(8,shaft-1)]
  outer=Polygon(shape);panel('sanctum_frame',outer.difference(outer.buffer(-1,join_style=2)),'ivory',1.4)
  for s in (-1,1):panel('buttress',[(8+s*r,shaft+2),(8+s*(r+2),shaft+2),(8+s*(r+.5),shaft+10)],'trim',1)
  path('sanctum_cross',[(8-r*.7,shaft+rise-2),(8+r*.7,shaft+rise-2)],.65)
 elif theme in ('lion','seraph'):
  for s in (-1,1):
   path('wing_root',[(8,shaft),(8+s*r*.6,shaft+3),(8+s*r*.7,cy+3)],1)
   for j in range(3 if theme=='lion' else 4):
    leaf('feather',8+s*(1.5+j*.8),shaft+2+j*.7,s*(r-j*.55),7+j*1.8,'ivory' if theme=='seraph' else 'trim')
    leaf('feather_inlay',8+s*(2+j*.8),shaft+3+j*.8,s*(r-j*.65)*.65,4+j,'rune',7.55)
  if theme=='seraph':ring('seraph_halo',8,cy+5,3.4,2,.45,role='trim',z=9.5)
 elif theme in ('maw','dragon'):
  for s in (-1,1):
   path('jaw',[(8,shaft),(8+s*r*.7,shaft+3),(8+s*r,cy+1),(8+s*r*.7,cy+5)],1.5,'metal',1.8)
   leaf('horn',8+s*r*.7,cy+4,s*2.4,6,'metal')
   for j in range(3):leaf('fang',8+s*(r*.65+j*.3),shaft+3+j*2.2,-s*2.4,2,'ivory')
   for j in range(2):leaf('rear_spike',8+s*r*.8,shaft+3+j*3,s*3.3,3,'trim',9.2)
  if theme=='dragon':leaf('brow',8,cy+5,0,4,'metal')
 elif theme=='tree':
  for s in (-1,1):
   path('branch',[(8,shaft-3),(8+s*2,shaft+2),(8+s*r*.7,cy),(8+s*r,cy+5),(8+s*3,cy+7)],.95,'wood',1.3)
   for j in range(3):leaf('leaf',8+s*(2+j*1.2),shaft+1+j*3,s*(3.3-j*.3),3.5,'gem')
   path('root',[(8,shaft-6),(8+s*1.8,shaft-1),(8+s*1.3,shaft+3)],.5,'trim',.65,7.2)
 elif theme=='duality':
  for s in (-1,1):
   pts=[(8+s*.5,shaft),(8+s*r,shaft+4),(8+s*r*.7,cy+3),(8+s*r*.9,cy+7),(8+s*.8,shaft+rise)]
   path('fire_fork' if s<0 else 'ice_fork',pts,1,'metal',1.3)
   leaf('fire_crystal' if s<0 else 'ice_crystal',8+s*r*.75,cy-1,-s*1.8,7,'glass')
  ring('fusion_seal',8,cy,3.5,4,.5,z=9.4)
 elif theme=='vortex':
  for s in (-1,1):
   pts=[(8+s*r*math.sin(t*math.pi*1.4),shaft+t*rise,8+s*1.4*math.sin(t*math.tau)) for t in [j/16 for j in range(17)]]
   bar(w,'s42_storm_helix',pts,.85,.75,'trim')
   for j in range(2):leaf('storm_fin',8+s*r*.7,shaft+5+j*5,s*3,3,'metal')
  path('storm_arc',[(6,cy-4),(9,cy-1),(7,cy+1),(10,cy+4)],.4,'rune',.3,6.5)
 elif theme=='snowflake':
  for s in (-1,1):
   path('ice_antler',[(8,shaft),(8+s*r*.7,shaft+3),(8+s*r,cy+3),(8+s*r*.65,shaft+rise)],.8,'trim',1)
   for j in range(2):diamond('ice_branch',8+s*(r*.65+j*.8),cy-1+j*4,.8,3,'glass',1.1)
  for j in range(6):
   a=math.tau*j/6;cs,sn=math.cos(a),math.sin(a)
   path('snow_ray',[(8+cs*2,cy+sn*2),(8+cs*5,cy+sn*5)],.5,'ivory',.5,9.5)
 elif theme=='shrine':
  for s in (-1,1):
   panel('torii_pillar',box(8+s*4-.5,shaft+2,8+s*4+.5,shaft+rise-1),'metal',1.25)
   path('shrine_rope',[(8+s*4,cy+3),(8+s*6,cy),(8+s*5,cy-3)],.35,'ivory',.4,7.5)
   panel('talisman',[(8+s*5.5,cy-2),(8+s*4.5,cy-2),(8+s*4.5,cy-6),(8+s*5.5,cy-5)],'ivory',.25,7.5)
   path('talisman_rune',[(8+s*5,cy-2.5),(8+s*5,cy-4.5)],.25,'rune',.15,7.28)
  path('torii_roof',[(8-r,shaft+rise),(8-r*.5,shaft+rise-1),(8+r*.5,shaft+rise-1),(8+r,shaft+rise)],1.1)
  path('torii_crossbar',[(3,shaft+rise-3),(13,shaft+rise-3)],.7)
  path('shrine_base',[(4,shaft+2),(8,shaft),(12,shaft+2)],1)
 # Layered arm fittings: tiny square rivets, chased border, open hanging relic.
 for side in (-1,1):
  xx=8+side*(r*.68);yy=shaft+3
  for zz in (7.18,8.82):
   diamond('shoulder_bezel',xx,yy,.72,.92,'engraved',.25,zz)
   diamond('shoulder_rune',xx,yy,.28,.45,'rune',.16,zz+(-.22 if zz<8 else .22))
 # Each secondary relic has its own outline, clear of the player's wrapped grip.
 hy=18+(idx%3);side=-1 if idx%2 else 1;xx=8+side*2.2
 path('relic_link',[(8,hy+3),(xx,hy+2),(xx,hy)],.3,'trim',.4,8)
 if theme in ('tree','depths'):
  for k in range(2):leaf('hanging_leaf',xx,hy-k,side*1.7,-2.1,'gem')
 elif theme in ('maw','dragon','pyre'):
  leaf('hanging_fang',xx,hy,side*.6,-3.4,'ivory')
 elif theme in ('crescent','eclipse','void'):
  ring('hanging_moon',xx,hy-1,1.1,1.4,.35,.4,math.tau-.4,'trim')
 elif theme in ('sun','imperial','lion','seraph'):
  ring('hanging_sun',xx,hy-1,1.15,1.15,.3)
  diamond('hanging_light',xx,hy-1,.35,.6,'rune',.4)
 elif theme=='shrine':
  panel('prayer_tag',[(xx-.55,hy),(xx+.55,hy),(xx+.55,hy-3),(xx,hy-2.6),(xx-.55,hy-3)],'ivory',.3)
  path('prayer_glyph',[(xx,hy-.3),(xx,hy-2)],.25,'rune',.15,7.75)
 elif theme in ('icicles','snowflake','duality'):
  diamond('hanging_ice',xx,hy-1,.65,2,'glass',.8)
 else:
  path('hanging_knot',[(xx,hy),(xx+1,hy-1),(xx,hy-2),(xx-1,hy-1),(xx,hy)],.3,'trim',.45)
 # A fine runic keyline follows the exposed front and rear head architectures.
 for side in (-1,1):
  if theme in ('pyre','maw','dragon','depths','tree','snowflake'):
   for zz in (7.3,8.7):
    path('head_keyline',[(8+side*r*.65,shaft+3),(8+side*(r-.4),cy),(8+side*r*.7,cy+3)],.22,'rune',.12,zz)
 # Faceted magical focus, all face highlights travel with the suspended relic.
 if theme!='icicles':diamond('focus',8,cy,1.65 if theme not in ('seraph','imperial') else 2.1,3.5 if theme!='dragon' else 4,'glass' if m['crystal'] else 'gem',2.3,moving=m['crystal'])
 # Inscriptions engraved into raised shoulder plates, with pixel-shaped glyphs.
 for z in (6.98,9.02):
  for s in (-1,1):
   panel('rune_tablet',[(8+s*1.3,shaft-2),(8+s*2.7,shaft),(8+s*2.3,shaft+2),(8+s*.9,shaft)],'metal',.35,z)
   path('glyph',[(8+s*1.5,shaft-.8),(8+s*2.2,shaft),(8+s*1.4,shaft+.8)],.28,'rune',.15,z+(-.25 if z<8 else .25))
 # Cancel global material scaling: these are authored physical dimensions.
 sx=.8+.2*m['width'];sy=.8+.2*m['length']
 for p in w.meshes:
  if 'uv_size' in p:p['uv_size']=[p['uv_size'][0]/sx,p['uv_size'][1]/sy]
  for f in p['surfaces']:
   for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
   if 'uv_local' in f:f['uv_local']=[[u/sx,v/sy] for u,v in f['uv_local']]
  for key in ('from','to'):p[key][0]=8+(p[key][0]-8)/sx;p[key][1]/=sy

def fit(w,display):
 import numpy as np
 from bow_v29 import rotation
 from crossbow_grip_v41 import actual
 grip=np.array(GRIP,dtype=float)-8+np.array(w.shift)
 for context,native in NATIVE.items():
  left=context.endswith('lefthand');matrix,nt=actual(native,left)
  # Map the upright staff to the native sword's diagonal, preserving its palm.
  rn=matrix@rotation([0,0,-45]);translation=nt+matrix@(np.array([3.5,3.5,8])-8)-rn@grip
  angles=[0,-90,10 if context.startswith('third') else -20]
  if left:angles[1]*=-1;angles[2]*=-1;translation[0]*=-1
  display[context]=dict(rotation=angles,translation=[round(float(v),6) for v in translation],scale=native['scale'])

def paint(w,h,role,m,face,frame,ident,part):
 from PIL import Image
 from generate_weapons import mix,bright
 p=m['palette'];idx=list(DESIGNS).index(m['id'])
 base=p.get({'binding':'cloth','rune':'accent','glass':'accent','gem':'accent'}.get(role,role),p['metal'])
 if role=='wood':base=mix(p['cloth'],(65,47,36),.65)
 if role=='ivory':base=mix(p['ivory'],p['trim'],.1)
 if 'ice_' in ident:base=(108,209,233)
 if 'fire_' in ident:base=(238,106,147)
 im=Image.new('RGBA',(w,h))
 for y in range(h):
  for x in range(w):
   c=base;tone=1.18 if x==0 or y==0 else .65 if x==w-1 or y==h-1 else 1
   if role=='binding':
    c=mix(p['cloth'],p['trim'],.30 if (x+y//2+idx)%5==0 else .04)
    if y%5==idx%5:c=bright(c,.7)
   elif role in ('metal','engraved'):
    if x==w//2:c=mix(c,p['edge'],.18)
    if role=='engraved' and ((x+idx)%4==0 and y%5 in (1,2,3) or y%5==2 and x%4<2):c=mix(p['cloth'],p['accent'],.35)
   elif role=='trim':
    if y%6==idx%6:c=mix(c,p['edge'],.22)
   elif role in ('glass','gem','rune'):
    pulse=.20+.32*math.sin((frame+(y//3)*.35)*math.pi/4)**2
    facet=(x+y//3+idx)%5
    c=mix(c,p['ivory'],pulse+(.18 if facet==0 else 0))
    if role=='glass' and (x*2-y//2)%7==0:c=mix(c,p['edge'],.27)
   im.putpixel((x,y),(*bright(c,tone),228 if role=='glass' else 255))
 return im
