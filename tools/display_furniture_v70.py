"""Original carved wood, metal and velvet exhibition furniture; native pixel materials and models."""
from pathlib import Path
from zipfile import ZipFile
import json,math,copy,hashlib,sys,io
import numpy as np
from PIL import Image,ImageDraw,ImageFont
R=Path(__file__).resolve().parents[1];W=R/'work/display_furniture_v70';S=W/'stage';O=W/'previews';O.mkdir(parents=True,exist_ok=True)
A=S/'src/main/resources/assets/metallurgia';G=S/'src/generated/resources/assets/metallurgia'
WOODS={'oak':(119,77,43),'spruce':(76,56,43),'dark_oak':(48,40,45)}
COLORS={'iron':(66,84,101),'brass':(176,130,65),'stone':(65,76,90),'velvet':(57,23,41),'glass':(166,215,234)}
KINDS={'wall_mount':'Suporte de parede','shield_mount':'Suporte de escudo','katana_rack':'Suporte de katanas','armory_rack':'Armeiro','ingot_shelf':'Prateleira de lingotes','pedestal':'Pedestal','display_case':'Vitrine'}
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def material(name,color):
 im=Image.new('RGBA',(32,32));normal=Image.new('RGBA',(32,32),(128,128,255,255));spec=Image.new('RGBA',(32,32))
 wood=any(name.startswith(w+'_') for w in WOODS)
 for y in range(32):
  for x in range(32):
   d=0;alpha=255
   if wood:
    a,b=(y,x) if name.endswith('planks') else (x,y)
    d=-22 if a%16==0 else 18 if a%16==1 else 0
    if (b+int(2*math.sin(a*.35)))%13 in (2,3):d-=9
    if (a*3+b)%37==0:d+=8
    smooth,metal=115,10
   elif name=='stone':
    d=-17 if y%16==0 else 18 if y%16==1 else 5 if (3*x+5*y)%23==0 else -4 if (x+7*y)%29==0 else 0;smooth,metal=176,10
   elif name=='velvet':d=3 if (x+y)%5==0 else -2 if (x-y)%7==0 else 0;smooth,metal=22,8
   elif name=='glass':alpha=9;smooth,metal=246,10
   else:
    d=33 if x in (1,2) or y==1 else -27 if x in (29,30) or y==30 else 9 if (x+y*2)%23==0 else 0
    smooth,metal=231,231 if name=='brass' else 230
   im.putpixel((x,y),tuple(max(0,min(255,c+d)) for c in color)+(alpha,));spec.putpixel((x,y),(smooth,metal,0,255))
 return im,normal,spec
class Model:
 def __init__(self):self.elements=[]
 def box(self,mat,a,b,rotation=None):
  for axis in range(3):
   if b[axis]-a[axis]>16:
    mid=list(b);mid[axis]=a[axis]+16;start=list(a);start[axis]=mid[axis]
    self.box(mat,a,mid,rotation);self.box(mat,start,b,rotation);return
  e={'from':list(a),'to':list(b),'faces':{side:{'uv':[0,0,16,16],'texture':'#'+mat} for side in ('down','up','north','south','west','east')}}
  # Match physical texel density on the six face planes instead of stretching a plank over every part.
  x,y,z=a;X,Y,Z=b
  for side in ('up','down'):e['faces'][side]['uv']=[0,0,X-x,Z-z]
  for side in ('north','south'):e['faces'][side]['uv']=[0,0,X-x,Y-y]
  for side in ('east','west'):e['faces'][side]['uv']=[0,0,Z-z,Y-y]
  if rotation:e['rotation']=rotation
  self.elements.append(e)
 def oct(self,mat,x0,y0,z0,x1,y1,z1,cut=1):
  self.box(mat,(x0+cut,y0,z0),(x1-cut,y1,z1));self.box(mat,(x0,y0,z0+cut),(x0+cut,y1,z1-cut));self.box(mat,(x1-cut,y0,z0+cut),(x1,y1,z1-cut))
 def plaque(self,mat,x0,y0,x1,y1,z0,z1,cut=1):
  self.box(mat,(x0+cut,y0,z0),(x1-cut,y1,z1));self.box(mat,(x0,y0+cut,z0),(x0+cut,y1-cut,z1));self.box(mat,(x1-cut,y0+cut,z0),(x1,y1-cut,z1))
 def pin(self,x,y,z,mat='trim'):self.box(mat,(x-.28,y-.28,z),(x+.28,y+.28,z+.22))
 def model(self):
  return {'parent':'minecraft:block/block','textures':{'particle':'#planks','iron':'metallurgia:block/display_v70/iron','trim':'metallurgia:block/display_v70/brass','brass':'metallurgia:block/display_v70/brass','velvet':'metallurgia:block/display_v70/velvet'},'elements':self.elements}
def furniture(kind):
 m=Model();b=m.box
 if kind=='wall_mount':
  m.plaque('log',1,1,15,15,14.35,15.9,2);m.plaque('trim',1.4,1.4,14.6,14.6,14.1,14.4,2)
  m.plaque('planks',2,2,14,14,13.8,14.15,2);m.plaque('velvet',3.2,3.2,12.8,12.8,13.65,13.83,1.5)
  for x in (4.1,11.9):
   b('iron',(x-.38,6.5,12.35),(x+.38,9.7,14.0));b('trim',(x-.58,6.3,12.3),(x+.58,6.9,13.7))
  for x,y in ((4,3),(12,3),(4,13),(12,13)):m.pin(x,y,13.5)
  b('trim',(7.5,12.8,13.55),(8.5,14.1,13.8))
 elif kind=='shield_mount':
  m.plaque('log',1,1,15,15,14.6,15.9,3);m.plaque('trim',1.5,1.5,14.5,14.5,14.35,14.65,3)
  m.plaque('planks',2.2,2.2,13.8,13.8,14.12,14.4,2.7);m.plaque('velvet',3.1,3.1,12.9,12.9,14.02,14.15,2)
  b('iron',(7.25,5.8,13.72),(8.75,9.8,14.6));b('trim',(6.6,5.6,13.68),(9.4,6.4,14.4))
  for x,y in ((8,2.6),(8,13.4),(2.6,8),(13.4,8)):m.pin(x,y,13.9)
 elif kind=='katana_rack':
  for x in (1,12):
   m.oct('log',x,0,3,x+3,1.1,13,.6);m.oct('trim',x+.2,1.1,3.3,x+2.8,1.35,12.7,.5)
  b('planks',(2,1.15,7.2),(14,2.1,9.8));b('trim',(2.3,1.3,6.95),(13.7,1.65,7.2))
  for x in (3,13):
   b('log',(x-.8,1.3,7),(x+.8,12.7,9));b('planks',(x-.55,2,6.8),(x+.55,12.4,7.05))
   m.plaque('trim',x-.9,11.4,x+.9,13.2,6.75,9.1,.35);b('iron',(x-.48,3,8.85),(x+.48,11.5,9.1))
   for y in (5.4,9.9):
    b('iron',(x-.5,y,6.4),(x+.5,y+.35,8.9));b('trim',(x-.65,y,6.1),(x+.65,y+.45,6.5));m.pin(x,y+1,6.72)
 elif kind=='armory_rack':
  for x in (0,13):m.oct('log',x,0,3,x+3,1.5,16,.5);b('iron',(x+.3,1.2,4),(x+2.7,1.6,15))
  b('log',(1,1,13),(3,17.5,15.2));b('log',(13,1,13),(15,17.5,15.2))
  b('planks',(1,14,13),(15,16,15.3));b('trim',(1.1,15.6,12.75),(14.9,16,13))
  b('planks',(2,2,13.1),(14,3.1,14.8));b('iron',(2.5,8.8,12.7),(13.5,9.4,13.1))
  for x in (2,14):
   m.plaque('trim',x-1.1,15.9,x+1.1,18.0,12.75,15.4,.5)
   for y in (4,12):m.pin(x,y,12.7)
  for x in (4.2,7.0,9.8,12.1):b('iron',(x-.25,9.1,11.9),(x+.25,10,13));b('trim',(x-.4,9,11.85),(x+.4,9.35,12.2))
 elif kind=='ingot_shelf':
  b('log',(0,0,1),(1.5,16.4,16));b('log',(14.5,0,1),(16,16.4,16));b('planks',(1.5,.8,15),(14.5,16,16))
  for y in (0,8,15):
   b('planks',(1,y,1),(15,y+1,15.5));b('iron',(1,y,.8),(15,y+.3,1.1));b('trim',(1.5,y+.3,.8),(14.5,y+.55,1.0))
  b('log',(.5,16,1),(15.5,17,16));b('trim',(1,16.7,.9),(15,17.1,1.2))
  for x in (.8,15.2):
   for y in (2,13.5):m.pin(x,y,.75)
 elif kind=='pedestal':
  m.oct('stone',1,0,1,15,1.3,15,2);m.oct('trim',1.6,1.3,1.6,14.4,1.65,14.4,2)
  m.oct('stone',3,1.65,3,13,6.2,13,1.5);m.oct('iron',2.1,6.2,2.1,13.9,6.8,13.9,1.6)
  m.oct('stone',1.7,6.8,1.7,14.3,8.25,14.3,1.7);m.oct('trim',2,8.25,2,14,8.55,14,1.7);m.oct('velvet',2.8,8.55,2.8,13.2,9.28,13.2,1.5)
  for x in (4.4,11.6):b('trim',(x-.22,2.4,2.92),(x+.22,5.6,3.12))
  m.plaque('trim',6.5,2.9,9.5,5.6,2.72,3.0,.7);m.plaque('iron',7.1,3.4,8.9,5.1,2.65,2.77,.4)
 elif kind=='display_case':pass
 d=m.model()
 if kind=='pedestal':d['textures'].update(particle='#stone',stone='metallurgia:block/display_v70/stone')
 if kind=='display_case':d['textures'].update(particle='#base',base='metallurgia:block/display_v70/stone',glass='metallurgia:block/display_v70/glass')
 return d
def case_parts(half=.9,top=2.75):
 out=[];l=.5-half;r=.5+half
 def b(mat,a,c):out.append((mat,a,c))
 def oct(mat,x0,y0,z0,x1,y1,z1,cut):
  b(mat,(x0+cut,y0,z0),(x1-cut,y1,z1));b(mat,(x0,y0,z0+cut),(x0+cut,y1,z1-cut));b(mat,(x1-cut,y0,z0+cut),(x1,y1,z1-cut))
 oct('stone',l-.15,0,l-.15,r+.15,.10,r+.15,.13);oct('brass',l-.105,.10,l-.105,r+.105,.125,r+.105,.115)
 oct('stone',l-.09,.125,l-.09,r+.09,.255,r+.09,.11);oct('iron',l-.04,.255,l-.04,r+.04,.282,r+.04,.09)
 oct('velvet',l+.055,.282,l+.055,r-.055,.303,r-.055,.07)
 for x in (l,r):
  for z in (l,r):
   b('iron',(x-.031,.28,z-.031),(x+.031,top+.025,z+.031))
   b('brass',(x-.057,.28,z-.057),(x+.057,.365,z+.057));b('brass',(x-.049,top-.075,z-.049),(x+.049,top+.065,z+.049))
   b('stone',(x-.082,.13,z-.082),(x+.082,.26,z+.082))
 for y in (.31,top-.07):
  for z in (l,r):b('iron',(l,y,z-.031),(r,y+.043,z+.031));b('brass',(l+.05,y+.043,z-.024),(r-.05,y+.055,z+.024))
  for x in (l,r):b('iron',(x-.031,y,l),(x+.031,y+.043,r));b('brass',(x-.024,y+.043,l+.05),(x+.024,y+.055,r-.05))
 b('brass',(.43,.312,l-.052),(.57,.405,l-.026));b('iron',(.475,.335,l-.058),(.525,.382,l-.05))
 for z in (l,r):
  b('brass',(.43,top+.025,z-.025),(.57,top+.065,z+.025));b('brass',(.47,top+.065,z-.021),(.53,top+.12,z+.021))
 b('glass',(l+.04,.37,l-.012),(r-.04,top-.075,l+.012));b('glass',(l+.04,.37,r-.012),(r-.04,top-.075,r+.012))
 b('glass',(l-.012,.37,l+.04),(l+.012,top-.075,r-.04));b('glass',(r-.012,.37,l+.04),(r+.012,top-.075,r-.04))
 b('glass',(l+.04,top-.03,l+.04),(r-.04,top-.012,r-.04));return out
def case_item():
 faces=[];shift=8-(2.75+.12)*8
 for role,a,b in case_parts():
  x,y,z=[c*16 for c in a];X,Y,Z=[c*16 for c in b]
  quads=[[[X,y,z],[x,y,z],[x,Y,z],[X,Y,z]],[[x,y,Z],[X,y,Z],[X,Y,Z],[x,Y,Z]],[[x,y,z],[x,y,Z],[x,Y,Z],[x,Y,z]],[[X,y,Z],[X,y,z],[X,Y,z],[X,Y,Z]],[[x,Y,z],[x,Y,Z],[X,Y,Z],[X,Y,z]],[[x,y,Z],[x,y,z],[X,y,z],[X,y,Z]]]
  face=[dict(texture=role,vertices=q,uv=[[0,16],[16,16],[16,0],[0,0]]) for q in quads]
  for f in face:
   for v in f['vertices']:v[1]+=shift
  faces.extend(face)
 slots={k:'metallurgia:block/display_v70/'+k for k in COLORS};slots['glass']={'sprite':slots['glass'],'force_translucent':True};slots['particle']=slots['stone']
 return dict(type='metallurgia:weapon_mesh',ambientocclusion=False,gui_light='side',textures=slots,elements=[],mesh_faces=faces,display={'gui':{'rotation':[18,35,0],'scale':[.27]*3},'ground':{'translation':[0,4,0],'scale':[.16]*3},'thirdperson_righthand':{'translation':[0,3,0],'scale':[.2]*3},'firstperson_righthand':{'rotation':[0,-90,0],'translation':[1,2,0],'scale':[.2]*3},'fixed':{'rotation':[0,180,0],'scale':[.3]*3}})
def generate():
 tex=A/'textures/block/display_v70';tex.mkdir(parents=True,exist_ok=True)
 for name,c in {**{w+'_'+p:c for w,c in WOODS.items() for p in ('planks','log')},**COLORS}.items():
  for suf,im in zip(('','_n','_s'),material(name,c)):im.save(tex/f'{name}{suf}.png')
 for kind in KINDS:write(A/f'models/block/display/{kind}.json',furniture(kind))
 ids=[]
 for wood in WOODS:
  for kind in ('wall_mount','shield_mount','katana_rack','armory_rack','ingot_shelf'):
   name=wood+'_'+kind;ids.append((name,kind,wood));write(G/f'models/block/{name}.json',{'parent':'metallurgia:block/display/'+kind,'textures':{'planks':'metallurgia:block/display_v70/'+wood+'_planks','log':'metallurgia:block/display_v70/'+wood+'_log','trim':'metallurgia:block/display_v70/'+('iron' if wood=='spruce' else 'brass')}})
 for name,kind in [('stone_pedestal','pedestal'),('display_case','display_case')]:
  ids.append((name,kind,None));write(G/f'models/block/{name}.json',{'parent':'metallurgia:block/display/'+kind,'textures':{'stone':'metallurgia:block/display_v70/stone','top':'metallurgia:block/display_v70/stone','base':'metallurgia:block/display_v70/stone','glass':'metallurgia:block/display_v70/glass'}})
 write(A/'models/item/display_case_v70.json',case_item())
 for name,kind,wood in ids:
  fallback='metallurgia:item/display_case_v70' if kind=='display_case' else 'metallurgia:block/'+name
  write(A/f'models/item/display_icons_v70/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'metallurgia:item/display_icons_v70/'+name}})
  write(G/f'items/{name}.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':'gui','model':{'type':'minecraft:model','model':'metallurgia:item/display_icons_v70/'+name}}],'fallback':{'type':'minecraft:model','model':fallback}}})
 write(W/'furniture-manifest.json',[dict(id=n,kind=k,wood=w) for n,k,w in ids]);print('Generated seven new furniture families, seventeen variants and eleven PBR materials',flush=True)

def box_faces(lo,hi,faces):
    x,y,z=lo;X,Y,Z=hi
    corners={'north':[[X,y,z],[x,y,z],[x,Y,z],[X,Y,z]],'south':[[x,y,Z],[X,y,Z],[X,Y,Z],[x,Y,Z]],
             'west':[[x,y,z],[x,y,Z],[x,Y,Z],[x,Y,z]],'east':[[X,y,Z],[X,y,z],[X,Y,z],[X,Y,Z]],
             'up':[[x,Y,z],[x,Y,Z],[X,Y,Z],[X,Y,z]],'down':[[x,y,Z],[x,y,z],[X,y,z],[X,y,Z]]}
    result=[]
    for side,face in faces.items():
        u,v,U,V=face['uv']
        result.append(dict(vertices=corners[side],uv=[[u,V],[U,V],[U,v],[u,v]],texture=face['texture']))
    return result

"""Nearest-texel mesh preview with opaque depth and back-to-front transparent panes."""
import math
import numpy as np
from PIL import Image

def render(model,texture,size=(570,515),yaw=16,pitch=8):
    W,H=size;T=np.asarray(texture);quads=[(p['vertices'],p['uv']) for p in model['mesh_faces']]
    ay,ax=map(math.radians,(yaw,pitch));cy,sy,cx,sx=math.cos(ay),math.sin(ay),math.cos(ax),math.sin(ax)
    R=np.array([[cy,0,sy],[sx*sy,cx,-sx*cy],[-cx*sy,sx,cx*cy]])
    points=np.concatenate([np.asarray(v)@R.T for v,uv in quads]);lo,hi=points.min(axis=0),points.max(axis=0)
    scale=min((W-18)/(hi[0]-lo[0]),(H-18)/(hi[1]-lo[1]));center=(lo+hi)/2
    out=np.zeros((H,W,4),dtype=np.uint8);zbuf=np.full((H,W),np.inf);triangles=[]
    for vertices,uv in quads:
        v=np.asarray(vertices,dtype=float);normal=np.cross(v[1]-v[0],v[2]-v[0]);normal/=max(1e-8,np.linalg.norm(normal))
        light=.86+.14*abs(float(normal@np.array([-.4,.55,-.73])))
        v=v@R.T;v[:,0]=(v[:,0]-center[0])*scale+W/2;v[:,1]=H/2-(v[:,1]-center[1])*scale
        uv=np.asarray(uv)*texture.width/16
        for ids in (((0,1,2),(0,2,3)) if len(v)==4 else ((0,1,2),)):
            triangles.append((v[list(ids)],uv[list(ids)],light))
    for transparent in (False,True):
        ordered=sorted(triangles,key=lambda t:float(t[0][:,2].mean()),reverse=True) if transparent else triangles
        for tri,uv,light in ordered:
            x0=max(0,int(tri[:,0].min()));x1=min(W-1,int(math.ceil(tri[:,0].max())))
            y0=max(0,int(tri[:,1].min()));y1=min(H-1,int(math.ceil(tri[:,1].max())))
            if x1<x0 or y1<y0:continue
            xx,yy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
            a,b,c=tri;den=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
            if abs(den)<1e-9:continue
            A=((b[1]-c[1])*(xx-c[0])+(c[0]-b[0])*(yy-c[1]))/den
            B=((c[1]-a[1])*(xx-c[0])+(a[0]-c[0])*(yy-c[1]))/den;C=1-A-B
            depth=A*a[2]+B*b[2]+C*c[2];zb=zbuf[y0:y1+1,x0:x1+1]
            mask=(A>=-1e-6)&(B>=-1e-6)&(C>=-1e-6)&(depth<zb-1e-6)
            uu=np.clip((A*uv[0,0]+B*uv[1,0]+C*uv[2,0]).astype(int),0,texture.width-1)
            vv=np.clip((A*uv[0,1]+B*uv[1,1]+C*uv[2,1]).astype(int),0,texture.height-1)
            rgba=T[vv,uu].copy();rgba[:,:,:3]=(rgba[:,:,:3]*light).astype(np.uint8)
            dst=out[y0:y1+1,x0:x1+1]
            if transparent:
                mask&=(rgba[:,:,3]>0)&(rgba[:,:,3]<250)
                if not mask.any():continue
                source=rgba[mask].astype(float)/255;target=dst[mask].astype(float)/255
                alpha=source[:,3:4]+target[:,3:4]*(1-source[:,3:4])
                rgb=(source[:,:3]*source[:,3:4]+target[:,:3]*target[:,3:4]*(1-source[:,3:4]))/np.maximum(alpha,1e-9)
                dst[mask]=(np.concatenate([rgb,alpha],axis=1)*255).astype(np.uint8)
            else:
                mask&=rgba[:,:,3]>=250;dst[mask]=rgba[mask];zb[mask]=depth[mask]
    return Image.fromarray(out)

def geometry(kind,wood='oak',icon=False,extra=None,items=None,enclosure=None):
 model=json.loads((A/f'models/block/display/{kind}.json').read_text());tex={**model['textures'],'planks':'metallurgia:block/display_v70/'+wood+'_planks','log':'metallurgia:block/display_v70/'+wood+'_log','trim':'metallurgia:block/display_v70/'+('iron' if wood=='spruce' else 'brass')};faces=[]
 def resolve(t):
  while t.startswith('#'):t=tex[t[1:]]
  return t
 for e in model['elements']:
  for f in box_faces(e['from'],e['to'],e['faces']):f['texture']=resolve(f['texture']);faces.append(f)
 if kind=='display_case':
  for role,a,b in case_parts(*(enclosure or (.9,2.75))):
   a=list(a);b=list(b)
   if icon and role in ('iron','brass'):
    for axis in (0,2):
     if b[axis]-a[axis]<.10:
      center=(a[axis]+b[axis])*.5;a[axis]=center-.060;b[axis]=center+.060
   for f in box_faces([v*16 for v in a],[v*16 for v in b],{side:{'uv':[0,0,16,16],'texture':'metallurgia:block/display_v70/'+role} for side in ('north','south','west','east','up','down')}):faces.append(f)
 for part in extra or []:
  for f in box_faces([c*16 for c in part[:3]],[c*16 for c in part[3:]],{side:{'uv':[0,0,16,16],'texture':'metallurgia:block/display_v70/'+('brass' if kind=='katana_rack' else wood+'_planks')} for side in ('north','south','west','east','up','down')}):faces.append(f)
 images={}
 for f in faces:
  name=f['texture']
  if name in images:continue
  namespace,path=name.split(':',1);p=S/f'src/main/resources/assets/{namespace}/textures/{path}.png'
  if not p.exists():p=R/f'src/main/resources/assets/{namespace}/textures/{path}.png'
  if p.exists():im=Image.open(p).convert('RGBA')
  else:raise FileNotFoundError(p)
  images[name]=im.crop((0,0,im.width,im.width))
 width=2048;atlas=Image.new('RGBA',(width,width));positions={};x=y=h=0
 for name,im in images.items():
  if x+im.width>width:x=0;y+=h;h=0
  assert y+im.height<=width;atlas.paste(im,(x,y));positions[name]=(x,y,im.width);x+=im.width;h=max(h,im.height)
 for f in faces:
  x,y,size=positions[f.pop('texture')];f['uv']=[[(x+max(0,min(16,u))/16*size)/width*16,(y+max(0,min(16,v))/16*size)/width*16] for u,v in f['uv']]
 return dict(mesh_faces=faces),atlas
def icons():
 rows=json.loads((W/'furniture-manifest.json').read_text());folder=A/'textures/item/display_icons_v70';folder.mkdir(parents=True,exist_ok=True)
 for row in rows:
  m,t=geometry(row['kind'],row['wood'] or 'oak',icon=True);pic=render(m,t,(32,32),yaw=28,pitch=13);pic.save(folder/(row['id']+'.png'))
 print('Seventeen matching inventory sprites ready',flush=True)
if __name__=='__main__':generate();icons()
