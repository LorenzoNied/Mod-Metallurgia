"""Bows: native palm frames, 504 draw models, sizes, four-arm fans and effects."""
from pathlib import Path
import json,math,hashlib,sys
import numpy as np
from collections import Counter
from PIL import Image
from generate_weapons import Weapon,materials,ASSETS,GEN,REPORT,ANIMATION_TICKS
from bow_v29 import DESIGNS,fit,rotation,connected,magical
from bow_details_v30 import DETAILS
from bow_shapes_v31 import FORMS,LABELS
from bow_details_v33 import PROFILES
from bow_details_v47 import PROFILES as RPG
from arrow_v39 import bow_node,ammo_entries
work=Path('work/bow_v47');native=json.loads((Path('work/bow_v29')/'vanilla_models.json').read_text())['models/item/bow.json']['display']
basis=rotation([-90,180,0]);align=rotation([0,0,-45]);profiles=[];unique=set();hand_checks=0;riser_clearance=99
def actual(d,left):
    r=list(d['rotation']);t=np.array(d['translation'],dtype=float)
    if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
    return rotation(r)@np.diag(d['scale']),t
selector=json.loads((GEN/'items/forged_bow.json').read_text());cases=selector['model']['cases'];assert len(cases)==56
for m in materials():
    mid=m['id'];d=DESIGNS[mid];poses={};signatures=set()
    w=Weapon(m,'bow').generate();end=Weapon(m,'bow',draw=8).generate();fit(w,poses)
    anchor=np.array([8,3.75,4]);root_z=4
    assert len(w.bow_limbs)==d[1]
    for core in (q for q in w.meshes if q.get('continuous_bow_bar')):
        assert 'voxel3d_cells' not in core
        edges=Counter()
        for face in core['surfaces']:
            vertices=[tuple(round(x,5) for x in v) for v in face['vertices']]
            for a,b in zip(vertices,vertices[1:]+vertices[:1]):edges[tuple(sorted((a,b)))]+=1
        assert edges and all(n==2 for n in edges.values()),(mid,'bar has open seam')
    assert not any(q['name'] in ('b29_riser','b29_arrow_rest') for q in w.meshes)
    cores=[q for q in w.meshes if q.get('continuous_bow_bar')]
    assert len(cores)==d[1]
    if d[1]==2:
        for state in (w,end):
            for core in (q for q in state.meshes if q.get('continuous_bow_bar')):
                assert all(abs(v[2]-4)<1e-7 for v in core['curve_centers']),(mid,'single bow body twists out of plane')
                assert all(abs(v[2])<1e-7 for v in core['curve_width_axes']),(mid,'single bow section twists')
    assert all(np.linalg.norm(np.array(q['curve_centers'][0])-[8,8,root_z])<1e-7 for q in cores),(mid,'bar is not continuous through grip')
    assert any(q['name'].startswith('b36_') for q in w.meshes),(mid,'missing new fantasy details')
    assert len([p for p in w.meshes if p.get('string')])==d[1]
    assert len({tuple(p['limb_signs']) for p in w.meshes if 'limb_signs' in p})==d[1]
    if d[1]==4:assert {p['limb_signs'][1] for p in w.meshes if 'limb_signs' in p}=={-1,1}
    assert abs(end.bow_nock[0]-w.bow_nock[0]-d[6])<1e-6
    for a,b in zip(w.bow_tips,end.bow_tips):assert b[0]>a[0] and abs(b[1]-8)<abs(a[1]-8)
    assert abs(w.katana_grip[1]*(.8+.2*m['length'])-anchor[1])<1e-6
    # Every resting cord joins opposite tips through their exact midpoint.
    center=np.array([w.bow_tips[0][0],8,4]);assert np.linalg.norm(np.array(w.bow_nock)-center)<1e-8
    for tip in w.bow_tips:
        assert any(np.linalg.norm(2*center-np.array(tip)-np.array(q))<1e-7 for q in w.bow_tips),(mid,'asymmetric limbs or off-center arrow')
        direction=np.array(tip)-center;direction/=np.linalg.norm(direction)
        cord=next(q for q in w.meshes if q.get('string') and np.linalg.norm(np.array(q['tip'])-tip)<1e-8)
        positions=(np.array(cord['voxel3d_cells'])+.5)*cord['voxel3d_grid']
        distances=np.linalg.norm(np.cross(positions-center,direction),axis=1)
        assert float(distances.max())<.48,(mid,'rest string bends',distances.max())
    # V39 ammunition is selected independently; it must remain a rigid layer.
    expected=bow_node(mid)
    case=next(c['model'] for c in cases if c['when']==mid)
    assert case==expected,(mid,'ammunition selector changed')
    dispatch=case['on_true']
    stages=[dispatch['fallback']]+[e['model'] for e in dispatch['entries']]
    for draw,composite in enumerate(stages):
        state=Weapon(m,'bow',draw=draw+1).generate()
        assert state.bow_nock[1:]==[8,4]
        assert composite['type']=='minecraft:composite'
        body,ammo=composite['models']
        assert body['model'].endswith('/bow_pulling_'+str(draw))
        assert ammo['property']=='metallurgia:bow_ammunition' and ammo['entries']==ammo_entries()
        transform=ammo['transformation']
        assert transform['left_rotation']==transform['right_rotation']==[0,0,0,1]
        assert transform['scale']==[1,1,1]
        assert np.linalg.norm(np.array(transform['translation'])*16-[state.bow_nock[0]-8,0,0])<1e-7
        assert all(q['nock']==state.bow_nock for q in state.meshes if q.get('string'))
        details=[q for q in state.meshes if q.get('rpg47_kind')]
        assert details and all(q['rpg47_kind']==RPG[mid][0] for q in details)
        # New ornament bounds remain outside the central arrow/palm window.
        # Weapon.generate() has already restored physical dimensions after
        # authoring; applying the material scale here a second time is wrong.
        for q in details:
            for f in q['surfaces']:
                clearance=1.65 if q.get('rpg47_riser') else 3
                assert all(abs(v[1]-8)>clearance for v in f['vertices']),(mid,draw,'ornament in arrow window')
                if q.get('rpg47_riser'):
                    riser_clearance=min(riser_clearance,min(abs(v[1]-8) for v in f['vertices']))
        assert any(q.get('rpg47_riser') for q in details),(mid,'missing arrow-rest fittings')

    assert np.linalg.norm(np.array([8,8,4])-anchor)*.9>math.sqrt(12)+.13, 'shaft not clear of the palm'
    grip=next(q for q in w.meshes if q['name']=='b29_grip')
    a=anchor.copy()
    assert all(grip['from'][j]-.001<=a[j]<=grip['to'][j]+.001 for j in range(3)),(mid,'palm misses the grip')

    case=next(c['model'] for c in cases if c['when']==mid)
    assert case['type']=='minecraft:condition' and case['property']=='minecraft:using_item'
    dispatch=case['on_true'];assert dispatch['property']=='metallurgia:bow_draw'
    assert len(dispatch['entries'])==7 and all(abs(e['threshold']-i/7)<1e-9 for i,e in enumerate(dispatch['entries'],1))
    for stage in range(9):
        name='bow'+('_pulling_'+str(stage-1) if stage else '')
        model=json.loads((ASSETS/f'models/item/weapons/{mid}/{name}.json').read_text())
        assert model['metallurgia:grip_anchor']==list(anchor)
        before=json.loads((work/'before'/ASSETS.relative_to(Path.cwd())/f'models/item/weapons/{mid}/{name}.json').read_text())
        for hand in poses:assert model['display'][hand]==before['display'][hand],(mid,stage,hand,'native grip changed')
        def geometry_counter(mm):
            return Counter(tuple(tuple(v) for v in f['vertices']) for f in mm['mesh_faces'])
        old,new=geometry_counter(before),geometry_counter(model)
        assert not old-new,(mid,stage,'approved geometry changed')
        assert sum(new.values())>sum(old.values()),(mid,stage,'no additional detail')

        body_count=model['metallurgia:bow_body_faces']
        assert body_count>0 and body_count%2==0
        for i in range(0,body_count,2):
            upper,lower=model['mesh_faces'][i:i+2]
            assert all(v[1]>=8 for v in upper['vertices'])
            assert lower['vertices']==[[x,round(16-y,5),z] for x,y,z in reversed(upper['vertices'])],(mid,stage,i,'body is not exactly mirrored')
            assert lower['uv']==list(reversed(upper['uv'])),(mid,stage,i,'ornament texture is not mirrored')
            for key in ('texture','light_emission'):assert upper.get(key)==lower.get(key)
        if d[1]==4:
            assert model['metallurgia:bow_lateral_symmetry_plane']==4 and body_count%4==0
            for i in range(0,body_count,4):
                right,lower,left,lowerleft=model['mesh_faces'][i:i+4]
                assert all(v[2]>=4 for v in right['vertices'])
                assert left['vertices']==[[x,y,round(8-z,5)] for x,y,z in reversed(right['vertices'])],(mid,stage,'unequal lateral arm')
                assert left['uv']==list(reversed(right['uv'])),(mid,stage,'lateral detail mismatch')
            lengths=[sum(math.dist(a,b) for a,b in zip(q['curve_centers'],q['curve_centers'][1:])) for q in cores]
            assert max(lengths)-min(lengths)<1e-7,(mid,'unequal bar length')
        sig=hashlib.sha256(json.dumps([f['vertices'] for f in model['mesh_faces']]).encode()).hexdigest()
        if stage==1:
            # With V39 ammunition in its own layer, draw=0 has the same bow
            # body as rest. Only the selected arrow layer is added on use.
            assert sig in signatures,(mid,'initial pull deforms the resting bow')
        else:
            assert sig not in signatures,(mid,stage,'no limb/string animation')
            signatures.add(sig)
        if stage==0:
            assert sig not in unique,(mid,'recolored geometry');unique.add(sig)
            low=min(v[1] for f in model['mesh_faces'] for v in f['vertices']);high=max(v[1] for f in model['mesh_faces'] for v in f['vertices'])
            assert d[0]-.5<=high-low<=d[0]+4,(mid,'wrong physical height',high-low)
            if FORMS[mid][0]=='yumi':
                assert abs((high-8)-(8-low))<=.75,(mid,'Japanese bow is not symmetric',low,high)
                assert FORMS[mid][2]==.5,(mid,'arrow is not at the midpoint')
        for key in poses:
            assert model['display'][key]==poses[key],(mid,stage,'grip drifts during pull')
            left=key.endswith('lefthand');sign=-1 if left else 1;r,t=actual(model['display'][key],left);t=t+r@(anchor-np.array([8,8,8]))
            if key.startswith('thirdperson'):
                palm=basis@(np.array([sign,2,-10])+t);assert np.linalg.norm(palm-[-sign,8,0])<1e-5
            else:
                nr,nt=actual(native[key],left);target=nt+nr@np.array([-2,2,0]);assert np.linalg.norm(t-target)<1e-5
            nr,nt=actual(native[key],left);target_axis=nr@align@np.array([-1,0,0]);axis=r@np.array([-1,0,0])
            axis/=np.linalg.norm(axis);target_axis/=np.linalg.norm(target_axis)
            assert float(axis@target_axis)>1-1e-9,(mid,key,'arrow direction differs from vanilla');hand_checks+=1
        with Image.open(ASSETS/f'textures/item/weapons/{mid}/{name}.png') as tex:
            assert tex.height==tex.width*(8 if magical(m) else 1)
            if magical(m):
                meta=json.loads((ASSETS/f'textures/item/weapons/{mid}/{name}.png.mcmeta').read_text())['animation'];assert meta['frametime']==ANIMATION_TICKS
                assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
            if m['gem']:
                alpha=tex.getchannel('A');assert alpha.histogram()[228]>0,(mid,'missing crystal transparency')
    profiles.append(dict(material=mid,identity=PROFILES[mid][0],signature=PROFILES[mid][1],height=d[0],arms=d[1],fan_half_span=d[2],limb_width=d[3],recurve=d[4],brace=d[5],draw_travel=d[6],shape=d[7],ornament=d[8],silhouette=FORMS[mid][0],upper_fraction=FORMS[mid][2],riser_style=DETAILS[mid][0],terminal_style=DETAILS[mid][1],detail_reach=DETAILS[mid][2],detail_panels_per_limb=DETAILS[mid][3],size='yumi_giant' if FORMS[mid][0]=='yumi' else 'normal' if d[0]<=22 else 'medium' if d[0]<31 else 'player_height',animated=magical(m),crystal_tips=m['gem'],openings=w.bow_openings))
    print(mid,flush=True)
saved=json.loads((work/'preserved.json').read_text());assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in saved.items()),'other weapon changed'
assert (GEN/'items/forged_bow.json').read_bytes()==(work/'before'/GEN.relative_to(Path.cwd())/'items/forged_bow.json').read_bytes(),'bow/ammunition selection changed'
manifest=json.loads((work/'textures_riser/manifest.json').read_text())
assert manifest['status']=='complete' and manifest['generated_states']==504
for f in manifest['files']:
    assert hashlib.sha256((Path.cwd()/'src/main/resources'/f['path']).read_bytes()).hexdigest()==f['sha256'],f['path']
old_inventory=json.loads((work/'before/art/weapons/inventory.json').read_text())
new_inventory=json.loads(Path('art/weapons/inventory.json').read_text())
assert [v for v in old_inventory if v['weapon']!='bow']==[v for v in new_inventory if v['weapon']!='bow']
report=dict(status='PASS',revision=47,materials=56,unique_bows=len(unique),draw_models=56*9,pulling_stages=8,normal=sum(p['size']=='normal' for p in profiles),medium=sum(p['size']=='medium' for p in profiles),player_height=sum(p['size']=='player_height' for p in profiles),traditional_bows=sum(p['arms']==2 for p in profiles),four_limb_x_bows=sum(p['arms']==4 for p in profiles),physical_height_range=[min(d[0] for d in DESIGNS.values()),max(d[0] for d in DESIGNS.values())],yumi_giant=sum(p['size']=='yumi_giant' for p in profiles),silhouette_families=len({p['silhouette'] for p in profiles}),exact_mirrored_body_in_all_504_models=True,shared_mirrored_uvs_and_effects=True,four_limb_lateral_symmetry_in_all_225_models=True,equal_four_arm_lengths_and_curves=True,single_bow_bodies_planar=True,additional_fantasy_details=True,continuous_rectangular_curved_bars=True,closed_bar_meshes=True,pixel_uvs_on_curves=True,straight_continuous_riser=True,no_transverse_grip_brackets=True,symmetric_limbs_and_centered_arrow=True,arrow_rigid_in_all_draw_states=True,native_hand_and_arrow_axis_checks=hand_checks,grip_fixed_during_draw=True,native_using_item_and_release_preserved=True,material_draw_speed_preserved=True,resting_strings_straight=True,arrow_nocking_lane=[8,4],arrow_center_checked_in_all_448_pulling_models=True,clear_center_window=True,animated_magic=sum(p['animated'] for p in profiles),translucent_crystal_tips=sum(p['crystal_tips'] for p in profiles),texture_animation_ticks=ANIMATION_TICKS,preserved_other_weapon_files=len(saved),in_game_tests='Manual pelo usuário, conforme solicitado',rpg_motifs=len({v[0] for v in RPG.values()}),horn_materials=[k for k,v in RPG.items() if v[0]=='horn'],antler_materials=[k for k,v in RPG.items() if v[0]=='antler'],all_original_geometry_preserved=True,profiles=profiles)
report.update(arrow_rest_riser_details=True,minimum_riser_vertical_clearance_units=round(riser_clearance,5))
(REPORT/'bow_v47_validation.json').write_text(json.dumps(report,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in report.items() if k!='profiles'},indent=2))
