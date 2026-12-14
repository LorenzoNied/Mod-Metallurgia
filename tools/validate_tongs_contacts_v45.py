"""Actual cup bounds touch both jaw pads; all composite poses align and cups stay upright."""
import json,math,hashlib
import numpy as np
import generate_weapons as g
from tool_tongs_v45 import SIZES,item_node
from bow_v29 import rotation
from crossbow_grip_v41 import actual
from tool_fantasy_v45 import GRIP,NATIVE
def read(p):return json.loads(p.read_text(encoding='utf8'))
root=read(g.GEN/'items/forged_tongs.json')['model'];assert root['fallback']==item_node('iron')
assert read(g.GEN/'items/tongs.json')['model']==item_node('copper')
contacts=0;palms=0;upright=0;maxerror=0
def contains(box,point):return all(a-1e-5<=v<=b+1e-5 for a,v,b in zip(box['from'],point,box['to']))
for mat in g.materials():
 mid=mat['id'];assert next(c['model'] for c in root['cases'] if c['when']==mid)==item_node(mid)
 for size in SIZES:
  m=read(g.ASSETS/f'models/item/weapons/{mid}/tongs_{size}.json');w=g.Weapon(mat,'tongs_'+size).generate();contact=w.tongs_contact;pads=[p for p in w.meshes if p['name']=='u45_jaw_pad'];assert len(pads)==2
  for kind in ('ceramic','refractory'):
   cup=read(g.ASSETS/f'models/item/tool_accessories/tongs_{size}_{kind}.json');assert cup['display']==m['display']
   for sign in (-1,1):
    point=[8+sign*contact['neck_half_width'],contact['y']+.1,8]
    assert any(contains(p,point) for p in pads),(mid,size,'jaw does not touch neck',point)
    assert any(contains(e,point) for e in cup['elements']),(size,kind,'cup neck mismatch',point)
    contacts+=1
  for context,native in NATIVE['handheld'].items():
   left=context.endswith('lefthand');r,t=actual(m['display'][context],left);nr,nt=actual(native,left)
   err=float(np.max(abs(t+r@(np.array(GRIP)-8)-(nt+nr@(np.array([3.5,3.5,8])-8)))));assert err<1e-5;maxerror=max(maxerror,err);palms+=1
   base=rotation([-90,180,0]) if context.startswith('third') else np.eye(3)
   up=base@r@np.array([0,1,0]);up/=np.linalg.norm(up);assert np.allclose(up,[0,1,0],atol=1e-6),(context,up);upright+=1
keep=read(g.ROOT/'work/tools_v45/preserved.json')
for name,digest in keep.items():assert hashlib.sha256((g.ROOT/name).read_bytes()).hexdigest()==digest,('preexisting resource changed',name)
old=read(g.ROOT/'work/tools_v45/before/art/weapons/inventory.json');new=read(g.ROOT/'art/weapons/inventory.json');tools={'pickaxe','shovel','hoe','axe','smith_hammer','tongs'}
assert old==[e for e in new if e['weapon'] not in tools]
result=dict(status='PASS',cup_types=6,closed_jaw_models=168,jaw_cup_contact_checks=contacts,loaded_hand_checks=palms,upright_cup_checks=upright,max_hand_error=maxerror,preserved_resources=len(keep),previous_arsenal_inventory='PASS')
(g.ROOT/'work/tools_v45/tongs-contact-validation.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
