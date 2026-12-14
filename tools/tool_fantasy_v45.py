"""V45: thin square grips, material-specific Minecraft tools and native hand anchors."""
import math,json,importlib,copy
from pathlib import Path
from PIL import Image
from greatsword_v9 import magical
KINDS=('pickaxe','shovel','hoe','axe','smith_hammer','tongs')
# Shaft length, head span, head stock, design language, authored variation.
PROFILES={
 'tin':(19,14,1.6,'forge',0),'lead':(21,19,2.6,'bastion',1),
 'zinc':(20,15,1.7,'fork',2),'silver':(22,17,1.6,'moon',3),
 'nickel':(21,16,1.9,'rails',4),'cobalt':(23,19,1.7,'wing',5),
 'titanium':(23,18,1.5,'fins',6),'platinum':(22,18,1.9,'crown',7),
 'brasanium':(25,22,2.6,'dragon',8),'umbralium':(24,20,2.0,'moon',9),
 'tungsten':(24,23,2.8,'bastion',10),'astralium':(27,24,1.9,'star',11),
 'chromium':(22,17,1.6,'rails',12),'bismuth':(22,19,2.1,'terrace',13),
 'orichalcum':(24,20,2.1,'tide',14),'mithril':(25,21,1.6,'wing',15),
 'adamantite':(25,23,2.7,'dragon',16),'luminium':(23,19,1.8,'leaf',17),
 'ignite':(26,24,2.9,'flame',18),'glacite':(26,23,2.2,'ice',19),
 'umbrite':(25,22,2.0,'void',20),'solarite':(25,22,2.2,'sun',21),
 'fulgurite':(25,21,1.7,'bolt',22),'abyssite':(26,23,2.4,'tide',23),
 'resolvite':(24,22,2.5,'bastion',24),'couragite':(24,21,2.3,'crown',25),
 'furorite':(26,25,3.0,'dragon',26),'esperite':(25,21,1.9,'leaf',27),
 'gold':(20,16,1.8,'sun',28),'copper':(19.5,15,1.7,'forge',29),
 'iron':(21,16,1.9,'forge',30),'bronze':(22,17,2.0,'tide',31),
 'brass':(21,16.5,1.8,'fork',32),'electrum':(23,18,1.9,'sun',33),
 'steel':(23,19,2.1,'rails',34),'nickel_steel':(24,21,2.5,'bastion',35),
 'tungsten_carbide':(26,25,3.1,'terrace',36),'aurorite':(28,25,2.0,'star',37),
 'stainless_steel':(22.5,18,1.7,'fins',38),'damascus_steel':(24.5,20,2.0,'wing',39),
 'vaporite':(27,24,2.3,'duality',40),'eclipsite':(26,23,2.2,'void',41),
 'tempestite':(28,24.5,2.0,'bolt',42),'jade':(21,17,2.0,'leaf',43),
 'ruby':(22,18.5,2.2,'crown',44),'sapphire':(23,19,2.0,'tide',45),
 'topaz':(21.5,17.5,1.8,'sun',46),'emerald':(23,18.5,2.1,'terrace',47),
 'amethyst':(22.5,19.5,2.2,'ice',48),'quartz':(20.5,16.5,1.9,'ice',49),
 'ethereal_crystal':(28,25,2.0,'wing',50),'blood_crystal':(27,26,3.1,'dragon',51),
 'void_crystal':(28,24,2.1,'void',52),'solar_crystal':(27,25,2.4,'sun',53),
 'glacial_crystal':(28,25.5,2.2,'ice',54),'spirit_crystal':(27,24,2.1,'ritual',55),
}
NATIVE=json.loads(Path(__file__).with_name('tool_native_v45.json').read_text(encoding='utf8'))
GRIP=[8,4,8]
def is_tool(k):return k in KINDS or k.startswith('tongs_')
def family(k):return 'tongs' if k.startswith('tongs') else k

class Parts:
 def __init__(self,w):
  self.w=w;self.m=w.m;self.H,self.S,self.D,self.theme,self.i=PROFILES[w.m['id']]
  self.head_y=self.H;self.head_parts=[]
 def box(self,name,x,y,width,height,role='metal',depth=1,z=8):
  from shield_v37 import faceted_plate
  from weapon_mesh import Polygon
  region=Polygon([(x-width/2,y),(x+width/2,y),(x+width/2,y+height),(x-width/2,y+height)])
  faceted_plate(self.w,'u45_'+name,region,role,depth,z);return self.w.meshes[-1]
 def poly(self,name,region,role='metal',depth=1,z=8,grid=.5):
  from weapon_fantasy_v5 import voxel
  voxel(self.w,'u45_'+name,region,role,depth,z,grid=grid);return self.w.meshes[-1]
 def line(self,name,points,width=.5,role='trim',depth=.25,z=8,grid=.25):
  from weapon_fantasy_v5 import line
  line(self.w,'u45_'+name,points,width,role,depth,z,grid=grid);return self.w.meshes[-1]
 def head(self,region,direction='tips',cut=False):
  from greatsword_v9 import extrude
  self.poly('head_tmp',region,'blade',self.D);part=self.w.meshes.pop();cells=set(map(tuple,part['voxel_cells']));holes=0
  if cut and len(cells)>70:
   from weapon_mesh import Point
   x=round(8*2);y=round(self.head_y*2)
   hole={(x,y),(x+1,y)} if self.i%2 else {(x,y),(x,y+1)}
   rim={(a+dx,b+dy) for a,b in hole for dx,dy in ((1,0),(-1,0),(0,1),(0,-1))}
   if rim<=cells and hole<=cells:cells-=hole;holes=1
  rows={};cols={}
  for x,y in cells:rows.setdefault(y,[]).append(x);cols.setdefault(x,[]).append(y)
  xlo=min(x for x,y in cells);xhi=max(x for x,y in cells);ylo=min(y for x,y in cells);yhi=max(y for x,y in cells)
  if direction=='tips':edge={(x,y) for x,y in cells if x<xlo+3 or x>xhi-3}
  elif direction=='left':edge={(x,y) for x,y in cells if x<=min(rows[y])+1}
  elif direction=='upper':edge={(x,y) for x,y in cells if y>=max(cols[x])-1 or x in (xlo,xhi) and y>ylo+(yhi-ylo)*.5}
  else:edge={(x,y) for x,y in cells if x<=min(rows[y])+1 or y<=min(cols[x])+1}
  for name,c,role,d in [('head',cells-edge,'blade',self.D),('edge',edge,'glass' if self.m['gem'] else 'edge',.5)]:
   if not c:continue
   extrude(self.w,'u45_'+family(self.w.kind)+'_'+name,c,role,d)
   p=self.w.meshes[-1];p['tool_spec']=dict(family=family(self.w.kind),theme=self.theme,index=self.i);p['cutouts']=holes if name=='head' else 0
   if magical(self.m):p['light_emission']=5 if role=='glass' else 2
   self.head_parts.append(p)
  self.w.tool_cells=cells
 def handle(self,height=None):
  h=height or self.H
  self.box('shaft',8,0,1.05,h+1,'wood',1)
  self.box('grip',8,.8,1.2,6.6,'binding',1)
  self.box('butt',8,-.5,1.6,.8,'trim',1.3)
  for y in (7.4,h-3):self.box('collar',8,y,1.7,.55,'trim',1.4)
  for j in range(1+self.i%3):
   y=9+(h-13)*(j+1)/(2+self.i%3)
   self.box('haft_band',8,y,1.55,.45,'engraved',1.25)
   if magical(self.m):self.box('haft_light',8,y+.6,.45,1.3,'rune',.15,7.42)
  self.box('socket',8,h-1.7,2.4,3.1,'engraved',self.D+.4)
 def decorate(self,y=None,span=None):
  from weapon_mesh import Polygon
  y=self.head_y if y is None else y;span=self.S if span is None else span;theme=self.theme
  for z in (8-self.D/2-.18,8+self.D/2+.18):
   self.box('socket_pin',8,y-.3,.65,.65,'trim',.22,z)
   if theme in ('forge','bastion','rails','fork','terrace'):
    for s in (-1,1):
     self.line('brace',[(8+s*.6,y-2),(8+s*(2+self.i%2*.5),y-.5),(8+s*3,y+.2)],.5,'trim',.3,z)
     if theme in ('bastion','terrace'):self.box('rivet_plate',8+s*2,y-.5,1,1.5,'engraved',.3,z)
   elif theme in ('wing','leaf','tide'):
    for s in (-1,1):
     self.line('branch',[(8+s*.7,y-2),(8+s*2,y),(8+s*3.8,y+1.5)],.5,'trim',.28,z)
     for j in range(2):self.poly('leaf',[(8+s*(1.2+j),y-.7+j),(8+s*(3+j),y+1+j*.4),(8+s*(2+j),y+2+j*.4)],'ivory' if theme=='wing' and self.m['crystal'] else 'trim',.22,z)
   elif theme in ('dragon','flame','ice','duality'):
    for s in (-1,1):
     self.poly('fang',[(8+s,y-1),(8+s*3,y+.8),(8+s*2.3,y+3.3+self.i%2)],'glass' if theme=='ice' and self.m['gem'] else 'metal',.65,z)
   elif theme in ('moon','void'):
    for s in (-1,1):self.line('moon',[(8+s*.7,y-1.5),(8+s*3,y-.2),(8+s*3.5,y+1.3),(8+s*2,y+1.8)],.5,'trim',.3,z)
   elif theme in ('sun','star','crown'):
    for s in (-1,1):self.poly('ray',[(8+s*.6,y),(8+s*2,y+2.7),(8+s*3,y+.7)],'trim',.4,z)
   elif theme=='bolt':
    for s in (-1,1):self.line('bolt',[(8+s*.6,y-1),(8+s*2,y),(8+s*1.4,y+1),(8+s*3,y+2)],.5,'rune',.25,z)
   elif theme=='ritual':
    self.box('torii',8,y+1,7,.55,'ivory',.4,z)
    for s in (-1,1):self.box('talisman',8+s*2.5,y-2,.65,2,'ivory',.25,z)
   if magical(self.m) or self.m['gem']:
    self.poly('focus',[(7.3,y),(8,y+1.2),(8.7,y),(8,y-.8)],'rune' if magical(self.m) else 'gem',.2,z+(-.22 if z<8 else .22),grid=.25)

def build(w):
 p=Parts(w);k=family(w.kind);importlib.import_module('tool_'+k+'_v45').build(w,p)
 w.hilt=8/(.8+.2*w.m['length']);w.katana_grip=[8,4/(.8+.2*w.m['length']),8]
 w.tool_head_start=p.head_y;w.v2_role='v45_'+w.kind+'_'+p.theme+'_'+str(p.i)
 sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length']
 for part in w.meshes:
  if 'voxel_cells' in part:part['author_transform']=[1/sx,1/sy,8-8/sx,0]
  for f in part['surfaces']:
   for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
  for key in ('from','to'):part[key][0]=8+(part[key][0]-8)/sx;part[key][1]/=sy

def fit(w,display):
 import numpy as np
 from bow_v29 import rotation
 from crossbow_grip_v41 import actual
 native=NATIVE['mace' if w.kind=='smith_hammer' else 'handheld']
 for context,source in native.items():
  left=context.endswith('lefthand');matrix,nt=actual(source,left);scale=source['scale']
  angle=(0 if context.startswith('firstperson') else 90) if w.kind.startswith('tongs') else -20 if context.startswith('firstperson') else 10
  if w.kind.startswith('tongs') and context.startswith('firstperson'):scale=[.45]*3
  angles=[0,-90,angle];new=rotation(angles)@np.diag(scale)
  t=nt+matrix@(np.array([3.5,3.5,8])-8)-new@(np.array(GRIP)-8)
  if left:angles[1]*=-1;angles[2]*=-1;t[0]*=-1
  display[context]=dict(rotation=angles,translation=[round(float(q),6) for q in t],scale=list(scale))
 if w.kind.startswith('tongs'):
  for ctx in ('gui','fixed'):display[ctx]=dict(rotation=[0,-25,-20],translation=[0,-3,0],scale=[.3]*3)

def paint(w,h,role,m,face,frame,ident,part):
 from generate_weapons import mix,bright
 from greatsword_hilts_v10 import grip_color
 p=m['palette'];base=p.get({'blade':'metal','binding':'cloth','engraved':'trim','glass':'metal','gem':'accent','rune':'accent'}.get(role,role),p['metal']);idx=PROFILES[m['id']][4]
 im=Image.new('RGBA',(w,h))
 for y in range(h):
  for x in range(w):
   c=base;tone=1.12 if x==0 or y==0 else .72 if y==h-1 else 1
   if ident=='u45_grip':c=grip_color(p,x,y,w,h,m,face);tone=1
   elif role=='wood':
    c=mix(p['cloth'],(102,74,44),.65)
    if (x+y//5+idx)%5==0:c=bright(c,1.12)
   elif role in ('edge','glass'):c=mix(p['metal'],p['ivory'],.55 if x%3==0 else .35)
   elif role=='rune':c=mix(base,p['ivory'],.25+.35*math.sin((frame+y*.15)*math.pi/4)**2)
   elif role=='blade':
    if (x+y//5+idx)%8==0:c=mix(c,p['edge'],.25)
    if m['gem']:c=mix(c,p['accent'],.28 if (x//3+y//4)%3 else .48)
    if m['id']=='damascus_steel' and (x+y//2)%4==0:c=mix(c,p['edge'],.38)
    if m['id']=='bismuth':c=mix(c,[(202,132,181),(105,194,206),(222,180,101)][(x//2+y//3)%3],.35)
   elif role=='engraved' and (x+idx)%4==0 and y%5<3:c=mix(c,p['metal'],.5)
   if m['id']=='vaporite' and role in ('blade','rune','glass'):c=mix(c,(239,116,170) if x<w/2 else (103,219,240),.3)
   tone*=dict(north=1,south=.94,east=.82,west=.90,up=1.06,down=.7)[face]
   im.putpixel((x,y),(*bright(c,tone),228 if role=='glass' else 255))
 return im

def finish_pbr(albedo,normal,specular,m,frame,part):
 if 'tool_spec' not in part:return normal,specular
 if magical(m):
  for y in range(albedo.height):
   for x in range(albedo.width):
    r,g,b,a=specular.getpixel((x,y));a=round(35+30*math.sin((frame+y*.1)*math.pi/4)**2)
    if (x+y//3)%9==0:a=round(150+55*math.sin(frame*math.pi/4)**2)
    specular.putpixel((x,y),(r,g,b,a))
 return normal,specular
