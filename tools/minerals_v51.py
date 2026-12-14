"""Minecraft-density mineral facets, reflective metalwork and tall heraldic banners.

Edits the project's native procedural asset source. No external image assets.
Only writes V51 resources and the selected block-model definitions.
"""
from pathlib import Path
import json,re,hashlib,math
from PIL import Image,ImageDraw,ImageFilter
import numpy as np
from horse_armor_v48 import catalog,PROFILES,GLYPHS
from generate_weapons import pbr_maps
from greatsword_v9 import magical

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/metallurgia'
G=ROOT/'src/generated/resources/assets/metallurgia/models/block'
W=ROOT/'work/minerals_v51'
T=A/'textures/block/mineral_v51';M=A/'models/block/mineral_v51'
SOURCE=(ROOT/'src/main/java/com/metallurgia/metal/Metal.java').read_text(encoding='utf8')
ORDER=re.findall(r'^\s*[A-Z_]+\((?:Kind\.[A-Z]+, )?"([a-z_]+)"',SOURCE,re.M)
COLORS={mid:tuple(bytes.fromhex(c)) for mid,c in re.findall(r'"([a-z_]+)", "[^"\n]+", "[^"\n]+", 0x([A-Fa-f0-9]{6})',SOURCE)}
MATS={m['id']:m for m in catalog() if not m['vanilla']}
VEINS={
 'tin':'plates','lead':'strata','zinc':'forks','silver':'needles','nickel':'plates',
 'cobalt':'geodes','titanium':'needles','platinum':'grains','brasanium':'fissures',
 'umbralium':'forks','tungsten':'strata','astralium':'stars','chromium':'plates',
 'bismuth':'terraces','orichalcum':'forks','mithril':'needles','adamantite':'fissures',
 'luminium':'roots','ignite':'fissures','glacite':'needles','umbrite':'forks',
 'solarite':'stars','fulgurite':'forks','abyssite':'strata','resolvite':'plates',
 'couragite':'geodes','furorite':'fissures','esperite':'roots','jade':'strata',
 'ruby':'geodes','sapphire':'geodes','topaz':'needles','ethereal_crystal':'stars',
 'blood_crystal':'fissures','void_crystal':'geodes','solar_crystal':'stars',
 'glacial_crystal':'needles','spirit_crystal':'prisms',
}
LAYOUTS=[[(3,3),(10,2),(12,9),(5,12)],[(3,4),(10,5),(4,11),(12,13)],
 [(5,2),(12,4),(3,9),(9,12)],[(2,3),(9,3),(12,10),(4,12)],
 [(3,2),(11,3),(7,8),(3,13),(13,13)],[(4,4),(12,3),(3,11),(11,12)]]

def dump(path,data):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data,indent=2,ensure_ascii=False),encoding='utf8')
def mix(a,b,t):return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
def tone(c,f):return tuple(max(0,min(255,round(v*f))) for v in c)
def code(mid):return int(hashlib.sha256(mid.encode()).hexdigest()[:8],16)
def bright(mat):return magical(mat) or mat['legendary']
def color(mat):return mix(COLORS[mat['id']],mat['palette']['metal'],.25)

def ore_mask(mid):
 style=VEINS[mid];seed=code(mid);im=Image.new('L',(16,16));d=ImageDraw.Draw(im)
 for j,(x,y) in enumerate(LAYOUTS[seed%len(LAYOUTS)]):
  n=(seed>>(j*3))%3;x=max(2,min(13,x+(n==2)));y=max(2,min(13,y-(n==1)))
  if style=='plates':d.polygon([(x-2,y-1),(x+1,y-2),(x+2,y),(x+1,y+2),(x-2,y+1)],fill=1)
  elif style=='strata':d.polygon([(x-2,y-1),(x+2,y-1),(x+3,y),(x+1,y+1),(x-3,y+1)],fill=1)
  elif style=='needles':d.polygon([(x,y-3),(x+1,y-1),(x+1,y+2),(x,y+3),(x-1,y+1),(x-1,y-1)],fill=1)
  elif style=='geodes':d.polygon([(x-1,y-2),(x+1,y-2),(x+2,y),(x+1,y+2),(x-1,y+2),(x-2,y)],fill=1)
  elif style=='prisms':d.polygon([(x,y-2),(x+2,y),(x,y+2),(x-2,y)],fill=1)
  elif style=='terraces':
   d.rectangle((x-2,y-2,x+2,y+2),fill=1);d.rectangle((x-1,y-1,x+1,y+1),fill=0);d.point((x,y),fill=1)
  elif style=='stars':d.polygon([(x,y-3),(x+1,y-1),(x+3,y),(x+1,y+1),(x,y+3),(x-1,y+1),(x-3,y),(x-1,y-1)],fill=1)
  elif style=='roots':d.line([(x-1,y+2),(x,y),(x+1,y-2)],fill=1,width=2);d.line([(x,y),(x-2,y-1)],fill=1,width=1)
  elif style=='forks':d.line([(x-1,y+2),(x,y),(x-1,y-2)],fill=1,width=2);d.line([(x,y),(x+2,y-2)],fill=1,width=2)
  else:d.line([(x-2,y+2),(x,y+1),(x-1,y-1),(x+2,y-2)],fill=1,width=2)
 return im

def ore(mat):
 mask=ore_mask(mat['id']);im=Image.new('RGBA',(16,16));roles=np.zeros((16,16),dtype=np.uint8)
 c=color(mat);p=mat['palette'];s=code(mat['id']);m=np.array(mask)>0
 for y in range(16):
  for x in range(16):
   if not m[y,x]:continue
   upper=y==0 or not m[y-1,x];left=x==0 or not m[y,x-1]
   lower=y==15 or not m[y+1,x];right=x==15 or not m[y,x+1]
   value=mix(c,p['ivory'],.5) if upper or left else tone(c,.52) if lower or right else c
   if mat['id']=='bismuth':value=mix(value,[(214,151,184),(119,199,194),(219,178,105)][(x+y//2)%3],.40)
   if m[y,x] and (x*2+y+s)%9==0 and not (lower or right):value=mix(c,p['ivory'],.83);roles[y,x]=2
   else:roles[y,x]=1
   if bright(mat) and not (lower and right) and (x+2*y+s)%7==0:roles[y,x]=3;value=mix(c,p['accent'],.7)
   im.putpixel((x,y),(*value,255))
 return im,roles

def storage(mat):
 mid=mat['id'];idx=ORDER.index(mid);seed=code(mid);mode=idx%7
 im=Image.new('RGBA',(16,16));roles=np.ones((16,16),dtype=np.uint8);d=ImageDraw.Draw(im)
 c=color(mat);edge=tone(c,.48);hi=mix(c,mat['palette']['ivory'],.60)
 for y in range(16):
  for x in range(16):
   # Broad, discrete reflection bands, with room for a quiet central surface.
   band=x+y//2
   value=mix(c,hi,.25) if band<8 else tone(c,.87) if band>17 else c
   if band in (5,6):value=mix(c,hi,.56)
   if x==0 or y==0:value=hi
   if x==15 or y==15:value=edge
   im.putpixel((x,y),(*value,255))
 def line(points,col=edge,width=1,role=0):
  d.line(points,fill=(*col,255),width=width)
  temp=Image.new('L',(16,16));ImageDraw.Draw(temp).line(points,fill=255,width=width);roles[np.array(temp)>0]=role
 if mode==0:
  d.rectangle((2,2,13,13),outline=(*edge,255));d.line([(3,3),(12,3),(12,12)],fill=(*hi,255))
 elif mode==1:
  for y in (5,10):line([(1,y),(14,y)])
  for j,x in enumerate((5,10,7)):line([(x,1+j*5),(x,4+j*5)])
 elif mode==2:
  for y in (5,11):line([(2,y-2),(8,y+1),(13,y-2)])
 elif mode==3:
  line([(5,2),(10,2),(13,5),(13,10),(10,13),(5,13),(2,10),(2,5),(5,2)])
 elif mode==4:
  for x in (3,12):line([(x,2),(x,13)])
  line([(4,5),(11,5)]);line([(4,10),(11,10)])
 elif mode==5:
  line([(2,4),(6,4),(6,7),(10,7),(10,11),(13,11)])
  line([(2,12),(5,12),(5,9)],hi,role=2)
 else:
  line([(3,2),(3,12),(12,12),(12,3),(6,3),(6,9),(9,9)],edge)
 # Distinct corner setting and maker's stamp, independent of the palette.
 for x,y in ((2,2),(13,2),(2,13),(13,13)):
  if (seed>>(x+y))&1:d.point((x,y),fill=(*hi,255));roles[y,x]=2
 if mid=='bismuth':
  for x,y in ((4,4),(6,6),(8,8),(10,10)):d.line([(x,12),(x,y),(12,y)],fill=(*mix(c,[(120,220,202),(219,172,90),(170,121,230)][x%3],.65),255))
 if mid=='damascus_steel':
  for y in (4,7,10):line([(2,y),(5,y-1),(9,y+1),(13,y)],tone(c,.7))
 # Six small hallmark studs uniquely identify the material's metalwork layout.
 for k in range(6):
  x=5+k;on=(idx>>k)&1
  roles[13,x]=2 if on else 1;im.putpixel((x,13),(*(hi if on else tone(c,.82)),255))
 if bright(mat):
  gx=6+seed%3;gy=6+(seed//3)%3
  for dx,dy in ((0,-1),(-1,0),(0,0),(1,0),(0,1)):
   roles[gy+dy,gx+dx]=3;im.putpixel((gx+dx,gy+dy),(*mix(c,mat['palette']['accent'],.68),255))
 return im,roles

def banner(mat):
 mid=mat['id'];idx=ORDER.index(mid);seed=code(mid);tail=idx%5;p=mat['palette']
 im=Image.new('RGBA',(16,32));roles=np.zeros((32,16),dtype=np.uint8)
 cloth=mix(p['cloth'],color(mat),.12);trim=mix(color(mat),p['ivory'],.38)
 for y in range(28):
  for x in range(16):
   cut=(tail==0 and y>25+min(x,15-x)//3 or tail==1 and y>27-abs(x-7.5)*.35 or
        tail==2 and y>23+abs(x-7.5)*.5 or tail==3 and y>=26 and (x//3)%2==0)
   if cut:continue
   value=tone(cloth,(.88,1.02,1.10,1.0,.83,1.04,1.08,1.0)[x%8])
   border=x in (1,14) or y in (2,24)
   stitch=x in (2,13) and (y+idx)%4==0 or y==4 and (x+idx)%4==0
   if border:value=trim;roles[y,x]=1
   elif stitch:value=mix(trim,p['ivory'],.25);roles[y,x]=1
   im.putpixel((x,y),(*value,255))
 d=ImageDraw.Draw(im)
 shield=[(7,6),(12,8),(12,17),(8,22),(3,18),(3,8)]
 d.polygon(shield,fill=(*tone(color(mat),.30),255));d.line(shield+[shield[0]],fill=(*trim,255))
 glyph=GLYPHS[PROFILES[mid][0]];stamp=Image.new('L',(7,7))
 for y,row in enumerate(glyph):
  for x,v in enumerate(row):
   if v=='#':stamp.putpixel((x,y),255)
 stamp=stamp.resize((8,10),Image.Resampling.NEAREST)
 for y in range(10):
  for x in range(8):
   if stamp.getpixel((x,y)):
    xx,yy=x+4,y+9;value=mix(trim,p['ivory'],.35 if x+y<8 else .04)
    im.putpixel((xx,yy),(*value,255));roles[yy,xx]=3 if bright(mat) else 2
 # Material-specific heraldic marks and stitches at both feet of the shield.
 for k in range(5):
  if (seed>>k)&1:
   for x in (4+k*2,):
    if x<13 and im.getpixel((x,23))[3]:im.putpixel((x,23),(*trim,255));roles[23,x]=1
 for y in (6+idx%3,20+idx%3):
  for x in (0,15):im.putpixel((x,y),(*trim,255));roles[y,x]=1
 return im,roles

def save_maps(path,im,roles,mat,animate=False):
 frames=8 if animate else 1;images=[];normals=[];specs=[]
 for frame in range(frames):
  tex=im.copy();normal=Image.new('RGBA',im.size,(128,128,255,255));spec=Image.new('RGBA',im.size)
  for role,label in ((0,'cloth' if path.parent.name=='banners' else 'engraved'),(1,'gem' if mat['gem'] else 'metal'),(2,'glass' if mat['gem'] else 'blade'),(3,'rune')):
   nm,sm=pbr_maps(im,label,mat,frame)
   if role==3:
    for y in range(im.height):
     for x in range(im.width):
      if roles[y,x]!=3:continue
      rgba=im.getpixel((x,y));pulse=.28+.25*math.sin((frame+x*.1+y*.06)*math.pi/4)**2
      tex.putpixel((x,y),(*mix(rgba[:3],mat['palette']['ivory'],pulse),rgba[3]))
   mask=Image.fromarray(((roles==role)&(np.array(im)[:,:,3]>0)).astype('uint8')*255)
   normal.paste(nm,(0,0),mask);spec.paste(sm,(0,0),mask)
  if path.parent.name!='banners':
   # Pixel-sized bevels: smooth exposed mineral faces, rough recessed seams.
   opaque=np.array(im)[:,:,3]>0
   for y in range(im.height):
    for x in range(im.width):
     if not opaque[y,x]:continue
     left=x==0 or not opaque[y,x-1];up=y==0 or not opaque[y-1,x]
     right=x==im.width-1 or not opaque[y,x+1];down=y==im.height-1 or not opaque[y+1,x]
     n=normal.getpixel((x,y));normal.putpixel((x,y),(116 if left else 140 if right else n[0],116 if up else 140 if down else n[1],n[2],245 if roles[y,x] else 215))
  images.append(tex);normals.append(normal);specs.append(spec)
 for suffix,stack in (('',images),('_n',normals),('_s',specs)):
  atlas=Image.new('RGBA',(im.width,im.height*frames))
  for i,f in enumerate(stack):atlas.paste(f,(0,i*im.height))
  p=path.with_name(path.stem+suffix+'.png');p.parent.mkdir(parents=True,exist_ok=True);atlas.save(p)
  meta=p.with_suffix('.png.mcmeta')
  if animate:dump(meta,dict(animation=dict(width=im.width,height=im.height,frametime=8,interpolate=False)))
  else:meta.unlink(missing_ok=True)

def cube(a,b,texture,uv=None):
 x,y,z=a;X,Y,Z=b
 dims={'north':(X-x,Y-y),'south':(X-x,Y-y),'west':(Z-z,Y-y),'east':(Z-z,Y-y),'up':(X-x,Z-z),'down':(X-x,Z-z)}
 return dict(from_=a,to=b,faces={face:dict(texture='#'+texture,uv=uv or [0,0,*size]) for face,size in dims.items()})
def box(a,b,texture,uv=None):
 c=cube(a,b,texture,uv);c['from']=c.pop('from_');return c
def parents():
 core=box([0,0,0],[16,16,16],'base');overlay=box([-.005]*3,[16.005]*3,'overlay',[0,0,16,16])
 for e in (core,overlay):
  for f,face in e['faces'].items():face['cullface']=f
 dump(M/'ore.json',dict(parent='minecraft:block/block',textures=dict(particle='#base'),elements=[core,overlay]))
 for style in range(8):
  cloth=box([0,-12,14.75],[16,16,15.5],'cloth',[0,0,16,14])
  cloth['faces']['west']['uv']=[0,0,.75,14];cloth['faces']['east']['uv']=[15.25,0,16,14]
  cloth['faces']['up']['uv']=[0,0,16,.375];cloth['faces']['down']['uv']=[0,13.625,16,14]
  elements=[cloth,box([-1,15.5,14],[8,16.5,15.5],'rod'),box([8,15.5,14],[17,16.5,15.5],'rod')]
  for x in (-1,16):
   elements.append(box([x-.5,15,13.75],[x+.5,17,15.75],'rod'))
   if style%4==1:elements.append(box([x-.25,17,14],[x+.25,18.5,15.5],'rod'))
   elif style%4==2:elements.append(box([x-1,16,14],[x+1,17,15.5],'rod'))
   elif style%4==3:
    for dy in range(2):elements.append(box([x-.7+dy*.25,17+dy*.5,14],[x+.7-dy*.25,17.5+dy*.5,15.5],'rod'))
  if style>=4:
   for x in (2,13):elements.append(box([x,-12,14.5],[x+1,-10.5,15.75],'rod'))
  display=dict(gui=dict(rotation=[10,-25,0],translation=[0,2,0],scale=[.45]*3),ground=dict(rotation=[0,0,0],translation=[0,5,0],scale=[.3]*3))
  dump(M/f'tapestry_{style}.json',dict(parent='minecraft:block/block',ambientocclusion=False,textures=dict(particle='#cloth'),display=display,elements=elements))

def generate():
 parents();ore_entries=[];block_entries=[];banner_entries=[]
 for p in sorted(G.glob('*_ore.json')):
  old=json.loads(p.read_text(encoding='utf8'));base=old['textures']['base'];mid=p.stem.removesuffix('_ore')
  for prefix in ('deepslate_','nether_','end_'):
   if mid.startswith(prefix):mid=mid[len(prefix):];break
  assert mid in VEINS,mid
  dump(p,dict(parent='metallurgia:block/mineral_v51/ore',textures=dict(base=base,overlay=f'metallurgia:block/mineral_v51/ores/{mid}')))
  ore_entries.append(dict(block=p.stem,material=mid,base=base,style=VEINS[mid]))
 for mid in sorted({p['material'] for p in ore_entries}):
  mat=MATS[mid];im,roles=ore(mat);save_maps(T/f'ores/{mid}.png',im,roles,mat,bright(mat))
 for p in sorted(G.glob('*_tapestry.json')):
  mid=p.stem.removesuffix('_tapestry');mat=MATS[mid];style=ORDER.index(mid)%8
  im,roles=banner(mat);save_maps(T/f'banners/{mid}.png',im,roles,mat)
  dump(p,dict(parent=f'metallurgia:block/mineral_v51/tapestry_{style}',textures=dict(cloth=f'metallurgia:block/mineral_v51/banners/{mid}',rod=f'metallurgia:block/mineral_v51/storage/{mid}')))
  banner_entries.append(dict(material=mid,style=style,emblem=PROFILES[mid][0],cloth_size=[16,28]))
  im,roles=storage(mat);save_maps(T/f'storage/{mid}.png',im,roles,mat,bright(mat))
  dump(G/f'{mid}_block.json',dict(parent='minecraft:block/cube_all',textures=dict(all=f'metallurgia:block/mineral_v51/storage/{mid}')))
  block_entries.append(dict(material=mid,style=ORDER.index(mid)%7))
 report=dict(revision=51,ores=ore_entries,storage=block_entries,banners=banner_entries,physical_texel_density=1)
 dump(W/'generation.json',report)
 print(dict(ore_blocks=len(ore_entries),ore_materials=len({e['material'] for e in ore_entries}),storage=len(block_entries),banners=len(banner_entries)),flush=True)
if __name__=='__main__':generate()
