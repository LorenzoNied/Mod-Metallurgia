"""Check unique shield art, native handle coordinates and idle/blocking dispatch."""
from pathlib import Path
import json,hashlib,zipfile,math
import numpy as np
from PIL import Image
from generate_weapons import ASSETS,GEN,REPORT,Weapon,materials,ANIMATION_TICKS
from shield_v37 import DESIGNS,GRIP,SIZE_CLASS
from greatsword_v9 import magical
from bow_v29 import rotation

work=Path('work/shield_v38')
with zipfile.ZipFile(r'C:/Users/Lorenzo/.gradle/caches/fabric-loom/26.3/minecraft-client.jar') as z:
    native={state:json.loads(z.read('assets/minecraft/models/item/shield'+suffix+'.json'))['display']
            for state,suffix in (('idle',''),('blocking','_blocking'))}
    native_condition=json.loads(z.read('assets/minecraft/items/shield.json'))['model']
assert native_condition['transformation']['scale']==[1,-1,-1]
selector=json.loads((GEN/'items/forged_shield.json').read_text())['model']
assert selector['component']=='metallurgia:cast_metal' and len(selector['cases'])==56
assert selector['fallback']==next(x['model'] for x in selector['cases'] if x['when']=='iron')
profiles=[];signatures=set();pose_checks=0;emissive=translucent=0;maximum_palm_error=0;hand_checks=0
from collections import Counter
from weapon_mesh import Polygon
basis=rotation([-90,180,0])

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
    # Continuous faceted panels replace voxel staircases, while their textures
    # remain physically pixelated. Check a closed shell and a connected outline.
    assert body.get('faceted_shield_plate') and 'voxel_cells' not in body
    boundary=body['shield_boundary'];poly=Polygon(boundary[0],boundary[1:])
    assert poly.is_valid and poly.geom_type=='Polygon' and not poly.interiors
    assert poly.area>40
    diagonal=0
    for part in (q for q in w.meshes if q.get('faceted_shield_plate')):
        edges=Counter()
        for face in part['surfaces']:
            vs=[tuple(round(x,5) for x in v) for v in face['vertices']]
            for a,b in zip(vs,vs[1:]+vs[:1]):edges[tuple(sorted((a,b)))]+=1
            if face['side']=='edge':
                a,b=vs[:2]
                diagonal+=abs(a[0]-b[0])>1e-5 and abs(a[1]-b[1])>1e-5
        assert edges and all(n==2 for n in edges.values()),(mid,part['name'],'open shell')
    assert diagonal>0
    low,high=body['from'][1],body['to'][1]
    cls=SIZE_CLASS[mid]
    assert (high-low<15.5 if cls=='small_parry' else high-low>27 if cls=='large' else 16<high-low<24)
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
            assert display['rotation']==vanilla['rotation'] and display['scale']==vanilla['scale']
            if context.startswith('thirdperson'):
                sign=-1 if context.endswith('lefthand') else 1
                hand=basis@(np.array([sign,2,-10])+transformed(display,np.array(GRIP)-8,sign<0))
                error=float(np.linalg.norm(hand-[-sign,8,0]));maximum_palm_error=max(maximum_palm_error,error)
                assert error<2e-6,(mid,state,context,'handle misses palm',hand)
                hand_checks+=1
                continue
            # Native ShieldModel's handle center is (0,0,2); its item applies
            # scale(1,-1,-1). Our ordinary mesh already includes that flip.
            for local in ((0,-3,2),(0,0,2),(0,3,2),(-.75,0,1.25),(.75,0,2.75),(0,0,-1.5)):
                final=np.array(local)*[1,-1,-1]
                vertex=final+8
                expected=transformed(vanilla,final-8,context.endswith('lefthand'))
                actual=transformed(display,vertex-8,context.endswith('lefthand'))
                assert np.max(np.abs(actual-expected))<2e-6,(mid,state,context,actual,expected)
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
    profiles.append(dict(material=mid,size_class=SIZE_CLASS[mid],actual_panel_height=round(high-low,3),outline=DESIGNS[mid][0],width=DESIGNS[mid][1],height=DESIGNS[mid][2],
                         heraldry=DESIGNS[mid][3],periphery=DESIGNS[mid][4],title=DESIGNS[mid][5],parts=len(w.meshes),
                         mesh_faces=len(idle['mesh_faces']),frames=frames))
    print(mid,flush=True)
saved=json.loads((work/'preserved_files.json').read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'other weapon family changed'
report=dict(status='PASS',revision=38,materials=56,unique_shields=len(signatures),idle_and_blocking_models=112,
            shield_outline_families=len({x['outline'] for x in profiles}),heraldic_motifs=len({x['heraldry'] for x in profiles}),
            native_handle_anchor=GRIP,native_idle_and_blocking_rotations=True,first_person_origin_correspondences=pose_checks,
            third_person_palm_checks=hand_checks,maximum_palm_error=maximum_palm_error,
            compensates_special_renderer_origin=True,closed_faceted_panels=True,
            size_classes=dict(Counter(SIZE_CLASS.values())),
            using_item_dispatch_in_all_56_materials=True,connected_protective_panels=True,pixel_textures=True,
            matching_pbr_maps=True,animated_magic=emissive,translucent_crystal=translucent,texture_animation_ticks=ANIMATION_TICKS,
            preserved_other_weapon_files=len(saved),preserves_bows_v36=True,
            in_game_tests='Manual pelo usuário, conforme solicitado',profiles=profiles)
(REPORT/'shield_v38_validation.json').write_text(json.dumps(report,indent=2,ensure_ascii=False),encoding='utf8')
print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
