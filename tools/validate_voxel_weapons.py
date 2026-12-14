"""Check the V5 design constraints before baking: square edges and solid blades."""
from pathlib import Path
import json
from generate_weapons import Weapon, materials

ROOT=Path(__file__).resolve().parents[1]
inventory=json.loads((ROOT/'art/weapons/inventory.json').read_text(encoding='utf8'))
kinds=sorted({e['weapon'] for e in inventory}-{'shield'})
count=holes=faces=0
for mat in materials():
    for kind in kinds:
        if kind=='scepter' and not mat['legendary']:continue
        weapon=Weapon(mat,kind).generate();count+=1
        for part in weapon.boxes:
            if part['name']=='v5_grip':
                assert part['to'][0]-part['from'][0]<=1.5,(mat['id'],kind,'wide grip')
                assert part['to'][2]-part['from'][2]<=1.01,(mat['id'],kind,'deep grip')
        for part in weapon.meshes:
            holes+=part['cutouts'];faces+=len(part['surfaces'])
            for face in part['surfaces']:
                vertices=face['vertices']
                for a,b in zip(vertices,vertices[1:]+vertices[:1]):
                    assert sum(abs(a[i]-b[i])>1e-5 for i in range(3))<=1,(mat['id'],kind,part['name'],'diagonal/beveled face')
            if kind=='trident' and 'trident_spec' in part:
                cells=set().union(*(set(map(tuple,p['voxel_cells'])) for p in weapon.meshes if p.get('trident_spec',{}).get('tine')==part['trident_spec']['tine']))
            elif kind in ('greatsword','longsword','rapier','dagger','stiletto','pike','halberd','glaive','scythe') and kind+'_spec' in part:
                # Crystal edge/core are complementary material partitions. A
                # single partition may have islands; their union is the blade.
                cells=set().union(*(set(map(tuple,p['voxel_cells'])) for p in weapon.meshes if kind+'_spec' in p))
            else:cells=set(map(tuple,part['voxel_cells']))
            reached={min(cells)};stack=list(reached)
            while stack:
                x,y=stack.pop()
                for n in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                    if n in cells and n not in reached:reached.add(n);stack.append(n)
            assert reached==cells,(mat['id'],kind,part['name'],'disconnected voxel islands')
assert count==sum(e['weapon']!='shield' for e in inventory),count
report=dict(status='PASS',appearances=count,materials=56,weapon_families=len(kinds),
            orthogonal_mesh_faces=faces,real_glyphs_and_slots=holes,
            max_grip_width=1.5,max_grip_depth=1.01,connected_blades=True)
(ROOT/'art/weapons/voxel_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8')
print(json.dumps(report,indent=2))
