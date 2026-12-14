"""Large silhouette features and seven original sculpted breastplates for V55."""
import math
import numpy as np

def blade(s,slot,part,name,a,b,width,depth=.9,mat='metal'):
 a,b=np.array(a,float),np.array(b,float);delta=b-a;length=float(np.linalg.norm(delta));c=(a+b)/2
 rot=(math.degrees(math.asin(delta[2]/length)),0,math.degrees(math.atan2(-delta[0],delta[1])))
 q=s.box(slot,part,name,c-[width/2,length/2,depth/2],c+[width/2,length/2,depth/2],mat,rot,c,finish='gem')
 q.update(shape='hair_taper',taper_min=False);return q

def breast(s):
 t=s.theme
 s.panel('chest','body','epic_fitted_inner_cuirass',(0,5.8,.1),(8.6,11.5,5.4))
 for i in range(3):s.panel('chest','body','epic_receding_abdomen',(0,7.4+i*1.4,-3.25+i*.2),(7.9-i*.75,1.75,1.5))
 for side in (-1,1):
  s.panel('chest','body','epic_gorget',(side*3.4,.15,1.3),(3.1,3,4.7),'metal',(0,0,side*17))
  if t=='star':
   for i in range(3):
    s.panel('chest','body','celestial_pectoral_feather',(side*(1.1+i*1.25),2.7+i*.6,-4.25+i*.15),(3.2,5-i*.25,2.6),'metal',(0,-side*15,-side*(21+i*6)))
   s.path('chest','body','celestial_swept_rib',[(side*4.8,1.8,-4.4),(side*3.8,5.7,-5),(side*.9,7.1,-4.7)],1.1,1)
  elif t=='seal':
   for i in range(3):
    s.panel('chest','body','ritual_convex_rib',(side*2.3,2+i*1.7,-4.1-(i==1)*.35),(4.9,2.25,3),'metal',(0,-side*14,side*8))
    s.panel('chest','body','ritual_inlaid_lacing',(side*2.2,2.6+i*1.7,-5.8-(i==1)*.2),(3.4,.65,.65),'trim',(0,0,side*8))
   s.path('chest','body','ritual_lower_crescent',[(side*4.6,5.8,-4.9),(side*2.4,8,-4.4),(side*.4,8.8,-4.05)],1,1,'metal')
  elif t=='prism':
   s.panel('chest','body','cathedral_bowed_breast',(side*2.3,3.7,-4.05),(5.1,6.2,3.6),'metal',(0,-side*19,side*7))
   for i in range(2):blade(s,'chest','body','cathedral_pectoral_spire',(side*(1.8+i*1.6),6.6,-4.4),(side*(2.7+i*1.3),.7+i*.5,-5),1.7,1.1)
   s.path('chest','body','cathedral_gilded_arch',[(side*4.9,1,-4.7),(side*3.8,4.6,-6),(side*.8,7.4,-4.8)],.9,.8)
  elif t=='tree':
   for i in range(3):blade(s,'chest','body','elder_leaf_pectoral',(side*(1.1+i*1.25),6.7-i*.2,-4.4),(side*(2.2+i*.95),.7+i*.5,-4.9),3,1.8)
   s.path('chest','body','elder_silver_vein',[(side*4.3,1.7,-5.2),(side*2.8,4.7,-5.8),(side*.6,7,-4.8)],.85,.75)
  elif t=='fang':
   s.panel('chest','body','warlord_lion_mane',(side*3.3,3.5,-4.1),(4.5,6.5,3.1),'metal',(0,-side*18,-side*13))
   for i in range(2):blade(s,'chest','body','warlord_mane_fang',(side*(3.5+i*.9),1.2,-4.6),(side*(2.5+i*.7),6.8,-5.9),1.6,1.3)
  elif t=='storm':
   s.panel('chest','body','storm_bowed_harness',(side*2.3,3.4,-3.9),(4.8,5.9,3.1),'metal',(0,-side*19,side*9))
   s.path('chest','body','storm_titan_circuit',[(side*4.8,1,-4.7),(side*2.5,3.2,-5.9),(side*3.5,4.1,-5.9),(side*1.1,7,-4.8)],1.05,.95)
   s.panel('chest','body','storm_high_collar',(side*3.6,-.7,1.2),(3.3,4,4.6),'metal',(0,0,side*20))
  else:
   for i in range(3):
    s.panel('chest','body','obsidian_overlapping_scale',(side*2.35,1.7+i*1.65,-4.25),(4.9,2.4,3.1),'metal',(0,-side*17,side*(8+i*4)))
    s.path('chest','body','infernal_ember_rib',[(side*4.7,2.1+i*1.65,-5),(side*2,3.2+i*1.4,-6)],.7,.65)
   s.panel('chest','body','infernal_high_collar',(side*3.6,-.6,1.5),(3,4,4.7),'metal',(0,0,side*18))
  s.enamel('chest','body','epic_clavicle_signet',(side*3.4,1.3,-5.85),(1,1.7,.6))
 if t=='fang':
  s.panel('chest','body','colossal_lion_brow',(0,2.8,-4.95),(6.8,3.6,3.4),'metal',(9,0,0))
  s.panel('chest','body','colossal_lion_muzzle',(0,4.8,-6.1),(5,2.6,2.6),'metal',(6,0,0))
  for side in (-1,1):
   s.panel('chest','body','colossal_lion_eye',(side*1.9,2.2,-6.75),(1.2,.65,.6),'accent')
   blade(s,'chest','body','colossal_lion_canine',(side*1.8,4.7,-7),(side*1.4,6.8,-6.6),1.05,.9,'trim')
 elif t=='prism':
  s.panel('chest','body','prismatic_sternum_setting',(0,3.6,-5.45),(2.9,5.4,1.4),'trim')
  blade(s,'chest','body','prismatic_heartstone',(0,1.7,-6.3),(0,5.3,-6.3),2.3,1.1,'accent')
 elif t=='tree':
  s.path('chest','body','elder_tree_trunk',[(0,8,-4.8),(0,4.1,-6),(0,.6,-4.7)],1.1,.95)
  s.jewel('chest','body','elder_heart',(0,4.1,-6.4),2.4,3.1)
 elif t=='ember':
  s.panel('chest','body','infernal_core_iron_plinth',(0,3.8,-5.8),(3.3,5.4,1.4))
  blade(s,'chest','body','infernal_vertical_heart',(0,1.6,-6.75),(0,5.8,-6.75),2.3,1.2,'accent')
  for side in (-1,1):s.panel('chest','body','infernal_heart_cage',(side*1.5,3.7,-6.95),(.6,5.4,.65))
 else:
  s.panel('chest','body','epic_core_plinth',(0,3.7,-5.2),(3,4.7,1.8),'metal',(0,0,45))
  s.jewel('chest','body','epic_fusion_core',(0,3.7,-6.35),2.1,2.7)
 if t=='storm':
  for i in range(8):
   a=i*math.tau/8;s.panel('chest','body','storm_octagonal_coil',(math.cos(a)*2.3,3.7+math.sin(a)*2.3,-6.8),(2,.75,.85),'trim',(0,0,math.degrees(a)+90))
 s.panel('chest','body','epic_dorsal_cuirass',(0,5.7,2.95),(8.8,11,1.7))

def wings(s):
 t=s.theme
 if t in ('seal','fang'):
  # These two deliberately get different dorsal silhouettes rather than another wing pair.
  for side in (-1,1):
   if t=='seal':
    s.path('chest','body','ritual_back_fan',[(side*3,1.4,3.8),(side*6.5,-3.2,5.5),(side*10,-6.5,6.3)],1.6,1.5,'metal')
    for i in range(3):
     x=side*(4.9+i*1.8);s.panel('chest','body','ritual_dorsal_talisman',(x,3+i*.6,5.5),(1.8,8.2+i,1),'metal',(0,0,-side*(12+i*7)))
     s.enamel('chest','body','ritual_dorsal_script',(x,3+i*.6,6.1),(.8,5.7,.5))
   else:
    s.panel('chest','body','warlord_dorsal_shield',(side*2.8,3.7,4.8),(4,8.5,1.9),'metal',(0,0,side*19))
    for i in range(3):blade(s,'chest','body','warlord_back_mane',(side*(3.6+i),1.4+i*.7,4.5),(side*(8+i),-4.5+i*.7,6.4),2,1.3)
  return
 for side in (-1,1):
  # All wing elements share a recognizable prefix for cosmetic-wing replacement at runtime.
  root=(side*4.1,2.5,4.2);elbow=(side*13,-3.6,7.1);tip=(side*23,-10,9)
  s.path('chest','body','wing55_root_frame',[root,elbow,tip],1.8,1.65,'metal')
  if t=='star':
   for i in range(6):
    a=(side*(7.4+i*2.4),.3-i*1.2,6.4+i*.4);b=(side*(17+i*1.55),-12.6+i*3.7,9.5+i*.2)
    blade(s,'chest','body','wing55_celestial_pinion',a,b,3.3-i*.13,.95)
    s.path('chest','body','wing55_celestial_vein',[a,(side*(16+i*1.3),-10+i*3.6,9.6)],.55,.5,'trim')
   blade(s,'chest','body','wing55_void_underwing',(side*7,3.6,5.4),(side*17,15.2,9),3.1,.9,'metal')
  elif t=='prism':
   for i in range(5):
    a=(side*(7.5+i*1.8),1.7-i*.9,6.4+i*.35);b=(side*(22.5+(2-abs(2-i))*2),-13.4+i*6,9.6)
    blade(s,'chest','body','wing55_prismatic_spire',a,b,3.5-i*.13,1.1,'crystal_glass' if i in (1,3) else 'metal')
    s.path('chest','body','wing55_prismatic_setting',[a,(side*(21.5+(2-abs(2-i))*2),-11.7+i*5.6,9.7)],.75,.7,'trim')
  elif t=='tree':
   s.path('chest','body','wing55_elder_branch',[(side*8,2,5.5),(side*16,4.2,7.2),(side*22,12,9.2)],1.7,1.4,'metal')
   for i in range(5):
    a=(side*(8.6+i*2.3),-.5-i*.4,6.5+i*.3);b=(side*(19+i*1.6),-12.5+i*5.5,9.3)
    blade(s,'chest','body','wing55_elder_leaf',a,b,4.1-i*.22,.85)
    s.path('chest','body','wing55_leaf_vein',[a,(side*(18+i*1.5),-10+i*5.2,9.4)],.6,.55,'trim')
  elif t=='storm':
   for i in range(4):
    a=(side*(7+i*2.2),.4-i,6+i*.6)
    pts=[a,(side*(22+i*.6),-11+i*6,9.3),(side*(19+i*.4),-7.5+i*5.9,9.6),(side*(24+i*.6),-5.6+i*5.6,10)]
    s.path('chest','body','wing55_storm_conductor',pts,1.45,1.1,'metal')
    s.path('chest','body','wing55_storm_lightning',[pts[1],pts[2],pts[3]],.6,.55,'accent')
  else:
   s.path('chest','body','wing55_infernal_top_bone',[(side*5,2,5),(side*13,-9,7.3),(side*24,-5,9)],2,1.8,'metal')
   for i in range(4):
    a=(side*(8+i*2.1),-1.2-i*.8,6.4+i*.4);b=(side*(21+i*.65),-1+i*5.2,9.5)
    blade(s,'chest','body','wing55_infernal_membrane',a,b,5.2-i*.25,.8,'cloth')
    s.path('chest','body','wing55_infernal_vein',[a,b],.8,.7,'trim')
    blade(s,'chest','body','wing55_infernal_claw',b,(side*(23+i*.65),-2+i*5.1,10.3),1.15,.9)
  s.panel('chest','body','wing55_attached_scapular_socket',(side*4.3,2.1,4),(2.5,3.4,2.8))

def augment(s):
 # Enlarge fitted outer protections around their own anchors, preserving skin/hand cavities.
 for c in s.cs:
  p=c['part'];name=c['name'];factor=None;anchor=None
  if c['slot']=='chest' and p in ('right_arm','left_arm') and any(n in name for n in ('pauldron','shoulder','petal','armature','root_arch','furnace_fin')):
   side=-1 if p=='right_arm' else 1;factor=np.array([1.27,1.15,1.17]);anchor=np.array([side,-.2,.1])
  elif c['slot']=='legs' and any(n in name for n in ('tasset','fauld','lame','leaf_cuisse','kite_cuisse','outer_shingle')):
   factor=np.array([1.22,1.36,1.18]);anchor=np.array([0,-.05,0])
  elif c['slot']=='head' and any(n in name for n in ('crown','horn','diadem','short_tusk','outer_leaf','mane_crest','cathedral_keystone','prismatic_buttress','forked_crest','crest_fork')):
   factor=np.array([1.24,1.65,1.2]);anchor=np.array([0,-8.3,.5])
  if factor is not None:
   for field in ('from','to','origin'):c[field]=(anchor+(np.array(c[field])-anchor)*factor).tolist()
 for side in (-1,1):
  if s.theme=='star':
   s.panel('head','head','epic_sculpted_visor_cheek',(side*3.2,-2.6,-5.8),(2.05,4.2,1.25),'metal',(0,-side*13,side*27))
   s.path('head','head','epic_visor_binding',[(side*4,-5.4,-6.1),(side*2.7,-2.3,-6.45),(side*.9,-.6,-5.9)],.65,.6)
  elif s.theme=='prism':
   s.panel('head','head','cathedral_visor_buttress',(side*3.6,-2.9,-5.7),(1.5,4.8,1.4),'metal',(0,-side*11,side*11))
   s.path('head','head','cathedral_visor_edge',[(side*4,-6,-5.9),(side*3.65,-2.6,-6.5),(side*3,-.2,-6.15)],.6,.6)
  elif s.theme=='tree':
   blade(s,'head','head','elder_leaf_cheek',(side*4.1,-1.1,-5.4),(side*2.3,-5.9,-5.9),1.8,1.2)
   s.path('head','head','elder_leaf_mask_vein',[(side*3.8,-1.4,-6),(side*3.2,-3.3,-6.2),(side*2.5,-5.1,-6)],.55,.55)
  elif s.theme=='fang':
   s.panel('head','head','warlord_visor_jaw',(side*3.7,-1.6,-5.5),(2.3,3.4,2.3),'metal',(0,-side*17,side*9))
   blade(s,'head','head','warlord_mask_canine',(side*2.3,-.1,-6),(side*2.9,-2.7,-6.5),.95,.8,'trim')
  elif s.theme=='storm':
   s.panel('head','head','tempest_visor_louver',(side*2.8,-2.35,-5.8),(2.4,3.1,1.5),'metal',(12,-side*23,side*8))
   s.path('head','head','tempest_brow_conductor',[(side*4.3,-6.8,-5.7),(side*1.1,-5.8,-6.2)],.8,.7)
  elif s.theme=='ember':
   s.panel('head','head','furnace_visor_flank',(side*3.5,-2.6,-5.7),(1.8,4.5,1.6),'metal',(0,-side*22,side*8))
   s.panel('head','head','furnace_visor_bar',(side*1.35,-2.6,-6),(.6,3.7,.65),'trim')
  else:
   # A second connected horn branch makes the ritual helmet imposing, without copying a parent crest.
   s.path('head','head','animic_outer_crown_tine',[(side*4.5,-8,2.1),(side*9.3,-12,2.2),(side*10.3,-18,1.2)],1.6,1.5,'metal')
  p='right_leg' if side<0 else 'left_leg'
  s.panel('legs',p,'epic_knee_external_wing',(side*2.3,6.5,-2.5),(1.7,2.9,2.5),'metal',(0,0,-side*22))
  blade(s,'legs',p,'epic_knee_point',(side*2.4,6.9,-2.1),(side*4.5,5.3,-2),1.15,.8)
  s.panel('feet',p,'epic_boot_outer_guard',(side*2.3,9.3,-.4),(1.1,4.5,4.5),'metal',(0,0,-side*9))
 if s.theme=='prism':s.panel('head','head','cathedral_joined_bevor',(0,-.15,-5.9),(6.9,1.4,1.6),'metal',(8,0,0))
 elif s.theme=='fang':s.panel('head','head','warlord_visor_nose',(0,-3.8,-5.9),(1.6,4.5,1.5))
 elif s.theme=='tree':s.panel('head','head','elder_leaf_nose',(0,-3.8,-5.85),(1.3,3.9,.95),'trim')
 elif s.theme=='storm':s.panel('head','head','tempest_joined_beak',(0,-.45,-5.7),(5.5,1.65,2),'metal',(17,0,0))
 # Narrow emissive inlays pulse independently of the opaque plate, never the whole suit.
 for side in (-1,1):
  s.path('chest','body','magic_pectoral_inlay',[(side*4.35,2.2,-6.15),(side*3.7,4.7,-6.3)],.55,.45,'accent')
  arm='right_arm' if side<0 else 'left_arm'
  s.panel('chest',arm,'magic_bracer_vein',(side,5.35,-3.25),(.55,2.7,.35),'accent',finish='rune')
  leg='right_leg' if side<0 else 'left_leg'
  s.panel('legs',leg,'magic_tasset_rune',(side*.3,2.8,-4.65),(.55,2.4,.35),'accent',finish='rune')
 wings(s)
