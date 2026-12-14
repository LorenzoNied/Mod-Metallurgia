"""Held-item corrections only: bounded shields and a native trident wind-up."""
import copy
import numpy as np
from bow_v29 import rotation

HANDS=('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand')
def native(d,left):
 angles=list(d['rotation']);t=np.array(d['translation'],float)
 if left:angles[1]*=-1;angles[2]*=-1;t[0]*=-1
 return rotation(angles)@np.diag(d['scale']),t
def save_translation(d,t,left):
 if left:t[0]*=-1
 d['translation']=[round(float(v),6) for v in t]

def shield_first_person(model,blocking=False):
 """Bound the visible envelope below the horizon; third-person grips are untouched."""
 vertices=np.array([v for f in model['mesh_faces'] for v in f['vertices']]);extent=max(np.ptp(vertices,axis=0)[:2])
 for key in HANDS[:2]:
  d=model['display'][key];left=key.endswith('lefthand')
  factor=min(1,(20 if blocking else 16)/(extent*max(d['scale'])))
  d['scale']=[round(float(v*factor),6) for v in d['scale']]
  matrix,_=native(d,left);q=(vertices-8)@matrix.T;lo=q.min(0);hi=q.max(0)
  # Native first-person rest transform: (+/- .56, -.52, -.72) blocks.
  # Fix the closest surface at one block, then frame the upper/inner edge.
  inner=-.12 if blocking else .38;top=.22 if blocking else -.12
  x=16*((-inner if left else inner)-(-.56 if left else .56))-(hi[0] if left else lo[0])
  t=np.array([x,16*(top+.52)-hi[1],16*(-1+.72)-hi[2]])
  save_translation(d,t,left)
 model['metallurgia:first_person_fit']='bounded-shield-v61'
 model['metallurgia:first_person_limit']=20 if blocking else 16

def trident_throwing(base,mid):
 grip=np.array(base['metallurgia:grip_anchor'],float)-8;display={}
 for key in HANDS:
  old=base['display'][key];left=key.endswith('lefthand');matrix,t=native(old,left);palm=t+matrix@grip
  # Match Minecraft trident_throwing: upright item +Y becomes -Y above the arm.
  angles=([0,90,180] if key.startswith('thirdperson') else [0,90,-25] if left else [0,-90,25])
  d={'rotation':angles,'translation':[0,0,0],'scale':copy.deepcopy(old['scale'])};matrix,_=native(d,left)
  save_translation(d,palm-matrix@grip,left);display[key]=d
 return {'parent':f'metallurgia:item/weapons/{mid}/trident','display':display,
  'metallurgia:trident_pose':'native-wind-up-v61','metallurgia:grip_anchor':base['metallurgia:grip_anchor']}

def trident_node(resting,mid):
 return {'type':'minecraft:condition','property':'minecraft:using_item',
  'on_true':{'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/trident_throwing'},'on_false':resting}
