"""Original, pixel-density-correct fantasy armory. Python 3 + Pillow.

Run from any directory. No assets from reference mods are used. Explicit material
profiles control silhouette; armor_designs supplies the already approved palette.
The atlas packer gives each face one texel per model unit, irrespective of atlas size.
"""
from pathlib import Path
import json, re, math, hashlib, argparse, copy
from PIL import Image

ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'src/main/resources/assets/metallurgia'
GEN=ROOT/'src/generated/resources/assets/metallurgia'
REPORT=ROOT/'art/weapons'

# blade shape, guard, length, width, narrative identity. No material is a tint fallback.
PROFILES={
 'tin':('straight','bar',.90,.82,'folha martelada e rebites de estanho'),
 'lead':('cleaver','block',.86,1.30,'contrapesos maciÃ§os de chumbo'),
 'zinc':('taper','angled',.94,.88,'nervuras e recortes galvanizados'),
 'silver':('leaf','crescent',1.00,.88,'caÃ§ador lunar, prata lavrada'),
 'nickel':('straight','basket',.98,.94,'guarda industrial e reforÃ§os acetinados'),
 'cobalt':('saber','wing',1.08,.90,'barbatanas azuis de falcÃ£o'),
 'titanium':('taper','fork',1.10,.82,'perfil aerado e espinha leve'),
 'platinum':('leaf','crown',1.08,.92,'filigrana nobre de platina'),
 'brasanium':('flame','horn',1.13,1.10,'escÃ³ria negra com fissuras incandescentes'),
 'umbralium':('hook','crescent',1.13,1.02,'gume de ceifador e lua sombria'),
 'tungsten':('cleaver','block',1.05,1.48,'massa escura, placas de impacto'),
 'astralium':('forked','star',1.23,1.02,'lÃ¢mina de cometa e cartografia astral'),
 'chromium':('taper','basket',1.02,.90,'arestas cromadas em ponta de lanÃ§a'),
 'bismuth':('terrace','step',.96,1.13,'degraus geomÃ©tricos iridescentes'),
 'orichalcum':('wave','crescent',1.10,1.08,'marÃ©s antigas e bronze oceÃ¢nico'),
 'mithril':('leaf','wing',1.16,.84,'penas Ã©lficas de gelo azulado'),
 'adamantite':('serrated','horn',1.12,1.34,'dentes de dragÃ£o rubro'),
 'luminium':('leaf','sun',1.12,.94,'broto luminoso e nervuras de folha'),
 'ignite':('flame','horn',1.23,1.23,'coraÃ§Ã£o vulcÃ¢nico em obsidiana'),
 'glacite':('forked','fork',1.24,1.05,'presas de gelo e canais azuis'),
 'umbrite':('hook','horn',1.22,1.12,'eclipse negro com lÃ¢mina espectral'),
 'solarite':('leaf','sun',1.25,1.12,'regalia solar com gume de aurora'),
 'fulgurite':('serrated','star',1.25,.98,'raio assimÃ©trico, circuitos violetas'),
 'abyssite':('wave','crescent',1.24,1.20,'barbatanas abissais e pÃ©rola azul'),
 'resolvite':('straight','crown',1.25,1.05,'bastiÃ£o branco e selo de vontade'),
 'couragite':('cleaver','wing',1.22,1.20,'asas de leÃ£o e aÃ§o dourado'),
 'furorite':('serrated','horn',1.21,1.40,'presas carmesins e coraÃ§Ã£o em brasa'),
 'esperite':('leaf','wing',1.26,1.00,'ramos de esperanÃ§a e luz esmeralda'),
 'gold':('leaf','sun',.96,1.02,'ouro cerimonial com guarda em disco'),
 'copper':('leaf','angled',.94,1.00,'folha de cobre, encaixes de bronze'),
 'iron':('straight','bar',1.00,1.00,'espada de guarda, aÃ§o escurecido nas juntas'),
 'bronze':('leaf','crescent',.99,1.11,'folha antiga e volutas de bronze'),
 'brass':('taper','basket',1.00,.98,'cesto de latÃ£o e rebites decorativos'),
 'electrum':('wave','sun',1.05,1.02,'liga bicolor com raios de Ã¢mbar'),
 'steel':('straight','angled',1.08,1.10,'lÃ¢mina temperada e guarda de cavaleiro'),
 'nickel_steel':('cleaver','fork',1.09,1.16,'espinha reforÃ§ada e ombros escalonados'),
 'tungsten_carbide':('terrace','block',1.14,1.58,'monÃ³lito de cerco e anÃ©is pesados'),
 'aurorite':('wave','star',1.28,1.06,'arco da aurora e constelaÃ§Ãµes lilÃ¡s'),
 'stainless_steel':('taper','wing',1.08,.96,'duplo bisel de aÃ§o claro'),
 'damascus_steel':('saber','angled',1.17,1.08,'gume ondulado de aÃ§o dobrado'),
 'vaporite':('flame','fork',1.28,1.18,'duas metades: chama rosa e gelo azul'),
 'eclipsite':('hook','sun',1.29,1.22,'anel partido de sol e sombra'),
 'tempestite':('wave','star',1.30,1.14,'raio e marÃ© em espiral'),
 'jade':('leaf','step',1.07,1.16,'jade entalhada, disco bi e motivos de dragÃ£o'),
 'ruby':('diamond','crown',1.09,1.12,'coraÃ§Ã£o lapidado em engaste real'),
 'sapphire':('wave','wing',1.11,1.04,'safira azul royal e aletas de marÃ©'),
 'topaz':('diamond','sun',1.10,1.08,'cortes de Ã¢mbar e pontas de falcÃ£o'),
 'emerald':('terrace','step',1.13,1.06,'terraÃ§os de esmeralda e arabescos verdes'),
 'amethyst':('forked','crescent',1.12,1.10,'geodo violeta e agulhas de ametista'),
 'quartz':('taper','fork',1.04,1.18,'quartzo leitoso com nervuras avermelhadas'),
 'ethereal_crystal':('seraph','wing',1.31,1.13,'SERAFIM: penas de cristal e relicÃ¡rio de marfim'),
 'blood_crystal':('fang','horn',1.27,1.47,'DRAGÃƒO: presa rubra, coraÃ§Ã£o e espinhos demonÃ­acos'),
 'void_crystal':('broken','crescent',1.34,1.25,'ESPECTRO: gume partido e constelaÃ§Ã£o suspensa'),
 'solar_crystal':('radiant','sun',1.32,1.30,'IMPERADOR: coroa radial e cristal de sol'),
 'glacial_crystal':('prism','fork',1.35,1.23,'DRACÃ”NICO: garra prismÃ¡tica com lÃ¢mina bifurcada'),
 'spirit_crystal':('ritual','step',1.33,1.17,'SAMURAI: guarda torii, jade espiritual e talismÃ£s'),
}
HEAVY={'greatsword','warhammer','war_axe','anchor','thunder_hammer','halberd','scythe'}
POLES={'pike','halberd','glaive','scythe','lance','trident'}
SMALL={'dagger','stiletto','throwing_knife','claws','throwing_axe'}
SWORD={'longsword','katana','rapier','greatsword','dagger','stiletto','throwing_knife','double_blade'}

def dump(path,data):
 path.parent.mkdir(parents=True,exist_ok=True)
 path.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':')),encoding='utf-8')
def rgb(s):return tuple(bytes.fromhex(s.lstrip('#')))
def mix(a,b,t):return tuple(round(x*(1-t)+y*t) for x,y in zip(a,b))
def bright(c,k):return tuple(max(0,min(255,round(x*k))) for x in c)
def seed(s):return int(hashlib.sha256(s.encode()).hexdigest()[:8],16)

def readable_name(s):
 # A few historical display labels were saved through Windows-1252 twice.
 for _ in range(3):
  previous=s
  for encoding in ('cp1252','latin1'):
   try:s=s.encode(encoding).decode('utf-8');break
   except UnicodeError:pass
  if s==previous:break
 return s
def grip_local(weapon):
 sy=.8+.2*weapon.m['length']
 y=3.5*sy if weapon.kind=='chakram' else 9*sy if weapon.kind=='arrow' else weapon.hilt/2
 if weapon.kind=='arrow' and hasattr(weapon,'arrow_length'):y=8-weapon.arrow_length*.55
 return [weapon.shift[0],y+weapon.shift[1]-8,weapon.shift[2]]

def fit_hands(weapon,display):
 # Vanilla's hand layer rotates X=-90 and Y=180 before item transforms.
 # Compensate that basis, and rotate the grip before translating it to the hand.
 k=weapon.kind;grip=grip_local(weapon)
 if k=='shield':grip=[0,0,2]
 lean=75 if k=='bow' and not weapon.draw else 90 if k=='double_blade' else 75 if k=='lance' else 12
 for hand,angle in [('righthand',-lean),('lefthand',lean)]:
  if k.startswith('crossbow'):
   rotation=[0,0,0];translation=[-grip[0],-grip[1],-grip[2]]
  else:
   a=math.radians(angle);x=math.cos(a)*grip[0]-math.sin(a)*grip[1];z=math.sin(a)*grip[0]+math.cos(a)*grip[1]
   rotation=[90,0,angle];translation=[-x,grip[2],-z]
  display['thirdperson_'+hand]={'rotation':rotation,'translation':[round(v,5) for v in translation],'scale':[1,1,1]}
 # ItemTransform already mirrors translation X and rotation Y/Z for a left hand.
 display['thirdperson_lefthand']=copy.deepcopy(display['thirdperson_righthand'])

def fit_bow_first(weapon,display):
 grip=[weapon.shift[0],weapon.hilt/2+weapon.shift[1]-8,weapon.shift[2]]
 for hand,angle,offset in [('righthand',-55,-2),('lefthand',55,2)]:
  a=math.radians(angle);s=.36
  rotated=[math.cos(a)*grip[0]+math.sin(a)*grip[2],grip[1],-math.sin(a)*grip[0]+math.cos(a)*grip[2]]
  display['firstperson_'+hand]={'rotation':[0,angle,0],'translation':[round(offset-s*rotated[0],5),round(-s*rotated[1],5),round(-s*rotated[2],5)],'scale':[s]*3}
 display['firstperson_lefthand']=copy.deepcopy(display['firstperson_righthand'])
 if weapon.draw:
  # Compensate the native bow-use transform so the nocked arrow points through
  # the aiming line. In 26.3 that transform includes Y=+35.3 then Y=-45.
  import numpy as np
  def rotation(axis,angle):
   a=math.radians(angle);r=np.eye(3);i,j=[q for q in range(3) if q!=axis];r[i,i]=r[j,j]=math.cos(a);r[i,j]=-math.sin(a);r[j,i]=math.sin(a)
   return r.T if axis==1 else r
  shaft=next(b for b in weapon.boxes if b['name']=='nocked_arrow_shaft')
  nock=np.array([shaft['to'][0],(shaft['from'][1]+shaft['to'][1])/2,(shaft['from'][2]+shaft['to'][2])/2])-8
  p=(weapon.draw-1)/7;s=.44
  for hand,sign in [('righthand',1),('lefthand',-1)]:
   nativeR=rotation(0,-13.935)@rotation(1,sign*35.3)@rotation(2,sign*-9.785)
   B=nativeR@np.diag([1,1,1+.2*p])@rotation(1,-45*sign)
   u,_,vt=np.linalg.svd(np.linalg.inv(B)@rotation(1,-90));r=u@vt
   angles=[math.degrees(math.atan2(-r[1,2],r[2,2])),math.degrees(math.asin(max(-1,min(1,r[0,2])))),math.degrees(math.atan2(-r[0,1],r[0,0]))]
   origin=np.array([sign*(.56-.2785682),-.52+.18344387,-.72+.15731531])+nativeR@np.array([0,0,.04*p])
   target=np.array([0,-.025,-.72+.15*p])
   translation=16*np.linalg.solve(B,target-origin)-s*(r@nock)
   if sign<0:angles[1]*=-1;angles[2]*=-1;translation[0]*=-1
   display['firstperson_'+hand]={'rotation':[round(a,5) for a in angles],'translation':[round(v,5) for v in translation],'scale':[s]*3}

def fit_first(weapon,display):
 if weapon.kind=='shield':return
 grip=grip_local(weapon)
 for hand,sign in [('righthand',1),('lefthand',-1)]:
  if weapon.kind.startswith('crossbow'):
   r=[-90,0,0];rotated=[grip[0],grip[2],-grip[1]];s=.67
  else:
   r=[0,-55*sign,12*sign];a=math.radians(r[1]);b=math.radians(r[2]);s=.64 if weapon.kind in HEAVY else .72
   x=math.cos(b)*grip[0]-math.sin(b)*grip[1];y=math.sin(b)*grip[0]+math.cos(b)*grip[1]
   rotated=[math.cos(a)*x+math.sin(a)*grip[2],y,-math.sin(a)*x+math.cos(a)*grip[2]]
  display['firstperson_'+hand]={'rotation':r,'translation':[round(.5*sign-s*rotated[0],5),round(-s*rotated[1],5),round(-s*rotated[2],5)],'scale':[s]*3}
 display['firstperson_lefthand']=copy.deepcopy(display['firstperson_righthand'])

def materials():
 from fusion_weapons_v57 import register,FUSIONS,palette
 register()
 # Also supports this file's CLI module (__main__) without depending on import order.
 import generate_weapons as registered
 from nether_weapon_profiles import PROFILES as NETHER_PROFILES, register as register_nether
 register_nether(registered)
 PROFILES.update({k:v for k,v in registered.PROFILES.items() if k in FUSIONS or k in NETHER_PROFILES})
 text=(ROOT/'src/main/java/com/metallurgia/metal/Metal.java').read_text(encoding='utf-8')
 result=[]
 for key in PROFILES:
  armor=json.loads((ASSETS/f'armor_designs/{key}.json').read_text(encoding='utf-8'))
  stats=json.loads((ROOT/f'src/generated/resources/data/metallurgia/metallurgia/metal_stats/{key}.json').read_text(encoding='utf-8'))
  shape,guard,length,width,motif=PROFILES[key]
  rank=stats['attack_bonus'];legendary=armor['legendary'];gem='Kind.GEM, "'+key+'"' in text
  name_match=re.search(r'"'+key+r'", "[^"]+", "([^"]+)"',text)
  result.append(dict(id=key,name=readable_name(name_match.group(1)),palette={k:rgb(v) for k,v in armor['palette'].items()},
    shape=shape,guard=guard,length=length,width=width,motif=motif,rank=rank,
    legendary=legendary,gem=gem,crystal=key.endswith('_crystal'),style=armor['style']))
 for material in result:
  if material['id'] in FUSIONS:
   material.update(palette=palette(material['id']),legendary=True,gem=material['id'].endswith('_crystal'))
 return result

class Weapon:
 def __init__(self,mat,kind,phase=0,draw=0):
  self.m,self.kind,self.phase,self.draw=mat,kind,phase,draw;self.boxes=[];self.meshes=[];self.shift=[0,0,0]
  self.s=seed(mat['id']);self.epic=mat['legendary'] or mat['rank']>=5
  self.hilt=5 if kind not in SMALL else 3
 def box(self,name,a,b,role='metal',rot=0,axis='z',pivot=None,moving=False):
  if any(y<=x for x,y in zip(a,b)):raise ValueError((name,a,b))
  item=dict(name=name,**{'from':[round(v,4) for v in a],'to':[round(v,4) for v in b]},role=role,moving=moving)
  if rot:item['rotation']={'origin':pivot or [round((x+y)/2,4) for x,y in zip(a,b)],'axis':axis,'angle':rot,'rescale':False}
  self.boxes.append(item)
 def c(self,name,x,y,w,h,role='metal',z=8,d=1,rot=0,moving=False):
  self.box(name,[x-w/2,y,z-d/2],[x+w/2,y+h,z+d/2],role,rot,moving=moving)
 def diamond(self,name,x,y,size,role='gem',z=8,d=1,moving=False):self.c(name,x,y-size/2,size,size,role,z,d,45,moving)
 def beam(self,name,a,b,width,role='blade',d=1):
  dx,dy=b[0]-a[0],b[1]-a[1];length=math.hypot(dx,dy)
  self.c(name,(a[0]+b[0])/2,(a[1]+b[1])/2-length/2,width,length+.15,role,d=d,rot=-math.degrees(math.atan2(dx,dy)))
 def grip(self,h=5,pole=False):
  self.hilt=h
  self.c('tang',8,0,1.2,h+1,'edge',d=1.2)
  self.c('bound_grip',8,.5,1.7 if pole else 2,h-.5,'cloth',d=1.6)
  self.c('pommel',8,-.5,2.5,1,'trim',d=2)
  self.c('ferrule',8,h-.4,2.5,.9,'trim',d=2)
  if self.epic:self.diamond('pommel_seal',8,0,1.1,'rune',z=6.9,d=.5)
 def guard(self,y,w=8):
  g=self.m['guard'];ep=self.epic
  self.c('guard_cross',8,y,w,1.1,'trim',d=2)
  if g in ('angled','wing','horn','fork','star','crescent'):
   for side in (-1,1):
    angle=(45 if g in ('horn','star') else 22.5)*side*(-1 if g=='crescent' else 1)
    self.c('quillon_'+str(side),8+side*w*.48,y-.1,1.5,3.8 if ep else 2.5,'trim',d=1.8,rot=angle)
    if ep:self.c('guard_inlay_'+str(side),8+side*w*.48,y+.4,.7,2,'rune',z=6.85,d=.4,rot=angle)
  elif g in ('sun','crown','step'):
   for side in (-1,1):
    self.c('guard_crown_'+str(side),8+side*w*.33,y+1,1.2,2.5,'trim',d=1.7,rot=-22.5*side if g=='sun' else 0)
   if g=='step':self.c('torii_roof',8,y+2.5,w+1,.9,'trim',d=2)
  elif g=='basket':
   self.c('knuckle_bow',8+w*.48,y-3,1,3,'trim',d=1)
   self.c('knuckle_base',8+w*.28,y-3,w*.45,.8,'trim',d=1)
  elif g=='block':
   for side in (-1,1):self.c('counterweight_'+str(side),8+side*w*.45,y-.5,2.6,2,'edge',d=2.8)
  self.diamond('guard_jewel',8,y+.8,2.2 if ep else 1.5,'gem' if self.m['gem'] or ep else 'metal',z=6.65,d=.7)
 def shape(self,t):
  s=self.m['shape'];a=math.sin(math.pi*t)
  width={'straight':1-.35*t,'taper':1-.65*t,'leaf':.60+.58*a,'saber':.84-.30*t,'cleaver':1.12-.12*t,
   'flame':.72+.32*a+.16*math.sin(6*math.pi*t),'hook':.78+.25*a,'forked':1-.12*t,'terrace':1.1-.16*int(t*4),
   'wave':.9+.14*math.sin(t*4*math.pi),'serrated':1.06+(.20 if int(t*7)%2==0 else -.05),'diamond':.50+.70*a,
   'seraph':.55+.7*a,'fang':1.18-.5*t,'broken':1.05-.28*t,'radiant':.72+.50*a,'prism':.60+.58*a,'ritual':.92-.28*t}[s]
  offset=0
  if s in ('saber','ritual'):offset=1.6*t*t
  if s in ('hook','fang'):offset=-2*t*t
  if s in ('flame','wave'):offset=.5*math.sin(t*math.pi*3)
  if s=='seraph':offset=.9*math.sin(t*math.pi)
  return width,offset
 def blade(self,y,length,width,x=8,sign=1):
  n=max(4,math.ceil(length/2));segment=length/n
  for i in range(n):
   t=i/n;factor,offset=self.shape(t);w=width*factor
   if i==n-1:w*=.53
   yy=y+sign*i*segment
   lo=min(yy,yy+sign*(segment+.03));hi=max(yy,yy+sign*(segment+.03))
   # A solid central tang keeps the fractured crystal functional and visually connected.
   if self.m['shape']=='broken' and i in (n-3,n-1):
    self.c('void_bridge',x+offset,lo,w*.34,hi-lo,'glass',d=.7)
    lo+=.30;hi-=.22
   self.c('blade_facet_'+str(i),x+offset,lo,w,hi-lo,'crystal_blade' if self.m['gem'] else 'blade',d=1.15 if self.m['gem'] else .85)
   if i<n-2:
    self.c('raised_ridge_'+str(i),x+offset,lo,max(.7,w*.32),hi-lo,'metal',d=1.45)
   if self.epic and i%3==1:
    self.diamond('engraved_rune_'+str(i),x+offset,(lo+hi)/2,.8,'rune',z=7.21,d=.20)
   if self.m['crystal'] and i%3==0:
    self.c('glass_facet_'+str(i),x+offset+w*.31,lo,max(.5,w*.21),hi-lo,'glass',z=7.48,d=.45)
  if self.m['shape'] in ('serrated','fang','flame'):
   for i in range(3 if self.epic else 1):self.c('backward_fang',x-width*.55,y+length*(.20+i*.22),1.4,2.4,'blade',d=.7,rot=-45)
 def adorn(self,y,w=5):
  if not self.epic and not self.m['gem']:return
  s=self.m['shape']
  if s in ('seraph','prism','radiant','broken'):
   for side in (-1,1):
    bob=math.sin(self.phase*math.pi/2+side)*.32
    self.diamond('hovering_prism_'+str(side),8+side*(w/2+1.3),y+1+bob,1.5,'rune',d=.8,moving=True)
  if s=='seraph':
   for side in (-1,1):
    for i in range(3):self.c('seraph_feather',8+side*(2+i*.9),y-i*.9,1.25,3.2,'ivory',d=.7,rot=-side*45)
  elif s in ('fang','hook'):
   for side in (-1,1):self.c('dragon_horn',8+side*2.5,y-.7,1.3,4,'trim',d=1.5,rot=side*22.5)
  elif s=='radiant':
   for i in range(8):
    a=i*math.pi/4;self.diamond('sun_ray',8+math.cos(a)*3.3,y+math.sin(a)*3.3,1,'rune',z=8,d=.8)
  elif s=='ritual':
   for side in (-1,1):
    self.c('talisman_cord',8+side*3,y-3,.5,3,'trim',d=.5)
    self.c('ofuda_talisman',8+side*3,y-5.5,1.5,2.5,'ivory',d=.4,rot=side*22.5)
  elif s=='prism':
   for side in (-1,1):self.c('frozen_fang',8+side*2,y,1,4.5,'glass',d=1.2,rot=side*22.5)
 def signature(self):
  """Large crystal silhouettes, beyond the palette and basic weapon proportions."""
  m=self.m;k=self.kind
  if k in ('arrow','throwing_knife','stiletto','claws'):return
  top=max(b['to'][1] for b in self.boxes);y=self.hilt+2
  if k in ('warhammer','thunder_hammer','flanged_mace','flail','war_axe','throwing_axe','anchor'):y=top-3
  if k=='scythe':y=top-2
  if k in ('bow','crossbow','crossbow_arrow','crossbow_firework','shield','chakram'):y=6
  if m['id']=='ethereal_crystal':
   for side in (-1,1):
    for i in range(3):self.beam('seraph_crystal_pinions',(8+side*(2+i*.8),y),(8+side*(5+i),y+4+i*1.2),1.2,'crystal_blade',.8)
  elif m['id']=='blood_crystal':
   for side in (-1,1):
    self.beam('dragon_mandible',(8+side*2,y),(8+side*5,y+3.5),2,'metal',1.6)
    self.beam('dragon_fang',(8+side*5,y+3.5),(8+side*3.5,y+7),1.3,'crystal_blade',.9)
  elif m['id']=='void_crystal':
   for i in range(3):
    self.diamond('void_constellation',3-i*.7,y+4+i*2.8,1.8-i*.3,'rune',d=.7,moving=True)
   self.beam('broken_crescent',(10,y),(13,y+3),1.4,'crystal_blade',1)
   self.beam('broken_crescent_return',(13,y+3),(12,y+6),1,'glass',.7)
  elif m['id']=='solar_crystal':
   # A physical octagonal solar ring with an open centre, rather than a flat decal.
   r=4.6
   for i in range(8):
    a=i*math.pi/4;b=(i+1)*math.pi/4
    self.beam('solar_corona',(8+r*math.cos(a),y+r*math.sin(a)),(8+r*math.cos(b),y+r*math.sin(b)),.9,'trim',.8)
   self.diamond('solar_nucleus',8,y,2,'rune',z=6.9,d=.7)
  elif m['id']=='glacial_crystal':
   for side in (-1,1):
    self.beam('glacial_outer_prism',(8+side*2.2,y),(8+side*4.7,y+6.5),1.6,'crystal_blade',1.1)
    self.beam('glacial_transparent_edge',(8+side*3,y),(8+side*5.5,y+4.5),.8,'glass',.8)
  elif m['id']=='spirit_crystal':
   self.c('ritual_arch',8,y+1,11,1.2,'trim',d=2)
   for side in (-1,1):
    self.c('ritual_arch_column',8+side*3.3,y-2,1,4,'metal',d=1.2)
    self.c('spirit_ofuda',8+side*4.5,y-5.8,1.8,3.6,'ivory',z=8,d=.45,rot=side*22.5)
    self.diamond('ofuda_stamp',8+side*4.5,y-4.2,.7,'rune',z=7.5,d=.2)
  elif m['id']=='topaz':
   for side in (-1,1):self.diamond('amber_falcon_facet',8+side*2.5,y,1.6,'gem',z=7,d=.8)
  elif k in ('warhammer','thunder_hammer'):
   if m['guard'] in ('horn','fork'):
    for side in (-1,1):self.beam('hammer_backswept_spike',(8+side*3,y+2),(8+side*5,y+5),1.3,'blade',1.2)
   elif m['guard'] in ('block','step'):
    self.c('reinforced_hammer_crown',8,y+3,7*m['width'],1.5,'edge',d=4)
   elif m['guard'] in ('wing','crescent'):
    self.c('hammer_crescent_beak',8-6*m['width'],y,2,5,'blade',d=1.3,rot=-22.5)
 def generate(self):
  k=self.kind;m=self.m;ls=m['length'];ws=m['width']
  from fusion_weapons_v57 import FUSIONS,register,embellish
  if m['id'] in FUSIONS:register()
  from weapon_fantasy_v5 import build
  revised=build(self)
  if revised:pass
  elif k in SWORD:
   short=k in SMALL;h=3 if short else 6 if k in ('greatsword','double_blade') else 4.5
   base={'longsword':16,'katana':17,'rapier':18,'greatsword':20,'dagger':7,'stiletto':9,'throwing_knife':7,'double_blade':12}[k]
   width={'longsword':3,'katana':2.3,'rapier':1.3,'greatsword':4.8,'dagger':2.5,'stiletto':1.3,'throwing_knife':1.7,'double_blade':3.2}[k]*ws
   self.grip(h);self.guard(h,4 if short else 5 if k=='katana' else 8.2 if k=='greatsword' else 6.5)
   self.blade(h+1,base*ls,width)
   if k=='double_blade':self.guard(0,6);self.blade(-.5,base*ls,width,sign=-1)
   self.adorn(h+2,width)
  elif k in POLES:
   h=(18 if k in ('lance','pike') else 15)*min(ls,1.15);self.grip(h,True)
   if k in ('pike','lance','glaive'):
    self.guard(h,3.5 if k=='pike' else 5)
    self.blade(h+1,(8 if k=='pike' else 10)*ls,(2.2 if k=='pike' else 4.2)*ws)
   elif k=='halberd':
    self.blade(h,7*ls,2.6*ws);self.axe_head(h-3,6*ws,7*ls,False)
   elif k=='scythe':
    self.c('scythe_socket',8,h-1,3,3,'trim',d=2.5)
    points=[(8,h+1),(8-4*ws,h+2.2),(8-8*ws,h+.7),(8-11*ws,h-3),(8-12*ws,h-7)]
    for i,(a,b) in enumerate(zip(points,points[1:])):
     self.beam('reaping_crescent',a,b,3.0-i*.65,'crystal_blade' if m['gem'] else 'blade',1)
   else:
    self.c('trident_cross',8,h,9*ws,1.6,'trim',d=2)
    for i in (-1,0,1):self.blade(h+1,(8 if i==0 else 5.5)*ls,1.6*ws,x=8+i*3.5*ws)
   self.adorn(h,5*ws)
  elif k in ('war_axe','throwing_axe'):
   h=(13 if k=='war_axe' else 6.5)*min(ls,1.2);self.grip(h,True)
   self.axe_head(h-2,(6 if k=='war_axe' else 3.6)*ws,(8 if k=='war_axe' else 5)*ls,k=='war_axe')
   self.adorn(h,5)
  elif k in ('warhammer','thunder_hammer','flanged_mace','flail'):
   h=(13 if k=='warhammer' else 11)*min(ls,1.17);self.grip(h,True)
   if k=='flail':
    # Square interlinked chain with alternating orientation; head has actual volume.
    for i in range(5):
     x=8+i*.7;y=h+1-i*.45
     self.c('chain_link_'+str(i),x,y,1.5,1.1,'trim',d=.55 if i%2==0 else 1.35,rot=45 if i%2==0 else 0)
    self.mace(12,h-3,4.5*ws)
   elif k=='flanged_mace':self.mace(8,h,4.5*ws)
   else:
    w=(10 if k=='warhammer' else 8)*ws;hh=5.5*min(ls,1.25)
    self.box('hammer_core',[8-w/2,h,5.5],[8+w/2,h+hh,10.5],'metal')
    for side in (-1,1):
     self.box('striking_face',[8+side*w/2-1.1,h-.45,5],[8+side*w/2+1.1,h+hh+.45,11],'trim')
     self.diamond('hammer_seal',8+side*w*.26,h+hh/2,2.2,'rune' if self.epic else 'gem',z=5.3,d=.6)
    if k=='thunder_hammer':self.c('thunder_spike',8,h+hh,2,3,'gem',d=2,rot=45)
    self.adorn(h+hh,6)
  elif k=='anchor':
   h=12*min(ls,1.15);self.grip(h,True)
   self.c('anchor_cross',8,h-6,12*ws,2,'metal',d=2)
   self.c('anchor_stem',8,h-3,3,7,'metal',d=2.5)
   for side in (-1,1):
    self.c('anchor_fluke',8+side*4.5*ws,h-5,2,7,'blade',d=1.8,rot=-side*45)
    self.c('anchor_barb',8+side*6.5*ws,h-.8,2,4,'gem' if m['gem'] else 'trim',d=1.5,rot=-side*22.5)
   self.adorn(h+2,9)
  elif k=='chakram':
   r=5.5*ws
   for i in range(12):
    a=i*math.pi/6;x=8+math.cos(a)*r;y=8+math.sin(a)*r
    self.c('ring_segment',x,y,2.9,1.5,'blade',d=1,rot=math.degrees(a)+90)
   self.c('chakram_grip',8,2.5,2,4,'cloth',d=1.7)
   for i in range(4):
    a=i*math.pi/2;self.diamond('disc_jewel',8+math.cos(a)*r,8+math.sin(a)*r,1.4,'rune' if self.epic else 'gem',z=7.2,d=.6)
  elif k=='claws':
   self.grip(3);self.c('knuckle_plate',8,3,6.5*ws,2.5,'metal',d=3)
   for i in (-1,0,1):self.blade(5.5,7*ls if i==0 else 6*ls,1.1*ws,x=8+i*2*ws)
  elif k=='scepter':
   h=14;self.grip(h,True);self.guard(h,6.5)
   self.diamond('reliquary_cage',8,h+4,4.5,'trim',d=2)
   self.diamond('elemental_heart',8,h+4,3,'glass' if m['gem'] else 'gem',z=6.4,d=1.2)
   self.diamond('heart_light',8,h+4,1.3,'rune',z=5.7,d=.4)
   self.adorn(h+5,7)
  elif k=='shield':
   self.c('shield_rim',8,0,11*ws,17,'trim',d=2)
   self.c('shield_face',8,.8,9*ws,15.4,'metal',z=6.7,d=1.2)
   self.c('shield_keel',8,-2,6*ws,4,'trim',z=7.6,d=1.8,rot=45)
   self.diamond('shield_boss',8,8,4.5,'gem' if m['gem'] else 'trim',z=5.4,d=2)
   self.c('shield_grip',8,5,2,6,'cloth',z=10,d=2)
   if self.epic:
    self.diamond('shield_rune',8,8,2,'rune',z=4.2,d=.4);self.adorn(13,9)
   self.guard(16,8)
  elif k=='bow':
   self.grip(5)
   # Recurve arms flex as the bow is drawn; native pulling predicates choose these meshes.
   for side in (-1,1):
    for i in range(4):
     y=2.5+side*(3+i*2.6);x=8+1.1*i-self.draw*(i/3)*1.8
     self.c('recurve_limb',x,y,1.7 if i<2 else 1.2,3.1,'trim' if i%2==0 else 'blade',d=1.4,rot=-side*(22.5 if i<3 else 45))
    endx=8+3.3-self.draw*1.8;endy=2.5+side*11
    # Two straight string halves connect the limb tips to the moving nocking point.
    nx=13+self.draw*2.2;ny=2.5;dx=nx-endx;dy=ny-endy;le=math.hypot(dx,dy)
    self.c('bowstring', (nx+endx)/2,(ny+endy)/2-le/2,.35,le,'ivory',d=.35,rot=-math.degrees(math.atan2(dx,dy)))
   if self.epic:self.adorn(3,6)
  elif k.startswith('crossbow'):
   self.c('crossbow_stock',8,0,2.7,14,'cloth',d=2.4)
   self.c('crossbow_rail',8,2,1,12,'metal',z=6.4,d=1)
   for side in (-1,1):
    self.c('crossbow_limb',8+side*4.4,9-self.draw*.4,7,1.7,'blade',d=1.6,rot=-side*(22.5+self.draw*4))
    self.c('crossbow_string',8+side*3.6,7-self.draw,7.4,.4,'ivory',d=.4,rot=side*22.5)
   self.diamond('crossbow_socket',8,9,2.6,'gem',z=6.3,d=.6)
   self.guard(8,5.5)
   if 'arrow' in k or 'firework' in k:
    self.c('loaded_bolt',8,3,1,12,'ivory',z=5.4,d=.6)
    self.diamond('loaded_tip',8,15,1.8,'rune' if self.epic else 'metal',z=5.4,d=.6)
  elif k=='arrow':
   self.c('arrow_shaft',8,0,.8,13,'cloth',d=.8)
   for side in (-1,1):self.c('fletching',8+side*.85,1,1,3,'ivory',d=.35,rot=side*22.5)
   self.blade(12,4,2.2*ws)
  else:raise ValueError(k)
  # Each material also has a distinctive ferrule layout, proportionate to its visual rank.
  if not revised and k not in ('arrow','shield','chakram'):
   if m['id']=='bismuth':
    for i in range(3):self.c('hopper_ferrule',8,self.hilt+i*.7,4-i*.7,.7,'trim',d=2)
   if m['id']=='jade':self.diamond('jade_bi',8,self.hilt+1,2.5,'gem',z=6.2,d=.7)
  if not revised:self.signature()
  # The grip, stock and fittings share each material's proportions too. This also
  # differentiates small weapons whose head profile intentionally stays restrained.
  if m['id'] in FUSIONS:embellish(self)
  sx=.8+.2*m['width'];sy=.8+.2*m['length']
  for b in self.boxes+self.meshes:
   if 'voxel_cells' in b:
    ax,ay,tx,ty=b.get('author_transform',[1,1,0,0])
    b['voxel_transform']=[ax*sx,ay*sy,8+(tx-8)*sx,ty*sy]
   if 'uv_size' in b:
    b['uv_size']=[b['uv_size'][0]*sx,b['uv_size'][1]*sy]
   for face in b.get('surfaces',[]):
    if 'uv_local' in face:face['uv_local']=[[u*sx,v*sy] for u,v in face['uv_local']]
    for vertex in face['vertices']:
     vertex[0]=8+(vertex[0]-8)*sx;vertex[1]*=sy
   for key in ('from','to'):
    b[key][0]=round(8+(b[key][0]-8)*sx,4);b[key][1]=round(b[key][1]*sy,4)
   if 'rotation' in b:
    origin=b['rotation']['origin'];origin[0]=round(8+(origin[0]-8)*sx,4);origin[1]=round(origin[1]*sy,4)
  self.hilt*=sy
  # Cuboid coordinates are constrained to [-16, 32]. Rebase tall weapons rather
  # than shrinking them: transforms below compensate so the grip stays in hand.
  for axis in range(3):
   # Only native cuboids have the engine's 48-unit coordinate limit. The custom
   # blade can extend further without shrinking a heavy weapon or moving its grip.
   lo=min((b['from'][axis] for b in self.boxes),default=0);hi=max((b['to'][axis] for b in self.boxes),default=16)
   offset=8-(lo+hi)/2 if hi>31.6 or lo<-15.6 else 0
   self.shift[axis]=offset
   for b in self.boxes+self.meshes:
    if 'voxel_transform' in b and axis<2:b['voxel_transform'][axis+2]+=offset
    for face in b.get('surfaces',[]):
     for vertex in face['vertices']:vertex[axis]+=offset
    b['from'][axis]=round(b['from'][axis]+offset,4);b['to'][axis]=round(b['to'][axis]+offset,4)
    if 'rotation' in b:b['rotation']['origin'][axis]=round(b['rotation']['origin'][axis]+offset,4)
  return self
 def axe_head(self,y,w,h,double):
  self.c('axe_socket',8,y,3,h*.7,'trim',d=2.8)
  for side in ((-1,1) if double else (-1,)):
   for i in range(3):
    xx=8+side*(2+i*w/3);hh=h*(.48+.22*i)
    self.c('axe_cheek',xx,y+(h-hh)/2,w/3+.2,hh,'blade' if i==2 else 'metal',d=1.2 if i==2 else 2)
   if self.epic:self.diamond('axe_sigil',8+side*w*.52,y+h*.5,2,'rune',z=6.8,d=.4)
  if not double:self.c('axe_beak',10,y+h*.4,3,1.3,'trim',d=1,rot=22.5)
 def mace(self,x,y,size):
  self.c('mace_core',x,y,size*.7,size,'metal',d=size*.7)
  for i in (-1,1):
   self.c('mace_flange',x+i*size*.43,y+.3,size*.26,size-.6,'blade',d=size*.3)
   self.c('mace_cross_flange',x,y+.3,size*.3,size-.6,'blade',z=8+i*size*.43,d=size*.26)
  self.c('mace_crown',x,y+size,size*.55,2,'trim',d=size*.55)

def paint(w,h,role,mat,face,frame,ident,part=None):
 from fusion_weapons_v57 import FUSIONS,paint as fusion_paint
 if mat['id'] in FUSIONS:return fusion_paint(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('u45_'):
  from tool_fantasy_v45 import paint as paint_tool
  return paint_tool(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('c43_'):
  from cleaver_v43 import paint as paint_cleaver
  return paint_cleaver(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('s42_'):
  from scepter_v42 import paint as paint_scepter
  return paint_scepter(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('x40_'):
  from crossbow_v40 import paint as paint_crossbow
  return paint_crossbow(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('f39_'):
  from arrow_v39 import paint as paint_arrow
  return paint_arrow(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('b29_'):
  from bow_v29 import paint as paint_bow
  return paint_bow(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('b30_'):
  from bow_v29 import paint as paint_bow
  return paint_bow(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('l27_'):
  from lance_v27 import paint as paint_lance
  return paint_lance(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('e37_'):
  from shield_v37 import paint as paint_shield
  return paint_shield(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('d26_'):
  from double_blade_v26 import paint as paint_twinblade
  return paint_twinblade(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('a25_'):
  from war_axe_v25 import paint as paint_axe
  return paint_axe(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('h24_'):
  from warhammer_v24 import paint as paint_hammer
  return paint_hammer(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('t23_'):
  from trident_v23 import paint as paint_trident
  return paint_trident(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('s19_'):
  from scythe_v19 import paint as paint_scythe
  return paint_scythe(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('m18_'):
  from mace_v18 import paint as paint_mace
  return paint_mace(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('v17_'):
  from glaive_v17 import paint as paint_glaive
  return paint_glaive(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('h16_'):
  from halberd_v16 import paint as paint_halberd
  return paint_halberd(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('p15_'):
  from pike_v15 import paint as paint_pike
  return paint_pike(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('s14_'):
  from stiletto_v14 import paint as paint_stiletto
  return paint_stiletto(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('d13_'):
  from dagger_v13 import paint as paint_dagger
  return paint_dagger(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('r12_'):
  from rapier_v12 import paint as paint_rapier
  return paint_rapier(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('l11_'):
  from longsword_v11 import paint as paint_longsword
  return paint_longsword(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('g9_'):
  from greatsword_v9 import paint as paint_greatsword
  return paint_greatsword(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('v6_'):
  from katana_v6 import paint as paint_katana
  return paint_katana(w,h,role,mat,face,frame,ident,part)
 if ident.startswith('v5_'):return paint_voxel(w,h,role,mat,face,frame,ident,part)
 p=mat['palette'];crystal=mat['gem'];im=Image.new('RGBA',(w,h));pix=im.load();ss=seed(ident)
 base=p.get({'blade':'metal','crystal_blade':'metal','gem':'accent','glass':'accent','rune':'accent','engraved':'trim','binding':'cloth','obsidian':'edge','wood':'cloth'}.get(role,role),p['metal'])
 if role=='obsidian':base=mix(p['metal'],p['edge'],.80)
 if role=='wood':base=mix(p['cloth'],(104,63,37),.6)
 if role=='blade':base=mix(base,(212,226,239),.24)
 if role=='crystal_blade':base=mix(base,p['accent'],.27)
 for y in range(h):
  for x in range(w):
   edge=min(x,w-1-x);tone=1.0;alpha=255
   gx=int((part['from'][0] if part else 0)+x);gy=int((part['to'][1] if part else h)-y)
   language=mat.get('weapon_language','forge')
   if role in ('blade','crystal_blade'):
    # Readable bevel: bright outer cut, dark recessed fuller and broad contrasting facets.
    tone=1.50 if x==0 else 1.10 if x<w*.33 else .60 if x<w*.6 else .90 if x<w-1 else 1.27
    if h>4 and y in (h-1,) and not ident.startswith(('katana_','greatsword_','longsword_')):tone*=.68
    if mat['id']=='damascus_steel' and (gx+int(2*math.sin(gy*.8))+gy//4)%4==0:tone*=.65
    if crystal and ((x+y//3+ss)%7==0):tone=1.6
    if mat['id'] in ('ignite','brasanium') and (x*2+y//2)%11==0:base2=p['accent'];tone=1.3
    else:base2=base
    # Continuous hamon and sparse engraving follow the blade across voxel strips.
    if ident.startswith('katana_') and x==max(1,int(w*.28+math.sin(gy*.52)*.6)):
     tone=1.55;base2=mix(base,(210,230,243),.3)
    if language=='dragon' and (gy+gx//2)%7==0 and 0<x<w-1:
     tone=1.1;base2=mix(base,p['accent'],.52)
    if language in ('solar','ritual','celestial') and gy%9 in (0,1) and x==w//2:
     tone=1.25;base2=p['trim']
    if language=='winter' and (gx+gy)%11==0:base2=mix(base,p['accent'],.38)
   elif role in ('cloth','binding','wood'):
    tone=.85 if (x+y//2)%3==0 else 1.12 if x==0 else .65 if x==w-1 else 1
    base2=base
    if role=='binding':
     # Diamond tsukamaki: dark woven bands open onto a pale core.
     a=(x+y)%4;b=(x-y)%4
     if a==0 or b==0:base2=mix(p['cloth'],p['edge'],.55);tone=1
     elif (x+y//2)%3==0:base2=mix(p['ivory'],p['trim'],.25);tone=.8
   elif role in ('trim','engraved'):
    tone=1.45 if y==0 or x==0 else .54 if y==h-1 else 1.05 if (x+y+ss)%5 else .81
    base2=base
    if role=='engraved' and w>=3:
     if 0<x<w-1 and 0<y<h-1:
      tone=.70
      pattern=(gx+gy*2)%7
      if language in ('dragon','winter'):pattern=(abs((gx%6)-3)+gy)%6
      if language in ('moon','tide'):pattern=(gx+int(math.sin(gy*.7)*2))%6
      if pattern in (0,1):base2=mix(base,p['ivory'],.2);tone=1.25
      elif pattern==4:base2=mix(base,p['edge'],.4)
   elif role in ('gem','glass','rune'):
    band=(x*2+y+frame*2+ss)%12
    tone=(1.48 if band<2 else 1.1 if band<5 else .62 if band<8 else .88)
    if x==0 or y==0:tone=1.65
    if x==w-1 or y==h-1:tone*=.65
    base2=base
    if role=='glass':alpha=202 if (x+y)%5 else 230
    if role=='rune':base2=mix(base,(235,255,255),.2+.22*math.sin(frame*math.pi/4)**2)
   else:
    tone=1.20 if x==0 or y==0 else .60 if x==w-1 or y==h-1 else 1 if (x+y//3+ss)%5 else .88
    base2=base
   if mat['id']=='bismuth' and role in ('trim','metal','blade'):
    spectrum=[(218,149,198),(111,202,214),(223,186,92),(133,129,219)]
    base2=mix(base2,spectrum[(min(x,y,w-1-x,h-1-y)//2)%4],.60)
   if mat['id']=='vaporite' and role in ('gem','rune','glass'):base2=(113,217,255) if x<w/2 else (248,125,202)
   # Directional shading is painted into the texture, including side and bottom faces.
   tone*= {'north':1,'south':.91,'east':.76,'west':.89,'up':1.12,'down':.57}[face]
   pix[x,y]=(*bright(base2,tone),alpha)
 return im

def paint_voxel(w,h,role,mat,face,frame,ident,part):
 """Minecraft-sized flat palette steps; no tiny facets or smooth gradients."""
 p=mat['palette'];im=Image.new('RGBA',(w,h));pix=im.load()
 alias={'blade':'metal','crystal_blade':'metal','binding':'cloth','wood':'cloth',
        'gem':'accent','glass':'accent','rune':'accent','engraved':'trim'}
 base=p.get(alias.get(role,role),p['metal'])
 if role=='wood':base=mix(base,(99,62,37),.58)
 cells=set(map(tuple,part.get('voxel_cells',[]))) if part else set()
 transform=part.get('voxel_transform',[1,1,0,0]) if part else [1,1,0,0]
 grid=part.get('voxel_grid',1) if part else 1
 for y in range(h):
  for x in range(w):
   color=base;tone=1;alpha=255
   if role in ('blade','crystal_blade'):
    gx=(part['from'][0]+x+.5-transform[2])/transform[0]/grid
    gy=(part['to'][1]-y-.5-transform[3])/transform[1]/grid
    cell=(math.floor(gx),math.floor(gy))
    edge=bool(cells) and any((cell[0]+dx,cell[1]+dy) not in cells for dx,dy in ((1,0),(-1,0),(0,1),(0,-1)))
    # A single bright pixel at the squared cutting edge, broad metal interior.
    if edge:color=mix(base,p['ivory'],.55);tone=1.12
    else:
     lane=(x+mat['width'])/max(1,w)
     tone=1.08 if lane<.38 else .80 if lane<.62 else .95
    if mat['id']=='damascus_steel' and (int(gy)//3+int(gx)//2)%5==0:tone*=.82
    if mat['id']=='bismuth':color=mix(color,[(204,130,189),(111,194,207),(218,183,98),(135,129,209)][(x//2+y//3)%4],.45)
    if mat['id']=='vaporite':color=mix(color,(110,209,241) if x<w/2 else (227,117,178),.30)
   elif role in ('binding','wood'):
    tone=.72 if y%4==0 else 1.06 if x==0 else .9
   elif role in ('trim','engraved','metal'):
    tone=1.12 if y==0 else .72 if y==h-1 else .92
    if role=='engraved' and w>3 and h>3 and x==w//2 and y%5 in (1,2):tone=.62
   elif role in ('gem','glass','rune'):
    # Three large pixel tones, eight-step pulse only on magical inlays.
    tone=1.25 if x==0 or y==0 else .72 if x==w-1 else 1
    if role=='rune':tone*=.9+.15*math.sin(frame*math.pi/4)**2
    if role=='glass':alpha=210
   tone*= {'north':1,'south':.93,'east':.78,'west':.9,'up':1.08,'down':.63}[face]
   pix[x,y]=(*bright(color,tone),alpha)
 return im

def pack_faces(boxes,atlas_size,meshes=()):
 faces=[];px=py=1;rowh=0
 for b in boxes:
  dx,dy,dz=[round(y-x,4) for x,y in zip(b['from'],b['to'])];b['faces']={}
  for face,(w,h) in {'north':(dx,dy),'south':(dx,dy),'east':(dz,dy),'west':(dz,dy),'up':(dx,dz),'down':(dx,dz)}.items():
   iw,ih=max(1,math.ceil(w)),max(1,math.ceil(h))
   if px+iw+1>atlas_size:px=1;py+=rowh+1;rowh=0
   faces.append((b,face,px,py,iw,ih,w,h));b['faces'][face]={'texture':'#glass' if b['role']=='glass' else '#atlas','uv':[round(v/atlas_size*16,6) for v in (px,py,px+w,py+h)]}
   px+=iw+1;rowh=max(rowh,ih)
 for b in meshes:
  w=b['to'][0]-b['from'][0];h=b['to'][1]-b['from'][1]
  if 'uv_size' in b:w,h=b['uv_size']
  iw,ih=max(1,math.ceil(w)),max(1,math.ceil(h))
  if px+iw+1>atlas_size:px=1;py+=rowh+1;rowh=0
  faces.append((b,'north',px,py,iw,ih,w,h))
  b['atlas_origin']=[px,py]
  px+=iw+1;rowh=max(rowh,ih)
  edges=[f for f in b['surfaces'] if f['side']=='edge']
  if edges:
   ew=max(math.dist(f['vertices'][0],f['vertices'][1]) for f in edges);eh=b['to'][2]-b['from'][2]
   eiw,eih=max(1,math.ceil(ew)),max(1,math.ceil(eh))
   if px+eiw+1>atlas_size:px=1;py+=rowh+1;rowh=0
   sidepart=dict(b,role='edge' if b['role']=='blade' else b['role'],name=b['name']+'_edge')
   faces.append((sidepart,'east',px,py,eiw,eih,ew,eh));b['edge_origin']=[px,py]
   px+=eiw+1;rowh=max(rowh,eih)
 return faces,py+rowh+1

def pbr_maps(albedo,role,mat,frame):
 """LabPBR 1.3: DirectX RG normal, AO/height, smoothness/F0/SSS/emission."""
 n=Image.new('RGBA',albedo.size,(128,128,255,255));s=Image.new('RGBA',albedo.size,(60,10,0,0))
 metallic=role in ('metal','blade','edge','trim','engraved') and not (mat['gem'] and role=='blade')
 f0={'iron':230,'steel':230,'damascus_steel':230,'gold':231,'chromium':233,'copper':234,'lead':235,'platinum':236,'silver':237}.get(mat['id'],255) if metallic else 12
 from fusion_weapons_v57 import FUSIONS
 if mat['id'] in FUSIONS and metallic:f0=231 if mat['id']=='animic_crystal' and role in ('trim','engraved') else 230
 smooth=220 if role in ('blade','edge') else 182 if metallic else 235 if role in ('gem','glass','crystal_blade') else 30
 for y in range(albedo.height):
  for x in range(albedo.width):
   grain=(x+y*2)%7
   height=245;ao=255;nx=128;ny=128
   if role in ('engraved','binding') and grain in (0,1):
    height=220;ao=226;nx=111 if grain==0 else 145
   if role in ('crystal_blade','gem','glass'):
    nx=116 if (x+y//3)%6<3 else 140;ny=122 if y%6<3 else 134
   if role in ('cloth','binding','wood'):
    height=235 if (x+y)%2 else 245;nx=125 if (x+y)%2 else 131
   emission=round(155+65*math.sin((frame+x*.13+y*.09)*math.pi/4)**2) if role=='rune' else round(12+24*math.sin((frame+y*.12)*math.pi/4)**2) if mat['legendary'] and role in ('gem','crystal_blade') else 0
   n.putpixel((x,y),(nx,ny,ao,height))
   s.putpixel((x,y),(max(0,smooth-(8 if grain==0 else 0)),f0,135 if role in ('glass','crystal_blade') else 38 if role in ('cloth','binding') else 12 if role=='wood' else 0,emission))
 return n,s

# Ticks per frame of the animated (magical) weapon textures. Every animated sprite in the item atlas is updated
# whenever its frame changes, on screen or not, so a slower cycle costs less every frame.
ANIMATION_TICKS=8

def merge_flat_triangles(surfaces):
 """Pairs of triangles that lie on one plane and make a convex quad become one face (same shape, about half the faces).
 Only the flat front/back triangles whose UV follows their position (no uv_local); edges and cones stay as they are."""
 def sub(a,b):return [a[0]-b[0],a[1]-b[1],a[2]-b[2]]
 def cross(a,b):return [a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]]
 def dot(a,b):return a[0]*b[0]+a[1]*b[1]+a[2]*b[2]
 def key(v):return (round(v[0],4),round(v[1],4),round(v[2],4))
 tris=[i for i,f in enumerate(surfaces) if len(f['vertices'])==3 and f['side'] in ('north','south') and 'uv_local' not in f]
 if len(tris)<2:return surfaces
 normals={}
 for i in tris:
  a,b,c=surfaces[i]['vertices'];n=cross(sub(b,a),sub(c,a));l=math.sqrt(dot(n,n))
  normals[i]=[q/l for q in n] if l>1e-9 else None
 edges={}
 for i in tris:
  v=surfaces[i]['vertices']
  for j in range(3):edges.setdefault((key(v[j]),key(v[(j+1)%3])),[]).append((i,j))
 used=set();quads={}
 for i in tris:
  if i in used or normals[i] is None:continue
  v=surfaces[i]['vertices']
  for j in range(3):
   # The neighbour shares this edge in the opposite direction (same winding).
   for k,m in edges.get((key(v[(j+1)%3]),key(v[j])),[]):
    if k==i or k in used or normals[k] is None or surfaces[k]['side']!=surfaces[i]['side']:continue
    if dot(normals[i],normals[k])<0.99999:continue
    w=surfaces[k]['vertices'];d=w[(m+2)%3]  # the neighbour's corner off the shared edge
    if abs(dot(sub(d,v[j]),normals[i]))>1e-4:continue
    quad=[v[(j+2)%3],v[j],d,v[(j+1)%3]]  # a, b, d, c around the shared edge b-c
    turns=[dot(cross(sub(quad[(q+1)%4],quad[q]),sub(quad[(q+2)%4],quad[(q+1)%4])),normals[i]) for q in range(4)]
    if min(turns)<=1e-6:continue  # not convex (or a corner on a straight line): keep the two triangles
    used.update((i,k));quads[i]=dict(surfaces[i],vertices=quad);quads[k]=None
    break
   if i in used:break
 return [quads[i] if i in quads else f for i,f in enumerate(surfaces) if quads.get(i,f) is not None]

def bake(weapon,write=True,asset_sink=None,frames_override=None):
 mat=weapon.m;k=weapon.kind;boxes=weapon.boxes;is_animated=weapon.epic or mat['gem']
 if k=='katana':
  from katana_v6 import ANIMATED
  is_animated=is_animated or mat['id'] in ANIMATED
 if k in ('greatsword','longsword','rapier','dagger','stiletto','pike','halberd','glaive','flanged_mace','scythe','trident','warhammer','war_axe','double_blade','lance','bow','shield','arrow','crossbow','crossbow_arrow','crossbow_firework','cleaver'):
  from greatsword_v9 import magical
  is_animated=magical(mat)
 from tool_fantasy_v45 import is_tool
 if is_tool(k):
  from greatsword_v9 import magical
  is_animated=magical(mat)
 frames=8 if is_animated else 1
 animation_ticks=ANIMATION_TICKS
 if k=='warhammer':
  from warhammer_v24 import ANIMATION_TICKS as animation_ticks
 if frames_override is not None:
  if frames_override not in (1,8):raise ValueError("Texture frames must be 1 or 8")
  frames=frames_override
 for atlas_size in (64,128,256):
  faces,height=pack_faces(boxes,atlas_size,weapon.meshes)
  if height<=atlas_size:break
 assert height<=atlas_size,(mat['id'],k,'atlas overflow',height)
 texture=Image.new('RGBA',(atlas_size,atlas_size*frames))
 normal=Image.new('RGBA',texture.size,(128,128,255,255));specular=Image.new('RGBA',texture.size,(0,10,0,0))
 for b,face,x,y,iw,ih,w,h in faces:
  for frame in range(frames):
   patch=paint(iw,ih,b['role'],mat,face,frame,b['name'],b)
   texture.paste(patch, (x,y+frame*atlas_size))
   nm,sm=pbr_maps(patch,b['role'],mat,frame)
   if k=='katana':
    from katana_v6 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='greatsword':
    from greatsword_v9 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='longsword':
    from longsword_v11 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='rapier':
    from rapier_v12 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='dagger':
    from dagger_v13 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='stiletto':
    from stiletto_v14 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='scythe':
    from scythe_v19 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='trident':
    from trident_v23 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='warhammer':
    from warhammer_v24 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='shield':
    from shield_v37 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='bow':
    from bow_v29 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='lance':
    from lance_v27 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='double_blade':
    from double_blade_v26 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='war_axe':
    from war_axe_v25 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='flanged_mace':
    from mace_v18 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='glaive':
    from glaive_v17 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='halberd':
    from halberd_v16 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='pike':
    from pike_v15 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if k=='cleaver':
    from cleaver_v43 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   if is_tool(k):
    from tool_fantasy_v45 import finish_pbr
    nm,sm=finish_pbr(patch,nm,sm,mat,frame,b)
   normal.paste(nm,(x,y+frame*atlas_size));specular.paste(sm,(x,y+frame*atlas_size))
 suffix=('_pulling_'+str(weapon.draw-1)) if weapon.draw else ''
 path=f'weapons/{mat["id"]}/{k}{suffix}'
 texid='metallurgia:item/'+path
 # The current engine supports per-texture force_translucent; keep ordinary faces opaque.
 textures={'atlas':texid,'glass':{'sprite':texid,'force_translucent':True},'particle':texid}
 elements=[]
 for b in boxes:
  e={key:value for key,value in b.items() if key not in ('role','moving')}
  if b['role']=='rune':e['light_emission']=15
  elif b['role']=='gem' and weapon.epic:e['light_emission']=5
  elements.append(e)
 allparts=boxes+weapon.meshes
 lo=[min(b['from'][i] for b in allparts) for i in range(3)];hi=[max(b['to'][i] for b in allparts) for i in range(3)]
 h=hi[1]-lo[1];w=hi[0]-lo[0];scale=min(.82,14/(max(h,w)*1.15));center=(lo[1]+hi[1])/2
 # Hand origin is the grip, independent of overall length. A heavy blade remains physically large.
 hand_y=8-weapon.hilt/2-weapon.shift[1];third=[-weapon.shift[0],hand_y,-weapon.shift[2]];first=[.5-weapon.shift[0],hand_y,-weapon.shift[2]]
 display={
  'thirdperson_righthand':{'rotation':[0,-90,0],'translation':third,'scale':[1,1,1]},
  'thirdperson_lefthand':{'rotation':[0,90,0],'translation':third,'scale':[1,1,1]},
  'firstperson_righthand':{'rotation':[0,-55,12],'translation':first,'scale':[.74]*3},
  'firstperson_lefthand':{'rotation':[0,55,-12],'translation':first,'scale':[.74]*3},
  'gui':{'rotation':[10,-25,-35],'translation':[0,(8-center)*scale,0],'scale':[scale]*3},
  'ground':{'rotation':[0,0,45],'translation':[0,3,0],'scale':[.4]*3},
  'fixed':{'rotation':[0,0,0],'translation':[0,(8-center)*.65,0],'scale':[.65]*3}}
 if k.startswith('crossbow'):
  for context in ('firstperson_righthand','firstperson_lefthand','thirdperson_righthand','thirdperson_lefthand'):
   display[context]['rotation']=[-90,0,0];display[context]['translation']=[0,2,-2]
 if k=='shield':
  display['thirdperson_righthand']={'rotation':[0,90,0],'translation':[0,0,0],'scale':[1]*3}
  display['thirdperson_lefthand']={'rotation':[0,-90,0],'translation':[0,0,0],'scale':[1]*3}
 fit_hands(weapon,display)
 fit_first(weapon,display)
 if k=='katana':
  from katana_v6 import fit as fit_katana
  fit_katana(weapon,display)
 if k=='greatsword':
  from greatsword_v9 import fit as fit_greatsword
  fit_greatsword(weapon,display)
 if k=='longsword':
  from longsword_v11 import fit as fit_longsword
  fit_longsword(weapon,display)
 if k=='rapier':
  from rapier_v12 import fit as fit_rapier
  fit_rapier(weapon,display)
 if k=='dagger':
  from dagger_v13 import fit as fit_dagger
  fit_dagger(weapon,display)
 if k=='stiletto':
  from stiletto_v14 import fit as fit_stiletto
  fit_stiletto(weapon,display)
 if k=='pike':
  from pike_v15 import fit as fit_pike
  fit_pike(weapon,display)
 if k=='halberd':
  from halberd_v16 import fit as fit_halberd
  fit_halberd(weapon,display)
 if k=='glaive':
  from glaive_v17 import fit as fit_glaive
  fit_glaive(weapon,display)
 if k=='flanged_mace':
  from mace_v18 import fit as fit_mace
  fit_mace(weapon,display)
 if k=='scythe':
  from scythe_v19 import fit as fit_scythe
  fit_scythe(weapon,display)
 if k=='trident':
  from trident_v23 import fit as fit_trident
  fit_trident(weapon,display)
 if k=='warhammer':
  from warhammer_v24 import fit as fit_hammer
  fit_hammer(weapon,display)
 if k=='lance':
  from lance_v27 import fit as fit_lance
  fit_lance(weapon,display)
 if k=='double_blade':
  from double_blade_v26 import fit as fit_twinblade
  fit_twinblade(weapon,display)
 if k=='war_axe':
  from war_axe_v25 import fit as fit_axe
  fit_axe(weapon,display)
 if k=='bow':
  from bow_v29 import fit as fit_bow
  fit_bow(weapon,display)
 if k.startswith('crossbow'):
  from crossbow_v40 import fit as fit_crossbow
  fit_crossbow(weapon,display)
 if k=='shield':
  from shield_v37 import fit as fit_shield
  fit_shield(weapon,display)
 if k=='cleaver':
  from cleaver_v43 import fit as fit_cleaver
  fit_cleaver(weapon,display)
 if k=='scepter':
  from scepter_v42 import fit as fit_scepter
  fit_scepter(weapon,display)
 if is_tool(k):
  from tool_fantasy_v45 import fit as fit_tool
  fit_tool(weapon,display)
 model={'parent':'minecraft:block/block','ambientocclusion':False,'textures':textures,'gui_light':'front','display':display,'elements':elements}
 if k in ('dagger','stiletto','pike','halberd','glaive','flanged_mace','scythe','trident','warhammer','war_axe','double_blade','lance','bow','shield','cleaver'):
  ax,ay,az=weapon.katana_grip
  model['metallurgia:grip_anchor']=[round(8+(ax-8)*(.8+.2*mat['width'])+weapon.shift[0],5),round(ay*(.8+.2*mat['length'])+weapon.shift[1],5),round(az+weapon.shift[2],5)]
 if is_tool(k):
  model['metallurgia:grip_anchor']=[8,4,8]
  model['metallurgia:tool_head_start']=weapon.tool_head_start
  model['metallurgia:tool_family']=k
 if k=='scepter':
  from scepter_v42 import DESIGNS,GRIP
  model['metallurgia:grip_anchor']=GRIP
  model['metallurgia:scepter_theme']=DESIGNS[mat['id']][3]
 if k=='arrow':
  model['metallurgia:arrow_tip']=[8,8,8]
  model['metallurgia:arrow_length']=weapon.arrow_length
  from arrow_v39 import fit_item
  fit_item(weapon,model['display'])
  model['metallurgia:arrow_item_grip']=[8,8-weapon.arrow_length*.55,8]
  model['display']['none']={'rotation':[0,0,0],'translation':[0,0,0],'scale':[1,1,1]}
 if k.startswith('crossbow'):
  model['metallurgia:grip_anchor']=[8,5,5]
  model['metallurgia:crossbow_nock_anchor']=weapon.crossbow_nock
  model['metallurgia:crossbow_limbs']=weapon.crossbow_limbs
 if k=='bow':model['metallurgia:bow_nock_anchor']=[round(v,6) for v in weapon.bow_nock]
 if k=='shield':
  model['metallurgia:shield_state']='idle'
  model['metallurgia:shield_grip_reference']='minecraft:shield'
 if k=='cleaver':
  model['metallurgia:cleaver_head_start']=weapon.cleaver_head_start
  model['metallurgia:cleaver_style']=weapon.v2_role
 if k=='scythe':model['metallurgia:scythe_head_start']=min(p['from'][1] for p in weapon.meshes if 'scythe_spec' in p)
 if k=='trident':model['metallurgia:trident_head_start']=min(p['from'][1] for p in weapon.meshes if 'trident_spec' in p)-4
 if k=='warhammer':model['metallurgia:warhammer_head_start']=weapon.warhammer_head_start*(.8+.2*mat['length'])+weapon.shift[1]
 if k=='war_axe':model['metallurgia:war_axe_head_start']=weapon.war_axe_head_start*(.8+.2*mat['length'])+weapon.shift[1]
 if k=='flanged_mace':model['metallurgia:flanged_mace_head_start']=min(p['from'][1] for p in weapon.boxes+weapon.meshes if p['name'].startswith('m18_head'))
 if k=='glaive':model['metallurgia:glaive_head_start']=min(p['from'][1] for p in weapon.meshes if 'glaive_spec' in p)
 if k=='halberd':model['metallurgia:halberd_head_start']=min(p['from'][1] for p in weapon.meshes if 'halberd_spec' in p)
 if k=='pike':model['metallurgia:pike_head_start']=min(p['from'][1] for p in weapon.meshes if 'pike_spec' in p)
 if weapon.meshes:
  model['fabric:type']='metallurgia:weapon_mesh';model['mesh_faces']=[]
  for part in weapon.meshes:
   x,y=part['atlas_origin']
   for face in merge_flat_triangles(part['surfaces']):
    vertices=face['vertices']
    rounded=[[round(q,5) for q in v] for v in vertices]
    ab=[rounded[1][i]-rounded[0][i] for i in range(3)];ac=[rounded[2][i]-rounded[0][i] for i in range(3)]
    cross=[ab[1]*ac[2]-ab[2]*ac[1],ab[2]*ac[0]-ab[0]*ac[2],ab[0]*ac[1]-ab[1]*ac[0]]
    if sum(q*q for q in cross)<1e-10:continue
    uv=[[round((x+v[0]-part['from'][0])/atlas_size*16,6),round((y+part['to'][1]-v[1])/atlas_size*16,6)] for v in vertices]
    if 'uv_local' in face:uv=[[round((x+u)/atlas_size*16,6),round((y+v)/atlas_size*16,6)] for u,v in face['uv_local']]
    if face['side']=='edge':
     ex,ey=part['edge_origin'];length=math.dist(vertices[0],vertices[1]);da=math.dist(vertices[0],vertices[3]);db=math.dist(vertices[1],vertices[2])
     uv=[[round(a/atlas_size*16,6),round(b/atlas_size*16,6)] for a,b in ((ex,ey),(ex+length,ey),(ex+length,ey+db),(ex,ey+da))]
    # "texture" is left out for the usual atlas and "light_emission" when 0 (WeaponMesh reads those defaults): smaller files.
    entry=dict(vertices=rounded,uv=uv)
    if k=='scepter' and part.get('moving'):entry['_scepter_floating']=True
    if k=='bow' and part.get('bow_arrow'):entry['_bow_arrow']=True
    if k=='bow' and 'bow_lateral_source' in part:entry['_bow_lateral_source']=part['bow_lateral_source']
    if part['role']=='glass' or part.get('translucent'):entry['texture']='glass'
    glow=15 if part['role']=='rune' else part.get('light_emission',0)
    if glow:entry['light_emission']=glow
    model['mesh_faces'].append(entry)
 if k=='bow':
  from bow_symmetry_v33 import finish_model
  finish_model(model)
  if weapon.bow_arms==4:
   from bow_lateral_v34 import finish_fourfold
   finish_fourfold(model)
 from fusion_weapons_v57 import FUSIONS
 if mat['id'] in FUSIONS:
  model['metallurgia:visual_revision']='fusion-colossal-shields-v59' if k=='shield' else 'fusion-grand-regalia-v58'
  if k=='shield':
   model['metallurgia:shield_title']=weapon.shield_title
   model['metallurgia:shield_construction']='original layered colossal shell'
   # Centre the larger dropped item above the ground, keeping all four hand transforms.
   model['display']['ground']={'rotation':[0,0,0],'translation':[0,round(1+(8-lo[1])*.3,5),0],'scale':[.3]*3}
  model['metallurgia:fusion_theme']=FUSIONS[mat['id']][-1]
  if frames>1:
   assert len({hashlib.sha256(texture.crop((0,i*atlas_size,atlas_size,(i+1)*atlas_size)).tobytes()).digest() for i in range(frames)})==frames,(mat['id'],k,'repeated fusion animation frames')
 if k=='shield':
  from equipment_pose_v62 import shield_first_person
  shield_first_person(model)
 if k=='lance':
  from equipment_pose_v62 import lance_first_person
  lance_first_person(model)
 if asset_sink is not None:
  asset_sink.update(normal=normal,specular=specular,frames=frames,regions=[dict(role=b['role'],x=x,y=y,width=iw,height=ih) for b,face,x,y,iw,ih,pw,ph in faces])
 if write:
  dest=ASSETS/f'textures/item/{path}.png';dest.parent.mkdir(parents=True,exist_ok=True);texture.save(dest)
  normal.save(dest.with_name(dest.stem+'_n.png'));specular.save(dest.with_name(dest.stem+'_s.png'))
  if k in ('greatsword','longsword','rapier','dagger','stiletto','pike','halberd','glaive','flanged_mace','scythe','trident','warhammer','war_axe','double_blade','lance','bow','shield','arrow','crossbow','crossbow_arrow','crossbow_firework','cleaver','pickaxe','shovel','hoe','axe','smith_hammer','tongs','tongs_small','tongs_medium','tongs_large') and frames==1:
   for suffix in ('','_n','_s'):dest.with_name(dest.stem+suffix+'.png.mcmeta').unlink(missing_ok=True)
  if frames>1:dump(dest.with_suffix('.png.mcmeta'),{'animation':{'frametime':animation_ticks,'interpolate':False,'width':atlas_size,'height':atlas_size}})
  if frames>1:
   for suffix in ('_n','_s'):dump(dest.with_name(dest.stem+suffix+'.png.mcmeta'),{'animation':{'frametime':animation_ticks,'interpolate':False,'width':atlas_size,'height':atlas_size}})
  dump(ASSETS/f'models/item/{path}.json',model)
  if mat['crystal'] and k not in ('arrow',) and not weapon.draw:
   entries=[]
   moving=any(b['moving'] for b in boxes) or k=='scepter' and any(b['moving'] for b in weapon.meshes)
   for phase in range(4):
    if not moving:
     # Nothing floats on this weapon: each phase only points at the base model instead of repeating its whole
     # mesh (the item definition still cycles through the phases, so nothing else has to change).
     dump(ASSETS/f'models/item/{path}_phase{phase}.json',{'parent':'metallurgia:item/'+path})
     entries.append({'threshold':phase*4,'model':{'type':'minecraft:model','model':'metallurgia:item/'+path+'_phase'+str(phase)}})
     continue
    phase_model=copy.deepcopy(model);offset=math.sin(phase*math.pi/2)*.40
    for i,b in enumerate(boxes):
     if b['moving']:
      e=phase_model['elements'][i]
      for v in ('from','to'):e[v][1]+=offset
      if 'rotation' in e:e['rotation']['origin'][1]+=offset
    if k=='scepter':
     for face in phase_model.get('mesh_faces',[]):
      if face.get('_scepter_floating'):
       for v in face['vertices']:v[1]=round(v[1]+offset,5)
    dump(ASSETS/f'models/item/{path}_phase{phase}.json',phase_model)
    entries.append({'threshold':phase*4,'model':{'type':'minecraft:model','model':'metallurgia:item/'+path+'_phase'+str(phase)}})
   node={'type':'minecraft:range_dispatch','property':'metallurgia:visual_cycle','fallback':{'type':'minecraft:model','model':'metallurgia:item/'+path},'entries':entries}
  else:node={'type':'minecraft:model','model':'metallurgia:item/'+path}
  if k=='arrow':
   from arrow_v39 import write_nocked
   write_nocked(model,mat['id'],ASSETS)
  if k=='trident':
   from equipment_pose_v61 import trident_throwing,trident_node
   dump(ASSETS/f'models/item/{path}_throwing.json',trident_throwing(model,mat['id']))
   node=trident_node(node,mat['id'])
  if k=='shield':
   from shield_v37 import item_node,write_blocking
   write_blocking(model,mat['id'],ASSETS)
   node=item_node(mat['id'])
 else:node=None
 return model,texture,node,dict(material=mat['id'],weapon=k,bounds=[lo,hi],length_units=round(h,2),elements=len(boxes),mesh_faces=len(model.get('mesh_faces',[])),cutouts=sum(b['cutouts'] for b in weapon.meshes)+getattr(weapon,'mace_openings',0),frames=frames,atlas=atlas_size,texel_density=1,architecture=getattr(weapon,'v2_role','legacy_shield'),pbr='lab-pbr/1.3')

def select(cases,fallback):return {'type':'minecraft:select','property':'minecraft:component','component':'metallurgia:cast_metal','fallback':fallback,'cases':cases}
def model_node(m,k):return {'type':'minecraft:model','model':f'metallurgia:item/weapons/{m}/{k}'}
def ranged_node(mat,k):
 if k=='crossbow':
  from crossbow_v40 import item_node
  return item_node(mat)
 if k=='bow':
  from arrow_v39 import bow_node
  return bow_node(mat)
 plain=lambda state='':model_node(mat,k+state)
 pulling={'type':'minecraft:range_dispatch','property':'minecraft:use_duration' if k=='bow' else 'minecraft:crossbow/pull',
  'fallback':plain('_pulling_0'),'entries':[{'threshold':.65 if k=='bow' else .58,'model':plain('_pulling_1')},{'threshold':.9 if k=='bow' else 1.,'model':plain('_pulling_2')}]}
 if k=='bow':
  pulling['property']='metallurgia:bow_draw'
  pulling['entries']=[{'threshold':i/7,'model':plain('_pulling_'+str(i))} for i in range(1,8)]
 condition={'type':'minecraft:condition','property':'minecraft:using_item','on_false':plain(),'on_true':pulling}
 if k=='bow':return condition
 return {'type':'minecraft:select','property':'minecraft:charge_type','fallback':condition,'cases':[{'when':'arrow','model':plain('_arrow')},{'when':'rocket','model':plain('_firework')}]}
def main():
 parser=argparse.ArgumentParser();parser.add_argument('--only',default='');parser.add_argument('--kinds',default='');parser.add_argument('--poses-only',action='store_true');parser.add_argument('--include-shields',action='store_true');args=parser.parse_args()
 from arrow_v39 import write_vanilla
 if not args.kinds or 'bow' in args.kinds.split(','):write_vanilla(ASSETS)
 if not args.kinds or 'crossbow' in args.kinds.split(','):
  from crossbow_v40 import write_ammunition
  write_ammunition(ASSETS)
 mats=materials();text=(ROOT/'src/main/java/com/metallurgia/forging/ForgedKind.java').read_text(encoding='utf-8')
 if args.poses_only:
  byid={m['id']:m for m in mats}
  for path in (ASSETS/'models/item/weapons').rglob('*.json'):
   if path.stem.startswith('shield'):continue
   if set(json.loads(path.read_text(encoding='utf-8')))=={'parent'}:continue  # a phase that only points at its base model
   name=re.sub(r'_phase\d+$','',path.stem);stage=0
   if '_pulling_' in name:name,st=name.split('_pulling_');stage=int(st)+1
   weapon=Weapon(byid[path.parent.name],name,draw=stage).generate();model=json.loads(path.read_text(encoding='utf-8'));fit_hands(weapon,model['display']);fit_first(weapon,model['display'])
   if name=='katana':
    from katana_v6 import fit as fit_katana
    fit_katana(weapon,model['display'])
   if name=='greatsword':
    from greatsword_v9 import fit as fit_greatsword
    fit_greatsword(weapon,model['display'])
   if name=='longsword':
    from longsword_v11 import fit as fit_longsword
    fit_longsword(weapon,model['display'])
   if name=='rapier':
    from rapier_v12 import fit as fit_rapier
    fit_rapier(weapon,model['display'])
   if name=='dagger':
    from dagger_v13 import fit as fit_dagger
    fit_dagger(weapon,model['display'])
   if name=='stiletto':
    from stiletto_v14 import fit as fit_stiletto
    fit_stiletto(weapon,model['display'])
   if name=='pike':
    from pike_v15 import fit as fit_pike
    fit_pike(weapon,model['display'])
   if name=='halberd':
    from halberd_v16 import fit as fit_halberd
    fit_halberd(weapon,model['display'])
   if name=='glaive':
    from glaive_v17 import fit as fit_glaive
    fit_glaive(weapon,model['display'])
   if name=='flanged_mace':
    from mace_v18 import fit as fit_mace
    fit_mace(weapon,model['display'])
   if name=='scythe':
    from scythe_v19 import fit as fit_scythe
    fit_scythe(weapon,model['display'])
   if name=='trident':
    from trident_v23 import fit as fit_trident
    fit_trident(weapon,model['display'])
   if name=='warhammer':
    from warhammer_v24 import fit as fit_hammer
    fit_hammer(weapon,model['display'])
   if name=='lance':
    from lance_v27 import fit as fit_lance
    fit_lance(weapon,model['display'])
   if name=='double_blade':
    from double_blade_v26 import fit as fit_twinblade
    fit_twinblade(weapon,model['display'])
   if name=='war_axe':
    from war_axe_v25 import fit as fit_axe
    fit_axe(weapon,model['display'])
   if name=='bow':
    from bow_v29 import fit as fit_bow
    fit_bow(weapon,model['display'])
   dump(path,model)
  print('Held transforms updated without repainting textures.');return
 melee=re.findall(r'^\s*[A-Z_]+\("([a-z_]+)",\s*[\d.]+F',text,re.M)
 kinds=melee+['scepter','shield','bow','crossbow','arrow','pickaxe','shovel','hoe','axe','smith_hammer','tongs'];inventory=[];cases={k:[] for k in kinds}
 for mat in mats:
  if args.only and mat['id'] not in args.only.split(','):continue
  print(mat['id'],flush=True)
  for k in kinds:
   if args.kinds and k not in args.kinds.split(','):continue
   from fusion_weapons_v57 import FUSIONS
   if mat['id'] in FUSIONS and k in ('pickaxe','shovel','hoe','axe','smith_hammer','tongs'):
    if k=='tongs':
     from tool_tongs_v45 import item_node as retained_tongs
     cases[k].append({'when':mat['id'],'model':retained_tongs('iron')})
    else:cases[k].append({'when':mat['id'],'model':model_node('iron',k)})
    continue
   if k=='shield' and not args.include_shields:
    if not args.only:inventory.extend(x for x in json.loads((REPORT/'inventory.json').read_text(encoding='utf-8')) if x['material']==mat['id'] and x['weapon']=='shield')
    continue
   if k=='scepter' and not mat['legendary']:continue
   weapon=Weapon(mat,k).generate();model,texture,node,entry=bake(weapon);inventory.append(entry)
   if k in ('bow','crossbow'):
    # Preserve the vanilla draw and charged-rocket behavior; switch only the geometry.
    node=ranged_node(mat['id'],k)
    for stage in range(1,9 if k=='bow' else 4):bake(Weapon(mat,k,draw=stage).generate())
    if k=='crossbow':
     for loaded in ('crossbow_arrow','crossbow_firework'):bake(Weapon(mat,loaded).generate())
   if k=='tongs':
    from tool_tongs_v45 import item_node as tongs_node
    for size in ('small','medium','large'):bake(Weapon(mat,'tongs_'+size).generate())
    node=tongs_node(mat['id'])
   cases[k].append({'when':mat['id'],'model':node})
 if not args.only and not args.kinds:
  for k in kinds:
   if args.kinds and k not in args.kinds.split(','):continue
   if k=='shield' and not args.include_shields:continue
   fallback=next(x['model'] for x in cases[k] if x['when']==('ignite' if k=='scepter' else 'iron'))
   dump(GEN/f'items/forged_{k}.json',{'model':select(cases[k],fallback)})
  REPORT.mkdir(parents=True,exist_ok=True)
  dump(REPORT/'inventory.json',inventory)
  dump(ASSETS/'weapon_gallery_bounds.json',{x['material']+'/'+x['weapon']:x['bounds'] for x in inventory})
  dump(REPORT/'materials.json',[{k:v for k,v in m.items() if k!='palette'} for m in mats])
 if args.kinds and not args.only:
  from tool_fantasy_v45 import KINDS
  for tk in KINDS:
   if tk in args.kinds.split(','):
    if tk=='tongs':
     from tool_tongs_v45 import item_node as tongs_node,write_cups
     dump(GEN/'items/forged_tongs.json',{'model':select(cases[tk],tongs_node('iron'))})
     write_cups(ASSETS)
     dump(GEN/'items/tongs.json',{'model':tongs_node('copper')})
    else:dump(GEN/('items/forged_'+tk+'.json'),{'model':select(cases[tk],model_node('iron',tk))})
    if tk=='smith_hammer':dump(GEN/'items/smith_hammer.json',{'model':model_node('copper','smith_hammer')})
 if args.kinds and 'cleaver' in args.kinds.split(',') and not args.only:
  dump(GEN/'items/forged_cleaver.json',{'model':select(cases['cleaver'],model_node('iron','cleaver'))})
 if args.kinds and 'scepter' in args.kinds.split(',') and not args.only:
  dump(GEN/'items/forged_scepter.json',{'model':select(cases['scepter'],model_node('ignite','scepter'))})
 if args.kinds and 'crossbow' in args.kinds.split(',') and not args.only:
  dump(GEN/'items/forged_crossbow.json',{'model':select(cases['crossbow'],ranged_node('iron','crossbow'))})
 if args.kinds and 'bow' in args.kinds.split(',') and not args.only:
  dump(GEN/'items/forged_bow.json',{'model':select(cases['bow'],ranged_node('iron','bow'))})
 if args.kinds and 'shield' in args.kinds.split(',') and args.include_shields and not args.only:
  from shield_v37 import item_node
  dump(GEN/'items/forged_shield.json',{'model':select(cases['shield'],item_node('iron'))})
 if args.kinds:
  old=json.loads((REPORT/'inventory.json').read_text(encoding='utf-8'));old=[e for e in old if e['weapon'] in kinds];new={(e['material'],e['weapon']):e for e in inventory};merged=[new.pop((e['material'],e['weapon']),e) for e in old];merged.extend(new.values());dump(REPORT/'inventory.json',merged)
  merged=json.loads((REPORT/'inventory.json').read_text(encoding='utf-8'));dump(ASSETS/'weapon_gallery_bounds.json',{x['material']+'/'+x['weapon']:x['bounds'] for x in merged})
 print(f'{len(inventory)} appearances, {len(mats)} materials, {len(kinds)} weapon families')

if __name__=='__main__':main()
