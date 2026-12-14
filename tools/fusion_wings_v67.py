"""Original seven fusion wing meshes, one physical texel per model unit, no image resampling."""
from pathlib import Path
import json,math,hashlib,copy
import numpy as np
from PIL import Image,ImageDraw
ROOT=Path(__file__).resolve().parents[1];W=ROOT/'work/wings_v67';S=W/'stage';A=S/'src/main/resources/assets/metallurgia';G=S/'src/generated/resources/assets/metallurgia'
PROFILES={
 'astral_crystal':dict(name='Cristal Astral',style='Serafim do Firmamento',kind='feather',pairs=2,span=52,base='#C4CEDD',dark='#7276A2',trim='#DDDDF3',glow='#BCA4FF',tip='#ECE9FF'),
 'animic_crystal':dict(name='Cristal Anímico',style='Dragão das Almas',kind='dragon',pairs=1,span=51,base='#641D39',dark='#301D32',trim='#D3AC55',glow='#7FE5C5',tip='#E7CB7D'),
 'prismatic_crystal':dict(name='Cristal Prismático',style='Aurora de Cristal',kind='crystal',pairs=2,span=48,base='#85BDD3',dark='#3C6C92',trim='#E5C484',glow='#B8F6FF',tip='#D5F1F4'),
 'ascendite':dict(name='Ascendita',style='Arcanjo Ancestral',kind='feather',pairs=2,span=50,base='#DBE1CE',dark='#689D8A',trim='#A5B5A6',glow='#A1F1BE',tip='#F0E9C7'),
 'valorite':dict(name='Valorita',style='Grifo Soberano',kind='feather',pairs=1,span=55,base='#933341',dark='#481E32',trim='#D6AA59',glow='#FFD080',tip='#D7AE67'),
 'cataclysmite':dict(name='Cataclismita',style='Dragão da Tempestade',kind='dragon',pairs=1,span=56,base='#3C546F',dark='#1D2C47',trim='#9B88BE',glow='#A5DCFF',tip='#9FBACE'),
 'infernite':dict(name='Infernita',style='Arquidemônio do Eclipse',kind='demon',pairs=2,span=57,base='#6D2530',dark='#271D2C',trim='#9D5F47',glow='#FFAB5C',tip='#C68D59'),
}
def write(path,d):path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(d,ensure_ascii=False,separators=(',',':')),encoding='utf8')
def rgb(s):return np.array(tuple(bytes.fromhex(s.lstrip('#'))),dtype=float)
def clean(points):
 points=[list(map(float,p)) for p in points];area=sum(a[0]*b[1]-a[1]*b[0] for a,b in zip(points,points[1:]+points[:1]))
 return points if area>0 else list(reversed(points))
class Wings:
 def __init__(self,mid,p):self.mid=mid;self.p=p;self.cs=[];self.side=1
 def panel(self,name,points,z=5.5,depth=.42,mat='metal',finish='feather',segment=None,origin=None):
  if segment is None:
   x=min(p[0] for p in points)
   segment=0
  pts=clean([(self.side*x,y) for x,y in points]);xs,ys=zip(*pts)
  if max(xs)-min(xs)<.01 or max(ys)-min(ys)<.01:return
  c={'slot':'chest','part':'body','name':f'wing67_{name}_{len(self.cs)}','from':[min(xs),min(ys),z-depth/2],'to':[max(xs),max(ys),z+depth/2],
     'origin':origin or [self.side*3,2,5.5],'rotation':[0,0,0],'material':mat,'uv':[0,0],'wing_outline':pts,
     'wing_side':self.side,'wing_segment':segment,'lower_layer':getattr(self,'lower',False),'finish':finish,'uv_density':1}
  self.cs.append(c);return c
 def beam(self,name,a,b,width=1,mat='trim',z=5.8):
  a=np.array(a,dtype=float);b=np.array(b,dtype=float);delta=b-a;n=np.array([-delta[1],delta[0]])/np.linalg.norm(delta)*width/2
  return self.panel(name,[a+n,b+n,b-n,a-n],z,.72,mat,'metal')
 def feather(self,name,a,b,width,mat='metal',z=5.6,finish='feather'):
  a=np.array(a,dtype=float);b=np.array(b,dtype=float);v=b-a;n=np.array([-v[1],v[0]])/np.linalg.norm(v)*width
  pts=[a-n*.22,a+v*.24-n*.5,a+v*.68-n*.37,b,a+v*.74+n*.31,a+v*.24+n*.5,a+n*.18]
  return self.panel(name,pts,z,.38,mat,finish)
 def feather_pair(self,lower=False):
  self.lower=lower
  p=self.p;span=p['span'];crystal=p['kind']=='crystal';scale=.69 if lower else 1;dy=5 if lower else 0
  def P(x,y):return (3+(x-3)*scale,dy+(y*(.78 if lower else 1))+(x-3)*(.43 if lower else 0))
  # An arched armature with overlapping broad coverts, then long separated flight feathers.
  path=[P(3,2),P(17,-10),P(33,-13),P(span,-3)]
  for i in range(3):self.beam(('lower_' if lower else '')+'swept_spar',path[i],path[i+1],1.35 if crystal else 1.8,z=5.4 if lower else 5.7)
  for i in reversed(range(12)):
   t=i/11;x=8+t*(span-10);y=-2-11*math.sin(t*math.pi*.8)
   endx=x+7+7*t;endy=y+11+15*math.sin(t*math.pi*.75)
   if p['name']=='Valorita':endy+=4;endx+=2
   width=(5.5-1.4*t)*scale
   a,b=P(x,y),P(endx,endy)
   glass=(crystal or self.mid=='astral_crystal') and i%3==0
   self.feather(('lower_' if lower else '')+'flight_feather',a,b,width,'crystal_glass' if glass else 'metal',z=5.2 if lower else 5.8,finish='crystal' if crystal else 'feather')
   if i%2==0:
    self.feather('gilded_feather_inlay',P(x+.5,y+1),P(endx-1,endy-2),.54*scale,'trim',z=5.52 if lower else 6.12,finish='metal')
   if i%3==1:
    self.feather('luminous_feather_quill',P(x+.4,y+2),P(x+5,y+9),.42*scale,'accent',z=5.61 if lower else 6.21,finish='magic')
  for i in range(9):
   t=i/8;x=7+t*(span-12);y=-3-10*math.sin(t*math.pi*.8)
   self.feather('overlapping_covert',P(x,y),P(x+5,y+8),3.8*scale,'trim' if i%4==0 else 'metal',z=6 if lower else 6.7,finish='crystal' if crystal else 'feather')
  # Raised shoulder armor and a long crest distinguish the silhouettes of the seven materials.
  self.feather('shoulder_crown',P(5,0),P(12,-16),3.6*scale,'trim',z=6.8)
  if self.mid=='ascendite':
   for k in range(3):
    self.beam('ancestral_branch',P(10+k*7,-8-k),P(17+k*7,-16-k*2),.75,'trim',z=7)
    self.feather('verdant_leaf',P(16+k*7,-15-k*2),P(20+k*7,-20-k*2),1.8,'accent',z=7)
  elif self.mid=='astral_crystal':
   for k in range(3):self.panel('stellar_rune',[(P(15+k*10,-5)[0]-1,P(15+k*10,-5)[1]),P(15+k*10,-8),(P(15+k*10,-5)[0]+1,P(15+k*10,-5)[1]),P(15+k*10,-2)],7.1,.22,'accent','magic')
   if not lower:
    self.panel('stellar_crescent', [P(7,-2),P(11,-13),P(19,-19),P(15,-12),P(12,-5)],7,.5,'trim','crystal')
  elif self.mid=='valorite':
   for k in range(4):self.feather('gryphon_golden_talon',P(9+k*6,-6-k),P(10+k*7,-19-k*1.5),2.5,'trim',z=7.3)
 def crystal_pair(self,lower=False):
  self.lower=lower;scale=.68 if lower else 1
  def P(x,y):return(3+(x-3)*scale,(6 if lower else 0)+y*(.82 if lower else 1)+(x-3)*(.48 if lower else 0))
  for a,b in [((3,2),(17,-10)),((17,-10),(33,-13)),((33,-13),(47,-6))]:self.beam('prismatic_spine',P(*a),P(*b),1.1,'trim',5.4)
  for k in reversed(range(8)):
   x=8+k*5.3;y=-3-8*math.sin(k*.35);tip=(x+10+k*.4,y+16+8*math.sin(k*.3))
   a=np.array(P(x,y));b=np.array(P(*tip));v=b-a;n=np.array([-v[1],v[0]])/np.linalg.norm(v)*(3.7*scale)
   points=[a-n*.25,a+v*.12-n*.65,a+v*.65-n*.55,b,a+v*.6+n*.55,a+v*.15+n*.7]
   self.panel('great_hexagonal_crystal',points,5.8,.8,'crystal_glass' if k%3==0 else 'metal','crystal')
   self.feather('crystal_luminous_facet',a+v*.12,b-v*.08,.48*scale,'accent',6.35,'magic')
   self.feather('crystal_gold_socket',P(x-1,y-2),P(x+3,y+6),2.8*scale,'trim',6.6,'metal')
  for k in range(4):self.feather('ascending_crystal_crown',P(7+k*7,-4-k*2),P(10+k*8,-18-k*1.5),2.4*scale,'metal',6.3,'crystal')
 def membrane_pair(self,lower=False):
  self.lower=lower
  p=self.p;scale=.62 if lower else 1;dy=8 if lower else 0;span=p['span']
  def P(x,y):return(3+(x-3)*scale,dy+y*(.72 if lower else 1)+(x-3)*(.38 if lower else 0))
  # One continuous scalloped membrane with thin bones sitting on the actual surface.
  outline=[(3,3),(10,-10),(22,-21),(36,-22),(span-5,-15),(span+3,1),
    (span-5,-2),(span-9,1),(span-13,11),(span-15,7),(span-20,9),(span-25,21),
    (span-28,15),(span-32,15),(15,26),(13,17),(9,14),(5,15)]
  if self.mid=='cataclysmite':
   outline=[(3,3),(10,-12),(22,-25),(30,-22),(36,-28),(43,-19),(span-5,-17),(span+7,-6),(span+3,1),(span-5,-2),(span-9,1),(span-13,11),(span-15,7),(span-20,9),(span-25,21),(span-28,15),(span-32,15),(15,26),(13,17),(9,14),(5,15)]
  elif self.mid=='animic_crystal':
   outline=[(3,3),(10,-10),(22,-21),(36,-22),(span-5,-15),(span+5,-2),(span+3,1),(span-4,-2),(span-8,1),(span-13,11),(span-16,6),(span-20,9),(span-25,21),(span-28,15),(span-32,15),(15,26),(13,17),(9,14),(5,15)]
  z=5.1 if lower else 5.8
  self.panel('lower_scalloped_membrane' if lower else 'great_scalloped_membrane',[P(x,y) for x,y in outline],z,.34,'cloth','membrane')
  ribs=[[(3,3),(10,-10),(22,-21),(36,-22),(span-5,-15),(span+3,1)],
        [(10,-10),(16,0),(15,26)],[(22,-21),(28,-4),(span-25,21)],[(36,-22),(39,-9),(span-13,11)]]
  for path in ribs:
   for a,b in zip(path,path[1:]):self.beam('raised_wing_bone',P(*a),P(*b),1.25 if lower else 1.65,'trim',z+.55)
  for k in range(5):
   a=(12+k*7,-10-10*math.sin(k*.55));b=(a[0]+3,a[1]-8-(k%2)*3)
   self.feather('demon_hook' if p['kind']=='demon' else 'dragon_crown',P(*a),P(*b),1.9*scale,'trim',z+.7,finish='metal')
  for k in range(4):
   x=15+k*8;y=2-k*3
   if self.mid=='cataclysmite':
    pts=[P(x,y-7),P(x-2,y),P(x+1,y),P(x-1,y+7)]
    for a,b in zip(pts,pts[1:]):self.beam('storm_lightning_vein',a,b,.50,'accent',z+.38)
   elif self.mid=='infernite':
    pts=[P(x,y-8),P(x+1,y-2),P(x-2,y+1),P(x,y+7)]
    for a,b in zip(pts,pts[1:]):self.beam('molten_fissure',a,b,.45,'accent',z+.38)
   else:
    a=P(x,y);self.panel('soul_seal',[(a[0]-1,a[1]),(a[0],a[1]-2),(a[0]+1,a[1]),(a[0],a[1]+2)],z+.43,.19,'accent','magic')
  if self.mid=='animic_crystal':
   self.panel('soul_dragon_crest',[P(7,-3),P(10,-10),P(16,-14),P(12,-6),P(14,-2),P(11,2)],z+.9,.8,'trim','metal')
   for k in range(3):
    a=P(14+k*6,18-k*3);self.beam('ritual_gold_chain',a,(a[0],a[1]+5),.45,'trim',z+.6)
    self.feather('jade_soul_pendant',(a[0],a[1]+4),(a[0]+.2,a[1]+9),1.5,'accent',z+.65)
  elif self.mid=='cataclysmite':
   for k in range(3):
    self.panel('lightning_blade',[P(20+k*8,-16+k),P(22+k*8,-23+k),P(29+k*8,-28+k),P(25+k*8,-21+k)],z+.8,.7,'trim','metal')
    self.feather('suspended_storm_crystal',P(18+k*9,16-k*3),P(19+k*9,23-k*3),1.5,'accent',z+.8,'crystal')
  elif self.mid=='infernite':
   for k in range(2):
    self.panel('arched_demon_horn',[P(7+k*12,-5-k*5),P(7+k*12,-13-k*5),P(12+k*12,-22-k*4),P(11+k*12,-14-k*5),P(11+k*12,-8-k*5)],z+.9,.85,'trim','metal')
    self.feather('obsidian_armor_blade',P(13+k*15,-6),P(20+k*15,8),3,'metal',z+1,'metal')
 def build(self):
  for side in (-1,1):
   self.side=side
   maker=self.crystal_pair if self.p['kind']=='crystal' else self.feather_pair if self.p['kind']=='feather' else self.membrane_pair
   if self.p['pairs']==2:
    maker(True)
   maker()
  self.side=1
  self.panel('dorsal_cradle',[(-3,0),(0,-2),(3,0),(3,8),(0,12),(-3,8)],5.6,1.4,'trim','metal',segment=-1,origin=[0,0,0])
  self.panel('fusion_heart',[(-1.6,3),(0,.5),(1.6,3),(0,6)],6.5,.65,'accent','crystal',segment=-1,origin=[0,0,0])
  # Repeat raised ornaments on the front, around the actual base layer rather than a generic pivot.
  for original in list(self.cs):
   name=original['name']
   if any(token in name for token in ('flight_feather','great_hexagonal_crystal','scalloped_membrane','dorsal_cradle')):continue
   c=copy.deepcopy(original);lower=c.get('lower_layer',False)
   center=(5.1 if lower else 5.8) if self.p['kind'] in ('dragon','demon') else 5.8 if self.p['kind']=='crystal' else 5.2 if lower else 5.8
   if c['wing_segment']<0:center=5.6
   c['from'][2],c['to'][2]=2*center-original['to'][2],2*center-original['from'][2]
   c['name']='wing67_front_'+name[7:]+'_'+str(len(self.cs));self.cs.append(c)
  return self
 def atlas(self):
  width=512;cursorx=cursory=2;rowh=0;rects=[]
  for c in self.cs:
   w=math.ceil(c['to'][0]-c['from'][0])+3;h=math.ceil(c['to'][1]-c['from'][1])+3
   if cursorx+w>width-2:cursorx=2;cursory+=rowh+2;rowh=0
   c['uv']=[cursorx,cursory];rects.append((cursorx,cursory,w,h));cursorx+=w+2;rowh=max(rowh,h)
  height=2**math.ceil(math.log2(cursory+rowh+4));assert height<=1024
  base=Image.new('RGBA',(width,height));normal=Image.new('RGBA',base.size,(128,128,255,255));spec=Image.new('RGBA',base.size,(0,0,0,255));frames=[Image.new('RGBA',base.size) for _ in range(12)]
  colors={m:rgb(self.p[k]) for m,k in [('metal','base'),('cloth','base'),('trim','trim'),('accent','glow'),('crystal_glass','base')]}
  for idx,(c,(x,y,w,h)) in enumerate(zip(self.cs,rects)):
   mat=c['material'];col=colors[mat];finish=c['finish'];dark=rgb(self.p['dark']);tip=rgb(self.p['tip'])
   tile=Image.new('RGBA',(w,h));npix=Image.new('RGBA',(w,h),(128,128,255,255));sp=Image.new('RGBA',(w,h));td=ImageDraw.Draw(tile)
   for yy in range(h):
    for xx in range(w):
     t=yy/max(1,h-1);edge=min(xx,w-1-xx,yy,h-1-yy)
     variation=(((xx*7+yy*11+idx*3)%13)-6)*.9
     color=col.copy()
     if finish=='feather':
      color=col*(.84+.16*(1-t));ridge=abs(xx-w*.48)
      if ridge<.9:color=tip*.98
      elif (xx+yy//3)%4==0:color*=.87
      if edge<1:color=col*.68
     elif finish=='membrane':
      color=col*(.78+.21*abs(xx/max(1,w-1)-.5)*2)+dark*.08
      if ((xx+yy*2)//4)%7==0:color*=1.09
      if edge<1:color=dark*.9
     elif finish=='crystal':
      facet=int(xx/max(1,w)*5);color=col*(.72+facet*.07)
      if xx==w//3 or yy==h//3:color=tip
     elif finish=='metal':
      color=col*(1.17 if xx<w*.27 else .76 if xx>w*.76 else .96)
      if yy%7==1 and xx%5<2:color*=.84
     elif finish=='magic':color=col*(.77+.17*(xx+yy)%3)
     alpha=220 if mat=='crystal_glass' else 255
     tile.putpixel((xx,yy),tuple(np.clip(color+variation,0,255).astype(int))+(alpha,))
     smooth=232 if mat in ('trim','crystal_glass','accent') or finish=='crystal' else 115 if mat=='cloth' else 188
     metal=230 if mat=='trim' else 12 if mat=='crystal_glass' else 32
     sp.putpixel((xx,yy),(smooth,metal,32 if mat=='accent' else 0,255))
   base.paste(tile,(x,y));normal.paste(npix,(x,y));spec.paste(sp,(x,y))
   if mat=='accent':
    c['emissive_uv']=c['uv'];c['emissive_uv_faces']=[c['uv']]*6
    for f,frame in enumerate(frames):
     glow=tile.copy();data=np.array(glow);pulse=.59+.23*math.sin(2*math.pi*f/12+idx*.29)
     data[:,:,:3]=np.clip(data[:,:,:3]*pulse,0,255).astype(np.uint8);data[:,:,3]=210
     frame.paste(Image.fromarray(data),(x,y))
  folder=A/'textures/entity/wings_v67'/self.mid;folder.mkdir(parents=True,exist_ok=True)
  for suffix,im in [('',base),('_n',normal),('_s',spec)]:im.save(folder/f'wings{suffix}.png')
  for i,frame in enumerate(frames):frame.save(folder/f'glow_{i}.png')
  joints={k:[[side*3,2,5.5],[side*17,-10,5.5],[side*33,-13,5.5]] for k,side in [('left',-1),('right',1)]}
  d={'format_version':6,'id':'armor_wings_'+self.mid,'source_metal':self.mid,'name':self.p['style'],'cosmetic_category':'wings','dye_materials':[],
   'texture_size':list(base.size),'uv_scale':1,'uv_absolute':True,'animation':{'frames':12,'ticks_per_frame':4},'wing_joints':joints,
   'texture':f'metallurgia:textures/entity/wings_v67/{self.mid}/wings.png','emissive_texture_size':list(base.size),
   'emissive_texture_prefix':f'metallurgia:textures/entity/wings_v67/{self.mid}/glow_','cubes':self.cs,'variants':{},'authorship':'Original articulated fantasy wings; explicit thin polygon panels, crisp physical-unit pixels, twelve subtle luminous frames.'}
  write(A/f'armor_adornments/armor_wings_{self.mid}.json',d)
  return d
def icons(mid,p):
 im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im);b=tuple(rgb(p['base']).astype(int));t=tuple(rgb(p['trim']).astype(int));g=tuple(rgb(p['glow']).astype(int))
 for s in (-1,1):
  def P(x,y):return(16+s*x,y)
  if p['kind'] in ('dragon','demon'):
   d.polygon([P(1,13),P(4,6),P(10,2),P(15,5),P(14,15),P(10,11),P(9,22),P(5,17),P(3,24)],fill=b)
   d.line([P(1,13),P(4,6),P(10,2),P(15,5)],fill=t,width=1)
   for k in range(3):d.line([P(4+k*3,6-k),P(3+k*3,21-k*3)],fill=t,width=1)
  else:
   for k in range(6):
    x=3+k*2;d.polygon([P(x,9-k//2),P(x+2,7-k//2),P(x+3,16+k),P(x,24-k)],fill=t if k%3==0 else b)
   d.line([P(1,13),P(6,6),P(13,4)],fill=t,width=2)
  if p['pairs']==2:
   for k in range(3):d.polygon([P(2+k*2,18),P(5+k*3,22),P(6+k*3,30-k)],fill=t if k==0 else b)
  d.point(P(7,12),fill=g)
 d.polygon([(15,12),(16,10),(17,12),(16,18)],fill=g)
 name='accessory_armor_wings_'+mid;folder=A/'textures/item';folder.mkdir(parents=True,exist_ok=True)
 im.save(folder/f'{name}.png')
 old=folder/f'{name}_hardware.png'
 if old.exists():old.unlink()
 write(G/f'models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'metallurgia:item/'+name}})
 write(G/f'items/{name}.json',{'model':{'type':'minecraft:model','model':'metallurgia:item/'+name}})
def main():
 rows=[]
 for mid,p in PROFILES.items():
  wings=Wings(mid,p).build();design=wings.atlas();icons(mid,p)
  rows.append(dict(id=mid,name=p['name'],style=p['style'],pairs=p['pairs'],panels=len(wings.cs),atlas=design['texture_size']))
 write(W/'design-manifest.json',rows);print(json.dumps(rows,ensure_ascii=False,indent=2))
if __name__=='__main__':main()
