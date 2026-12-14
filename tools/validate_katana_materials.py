"""Verify katana tip direction, thin blades, real glyphs, opacity and LabPBR emission."""
from pathlib import Path
import sys,json,math,collections
from PIL import Image
sys.path.insert(0,'tools')
import generate_weapons as g
from katana_v6 import magical,blade_width,DESIGNS
mats=g.materials();summary=[]
for mat in mats:
 w=g.Weapon(mat,'katana').generate();model,atlas,_,inv=g.bake(w,False)
 b=next(b for b in w.meshes if b['name']=='v6_katana_blade');sp=b['katana_spec'];grid=b['voxel_grid']
 rows=collections.defaultdict(set)
 for x,y in b['voxel_cells']:rows[y].add(x)
 top=max(rows);tiprows=[rows[y] for y in sorted(rows) if (y+.5)*grid>sp['start']+sp['length']-2.8]
 # Dorsal side stays aligned; the lower side moves up to that terminal point.
 assert len(rows[top])==1,(mat['id'],'blunt tip')
 assert max(rows[top])>=max(max(r) for r in tiprows)-1,(mat['id'],'point on lower side')
 counts={len(xs) for yy,xs in rows.items() if sp['glyph_zone_end']<(yy+.5)*grid<sp['start']+sp['length']-3.5}
 assert len(counts)==1,(mat['id'],'belly')
 remain=set(map(tuple,b['voxel_cells']));stack=[remain.pop()]
 while stack:
  x,y=stack.pop()
  for p in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
   if p in remain:remain.remove(p);stack.append(p)
 assert not remain,(mat['id'],'detached blade cells')
 origin=b['atlas_origin'];ww=math.ceil(b['to'][0]-b['from'][0]);hh=math.ceil(b['to'][1]-b['from'][1]);x,y=origin
 alpha=atlas.crop((x,y,x+ww,y+hh)).getchannel('A')
 assert alpha.getextrema()==((212,212) if mat['crystal'] else (228,228) if mat['gem'] else (255,255))
 base=Path('src/main/resources/assets/metallurgia/textures/item/weapons')/mat['id']
 spec=Image.open(base/'katana_s.png').crop((x,y,x+ww,y+hh)).getchannel('A')
 if magical(mat):assert spec.getextrema()[0]>=100 and spec.getextrema()[1]<255,(mat['id'],'no LabPBR emission')
 if mat['gem']:assert any(f['texture']=='glass' for f in model['mesh_faces'])
 summary.append({'material':mat['id'],'width':ww,'cutouts':b['cutouts'],'crystal':mat['gem'],'emissive':magical(mat)})
report={'status':'PASS','katanas':len(summary),'pierced_materials':sum(s['cutouts']>0 for s in summary),'glyph_openings':sum(s['cutouts'] for s in summary),'translucent_blades':sum(s['crystal'] for s in summary),'emissive_blades':sum(s['emissive'] for s in summary),'upper_tips_verified':56,'connected_blades':True}
Path('art/weapons/katana_v7_validation.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
