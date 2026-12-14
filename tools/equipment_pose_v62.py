"""Native shield BLOCK routing and first-person spear-compatible lance basis."""
import numpy as np
from equipment_pose_v61 import native,save_translation

def shield_first_person(model,blocking=False):
 vertices=np.array([v for f in model['mesh_faces'] for v in f['vertices']]);extent=max(np.ptp(vertices,axis=0)[:2]);limit=26 if blocking else 22
 for key in ('firstperson_righthand','firstperson_lefthand'):
  d=model['display'][key];left=key.endswith('lefthand');scale=min(1.25,limit/extent);d['scale']=[round(float(scale),6)]*3
  matrix,_=native(d,left);q=(vertices-8)@matrix.T;hi=q.max(0)
  # This frame follows the ShieldItem BLOCK path, without the generic sword-block rotation.
  top=.32 if blocking else -.05;right_edge=.15 if blocking else -.20;depth=1.05 if blocking else 1.08
  t=np.array([16*(right_edge-(-.56 if left else .56))-hi[0],16*(top+.52)-hi[1],16*(-depth+.72)-hi[2]])
  save_translation(d,t,left)
 model['metallurgia:first_person_fit']='lower-left-native-shield-v62';model['metallurgia:first_person_limit']=limit

def lance_first_person(model):
 grip=np.array(model.get('metallurgia:grip_anchor',[8,8,8]),float)-8
 for key in ('firstperson_righthand','firstperson_lefthand'):
  d=model['display'][key];left=key.endswith('lefthand');old,t=native(d,left);palm=t+old@grip
  sign=-1 if left else 1;d['rotation']=[-20,90*sign,10*sign];matrix,_=native(d,left);save_translation(d,palm-matrix@grip,left)
 model['metallurgia:first_person_lance']='native-spear-basis-v62'
