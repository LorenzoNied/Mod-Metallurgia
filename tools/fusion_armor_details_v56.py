"""V56 fitted helmet wings, upright gems, gilded oni and raised dorsal reliefs."""
import math
import numpy as np
from fusion_armor_epic_v55 import blade

GOLD='#D7B556'
def gem(s,slot,part,name,center,w,h,mat='accent',depth=1.15):
 # Two pyramids with a common equator: the vertical and horizontal axes stay symmetric.
 x,y,z=center;out=[]
 for top in (True,False):
  c=s.box(slot,part,name+('_upper' if top else '_lower'),(x-w/2,y-h/2 if top else y,z-depth/2),(x+w/2,y if top else y+h/2,z+depth/2),mat,finish='gem')
  c.update(shape='hair_taper',taper_min=top);out.append(c)
 return out

def gold(c):
 c['paint_color']=GOLD;c['finish']='fusion56_gilded';c['gilded_metal']=True

def refinements(s):
 t=s.theme
 if t=='star':
  bad=('astral_diadem_arch','astral_swept_temple','astral_star_stem','astral_four_point','epic_sculpted_visor_cheek','epic_visor_binding')
  s.cs[:]=[c for c in s.cs if not(c['slot']=='head' and any(n in c['name'] for n in bad))]
  for side in (-1,1):
   s.panel('head','head','astral56_joined_visor_flank',(side*3.7,-1.8,-5.65),(1.35,3.05,1.2),'metal',(0,-side*8,side*5))
   s.panel('head','head','astral56_wing_temple_socket',(side*4.65,-7.1,1.5),(1.9,2.6,3.7),'metal',(0,0,-side*12))
   # Three long feathers open outward; none returns to form the old closed arch.
   for i in range(3):
    a=(side*(4.05+i*.52),-7.4-i*.7,1+i*.55);b=(side*(12.4+i*1.6),-18.4+i*2.9,4.8+i*1.1)
    blade(s,'head','head','astral56_helmet_pinion',a,b,2.65-i*.22,1.25)
    q=np.array(a)*.35+np.array(b)*.65
    s.path('head','head','astral56_pinion_luminous_vein',[(a[0],a[1]-.25,a[2]-.7),(q[0],q[1],q[2]-.35)],.4,.32,'accent')
   s.enamel('head','head','astral56_wing_socket_clasp',(side*5.35,-7.5,-.1),(.65,1.4,1.05))
  for y in (-6.3,-3.9,-1.5):s.panel('head','head','astral56_nape_binding',(0,y,5.15),(3.2,.55,.35),'trim')
 elif t=='prism':
  s.cs[:]=[c for c in s.cs if not(c['slot']=='head' and any(n in c['name'] for n in ('prismatic_buttress','prismatic_cathedral_keystone')))]
  for side in (-1,1):
   for k in range(2):
    a=(side*(2.15+k*1.4),-8.25,1+k*.8);b=(side*(4.5+k*1.2),-16+k*.8,8.4+k*1.1)
    blade(s,'head','head','prism56_swept_crown_spire',a,b,2.9-k*.1,1.9)
   p='right_leg' if side<0 else 'left_leg'
   # Several broad-rooted facets, front to back, form a genuine lateral skirt.
   for k,z in enumerate((-2.35,-.8,.8,2.35)):
    a=(side*2.9,.1+k*.12,z);b=(side*(4.35+(.4 if k in (1,2) else 0)),8.8+(.8 if k in (1,2) else 0),z+.4)
    blade(s,'legs',p,'prism56_skirt_facet',a,b,1.75,1.25)
    s.path('legs',p,'prism56_skirt_gilded_ridge',[(side*3.4,.7,z-.7),(side*4.35,7.2,z-.32)],.45,.35,'trim')
  blade(s,'head','head','prism56_central_swept_spire',(0,-8.65,1.3),(0,-17,8.5),3.05,2)
 elif t=='ember':
  s.cs[:]=[c for c in s.cs if not(c['slot']=='head' and 'infernal_blade_crown' in c['name'])]
  for c in s.cs:
   if c['slot']=='legs' and any(n in c['name'] for n in ('infernal_side_grille','infernal_side_vent')):
    for field in ('from','to','origin'):c[field][1]=-.05+(c[field][1]+.05)*1.55
  for side in (-1,1):
   a=(side*3.8,-7.9,.7);b=(side*10.7,-22,7.2)
   blade(s,'head','head','infernal56_great_tapered_horn',a,b,3.9,2.8)
   s.panel('head','head','infernal56_horn_ash_collar',(side*4,-8.4,.8),(4.1,1.4,3.2),'trim',(0,0,-side*23))
   q=np.array(a)*.35+np.array(b)*.65
   s.path('head','head','infernal56_horn_ember_vein',[(a[0],a[1]-.4,a[2]-1.5),(q[0],q[1],q[2]-.48)],.4,.32,'accent')
   p='right_leg' if side<0 else 'left_leg'
   for z in (-1.9,1.7):blade(s,'legs',p,'infernal56_long_skirt_tip',(side*3,.15,z),(side*4.5,10.2,z+.5),1.25,1)
 if t in ('star','storm'):
  # The rectangular rotated base was leaning even when the crystal was centered.
  s.cs[:]=[c for c in s.cs if 'epic_core_plinth' not in c['name']]
 if t=='seal':
  for c in s.cs:
   name=c['name']
   mask=any(k in name for k in ('animic_joined_jaw','animic_joined_cheek','animic_nose','animic_upper_lip','animic_lower_lip','animic_chin','animic_attached_canine'))
   horn=any(k in name for k in ('animic_ritual_horn','animic_outer_crown_tine','animic_curved_crown'))
   fan=any(k in name for k in ('ritual_back_fan','ritual_dorsal_talisman'))
   if mask or horn or fan:gold(c)
 dorsal(s)

def dorsal(s):
 t=s.theme
 if t not in ('star','prism','tree','storm','ember'):return
 # Retire the shallow markings that could be buried in the dorsal cuirass.
 old={'star':('stellar_back_tracery','stellar_back_star'),'prism':('prismatic_dorsal_facet','prismatic_dorsal_seal'),'tree':('verdant_back_branches','verdant_copper_bud'),'storm':('storm_back_coil','storm_back_coil_cap'),'ember':('infernal_back_lattice','infernal_ash_back')}[t]
 s.cs[:]=[c for c in s.cs if not any(k in c['name'] for k in old)]
 if t=='star':
  s.panel('chest','body','astral56_dorsal_shield',(0,5.3,4.45),(5.1,8.1,1.2))
  for side in (-1,1):
   for i in range(3):
    blade(s,'chest','body','astral56_dorsal_feather',(side*.8,3.2+i*1.6,5.5),(side*(4.7-i*.45),1.7+i*2.35,5.65),1.5,.7)
    s.path('chest','body','astral56_dorsal_constellation',[(side*.9,3.2+i*1.6,6.1),(side*(3.5-i*.35),2.2+i*2.3,6.1)],.42,.35,'accent')
  gem(s,'chest','body','astral56_back_star_setting',(0,4.4,5.5),3.1,4.5,'trim',.8)
  gem(s,'chest','body','astral56_back_star',(0,4.4,6.25),1.9,3,'accent',.75)
  s.panel('chest','body','astral56_lower_spine',(0,8.7,5.3),(1,2.2,.65),'trim')
 elif t=='prism':
  for side in (-1,1):
   s.panel('chest','body','prism56_dorsal_buttress',(side*2.7,5.2,4.6),(1.65,8.1,1.45),'metal',(0,0,-side*12))
   blade(s,'chest','body','prism56_back_high_facet',(side*1,8.8,5.4),(side*2.2,.6,5.45),1.7,.9)
   s.path('chest','body','prism56_gilded_back_tracery',[(side*3.2,1.8,5.6),(side*2.5,5.5,6),(side*.8,8.6,5.8)],.6,.55,'trim')
   s.path('chest','body','prism56_lit_back_seam',[(side*2.3,2.5,6.15),(side*1.7,5.9,6.15)],.4,.35,'accent')
  gem(s,'chest','body','prism56_back_crystal',(0,4.2,6),1.8,4,'accent',.8)
 elif t=='tree':
  s.path('chest','body','ascend56_dorsal_tree',[(0,10.5,4.8),(0,6.7,5.6),(0,1.1,5.35)],1.3,.9,'metal')
  for side in (-1,1):
   for i in range(3):
    a=(0,3.4+i*2.1,5.6);b=(side*(3.9-i*.25),1.6+i*2.7,5.6)
    blade(s,'chest','body','ascend56_dorsal_leaf',a,b,2.1,.85)
    s.path('chest','body','ascend56_dorsal_living_vein',[(side*.4,a[1],6.15),(side*(3-i*.2),b[1]+.3,6.15)],.42,.35,'accent')
   s.enamel('chest','body','ascend56_root_copper_binding',(side*1.1,8.9,5.7),(.6,2.3,.5))
  gem(s,'chest','body','ascend56_back_seed',(0,5.3,6.2),1.6,2.6,'accent',.75)
 elif t=='storm':
  s.panel('chest','body','storm56_dorsal_coil_mount',(0,5.3,4.55),(5.8,7.8,1.3))
  for i in range(8):
   a=i*math.tau/8;s.panel('chest','body','storm56_back_octagonal_coil',(math.cos(a)*2.3,5+math.sin(a)*2.3,5.7),(2,.8,.85),'trim',(0,0,math.degrees(a)+90))
  gem(s,'chest','body','storm56_back_resonator',(0,5,6.35),2.2,3.2,'accent',.9)
  for side in (-1,1):
   s.path('chest','body','storm56_dorsal_conductor',[(side*3.5,1.6,5.3),(side*3,4.1,5.8),(side*3.8,5.2,5.8),(side*2.2,9.4,5.5)],.8,.7,'metal')
   s.path('chest','body','storm56_back_charge',[(side*3,2,6.05),(side*2.5,3.4,6.2)],.4,.35,'accent')
 else:
  s.panel('chest','body','infernal56_dorsal_furnace',(0,5.2,4.6),(5.6,8.7,1.45))
  for i in range(4):
   y=2.2+i*1.8
   s.panel('chest','body','infernal56_back_cooling_baffle',(0,y,5.8),(4.7-i*.2,.7,1.05),'metal',(12,0,0))
   s.panel('chest','body','infernal56_back_ember_vent',(0,y+.7,5.65),(3.7-i*.2,.4,.38),'accent')
  for side in (-1,1):
   s.path('chest','body','infernal56_ash_back_rib',[(side*3,1.1,5.1),(side*3,5,5.8),(side*1.5,9.7,5.4)],.8,.7,'trim')
  blade(s,'chest','body','infernal56_lower_dorsal_blade',(0,8.7,5.3),(0,12.4,5.8),2.4,.8)
