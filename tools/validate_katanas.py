from pathlib import Path
import sys,json,math,zipfile,hashlib
import numpy as np
sys.path.insert(0,'tools');import generate_weapons as g
from katana_v6 import DESIGNS
assets=Path('src/main/resources/assets/metallurgia');mats=g.materials()
jar=next(Path('.gradle/loom-cache').rglob('minecraft-merged-1b0498e74c-26.3.jar'))
with zipfile.ZipFile(jar) as z:vanilla=json.loads(z.read('assets/minecraft/models/item/handheld.json'))['display']
def matrix(rot):
 x,y,z=map(math.radians,rot);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
 return np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
def apply(display,point,left):
 r=list(display['rotation']);t=np.array(display['translation'],dtype=float)
 if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
 return t+matrix(r)@(np.array(display['scale'])*point)
max_error=0
for mat in mats:
 model=json.loads((assets/f'models/item/weapons/{mat["id"]}/katana.json').read_text())
 grip=next(e for e in model['elements'] if e['name']=='v6_tsuka')
 sy=.8+.2*mat['length'];point=np.array([(grip['from'][0]+grip['to'][0])/2,grip['to'][1]-1.6*sy,(grip['from'][2]+grip['to'][2])/2])-8
 for view in ('firstperson','thirdperson'):
  for side in ('righthand','lefthand'):
   name=view+'_'+side;left=side=='lefthand'
   actual=apply(model['display'][name],point,left);reference=apply(vanilla[name],np.array([-4.5,-4.5,0]),left)
   error=float(np.linalg.norm(actual-reference));max_error=max(max_error,error)
   assert error<.0001,(mat['id'],name,error)
 length,h,width,bend,*_=DESIGNS[mat['id']]
 assert bend/length<.025
 # Check actual raster rows, not just the ideal curve equation.
 weapon=g.Weapon(mat,'katana').generate();blade=next(p for p in weapon.meshes if p['name']=='v6_katana_blade')
 spec=blade['katana_spec'];rows={}
 for x,y in blade['voxel_cells']:rows.setdefault(y,set()).add(x)
 counts={len(xs) for yy,xs in rows.items() if spec.get('glyph_zone_end',spec['start']+.5) < (yy+.5)*.5 < spec['start']+spec['length']-3.5}
 assert len(counts)==1,(mat['id'],'rasterized belly',counts)
 assert h-2.25-1.3>0 and h-2.25+1.3<h-.25
previous=json.loads(Path('work/katana_v6/other_weapons.before.json').read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==s for p,s in previous.items())
report={'status':'PASS','materials':len(mats),'hand_and_camera_anchors_checked':len(mats)*4,'maximum_anchor_error_model_units':max_error,'reference':'Minecraft 26.3 item/handheld + iron_sword handle center','non_katana_files_unchanged':len(previous),'nodachi_variants':sum(v[0]>=50 for v in DESIGNS.values()),'constant_voxel_body_width_no_belly':True,'maximum_lateral_curve_ratio':max(v[3]/v[0] for v in DESIGNS.values())}
Path('art/weapons/katana_validation.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
