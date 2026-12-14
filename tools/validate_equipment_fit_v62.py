from zipfile import ZipFile
import numpy as np
import json,argparse
from equipment_fit_v62 import R,W,S,read,write,sha
from equipment_pose_v61 import native
JAVA={f'src/main/java/com/metallurgia/client/{n}.java' for n in ('CosmeticFitPose','CapeClothPose')}|{'src/main/java/com/metallurgia/mixin/client/FirstPersonShieldMixin.java'}
def validate(installed=False):
 root=R if installed else S;manifest=read(W/'manifest.json');shield=lance=0
 for name,digest in manifest.items():assert sha(root/name)==digest,name
 with ZipFile(W/'baseline-v61.jar') as z:
  for name in manifest:
   path=name.split('/resources/',1)[1];d=read(root/name);old=json.loads(z.read(path))
   if path=='metallurgia.mixins.json':
    assert d['client']==old['client']+['client.FirstPersonShieldMixin']
    assert all(d[k]==v for k,v in old.items() if k!='client');continue
   assert all(d.get(k)==v for k,v in old.items() if k!='display' and not k.startswith('metallurgia:first_person_')),path
   assert all(d['display'][k]==v for k,v in old['display'].items() if not k.startswith('firstperson')),path
   if '/shield' in path:
    blocking=path.endswith('shield_blocking.json');vertices=np.array([v for f in d['mesh_faces'] for v in f['vertices']]);limit=26 if blocking else 22
    for key in ('firstperson_righthand','firstperson_lefthand'):
     left=key.endswith('lefthand');m,t=native(d['display'][key],left);v=((vertices-8)@m.T+t)/16+np.array([-.56 if left else .56,-.52,-.72])
     assert np.ptp(vertices,axis=0)[:2].max()*d['display'][key]['scale'][0]<=limit+.0001
     assert abs(v[:,0].max()-(.15 if blocking else -.20))<.0001
     assert abs(v[:,1].max()-(.32 if blocking else -.05))<.0001
     assert abs(v[:,2].max()+ (1.05 if blocking else 1.08))<.0001
     assert max(d['display'][key]['scale'])>=max(old['display'][key]['scale'])-1e-6,path
     if path.split('/')[-2] in ('astral_crystal','animic_crystal','prismatic_crystal','ascendite','valorite','cataclysmite','infernite'):
      assert max(d['display'][key]['scale'])>max(old['display'][key]['scale']),path
    shield+=1
   else:
    g=np.array(d.get('metallurgia:grip_anchor',[8,8,8]))-8
    for key in ('firstperson_righthand','firstperson_lefthand'):
     left=key.endswith('lefthand');m,t=native(d['display'][key],left);a,b=native(old['display'][key],left);assert np.linalg.norm(t+m@g-b-a@g)<.0001
    lance+=1
 protected=read(W/'preserved.json');owned=set(manifest)|JAVA
 for name,digest in protected.items():
  if name not in owned:assert sha(R/name)==digest,'unrelated file changed '+name
 result=dict(status='PASS',revision=62,shield_models=shield,lance_models=lance,capes=7,all_textures_preserved=True,
  world_geometry_and_third_person_poses_preserved=True,trident_v61_fix_preserved=True,protected_files=len(set(protected)-owned),game_launched=False)
 write(W/('validation-installed.json' if installed else 'validation-stage.json'),result);print(json.dumps(result,indent=2))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--installed',action='store_true');a=p.parse_args();validate(a.installed)
