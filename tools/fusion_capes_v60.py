"""Seven original wearable embroidered mantles. Reuses the native cosmetic cape rig."""
from pathlib import Path
import json,math,copy,hashlib,shutil,argparse
import numpy as np
from PIL import Image,ImageDraw
import fusion_armor_v53 as uv
R=uv.ROOT;A=uv.ASSET;W=R/'work/capes_v60'
PROFILES={
 'astral_crystal':('Manto do Firmamento','#2B2F6B','#BACAD4','#796BA2','#BAA5FF','star'),
 'animic_crystal':('Haori do Oni Anímico','#5A1A2E','#D7B556','#987350','#72D5BF','oni'),
 'prismatic_crystal':('Véu da Aurora Prismática','#3E6F8F','#E6C888','#93BBD1','#A1EDFA','prism'),
 'ascendite':('Manto da Árvore Ancestral','#40466E','#C0C9C5','#39675D','#9BEEC7','tree'),
 'valorite':('Manto do Leão Soberano','#6B1A22','#D6AE59','#A98442','#F7AF69','lion'),
 'cataclysmite':('Manto do Olho da Tempestade','#2E3A57','#9980AA','#7893AE','#A7C6FF','storm'),
 'infernite':('Manto do Arquidemônio','#3A1210','#A8533F','#34323C','#FFAF52','demon'),
}
def read(p):return uv.read(p)
def write(p,d):return uv.write(p,d)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def rgb(c):return uv.rgb(c)

def pattern(theme):
 """31x28 design in model-unit pixels; zero means cloth, 1 trim, 2 metal, 3 light."""
 im=Image.new('L',(32,28));d=ImageDraw.Draw(im)
 def line(p,f=1,w=1):d.line(p,fill=f,width=w)
 def poly(p,f=1):d.polygon(p,fill=f)
 if theme=='star':
  poly([(16,4),(18,9),(23,13),(18,15),(16,22),(14,15),(9,13),(14,9)],1)
  poly([(16,8),(18,13),(16,18),(14,13)],3)
  for s in (-1,1):
   for k in range(3):line([(16+s*3,12+k*2),(16+s*(7+k),10+k*2),(16+s*(9+k),7+k*3)],2)
  for x,y in [(7,5),(24,6),(8,19),(24,20)]:line([(x-1,y),(x+1,y)],3);line([(x,y-1),(x,y+1)],3)
 elif theme=='oni':
  poly([(10,9),(12,7),(20,7),(22,9),(21,16),(16,20),(11,16)],1)
  poly([(10,9),(8,4),(9,2),(13,8)],1);poly([(22,9),(24,4),(23,2),(19,8)],1)
  line([(11,10),(14,11)],3);line([(18,11),(21,10)],3)
  poly([(15,10),(17,10),(18,15),(14,15)],2)
  line([(12,15),(14,17),(18,17),(20,15)],2)
  for x in (12,20):line([(x,14),(x,17)],1)
  for x in (10,16,22):line([(x,21),(x,24)],3)
 elif theme=='prism':
  for s in (-1,1):
   line([(16,4),(16+s*8,12),(16,21)],1)
   line([(16,8),(16+s*4,12),(16,18)],3)
   line([(16+s*9,8),(16+s*11,15),(16+s*6,19)],2)
  line([(16,4),(16,21)],1)
  for x,y in [(9,5),(23,5),(7,19),(25,19)]:poly([(x,y-1),(x+1,y),(x,y+1),(x-1,y)],3)
 elif theme=='tree':
  line([(16,23),(16,9)],1,2)
  for s in (-1,1):
   line([(16,13),(16+s*5,9),(16+s*7,6)],1)
   line([(16,17),(16+s*7,12),(16+s*10,11)],1)
   line([(16,21),(16+s*5,24),(16+s*8,24)],1)
   for x,y in [(5,8),(9,13),(4,16)]:poly([(16+s*x,y),(16+s*(x+3),y-2),(16+s*(x+2),y+1)],2)
  poly([(16,4),(18,7),(16,10),(14,7)],3)
  line([(16,20),(16,12)],3)
 elif theme=='lion':
  poly([(16,5),(20,7),(24,11),(23,16),(20,20),(16,22),(12,20),(9,16),(8,11),(12,7)],1)
  poly([(12,9),(20,9),(21,14),(18,18),(14,18),(11,14)],2)
  line([(12,11),(14,12)],3);line([(18,12),(20,11)],3)
  poly([(14,14),(18,14),(16,16)],1)
  line([(13,16),(13,19)],1);line([(19,16),(19,19)],1)
  poly([(12,6),(11,2),(14,4),(16,1),(18,4),(21,2),(20,6)],1)
 elif theme=='storm':
  poly([(16,5),(22,8),(25,14),(22,20),(16,23),(10,20),(7,14),(10,8)],1)
  poly([(16,7),(21,10),(23,14),(21,18),(16,21),(11,18),(9,14),(11,10)],2)
  poly([(17,8),(13,14),(16,14),(14,20),(20,12),(17,12)],3)
  for s in (-1,1):line([(16+s*11,6),(16+s*9,10),(16+s*12,12),(16+s*10,18)],3)
 elif theme=='demon':
  poly([(10,8),(13,7),(16,9),(19,7),(22,8),(21,16),(16,22),(11,16)],2)
  for s in (-1,1):
   line([(16+s*5,9),(16+s*9,5),(16+s*8,1)],1,2)
   line([(16+s*2,12),(16+s*5,10)],3)
   line([(16+s*2,16),(16+s*3,19)],1)
   for k in range(2):line([(16+s*6,14+k*3),(16+s*11,10+k*3)],1)
  line([(16,11),(16,17)],1);poly([(16,20),(18,23),(16,25),(14,23)],3)
 return np.array(im)

class Cape:
 def __init__(self,mid):self.mid=mid;self.p=PROFILES[mid];self.cs=[];self.theme=self.p[-1]
 def box(self,name,x,y,z,w,h,d,mat='cloth',finish='plain',r=(0,0,0)):
  if name.startswith('fixed_'):z-=.45
  c=dict(slot='chest',part='body',name=f'cape60_{name}_{len(self.cs)}',
   **{'from':[x-w/2,y-h/2,z-d/2],'to':[x+w/2,y+h/2,z+d/2]},
   origin=[x,y,z],rotation=list(r),material=mat,uv_density=1,uv_floor=False,finish=finish,tone=0)
  self.cs.append(c);return c
 def z(self,x,y):return 4.10+max(0,y-3)*.10+.18*math.cos(x*math.pi/3.8)*min(1,max(0,(y-3)/8))
 def cell(self,x,y,mat,back=False):
  z=self.z(x+.5,y+.5)
  c=self.box('embroidered_'+mat if mat!='cloth' else 'woven_drape',x+.5,y+.5,z+(.52 if mat!='cloth' else 0),1.02,1.04,.22 if mat!='cloth' else .8,mat,'stitch' if mat!='cloth' else 'woven')
  if mat=='cloth':c['tone']=min(4,int((1+math.cos((x+.5)*math.pi/3.8))*2.4))
  return c
 def mask(self,x,y):
  t=self.theme;half=6+min(y,12)*.32
  if t=='oni':half=8+min(y,5)*.22
  if t=='lion':half=7+min(y,15)*.26
  if t=='storm':half=7.5+min(y,11)*.3
  if abs(x+.5)>half:return False
  bottom=24
  if t=='star':bottom=24-abs(x+.5)*.3
  elif t=='oni':bottom=23-(1 if 2<abs(x+.5)<3.5 else 0)
  elif t=='prism':bottom=23+(2 if abs(x+.5)<3 else 0)-int(abs(x+.5))%3
  elif t=='tree':bottom=24-((int(abs(x+.5))+1)%4)*.6
  elif t=='lion':bottom=24 if int(x+12)%5<4 else 22
  elif t=='storm':bottom=24-abs(x+.5)*.15+(1 if abs(x+.5)>6 else 0)
  elif t=='demon':bottom=24 if abs(x+.5)>4 else 20+abs(x+.5)*.8
  return 1<=y<bottom
 def build(self):
  mask={(x,y) for y in range(1,26) for x in range(-13,13) if self.mask(x,y)}
  pat=pattern(self.theme)
  for x,y in sorted(mask,key=lambda p:(p[1],p[0])):
   self.cell(x,y,'cloth')
   edge=any((x+dx,y+dy) not in mask for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
   code=int(pat[y,x+16])
   if edge:self.cell(x,y,'trim')
   elif code:self.cell(x,y,{1:'trim',2:'metal',3:'accent'}[code])
   elif y>19 and (x+y)%7==0:self.cell(x,y,'trim')
  # Rear-facing pauldrons and the connected shoulder yoke follow the chest anchor.
  self.box('fixed_shoulder_yoke',0,.7,4.55,9,1.25,1.25,'metal')
  for side in (-1,1):
   self.box('fixed_clasp_plate',side*4.2,1.3,5.1,2.1,2.2,.65,'trim',r=(0,0,side*12))
   self.box('fixed_clasp_jewel',side*4.2,1.3,5.65,1,1,.4,'accent','gem')
   if self.theme in ('star','prism'):
    for j in range(3):self.box('fixed_feather_mantle',side*(5.4+j*.75),2.1+j*.7,4.8,1,3.2-j*.4,.65,'metal',r=(0,0,side*(25+j*6)))
   elif self.theme in ('oni','demon'):
    for j in range(2):self.box('fixed_horned_clasp',side*(4.8+j),.2-j*.7,4.9,.7,2.4,.8,'trim',r=(0,0,side*35))
   elif self.theme=='tree':self.box('fixed_leaf_mantle',side*5.3,2,4.9,2,4,.65,'metal',r=(0,0,side*40))
   elif self.theme=='lion':
    for j in range(3):self.box('fixed_lion_mane_collar',side*(3.2+j),.5+j*.45,4.8,1.1,2,.9,'trim',r=(0,0,side*18))
   else:self.box('fixed_storm_gorget',side*5,1.7,4.8,1,3,.9,'metal',r=(0,0,side*35))
  return self.cs

def paint(s,cs):
 positions,size=uv.layout(cs,128);im=Image.new('RGBA',size);roles=np.zeros((size[1],size[0]),np.uint8)
 colors={'cloth':(255,255,255),'trim':rgb(s.p[2]),'metal':rgb(s.p[3]),'accent':rgb(s.p[4])}
 codes={'cloth':1,'trim':2,'metal':3,'accent':4};done=set();px=im.load()
 for c in cs:
  key=uv.tilekey(c);u,v=positions[key];u+=2;v+=2;w,h,d=uv.net_size(c)
  c['uv']=[u,v];c['uv_faces']=[[u+d,v],[u+d+w,v],[u,v+d],[u+d,v+d],[u+d+w,v+d],[u+2*d+w,v+d]]
  if key in done:continue
  done.add(key);color=colors[c['material']]
  for fi,(xx,yy,ww,hh) in enumerate([(u+d,v,w,d),(u+d+w,v,w,d),(u,v+d,d,h),(u+d,v+d,w,h),(u+d+w,v+d,d,h),(u+2*d+w,v+d,w,h)]):
   for iy in range(-1,hh+1):
    for ix in range(-1,ww+1):
     f=(.98 if fi in (1,3,5) else .75)*(1 if iy<=0 else .84)
     if c['material']=='cloth':f=(.78 if fi in (1,3,5) else .6)*[.77,.84,.92,1,1.05][c['tone']]
     px[xx+ix,yy+iy]=uv.shade(color,f)+(255,);roles[yy+iy,xx+ix]=codes[c['material']]
 spec=np.zeros((*roles.shape,4),np.uint8);spec[:,:,0]=np.select([roles==1,roles==2,roles==3,roles==4],[23,230,211,245],0)
 spec[:,:,1]=np.where(np.isin(roles,[2,3]),230,12);spec[:,:,3]=np.where(roles==4,170,0)
 normal=np.zeros_like(spec);normal[:,:,0:2]=128;normal[:,:,2:]=255
 return im,Image.fromarray(spec),Image.fromarray(normal)

def generate():
 stage=W/'stage';report=[]
 for idx,mid in enumerate(PROFILES):
  s=Cape(mid);cs=s.build();im,sp,no=paint(s,cs);folder=stage/A/f'textures/entity/cosmetics/armor_cape_{mid}'
  folder.mkdir(parents=True,exist_ok=True)
  for name,img in [('base.png',im),('base_s.png',sp),('base_n.png',no)]:img.save(folder/name)
  luminous=[c for c in cs if c['material']=='accent'];loc,gsize=uv.layout(luminous,64);frames=[Image.new('RGBA',gsize) for _ in range(16)]
  for c in luminous:
   u,v=loc[uv.tilekey(c)];u+=2;v+=2;w,h,d=uv.net_size(c);c['emissive_uv']=[u,v]
   c['emissive_uv_faces']=[[u+d,v],[u+d+w,v],[u,v+d],[u+d,v+d],[u+d+w,v+d],[u+2*d+w,v+d]]
   a,b=c['uv'];tile=np.array(im.crop((a,b,a+2*(w+d),b+h+d)));yy,xx=np.indices(tile.shape[:2]);mask=tile[:,:,3]>0
   for f in range(16):
    wave=np.sin(f*math.tau/16+(xx+yy)*.65+idx*.5);arr=tile.copy()
    arr[:,:,:3]=np.clip(arr[:,:,:3]*(.77+.2*wave)[:,:,None],0,255).astype(np.uint8)
    arr[:,:,3]=np.where(mask,155+55*wave,0).astype(np.uint8);frames[f].paste(Image.fromarray(arr),(u,v))
  for f,img in enumerate(frames):
   img.save(folder/f'{f}.png');a=np.zeros((gsize[1],gsize[0],4),np.uint8);a[:,:,1]=12;a[:,:,3]=np.array(img)[:,:,3];Image.fromarray(a).save(folder/f'{f}_s.png')
  data=dict(format_version=6,id='armor_cape_'+mid,source_metal=mid,name=s.p[0],cubes=cs,variants={},texture_size=list(im.size),uv_scale=1,uv_absolute=True,
   animation={'frames':16,'ticks_per_frame':6},texture=f'metallurgia:textures/entity/cosmetics/armor_cape_{mid}/base.png',
   emissive_texture_prefix=f'metallurgia:textures/entity/cosmetics/armor_cape_{mid}/',emissive_texture_size=list(gsize),emissive_materials=['accent'],cosmetic_category='cape',
   dye_materials=['cloth'],default_dye_color=int(s.p[1][1:],16),cosmetic=True,visual_revision='fusion-fitted-mantles-v61',cape_fit=True,cape_full_length=True,
   palette=dict(cloth=s.p[1],trim=s.p[2],metal=s.p[3],accent=s.p[4]),authorship='Original pixel embroidery and stepped silhouettes, native cape fitting and connected cloth hinges; one texel per model unit.')
  write(stage/A/f'armor_adornments/armor_cape_{mid}.json',data)
  # Native generated-item layers preserve cloth dye and immutable metal embroidery.
  icon=Image.new('RGBA',(32,32));hw=Image.new('RGBA',(32,32));di=ImageDraw.Draw(icon);dh=ImageDraw.Draw(hw);pat=pattern(s.theme)
  for y in range(1,26):
   for x in range(-13,13):
    if not s.mask(x,y):continue
    di.point((x+16,y+2),fill=(210,210,210,255))
    edge=any(not s.mask(x+dx,y+dy) for dx,dy in [(1,0),(-1,0),(0,1),(0,-1)])
    code=int(pat[y,x+16]);col=s.p[2] if edge else {1:s.p[2],2:s.p[3],3:s.p[4]}.get(code)
    if col:dh.point((x+16,y+2),fill=rgb(col)+(255,))
  iconpath=stage/A/'textures/item';iconpath.mkdir(parents=True,exist_ok=True);name='accessory_armor_cape_'+mid
  icon.save(iconpath/f'{name}.png');hw.save(iconpath/f'{name}_hardware.png')
  generated=stage/'src/generated/resources/assets/metallurgia'
  write(generated/f'models/item/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'metallurgia:item/'+name,'layer1':'metallurgia:item/'+name+'_hardware'}})
  write(generated/f'items/{name}.json',{'model':{'type':'minecraft:model','model':'metallurgia:item/'+name,'tints':[{'type':'minecraft:dye','default':data['default_dye_color']},{'type':'minecraft:constant','value':-1}]}})
  report.append(dict(material=mid,name=s.p[0],cubes=len(cs),frames=16,atlas=list(im.size)))
  print(mid,len(cs),'plates',flush=True)
 from fusion_cape_items_v60 import resources
 resources(stage,PROFILES)
 write(W/'art-report.json',report);manifest={p.relative_to(stage).as_posix():sha(p) for p in stage.rglob('*') if p.is_file()}
 write(W/'manifest.json',manifest);print('GENERATED',len(manifest),'files')

def install():
 manifest=read(W/'manifest.json')
 for name,digest in manifest.items():
  p=W/'stage'/name;assert sha(p)==digest
  dest=R/name
  if dest.exists():
   b=W/'before'/name;b.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(dest,b)
  dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest)
 print('INSTALLED',len(manifest),'files')
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--install',action='store_true');a=p.parse_args()
 install() if a.install else generate()
