"""Fusion armory: seven authored regalia, using the established family grip solvers.

The previous weapons provide working blade/stock construction, never palette-only
final models. Fusion blueprints change physical proportions, outlines, furniture,
root architecture and surface motifs. No runtime authoring dependency is added.
"""
import copy, importlib, math
from PIL import Image

# prototype, primary plate, secondary metal, magical inset, identity
FUSIONS={
 'astral_crystal':('ethereal_crystal','#BACAD4','#796BA2','#BAA5FF','Serafim do vazio'),
 'animic_crystal':('spirit_crystal','#592C42','#D7B556','#72D5BF','Relicário do oni'),
 'prismatic_crystal':('glacial_crystal','#93BBD1','#C6A364','#A1EDFA','Catedral da aurora'),
 'ascendite':('esperite','#39675D','#C0C9C5','#9BEEC7','Árvore soberana'),
 'valorite':('couragite','#A98442','#6C293C','#F7AF69','Leão da conquista'),
 'cataclysmite':('tempestite','#344C68','#9980AA','#A7C6FF','Motor da tormenta'),
 'infernite':('ignite','#34323C','#A8533F','#FFAF52','Fornalha do eclipse'),
}
KINDS=('longsword','katana','rapier','greatsword','dagger','stiletto','pike',
 'halberd','glaive','flanged_mace','warhammer','war_axe','cleaver','scythe',
 'trident','lance','double_blade','bow','crossbow','arrow','shield','scepter')
MODULES=('weapon_fantasy_v3','katana_v6','katana_guards_v8','greatsword_v9',
 'greatsword_hilts_v10','longsword_v11','rapier_v12','dagger_v13','stiletto_v14',
 'pike_v15','halberd_v16','glaive_v17','mace_v18','scythe_v19',
 'scythe_rear_v22','scythe_references_v21','trident_v23','warhammer_v24',
 'war_axe_v25','double_blade_v26','lance_v27','bow_v29','bow_shapes_v31',
 'bow_details_v33','bow_details_v47','shield_v37','arrow_v39','crossbow_v40',
 'scepter_v42','cleaver_v43')
_registered=False

def register():
 global _registered
 if _registered:return
 _registered=True
 import generate_weapons as g
 modules=[importlib.import_module(n) for n in MODULES]
 seen=set()
 for module in modules:
  for table in vars(module).values():
   if not isinstance(table,dict) or id(table) in seen:continue
   seen.add(id(table))
   for mid,(source,*_) in FUSIONS.items():
    if source in table and mid not in table:table[mid]=copy.deepcopy(table[source])
 for i,(mid,(source,*_,title)) in enumerate(FUSIONS.items()):
  shape,guard,_,_,_=g.PROFILES[source]
  g.PROFILES[mid]=(shape,guard,1.31+i*.009,1.08+i*.027,title)
 # Individual blade geometry, not seven enlarged copies of a single sword.
 gs=importlib.import_module('greatsword_v9').DESIGNS
 ls=importlib.import_module('longsword_v11').DESIGNS
 ka=importlib.import_module('katana_v6').DESIGNS
 for mid,d in zip(FUSIONS,(
  (78,18,10,'cathedral','wing','portal'),(69,17,11,'saber','torii','glyph'),
  (75,17.5,12,'prism','sun','twin'),(73,17,8.5,'leaf','branch','glyph'),
  (80,19,13,'shoulder','crown','slot'),(77,18,10,'lightning','bolt','twin'),
  (83,20,13.5,'flame','dragon','portal'))):gs[mid]=d
 for mid,d in zip(FUSIONS,(
  (88,16,5,'astral','twin'),(79,15,5.75,'moon','glyph'),
  (85,15.5,7,'crystal','bridges'),(81,15,5.25,'leaf','glyph'),
  (86,16,7.75,'bastion','bridges'),(89,16.5,5.5,'storm','offset'),
  (90,17,8.25,'flame','twin'))):ls[mid]=d
 for mid,d in zip(FUSIONS,(
  (76,18,2.75,1.15,'star','mist'),(68,17,3,1,'mokko','spirit'),
  (72,17.5,3.25,.95,'snow','frost'),(65,15.5,2.75,.85,'pierced','vine'),
  (69,17,3.5,.95,'sun','sun'),(77,18,2.75,1.1,'bolt','lightning'),
  (79,19,3.5,1.15,'block','embers'))):ka[mid]=d
 # Larger pole/impact heads and hafts, with restrained small-weapon thickness.
 factors={'dagger_v13':{0:1.19,1:1.12,2:1.08,6:1.15},
  'stiletto_v14':{0:1.20,1:1.12,6:1.15},'rapier_v12':{0:1.14,1:1.12,4:1.12},
  'pike_v15':{0:1.12,1:1.16,2:1.12,6:1.14},
  'halberd_v16':{0:1.13,1:1.1,2:1.14,3:1.1},
  'glaive_v17':{0:1.12,1:1.14,2:1.12,6:1.15},
  'mace_v18':{0:1.2,1:1.15,2:1.1},'scythe_v19':{0:1.1,1:1.15,3:1.16,8:1.12},
  'trident_v23':{0:1.12,1:1.15,2:1.14,3:1.1},
  'warhammer_v24':{0:1.12,1:1.12,2:1.12,3:1.1,5:1.15},
  'war_axe_v25':{0:1.13,1:1.13,2:1.13},
  'double_blade_v26':{0:1.14,1:1.14,2:1.15,3:1.1,7:1.12},
  'lance_v27':{0:1.12,1:1.12,3:1.12,7:1.12},
  'crossbow_v40':{0:1.1,1:1.06,2:1.1},
  'scepter_v42':{0:1.14,1:1.12,2:1.12},
  'cleaver_v43':{0:1.15,1:1.1,2:1.13}}
 for module,changes in factors.items():
  table=importlib.import_module(module).DESIGNS
  for i,mid in enumerate(FUSIONS):
   d=list(table[mid])
   for index,factor in changes.items():d[index]=round(d[index]*(factor+i*.004),2)
   table[mid]=tuple(d)
 # New furniture blueprints share construction helpers but not dimensions.
 for module in ('greatsword_hilts_v10','longsword_v11'):
  table=importlib.import_module(module).HILTS
  for i,mid in enumerate(FUSIONS):
   d=list(table[mid]);d[0]=FUSIONS[mid][-1];d[2]=round(d[2]*1.13+i*.17,2)
   d[3]=round(d[3]*(1.08+i*.018),2);table[mid]=tuple(d)
 # Seven unique horizontal tsuba silhouettes with actual square openings.
 blueprints=(
 '......*....../..+...#...+../...##.#.##.../.o##.....##o./.###.....###./..##.....##../*+##.....##+*/..##.....##../.###.....###./.o##.....##o./...##.#.##.../..+...#...+../......*......',
 '..+.......+../.###.....###./##o##...##o##/.###.....###./..##.....##../...##...##.../..###...###../.##o##.##o##./.###..#..###./..###.#.###../...#######.../....#####..../.....+++.....',
 '.....+++...../..o..###..o../...##.#.##.../.+##.....##+./.###.....###./..##.....##../+###.....###+/..##.....##../.###.....###./.+##.....##+./...##.#.##.../..o..###..o../.....+++.....',
 '......o....../...#..#..#.../..##+.#.+##../.##o.....o##./..##.....##../...#.....#.../.+##.....##+./.##.......##./..##.....##../...##...##.../..o.#####.o../.....###...../......+......',
 '..+...+...+../.###.###.###./..#########../...##...##.../.o##.....##o./.###.....###./+###.....###+/.###.....###./.o##.....##o./...##...##.../..#########../...#######.../.....+++.....',
 '....+...+..../..###...###../...##...##.../.+###...###+./.###.....###./..##.....##../+###.....###+/..##.....##../.###.....###./.o###...###o./...##...##.../..###...###../....+...+....',
 '.+.........+./.##.......##./..##.....##../...##...##.../.o###...###o./.###.....###./###+.....+###/.###.....###./..##.....##../...##...##.../..#########../...#######.../.....+++.....')
 table=importlib.import_module('katana_guards_v8').BLUEPRINTS
 for mid,bp in zip(FUSIONS,blueprints):table[mid]=(FUSIONS[mid][-1],bp)
 bows=importlib.import_module('bow_v29').DESIGNS
 forms=importlib.import_module('bow_shapes_v31').FORMS
 for mid,d in zip(FUSIONS,(
  (48,4,10.5,3.1,6,6,11,'seraph','feathers'),
  (54,2,0,3,6.2,5.5,11,'ritual','talismans'),
  (46,4,10,3.2,5.8,5.8,10.5,'prism','crystals'),
  (50,2,0,2.8,6.1,5.8,10.5,'leaf','roots'),
  (44,2,0,3.5,5.8,5.8,11,'royal','crown'),
  (48,4,10.2,2.8,6.1,5.9,11.5,'bolt','bolts'),
  (52,4,11,3.5,6.3,6.1,12,'flame','flames'))):
  bows[mid]=d;forms[mid]=('japanese' if mid in ('animic_crystal','ascendite') else 'chinese',d[0],.5,0)
 shields=importlib.import_module('shield_v37')
 for i,mid in enumerate(FUSIONS):
  d=list(shields.DESIGNS[mid]);d[1]=round(d[1]*(1.07+i*.008),2);d[2]=round(d[2]*(1.10+i*.006),2);shields.DESIGNS[mid]=tuple(d)
  shields.SIZE_CLASS[mid]='large'
 arrows=importlib.import_module('arrow_v39').DESIGNS
 for i,mid in enumerate(FUSIONS):
  d=list(arrows[mid]);d[0]=round(44+i*1.25,2);d[1]=round(d[1]*1.13,2);arrows[mid]=tuple(d)
 c=importlib.import_module('cleaver_v43');c.LONG_SWORDS.update(FUSIONS);c.SWORD_POINTS.update(FUSIONS)

def palette(mid):
 from generate_weapons import rgb,mix,bright
 _,metal,trim,accent,_=FUSIONS[mid]
 metal,trim,accent=map(rgb,(metal,trim,accent))
 return dict(metal=metal,trim=trim,accent=accent,edge=bright(mix(metal,(242,246,248),.65),1.04),
  cloth=bright(mix(metal,trim,.15),.34),ivory=(224,224,210))

def sigil(w,x,y,r=3,z=6.8):
 """A real, raised heraldic setting, open outside the small inset crystal."""
 from weapon_fantasy_v5 import voxel,line
 mid=w.m['id'];idx=list(FUSIONS).index(mid)
 pts={0:[(-1,0),(-.34,.3),(0,1.3),(.34,.3),(1,0),(.34,-.3),(0,-1.3),(-.34,-.3)],
 1:[(-.75,.8),(-.45,.2),(-1,-.2),(-.55,-.85),(0,-1.15),(.55,-.85),(1,-.2),(.45,.2),(.75,.8),(0,.45)],
 2:[(-1,0),(-.55,.85),(0,1.3),(.55,.85),(1,0),(.55,-.85),(0,-1.3),(-.55,-.85)],
 3:[(0,-1.3),(-.8,-.4),(-1,.45),(-.55,1.2),(0,.55),(.55,1.2),(1,.45),(.8,-.4)],
 4:[(-1,.7),(-.4,.55),(0,1.25),(.4,.55),(1,.7),(.85,-.6),(0,-1.25),(-.85,-.6)],
 5:[(-.8,-1),(-1,-.2),(-.25,.1),(-.65,1),(.35,.55),(.9,1),(.75,.1),(.1,-.1),(.55,-1)],
 6:[(-.6,-1),(-1,0),(-.55,.3),(-.65,1.2),(0,.5),(.65,1.2),(.55,.3),(1,0),(.6,-1),(0,-1.3)]}[idx]
 voxel(w,'f57_sigil_frame',[(x+a*r,y+b*r) for a,b in pts],'trim',.6,z,grid=.5)
 voxel(w,'f57_sigil_core',[(x,y+r*.63),(x+r*.44,y),(x,y-r*.63),(x-r*.44,y)],'rune',.25,z-.43,grid=.25)

def regalia(w,x,y,z=8,scale=1):
 """Distinct root architecture, attached above the palm, with tapering ends."""
 from weapon_fantasy_v5 import voxel,line
 mid=w.m['id'];i=list(FUSIONS).index(mid);S=scale*1.32
 def fin(name,pts,role='metal',depth=.7,zz=z):
  voxel(w,'f57_'+name,[(x+a*S,y+b*S) for a,b in pts],role,depth*S,zz,grid=.5)
 def vein(name,pts,width=.45,zz=z-.65):
  line(w,'f57_'+name,[(x+a*S,y+b*S) for a,b in pts],width*S,'rune',.16,zz,grid=.25)
 for side in (-1,1):
  def p(points):return [(side*a,b) for a,b in points]
  if i==0:
   for j in range(3):
    a=1+j*.6;b=j*1.1;L=7-j*.75
    fin('astral_pinions',p([(a,b),(a+1.1,b-.4),(L+1,b+7.5-j),(L-1,b+3),(a,b+1)]),'crystal_blade',.55)
    vein('star_flight',p([(a+.5,b+.7),(L-.1,b+4.8-j*.6)]),.35)
  elif i==1:
   fin('oni_gilded_horn',p([(1,-.5),(3.2,-.1),(5.8,3),(5.3,6.4),(4.3,3),(2,1.3)]),'trim',1)
   fin('oni_gill',p([(2,0),(5,-1.3),(6.5,.2),(3,1.4)]),'metal',.65,z-.2)
   vein('ancestral_seal',p([(3,-.2),(4.8,.1),(4.3,1.1)]),.4)
   fin('jade_ward',p([(4,-2),(5,-2),(5,-5.3),(4.5,-6),(4,-5.3)]),'engraved',.35)
  elif i==2:
   for j in range(3):
    a=1.3+j*.8;L=7+j*.8;B=j*1.6
    fin('prismatic_buttress',p([(a,B),(L,B+2),(L+1,B+5.5),(L-.5,B+3),(a,B+1)]),'trim',.5)
    fin('aurora_facet',p([(L-.5,B+2),(L+.7,B+7),(L-1.2,B+4)]),'glass',.8,z-.4)
   vein('sun_frost_channel',p([(2,1),(4,2.5),(5,6)]),.5)
  elif i==3:
   fin('elder_root',p([(1,-1),(3,-2),(6,0),(7.8,5),(5.5,3),(3,.5),(1,1)]),'trim',.8)
   for j in range(3):
    a=3+j;B=1+j*1.8
    fin('silver_leaf',p([(a-.5,B),(a+4,B+1),(a+3,B+3.2),(a+.5,B+2)]),'metal',.5,z-.45)
    vein('living_leaf_vein',p([(a,B+.5),(a+2.7,B+1.8)]),.35,z-.85)
  elif i==4:
   fin('lion_heraldic_wing',p([(1,-1),(5,-2),(8,0),(9,4),(6,2),(5,4),(4,1),(2,1)]),'trim',1)
   fin('crimson_enamel',p([(2,-.3),(5,-1),(7,.3),(5,1.2),(3,1)]),'metal',.45,z-.75)
   for j in range(3):fin('conquest_ray',p([(3+j,1+j*.7),(4.3+j,1+j*.7),(5+j,5+j*.7)]),'trim',.4)
  elif i==5:
   fin('storm_inductor',p([(1,-1),(6,-1),(7,1),(5,2),(7,4),(5,6),(4,2),(2,1)]),'metal',.9)
   for j in range(3):
    fin('coil_lamella',p([(2+j,0),(3+j,.2),(5+j,4+j),(4+j,3+j)]),'trim',.4,z-.55)
   vein('arc_conduit',p([(2,0),(5,1),(3.5,2.5),(5.5,5)]),.5,z-1)
  else:
   fin('eclipse_horn',p([(1,-1),(4,-1),(6,1),(7,4),(8,8),(5.8,5),(4,2),(2,1)]),'metal',1.1)
   fin('copper_ash_rim',p([(1,-.4),(4,-.4),(5.5,1.4),(6.4,4),(5,2),(3.8,.5)]),'trim',.45,z-.85)
   for j in range(3):vein('furnace_vent',p([(2.8+j*.6,.4+j),(4.2+j*.6,.4+j)]),.4,z-1.1)
 sigil(w,x,y+1.8*S,2*S,z-1.35*S)
 from fusion_weapons_v58 import motif
 if w.kind not in ('shield','scepter'):
  motif(w,x,y+2*S,S*.60,z+.45)

def embellish(w):
 k=w.kind
 if k=='shield' and getattr(w,'fusion_shield_v59',False):return
 if k=='bow':return # decorations enter before the bow's canonical mirrors
 if k=='arrow':
  from fusion_weapons_v58 import equipment
  equipment(w);return
 # Family blueprints use the same physical palm anchors as existing weapons.
 if k.startswith('crossbow'):
  sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length']
  # Keep all furniture behind the rail and away from the ammunition corridor.
  n=len(w.meshes);regalia(w,8,3,10.8,.52)
  for q in w.meshes[n:]:
   for f in q['surfaces']:
    for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
   for key in ('from','to'):q[key][0]=8+(q[key][0]-8)/sx;q[key][1]/=sy
  return
 if k=='shield':
  # Native handle is untouched; mount a distinct raised crest on the front.
  n=len(w.meshes);regalia(w,8,10,12.3,.82)
  from fusion_weapons_v58 import outward
  outward(w.meshes[n:],12.3)
  sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length']
  for q in w.meshes[n:]:
   for f in q['surfaces']:
    for v in f['vertices']:v[0]=8+(v[0]-8)/sx;v[1]/=sy
   for key in ('from','to'):q[key][0]=8+(q[key][0]-8)/sx;q[key][1]/=sy
  from fusion_weapons_v58 import equipment
  equipment(w);return
 # Pick an actual head root, not the middle of a pole grip.
 attrs={'pike':'pike_spec','halberd':'halberd_spec','glaive':'glaive_spec',
  'scythe':'scythe_spec','trident':'trident_spec'}
 y=w.hilt+1
 if k in attrs:
  y=min(q['from'][1] for q in w.meshes if attrs[k] in q)
 if k=='warhammer':y=w.warhammer_head_start+2
 if k=='war_axe':y=w.war_axe_head_start+3
 if k=='flanged_mace':y=min(q['from'][1] for q in w.boxes if q['name'].startswith('m18_head'))
 if k=='lance':y=max(q['to'][1] for q in w.meshes)*.28
 if k=='scepter':y=max(q['to'][1] for q in w.meshes)-12
 if k=='double_blade':
  # Grip between the two blades stays completely clear.
  ys=sorted(q['from'][1] for q in w.meshes if 'twinblade_spec' in q)
  y=max(ys) if ys else w.hilt+2
 scale=.55 if k in ('katana','dagger','stiletto','rapier') else .8 if k=='lance' else 1
 regalia(w,8,y+1,8,scale)
 from fusion_weapons_v58 import equipment,blade_roots
 equipment(w);blade_roots(w)
 if k=='flanged_mace':
  # The longer kanabo exceeds the native cuboid envelope. Keep its full physical
  # dimensions with the project's mesh path, rather than invalid large cuboids.
  from pike_v15 import meshify
  meshify(w)
 w.v2_role='v58_'+w.m['id']+'_'+k

def bow_crest(w,m,point,core):
 """Create only one quadrant, before the approved two reflection operations."""
 if m['id'] not in FUSIONS:return
 x,y,z=point(.30)
 # One-sided branch, upper and lateral reflection supply exact counterparts.
 n=len(w.meshes);regalia(w,x,y,z,.36)
 # Center on the local bar and keep ornaments out of the arrow rest.
 for q in w.meshes[n:]:q['bow_detail']=True;q['bow_attachment']=[x,y,z]

def paint(width,height,role,m,face,frame,ident,part=None):
 """Crisp physical texels, chased metal and sparse travelling magical inlays."""
 from generate_weapons import mix,bright
 p=m['palette'];i=list(FUSIONS).index(m['id'])
 aliases={'blade':'metal','crystal_blade':'metal','binding':'cloth','engraved':'trim',
  'gem':'accent','rune':'accent','glass':'accent'}
 base=p.get(aliases.get(role,role),p['metal'])
 if role=='wood':base=mix(p['cloth'],p['metal'],.22)
 if role=='rocket':base=(172,54,46)
 im=Image.new('RGBA',(width,height));pix=im.load()
 for y in range(height):
  for x in range(width):
   c=base;a=228 if role=='glass' else 255
   tone=1.17 if x==0 or y==0 else .65 if x==width-1 or y==height-1 else 1
   if role in ('binding','cloth'):
    c=mix(base,p['trim'],.38 if (x+y//2+i)%5==0 else .04)
    if y%7==i%7:tone*=.7
   elif role in ('metal','blade','crystal_blade','edge'):
    tone*=1.08 if x<width*.28 else .89 if x>width*.7 else .99
    if role=='crystal_blade':c=mix(c,p['accent'],.20 if (x//2+y//5+i)%3 else .36)
    # Widely spaced paired chisel grooves, not multicolor noise.
    if width>=4 and x in (1,width-2) and (y+i)%9 in (2,3,4):c=mix(c,p['trim'],.30)
    if ('f57_' in ident or 'f58_' in ident) and y%6==i%6:c=mix(c,p['edge'],.22)
   elif role in ('trim','engraved','ivory'):
    if (x+i)%4==0 and y%6 in (1,2,3):c=mix(c,p['cloth'],.35)
   elif role in ('rune','gem','glass'):
    # Every theme has its own travelling pattern, full 8-frame period.
    phase=(x*(1+i%3)+y*(1+(i+1)%3)-frame)%8
    pulse=.22+.12*math.sin((frame+y*.17+i*.4)*math.tau/8)
    c=mix(c,p['ivory'],max(0,pulse)+(.34 if phase==0 else 0))
    if role=='glass' and (x-y//3)%7==0:c=mix(c,p['edge'],.25)
   tone*=dict(north=.96,south=1,east=.82,west=.90,up=1.08,down=.73).get(face,1)
   pix[x,y]=(*bright(c,tone),a)
 return im
