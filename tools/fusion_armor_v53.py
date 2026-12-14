"""Seven original fusion suits. Native armor bones, 1 texel/unit and compact emission.

Generate in stage with --output; --apply merges only these seven appearances.
No registry, recipes, balance, cosmetics or saved component changes.
"""
from pathlib import Path
import argparse, copy, hashlib, json, math, shutil
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parents[1]
ASSET = Path('src/main/resources/assets/metallurgia')
KINDS = {'helmet':'head', 'chestplate':'chest', 'leggings':'legs', 'boots':'feet'}
PROFILES = {
 'astral_crystal': ('Cristal Astral','ethereal_crystal','void_crystal','star','#D4E7EF','#65508D','#91F4FF','#B66AFF','#C7B6E5'),
 'animic_crystal': ('Cristal Anímico','blood_crystal','spirit_crystal','seal','#9F2747','#276F67','#FF304C','#74FFE0','#D5BD87'),
 'prismatic_crystal': ('Cristal Prismático','solar_crystal','glacial_crystal','prism','#DBA03F','#A6C8E4','#FFCA3B','#73DCFF','#F5E8BD'),
 'ascendite': ('Ascendita','resolvite','esperite','tree','#A9B9C9','#3C8B7E','#C5E9FF','#79FFD0','#F4E3AC'),
 'valorite': ('Valorita','couragite','furorite','fang','#B88D3C','#5B293D','#FFCA63','#FF3458','#E2BA72'),
 'cataclysmite': ('Cataclismita','vaporite','tempestite','storm','#9B689C','#436997','#E8B6FF','#89D4FF','#C1CBE2'),
 'infernite': ('Infernita','eclipsite','ignite','ember','#453948','#9E2732','#FFC76A','#FF711F','#CDA45B'),
}

def read(p): return json.loads(Path(p).read_text(encoding='utf8'))
def write(p,data):
 p=Path(p);p.parent.mkdir(parents=True,exist_ok=True)
 p.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def rgb(c):return tuple(bytes.fromhex(c.lstrip('#')))
def shade(c,f):return tuple(max(0,min(255,round(v*f))) for v in c)
def rotation(r):
 x,y,z=np.radians(r);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
 return np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
def corners(c):
 f,t,o=np.array(c['from']),np.array(c['to']),np.array(c['origin'])
 return np.array([(rotation(c['rotation'])@(np.where([(m>>i)&1 for i in range(3)],t,f)-o))+o for m in range(8)])

class Suit:
 def __init__(self,mid,index):self.mid=mid;self.index=index;self.cs=[];self.p=PROFILES[mid];self.theme=self.p[3]
 def box(self,slot,part,name,lo,hi,mat='metal',r=(0,0,0),o=None,finish='etched',tone=0,tip=False):
  assert all(b>a for a,b in zip(lo,hi)),name
  c={'slot':slot,'part':part,'name':f'fusion53_{name}_{len(self.cs)}','from':list(lo),'to':list(hi),'origin':list(o if o is not None else [(a+b)/2 for a,b in zip(lo,hi)]),'rotation':list(r),'material':mat,'uv_density':1,'uv_floor':False,'finish':finish,'tone':int(tone)}
  if tip:c.update(shape='hair_taper',taper_min=True)
  self.cs.append(c);return c
 def beam(self,slot,part,name,a,b,width,depth,mat='trim',tone=0):
  a,b=np.array(a,float),np.array(b,float);delta=b-a;length=float(np.linalg.norm(delta));mid=(a+b)/2
  # Rz @ Rx maps +Y to the requested segment; no diagonal stack of cubes.
  z=math.degrees(math.atan2(-delta[0],delta[1]));x=math.degrees(math.asin(delta[2]/length))
  return self.box(slot,part,name,mid-[width/2,length/2,depth/2],mid+[width/2,length/2,depth/2],mat,(x,0,z),mid,finish='rune' if mat=='accent' else 'plain',tone=tone)
 def jewel(self,slot,part,name,center,w,h,mat='accent',tone=0):
  x,y,z=center;return self.box(slot,part,name,(x-w/2,y-h/2,z-.35),(x+w/2,y+h/2,z+.35),mat,(0,0,45),tone=tone,finish='gem')
 def spike(self,slot,part,name,base,length,width,mat,r=(0,0,0),tone=0):
  x,y,z=base;return self.box(slot,part,name,(x-width/2,y-length,z-width/2),(x+width/2,y+.25,z+width/2),mat,r,base,finish='gem',tone=tone,tip=True)
 def head(self):
  b=self.box;t=self.theme
  b('head','head','helmet_roof',(-4.6,-8.8,-4.65),(4.6,-7.5,4.65))
  b('head','head','nape',(-4.55,-7.7,3.95),(4.55,.35,4.8),'secondary')
  for s in (-1,1):
   x=s*4.22
   b('head','head','temple', (x-.48,-7.75,-4.62),(x+.48,.4,4.1),'metal' if s<0 else 'secondary')
   b('head','head','brow',(-4.45 if s<0 else -.08,-7.6,-5),( .08 if s<0 else 4.45,-6.1,-4.3),'metal' if s<0 else 'secondary')
   b('head','head','cheek',(-4.45 if s<0 else 2.9,-6.2,-4.98),(-2.9 if s<0 else 4.45,.18,-4.28),'secondary' if s<0 else 'metal')
  b('head','head','recessed_visor',(-3.05,-6.15,-4.37),(3.05,-3.35,-4.13),'visor',finish='dark')
  if t!='tree':b('head','head','lower_mask',(-3.12,-3.45,-4.82),(3.12,.12,-4.24),'secondary')
  if t in ('star','prism','tree'):
   for s in (-1,1):self.beam('head','head','visor_chevron',(s*3.9,-6.4,-5.04),(s*.1,-5.65,-5.04),.65,.45)
  elif t=='fang':
   self.beam('head','head','nose_bridge',(0,-6.4,-4.95),(0,-2,-5.2),.85,.7,'metal')
  elif t=='storm':
   b('head','head','storm_cowl_left',(-4.9,-8.9,-4.8),(-3.7,-2.6,4.7),'secondary',(0,0,-7))
   b('head','head','storm_cowl_right',(3.7,-8.9,-4.8),(4.9,-2.6,4.7),'metal',(0,0,7))
  elif t=='ember':
   for x in (-1.65,0,1.65):b('head','head','mouth_vent',(x-.3,-2.7,-4.95),(x+.3,-.7,-4.82),'edge',finish='dark')
  self.jewel('head','head','forehead_seal',(0,-7.2,-5.18),1.55,1.55,tone=1)
  for s in (-1,1):
   if t=='star':
    self.beam('head','head','astral_diadem',(s*3.6,-8,-.1),(s*6,-10.9,.9),1.2,1.5,'metal' if s<0 else 'secondary')
    self.spike('head','head','astral_crescent',(s*5.7,-10.3,1),2.3,1.5,'secondary' if s<0 else 'metal',(8,0,s*21))
   elif t=='seal':
    self.beam('head','head','ritual_horn_root',(s*3.8,-7.8,0),(s*5.7,-10.2,0),1.4,1.5,'secondary')
    self.spike('head','head','ritual_horn_tip',(s*5.5,-9.8,0),3,1.45,'metal',(0,0,-s*28))
    b('head','head','ritual_cheek_seal',(s*3.7-.65,-3.1,-5.08),(s*3.7+.65,-.1,-4.86),'trim',finish='rune')
   elif t=='prism':
    for k in range(2):self.spike('head','head','prismatic_crown',(s*(2.3+k*1.55),-8.3,.4),3.5-k*.9,1.5,'secondary' if s>0 else 'metal',(0,0,s*(12+9*k)))
   elif t=='tree':
    self.beam('head','head','antler_trunk',(s*3.6,-8.3,.4),(s*5.3,-11.6,.7),1.25,1.3,'secondary')
    self.beam('head','head','antler_fork',(s*4.7,-10.3,.65),(s*7,-11.7,.6),.8,1,'trim')
    self.spike('head','head','antler_bud',(s*5.25,-11.1,.7),2.2,1.05,'secondary',(0,0,s*10))
   elif t=='fang':
    self.spike('head','head','warlord_horn',(s*3.7,-8.2,1.1),4.3,2,'secondary',(0,0,s*28))
    self.spike('head','head','fang_mask',(s*2.2,-1.9,-5.05),2,1,'trim',(180,0,0))
   elif t=='storm':
    self.beam('head','head','storm_crest',(s*3.8,-7.7,.8),(s*6,-9.8,3.4),1.2,1.6,'metal' if s<0 else 'secondary')
    self.spike('head','head','conductor',(s*5.8,-9.4,3.1),2,1.2,'accent',(12,0,s*38),s>0)
   else:
    self.beam('head','head','infernal_horn',(s*3.9,-7.9,.8),(s*5.2,-10.7,1.8),1.8,1.8,'secondary')
    self.spike('head','head','infernal_hook',(s*4.9,-10.3,1.8),3.2,1.6,'metal',(-22,0,-s*31))
  if t in ('star','prism'):self.spike('head','head','crown_keystone',(0,-8.6,-.4),2.9,1.35,'trim')
  # Helmet silhouettes and masks differ by construction, not just ornaments/colors.
  if t=='star':
   for s in (-1,1):
    self.beam('head','head','seraph_cheek_blade',(s*3.8,-3.6,-5),(s*2.1,.5,-5),1.35,1.1,'metal')
    self.beam('head','head','star_visor_inlay',(s*3.3,-7.5,-5.16),(s*1.7,-8.1,-5.16),.55,.4,'accent',s>0)
  elif t=='seal':
   b('head','head','ritual_helmet_brim',(-5.6,-8.7,-5.6),(5.6,-7.65,5),'secondary',finish='breast')
   for s in (-1,1):
    b('head','head','swept_brim',(s*4.7-1.3,-8.4,-4.9),(s*4.7+1.3,-7.4,4.7),'metal',(0,0,-s*13))
    for k in range(2):b('head','head','nape_lamellar',(s*4.35-.5,-3.8+k*1.7,.4),(s*4.35+.5,-1.4+k*1.7,4.9),'secondary' if k==0 else 'metal',(0,0,-s*8))
   self.beam('head','head','ritual_bevor',(-2.6,-1.8,-5.1),(2.6,-1.8,-5.1),.85,.6,'trim')
  elif t=='prism':
   for s in (-1,1):
    self.beam('head','head','glacial_cheek_facet',(s*3.6,-4,-5),(s*2.3,-.1,-5),1.4,1.6,'secondary' if s>0 else 'metal')
    self.spike('head','head','temple_fan',(s*4.2,-5.7,2.8),3.1,1.8,'secondary' if s>0 else 'metal',(20,0,s*42))
   self.jewel('head','head','sun_frost_diamond',(0,-2.2,-5.07),1.4,1.8,'trim')
  elif t=='tree':
   # Leave the actual player's mouth/skin visible under the narrow eye guard.
   for c in self.cs:
    if 'recessed_visor' in c['name']:c['to'][1]=-4.8
   for s in (-1,1):
    self.beam('head','head','paladin_cheek_leaf',(s*4,-5.2,-4.98),(s*3.45,-1.3,-4.98),1.1,.65,'secondary')
    self.beam('head','head','ascending_antler_branch',(s*5.5,-10.6,.7),(s*7,-13,.7),.8,.9,'secondary')
  elif t=='fang':
   for s in (-1,1):
    b('head','head','lion_muzzle',(s*1.3-1.45,-3.1,-5.7),(s*1.3+1.45,-.6,-4.65),'secondary',(10,0,s*9))
    self.beam('head','head','lion_cheek_ridge',(s*3.9,-6.2,-5),(s*4.65,-1,-3.8),1.3,1.4,'metal')
   b('head','head','warlord_crest',(-.8,-10.3,-1.5),(.8,-8.4,3.7),'secondary',finish='rune')
  elif t=='storm':
   for s in (-1,1):
    self.beam('head','head','storm_hood_peak',(s*4.7,-7.7,-.6),(s*.2,-10.2,-.6),1.4,8,'secondary' if s>0 else 'metal')
    self.beam('head','head','hood_cheek_frame',(s*4.5,-6.5,-5),(s*2.9,-.4,-5),1,.9,'trim')
   b('head','head','storm_mouth_guard',(-2.2,-2,-5.1),(2.2,.5,-4.4),'metal',(14,0,0))
  else:
   for s in (-1,1):
    self.beam('head','head','eclipse_bevor',(s*3.3,-2.8,-5),(s*.2,-.3,-5.9),1.2,1.2,'metal')
    self.beam('head','head','draconic_temples',(s*3.9,-7.7,1),(s*6.3,-5,4.3),1.5,1.7,'secondary')
 def torso(self):
  b=self.box;t=self.theme;deep={'star':3.7,'seal':4.1,'prism':4,'tree':3.65,'fang':4.65,'storm':3.85,'ember':4.3}[t]
  for s in (-1,1):
   lo=(-4.35 if s<0 else -.08,.15,-deep);hi=(.08 if s<0 else 4.35,6.65,-2.05)
   b('chest','body','split_cuirass',lo,hi,'metal' if s<0 else 'secondary',finish='breast')
   x=s*4.08;b('chest','body','flank',(x-.42,.3,-2.3),(x+.42,10.7,2.9),'secondary' if s<0 else 'metal')
  b('chest','body','back_plate',(-4.2,.1,2.12),(4.2,7,3.25),'secondary',finish='breast')
  b('chest','body','waist_corium',(-4.12,6.4,-2.75),(4.12,10.8,2.65),'cloth',finish='woven')
  for k in range(2 if t in ('star','prism') else 3):
   y=6.6+k*1.3;b('chest','body','abdominal_lame',(-3.85+.2*k,y,-3.1),(3.85-.2*k,y+1.25,-2.68),'secondary' if k%2 else 'metal')
  b('chest','body','collar',(-3.5,.08,-deep-.15),(3.5,.82,-deep+.1),'trim')
  self.jewel('chest','body','fusion_core',(0,3.6,-deep-.45),2.2,2.8,tone=1)
  if t=='prism':
   for s in (-1,1):
    self.beam('chest','body','prism_sternum',(s*3.6,1.1,-deep-.2),(0,5.8,-deep-.2),1.0,.65,'trim')
    self.beam('chest','body','prism_ray',(s*3.4,5.9,-deep-.3),(s*2,3.8,-deep-.3),.6,.5,'accent',s>0)
  # Distinct chest insignias, carried by the opaque breastplate.
  if t=='star':
   for s in (-1,1):
    for k in range(2):self.beam('chest','body','stellar_feather',(s*(1.1+k*.7),2.2+k*1.5,-deep-.3),(s*4,1.1+k*1.55,-deep-.3),.75,.65,'metal' if s<0 else 'secondary')
    self.beam('chest','body','stellar_channel',(s*3.8,4.4,-deep-.5),(s*.8,5.9,-deep-.5),.55,.45,'accent',s>0)
   self.beam('chest','body','star_keel',(0,1.2,-deep-.5),(0,6.5,-deep-.5),.8,.6,'trim')
  elif t=='seal':
   for s in (-1,1):b('chest','body','blood_spirit_seals',(s*2.8-.65,3.2,-deep-.27),(s*2.8+.65,5.8,-deep-.07),'trim',finish='rune',tone=s>0)
  elif t=='tree':
   self.beam('chest','body','ascending_stem',(0,6.2,-deep-.2),(0,1.1,-deep-.2),.55,.45,'trim')
   for s in (-1,1):
    for k in range(2):self.beam('chest','body','ascending_branch',(0,3+k*1.6,-deep-.3),(s*3.3,1.2+k*1.6,-deep-.3),.65,.5,'secondary')
  elif t=='fang':
   for s in (-1,1):self.spike('chest','body','chest_canine',(s*2.4,1.7,-deep-.4),2.3,.85,'trim',(180,0,s*14))
   for s in (-1,1):self.beam('chest','body','lion_rib',(s*3.8,2,-deep-.35),(s*2.5,5.5,-deep-.35),1.2,.7,'metal')
  elif t=='storm':
   for s in (-1,1):
    self.beam('chest','body','lightning_clasp',(s*3.2,1.1,-deep-.25),(s*1.8,3.6,-deep-.25),.8,.6,'accent',s>0)
    self.beam('chest','body','lightning_return',(s*2.5,3.35,-deep-.3),(s*1.4,6.2,-deep-.3),.8,.6,'accent',s>0)
  elif t=='ember':
   for s in (-1,1):
    for k in range(3):self.beam('chest','body','ember_rib',(s*3.8,1.6+k*1.6,-deep-.2),(s*1.3,2.4+k*1.2,-deep-.2),.6,.45,'accent',s>0)
  for s in (-1,1):self.arm(s)
  # The back gets its own paired inlays, without adding an automatic cape/wing.
  for s in (-1,1):
   self.beam('chest','body','back_seam',(s*3,1.3,3.45),(s*.65,6,3.45),.65,.45,'trim')
   self.jewel('chest','body','back_sigil',(s*1.7,3.3,3.65),1.2,1.7,tone=s>0)
 def arm(self,s):
  b=self.box;t=self.theme;part='left_arm' if s>0 else 'right_arm';cx=s
  b('chest',part,'sleeve',(cx-2.25,-1.7,-2.25),(cx+2.25,7.3,2.25),'cloth',finish='woven')
  b('chest',part,'vambrace',(cx-2.4,4.6,-2.55),(cx+2.4,8.8,2.55),'secondary' if s>0 else 'metal')
  b('chest',part,'wrist_binding',(cx-2.5,7.8,-2.65),(cx+2.5,8.7,2.65),'trim')
  self.jewel('chest',part,'wrist_glyph',(cx,6.3,-2.96),1.3,1.7,tone=s>0)
  pc=cx+s*.95;wide=6.0 if t in ('fang','ember') else 5.35
  b('chest',part,'pauldron',(pc-wide/2,-2.25,-2.9),(pc+wide/2,.4,3.05),'metal' if s<0 else 'secondary',(0,0,-s*9),finish='breast')
  b('chest',part,'pauldron_rim',(pc-wide/2-.1,-.1,-3),(pc+wide/2+.1,.65,3.15),'trim',(0,0,-s*9))
  if t=='star':
   self.beam('chest',part,'astral_winglet',(pc,-2,-.3),(pc+s*3.2,-3.9,1.2),1.1,3,'metal' if s<0 else 'secondary')
   self.spike('chest',part,'astral_shard',(pc+s*2.5,-3.1,1),2.5,1.1,'crystal_glass',(0,0,s*32),s>0)
  elif t=='seal':
   for k in range(2):b('chest',part,'ritual_lamellar',(pc-2.4,.4+k*1.4,-3),(pc+2.4,1.7+k*1.4,3.1),'secondary' if k==0 else 'metal',(0,0,-s*15))
   self.spike('chest',part,'oni_hook',(pc+s*1.8,-1.7,.6),3.2,1.8,'secondary',(15,0,s*34))
   self.spike('chest',part,'animic_glass_shard',(pc+s*1.8,-.3,1.8),2.8,1.2,'crystal_glass',(16,0,s*38),s>0)
  elif t=='prism':
   for k in range(3):self.spike('chest',part,'prismatic_fan',(pc+s*(k*.9-.5),-1.9,k*.9-.7),2.3+k*.65,1.3,'secondary' if s>0 else 'metal',(0,0,s*(9+k*13)))
  elif t=='tree':
   for k in range(2):self.beam('chest',part,'leaf_guard',(pc+s*k*.9,-1.8,-.3),(pc+s*(2+k),-3.4,1),1.2,2.7,'secondary' if k==0 else 'metal')
  elif t=='fang':
   for k in range(2):self.spike('chest',part,'lion_mane_spur',(pc+s*(k+1),-1.8,k*1.6),3.7-k*.6,1.85,'secondary' if k==0 else 'trim',(0,0,s*42))
  elif t=='storm':
   self.beam('chest',part,'storm_coil',(pc+s*1.6,-1.7,-.7),(pc+s*2.5,-3.7,1),1.5,2.3,'secondary')
   self.beam('chest',part,'conductor_rune',(pc+s*2.3,-3.4,-.3),(pc+s*3.6,-4.1,.7),.8,1.5,'accent',s>0)
  else:
   for k in range(2):self.spike('chest',part,'infernal_blade',(pc+s*(k+1),-1.6,k*1.1),3.2+k*.5,1.8,'secondary',(22,0,s*45))
   self.jewel('chest',part,'ember_socket',(pc,-.3,-3.2),1.6,2,tone=1)
 def legs(self):
  b=self.box;t=self.theme
  # Belt belongs to the legs item; long tassets are on each animated leg.
  b('legs','body','belt',(-4.35,10.7,-2.9),(4.35,12.05,2.9),'secondary')
  self.jewel('legs','body','buckle',(0,11.3,-3.3),1.7,1.7,'trim')
  for s in (-1,1):
   part='left_leg' if s>0 else 'right_leg';mat='secondary' if s>0 else 'metal'
   b('legs',part,'leg_lining',(-2.12,-.05,-2.12),(2.12,8.85,2.12),'cloth',finish='woven')
   b('legs',part,'thigh_front',(-1.97,.1,-2.6),(1.97,6.5,-2.06),mat)
   b('legs',part,'thigh_back',(-1.97,.1,2.06),(1.97,6.2,2.6),'metal' if s>0 else 'secondary')
   length={'star':4.7,'seal':6.5,'prism':4.2,'tree':5.6,'fang':3.9,'storm':5.9,'ember':5.2}[t]
   for k in range(3 if t=='seal' else 2):
    y=.2+k*(length/2);b('legs',part,'tasset',(-1.9,y,-3.28-k*.03),(1.9,y+length/2+.25,-2.67-k*.03),mat if k==0 else ('metal' if s>0 else 'secondary'),finish='breast')
   outer=s*2.45
   b('legs',part,'outer_cuisse',(outer-.32,.25,-2.5),(outer+.32,length,2.45),mat)
   b('legs',part,'knee_guard',(-2.05,6.8,-2.93),(2.05,8.9,-2.09),'metal' if s>0 else 'secondary',finish='gem')
   self.jewel('legs',part,'knee_seal',(0,7.9,-3.15),1.25,1.25,tone=s>0)
   if t in ('star','prism','tree'):
    for k in (-1,1):self.beam('legs',part,'tasset_chevron',(k*1.5,1,-3.55),(0,3.2,-3.55),.55,.4,'trim')
   elif t=='seal':b('legs',part,'ritual_panel',(-.75,.8,-3.56),(.75,5.8,-3.32),'trim',finish='rune')
   elif t=='fang':self.spike('legs',part,'knee_fang',(s*1.6,7.5,-3),2.1,.85,'trim',(180,0,-s*17))
   elif t=='storm':self.beam('legs',part,'lightning_tasset',(-1.2,.9,-3.54),(.8,4,-3.54),.65,.4,'accent',s>0)
   else:self.beam('legs',part,'magma_tasset',(s*1.3,1,-3.55),(0,4.3,-3.55),.65,.4,'accent',s>0)
 def boots(self):
  b=self.box;t=self.theme
  for s in (-1,1):
   p='left_leg' if s>0 else 'right_leg';mat='metal' if s<0 else 'secondary'
   b('feet',p,'boot_shell',(-2.25,8.95,-2.38),(2.25,12.2,2.4),mat)
   toe={'star':3.3,'seal':3.8,'prism':3.55,'tree':3.35,'fang':4.3,'storm':3.5,'ember':4.05}[t]
   b('feet',p,'toe',(-2.25,10.25,-toe),(2.25,12.2,-1.98),'secondary' if s<0 else 'metal',finish='gem')
   b('feet',p,'sole',(-2.35,11.65,-toe-.1),(2.35,12.25,2.5),'edge',finish='plain')
   b('feet',p,'boot_cuff',(-2.35,8.8,-2.52),(2.35,9.55,2.52),'trim')
   self.jewel('feet',p,'toe_rune',(0,10.8,-toe-.26),1.15,1.1,tone=s>0)
   outer=s*2.4
   if t in ('star','prism'):self.spike('feet',p,'crystal_ankle',(outer,9.75,.5),1.85,1.05,'crystal_glass',(0,0,s*28),s>0)
   elif t=='tree':self.beam('feet',p,'boot_leaf',(outer,10.3,0),(outer+s*.7,8.6,1),.6,1.6,'secondary')
   elif t=='seal':b('feet',p,'split_toe_trim',(-.35,10.65,-toe-.08),(.35,12.25,-toe+.25),'trim')
   elif t=='fang':self.spike('feet',p,'boot_claw',(s*1.2,11.2,-toe+.1),1.25,.8,'trim',(90,0,0))
   elif t=='storm':self.beam('feet',p,'boot_conductor',(outer,11.2,-.4),(outer,9.8,1.3),.6,.85,'accent',s>0)
   else:self.spike('feet',p,'heel_spur',(outer,10.7,1.5),1.6,1,'secondary',(32,0,s*32))
 def build(self):self.head();self.torso();self.legs();self.boots();return self.cs

def net_size(c):
 w,h,d=[max(1,math.ceil(b-a-1e-7)) for a,b in zip(c['from'],c['to'])]
 if c.get('shape')=='hair_taper':h=math.ceil(math.hypot(h,max(w,d)/2))
 return w,h,d
def tilekey(c):return c['material'],c['tone'],net_size(c),c['finish']
def layout(cs,width=256):
 positions={};x=y=2;row=0
 for c in cs:
  key=tilekey(c)
  if key in positions:continue
  w,h,d=net_size(c);tw,th=2*(w+d)+4,h+d+4
  if x+tw>width:x=2;y+=row;row=0
  positions[key]=(x,y);x+=tw;row=max(row,th)
 height=128
 while height<y+row+2:height*=2
 return positions,(width,height)

def paint(s,cs,mail=False):
 positions,size=layout(cs);im=Image.new('RGBA',size);hm=np.full((size[1],size[0]),225,np.uint8);roles=np.zeros(hm.shape,np.uint8);tones=np.zeros_like(hm)
 pal={'metal':rgb(s.p[4]),'secondary':rgb(s.p[5]),'trim':rgb(s.p[8]),'cloth':rgb('#211E35' if s.index<3 else '#202831'),'edge':rgb('#161923'),'visor':rgb('#070B16'),'crystal_glass':rgb(s.p[5])}
 drawn=set()
 for c in cs:
  key=tilekey(c);x,y=positions[key];u,v=x+2,y+2;w,h,d=net_size(c)
  c['uv']=[u,v];c['uv_faces']=[[u+d,v],[u+d+w,v],[u,v+d],[u+d,v+d],[u+d+w,v+d],[u+2*d+w,v+d]]
  if key in drawn:continue
  drawn.add(key);mat,tone,_,finish=key;color=rgb(s.p[6+int(tone)]) if mat=='accent' else pal[mat];alpha=166 if mat=='crystal_glass' else 255
  code={'metal':1,'secondary':2,'trim':3,'cloth':4,'accent':5,'visor':6,'edge':7,'crystal_glass':8}[mat]
  for face,(xx,yy,ww,hh) in enumerate([(u+d,v,w,d),(u+d+w,v,w,d),(u,v+d,d,h),(u+d,v+d,w,h),(u+d+w,v+d,d,h),(u+2*d+w,v+d,w,h)]):
   # Fill a 1px gutter as well; all face extents remain on the exact unit grid.
   ImageDraw.Draw(im).rectangle((xx-1,yy-1,xx+ww,yy+hh),fill=shade(color,.78)+(alpha,))
   for py in range(hh):
    for px in range(ww):
     f=1.03 if py==0 else .67 if py==hh-1 else .84 if py>hh*.62 else 1
     if px==ww-1 and ww>2:f*=.76
     if px==0 and ww>3:f*=1.12
     if finish=='gem' or mat=='crystal_glass':
      if px+py<min(ww,hh):f*=1.17
      if px==ww//2 and py<hh-1:f*=1.15
     if mat=='cloth':f=.76 if px%3==0 else .93
     if mat=='visor':f=.8 if py==0 else .56
     if mail and mat in ('metal','secondary'):
      a,b=(px+(py//2%2)*2)%4,py%4;f=1.2 if (a,b) in ((1,0),(2,0),(0,1)) else .38 if a in (1,2) and b in (1,2) else .64
     out=shade(color,f);groove=False
     if finish in ('etched','breast','rune') and ww>=4 and hh>=3 and mat not in ('visor','cloth'):
      inside=0<px<ww-1 and 0<py<hh-1
      sig=s.theme
      groove=inside and ((sig=='star' and (px+py)%7==0) or (sig=='seal' and (px==ww//2 or py%4==1 and px<ww-2)) or (sig=='prism' and (px-py)%6==0) or (sig=='tree' and (px==ww//2 or abs(px-ww//2)==py%3 and py%3>0)) or (sig=='fang' and (abs(px-ww//2)==py//2%3)) or (sig=='storm' and px==(py//2%2)*2+1) or (sig=='ember' and (px+py//2)%5==0))
      if groove:out=shade(pal['trim'],.85 if py%2 else 1.13)
     im.putpixel((xx+px,yy+py),out+(alpha,));hm[yy+py,xx+px]=190 if groove else max(180,min(251,round(224*f)));roles[yy+py,xx+px]=code;tones[yy+py,xx+px]=int(tone)
 # The native spec/normal maps correspond to this exact atlas and physical pixel density.
 spec=np.zeros((*roles.shape,4),np.uint8);spec[:,:,0]=np.select([roles==1,roles==2,roles==3,roles==4,roles==5,roles==8],[218,220,235,20,225,245],default=25)
 spec[:,:,1]=np.where(np.isin(roles,[1,2,3]),230,12);spec[:,:,3]=np.where(roles==5,190,0)
 if s.mid.endswith('_crystal'):spec[:,:,1]=np.where(np.isin(roles,[1,2]),48,spec[:,:,1]);spec[:,:,0]=np.where(np.isin(roles,[1,2]),241,spec[:,:,0])
 dy,dx=np.gradient(hm.astype(float)/255);normal=np.stack([np.clip(128-dx*18,0,255),np.clip(128+dy*18,0,255),np.full_like(roles,255),hm],2).astype(np.uint8)
 return im,Image.fromarray(spec),Image.fromarray(normal),roles,tones

ANCHORS={'head':[0,0,0],'body':[0,0,0],'waist':[0,12,0],'right_arm':[-5,2,0],'left_arm':[5,2,0],'right_leg':[-2,12,0],'left_leg':[2,12,0]}
BOXES={'head':([-4,-8,-4],[4,0,4]),'body':([-4,0,-2],[4,12,2]),'right_arm':([-3,-2,-2],[1,10,2]),'left_arm':([-1,-2,-2],[3,10,2]),'right_leg':([-2,0,-2],[2,12,2]),'left_leg':([-2,0,-2],[2,12,2])}
def skin_coverage(cs):
 result={}
 for slot in KINDS.values():
  surface={}
  for part,(lo,hi) in BOXES.items():
   points=[];normals=[]
   for axis in range(3):
    dims=[i for i in range(3) if i!=axis]
    for sign in (-1,1):
     for u in np.arange(lo[dims[0]]+.5,hi[dims[0]]):
      for v in np.arange(lo[dims[1]]+.5,hi[dims[1]]):
       p=np.zeros(3);p[axis]=lo[axis] if sign<0 else hi[axis];p[dims]=[u,v];points.append(p+ANCHORS[part]);n=np.zeros(3);n[axis]=sign;normals.append(n)
   pts=np.array(points);ns=np.array(normals);covered=np.zeros(len(points),bool)
   for c in cs:
    if c['slot']!=slot or c['part']!=part or c['material'] in ('accent','crystal_glass') or c.get('shape'):continue
    r=rotation(c['rotation']);o=np.array(c['origin']);local=(pts-o-np.array(ANCHORS[part]))@r;vec=ns@r;lower=np.array(c['from'])-o;upper=np.array(c['to'])-o
    near=np.full(len(pts),-np.inf);far=np.full(len(pts),np.inf);valid=np.ones(len(pts),bool)
    for axis in range(3):
     zero=np.abs(vec[:,axis])<1e-9;valid&=~zero|((local[:,axis]>=lower[axis]-.015)&(local[:,axis]<=upper[axis]+.015));den=np.where(zero,1,vec[:,axis]);a=(lower[axis]-local[:,axis])/den;b=(upper[axis]-local[:,axis])/den;near=np.maximum(near,np.where(zero,-np.inf,np.minimum(a,b)));far=np.minimum(far,np.where(zero,np.inf,np.maximum(a,b)))
    covered|=valid&(far>=np.maximum(near,0)-.015)&(near<=1.25)
   if covered.any():surface[part]=sum(1<<int(i) for i in np.where(covered)[0]).to_bytes((len(pts)+7)//8,'little').hex()
  if surface:result[slot]=surface
 return result

def fit_profile(cs):
 slots={slot:{} for slot in KINDS.values()};support={}
 for i,c in enumerate(cs):
  pts=corners(c);slots[c['slot']][c['part']+'#'+str(i)]=[pts.min(0).round(5).tolist(),pts.max(0).round(5).tolist()]
 for part in ('right_arm','left_arm'):
  ps=[corners(c) for c in cs if c['slot']=='chest' and c['part']==part];allpts=np.concatenate(ps);front=[]
  for y in range(-12,14):
   z=-2.
   for c in cs:
    if c['slot']!='chest' or c['part']!=part:continue
    pts=corners(c);lo,hi=pts.min(0),pts.max(0)
    if lo[1]<=y+.5 and hi[1]>=y-.5:z=min(z,float(lo[2]))
   front.append(round(z,5))
  support[part]={'top':round(float(allpts[:,1].min()),5),'back':round(float(allpts[:,2].max()),5),'front':front}
 return {'slots':slots,'support':support}

def generate(output):
 out=Path(output);base=out/ASSET;profiles=read(ROOT/ASSET/'armor_fit_profiles.json');coverage=read(ROOT/ASSET/'armor_skin_coverage.json');report=[]
 for index,mid in enumerate(PROFILES):
  s=Suit(mid,index);cs=s.build();im,sp,no,roles,tones=paint(s,cs);mail,*_=paint(s,copy.deepcopy(cs),True)
  # Compact emission stores only accent islands, never the full suit or translucent glass.
  glow=[c for c in cs if c['material']=='accent'];positions,gsize=layout(glow,64);done=set();frames=[Image.new('RGBA',gsize) for _ in range(16)]
  for c in glow:
   key=tilekey(c);x,y=positions[key];u,v=x+2,y+2;w,h,d=net_size(c);c['emissive_uv']=[u,v];c['emissive_uv_faces']=[[u+d,v],[u+d+w,v],[u,v+d],[u+d,v+d],[u+d+w,v+d],[u+2*d+w,v+d]]
   if key in done:continue
   done.add(key);a,b=c['uv'];tile=im.crop((a,b,a+2*(w+d),b+h+d))
   for f in range(16):
    arr=np.array(tile);alpha=arr[:,:,3].astype(float);yy,xx=np.indices(alpha.shape);wave=.68+.22*np.sin(f*math.tau/16+yy*.5+int(c['tone'])*math.pi)
    arr[:,:,:3]=np.clip(arr[:,:,:3]*wave[:,:,None],0,255).astype(np.uint8);arr[:,:,3]=np.where(alpha>0,145+40*np.sin(f*math.tau/16+yy*.35),0).astype(np.uint8)
    frames[f].paste(Image.fromarray(arr),(u,v))
  palette={'metal':s.p[4],'secondary':s.p[5],'trim':s.p[8],'cloth':'#211E35','accent':s.p[6],'accent_secondary':s.p[7],'ivory':'#EADDC5','edge':'#161923'}
  design={'format_version':5,'id':mid,'name':s.p[0],'style':s.theme,'legendary':True,'fusion_of':list(s.p[1:3]),'palette':palette,'texture_size':list(im.size),'emissive_texture_size':list(gsize),'emissive_materials':['accent'],'uv_scale':1,'uv_absolute':True,'animation':{'frames':16,'ticks_per_frame':4},'cubes':cs,'variants':{'mail':cs},'visual_revision':'fusion-original-v53','authorship':{'geometry':'Original fusion-specific construction for Metallurgia','texture':'Limited palette pixel painting, 1 texel per model unit; two source material colors'},'wearable_fit':{'helmet_decorations':'attached to head and stationary'}}
  write(base/'armor_designs'/f'{mid}.json',design)
  for layer in ('humanoid','humanoid_leggings','humanoid_baby'):
   folder=base/f'textures/entity/equipment/{layer}/armor_v4/{mid}';folder.mkdir(parents=True,exist_ok=True)
   for name,img in [('plate',im),('mail',mail)]:img.save(folder/f'{name}.png');sp.save(folder/f'{name}_s.png');no.save(folder/f'{name}_n.png')
  for name in ('plate','mail'):write(base/f'equipment/armor_v4/{mid}/{name}.json',{'layers':{layer:[{'texture':f'metallurgia:armor_v4/{mid}/{name}'}] for layer in ('humanoid','humanoid_leggings','humanoid_baby')}})
  fx=base/f'textures/entity/armor_fx_v4/{mid}';fx.mkdir(parents=True,exist_ok=True)
  for i,frame in enumerate(frames):
   frame.save(fx/f'{i}.png');a=np.zeros((gsize[1],gsize[0],4),np.uint8);a[:,:,1]=12;a[:,:,3]=np.array(frame)[:,:,3];Image.fromarray(a).save(fx/f'{i}_s.png');Image.new('RGBA',gsize,(128,128,255,235)).save(fx/f'{i}_n.png')
  for kind in KINDS:write(base/f'models/item/voxel_v4/{mid}/{kind}.json',{'parent':'minecraft:item/generated','textures':{'layer0':f'metallurgia:item/armor_v4/{mid}/{kind}'}})
  entry=skin_coverage(cs);coverage['entries'][mid]={'plate':entry,'mail':entry};profile=fit_profile(cs);profiles['materials'][mid]={'plate':profile,'mail':profile}
  report.append({'id':mid,'name':s.p[0],'fusion_of':s.p[1:3],'theme':s.theme,'colors':s.p[4:6],'cubes':len(cs),'slots':{slot:sum(c['slot']==slot for c in cs) for slot in KINDS.values()},'atlas':im.size,'emissive_atlas':gsize,'glass_cubes':sum(c['material']=='crystal_glass' for c in cs)})
  print(mid,len(cs),im.size,'compact glow',gsize,flush=True)
 for filename,data in [('armor_fit_profiles.json',profiles),('armor_skin_coverage.json',coverage)]:
  path=base/filename;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':')),encoding='utf8')
 for kind in KINDS:
  rel=Path(f'src/generated/resources/assets/metallurgia/items/forged_{kind}.json');data=read(ROOT/rel);cases=data['model']['cases'];cases[:]=[c for c in cases if c['when'] not in PROFILES]
  for mid in PROFILES:cases.append({'when':mid,'model':{'type':'minecraft:model','model':f'metallurgia:item/voxel_v4/{mid}/{kind}'}})
  write(out/rel,data)
 write(out/'fusion_armor_v53_report.json',{'revision':'V53','sets':report,'pieces':28,'game_launched':False})
 return report

def install(stage):
 stage=Path(stage);owned=[]
 for mid in PROFILES:
  for kind in KINDS:
   assert (stage/ASSET/f'textures/item/armor_v4/{mid}/{kind}.png').exists(), 'Render the native slot icons before --apply'
 for base in ('src/main/resources','src/generated/resources'):
  for p in (stage/base).rglob('*'):
   if p.is_file():
    rel=p.relative_to(stage);dest=ROOT/rel;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest);owned.append(rel.as_posix())
 write(ROOT/'work/armor_v53/installed.json',owned);print('Installed',len(owned),'fusion resources')

def main():
 parser=argparse.ArgumentParser();parser.add_argument('--output',type=Path,default=ROOT/'work/armor_v53/stage');parser.add_argument('--apply',action='store_true');args=parser.parse_args()
 generate(args.output)
 if args.apply:install(args.output)

if __name__=='__main__':main()
