from pathlib import Path
import json,math,hashlib
import numpy as np
R=Path(__file__).resolve().parents[1];W=R/'work/katana_contacts_v69';S=W/'stage';rows={};tests={}
for path in sorted((R/'src/main/resources/assets/metallurgia/models/item/weapons').glob('*/katana.json')):
 model=json.loads(path.read_text(encoding='utf8'));edges=set();points=[]
 def edge(a,b):
  a=tuple(round(float(v)/16-.5,7) for v in a[:2]);b=tuple(round(float(v)/16-.5,7) for v in b[:2])
  if a!=b:edges.add(tuple(sorted((a,b))))
 def face(v):
  points.extend(v)
  for a,b in zip(v,v[1:]+v[:1]):edge(a,b)
 for f in model.get('mesh_faces',[]):face(f['vertices'])
 for c in model.get('elements',[]):
  lo,hi=c['from'],c['to'];v=np.array([[lo[0] if not a else hi[0],lo[1] if not b else hi[1],lo[2] if not d else hi[2]] for a in range(2) for b in range(2) for d in range(2)],dtype=float)
  r=c.get('rotation')
  if r:
   o=np.asarray(r['origin']);rotations=[r] if 'axis' in r else [dict(axis=a,angle=r.get(a,0)) for a in ('x','y','z')]
   for rot in rotations:
    angle=math.radians(rot.get('angle',0));co,si=math.cos(angle),math.sin(angle)
    m={'x':[[1,0,0],[0,co,-si],[0,si,co]],'y':[[co,0,si],[0,1,0],[-si,0,co]],'z':[[co,-si,0],[si,co,0],[0,0,1]]}[rot['axis']]
    v=(v-o)@np.array(m).T
    if rot.get('rescale'):
     axes=[a for a in range(3) if a!='xyz'.index(rot['axis'])];v[:,axes]/=abs(co)
    v+=o
  for ids in ((0,1,3,2),(4,6,7,5),(0,4,5,1),(2,3,7,6),(0,2,6,4),(1,5,7,3)):face(v[list(ids)].tolist())
 mid=path.parent.name;rows[mid]=[[*a,*b] for a,b in sorted(edges)];p=np.array(points)/16-.5
 tests[mid]=dict(bounds=[p.min(axis=0).tolist(),p.max(axis=0).tolist()],scale=model['display']['thirdperson_righthand']['scale'][0],edges=rows[mid])
dest=S/'src/main/resources/assets/metallurgia/katana_contacts_v69.json';dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(json.dumps(rows,separators=(',',':')),encoding='utf8');(W/'katana-fixtures.json').write_text(json.dumps(tests,separators=(',',':')),encoding='utf8')
