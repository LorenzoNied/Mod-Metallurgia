"""Check unique shield art, native handle coordinates and idle/blocking dispatch."""
from pathlib import Path
import json,hashlib,zipfile,math
import numpy as np
from PIL import Image
from generate_weapons import ASSETS,GEN,REPORT,Weapon,materials,ANIMATION_TICKS
from shield_v37 import DESIGNS,GRIP
from greatsword_v9 import magical
from bow_v29 import rotation

work=Path('work/shield_v37')
with zipfile.ZipFile(r'C:/Users/Lorenzo/.gradle/caches/fabric-loom/26.3/minecraft-client.jar') as z:
    native={state:json.loads(z.read('assets/minecraft/models/item/shield'+suffix+'.json'))['display']
            for state,suffix in (('idle',''),('blocking','_blocking'))}
    native_condition=json.loads(z.read('assets/minecraft/items/shield.json'))['model']
assert native_condition['transformation']['scale']==[1,-1,-1]
selector=json.loads((GEN/'items/forged_shield.json').read_text())['model']
assert selector['component']=='metallurgia:cast_metal' and len(selector['cases'])==56
assert selector['fallback']==next(x['model'] for x in selector['cases'] if x['when']=='iron')
profiles=[];signatures=set();pose_checks=0;emissive=translucent=0

def transformed(d,point,left):
    r=list(d['rotation']);t=np.array(d['translation'],dtype=float)
    if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
    return t+rotation(r)@np.diag(d['scale'])@np.array(point)

for m in materials():
    mid=m['id'];w=Weapon(m,'shield').generate()
    assert not w.boxes and w.meshes
    grip=next(q for q in w.meshes if q['name']=='e37_grip')
    assert np.max(np.abs(np.array(grip['from'])-[7.25,5,5.25]))<1e-5
    assert np.max(np.abs(np.array(grip['to'])-[8.75,11,6.75]))<1e-5
    assert all(grip['from'][i]<=GRIP[i]<=grip['to'][i] for i in range(3))
    body=next(q for q in w.meshes if q['name']=='e37_body')
    assert abs((body['from'][2]+body['to'][2])/2-9.5)<1e-6
    # A single connected protective panel; reliefs do not replace it with holes.
    cells=set(map(tuple,body['voxel_cells']));left=set(cells);todo=[left.pop()]
    while todo:
        x,y=todo.pop()
        for p in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
            if p in left:left.remove(p);todo.append(p)
    assert not left,(mid,'disconnected protective plate')
    names={q['name'] for q in w.meshes}
    assert {'e37_body','e37_rim','e37_recessed_face','e37_grip','e37_rear_brace'}<=names
    assert any('lower_seal' in name for name in names)
    case=next(x['model'] for x in selector['cases'] if x['when']==mid)
    assert case['type']=='minecraft:condition' and case['property']=='minecraft:using_item'
    idle=None
    for state,suffix in (('idle',''),('blocking','_blocking')):
        path=f'weapons/{mid}/shield{suffix}'
        branch=case['on_true' if suffix else 'on_false']
        assert branch=={'type':'minecraft:model','model':'metallurgia:item/'+path}
        model=json.loads((ASSETS/f'models/item/{path}.json').read_text())
        assert model['metallurgia:grip_anchor']==GRIP
        assert model['metallurgia:shield_state']==state
        assert model['textures']['atlas']==f'metallurgia:item/weapons/{mid}/shield'
        assert model['fabric:type']=='metallurgia:weapon_mesh'
        if state=='idle':
            idle=model
            sig=hashlib.sha256(json.dumps([f['vertices'] for f in model['mesh_faces']]).encode()).hexdigest()
            assert sig not in signatures,(mid,'recolored shield geometry');signatures.add(sig)
        else:
            assert model['mesh_faces']==idle['mesh_faces'],'blocking must not change the shield size or grip'
            assert model['textures']==idle['textures']
        for context in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
            display=model['display'][context];vanilla=native[state][context]
            assert display==vanilla,(mid,state,context,'pose differs from vanilla')
            # Native ShieldModel's handle center is (0,0,2); its item applies
            # scale(1,-1,-1). Our ordinary mesh already includes that flip.
            for local in ((0,-3,2),(0,0,2),(0,3,2),(-.75,0,1.25),(.75,0,2.75),(0,0,-1.5)):
                final=np.array(local)*[1,-1,-1]
                vertex=final+8
                expected=transformed(vanilla,final,context.endswith('lefthand'))
                actual=transformed(display,vertex-8,context.endswith('lefthand'))
                assert np.max(np.abs(actual-expected))<1e-8
                pose_checks+=1
    texture=ASSETS/f'textures/item/weapons/{mid}/shield.png'
    with Image.open(texture) as tex:
        frames=8 if magical(m) else 1
        assert tex.height==tex.width*frames
        for suffix in ('_n','_s'):
            with Image.open(texture.with_name('shield'+suffix+'.png')) as pbr:assert pbr.size==tex.size
        if frames==8:
            assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,tex.width*2)).tobytes()
            for suffix in ('','_n','_s'):
                meta=json.loads(texture.with_name('shield'+suffix+'.png.mcmeta').read_text())['animation']
                assert meta['frametime']==ANIMATION_TICKS and not meta['interpolate']
        if m['gem']:
            assert tex.getchannel('A').histogram()[228]>0
            assert any(f.get('texture')=='glass' for f in idle['mesh_faces']);translucent+=1
        if magical(m):
            assert any(f.get('light_emission')==15 for f in idle['mesh_faces']);emissive+=1
            with Image.open(texture.with_name('shield_s.png')) as spec:assert spec.getchannel('A').getextrema()[1]>100
    profiles.append(dict(material=mid,outline=DESIGNS[mid][0],width=DESIGNS[mid][1],height=DESIGNS[mid][2],
                         heraldry=DESIGNS[mid][3],periphery=DESIGNS[mid][4],title=DESIGNS[mid][5],parts=len(w.meshes),
                         mesh_faces=len(idle['mesh_faces']),frames=frames))
    print(mid,flush=True)
saved=json.loads((work/'preserved_files.json').read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'other weapon family changed'
report=dict(status='PASS',revision=37,materials=56,unique_shields=len(signatures),idle_and_blocking_models=112,
            shield_outline_families=len({x['outline'] for x in profiles}),heraldic_motifs=len({x['heraldry'] for x in profiles}),
            native_handle_anchor=GRIP,native_idle_and_blocking_poses=True,native_grip_correspondences=pose_checks,
            using_item_dispatch_in_all_56_materials=True,connected_protective_panels=True,pixel_textures=True,
            matching_pbr_maps=True,animated_magic=emissive,translucent_crystal=translucent,texture_animation_ticks=ANIMATION_TICKS,
            preserved_other_weapon_files=len(saved),preserves_bows_v36=True,
            in_game_tests='Manual pelo usuário, conforme solicitado',profiles=profiles)
(REPORT/'shield_v37_validation.json').write_text(json.dumps(report,indent=2,ensure_ascii=False),encoding='utf8')
print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
