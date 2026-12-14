"""V55: original fusion shells, joined Animic menpo and restrained new enamel colors."""
from pathlib import Path
import argparse,copy,json,math,shutil
import numpy as np
from PIL import Image
import fusion_armor_v54 as base
from fusion_armor_v53 import ROOT,ASSET,KINDS,read,write,net_size,tilekey

PROFILES=copy.deepcopy(base.PROFILES)
FINISHES={
 'astral_crystal':{'name':'ouro pálido e esmalte noturno','color':'#B69F6A','enamel':'#566A8F'},
 'animic_crystal':{'name':'marfim envelhecido e bronze ritual','color':'#C3B28C','enamel':'#987350'},
 'prismatic_crystal':{'name':'esmalte ameixa e madrepérola','color':'#705978','enamel':'#D8D4C5'},
 'ascendite':{'name':'cobre de folhas e âmbar','color':'#AD8051','enamel':'#C1A563'},
 'valorite':{'name':'esmalte petróleo e aço envelhecido','color':'#447A80','enamel':'#ADB5B0'},
 'cataclysmite':{'name':'bronze cinzento e porcelana','color':'#AB916A','enamel':'#CBC8D1'},
 'infernite':{'name':'aço de cinzas e marfim queimado','color':'#89999A','enamel':'#BBAF97'},
}

class FusionSuit55(base.FusionSuit):
 def __init__(self,mid,index):super().__init__(mid,index);self.p=PROFILES[mid]
 def inherit(self,*args,**kwargs):
  # V54's original sculpted breast is retained, but its call sites cannot import parent meshes.
  return None
 def enamel(self,slot,part,name,center,size,r=(0,0,0),kind='color',mat='trim'):
  c=self.panel(slot,part,name,center,size,mat,r,finish='finish55_'+kind)
  c['paint_color']=FINISHES[self.mid][kind];return c
 def closed_shell(self):
  # Broad continuous shell and beveled cap; no pyramid of boxes.
  self.panel('head','head','continuous_roof',(0,-8.15,.2),(9.3,1.2,9.5))
  self.panel('head','head','occipital_shell',(0,-3.8,4.4),(9.1,8.4,1.1))
  self.panel('head','head','flat_calotte',(0,-8.75,.25),(7.5,1,8.3))
  for s in (-1,1):
   self.panel('head','head','temple_shell',(s*4.25,-3.8,.1),(1.05,8.4,9))
   self.panel('head','head','calotte_bevel',(s*3.85,-8.3,.25),(1.65,1.35,8.8),'metal',(0,0,s*20))
   self.panel('head','head','rear_chamfer',(s*4.25,-3.8,3.5),(1.4,8.1,2),'metal',(0,-s*18,0))
 def visor(self,style):
  rows=6 if style=='leaf' else 8
  self.panel('head','head','inset_dark_cup',(0,-8+rows/2,-4.62),(8.3,rows+.2,.55),'visor')
  def opening(x,y):
   if style=='star':return y in (3,4) and 1<=x<=6 or y==5 and 2<=x<=5 or y==6 and x in (3,4)
   if style=='prism':return y==4 and 0<=x<=7
   if style=='leaf':return y in (3,4) or y==5 and 1<=x<=6
   if style=='fang':return y==3 or y==4 and 1<=x<=6 or y in (5,6) and x in (3,4)
   if style=='storm':return y in (3+(x//3)%2,4+(x//3)%2) and x in range(1,7)
   return y in (3,4) and 1<=x<=6 or y in (5,6) and x in (2,5)
  cells={(x,y) for y in range(rows) for x in range(8) if not opening(x,y)}
  while cells:
   x,y=min(cells,key=lambda q:(q[1],q[0]));w=1
   while (x+w,y) in cells:w+=1
   h=1
   while all((xx,y+h) in cells for xx in range(x,x+w)):h+=1
   for xx in range(x,x+w):
    for yy in range(y,y+h):cells.remove((xx,yy))
   self.panel('head','head','authored_'+style+'_face',(-4+x+w/2,-8+y+h/2,-5.28),(w,h,.9))
  for s in (-1,1):self.panel('head','head','visor_sealed_edge',(s*4.25,-8+rows/2,-4.96),(.8,rows,1.7))
  self.panel('head','head','visor_forehead_bridge',(0,-7.4,-4.9),(9.1,1.2,2))
  if style!='leaf':self.panel('head','head','joined_bevor',(0,-.05,-5.05),(8.4,1.1,1.75),'metal',(10,0,0))
 def animic_menpo(self):
  # The circled mouth is one continuous fitted jaw, connected to both temples.
  self.panel('head','head','animic_forehead_bridge',(0,-6.9,-4.65),(9.2,2,1.5))
  self.panel('head','head','animic_joined_jaw',(0,-1.2,-4.72),(7.7,3.35,1.25))
  for s in (-1,1):
   self.panel('head','head','animic_joined_cheek',(s*3.55,-1.6,-4.65),(1.7,3.6,2.3),'metal',(0,s*11,s*7))
   self.path('head','head','animic_cheek_binding',[(s*3.7,-2.9,-5.36),(s*3.3,-.2,-5.5),(s*1.8,.45,-5.3)],.55,.5)
  self.panel('head','head','animic_nose',(0,-2.6,-5.26),(1.65,1.8,1.65),'metal',(10,0,0))
  self.panel('head','head','animic_recessed_mouth',(0,-.9,-5.4),(4.6,.8,.25),'visor')
  self.panel('head','head','animic_upper_lip',(0,-1.42,-5.52),(5,.6,.65))
  self.panel('head','head','animic_lower_lip',(0,-.24,-5.51),(5.5,.65,.7))
  self.panel('head','head','animic_chin',(0,.32,-4.98),(6.3,1,1.6),'metal',(10,0,0))
  for s in (-1,1):
   c=self.crest('head','head','animic_attached_canine',(s*2.35,-.78,-5.55),(s*2.65,.65,-5.3),.7,'trim');c['paint_color']=FINISHES[self.mid]['color'];c['finish']='finish55_color'
   self.enamel('head','head','animic_cheek_inscription',(s*3.9,-1.25,-5.1),(.55,1.8,.55),kind='color')
 def helmet(self):
  self.closed_shell();t=self.theme
  if t=='seal':self.animic_menpo()
  else:self.visor(t)
  for s in (-1,1):
   if t=='star':
    self.path('head','head','astral_diadem_arch',[(s*4.3,-6.8,2.5),(s*6.5,-9.1,3.1),(s*4.6,-12.4,3.3),(s*.55,-13.4,3.5)],1.15,1.3,'metal')
    self.crest('head','head','astral_swept_temple',(s*4.3,-5.6,1.4),(s*7.5,-8.3,4),1.7)
    self.enamel('head','head','astral_temple_etching',(s*4.9,-4.3,-1.1),(.5,3.7,1.1))
   elif t=='seal':
    self.path('head','head','animic_ritual_horn',[(s*3.8,-7.7,1.5),(s*6,-9,1.7),(s*6.8,-11.8,.7),(s*5.5,-13,-.5)],1.9,1.8,'metal')
    self.panel('head','head','animic_curved_crown',(s*3.3,-8.65,-.5),(3.8,1,7.5),'metal',(0,0,-s*11))
    self.enamel('head','head','animic_crown_clasp',(s*4.75,-8.35,.6),(.7,1.2,1.5),kind='enamel')
   elif t=='prism':
    for k in range(2):self.crest('head','head','prismatic_buttress',(s*(2.1+1.3*k),-8.4,.7),(s*(2.7+1.5*k),-13.2+k*.8,2.8),1.45)
    self.path('head','head','prismatic_cheek_facet',[(s*4.1,-6.2,-5.5),(s*3.2,-2.7,-6),(s*.6,-.4,-5.8)],1,1,'metal')
    self.enamel('head','head','prismatic_enamel_seal',(s*4.5,-3.6,-3),(.6,2,1.6))
   elif t=='tree':
    self.crest('head','head','verdant_crown_leaf',(s*2.8,-8.2,.2),(s*5.2,-12.5,2.5),2)
    self.crest('head','head','verdant_outer_leaf',(s*3.8,-7.1,1.8),(s*7.4,-10.3,3.9),1.8)
    self.path('head','head','verdant_copper_vein',[(s*4.3,-5.7,-3),(s*4.6,-3.1,-1),(s*4.3,-.2,.9)],.65,.6)
    self.enamel('head','head','verdant_leaf_socket',(s*4.8,-6.6,1),(.65,1.2,2.2))
   elif t=='fang':
    self.path('head','head','valor_short_tusk',[(s*4.2,-7,0),(s*6.8,-8.7,-.9),(s*7.3,-10.3,-2.4)],2.1,2,'metal')
    self.panel('head','head','valor_splayed_jaw',(s*4.1,-1.9,-2.9),(1.8,3.9,5.3),'metal',(0,s*14,s*14))
    self.enamel('head','head','valor_enamel_hinge',(s*5.05,-3.5,-2),(.55,1.6,1.6))
   elif t=='storm':
    self.panel('head','head','storm_swept_visor',(s*3.15,-2.35,-5.4),(2.5,3.1,1.4),'metal',(0,-s*18,s*12))
    self.crest('head','head','storm_dorsal_cheek',(s*4.1,-4.9,2),(s*5.3,-7.5,5.8),1.9)
    self.enamel('head','head','storm_conductor_plaque',(s*4.85,-3.3,.8),(.55,2.6,1.8))
   else:
    self.path('head','head','infernal_blade_crown',[(s*3.8,-7.9,.7),(s*5.1,-10.3,2.8),(s*4.4,-13.1,5.8)],1.7,1.6,'metal')
    self.panel('head','head','infernal_beveled_jowl',(s*3.7,-1.7,-4.5),(1.8,3.3,2.2),'metal',(0,s*16,s*14))
    self.enamel('head','head','infernal_ash_vent',(s*4.9,-4.6,-.5),(.6,2.5,2.1))
  if t=='star':
   self.panel('head','head','astral_star_stem',(0,-9.4,-.2),(1.2,2.3,1.2))
   for k in range(4):
    a=k*math.pi/2;self.path('head','head','astral_four_point',[(0,-10.3,-.8),(math.sin(a)*2.15,-10.3+math.cos(a)*2.15,-.8)],.75,.8)
  elif t=='prism':self.crest('head','head','prismatic_cathedral_keystone',(0,-8.6,-.8),(0,-14.5,.9),1.8)
  elif t=='fang':
   for k in range(3):self.panel('head','head','valor_mane_crest',(0,-9.6,k*2-1.5),(1.5,2.8,2.5),'metal',(-12,0,0))
  elif t=='storm':
   # Low paired fins sit on the calotte; no tall stalk or disconnected fork.
   # Names intentionally exclude the enlarged-horn selection in augment().
   for side in (-1,1):
    self.panel('head','head','tempest_low_fin_socket',(side*2.8,-8.65,.8),(2.6,.8,4.4),'trim',(0,0,side*11))
    self.crest('head','head','tempest_low_swept_fin',(side*2.9,-8.2,1),(side*5.8,-10.8,3.5),1.55)
   self.panel('head','head','tempest_low_roof_keel',(0,-9.05,1.8),(1.2,.8,5),'metal')
  self.panel('head','head','forehead_glow',(0,-7.15,-5.72),(1.4,1,.45),'accent',finish='rune')
 def arms(self):
  t=self.theme
  for s in (-1,1):
   p='right_arm' if s<0 else 'left_arm';cx=s
   self.panel('chest',p,'fitted_upper_sleeve',(cx,2.2,0),(4.5,8.1,4.55),'cloth')
   self.panel('chest',p,'closed_vambrace',(cx,5.9,0),(4.8,4.7,4.95),'metal',(0,0,s*3))
   self.panel('chest',p,'fitted_gauntlet',(cx,8.7,-.1),(4.7,3.1,4.8))
   self.panel('chest',p,'knuckle_guard',(cx,9.3,-2.65),(4.8,1.25,1))
   self.panel('chest',p,'wrist_edge',(cx,7.4,0),(4.95,.7,5.05),'trim')
   pc=cx+s*.9
   self.panel('chest',p,'pauldron_structural_socket',(pc,-.8,.1),(5.7,2.8,5.8),'metal',(0,0,-s*9))
   if t=='star':
    for k in range(3):
     self.panel('chest',p,'astral_petal_shield',(pc+s*(k*.9),-1.8-k*.6,k*.4),(2.8,3.6,2.5),'metal',(0,s*23,-s*(26+k*17)))
    self.enamel('chest',p,'astral_pauldron_tracery',(pc+s*1.6,-1.7,-2.1),(1.6,.6,.6))
   elif t=='seal':
    self.panel('chest',p,'animic_ritual_shoulder',(pc+s*.5,-1.2,-.1),(5.6,3.1,6.4),'metal',(0,s*9,-s*17))
    self.path('chest',p,'animic_serpent_arch',[(pc+s*1.8,-1,1.4),(pc+s*3.1,-3.2,1.7),(pc+s*2.5,-4.5,.5),(pc+s*1.2,-3.8,-.8)],1.15,1.3,'metal')
    self.enamel('chest',p,'animic_shoulder_seal',(pc,-1,-3.6),(1.2,2,.6))
   elif t=='prism':
    for k in range(3):self.crest('chest',p,'prismatic_shoulder_buttress',(pc+s*k*.6,-.6,k*.9-1),(pc+s*(2.4+k*.7),-3.9-k*.5,k*.9+.3),1.9)
    self.enamel('chest',p,'prismatic_enamel_medallion',(pc,-.3,-3.2),(1.4,1.8,.55))
   elif t=='tree':
    self.path('chest',p,'verdant_root_arch',[(pc+s*1.8,-.8,-1),(pc+s*3.1,-2.5,.5),(pc+s*2.2,-4.4,1.5),(pc,-3.1,2.2)],1.4,1.8,'metal')
    for k in range(2):self.crest('chest',p,'verdant_petal',(pc+s*k,-1.1,1),(pc+s*(2.4+k),-3.8-k*.5,2.4),2)
    self.enamel('chest',p,'verdant_leaf_stud',(pc,-.5,-3),(1.7,1.2,.55))
   elif t=='fang':
    self.panel('chest',p,'valor_bulwark_shoulder',(pc+s*.8,-1.6,.2),(6.8,3.6,6.8),'metal',(0,s*12,-s*18))
    for k in (-1,1):self.panel('chest',p,'valor_shield_chevron',(pc+s*1.2+k*1.2,-.8,-3.25),(1.5,3,1),'metal',(0,0,k*35))
    self.enamel('chest',p,'valor_enamel_crest',(pc+s*1.2,-.7,-3.85),(1.1,1.6,.55))
   elif t=='storm':
    for k in range(2):
     self.path('chest',p,'storm_armature',[(pc+s*k*.8,.2,-2.6),(pc+s*(2+k),-1.8,-2.6),(pc+s*(1.7+k),-3.9,-1),(pc+s*.7,-2.2,1.2)],1,1.5,'metal')
    self.enamel('chest',p,'storm_armature_cap',(pc+s*1.3,-2.4,-2.7),(1.1,.8,.65))
   else:
    self.panel('chest',p,'infernal_vented_pauldron',(pc+s*.7,-1.3,.5),(6.4,3.2,6.5),'metal',(0,s*9,-s*13))
    for k in range(2):self.crest('chest',p,'infernal_furnace_fin',(pc+s*(.8+k),-1,1.6),(pc+s*(2.6+k),-4.5,3.8),1.8)
    for k in (-1,1):self.panel('chest',p,'infernal_vent_rim',(pc+s*.7+k,-.7,-3.15),(.55,1.6,.6),'trim')
    self.enamel('chest',p,'infernal_ash_pin',(pc,-1.5,-3.2),(1,.8,.55))
   self.panel('chest',p,'bracer_etched_band',(cx,5.7,-2.83),(1.3,2.3,.55),'trim',finish='rune')
   self.enamel('chest',p,'bracer_finish_plate',(cx+s*1.2,6.1,-2.86),(.65,1.7,.55),kind='enamel')
   self.panel('chest',p,'bracer_glow',(cx,7,-3.03),(1,.6,.45),'accent',finish='rune')
   if self.mid.endswith('_crystal'):self.crest('chest',p,'selected_glass_inset',(pc+s*1.4,-1.4,1.8),(pc+s*2.2,-3,2.6),1.05,'crystal_glass')
 def torso(self):
  from fusion_armor_epic_v55 import breast
  breast(self)
  self.arms();t=self.theme
  # Surface enamel supplies a third restrained color; the dominant plate palette stays intact.
  for s in (-1,1):
   self.enamel('chest','body','collar_inlaid_signet',(s*3.2,1.5,-4.85),(.9,1.4,.5))
   if t=='star':
    self.path('chest','body','stellar_back_tracery',[(s*2.5,1,3.9),(s*3.4,3.9,3.9),(s*.6,7.4,3.9)],.7,.6)
    self.enamel('chest','body','stellar_back_star',(s*1.7,4.1,4.05),(.8,.8,.5))
   elif t=='seal':
    self.panel('chest','body','animic_back_talisman',(s*2,4.2,3.85),(1.4,5.1,.75),'metal',(0,0,s*10))
    self.enamel('chest','body','animic_back_seal',(s*2,4.2,4.35),(.75,2.9,.45))
   elif t=='prism':
    self.panel('chest','body','prismatic_dorsal_facet',(s*1.5,4.9,3.8),(2.6,6.9,1.1),'metal',(0,0,s*19))
    self.enamel('chest','body','prismatic_dorsal_seal',(s*1.4,4.1,4.5),(1.1,1.5,.5))
   elif t=='tree':
    self.path('chest','body','verdant_back_branches',[(0,8.5,4),(s*1.3,4.8,4),(s*3.7,2.2,4)],.75,.65)
    self.enamel('chest','body','verdant_copper_bud',(s*2.5,3.1,4.35),(1,1.6,.5))
   elif t=='fang':
    self.panel('chest','body','valor_back_relief',(s*1.65,4.6,3.8),(2.8,7.1,1.1),'metal',(0,0,s*10))
    self.enamel('chest','body','valor_back_heraldry',(s*1.6,3.4,4.5),(.7,2.3,.5))
   elif t=='storm':
    self.path('chest','body','storm_back_coil',[(s*2.7,1,4),(s*3.6,4.4,4.4),(s*1.2,6.1,4.4),(s*2.1,8.3,4)],.8,.8,'metal')
    self.enamel('chest','body','storm_back_coil_cap',(s*2.7,1.5,4.5),(.75,1.25,.5))
   else:
    self.path('chest','body','infernal_back_lattice',[(s*2.8,1.2,3.9),(s*2.5,4.4,4.1),(s*.7,8,4.1)],.7,.65)
    self.enamel('chest','body','infernal_ash_back',(s*2.5,4.3,4.45),(.7,1.8,.5))
 def lower(self):
  self.panel('legs','body','joined_waist_carrier',(0,11.3,0),(9.3,1.6,6.1))
  self.panel('legs','body','waist_inlaid_binding',(0,11.4,-3.25),(8.4,.65,.6),'trim')
  self.jewel('legs','body','waist_clasp',(0,11.3,-3.7),1.4,1.4,'metal')
  for s in (-1,1):
   p='right_leg' if s<0 else 'left_leg';t=self.theme
   self.panel('legs',p,'fitted_trousers',(0,4.2,0),(4.3,8.7,4.4),'cloth')
   self.panel('legs',p,'thigh_back_cuisse',(0,3.2,2.3),(4,6.4,.8))
   if t=='star':
    for k in range(3):self.panel('legs',p,'astral_tasset_lobe',(s*.25,1.3+k*1.65,-3.2-k*.07),(3.8-k*.25,2.1,1.1),'metal',(0,0,-s*(5+k*7)))
    self.panel('legs',p,'astral_side_petal',(s*2.75,3,.4),(1.2,6.8,5.4),'metal',(0,0,-s*17))
   elif t=='seal':
    for k in range(5):
     self.panel('legs',p,'animic_ritual_lame',(s*.2,.7+k*1.35,-3.35-k*.06),(4-k*.12,1.7,1),'metal',(0,0,-s*7))
     self.panel('legs',p,'animic_silk_binding',(s*.2,1.35+k*1.35,-3.95-k*.06),(3.7-k*.1,.55,.45),'trim')
    self.panel('legs',p,'animic_outer_tasset',(s*2.9,3.5,.6),(1.25,8.2,6),'metal',(0,0,-s*12))
   elif t=='prism':
    for k in range(2):self.panel('legs',p,'prismatic_kite_cuisse',(s*.2,1.5+k*2.3,-3.35),(3.8,3.2,1.3),'metal',(0,0,s*(12+k*9)))
    self.crest('legs',p,'prismatic_outer_facet',(s*2.7,.3,.7),(s*3.9,7.6,.7),1.65)
   elif t=='tree':
    for k in range(3):self.panel('legs',p,'verdant_leaf_cuisse',(s*.35,1.4+k*1.8,-3.25),(3.6,2.8,1.2),'metal',(0,0,-s*(14+k*5)))
    self.crest('legs',p,'verdant_side_leaf',(s*2.8,.5,.8),(s*4,6.8,1.6),1.8)
   elif t=='fang':
    self.panel('legs',p,'valor_large_front_tasset',(s*.3,2.7,-3.25),(4.1,5.8,1.5),'metal',(0,0,-s*8))
    self.panel('legs',p,'valor_heavy_side_fauld',(s*2.9,2.6,.5),(1.8,5.8,6.2),'metal',(0,0,-s*14))
    self.panel('legs',p,'valor_fauld_lower_edge',(s*3.3,4.9,.5),(.7,.65,6.25),'trim',(0,0,-s*14))
   elif t=='storm':
    self.panel('legs',p,'storm_split_tabard',(s*.1,3.8,-3.5),(3.6,8,.85),'cloth')
    for k in range(3):self.panel('legs',p,'storm_outer_shingle',(s*(2.65+k*.2),1.1+k*1.9,.6),(1.2,2.5,5.4),'metal',(0,0,-s*(13+k*7)))
    self.path('legs',p,'storm_tabard_charge',[(-1.1,.8,-4.1),(.8,2.7,-4.1),(-.5,3.3,-4.1),(.7,6.6,-4.1)],.6,.5)
   else:
    for k in range(3):self.panel('legs',p,'infernal_fauld_segment',(s*.2,1.4+k*1.8,-3.4),(4-k*.3,2.3,1.4),'metal',(0,0,-s*12))
    self.panel('legs',p,'infernal_side_grille',(s*2.85,3,.7),(1.3,6.9,5.8),'metal',(0,0,-s*16))
    for k in range(2):self.panel('legs',p,'infernal_side_vent',(s*3.5,1.6+k*2,.3),(.55,.65,4.3),'trim',(0,0,-s*16))
   self.panel('legs',p,'articulated_knee',(0,6.8,-2.8),(4.25,2.6,1.3),'metal',(0,0,s*(5+self.index*2)))
   self.panel('legs',p,'knee_sigil',(0,6.6,-3.58),(1.25,.75,.45),'accent',finish='rune')
   self.enamel('legs',p,'thigh_finish_signet',(s*.5,2.6,-4.02),(1.1,1.55,.5),kind='enamel')
 def boots(self):
  for s in (-1,1):
   p='right_leg' if s<0 else 'left_leg';t=self.theme
   self.panel('feet',p,'fitted_boot_shell',(0,9.5,0),(4.6,5.3,5.05))
   toe={'star':3.55,'seal':3.7,'prism':3.5,'tree':3.35,'fang':4.1,'storm':3.65,'ember':3.9}[t]
   self.panel('feet',p,'sabatons',(0,11.1,-.7),(4.7,2.1,toe+2.5),'metal',(0,0,s*2))
   self.panel('feet',p,'sabatons_sole',(0,12,-.6),(4.8,.5,toe+2.75),'edge')
   self.panel('feet',p,'greave_front',(0,9,-2.7),(3.9,4.7,1.3),'metal',(0,0,s*(5+self.index)))
   self.panel('feet',p,'greave_inlaid_edge',(0,7.1,-2.99),(3.5,.55,.65),'trim')
   self.enamel('feet',p,'greave_finish_signet',(0,9.2,-3.45),(1.25,1.7,.45))
   self.panel('feet',p,'ankle_glow',(s*1.3,10.4,-3.25),(.6,.7,.45),'accent')
   if t=='star':self.crest('feet',p,'astral_ankle_pinion',(s*2.1,9.9,.3),(s*3.9,8.3,1.8),1.05)
   elif t=='seal':self.panel('feet',p,'animic_boot_scroll',(s*1.35,9.3,-2.9),(.7,3.1,.6),'trim',finish='rune')
   elif t=='prism':self.crest('feet',p,'prismatic_heel_facet',(s*2,9.9,1),(s*3.1,8.1,2),1.25)
   elif t=='tree':self.path('feet',p,'verdant_boot_vein',[(s*2.4,10.7,.6),(s*2.6,8.4,1.7),(s*3.2,7.9,2.1)],.65,.8)
   elif t=='fang':
    for k in (-1,1):self.crest('feet',p,'valor_toe_tusk',(k*1.25,10.8,-3.1),(k*1.5,11.8,-4.2),.85)
   elif t=='storm':self.path('feet',p,'storm_boot_conductor',[(s*2.3,11,-.6),(s*2.6,9.1,.9),(s*2.4,8.1,1.9)],.7,.8)
   else:self.crest('feet',p,'infernal_heel_spur',(s*2.1,10.2,1.2),(s*3.2,8.6,3),1.05)
 def build(self):
  self.helmet();self.torso();self.lower();self.boots()
  from fusion_armor_epic_v55 import augment
  augment(self)
  for i,c in enumerate(self.cs):
   c['name']='fusion55_'+str(i)+'_'+c['name'].replace('fusion54_','').replace('v54_','')
   c['tone']=0
  assert not any('source_component' in c for c in self.cs)
  return self.cs

def paint(s,cs,mail=False):
 im,sp,no,roles,tones=base.paint(s,cs,mail);done=set()
 # Painted bevels, distinct chased emblems and selective polish at the native pixel density.
 pixels=im.load();spec=np.array(sp);heights=np.array(no)[:,:,3].copy();seen=set()
 motifs={
  'star':['00100','10101','01110','10101','00100'],
  'seal':['11110','00100','11111','00100','01110'],
  'prism':['00100','01010','10001','01010','00100'],
  'tree':['10101','01110','00100','01110','00100'],
  'fang':['10101','10101','11111','01010','00100'],
  'storm':['00011','00110','11110','01100','11000'],
  'ember':['00100','01100','01110','11111','01110']}
 main=np.array(base.uv.rgb(s.p[4]),float);detail=base.uv.rgb(s.p[5]);glyph=motifs[s.theme]
 for c in cs:
  key=tilekey(c)
  if key in seen:continue
  seen.add(key)
  if c['material']!='metal' or mail:continue
  u,v=c['uv'];w,h,d=net_size(c)
  for x,y,ww,hh in ((u+d,v,w,d),(u+d+w,v,w,d),(u,v+d,d,h),(u+d,v+d,w,h),(u+d+w,v+d,d,h),(u+2*d+w,v+d,w,h)):
   for iy in range(hh):
    for ix in range(ww):
     px,py=x+ix,y+iy;color=pixels[px,py]
     if not color[3]:continue
     # A lower contact shadow, a polished upper edge and a narrow reflected band.
     if ww>=4 and hh>=4:
      if iy==hh-1 or ix==ww-1:
       out=tuple(max(0,round(v*.79)) for v in color[:3]);pixels[px,py]=out+(color[3],);heights[py,px]=195;spec[py,px,0]=172
      elif iy==0:
       out=tuple(min(255,round(v*1.08)) for v in color[:3]);pixels[px,py]=out+(color[3],);heights[py,px]=247;spec[py,px,0]=244
      else:spec[py,px,0]=224 if ix<=ww//3 else 203
     if ww>=6 and hh>=7:
      gx,gy=ix-(ww-5)//2,iy-(hh-5)//2
      if 0<=gx<5 and 0<=gy<5 and glyph[gy][gx]=='1':
       pixels[px,py]=base.uv.shade(detail,.72)+(255,);heights[py,px]=190;spec[py,px,0]=178
      elif 0<=gx<4 and 0<=gy<5 and glyph[gy][gx+1]=='1':
       pixels[px,py]=base.uv.shade(tuple(main.astype(int)),1.13)+(255,);heights[py,px]=243;spec[py,px,0]=233
 spec[:,:,2]=np.where(roles==3,50,spec[:,:,2])
 spec[:,:,3]=np.where(roles==6,105,spec[:,:,3])
 dy,dx=np.gradient(heights.astype(float)/255)
 normal=np.stack([np.clip(128-dx*22,0,255),np.clip(128+dy*22,0,255),np.full_like(heights,255),heights],2).astype(np.uint8)
 sp=Image.fromarray(spec);no=Image.fromarray(normal)
 palette={'metal':s.p[4],'trim':s.p[5],'cloth':s.p[4],'accent':s.p[6]}
 for c in cs:
  if 'paint_color' not in c:continue
  key=tilekey(c)
  if key in done:continue
  done.add(key);u,v=c['uv'];w,h,d=net_size(c)
  rect=(u-2,v-2,u+2*(w+d)+2,v+h+d+2);arr=np.array(im.crop(rect));old=np.array(base.uv.rgb(palette[c['material']]),float);new=np.array(base.uv.rgb(c['paint_color']),float)
  scale=(arr[:,:,:3].astype(float)@old)/max(1,float(old@old));arr[:,:,:3]=np.clip(scale[:,:,None]*new,0,255).astype(np.uint8)
  im.paste(Image.fromarray(arr),rect[:2])
  # Enamel, ivory and porcelain are dielectric finishes on top of the metal.
  if c['finish']=='finish55_enamel' or s.mid in ('animic_crystal','prismatic_crystal','valorite'):
   layer=np.array(sp.crop(rect));mask=arr[:,:,3]>0;layer[mask,0]=190 if s.mid=='animic_crystal' else 215;layer[mask,1]=12;sp.paste(Image.fromarray(layer),rect[:2])
 return im,sp,no,roles,tones

def generate(output):
 report=base.generate(output,material_profiles=PROFILES,suit_type=FusionSuit55,painter=paint,revision=55)
 for mid in PROFILES:
  p=Path(output)/ASSET/f'armor_designs/{mid}.json';d=read(p)
  d['visual_revision']='fusion-original-v55';d['authorship']={'geometry':'Original fusion shells and ornaments; no inherited parent armor geometry','texture':'Minecraft pixel painting with harmonized mineral colors and selected auxiliary enamel/engraving colors','references':'docs/ARMADURAS_FUSAO_V55.md'}
  d['palette']['finish']=FINISHES[mid]['color'];d['palette']['enamel']=FINISHES[mid]['enamel'];d['color_hierarchy']['auxiliary_finishes']=FINISHES[mid];d['independent_outer_shells']=True
  d['integrated_wings']=any('wing55_' in c['name'] for c in d['cubes']);d['epic_silhouette']=True
  d['animation']['ticks_per_frame']=6;d['texture_revision']='chased-polished-magic-v55';d['enlarged_fauld']=True
  write(p,d)
 for r in report:r['auxiliary_finishes']=FINISHES[r['id']];r['inherited_parent_cubes']=0
 write(Path(output)/'fusion_armor_v55_report.json',{'revision':'V55','sets':report,'pieces':28,'game_launched':False})
 return report
def install(stage):
 stage=Path(stage);owned=[]
 for mid in PROFILES:
  for kind in KINDS:assert (stage/ASSET/f'textures/item/armor_v4/{mid}/{kind}.png').exists(),'Render native icons before applying'
 for folder in ('src/main/resources','src/generated/resources'):
  for p in (stage/folder).rglob('*'):
   if p.is_file():
    rel=p.relative_to(stage);target=ROOT/rel;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,target);owned.append(rel.as_posix())
 write(ROOT/'work/armor_v55/installed.json',owned);print('Installed',len(owned),'V55 resources')
def main():
 p=argparse.ArgumentParser();p.add_argument('--output',type=Path,default=ROOT/'work/armor_v55/stage');p.add_argument('--apply',action='store_true');a=p.parse_args();generate(a.output)
 if a.apply:install(a.output)
if __name__=='__main__':main()
