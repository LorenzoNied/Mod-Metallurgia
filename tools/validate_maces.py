"""Native radial head, kanabo, hand anchor, opacity and resource validation."""
from pathlib import Path
import json,math,hashlib,zipfile
import numpy as np
from PIL import Image
from generate_weapons import Weapon,materials,bake,ASSETS,REPORT
from mace_v18 import DESIGNS,grip_center,magical

def matrix(rot):
    x,y,z=map(math.radians,rot);cx,sx=math.cos(x),math.sin(x);cy,sy=math.cos(y),math.sin(y);cz,sz=math.cos(z),math.sin(z)
    return np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
def apply(d,p,left):
    r=list(d['rotation']);t=np.array(d['translation'],dtype=float)
    if left:r[1]*=-1;r[2]*=-1;t[0]*=-1
    return t+matrix(r)@(np.array(d['scale'])*p)

jar=next(Path('.gradle/loom-cache').rglob('minecraft-merged-1b0498e74c-26.3.jar'))
with zipfile.ZipFile(jar) as z:vanilla=json.loads(z.read('assets/minecraft/models/item/handheld.json'))['display']
summary=[];shapes=set();maximum=0
for m in materials():
    mid=m['id'];d=DESIGNS[mid];shaft,height,radius,shape,sides,pattern,kind,rows=d[:8]
    w=Weapon(m,'flanged_mace').generate();model,tex,_,inv=bake(w,False)
    assert model==json.loads((ASSETS/f'models/item/weapons/{mid}/flanged_mace.json').read_text(encoding='utf8')),(mid,'stale export')
    sx=.8+.2*m['width'];sy=.8+.2*m['length'];head=[b for b in w.boxes if b['name'].startswith(('m18_head','m18_fin','m18_stud','m18_crown'))]
    assert 11<=shaft<=18 and 8<=height<=25 and sides in (4,8)
    assert all('rotation' not in b and all(-16<=q<=32 for k in ('from','to') for q in b[k]) for b in w.boxes),(mid,'native coordinate or rotation')
    signature=sorted(tuple(round(v,4) for k in ('from','to') for v in ((b[k][0]-8-w.shift[0])/sx,(b[k][1]-w.shift[1])/sy-shaft/sy,b[k][2]-8-w.shift[2])) for b in head)
    sig=hashlib.sha256(json.dumps(signature).encode()).hexdigest();assert sig not in shapes,(mid,'duplicate normalized head');shapes.add(sig)
    width=max(b['to'][0] for b in head)-min(b['from'][0] for b in head);depth=max(b['to'][2] for b in head)-min(b['from'][2] for b in head)
    assert depth>width*.60 and depth>3,(mid,'flat striking head')
    if kind=='mace':assert any(b['name']=='m18_fin_x' for b in head) and any(b['name']=='m18_fin_z' for b in head)
    else:assert rows>=4 and any(b['name']=='m18_stud_tip' for b in head) and height>=19
    grip=next(b for b in w.boxes if b['name']=='m18_grip');g=grip_center(m)
    assert grip['to'][0]-grip['from'][0]<=1.5 and grip['to'][2]-grip['from'][2]<=1.01
    p=np.array([8+w.shift[0],g*sy+w.shift[1],8+w.shift[2]])-8
    for view in ('firstperson','thirdperson'):
        for hand in ('righthand','lefthand'):
            key=view+'_'+hand;left=hand=='lefthand';err=float(np.linalg.norm(apply(model['display'][key],p,left)-apply(vanilla[key],np.array([-4.5,-4.5,0]),left)))
            assert err<.0001,(mid,key,err);maximum=max(maximum,err)
    lo=np.array([8-2*sx+w.shift[0],g*sy-1.4*sy+w.shift[1],6+w.shift[2]]);hi=np.array([8+2*sx+w.shift[0],g*sy+1.4*sy+w.shift[1],10+w.shift[2]])
    for b in w.boxes:
        if b['name'] in ('m18_grip','m18_shaft'):continue
        assert not np.all(np.minimum(b['to'],hi)-np.maximum(b['from'],lo)>.001),(mid,b['name'],'obstructed hand')
    base=ASSETS/f'textures/item/weapons/{mid}';glass=[b for b in head if b['role']=='glass'];assert bool(glass)==bool(m['gem'])
    assert next(b for b in head if b['name']=='m18_head_core')['role']!='glass'
    with Image.open(base/'flanged_mace_s.png') as sm:
        for b in head:
            for f in b['faces'].values():
                u,v,U,V=f['uv'];rect=(round(u*tex.width/16),round(v*tex.width/16),max(round(u*tex.width/16)+1,round(U*tex.width/16)),max(round(v*tex.width/16)+1,round(V*tex.width/16)))
                assert tex.crop(rect).getchannel('A').getextrema()==((228,228) if b['role']=='glass' else (255,255)),(mid,b['name'],'alpha')
                if magical(m):assert 0<sm.crop(rect).getchannel('A').getextrema()[0]<255
    if magical(m):
        meta=json.loads((base/'flanged_mace.png.mcmeta').read_text())['animation'];assert inv['frames']==8 and meta['frametime']==4 and not meta['interpolate']
        assert tex.crop((0,0,tex.width,tex.width)).tobytes()!=tex.crop((0,tex.width,tex.width,2*tex.width)).tobytes()
    else:assert inv['frames']==1 and not (base/'flanged_mace.png.mcmeta').exists()
    summary.append(dict(material=mid,construction=kind,shaft=shaft,head_length=height,radial_sides=sides,profile=shape,stud_rows=rows,theme=d[11],translucent_impact_edges=bool(m['gem']),animated=magical(m),pierced_openings=inv['cutouts'],native_elements=len(w.boxes)))
saved=json.loads(Path('work/mace_v18/preserved_files.json').read_text())
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==v for p,v in saved.items()),'unrelated weapon changed'
result=dict(status='PASS',materials=56,unique_3d_heads=len(shapes),radial_maces=sum(p['construction']=='mace' for p in summary),kanabo_variants=sum(p['construction']=='kanabo' for p in summary),hand_camera_anchors=224,maximum_anchor_error=maximum,wide_hand_cavities_clear=True,translucent_crystal_impact_edges=sum(p['translucent_impact_edges'] for p in summary),animated_magic=sum(p['animated'] for p in summary),pierced_openings=sum(p['pierced_openings'] for p in summary),preserved_other_weapon_files=len(saved),profiles=summary)
(REPORT/'mace_v18_validation.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in result.items() if k!='profiles'},indent=2))
