"""Modest Minecraft cuboid relief on V48 horse barding; native animated parents.

The old 64px artwork is copied exactly into a 128px atlas. Only the extra UV
swatches occupy the new space, so physical texel density stays unchanged.
"""
from pathlib import Path
import sys,json,hashlib
from PIL import Image
sys.path.insert(0,str(Path(__file__).resolve().parent))
import horse_armor_v48 as h
from generate_weapons import pbr_maps
from greatsword_v9 import magical

R=h.ROOT;W=R/'work/horse_v49';A=h.A
TILES={'metal':(66,2),'trim':(98,2),'cloth':(66,34),'rune':(98,34),
       'ivory':(2,66),'gem':(34,66),'edge':(66,66),'binding':(98,66)}
SIZE=28

def design(mat,index):
 mid=mat['id'];glyph,style=h.VANILLA[mid][1:3] if mat['vanilla'] else h.PROFILES[mid]
 cubes=[];stock=.64+.10*(index%4)+index*.001
 glow='rune' if magical(mat) else 'gem' if mat['gem'] else 'trim'
 leather=mat['vanilla'] and mid=='leather'
 def box(name,parent,lo,hi,role='metal',rotation=None):
  lo=[round(v,4) for v in lo];hi=[round(v,4) for v in hi]
  w,y,d=[b-a for a,b in zip(lo,hi)]
  assert min(w,y,d)>.06 and 2*(w+d)<26 and y+d<26,(name,lo,hi)
  u,v=TILES[role]
  cube=dict(name=name,parent=parent,**{'from':lo,'to':hi},role=role,uv=[u+1,v+1])
  if rotation:
   cube.update(origin=[round((a+b)/2,4) for a,b in zip(lo,hi)],rotation=list(rotation))
  cubes.append(cube)
 def side(s,name,y,Y,z,Z,depth=stock,role='metal',inset=5.0,rotation=None):
  lo,hi=(inset,inset+depth) if s>0 else (-inset-depth,-inset)
  box(name,'body',[lo,y,z],[hi,Y,Z],role,rotation)
 for s in (-1,1):
  tag='left' if s>0 else 'right'
  if leather:
   for j,z in enumerate((-15.4,1.8)):
    side(s,tag+'_leather_strap'+str(j),-6.5,.4,z,z+.9,.32,'binding')
    side(s,tag+'_strap_buckle'+str(j),-3.5,-2.65,z-.10,z+1,.24,'trim',inset=5.22)
  elif style in ('scales','teeth','talons','flames'):
   for j in range(3):
    side(s,tag+'_overlapping_scale'+str(j),-7+j*1.55,-5.1+j*1.55,
         -16+j*.32,-12.25+j*.22,stock+.10*j)
  elif mat['gem'] or style in ('facets','geodes','shards'):
   side(s,tag+'_crystal_socket',-6.7,-2,-16,-12.3,stock*.65,'metal')
   for j in range(2+index%2):
    side(s,tag+'_raised_facet'+str(j),-6.2+j*1.5,-4.8+j*1.5,
         -15.4+j*.1,-13.8+j*.1,.68,'gem',inset=5+stock*.5,rotation=(45,0,0))
  elif style in ('leaves','vines','roots','feathers','seraph','lancets'):
   for j in range(2+index%2):
    side(s,tag+'_swept_lamella'+str(j),-6.9+j*.9,-4.3+j*.9,
         -15.9+j*.76,-14.45+j*.76,stock*.64,'metal',rotation=(22.5,0,0))
   side(s,tag+'_lamella_binding',-6.5,-6.15,-16,-12.15,stock*.85,'trim')
  elif style in ('monolith','bastion','guardian'):
   side(s,tag+'_heavy_shoulder',-7.1,-1.8,-16.1,-12.2,stock+ .25)
   side(s,tag+'_shoulder_rim',-7.15,-6.72,-16.15,-12.1,.28,'trim',inset=5+stock+.09)
  else:
   side(s,tag+'_upper_pauldron',-6.9,-3.85,-16,-12.15,stock)
   side(s,tag+'_lower_pauldron',-4.05,-1.65,-15.75,-12.2,stock+.14)
  if not leather:
   for j in range(1+index%2):
    side(s,tag+'_rump_plate'+str(j),-6.8+j*2.0,-4.3+j*2.0,1.0,4.5,stock*.82,'metal')
   # Raised borders leave the existing heraldry visible, rather than covering it.
   for j,(y,Y,z,Z) in enumerate(((-6.65,-6.3,-11.7,-.1),(1.1,1.45,-11.7,-.1),
                                (-6.6,1.4,-11.7,-11.35),(-6.6,1.4,-.45,-.1))):
    side(s,tag+'_heraldic_rim'+str(j),y,Y,z,Z,.35,'trim')
   if glyph in ('crown','star','sun','shield','shrine','prism'):
    side(s,tag+'_mounted_jewel',-3.7,-2.6,-11.95,-10.85,.5,glow,inset=5.2,rotation=(45,0,0))
  # Small distinct fasteners project beyond the plate and sink into its stock.
  for j in range(1 if leather else 2):
   depth=.25;inset=5.15 if leather else 5+stock-.10
   side(s,tag+'_rivet'+str(j),-5.9+j*2.5,-5.48+j*2.5,-15.8,-15.38,depth,'ivory',inset=inset)
 # A shallow front breastplate, below the saddle and the moving neck root.
 role='binding' if leather else 'metal'
 box('breastplate','body',[-3.15,-5.9,-17.65],[3.15,-2.2,-17.0],role)
 box('breastplate_header','body',[-2.9,-6,-17.83],[2.9,-5.65,-17.5],'trim')
 # The centre/top of the torso stays clear for the saddle.
 # Forehead, muzzle and cheek details share the native head animation.
 box('brow_guard','head_parts/head',[-2.8,-11.03,-2.65],[2.8,-10.45,-2.02],role)
 box('nose_bridge','head_parts/upper_mouth',[-1.3,-11.48,-6.35],[1.3,-11.02,-2.45],role)
 for s in (-1,1):
  a,b=(3.02,3.48) if s>0 else (-3.48,-3.02)
  box('cheek_'+str(s),'head_parts/head',[a,-7.2,.9],[b,-6.15,3.45],role)
 if glyph in ('dragon','fang','flame') and not leather:
  for s in (-1,1):
   x=s*1.7
   box('horn_root_'+str(s),'head_parts/head',[x-.40,-12.35,.25],[x+.40,-10.98,1.05],'metal',(0,0,-s*22.5))
   box('horn_tip_'+str(s),'head_parts/head',[x-.24-s*.22,-13.05,.26],[x+.24-s*.22,-12.05,.87],'ivory',(0,0,-s*22.5))
 elif glyph in ('crown','lion','tower') and not leather:
  box('crown_base','head_parts/head',[-2.6,-11.48,.1],[2.6,-10.99,1.1],'trim')
  for j,x in enumerate((-1.7,0,1.7)):
   box('crown_point'+str(j),'head_parts/head',[x-.36,-12.4-(.35 if j==1 else 0),.24],
       [x+.36,-11.25,.94],glow if j==1 else 'trim')
 elif glyph=='antler':
  for s in (-1,1):
   x=s*1.7
   box('antler_stem'+str(s),'head_parts/head',[x-.24,-12.55,.2],[x+.24,-10.98,.8],'metal',(0,0,-s*22.5))
   box('antler_tine'+str(s),'head_parts/head',[x-.55,-12.7,.28],[x+.1,-12.25,.78],'trim',(0,0,s*22.5))
 elif not leather:
  box('forehead_gem','head_parts/head',[-.68,-10.7,-2.94],[.68,-9.34,-2.08],glow,(0,0,45))
 # Separate knee protection follows all four legs. It ends well above the hooves.
 for leg in ('right_front_leg','left_front_leg','right_hind_leg','left_hind_leg'):
  cx=-1 if leg.startswith('left') else 1;z=-1.9 if 'front' in leg else -1.0
  box('knee_guard_'+leg,leg,[cx-1.65,1.6,z-.57],[cx+1.65,3.0 if leather else 5.25,z+.08],role)
  box('knee_fastener_'+leg,leg,[cx-.34,2.05,z-.73],[cx+.34,2.65,z-.47],glow if mat['gem'] else 'trim')
 return dict(material=mid,namespace='minecraft' if mat['vanilla'] else 'metallurgia',name=mat['name'],
             glyph=glyph,style=style,cubes=cubes)

def enlarged(original):
 im=Image.new('RGBA',(128,128));im.paste(original,(0,0))
 # One-pixel edge extrusion preserves the old clamped edge near native UV=64.
 im.paste(original.crop((63,0,64,64)),(64,0));im.paste(original.crop((0,63,64,64)),(0,64))
 im.putpixel((64,64),original.getpixel((63,63)))
 return im

def tile(mat,role):
 p=mat['palette'];colors=dict(p,gem=h.mix(p['metal'],p['accent'],.55),
     rune=h.mix(p['accent'],p['ivory'],.22),binding=h.tone(p['cloth'],.83))
 im=Image.new('RGBA',(SIZE,SIZE))
 for y in range(SIZE):
  for x in range(SIZE):
   c=colors[role];shade=.92+((x*5+y*7)%9-4)*.009
   if role=='gem':shade=.77+.23*((x+y//2)%7<3)
   im.putpixel((x,y),(*h.tone(c,shade),255))
 return im

def generate():
 W.mkdir(exist_ok=True);profiles={};signatures=set();total=0
 for i,mat in enumerate(h.catalog()):
  mid=mat['id'];ns='minecraft' if mat['vanilla'] else 'metallurgia';key=ns+':'+mid
  d=design(mat,i);profiles[key]=d;total+=len(d['cubes'])
  sig=hashlib.sha256(json.dumps([{k:v for k,v in c.items() if k not in ('role','uv','name')} for c in d['cubes']],sort_keys=True).encode()).hexdigest()
  assert sig not in signatures,('duplicate relief geometry',key);signatures.add(sig);d['geometry_signature']=sig
  base=A/ns/'textures/entity/equipment/horse_body'/((mid+'.png') if mat['vanilla'] else ('horse_v48/'+mid+'.png'))
  leather=mat['vanilla'] and mid=='leather'
  images={}
  for suffix in ('','_n','_s'):
   path=base.with_name(base.stem+suffix+'.png')
   images[suffix]=enlarged(Image.open(path).convert('RGBA').crop((0,0,64,64)))
  if leather:
   overlay={suffix:enlarged(Image.open(base.with_name('leather_overlay'+suffix+'.png')).convert('RGBA').crop((0,0,64,64))) for suffix in ('','_n','_s')}
  for role,(u,v) in TILES.items():
   im=tile(mat,role);normal,spec=pbr_maps(im,role,mat,0)
   if leather:
    target=overlay if role in ('trim','ivory','gem','rune') else images
    if target is images:
     gray=im.convert('L').point(lambda value:max(165,min(235,value+95)));im=Image.merge('RGBA',(gray,gray,gray,im.getchannel('A')))
    for suffix,layer in (('',im),('_n',normal),('_s',spec)):target[suffix].paste(layer,(u,v))
   else:
    for suffix,layer in (('',im),('_n',normal),('_s',spec)):images[suffix].paste(layer,(u,v))
  for suffix,image in images.items():image.save(base.with_name(base.stem+suffix+'.png'))
  if leather:
   for suffix,image in overlay.items():image.save(base.with_name('leather_overlay'+suffix+'.png'))
 h.dump(A/'metallurgia/horse_armor_relief_v49.json',dict(format_version=1,atlas_size=128,base_atlas_size=64,
       tile_size=SIZE,tiles={k:list(v) for k,v in TILES.items()},profiles=profiles))
 h.dump(W/'generation.json',dict(status='PASS',profiles=len(profiles),unique_geometry=len(signatures),cubes=total,atlas_size=128,base_pixels_preserved=True))
 print('3D profiles:',len(profiles),'unique geometries:',len(signatures),'new cuboids:',total)

if __name__=='__main__':generate()
