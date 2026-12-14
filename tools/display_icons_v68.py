"""Crisp 32px inventory-only icons for all seventeen display furniture items."""
from pathlib import Path
from zipfile import ZipFile
import json,hashlib
from PIL import Image,ImageDraw,ImageFont
ROOT=Path(__file__).resolve().parents[1];W=ROOT/'work/inventory_v68';S=W/'stage';O=W/'previews';O.mkdir(parents=True,exist_ok=True)
WOODS={'oak':(139,98,53),'spruce':(92,66,41),'dark_oak':(67,45,32)}
KINDS={'wall_mount':'Suporte de parede','shield_mount':'Suporte de escudo','katana_rack':'Suporte de katanas','armory_rack':'Armeiro','ingot_shelf':'Prateleira de lingotes'}
def color(c,delta):return tuple(max(0,min(255,v+delta)) for v in c)+(255,)
def write(p,d):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
class Icon:
 def __init__(self,wood=None):
  self.im=Image.new('RGBA',(32,32));self.d=ImageDraw.Draw(self.im);self.base=WOODS.get(wood,(82,94,109));self.out=(24,26,33,255)
  self.gold=(207,159,74,255);self.gold_hi=(247,213,137,255);self.steel=(152,177,188,255);self.dark=(42,51,66,255)
 def rect(self,box,c):self.d.rectangle(box,fill=c)
 def line(self,points,c,w=1):self.d.line(points,fill=c,width=w)
 def poly(self,points,c,outline=None):self.d.polygon(points,fill=c,outline=outline)
 def board(self,x,y,w,h,grain=True):
  self.rect((x,y,x+w-1,y+h-1),self.out);self.rect((x+1,y+1,x+w-2,y+h-2),color(self.base,0))
  self.line([(x+1,y+1),(x+w-2,y+1)],color(self.base,49));self.line([(x+w-2,y+2),(x+w-2,y+h-2)],color(self.base,-25))
  if grain:
   for j in range(y+3,y+h-1,4):self.line([(x+2,j),(x+w-3,j)],color(self.base,-17))
   if w>10 and h>7:self.line([(x+3,y+3),(x+6,y+3)],color(self.base,23))
 def foot(self,x=3,y=26,w=25):
  self.poly([(x,y),(x+4,y-2),(x+w-1,y-2),(x+w-1,y+1),(x+w-5,y+3),(x,y+3)],color(self.base,-20),self.out)
  self.poly([(x+1,y),(x+4,y-1),(x+w-2,y-1),(x+w-5,y+1),(x+1,y+1)],color(self.base,26))
  self.line([(x+1,y+2),(x+w-5,y+2)],color(self.base,-4))
 def rivet(self,x,y):self.rect((x,y,x+1,y+1),self.gold);self.im.putpixel((x,y),self.gold_hi)
 def wall_mount(self):
  self.poly([(7,6),(10,3),(27,3),(27,23),(24,26),(7,26)],color(self.base,-28),self.out)
  self.board(4,6,21,21);self.line([(25,7),(25,23)],color(self.base,20))
  for x in (7,20):
   self.rivet(x,8);self.rivet(x,22)
  self.rect((9,11,12,17),self.dark);self.rect((10,11,11,15),self.steel);self.rect((8,16,11,18),self.dark);self.im.putpixel((8,16),self.steel)
  self.rect((17,11,20,17),self.dark);self.rect((18,11,19,15),self.steel);self.rect((16,16,19,18),self.dark);self.im.putpixel((16,16),self.steel)
  self.line([(10,23),(16,23)],color(self.base,27))
 def shield_mount(self):
  shape=[(11,3),(22,3),(27,8),(27,23),(22,28),(11,28),(5,22),(5,9)]
  self.poly(shape,color(self.base,-24),self.out)
  self.poly([(10,5),(21,5),(25,9),(25,22),(20,26),(10,26),(6,22),(6,10)],self.gold)
  self.poly([(11,7),(20,7),(23,10),(23,21),(19,24),(11,24),(8,21),(8,11)],color(self.base,5))
  for y in (12,17,21):self.line([(9,y),(22,y)],color(self.base,-20))
  self.poly([(14,11),(18,11),(20,14),(20,19),(17,21),(13,19),(12,15)],self.out)
  self.rect((14,12,17,17),self.steel);self.rect((13,17,18,19),self.dark);self.rivet(10,9);self.rivet(21,21)
 def katana_rack(self):
  self.foot()
  for x in (7,23):
   self.board(x,5,4,21,False);self.rect((x,4,x+3,6),self.gold);self.im.putpixel((x+1,4),self.gold_hi)
   for y in (12,20):
    self.poly([(x-3,y-2),(x-2,y+2),(x+2,y+2),(x+3,y-2),(x+2,y-2),(x+1,y),(x-1,y),(x-2,y-2)],color(self.base,35),self.out)
    self.line([(x-1,y+1),(x+1,y+1)],self.gold)
  self.line([(9,25),(24,25)],self.gold)
 def armory_rack(self):
  self.foot(2,26,28)
  for x in (5,25):self.board(x,5,4,22,False);self.rivet(x+1,7);self.rivet(x+1,23)
  self.board(4,4,25,5,False);self.line([(6,5),(26,5)],self.gold)
  self.board(7,13,19,4,False)
  for x in (9,14,19,24):self.rect((x-1,15,x+1,19),self.dark);self.line([(x,15),(x,18)],self.steel);self.im.putpixel((x-1,18),self.gold)
  self.rect((9,24,25,25),self.dark)
 def ingot_shelf(self):
  self.poly([(6,5),(10,2),(28,2),(28,25),(24,29),(6,29)],color(self.base,-30),self.out)
  self.rect((7,6,24,27),color(self.base,-39))
  for x in (4,25):self.board(x,5,3,25,False)
  for y in (5,16,27):
   self.poly([(5,y),(9,y-3),(27,y-3),(26,y+1),(5,y+1)],color(self.base,32),self.out)
   self.line([(7,y),(24,y)],color(self.base,3))
  for x,y in ((5,7),(26,7),(5,26),(26,26)):self.im.putpixel((x,y),self.gold)
 def pedestal(self):
  for x,y,w,h in [(3,23,26,6),(6,18,20,7),(9,11,14,9)]:
   self.poly([(x,y),(x+4,y-3),(x+w-1,y-3),(x+w-1,y+h-3),(x+w-5,y+h),(x,y+h)],(66,75,92,255),self.out)
   self.rect((x+1,y+1,x+w-6,y+h-1),(91,102,118,255))
   self.poly([(x+1,y),(x+4,y-2),(x+w-2,y-2),(x+w-5,y)],(137,148,160,255))
  self.poly([(10,11),(14,8),(22,8),(18,12),(10,12)],(87,37,55,255),self.out)
  self.line([(13,10),(18,10)],(32,29,39,255));self.rivet(14,16)
  self.line([(8,25),(13,25)],(139,149,161,255));self.line([(18,22),(22,22)],(125,137,153,255))
 def display_case(self):
  # Uniform translucent panes: no scratches, diagonal shine or internal seams.
  self.poly([(8,7),(13,3),(25,6),(25,24),(20,28),(8,24)],(166,215,234,34))
  self.poly([(8,7),(13,3),(25,6),(20,10)],(166,215,234,42))
  self.poly([(13,4),(25,7),(25,23),(13,21)],(166,215,234,25))
  for x,y in [(12,4),(24,7)]:
   self.line([(x,y),(x,24)],self.dark,2);self.line([(x,y+1),(x,22)],self.steel)
  self.poly([(3,25),(8,22),(28,24),(28,28),(23,31),(3,29)],(65,75,89,255),self.out)
  self.poly([(4,25),(9,23),(27,25),(23,28),(4,27)],(124,138,151,255))
  self.poly([(7,23),(11,21),(25,23),(21,26),(7,25)],(77,31,48,255),self.out)
  for x,y in [(7,7),(20,10)]:
   self.line([(x,y),(x,25)],self.dark,2);self.line([(x,y+1),(x,23)],self.steel)
   self.rivet(x-1,y);self.rivet(x-1,23)
  self.line([(7,7),(12,3),(25,6),(20,10),(7,7)],self.dark,2)
  self.line([(8,7),(12,4),(24,6),(20,9),(8,7)],self.gold)
  self.rivet(14,23)
class ExistingModels:
 def __init__(self,root):self.root=root
 def __enter__(self):return self
 def __exit__(self,*args):return False
 def read(self,path):
  node=json.loads((self.root/'src/generated/resources'/path).read_text(encoding='utf8'))
  model=node['model']
  if model.get('type')=='minecraft:select' and model.get('property')=='minecraft:display_context':node['model']=model['fallback']
  return json.dumps(node).encode('utf8')

def generate():
 rows=[];baseline=O/'metallurgia-asas-ajustadas-v67-0.1.0.jar'
 with ExistingModels(ROOT) as z:
  for wood in [*WOODS,None]:
   kinds=KINDS if wood else {'stone_pedestal':'Pedestal','display_case':'Vitrine'}
   for kind,label in kinds.items():
    name=wood+'_'+kind if wood else kind;icon=Icon(wood);getattr(icon,'pedestal' if kind=='stone_pedestal' else kind)()
    path=S/f'src/main/resources/assets/metallurgia/textures/item/display_icons_v68/{name}.png';path.parent.mkdir(parents=True,exist_ok=True);icon.im.save(path)
    model='metallurgia:item/display_icons_v68/'+name
    write(S/f'src/main/resources/assets/metallurgia/models/item/display_icons_v68/{name}.json',{'parent':'minecraft:item/generated','textures':{'layer0':model}})
    previous=json.loads(z.read('assets/metallurgia/items/'+name+'.json'))['model']
    write(S/f'src/generated/resources/assets/metallurgia/items/{name}.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':'gui','model':{'type':'minecraft:model','model':model}}],'fallback':previous}})
    rows.append(dict(id=name,label=label,wood=wood,sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
 write(W/'icons-manifest.json',rows);print('Generated '+str(len(rows))+' inventory PNGs, models and context selectors',flush=True)
 return rows
def preview(rows):
 im=Image.new('RGB',(1510,1000),'#192432');d=ImageDraw.Draw(im)
 def font(n,bold=False):return ImageFont.truetype('C:/Windows/Fonts/'+('arialbd.ttf' if bold else 'arial.ttf'),n)
 d.text((35,25),'METALLURGIA / ÍCONES DOS EXPOSITORES — V68',font=font(29,True),fill='#E5E9EF')
 d.text((35,70),'Texturas próprias para inventário • 32 × 32 pixels • sem suavização',font=font(20),fill='#A6BBCD')
 for i,row in enumerate(rows):
  col=i%5;line=i//5;x=30+col*295;y=130+line*205
  d.rounded_rectangle((x,y,x+275,y+190),radius=8,fill='#263448',outline='#40536A',width=2)
  d.rectangle((x+82,y+12,x+192,y+122),fill='#465161',outline='#111B2A',width=3)
  icon=Image.open(S/f'src/main/resources/assets/metallurgia/textures/item/display_icons_v68/{row["id"]}.png').resize((96,96),Image.Resampling.NEAREST)
  im.paste(icon,(x+89,y+20),icon)
  d.text((x+12,y+133),row['label'],font=font(18,True),fill='#E5DCCC')
  material={'oak':'Carvalho','spruce':'Abeto','dark_oak':'Carvalho escuro',None:'Pedra e metal'}[row['wood']]
  d.text((x+12,y+160),material,font=font(17),fill='#A7BDCD')
 d.text((35,966),'Os modelos colocados no mundo e as poses dos itens na mão permanecem iguais.',font=font(19),fill='#9CB0C1');im.save(O/'expositores-v68-inventario.png')
if __name__=='__main__':preview(generate())
