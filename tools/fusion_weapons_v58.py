"""Larger fusion regalia, original staff crowns and outward-facing shield heraldry."""
import math
from fusion_weapons_v57 import FUSIONS,KINDS,register

def detail(w,name,points,role='metal',depth=.65,z=8,grid=.5):
 from weapon_fantasy_v5 import voxel
 voxel(w,'f58_'+name,points,role,depth,z,grid=grid)

def ribbon(w,name,points,width=.5,role='trim',depth=.35,z=8):
 from weapon_fantasy_v5 import line
 line(w,'f58_'+name,points,width,role,depth,z,grid=.25)

def motif(w,x,y,S=1,z=8):
 """Two large attached architectural fins, always above the grip window."""
 from fusion_weapons_v57 import FUSIONS
 i=list(FUSIONS).index(w.m['id'])
 contours=(
  [(1,0),(3,0),(8,7),(12,14),(7,11),(5,7),(3,5)],
  [(1,0),(5,1),(8,5),(9,10),(7,13),(7,8),(5,5),(2,3)],
  [(1,0),(4,0),(5,4),(10,8),(9,15),(7,9),(3,6)],
  [(1,0),(4,1),(7,5),(11,6),(9,11),(6,9),(5,6),(2,4)],
  [(1,0),(6,0),(10,3),(13,8),(9,6),(8,10),(5,7),(2,4)],
  [(1,0),(5,0),(8,3),(6,5),(11,9),(10,13),(7,8),(4,6),(4,3)],
  [(1,0),(4,0),(7,3),(10,9),(11,15),(8,11),(7,8),(4,5),(2,3)])
 for side in (-1,1):
  pts=[(x+side*a*S,y+b*S) for a,b in contours[i]]
  detail(w,'grand_'+str(i)+'_fin',pts,'trim' if i in (1,4) else 'metal',.85*S,z)
  ribbon(w,'grand_'+str(i)+'_vein',[(x+side*2.7*S,y+2*S),(x+side*5*S,y+5.2*S),(x+side*8.2*S,y+8.8*S)],.45*S,'rune',.18,z-.55)
  # Large inset on either fin, with an opaque metal bezel behind the light.
  a=x+side*5.3*S;b=y+4.5*S
  detail(w,'grand_'+str(i)+'_inset',[(a,b+1.35*S),(a+.65*S,b),(a,b-1.35*S),(a-.65*S,b)],'glass' if w.m['crystal'] else 'rune',.3*S,z-.72,grid=.25)

def inverse_scale(w,parts):
 sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length']
 for p in parts:
  for f in p['surfaces']:
   for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
   if 'uv_local' in f:f['uv_local']=[[u/sx,v/sy] for u,v in f['uv_local']]
  if 'uv_size' in p:p['uv_size']=[p['uv_size'][0]/sx,p['uv_size'][1]/sy]
  for k in ('from','to'):p[k][0]=8+(p[k][0]-8)/sx;p[k][1]/=sy
  if 'voxel_cells' in p:
   a,b,x,y=p.get('author_transform',[1,1,0,0]);p['author_transform']=[a/sx,b/sy,8+(x-8)/sx,y/sy]

def outward(parts,plane):
 """The staff faces -Z; the shield faces +Z. Mirror the layered relief too."""
 for p in parts:
  a,b=p['from'][2],p['to'][2];p['from'][2],p['to'][2]=2*plane-b,2*plane-a
  for f in p['surfaces']:
   f['vertices']=[list(v) for v in reversed(f['vertices'])]
   for v in f['vertices']:v[2]=2*plane-v[2]
   if 'uv_local' in f:f['uv_local'].reverse()

def crown(w,x,y,r=10,z=8):
 """Seven different large staff heads; the existing magical focus stays open."""
 from fusion_weapons_v57 import FUSIONS
 i=list(FUSIONS).index(w.m['id']);S=r/10
 def p(name,pts,role='metal',d=.9,zz=z):
  detail(w,'staff_'+name,[(x+a*S,y+b*S) for a,b in pts],role,d,zz)
 def l(name,pts,width=.7,role='trim',zz=z-.8):
  ribbon(w,'staff_'+name,[(x+a*S,y+b*S) for a,b in pts],width,role,.4,zz)
 for side in (-1,1):
  def q(pts):return [(side*a,b) for a,b in pts]
  if i==0:
   for j in range(3):
    p('stellar_pinion',q([(2,-5+j),(5+j,-1),(12+j*2,11-j*3),(9+j,9-j*3),(4,0)]),'crystal_blade',1)
    l('stellar_star_path',q([(3,-3),(6+j,1),(10+j*1.5,7-j*2)]),.5,'rune')
  elif i==1:
   p('oni_horn',q([(3,-1),(8,3),(12,9),(11,16),(8,12),(8,7),(4,4)]),'trim',2.1)
   p('oni_jaw',q([(1,-6),(7,-5),(9,-2),(7,1),(3,-1),(0,-3)]),'metal',2.2,z-1.4)
   p('oni_fang',q([(3,-5),(5,-4),(4,-10)]),'trim',1.1,z-2.8)
   l('oni_brow',q([(1,1),(4,2),(7,.5)]),1.3,'trim',z-2.5)
  elif i==2:
   for j in range(3):
    a=5+j*3;b=7-j*2
    p('prism_cathedral_spire',q([(a-1,-5),(a+1,-5),(a+2,b),(a,b+8),(a-1,b)]),'glass' if j==1 else 'metal',1.5)
    l('prism_gilded_bridge',q([(2,-6),(a,-2),(a,b)]),.7,'trim')
  elif i==3:
   l('elder_branch',q([(0,-8),(5,-3),(8,2),(13,6)]),1.6,'trim')
   for j in range(3):
    a=3+j*3;b=-2+j*2
    p('elder_leaf',q([(a,b),(a+2,b+5),(a+7,b+9),(a+7,b+4),(a+3,b+1)]),'metal',1.1)
    l('elder_living_vein',q([(a+1,b+1),(a+5,b+5)]),.55,'rune',z-1)
  elif i==4:
   p('lion_mane',q([(2,-8),(7,-7),(12,-2),(15,6),(10,3),(10,9),(6,6),(3,2)]),'trim',1.8)
   p('lion_brow',q([(0,1),(6,3),(8,0),(5,-2),(1,-1)]),'metal',2,z-1.5)
   p('lion_tusk',q([(3,-4),(5,-3),(4,-10)]),'trim',1.3,z-2.9)
   l('lion_eye',q([(2,0),(5,.6)]),.75,'rune',z-2.7)
  elif i==5:
   l('coil_outer',q([(2,-8),(10,-5),(14,1),(12,8),(6,13),(2,12)]),1.45,'metal')
   l('coil_middle',q([(3,-5),(8,-2),(10,3),(7,8),(3,9)]),.85,'trim',z-1)
   l('coil_arc',q([(9,-3),(12,1),(9,4),(12,8)]),.6,'rune',z-1.8)
  else:
   p('demon_horn',q([(2,-5),(7,-2),(12,4),(13,11),(10,17),(10,9),(8,4),(4,0)]),'metal',2.5)
   l('ember_horn_rim',q([(3,-3),(7,0),(10,5),(11,10)]),.85,'trim',z-1.6)
   p('furnace_fang',q([(2,-6),(5,-4),(4,-11)]),'trim',1.3,z-2)
   for j in range(3):l('furnace_vent',q([(5+j,-1+j*1.5),(7+j,-.3+j*1.5)]),.55,'rune',z-2)
 # Symmetric socket keeps the original focus from reading as a disconnected crown.
 p('throne_socket',[(-3,-10),(-2,-6),(0,-4),(2,-6),(3,-10),(0,-12)],'trim',1.8)

def equipment(w):
 from fusion_weapons_v57 import FUSIONS
 k=w.kind;i=list(FUSIONS).index(w.m['id']);n=len(w.meshes)
 if k=='scepter':
  from scepter_v42 import DESIGNS
  shaft,r,rise,*_=DESIGNS[w.m['id']]
  crown(w,8,shaft+rise*.49,max(8,r*1.12),8)
 elif k=='shield':
  from shield_v37 import DESIGNS
  _,width,height,*_=DESIGNS[w.m['id']]
  # Positive Z is the outward face; the handle at Z=6 remains unobstructed.
  crown(w,8,10,min(7.8,width*.34),12.8)
  for side in (-1,1):
   for j in range(2 if i in (1,4) else 3):
    x=8+side*width*.43;y=4+j*height*.23
    detail(w,'shield_outer_rampart',[(x-side*.8,y-2),(x+side*3,y),(x+side*(6+i*.15),y+6-j),(x+side*2,y+3)],'trim' if i in (1,4) else 'metal',1.1,11.4)
    ribbon(w,'shield_outer_rune',[(x,y),(x+side*2.5,y+2)],.5,'rune',.25,12.2)
 elif k=='arrow':
  tail=8-w.arrow_length
  for side in (-1,1):
   detail(w,'arrow_royal_fletching',[(8+side*.2,tail+3),(8+side*2.5,tail+1),(8+side*2,tail+6),(8+side*.4,tail+8)],'trim',.28,8)
  ribbon(w,'arrow_travelling_seal',[(8,tail+9),(8,tail+13)],.3,'rune',.15,7.5)
 else:return
 if k=='shield':outward(w.meshes[n:],12.8)
 inverse_scale(w,w.meshes[n:])

def blade_roots(w):
 if w.kind not in ('greatsword','longsword','cleaver'):return
 from fusion_weapons_v57 import FUSIONS
 i=list(FUSIONS).index(w.m['id']);y=w.hilt+2
 parts=[p for p in w.meshes if any(key in p for key in ('greatsword_spec','cleaver_spec'))]
 if not parts:return
 width=max(p['to'][0]-p['from'][0] for p in parts)
 # Large raised grafts hug the two outer shoulders, leaving the centre slots open.
 for side in (-1,1):
  a=8+side*width*.42
  ribbon(w,'blade_root_mantle',[(a,y),(a+side*1.4,y+4),(a+side*1.8,y+9+i*.5)],.8,'trim',.45,6.8)
  detail(w,'blade_root_terminal',[(a+side*.8,y+4),(a+side*3.2,y+8),(a+side*2,y+14),(a+side*.9,y+9)],'glass' if w.m['crystal'] else 'metal',.6,7)
