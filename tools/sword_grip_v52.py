"""Half a model pixel of guard clearance, in third person only."""
import math,json
from pathlib import Path
import numpy as np
KINDS={'katana','longsword','greatsword','rapier'}
LIFT=.5
def lift(display):
 for hand in ('righthand','lefthand'):
  d=display['thirdperson_'+hand];left=hand=='lefthand';rot=list(d['rotation'])
  if left:rot[1]*=-1;rot[2]*=-1
  x,y,z=map(math.radians,rot);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
  R=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
  delta=R@(np.array(d['scale'])*[0,LIFT,0])
  if left:delta[0]*=-1
  d['translation']=[round(a+float(b),5) for a,b in zip(d['translation'],delta)]
def apply():
 from generate_weapons import ROOT,ASSETS
 before=ROOT/'work/lance_v52/before';count=0
 for p in (before/'src/main/resources/assets/metallurgia/models/item/weapons').rglob('*.json'):
  model=json.loads(p.read_text(encoding='utf8'))
  if 'display' not in model:continue
  lift(model['display']);dest=ROOT/p.relative_to(before)
  dest.write_text(json.dumps(model,separators=(',',':')),encoding='utf8');count+=1
 print('Third-person sword model transforms updated:',count)
if __name__=='__main__':apply()
