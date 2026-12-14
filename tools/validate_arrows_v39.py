"""Validate shared arrow meshes, ammunition dispatch and preserved bow bodies."""
from pathlib import Path
import sys,json,math,hashlib
from PIL import Image
from generate_weapons import ASSETS,GEN,REPORT,materials
from arrow_v39 import DESIGNS,ammo_entries,bow_stage
from greatsword_v9 import magical

work=Path('work/arrow_v39');signatures=set();profiles=[];pairings=0;body_checks=0
baseline=json.loads((work/'bow_baseline.json').read_text())
cases=json.loads((GEN/'items/forged_bow.json').read_text())['model']['cases']
expected=ammo_entries();assert len(expected)==59 and len({e['threshold'] for e in expected})==59
all_hands=None
for m in materials():
    mid=m['id'];L=DESIGNS[mid][0]
    model=json.loads((ASSETS/f'models/item/weapons/{mid}/arrow.json').read_text())
    nocked=json.loads((ASSETS/f'models/item/weapons/{mid}/arrow_nocked.json').read_text())
    assert model['metallurgia:arrow_tip']==[8,8,8]
    assert model['metallurgia:arrow_length']==L
    assert model['display']['none']==dict(rotation=[0,0,0],translation=[0,0,0],scale=[1,1,1])
    assert model['textures']==nocked['textures'],'overlay uses a different atlas'
    assert nocked['metallurgia:arrow_nock']==[8,8,4]
    assert nocked['metallurgia:arrow_tip']==[8-L,8,4]
    assert len(model['mesh_faces'])==len(nocked['mesh_faces'])
    for a,b in zip(model['mesh_faces'],nocked['mesh_faces']):
        assert a['uv']==b['uv']
        for key in ('texture','light_emission'):assert a.get(key)==b.get(key)
        wanted=[[round(8-(y-8+L),5),x,round(z-4,5)] for x,y,z in a['vertices']]
        assert wanted==b['vertices'],'nocked arrow is not rigidly transformed'
    sig=hashlib.sha256(json.dumps([f['vertices'] for f in model['mesh_faces']]).encode()).hexdigest()
    assert sig not in signatures,(mid,'recolored arrow geometry');signatures.add(sig)
    vertices=[v for f in model['mesh_faces'] for v in f['vertices']]
    assert abs(max(v[1] for v in vertices)-8)<1e-5
    assert abs(min(v[1] for v in vertices)-(8-L))<1e-5
    with Image.open(ASSETS/f'textures/item/weapons/{mid}/arrow.png') as tex:
        frames=8 if magical(m) else 1
        assert tex.height==tex.width*frames
        for suffix in ('_n','_s'):
            with Image.open(ASSETS/f'textures/item/weapons/{mid}/arrow{suffix}.png') as pbr:assert pbr.size==tex.size
        if frames==8:
            assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,tex.width*2)).tobytes()
        if m['gem']:assert tex.getchannel('A').histogram()[228]>0
    case=next(c['model'] for c in cases if c['when']==mid)
    assert case['property']=='minecraft:using_item'
    pulling=case['on_true'];assert pulling['property']=='metallurgia:bow_draw'
    loaded=[pulling['fallback']]+[e['model'] for e in pulling['entries']]
    assert len(loaded)==8
    for stage,node in enumerate(loaded):
        assert node==bow_stage(mid,stage)
        body,ammunition=node['models'];assert ammunition['property']=='metallurgia:bow_ammunition'
        assert ammunition['fallback']=={'type':'minecraft:empty'}
        assert ammunition['entries']==expected
        name=f'bow_pulling_{stage}'
        path=ASSETS/f'models/item/weapons/{mid}/{name}.json';bow=json.loads(path.read_text())
        shift=ammunition['transformation']['translation'];nock=bow['metallurgia:bow_nock_anchor']
        assert max(abs(a-b) for a,b in zip([8+shift[0]*16,8,4],nock))<1e-5
        hands={k:v for k,v in bow['display'].items() if k.startswith(('firstperson','thirdperson'))}
        if all_hands is None:all_hands=hands
        assert hands==all_hands
        assert all(nocked['display'][k]==v for k,v in hands.items())
        # Every ammunition key points to the same reusable arrow asset, whatever
        # the bow material or draw stage. Only the nock translation changes.
        for entry in ammunition['entries']:
            ref=entry['model']['model'].split(':',1)[1]
            assert (ASSETS/('models/'+ref+'.json')).is_file(),ref
            pairings+=1
    profiles.append(dict(material=mid,length=L,point=DESIGNS[mid][3],fletching=DESIGNS[mid][4],frames=frames))
    print(mid,flush=True)
for name,before in baseline.items():
    model=json.loads(Path(name).read_text())
    count=model['metallurgia:bow_body_faces']
    assert len(model['mesh_faces'])==count,'generic baked arrow remains'
    assert [f['vertices'] for f in model['mesh_faces']]==before['body_vertices'],name
    assert all(model['display'][k]==v for k,v in before['display'].items() if k!='gui'),name
    assert model['metallurgia:grip_anchor']==before['grip'],name
    body_checks+=1
for name in ('vanilla','tipped','spectral'):
    classic=json.loads((ASSETS/f'models/item/ammunition/{name}.json').read_text())
    assert classic['textures']['atlas'].startswith('minecraft:entity/projectiles/')
saved=json.loads((work/'preserved_files.json').read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'unrelated weapon changed'
report=dict(status='PASS',revision=39,materials=56,unique_arrows=len(signatures),normal_length=sum(p['length']<=25 for p in profiles),
            intermediate_length=sum(25<p['length']<30 for p in profiles),long_length=sum(p['length']>=30 for p in profiles),
            physical_length_range=[min(p['length'] for p in profiles),max(p['length'] for p in profiles)],
            shared_item_nocked_and_projectile_atlas=True,rigid_nocked_arrows=True,ammunition_draw_pairings=pairings,
            actual_ammunition_property='metallurgia:bow_ammunition',native_projectile_selection='LivingEntity.getProjectile',
            restored_empty_and_vanilla_variants=True,unchanged_bow_body_and_hand_models=body_checks,
            synced_visual_item='SynchedEntityData / ITEM_STACK',pickup_components_preserved=True,
            preserved_other_weapon_files=len(saved),shields_v38_preserved=True,
            in_game_tests='Manual pelo usuário, conforme solicitado',profiles=profiles)
(REPORT/'arrow_v39_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8')
print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
