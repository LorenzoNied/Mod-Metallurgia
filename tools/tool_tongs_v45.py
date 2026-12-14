"""Tongs with closed grip, visible pivot and jaws contacting the actual cup neck."""
import json,copy
from pathlib import Path
SIZES={'small':(6,2.5),'medium':(10,4),'large':(15,5.5)}
BOTTOM=14
def build(w,p):
 size=w.kind.removeprefix('tongs_') if w.kind!='tongs' else None
 p.head_y=10;stock=.65+p.D*.08
 # Leather keeps the paired reins together inside the player's palm.
 p.box('grip',8,.8,1.2,5.8,'binding',1)
 for s in (-1,1):
  p.line('reins',[(8+s*.35,0),(8+s*.35,5.6),(8+s*(1.15+(p.S-14)*.025),8.7),(8,10.5)],.65,'metal',stock,8+s*.12)
 p.box('butt',8,-.35,1.5,.65,'trim',1.2)
 p.box('pivot',8,9.5,2.4,2,'engraved',stock+1)
 for z in (7.1,8.9):p.box('pivot_pin',8,10.05,.8,.8,'trim',.3,z)
 for j in range(1+p.i%3):p.box('reins_band',8,1.5+j*1.35,1.35,.35,'trim',1.15)
 if size:
  height,r=SIZES[size];contact=BOTTOM+height-2.5
  for s in (-1,1):
   p.line('loaded_jaw',[(8,10.5),(8+s*(r+1.1),13),(8+s*(r+.25),contact-1.8),(8+s*(r+.25),contact+.15),(8+s*(r-.1),contact+.6)],.65,'metal',stock)
   p.box('jaw_pad',8+s*(r+.22),contact-.5,.55,1.25,'trim',stock+.3)
  w.tongs_contact=dict(size=size,neck_half_width=r,y=contact,cup_bottom=BOTTOM)
 else:
  r=1.9+(p.S-14)*.08
  for s in (-1,1):p.line('open_jaw',[(8,10.5),(8+s*2.7,14),(8+s*r,18),(8+s*r,21),(8+s*(r-.7),22)],.65,'metal',stock)
 p.decorate(y=10)
 if p.m['gem']:
  for s in (-1,1):p.poly('reins_crystal',[(8+s*1.0,7),(8+s*2.0,8.5),(8+s*.7,9)],'glass',.45)

def item_node(mid):
 plain=lambda k:{'type':'minecraft:model','model':f'metallurgia:item/weapons/{mid}/{k}'}
 entries=[];code=1
 for size in SIZES:
  for kind in ('ceramic','refractory'):
   entries.append(dict(threshold=code,model={'type':'minecraft:composite','models':[plain('tongs_'+size),{'type':'minecraft:model','model':f'metallurgia:item/tool_accessories/tongs_{size}_{kind}'}]}));code+=1
 return {'type':'minecraft:range_dispatch','property':'metallurgia:held_crucible','fallback':plain('tongs'),'entries':entries}

def write_cups(assets):
 from generate_weapons import dump
 # Same cup geometry and clay/band textures as the existing crucible item.
 reference=json.loads((assets/'models/item/weapons/copper/tongs.json').read_text(encoding='utf8'))['display']
 for size in SIZES:
  for kind in ('ceramic','refractory'):
   stem='crucible_'+size+('_banded' if kind=='refractory' else '')
   m=json.loads((assets/f'models/item/{stem}.json').read_text(encoding='utf8'))
   m['textures']['crucible']='metallurgia:block/crucible_'+kind;m['display']=copy.deepcopy(reference)
   for e in m['elements']:
    for key in ('from','to'):e[key][1]+=BOTTOM
   m['metallurgia:tongs_cup']=dict(size=size,kind=kind,bottom=[8,BOTTOM,8])
   dump(assets/f'models/item/tool_accessories/tongs_{size}_{kind}.json',m)
