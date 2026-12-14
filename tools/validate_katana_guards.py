"""Verify individual tsuba geometry, socket/palm clearance and revision scope."""
from pathlib import Path
import hashlib,json
from generate_weapons import ROOT,Weapon,materials
from katana_guards_v8 import BLUEPRINTS,cells

snapshot=ROOT/'work/katana_v8/core.before.json'
files=ROOT/'work/katana_v8/preserved_files.json'
before=json.loads(snapshot.read_text()) if snapshot.is_file() else None
saved=json.loads(files.read_text()) if files.is_file() else None
signatures=set();checked=0;preserved=0
for mat in materials():
    w=Weapon(mat,'katana').generate()
    if before:
        core={'boxes':[b for b in w.boxes if not b['name'].startswith(('v6_tsuba','v6_guard_v8_'))],
              'meshes':w.meshes,'grip':w.katana_grip}
        assert json.loads(json.dumps(core))==before[mat['id']],(mat['id'],'non-guard change')
        preserved+=1
    if mat['id'] not in BLUEPRINTS:continue
    sx=.8+.2*mat['width'];sy=.8+.2*mat['length'];y=(w.katana_grip[1]+2.15)*sy
    pattern=cells(mat['id']);signature=tuple(sorted(pattern))
    assert signature not in signatures,(mat['id'],'duplicate silhouette')
    signatures.add(signature)
    guards=[b for b in w.boxes if b['name'].startswith('v6_guard_v8_')]
    actual=set()
    for b in guards:
        assert b['from'][1]>w.katana_grip[1]*sy+1.3,(mat['id'],'palm collision')
        assert b['to'][1]-b['from'][1]<=.65
        if abs(b['from'][1]-y)<.001:
            left=round(((b['from'][0]-8)/sx+.25)/.5)
            count=round((b['to'][0]-b['from'][0])/sx/.5)
            z=round(((b['from'][2]+b['to'][2])/2-8)/.5)
            actual.update((x,z) for x in range(left,left+count))
    assert actual==set(pattern),(mat['id'],'exported guard does not match blueprint')
    assert all(not(abs(x)<2 and abs(z)<2) for x,z in actual),(mat['id'],'blocked socket')
    checked+=1
if saved:
    for name,digest in saved.items():
        assert hashlib.sha256((ROOT/name).read_bytes()).hexdigest()==digest,name
assert checked==34
report={'status':'PASS','unique_ornate_guards':checked,'common_materials_unchanged':56-checked,
        'blades_handles_grip_preserved':preserved if before else 'baseline not available',
        'preserved_files_verified':len(saved) if saved else 'baseline not available',
        'all_guard_outlines_distinct':True,'blueprints_match_actual_geometry':True,
        'tang_bore_clear':True,'hand_clearance_verified':True}
(ROOT/'art/weapons/katana_guard_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8')
print(json.dumps(report,indent=2))
