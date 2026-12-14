"""Native 64px horse barding: individual platework, caparisons and heraldry.

Uses the real 26.3 horse UVs exported by work/horse_v48/NativeHorseCheck.java.
Entity textures are static (vanilla's standalone textures are not sprite atlases).
Only native horse armor, its icons and its material selector are written.
"""
from pathlib import Path
from zipfile import ZipFile
import json,re,hashlib,sys,math
from PIL import Image
import numpy as np

ROOT=Path(__file__).resolve().parents[1];A=ROOT/'src/main/resources/assets';W=ROOT/'work/horse_v48'
sys.path.insert(0,str(ROOT/'tools'))
from generate_weapons import pbr_maps,readable_name
from greatsword_v9 import magical

# Embroidery / armour structure. The small rivet and rune layouts also differ
# between materials which share a heraldic family.
PROFILES={
 'tin':('cross','rivets'), 'lead':('tower','bastion'), 'zinc':('fork','chevrons'),
 'silver':('moon','scallops'), 'nickel':('fork','rails'), 'cobalt':('wing','feathers'),
 'titanium':('spear','lancets'), 'platinum':('crown','royal'),
 'brasanium':('dragon','scales'), 'umbralium':('moon','eclipse'),
 'tungsten':('tower','bastion'), 'astralium':('star','constellation'),
 'chromium':('spear','polished'), 'bismuth':('stairs','terraces'),
 'orichalcum':('wave','tides'), 'mithril':('wing','leaves'),
 'adamantite':('fang','scales'), 'luminium':('leaf','vines'),
 'ignite':('flame','flames'), 'glacite':('prism','facets'),
 'umbrite':('fang','talons'), 'solarite':('sun','rays'),
 'fulgurite':('bolt','circuits'), 'abyssite':('wave','fins'),
 'resolvite':('shield','guardian'), 'couragite':('lion','royal'),
 'furorite':('fang','teeth'), 'esperite':('antler','roots'),
 'gold':('crown','royal'), 'copper':('leaf','scales'), 'iron':('cross','knight'),
 'bronze':('wave','chevrons'), 'brass':('lantern','filigree'),
 'electrum':('star','duality'), 'steel':('shield','lamellar'),
 'nickel_steel':('tower','rails'), 'tungsten_carbide':('stairs','monolith'),
 'aurorite':('star','aurora'), 'stainless_steel':('spear','polished'),
 'damascus_steel':('wave','folded'), 'vaporite':('prism','duality'),
 'eclipsite':('moon','eclipse'), 'tempestite':('bolt','storm'),
 'jade':('leaf','leaves'), 'ruby':('crown','facets'),
 'sapphire':('wave','facets'), 'topaz':('wing','facets'),
 'emerald':('antler','roots'), 'amethyst':('prism','geodes'),
 'quartz':('prism','lancets'), 'ethereal_crystal':('wing','seraph'),
 'blood_crystal':('dragon','teeth'), 'void_crystal':('moon','geodes'),
 'solar_crystal':('sun','facets'), 'glacial_crystal':('prism','shards'),
 'spirit_crystal':('shrine','ritual'),
 'astral_crystal':('star','geodes'), 'animic_crystal':('shrine','teeth'),
 'prismatic_crystal':('sun','shards'), 'ascendite':('antler','guardian'),
 'valorite':('lion','teeth'), 'cataclysmite':('bolt','duality'),
 'infernite':('flame','eclipse'),
}
FUSIONS={
 'astral_crystal':('ethereal_crystal','void_crystal','#8C7CE8'),
 'animic_crystal':('blood_crystal','spirit_crystal','#B0306A'),
 'prismatic_crystal':('solar_crystal','glacial_crystal','#F4E6B0'),
 'ascendite':('resolvite','esperite','#E6FFF4'),
 'valorite':('couragite','furorite','#D8582A'),
 'cataclysmite':('vaporite','tempestite','#8E62E8'),
 'infernite':('eclipsite','ignite','#5A1E3A'),
}
VANILLA={
 'leather':('Couro','cross','stitches',('#BBB7AC','#A17A45','#655A4B','#E7CB91','#E8D0A0','#332E2A')),
 'copper':('Cobre','fork','scales',('#BC6A3A','#F2BC70','#225F57','#78BE98','#FFE0B5','#442E2D')),
 'iron':('Ferro','cross','knight',('#B7C1CA','#E1DBB7','#682C38','#DA5354','#F3F5EB','#333B4D')),
 'gold':('Ouro','crown','royal',('#DDA52B','#FFF0A3','#50345B','#E8708E','#FFF3CF','#5F3B27')),
 'diamond':('Diamante','prism','facets',('#48C9D1','#D5FFFF','#26495E','#B8F5FF','#F3FFFF','#16475B')),
 'netherite':('Netherita','fang','monolith',('#3C363F','#A6855C','#3B1C29','#D15C45','#D5BFA1','#181920')),
}
GLYPHS={
 'cross':['...#...','...#...','...#...','.#####.','...#...','...#...','..###..'],
 'tower':['#.#.#.#','#######','.#####.','.##.##.','.##.##.','.#####.','#######'],
 'fork':['.#...#.','.#...#.','..#.#..','...#...','...#...','...#...','..###..'],
 'moon':['..####.','.##..#.','##.....','##.....','##.....','.##..#.','..####.'],
 'wing':['#......','##...#.','.##.##.','..###..','...#...','..##...','.##....'],
 'spear':['...#...','..###..','.#####.','..###..','...#...','...#...','..###..'],
 'crown':['#..#..#','#.###.#','#######','.#####.','.#####.','..###..','.#####.'],
 'dragon':['..####.','.##..#.','.#.##..','..####.','...##..','.###...','##..##.'],
 'star':['...#...','.#.#.#.','..###..','#######','..###..','.#.#.#.','...#...'],
 'stairs':['....###','....#.#','..###.#','..#...#','###.###','#...#..','#####..'],
 'wave':['..##...','.####..','##..##.','.....##','.##..#.','..####.','...##..'],
 'fang':['.#...#.','###.###','###.###','.#...#.','.#...#.','..#.#..','...#...'],
 'leaf':['...#...','..###..','.#####.','###.###','.##.##.','..###..','...#...'],
 'flame':['...#...','..##...','..#.#..','.#.###.','##.###.','#######','.#####.'],
 'prism':['...#...','..###..','.##.##.','##...##','.##.##.','..###..','...#...'],
 'sun':['.#.#.#.','..###..','#.###.#','#######','#.###.#','..###..','.#.#.#.'],
 'bolt':['...###.','..###..','.###...','######.','...###.','..###..','..#....'],
 'shield':['#######','##...##','##.#.##','##.#.##','.##.##.','..###..','...#...'],
 'lion':['.#####.','#######','##.#.##','#######','.##.##.','..###..','...#...'],
 'antler':['#..#..#','##.#.##','.#####.','..###..','...#...','...#...','..###..'],
 'lantern':['..###..','.#####.','.#.#.#.','.#.#.#.','.#.#.#.','.#####.','...#...'],
 'shrine':['#######','.#####.','.#...#.','.#.#.#.','.#.#.#.','.#...#.','##...##'],
}
ROLES=['none','metal','trim','cloth','accent','ivory','edge','gem','rune','binding']
RID={s:i for i,s in enumerate(ROLES)}

def rgb(s):return tuple(bytes.fromhex(s.lstrip('#')))
def mix(a,b,t):return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
def tone(c,t):return tuple(max(0,min(255,round(v*t))) for v in c)
def dump(p,data):
 p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf8')

def catalog():
 text=(ROOT/'src/main/java/com/metallurgia/metal/Metal.java').read_text(encoding='utf8')
 names={mid:name for mid,name in re.findall(r'"([a-z_]+)", "[^"\n]+", "([^"\n]+)"',text)}
 mats=[];loaded={}
 for mid in PROFILES:
  if mid in FUSIONS:
   p,s,c=FUSIONS[mid];P=loaded[p]['palette'];S=loaded[s]['palette']
   palette={k:mix(P[k],S[k],.40) for k in P};palette['metal']=mix(palette['metal'],rgb(c),.25);palette['cloth']=S['cloth'];palette['accent']=S['accent']
   legendary=True
  else:
   data=json.loads((A/f'metallurgia/armor_designs/{mid}.json').read_text(encoding='utf8'))
   palette={k:rgb(v) for k,v in data['palette'].items()};legendary=data['legendary']
  gem=('Kind.GEM, "'+mid+'"') in text or 'crystal' in mid
  mat=dict(id=mid,name=readable_name(names[mid]),palette=palette,legendary=legendary,gem=gem,vanilla=False)
  loaded[mid]=mat;mats.append(mat)
 for mid,(name,glyph,structure,colors) in VANILLA.items():
  mats.append(dict(id=mid,name=name,palette=dict(zip(('metal','trim','cloth','accent','ivory','edge'),map(rgb,colors))),
                   legendary=False,gem=mid=='diamond',vanilla=True))
 assert len(mats)==69
 return mats

def panels():
 model=json.loads((ROOT/'tools/horse_native_v48.json').read_text())['armor'];seen=set();result=[]
 for face in model['mesh_faces']:
  uv=face['uv'];x=round(min(p[0] for p in uv)*4);y=round(min(p[1] for p in uv)*4);X=round(max(p[0] for p in uv)*4);Y=round(max(p[1] for p in uv)*4)
  part=face['part'];part='leg' if 'leg' in part else 'ear' if '_ear' in part else part.rsplit('/',1)[-1]
  key=(part,x,y,X,Y)
  if key not in seen:result.append(key);seen.add(key)
 return result

def paint(mat,index,regions,base):
 mid=mat['id'];glyph,style=VANILLA[mid][1:3] if mat['vanilla'] else PROFILES[mid]
 p=mat['palette'];alpha=np.array(base.getchannel('A'));roles=np.zeros((64,64),dtype=np.uint8)
 roles[alpha>0]=RID['metal'];shades=np.ones((64,64),dtype=float)
 def put(x,y,role):
  if 0<=x<64 and 0<=y<64 and alpha[y,x]:roles[y,x]=RID[role]
 glow='rune' if magical(mat) else 'gem' if mat['gem'] else 'trim'
 def armour_pattern(x,y,w,h):
  """Different plate structures; used on the shoulder, rump and greaves."""
  if style=='stitches':
   return 'ivory' if x in (0,w-1) and y%3==1 else 'trim' if y in (1,h-2) else 'binding'
  if style in ('scales','teeth','talons','flames'):
   u=(x+(y//3)%2)%3;v=y%3
   return 'edge' if v==2 and u!=1 else 'trim' if v==0 else 'metal'
  if style in ('facets','shards','geodes','lancets'):
   u=(x-y//2)%4;v=y%4
   return 'ivory' if u==0 and v<2 else 'gem' if u<2 else 'metal' if v!=3 else 'edge'
  if style in ('royal','filigree','ritual'):
   return 'trim' if (x+y)%4 in (0,1) else 'gem' if x==w//2 and y%4==2 else 'metal'
  if style in ('leaves','vines','roots','feathers','seraph'):
   return 'trim' if (x+y)%4==0 else glow if (x-y)%5==0 else 'metal'
  if style in ('monolith','bastion','guardian'):
   return 'edge' if y%5==0 or x==0 else 'trim' if y%5==1 and x%3==1 else 'metal'
  if style in ('constellation','aurora','duality','circuits','storm','eclipse'):
   return glow if (x*2+y+index)%7==0 else 'trim' if x==w//2 and y%3 else 'edge' if y%4==3 else 'metal'
  if style in ('tides','fins','folded','scallops'):
   return 'trim' if (x+y//2)%4==0 else 'edge' if (x-y//2)%5==0 else 'metal'
  if style in ('terraces','chevrons','lamellar'):
   return 'edge' if (y+x//2)%3==2 else 'trim' if (y+x//2)%3==0 else 'metal'
  return 'edge' if (y+index%3)%3==0 else 'ivory' if x==w//2 and y%3==1 else 'metal'
 for part,a,b,Aa,Bb in regions:
  w=Aa-a;h=Bb-b
  if not w or not h:continue
  for y in range(h):
   for x in range(w):
    role='metal';edge=min(x,y,w-x-1,h-y-1)
    if part=='body' and w==22 and h==10:
     # Bordered caparison, with metal shoulder and rump plates at its ends.
     role='cloth' if 4<=x<w-4 and 1<=y<h-1 else 'metal'
     if x in (3,w-4) or y in (0,h-1):role='trim'
     if edge==0 and (x+y+index)%3==0:role='edge'
     if x<4 or x>=w-4:
      role=armour_pattern(x if x<4 else w-1-x,y,4,h)
     if style in ('royal','filigree','ritual') and y in (1,h-2) and x%3==1:role='trim'
     if style in ('leaves','vines','roots','feathers','seraph') and y==h-2 and x%3!=0:role=glow
     # Different lower skirt cuts; no new geometry extends beyond the horse.
     if y==h-1 and 4<x<w-5 and (x+index)%max(3,3+index%3)==0:alpha[b+y,a+x]=0
    elif part=='body':
     role='metal'
     if x in (0,w-1) or y in (0,h-1):role='trim'
     if 2<=x<w-2 and (y+index)%7 in (0,1):role='binding'
     if x==w//2 and y%4!=0:role='trim'
    elif part=='leg':
     role=armour_pattern(x,y,w,h)
     if x==0 or x==w-1:role='edge' if style!='stitches' else 'binding'
     if style=='stitches' and x==w//2 and y%4==1:role='ivory'
    elif part in ('head_parts','head','upper_mouth'):
     if edge==0:role='trim'
     if x==w//2:role='gem' if mat['gem'] else 'trim'
     if y%4==index%4 and x in (1,w-2):role='ivory'
     if style=='stitches' and role=='metal':role='binding'
     if part=='head_parts' and y>3:
      if style in ('scales','teeth','geodes','shards','monolith','lamellar'):
       if (x+y//2)%3==0:role='edge'
       elif y%3==0:role='trim'
      elif style in ('leaves','vines','roots','feathers','seraph'):
       if (x-y)%4==0:role=glow
      elif style in ('circuits','storm','constellation','aurora','eclipse'):
       if (x+y//3)%4==0 and y%2:role=glow
    elif part=='mane':role='trim' if x==0 else 'metal'
    if style in ('facets','shards','geodes') and role=='metal' and (x+y//3+index)%5<2:role='gem'
    if style in ('folded','tides','fins','scales') and role=='metal' and (x+y//2+index)%5==0:role='trim'
    put(a+x,b+y,role);shades[b+y,a+x]=.86+.12*(1-y/max(1,h-1))
  if part=='body' and w==22 and h==10:
   # A large seven-pixel emblem on each flank, with a dark stitched surround.
   xx=a+(w-7)//2+(index%3-1);yy=b+2
   rows=GLYPHS[glyph]
   if index%2:rows=[r[::-1] for r in rows]
   for v,row in enumerate(rows):
    for u,char in enumerate(row):
     if char=='#':
      for dx,dy in ((-1,0),(1,0),(0,-1),(0,1)):put(xx+u+dx,yy+v+dy,'edge')
   for v,row in enumerate(rows):
    for u,char in enumerate(row):
     if char=='#':put(xx+u,yy+v,glow)
   # Separate stitched/riveted accents, with differing arrangements per ore.
   for k in range(1+index%3):
    put(a+2+k*2,b+2,'ivory');put(a+w-3-k*2,b+2,'trim')
  if part=='body' and w==10 and h==22 and a==22:
   # A unique seven-rivet/rune signature runs along the dorsal harness.
   marks=[(a+2,b+3+k*2) for k in range(7)]
   for k,(x,y) in enumerate(marks):
    if alpha[y,x]:put(x,y,glow if (index+1)&(1<<k) else 'edge')
  if part=='head' and w==6 and h==7:
   # Forehead diadem and a gem; the vanilla eye/nose openings stay untouched.
   for x in range(w):put(a+x,b+1,'trim')
   put(a+w//2,b+2,glow);put(a+w//2,b+3,'ivory')
  if part=='body' and w==10 and h==10:
   for y in range(2,7):put(a+w//2,b+y,glow)
   if glyph in ('cross','crown','shield','tower'):
    for x in range(2,8):put(a+x,b+4,'trim')
 # Native leather keeps its dyeable layer; buckles/stitches are a separate overlay.
 if mat['vanilla'] and mid=='leather':
  roles[(roles==RID['metal'])]=RID['binding']
 output=Image.new('RGBA',(64,64));mask=np.zeros((64,64),dtype=np.uint8)
 colors=dict(p,gem=mix(p['metal'],p['accent'],.6),rune=mix(p['accent'],p['ivory'],.23),binding=tone(p['cloth'],.8))
 for y in range(64):
  for x in range(64):
   if not alpha[y,x]:continue
   role=ROLES[int(roles[y,x])];c=colors.get(role,p['metal'])
   grain=1+(((x*13+y*17+index*11)%9)-4)*.009
   output.putpixel((x,y),(*tone(c,shades[y,x]*grain),255));mask[y,x]=roles[y,x]
 return output,mask,glyph,style

def save_pbr(texture,roles,mat,path):
 path.parent.mkdir(parents=True,exist_ok=True);texture.save(path)
 normal=Image.new('RGBA',(64,64),(128,128,255,255));spec=Image.new('RGBA',(64,64),(0,12,0,0))
 for role in ROLES[1:]:
  n,s=pbr_maps(texture,role,mat,0)
  mask=Image.fromarray(np.where(roles==RID[role],255,0).astype(np.uint8))
  normal.paste(n,(0,0),mask);spec.paste(s,(0,0),mask)
 normal.save(path.with_name(path.stem+'_n.png'));spec.save(path.with_name(path.stem+'_s.png'))

def icon(mat,index,base):
 p=mat['palette'];im=Image.new('RGBA',(16,16));raw=np.array(base.convert('RGBA'))
 for y in range(16):
  for x in range(16):
   if not raw[y,x,3]:continue
   edge=any(not(0<=x+u<16 and 0<=y+v<16) or raw[y+v,x+u,3]==0 for u,v in ((-1,0),(1,0),(0,-1),(0,1)))
   c=p['edge'] if edge else p['trim'] if (x+y+index)%5==0 else p['metal']
   if 5<=x<=10 and 8<=y<=12:c=p['cloth']
   if (x,y) in ((7+index%2,9),(8+index%2,10),(7+index%2,11)):c=p['accent']
   light=.74+float(max(raw[y,x,:3]))/255*.30;im.putpixel((x,y),(*tone(c,light),255))
 return im

def generate():
 z=ZipFile(r'C:/Users/Lorenzo/.gradle/caches/fabric-loom/26.3/minecraft-client.jar')
 import io
 source=lambda p:Image.open(io.BytesIO(z.read(p))).convert('RGBA')
 iron=source('assets/minecraft/textures/entity/equipment/horse_body/iron.png')
 item=source('assets/minecraft/textures/item/iron_horse_armor.png');assert item.size==(16,16)
 regions=panels();report=[];cases=[];signatures=set()
 mats=catalog()
 for index,mat in enumerate(mats):
  mid=mat['id'];vanilla=mat['vanilla'];prefix='minecraft' if vanilla else 'metallurgia'
  base=iron if not vanilla else source('assets/minecraft/textures/entity/equipment/horse_body/'+mid+'.png')
  if vanilla and mid=='leather':
   # Combined native coverage keeps the straps and panel beneath the un-dyed buckles.
   overlay=source('assets/minecraft/textures/entity/equipment/horse_body/leather_overlay.png')
   a=np.maximum(np.array(base.getchannel('A')),np.array(overlay.getchannel('A')))
   base.putalpha(Image.fromarray(a))
  tex,roles,glyph,style=paint(mat,index,regions,base)
  sig=hashlib.sha256(roles.tobytes()).hexdigest();assert sig not in signatures,(mid,'detail layout reused');signatures.add(sig)
  name=mid if vanilla else 'horse_v48/'+mid
  path=A/prefix/f'textures/entity/equipment/horse_body/{name}.png'
  if vanilla and mid=='leather':
   layer=Image.new('RGBA',(64,64));base_tex=tex.copy()
   for y in range(64):
    for x in range(64):
     if roles[y,x] in (RID['trim'],RID['ivory'],RID['gem'],RID['accent']):
      # Fixed-color rivets and stitching are immune to leather dye.
      layer.putpixel((x,y),tex.getpixel((x,y)));base_tex.putpixel((x,y),(0,0,0,0))
     elif base_tex.getpixel((x,y))[3]:
      v=max(165,min(235,round(sum(base_tex.getpixel((x,y))[:3])/3)+105));base_tex.putpixel((x,y),(v,v,v,255))
   save_pbr(base_tex,roles,mat,path)
   save_pbr(layer,roles,mat,path.with_name('leather_overlay.png'))
  else:save_pbr(tex,roles,mat,path)
  if not vanilla:
   resource='metallurgia:horse_v48/'+mid
   dump(A/'metallurgia/equipment/horse_v48'/f'{mid}.json',{'layers':{'horse_body':[{'texture':resource}]}})
   resource_icon='metallurgia:item/horse_v48/'+mid
   ipath=A/f'metallurgia/textures/item/horse_v48/{mid}.png';ipath.parent.mkdir(parents=True,exist_ok=True);icon(mat,index,item).save(ipath)
   dump(A/f'metallurgia/models/item/horse_v48/{mid}.json',{'parent':'minecraft:item/generated','textures':{'layer0':resource_icon}})
   parent=FUSIONS[mid][0] if mid in FUSIONS else mid
   held=A/f'metallurgia/models/item/voxel_v4/{parent}/horse_armor.json'
   cases.append({'when':mid,'model':{'type':'minecraft:select','property':'minecraft:display_context',
      'fallback':{'type':'minecraft:model','model':f'metallurgia:item/voxel_v4/{parent}/horse_armor'},
      'cases':[{'when':'gui','model':{'type':'minecraft:model','model':resource_icon}}]} if held.is_file() else {'type':'minecraft:model','model':resource_icon}})
  elif mid!='leather':
   ipath=A/f'minecraft/textures/item/{mid}_horse_armor.png';ipath.parent.mkdir(parents=True,exist_ok=True);icon(mat,index,item).save(ipath)
  else:
   # Preserve the native two-layer item tint contract as well.
   raw=source('assets/minecraft/textures/item/leather_horse_armor.png')
   out=icon(mat,index,raw);overlay=Image.new('RGBA',(16,16))
   for y in range(16):
    for x in range(16):
     c=out.getpixel((x,y))
     if not c[3]:continue
     if (x+y)%5==0:overlay.putpixel((x,y),(211,180,117,255));out.putpixel((x,y),(0,0,0,0))
     else:
      g=max(150,min(235,round(sum(c[:3])/3)+95));out.putpixel((x,y),(g,g,g,255))
   ipath=A/'minecraft/textures/item/leather_horse_armor.png';ipath.parent.mkdir(parents=True,exist_ok=True);out.save(ipath);overlay.save(ipath.with_name('leather_horse_armor_overlay.png'))
  # Keep the role map as review evidence; never package debug palettes into the mod.
  Image.fromarray(roles).save(W/f'{prefix}_{mid}_roles.png')
  report.append(dict(material=mid,namespace=prefix,name=mat['name'],emblem=glyph,platework=style,
                     detail_signature=sig,texture=str(path.relative_to(ROOT)).replace('\\','/'),resolution=[64,64],magical=magical(mat)))
 text=(ROOT/'src/main/java/com/metallurgia/metal/Metal.java').read_text(encoding='utf8')
 order=re.findall(r'^\s*[A-Z_]+\((?:Kind\.[A-Z_]+,\s*)?"([a-z_]+)"',text,re.M)
 cases.sort(key=lambda c:order.index(c['when']))
 node=lambda mid:next(c['model'] for c in cases if c['when']==mid)
 dump(ROOT/'src/generated/resources/assets/metallurgia/items/forged_horse_armor.json',{'model':{'type':'minecraft:select','property':'minecraft:component','component':'metallurgia:cast_metal','fallback':node('iron'),'cases':cases}})
 dump(W/'designs.json',report)
 print('Generated:',len(cases),'Metallurgia +',len(VANILLA),'vanilla; unique detail layouts:',len(signatures))

if __name__=='__main__':generate()
