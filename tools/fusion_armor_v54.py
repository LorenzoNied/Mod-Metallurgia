"""Fusion armor V54: coherent plate/trim palettes and seven sculpted hybrid designs.

Uses the project's approved fitted armor components plus original fusion geometry.
No external meshes/textures, registry changes or combat changes.
"""
from pathlib import Path
import argparse,copy,json,math,shutil
import numpy as np
from PIL import Image,ImageDraw
import fusion_armor_v53 as uv

ROOT=uv.ROOT;ASSET=uv.ASSET;KINDS=uv.KINDS
PROFILES={
 'astral_crystal':('Cristal Astral','ethereal_crystal','void_crystal','star','#C7D1D9','#665B86','#B9AED4','#B9AED4','#665B86'),
 'animic_crystal':('Cristal Anímico','blood_crystal','spirit_crystal','seal','#502C3B','#4D8C7C','#83B5A0','#83B5A0','#4D8C7C'),
 'prismatic_crystal':('Cristal Prismático','solar_crystal','glacial_crystal','prism','#92B3CB','#B49151','#E0CF99','#E0CF99','#B49151'),
 'ascendite':('Ascendita','resolvite','esperite','tree','#3C6860','#A9B8C4','#CBDCD6','#CBDCD6','#A9B8C4'),
 'valorite':('Valorita','couragite','furorite','fang','#AA8644','#652B3E','#B87879','#B87879','#652B3E'),
 'cataclysmite':('Cataclismita','vaporite','tempestite','storm','#344E70','#8B709A','#B4A5CC','#B4A5CC','#8B709A'),
 'infernite':('Infernita','eclipsite','ignite','ember','#343139','#A64D39','#D77C50','#D77C50','#A64D39'),
}

class FusionSuit(uv.Suit):
 def __init__(self,mid,index):
  self.mid=mid;self.index=index;self.cs=[];self.p=PROFILES[mid];self.theme=self.p[3];self.parents={}
 def source(self,mid):
  if mid not in self.parents:self.parents[mid]=uv.read(ROOT/ASSET/f'armor_designs/{mid}.json')['cubes']
  return self.parents[mid]
 def inherit(self,mid,slot,part=None,include=None,exclude=()):
  for original in self.source(mid):
   name=original['name']
   if original['slot']!=slot or (part and original['part']!=part):continue
   if include and not any(token in name for token in include):continue
   if any(token in name for token in exclude):continue
   c=copy.deepcopy(original);mat=c['material']
   for key in ('emissive_uv','emissive_uv_faces','wing_side','wing_segment','motion'):c.pop(key,None)
   if mat in ('ivory','lacquer'):mat='metal'
   if mat in ('hair','fur'):mat='cloth'
   if mat=='crystal_glass':mat='metal' # Selective glass is added on the new outer details only.
   if mat=='trim':
    dims=np.array(c['to'])-np.array(c['from'])
    # Broad old gold pieces become plate. Fine edging carries the second material.
    if dims.min()>1.5 and np.prod(np.sort(dims)[-2:])>12:mat='metal'
    else:mat='trim'
   c['source_component']=mid+':'+name;c['name']=f'fusion54_{mid}_{name}_{len(self.cs)}';c['material']=mat;c['tone']=0;c['uv_density']=1;c['uv_floor']=False
   c['finish']='dark' if mat in ('visor','visor_fade') else 'woven' if mat=='cloth' else c.get('finish','etched')
   self.cs.append(c)
 def panel(self,slot,part,name,center,size,mat='metal',r=(0,0,0),finish='etched'):
  center=np.array(center,float);size=np.array(size,float)
  return self.box(slot,part,'v54_'+name,center-size/2,center+size/2,mat,r,center,finish=finish)
 def path(self,slot,part,name,pts,w=1.1,d=1,mat='trim'):
  for i,(a,b) in enumerate(zip(pts,pts[1:])):self.beam(slot,part,'v54_'+name,a,b,w*(1-.16*i),d*(1-.12*i),mat)
 def crest(self,slot,part,name,a,b,w,mat='metal'):
  a,b=np.array(a,float),np.array(b,float);v=b-a;length=float(np.linalg.norm(v));center=(a+b)/2
  r=(math.degrees(math.asin(v[2]/length)),0,math.degrees(math.atan2(-v[0],v[1])))
  c=self.box(slot,part,'v54_'+name,center-[w/2,length/2,w/2],center+[w/2,length/2,w/2],mat,r,center,finish='gem')
  c.update(shape='hair_taper',taper_min=False);return c
 def helmet(self):
  t=self.theme
  src={'star':'void_crystal','seal':'spirit_crystal','prism':'glacial_crystal','tree':'esperite','fang':'furorite','storm':'tempestite','ember':'eclipsite'}[t]
  exclude=('rear_wing','face_to_rear','wing_binding','central_plume','brow_diadem','cut_stone','seal_setting','swept_pinions','backward_spine','temple_crystal_seam')
  if t=='prism':exclude+=('ice_horn','ice_branch')
  if t=='ember':exclude+=('broken_diadem','crown_jewel')
  self.inherit(src,'head','head',exclude=exclude)
  for s in (-1,1):
   if t=='star':
    self.path('head','head','astral_swept_crown',[(s*3.9,-7.5,1),(s*6,-10.5,2),(s*7,-14,2.6),(s*5.8,-15.3,1.6)],1.4,1.5,'metal')
    self.crest('head','head','astral_pinion',(s*4.2,-5,1),(s*7.8,-9,3.3),1.7)
    self.path('head','head','astral_cowl_inlay',[(s*4.4,-7,-4.6),(s*3.7,-3.6,-5),(s*.7,-.4,-5.8)],.65,.55)
   elif t=='seal':
    # The native spirit eye opening remains untouched; two curved horns sit on the brim.
    self.path('head','head','animic_hook',[(s*4.7,-7,1),(s*7,-9,1),(s*7.5,-12.3,.4),(s*6,-13.5,-.5)],1.6,1.6,'metal')
    self.panel('head','head','animic_brow_seal',(0,-7,-5.35),(2.8,1.3,.6),'trim')
    self.panel('head','head','animic_mask_scroll',(s*2.8,-1,-5.65),(1.2,2,.6),'trim',finish='rune')
   elif t=='prism':
    for k in range(3):
     self.crest('head','head','prism_corona',(s*(2.8+k*.5),-7.7,1.6),(s*(4.5+k*.7),-11.5-k*.75,3.1),1.6)
    self.path('head','head','prism_face_rim',[(s*4.4,-7.2,-5.2),(s*4.4,-2.2,-5.7),(s*2,-.5,-5.8)],.6,.6)
   elif t=='tree':
    self.path('head','head','ascendant_antler',[(s*3.8,-7.9,.9),(s*5.7,-10,1.3),(s*6,-14.1,1.9),(s*4.7,-16,2.6)],1.5,1.45,'metal')
    self.path('head','head','antler_silver_tine',[(s*5.8,-12.2,1.6),(s*8.1,-13.1,1.5),(s*8.8,-15,1.6)],.85,.9)
    self.crest('head','head','leaf_temple',(s*4.6,-3.1,1),(s*6.1,-6.5,3),1.5)
   elif t=='fang':
    self.path('head','head','valor_lion_mane',[(s*3.7,-7.7,1),(s*6,-9.2,3),(s*6.8,-11.8,5)],1.85,1.8,'metal')
    self.crest('head','head','valor_temporal_fang',(s*4.5,-3,1),(s*7.2,-5,3.3),1.7)
    self.panel('head','head','valor_mane_inlay',(s*5.3,-3.4,-1.5),(.6,3.3,2),'trim',(0,0,-s*10))
   elif t=='storm':
    self.path('head','head','storm_moon_hook',[(s*4,-7.7,2),(s*6.8,-9.6,2.7),(s*7.2,-13.1,1.2),(s*5.7,-14.6,-.6)],1.25,1.4,'metal')
    self.path('head','head','storm_conductor',[(s*6.4,-10.4,2),(s*8.8,-11.8,2),(s*8.2,-13.1,2)],.65,.85)
   else:
    self.path('head','head','infernal_crescent',[(s*4.2,-7.7,.5),(s*6.8,-10,1.6),(s*7.5,-14,2.3),(s*6.2,-16.2,1.4),(s*4.8,-15.1,-.5)],1.9,1.85,'metal')
    self.crest('head','head','infernal_temple_scale',(s*4.6,-5.7,1),(s*6.5,-3.3,4.3),1.6)
    self.path('head','head','infernal_visor_edge',[(s*3.6,-6.8,-6.4),(s*3.6,-3,-6.6),(s*.8,-.8,-6.3)],.55,.55)
  if t in ('prism','fang'):
   self.panel('head','head','crest_bridge',(0,-8.8,1),(2.5,1.6,5),'metal')
   self.crest('head','head','crown_keel',(0,-8.8,.2),(0,-12,2.6),1.6)
  # A small single-colored inlay, rather than multicolored forehead gems.
  self.panel('head','head','forehead_rune',(0,-7.5,-5.5),(1.4,1.1,.55),'accent',finish='rune')
 def torso(self):
  t=self.theme
  self.panel('chest','body','fitted_cuirass',(0,5.7,0),(8.5,11.4,5.2),'metal')
  for row in range(3):self.panel('chest','body','receding_abdomen',(0,7.4+row*1.35,-3.1+row*.14),(7.8-row*.6,1.6,1.4),'metal')
  for s in (-1,1):self.panel('chest','body','rising_gorget',(s*3,.5,1.3),(2.6,2.2,4.1),'metal',(0,0,s*14))
  if t=='star':
   for s in (-1,1):
    for k in range(3):self.panel('chest','body','astral_breast_pinion',(s*(1.3+k*.95),2.6+k*.8,-4.1+k*.2),(2.6,4.2-k*.35,2),'metal',(0,-s*10,-s*26))
    self.path('chest','body','astral_pectoral_seam',[(s*4,1.1,-4.6),(s*2.7,4.4,-5.1),(s*.8,6.1,-4.8)],.65,.6)
   self.panel('chest','body','astral_sternum',(0,3.8,-4.8),(1.3,5.4,1.4),'trim')
  elif t=='seal':
   for row in range(4):
    self.panel('chest','body','animic_bowed_lamella',(0,1.7+row*1.55,-3.8-(row==1)*.4),(8.7-row*.18,1.85,2.4),'metal')
    self.panel('chest','body','spirit_inlaid_stitch',(0,2.3+row*1.55,-5.08-(row==1)*.4),(7.8-row*.2,.55,.5),'trim',finish='rune')
   self.panel('chest','body','ritual_cross_sash',(1.3,4.9,-5.35),(1.2,9,.7),'trim',(0,0,24),finish='rune')
  elif t=='prism':
   for s in (-1,1):
    self.panel('chest','body','prismatic_convex_plate',(s*2.2,3.4,-3.7),(4.6,5.5,2.8),'metal',(0,-s*17,s*10))
    self.path('chest','body','solar_breast_tracery',[(s*4,1.1,-4.5),(s*2.9,3.7,-5.3),(s*.7,6.5,-4.7)],.75,.65)
    self.crest('chest','body','prismatic_lower_rib',(s*3.6,6.5,-3.7),(s*1.8,1,-4.8),1.2,'metal')
  elif t=='tree':
   for s in (-1,1):
    for k in range(3):self.panel('chest','body','ascending_leaf_pectoral',(s*(1.1+k*1.05),3.2+k*.35,-4.1+k*.25),(2.6,4.3-k*.35,2.1),'metal',(0,-s*10,-s*28))
    self.path('chest','body','silver_arboreal_vein',[(s*3.8,1.5,-4.6),(s*2.6,4.4,-5),(s*.6,6,-4.8)],.7,.6)
   self.panel('chest','body','tree_sternum',(0,4,-4.6),(1.3,5.6,1.4),'trim')
  elif t=='fang':
   self.panel('chest','body','lion_breast_relief',(0,3,-4),(6.9,4.5,3.8),'metal',(7,0,0))
   self.panel('chest','body','lion_muzzle',(0,4.7,-5.3),(4.8,2.3,2.5),'metal')
   for s in (-1,1):
    self.path('chest','body','lion_mane_relief',[(s*3.7,1.1,-4),(s*4.4,3.6,-4.2),(s*3.2,6,-5)],1.2,1.1,'metal')
    self.panel('chest','body','lion_eye_slit',(s*1.9,2.4,-6.05),(1.25,.6,.55),'accent')
    self.crest('chest','body','lion_sculpted_fang',(s*1.8,4.8,-6.1),(s*1.4,6.4,-5.8),.95,'trim')
  elif t=='storm':
   for s in (-1,1):
    self.panel('chest','body','storm_convex_cuirass',(s*2.3,3.5,-3.6),(4.6,5.3,2.7),'metal',(0,-s*17,s*8))
    self.path('chest','body','storm_forked_channel',[(s*3.9,1,-4.8),(s*2.1,3,-5),(s*3.1,3.6,-5),(s*1.4,6,-4.8)],.75,.7)
    self.panel('chest','body','storm_coil_clavicle',(s*3.2,.8,-2.7),(3.6,1.9,3.5),'metal',(0,0,s*20))
  else:
   for row in range(3):
    for col in (-1,0,1):
     self.panel('chest','body','infernal_convex_scale',(col*2.65,1.9+row*1.7,-3.6-(col==0)*.65),(3,2.2,2.2),'metal',(0,-col*12,col*6))
     if col!=0:self.panel('chest','body','ember_etched_rib',(col*2.7,2.7+row*1.7,-4.8),(2.4,.55,.55),'trim',(0,0,-col*12))
   self.panel('chest','body','infernal_keel',(0,3.8,-4.5),(1.25,5.6,1.8),'metal')
  z={'star':-5.8,'seal':-5.95,'prism':-5.5,'tree':-5.7,'fang':-6.8,'storm':-5.4,'ember':-5.7}[t]
  if t!='fang':self.jewel('chest','body','fusion54_single_core',(0,3.8,z),1.6,2.15)
  # Body and belt carry layered metal, leaving colors to their structural roles.
  self.panel('chest','body','cuirass_back',(0,5.6,2.85),(8.5,10.9,1.6),'metal')
  for s in (-1,1):
   self.path('chest','body','back_framed_seam',[(s*3.6,.8,3.8),(s*3.3,5.7,4),(s*.6,9,3.8)],.65,.65)
  if t in ('star','storm','ember'):
   for k in range(3):self.crest('chest','body','dorsal_spur54',(0,1+k*2.4,3.5),(0,-.7+k*2.4,6.3-(k%2)*.7),1.3,'metal')
  else:
   for k in range(3):self.panel('chest','body','back_chased_seal',(0,2.4+k*2.7,3.75),(1.3,1.5,.55),'trim',finish='rune')
  for s,src in [(-1,self.p[1]),(1,self.p[2])]:
   # Current project's fitted, articulated shoulders/bracers: two source styles, one palette.
   part='right_arm' if s<0 else 'left_arm'
   self.inherit(src,'chest',part,exclude=('forelock','hair','wing','mantle','sashimono'))
   self.panel('chest',part,'fusion_bracer_inlay',(s,6.9,-3.05),(1,2.6,.5),'trim',finish='rune')
   if t=='prism':self.crest('chest',part,'prism_shoulder_glass',(s*3.3,-1,1),(s*5.1,-5,2.5),1.35,'crystal_glass')
   elif t=='star':self.crest('chest',part,'astral_shoulder_glass',(s*3.1,-1.5,1.8),(s*5,-4,2.8),1.25,'crystal_glass')
   elif t=='seal':self.panel('chest',part,'animic_outer_seal',(s*3.5,-.4,-3.3),(1.1,2.2,.55),'crystal_glass',finish='rune')
 def lower(self):
  src={'star':'ethereal_crystal','seal':'blood_crystal','prism':'solar_crystal','tree':'esperite','fang':'furorite','storm':'vaporite','ember':'ignite'}[self.theme]
  self.inherit(src,'legs',exclude=('hair','cape','mantle'))
  # A waist carrier is mandatory even if the source had a decorative floating clasp.
  self.panel('legs','body','fusion_girdle',(0,11.3,0),(9.1,1.5,6),'metal')
  self.panel('legs','body','girdle_inlaid_line',(0,11.55,-3.15),(8.2,.55,.55),'trim')
  for s in (-1,1):
   part='right_leg' if s<0 else 'left_leg';t=self.theme
   if t=='star':
    self.panel('legs',part,'astral_outer_tasset',(s*3.1,3.6,.2),(1.1,7.4,5.7),'metal',(0,0,-s*14))
    self.path('legs',part,'astral_tasset_sigil',[(s*1.4,.4,-4.4),(s*.3,2.2,-4.4),(s*1.1,4.7,-4.4)],.55,.5)
   elif t=='seal':
    self.panel('legs',part,'animic_ritual_scroll',(s*.6,4,-4.7),(1.25,6.7,.6),'trim',finish='rune')
   elif t=='prism':
    self.crest('legs',part,'prismatic_hip_blade',(s*3.1,.1,.4),(s*4.1,6.9,.8),1.5,'metal')
    self.path('legs',part,'prismatic_thigh_setting',[(-1.3,.6,-4.7),(0,2.2,-4.7),(1.3,.6,-4.7)],.55,.5)
   elif t=='tree':
    for k in range(2):self.panel('legs',part,'ascending_leaf_fauld',(s*(3.1+k*.5),1.7+k*2.2,.5),(1.2,3.3,5.8),'metal',(0,0,-s*(17+k*8)))
   elif t=='fang':self.crest('legs',part,'valor_knee_fang',(s*2.4,5.7,-2.7),(s*4.1,4.4,-2.5),1.2,'metal')
   elif t=='storm':
    self.panel('legs',part,'storm_tabard',(s*.3,4.2,-4.5),(3.3,8.7,.8),'cloth')
    self.path('legs',part,'storm_tabard_rune',[(-1.1,.4,-5),(1,2.7,-5),(-.5,3.2,-5),(.5,6.7,-5)],.55,.55)
   else:self.crest('legs',part,'infernal_fauld_hook',(s*3.5,.1,1),(s*5.1,6.5,1.5),1.5,'metal')
   self.panel('legs',part,'knee_inlay',(0,6.4,-4.4),(1.2,1.2,.55),'accent',finish='rune')
 def boots(self):
  src={'star':'void_crystal','seal':'spirit_crystal','prism':'glacial_crystal','tree':'resolvite','fang':'couragite','storm':'tempestite','ember':'eclipsite'}[self.theme]
  self.inherit(src,'feet')
  for s in (-1,1):
   part='right_leg' if s<0 else 'left_leg';t=self.theme
   # Tall fluted greaves replace the previous identical low shoe/cuff silhouettes.
   self.panel('feet',part,'fusion_tall_greave',(0,9.1,-2.75),(3.9,4.9,1.2),'metal',(0,0,s*(4+self.index)))
   if t in ('star','prism','tree'):
    for k in (-1,1):self.path('feet',part,'fluted_sabatons',[(k*1.3,7.4,-3.6),(k*.5,10.7,-3.6)],.55,.55)
   elif t=='seal':self.panel('feet',part,'animic_boot_talisman',(0,9.3,-3.7),(1.1,3.2,.55),'trim',finish='rune')
   elif t=='fang':
    for k in (-1,1):self.crest('feet',part,'valor_toe_claw',(k*1.2,10.6,-3),(k*1.2,11.6,-4.6),.85,'metal')
   elif t=='storm':self.path('feet',part,'storm_boot_fork',[(-1.1,7.6,-3.6),(.7,9,-3.6),(-.1,9.4,-3.6),(.8,11.2,-3.6)],.55,.55)
   else:
    for k in (-1,1):self.path('feet',part,'ember_sabatons',[(k*1.3,7.5,-3.6),(k*.8,10,-3.9),(k*1.2,11.3,-4.1)],.55,.55)
   self.panel('feet',part,'boot_seal',(0,9,-3.8),(1,1,.5),'accent',finish='rune')
 def build(self):
  self.helmet();self.torso();self.lower();self.boots()
  # Normalize authored data and retain the source component only as audit metadata.
  for i,c in enumerate(self.cs):
   c['name']='fusion54_'+str(i)+'_'+c['name'];c['tone']=0
   if c['material']=='secondary':c['material']='trim'
  return self.cs

def paint(s,cs,mail=False):
 positions,size=uv.layout(cs);im=Image.new('RGBA',size);height=np.full((size[1],size[0]),224,np.uint8);roles=np.zeros_like(height);tones=np.zeros_like(height)
 main=uv.rgb(s.p[4]);detail=uv.rgb(s.p[5]);cloth=uv.shade(detail,.48) if s.theme in ('star','fang') else uv.shade(main,.32)
 pal={'metal':main,'trim':detail,'secondary':detail,'cloth':cloth,'edge':uv.shade(main,.22),'visor':(5,7,12),'visor_fade':(5,7,12),'accent':uv.rgb(s.p[6]),'crystal_glass':uv.shade(main,1.17)}
 drawn=set();px=im.load()
 for c in cs:
  key=uv.tilekey(c);x,y=positions[key];u,v=x+2,y+2;w,h,d=uv.net_size(c);c['uv']=[u,v];c['uv_faces']=[[u+d,v],[u+d+w,v],[u,v+d],[u+d,v+d],[u+d+w,v+d],[u+2*d+w,v+d]]
  if key in drawn:continue
  drawn.add(key);mat,_,_,finish=key;color=pal[mat];alpha=178 if mat=='crystal_glass' else 255
  code={'metal':1,'trim':2,'secondary':2,'cloth':3,'edge':4,'visor':5,'visor_fade':5,'accent':6,'crystal_glass':7}[mat]
  for fi,(xx,yy,ww,hh) in enumerate([(u+d,v,w,d),(u+d+w,v,w,d),(u,v+d,d,h),(u+d,v+d,w,h),(u+d+w,v+d,d,h),(u+2*d+w,v+d,w,h)]):
   ImageDraw.Draw(im).rectangle((xx-1,yy-1,xx+ww,yy+hh),fill=uv.shade(color,.74)+(alpha,))
   for iy in range(hh):
    for ix in range(ww):
     f=.97 if fi in (1,3) else .83
     if iy>hh*.55:f*=.87
     if iy==hh-1:f*=.71
     if iy==0:f=1.12
     if ix==0 and ww>3:f*=1.08
     if ix==ww-1 and ww>3:f*=.75
     if 0<ix<ww-2 and ix==max(1,ww//3) and iy<hh-2:f*=1.08
     if mat=='cloth':f=.72 if ix%4==0 else .88
     if mat in ('visor','visor_fade'):f=.6 if iy else .83
     if mat in ('accent','crystal_glass'):f=1.07 if ix<ww/2 else .8
     groove=False;out=uv.shade(color,f)
     if mat=='metal' and ww>=4 and hh>=4 and 0<ix<ww-1 and 0<iy<hh-1:
      # Sparse chased detail, subordinate to the plate, with one material throughout.
      motif=s.theme
      groove=(motif=='star' and (ix*2+iy)%11==0) or (motif=='seal' and ix==ww//2 and iy%3!=0) or (motif=='prism' and ix-iy==ww//3) or (motif=='tree' and (ix==ww//2 or abs(ix-ww//2)==iy%4 and iy%4==2)) or (motif=='fang' and ix in (1,ww-2) and iy%3==1) or (motif=='storm' and ix==1+(iy//2)%3 and iy%3) or (motif=='ember' and (ix+iy//2)%9==0)
      if groove:out=uv.shade(detail,.83)
     if finish=='rune' and mat=='trim' and ww>=2 and hh>=2 and (ix+2*iy)%4==0:out=uv.shade(main,.57)
     if mail and mat=='metal':out=uv.shade(color,1.13 if (ix+iy//2)%3==0 else .53)
     a=int(255*(1-iy/max(1,hh-1))**.65) if mat=='visor_fade' else alpha
     px[xx+ix,yy+iy]=out+(a,);roles[yy+iy,xx+ix]=code;height[yy+iy,xx+ix]=190 if groove else max(185,min(251,round(224*f)))
 spec=np.zeros((*roles.shape,4),np.uint8);spec[:,:,0]=np.select([roles==1,roles==2,roles==3,roles==6,roles==7],[212,230,22,230,245],default=18);spec[:,:,1]=np.where(np.isin(roles,[1,2]),230,12);spec[:,:,3]=np.where(roles==6,160,0)
 if s.mid.endswith('_crystal'):spec[:,:,1]=np.where(roles==1,46,spec[:,:,1]);spec[:,:,0]=np.where(roles==1,240,spec[:,:,0])
 dy,dx=np.gradient(height.astype(float)/255);normal=np.stack([np.clip(128-dx*18,0,255),np.clip(128+dy*18,0,255),np.full_like(roles,255),height],2).astype(np.uint8)
 return im,Image.fromarray(spec),Image.fromarray(normal),roles,tones

def generate(output, *, material_profiles=None, suit_type=None, painter=None, revision=54):
 out=Path(output);base=out/ASSET;profiles=uv.read(ROOT/ASSET/'armor_fit_profiles.json');coverage=uv.read(ROOT/ASSET/'armor_skin_coverage.json');report=[]
 for index,mid in enumerate(material_profiles or PROFILES):
  s=(suit_type or FusionSuit)(mid,index);cs=s.build();im,sp,no,roles,_=(painter or paint)(s,cs);mail,*_=(painter or paint)(s,copy.deepcopy(cs),True)
  glow=[c for c in cs if c['material']=='accent'];positions,gsize=uv.layout(glow,64);frames=[Image.new('RGBA',gsize) for _ in range(16)];done=set()
  for c in glow:
   key=uv.tilekey(c);x,y=positions[key];u,v=x+2,y+2;w,h,d=uv.net_size(c);c['emissive_uv']=[u,v];c['emissive_uv_faces']=[[u+d,v],[u+d+w,v],[u,v+d],[u+d,v+d],[u+d+w,v+d],[u+2*d+w,v+d]]
   if key in done:continue
   done.add(key);a,b=c['uv'];tile=im.crop((a,b,a+2*(w+d),b+h+d))
   for i in range(16):
    arr=np.array(tile);mask=arr[:,:,3]>0;wave=.68+.18*np.sin(i*math.tau/16+np.indices(mask.shape)[0]*.3);arr[:,:,:3]=np.clip(arr[:,:,:3]*wave[:,:,None],0,255).astype(np.uint8);arr[:,:,3]=np.where(mask,125+30*np.sin(i*math.tau/16+np.indices(mask.shape)[0]*.25),0).astype(np.uint8);frames[i].paste(Image.fromarray(arr),(u,v))
  cloth=uv.shade(uv.rgb(s.p[5]),.48) if s.theme in ('star','fang') else uv.shade(uv.rgb(s.p[4]),.32)
  d={'format_version':5,'id':mid,'name':s.p[0],'style':s.theme,'legendary':True,'fusion_of':list(s.p[1:3]),'palette':{'metal':s.p[4],'trim':s.p[5],'secondary':s.p[5],'accent':s.p[6],'cloth':'#'+''.join(f'{c:02X}' for c in cloth),'ivory':s.p[4],'edge':'#15141D'},'texture_size':list(im.size),'emissive_texture_size':list(gsize),'emissive_materials':['accent'],'uv_scale':1,'uv_absolute':True,'animation':{'frames':16,'ticks_per_frame':4},'cubes':cs,'variants':{'mail':cs},'visual_revision':'fusion-sculpted-v54','authorship':{'geometry':'Original fusion-specific construction with fitted components from Metallurgia source armors','texture':'Original restrained two-material pixel painting, 1 texel/unit','references':'docs/ARMADURAS_FUSAO_V54.md'},'color_hierarchy':{'plate':s.p[4],'inlaid_detail':s.p[5],'mirrored_color_roles':True},'wearable_fit':{'helmet_decorations':'attached, stationary'}}
  uv.write(base/f'armor_designs/{mid}.json',d)
  for layer in ('humanoid','humanoid_baby','humanoid_leggings'):
   folder=base/f'textures/entity/equipment/{layer}/armor_v4/{mid}';folder.mkdir(parents=True,exist_ok=True)
   for mat,img in [('plate',im),('mail',mail)]:img.save(folder/f'{mat}.png');sp.save(folder/f'{mat}_s.png');no.save(folder/f'{mat}_n.png')
  for mat in ('plate','mail'):uv.write(base/f'equipment/armor_v4/{mid}/{mat}.json',{'layers':{l:[{'texture':f'metallurgia:armor_v4/{mid}/{mat}'}] for l in ('humanoid','humanoid_baby','humanoid_leggings')}})
  folder=base/f'textures/entity/armor_fx_v4/{mid}';folder.mkdir(parents=True,exist_ok=True)
  for i,frame in enumerate(frames):
   frame.save(folder/f'{i}.png');a=np.zeros((gsize[1],gsize[0],4),np.uint8);a[:,:,1]=12;a[:,:,3]=np.array(frame)[:,:,3];Image.fromarray(a).save(folder/f'{i}_s.png');Image.new('RGBA',gsize,(128,128,255,235)).save(folder/f'{i}_n.png')
  for kind in KINDS:uv.write(base/f'models/item/voxel_v4/{mid}/{kind}.json',{'parent':'minecraft:item/generated','textures':{'layer0':f'metallurgia:item/armor_v4/{mid}/{kind}'}})
  cover=uv.skin_coverage(cs);coverage['entries'][mid]={'plate':cover,'mail':cover};fit=uv.fit_profile(cs);profiles['materials'][mid]={'plate':fit,'mail':fit}
  report.append({'id':mid,'name':s.p[0],'cubes':len(cs),'color_roles':d['color_hierarchy'],'source_materials':s.p[1:3],'atlas':im.size,'emissive_atlas':gsize})
  print(mid,len(cs),im.size,gsize,flush=True)
 for name,data in [('armor_fit_profiles.json',profiles),('armor_skin_coverage.json',coverage)]:
  p=base/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':')),encoding='utf8')
 for kind in KINDS:
  rel=Path(f'src/generated/resources/assets/metallurgia/items/forged_{kind}.json');uv.write(out/rel,uv.read(ROOT/rel))
 uv.write(out/f'fusion_armor_v{revision}_report.json',{'revision':f'V{revision}','sets':report,'pieces':28,'game_launched':False})
 return report

def install(stage):
 stage=Path(stage);owned=[]
 for mid in PROFILES:
  for kind in KINDS:assert (stage/ASSET/f'textures/item/armor_v4/{mid}/{kind}.png').exists(),'Render native icons before applying'
 for base in ('src/main/resources','src/generated/resources'):
  for p in (stage/base).rglob('*'):
   if p.is_file():
    rel=p.relative_to(stage);dest=ROOT/rel;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest);owned.append(rel.as_posix())
 uv.write(ROOT/'work/armor_v54/installed.json',owned);print('Installed',len(owned),'V54 fusion resources')
def main():
 p=argparse.ArgumentParser();p.add_argument('--output',type=Path,default=ROOT/'work/armor_v54/stage');p.add_argument('--apply',action='store_true');args=p.parse_args();generate(args.output)
 if args.apply:install(args.output)
if __name__=='__main__':main()
