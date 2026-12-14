"""Validate the final exported resources, density, material coverage and preservation."""
from pathlib import Path
import json,hashlib,math
from PIL import Image
import numpy as np
import minerals_v51 as g

R=g.ROOT;W=g.W;report=json.loads((W/'generation.json').read_text(encoding='utf8'))
counts={};animated={};unique={};density=0;maps=0
for family,fn,ids in (
 ('ores',g.ore,sorted({e['material'] for e in report['ores']})),
 ('storage',g.storage,[e['material'] for e in report['storage']]),
 ('banners',g.banner,[e['material'] for e in report['banners']])):
 signatures=set();images=set();animations=0
 for mid in ids:
  p=g.T/f'{family}/{mid}.png';im=Image.open(p).convert('RGBA');a=np.array(im)
  width,height=(16,32) if family=='banners' else (16,16)
  assert im.width==width and im.height in (height,height*8),(p,'invalid texture size')
  alpha=set(np.unique(a[:,:,3]).tolist());assert alpha<={0,255},(p,'blurred pixels')
  if family=='ores':assert 0 in alpha and 255 in alpha
  if family=='storage':assert alpha=={255}
  if family=='banners':assert a[28:,:,3].max()==0 and a[:28,:,3].sum()>16*16*255
  original,roles=fn(g.MATS[mid]);sig=hashlib.sha256(roles.tobytes()+original.getchannel('A').tobytes()).hexdigest()
  assert sig not in signatures,(family,mid,'duplicate structure');signatures.add(sig)
  image_hash=hashlib.sha256(im.tobytes()).hexdigest();assert image_hash not in images;images.add(image_hash)
  is_animated=im.height>height
  if is_animated:
   animations+=1
   frames={im.crop((0,i*height,width,(i+1)*height)).tobytes() for i in range(8)}
   assert len(frames)>1,(mid,'empty animation')
  for suffix in ('','_n','_s'):
   layer=p.with_name(mid+suffix+'.png');aux=Image.open(layer).convert('RGBA');assert aux.size==im.size
   meta=layer.with_suffix('.png.mcmeta')
   if is_animated:
    ani=json.loads(meta.read_text())['animation'];assert ani==dict(width=width,height=height,frametime=8,interpolate=False)
   else:assert not meta.exists()
   if suffix:maps+=1
  spec=np.array(Image.open(p.with_name(mid+'_s.png')))
  assert not (spec[:,:,3]==255).any(),(mid,'reserved emission sentinel')
  if family in ('ores','storage'):
   opaque=a[:,:,3]>0;assert spec[:,:,0][opaque].max()>=182,(mid,'missing reflective surfaces')
   if g.bright(g.MATS[mid]):assert spec[:,:,3].max()>0,(mid,'missing magical accents')
  else:
   assert spec[:,:,0][a[:,:,3]>0].min()<=30,(mid,'cloth is metallic')
 counts[family]=len(ids);animated[family]=animations;unique[family]=len(signatures)

for p in g.M.glob('*.json'):
 model=json.loads(p.read_text());cloth='tapestry' in p.name
 for element in model['elements']:
  xyz=element['from'];XYZ=element['to'];assert all(math.isfinite(v) and -16<=v<=32 for v in xyz+XYZ)
  assert all(b>a for a,b in zip(xyz,XYZ))
  dx,dy,dz=[b-a for a,b in zip(xyz,XYZ)]
  dims={'north':(dx,dy),'south':(dx,dy),'east':(dz,dy),'west':(dz,dy),'up':(dx,dz),'down':(dx,dz)}
  for direction,face in element['faces'].items():
   u,v,U,V=face['uv'];assert 0<=u<U<=16 and 0<=v<V<=16
   texheight=32 if face['texture']=='#cloth' else 16
   actual=(U-u,(V-v)*texheight/16)
   error=max(abs(a-b) for a,b in zip(actual,dims[direction]));density=max(density,error)
   assert error<=.011,(p,direction,'texel density',actual,dims[direction])

for e in report['ores']:
 model=json.loads((g.G/(e['block']+'.json')).read_text())
 assert model['textures']['base']==e['base'] and e['base'].startswith('minecraft:block/')
 for key,ref in model['textures'].items():
  if ref.startswith('metallurgia:'):assert (g.A/'textures'/(ref.split(':')[1]+'.png')).exists()
for e in report['storage']:
 mid=e['material'];model=json.loads((g.G/(mid+'_block.json')).read_text())
 assert model['textures']['all']==f'metallurgia:block/mineral_v51/storage/{mid}'
for e in report['banners']:
 mid=e['material'];model=json.loads((g.G/(mid+'_tapestry.json')).read_text())
 assert model['parent']==f'metallurgia:block/mineral_v51/tapestry_{g.ORDER.index(mid)%8}'

saved=json.loads((W/'preserved.json').read_text())
assert all(hashlib.sha256((R/p).read_bytes()).hexdigest()==digest for p,digest in saved.items()),'unrelated asset changed'
native=json.loads((W/'native-validation.json').read_text());assert native['status']=='PASS'
result=dict(status='PASS',revision=51,ore_blocks=len(report['ores']),ore_materials=counts['ores'],
 storage_blocks=counts['storage'],banners=counts['banners'],unique_surface_layouts=unique,
 animated_materials=animated,pbr_maps=maps,ore_texture_size=16,storage_texture_size=16,banner_texture_size=[16,32],
 banner_cloth_physical_size=[16,28],old_banner_cloth_physical_size=[14,16],
 physical_texel_density=1,maximum_uv_density_error=density,opaque_and_cutout_pixels=True,
 native_rock_textures_preserved=True,preserved_other_assets=len(saved),native_validation=native,game_launched=False)
(W/'resource-validation.json').write_text(json.dumps(result,indent=2,ensure_ascii=False),encoding='utf8')
print(json.dumps(result,indent=2))
