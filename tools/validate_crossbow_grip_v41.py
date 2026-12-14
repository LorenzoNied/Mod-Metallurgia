from pathlib import Path
import json,hashlib,copy
import numpy as np
from crossbow_grip_v41 import actual,NATIVE,NATIVE_GRIP,GRIP,ALIGN
from bow_v29 import rotation
R=Path(__file__).resolve().parents[1];W=R/'work/crossbow_v41'
baseline=json.loads((W/'before-models.json').read_text());count=0;hands=0;maxerror=0
for name,before in baseline.items():
 model=json.loads((R/name).read_text())
 if 'display' not in model:assert model==before;continue
 old=copy.deepcopy(before);new=copy.deepcopy(model)
 for context in NATIVE:
  left=context.endswith('lefthand');matrix,t=actual(model['display'][context],left);native,nt=actual(NATIVE[context],left)
  error=np.max(abs(t+matrix@GRIP-(nt+native@NATIVE_GRIP)));maxerror=max(maxerror,float(error));assert error<1e-5,(name,context,error)
  assert np.allclose(matrix,native@ALIGN,atol=1e-7),'native forward/up axes differ'
  assert model['display'][context]['scale']==NATIVE[context]['scale']
  old['display'].pop(context);new['display'].pop(context);hands+=1
 assert new==old,('changed data beyond four hand poses',name);count+=1
saved=json.loads((W/'preserved.json').read_text())
for name,digest in saved.items():assert hashlib.sha256((R/name).read_bytes()).hexdigest()==digest,('unrelated asset changed',name)
for hand,sign in (('righthand',1),('lefthand',-1)):
 model=json.loads((R/'src/main/resources/assets/metallurgia/models/item/weapons/iron/crossbow.json').read_text())
 matrix,_=actual(model['display']['firstperson_'+hand],sign<0)
 direction=rotation([0,sign*10,0])@matrix@np.array([0,1,0]);direction/=np.linalg.norm(direction)
 assert np.allclose(direction,[0,0,-1],atol=1e-7),'loaded first-person arrow no longer points forward'
mixins=json.loads((R/'src/main/resources/metallurgia.mixins.json').read_text())
for name in ('AvatarCrossbowPoseMixin','CrossbowHandSelectionMixin','FirstPersonCrossbowMixin'):
 assert 'client.'+name in mixins['client'];assert name not in mixins['mixins']
r=dict(status='PASS',models=count,native_hand_pose_checks=hands,max_native_grip_error=maxerror,unaltered_geometry_textures_uvs=True,non_hand_poses_preserved=True,preserved_assets=len(saved),firstperson_loaded_forward_axis_checks=2,client_only_hooks=3)
(W/'validation.json').write_text(json.dumps(r,indent=2));print(json.dumps(r,indent=2))
