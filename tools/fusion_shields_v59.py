"""Seven original colossal shields, physical pixel UVs and the existing native grip."""
import math
from weapon_mesh import Polygon,LineString
from weapon_fantasy_v5 import voxel
from bow_curve_v35 import bar
from fusion_weapons_v57 import FUSIONS

NAMES={
 'astral_crystal':'Relicário do Firmamento',
 'animic_crystal':'Bastião do Oni Dourado',
 'prismatic_crystal':'Catedral Prismática',
 'ascendite':'Égide da Árvore Ancestral',
 'valorite':'Muralha do Leão Soberano',
 'cataclysmite':'Reator do Cataclismo',
 'infernite':'Couraça do Arquidemônio',
}
OUTLINES={
 'astral_crystal':[(-12,10),(-11,18),(-6,20),(0,24),(6,20),(11,18),(12,10),(10,-5),(0,-20),(-10,-5)],
 'animic_crystal':[(-14,-12),(-14,15),(-10,21),(-5,23),(5,23),(10,21),(14,15),(14,-12),(9,-20),(-9,-20)],
 'prismatic_crystal':[(0,25),(6,20),(12,17),(14,10),(11,-8),(0,-21),(-11,-8),(-14,10),(-12,17),(-6,20)],
 'ascendite':[(0,23),(8,19),(14,12),(16,4),(13,-7),(6,-16),(0,-21),(-6,-16),(-13,-7),(-16,4),(-14,12),(-8,19)],
 'valorite':[(-15,-13),(-15,20),(-11,20),(-11,16),(-7,16),(-7,22),(-3,22),(-3,18),(3,18),(3,22),(7,22),(7,16),(11,16),(11,20),(15,20),(15,-13),(10,-20),(-10,-20)],
 'cataclysmite':[(-8,19),(8,19),(16,10),(16,-10),(8,-19),(-8,-19),(-16,-10),(-16,10)],
 'infernite':[(-15,13),(-11,21),(-5,17),(0,21),(5,17),(11,21),(15,13),(13,-6),(6,-16),(0,-22),(-6,-16),(-13,-6)],
}

class Shield:
 def __init__(self,w):self.w=w;self.mid=w.m['id'];self.i=list(FUSIONS).index(self.mid)
 def region(self,points):return Polygon([(8+x,8+y) for x,y in points])
 def plate(self,name,points,role='metal',d=.7,z=12,grid=.5):
  region=points if hasattr(points,'geom_type') else self.region(points)
  n=len(self.w.meshes);voxel(self.w,'f59_'+name,region,role,d,z,grid=grid)
  for p in self.w.meshes[n:]:p['fusion_shield59']=True
 def line(self,name,points,width=.65,role='trim',z=12.6,d=.4):
  shape=LineString([(8+x,8+y) for x,y in points]).buffer(width/2,cap_style=3,join_style=2)
  self.plate(name,shape,role,d,z,grid=.25)
 def jewel(self,name,x,y,rx,ry,z=14,role='glass'):
  self.plate(name+'_bezel',[(x,y+ry+1),(x+rx+1,y),(x,y-ry-1),(x-rx-1,y)],'trim',1.6,z-1,grid=.5)
  self.plate(name+'_crystal',[(x,y+ry),(x+rx,y),(x,y-ry),(x-rx,y)],role,1.5,z,grid=.5)
  self.plate(name+'_raised_facet',[(x,y+ry*.76),(x+rx*.63,y),(x,y-ry*.76),(x-rx*.63,y)],'gem',1,z+1,grid=.5)
  self.line(name+'_heart_light',[(x,y-ry*.35),(x,y+ry*.35)],.7,'rune',z+1.7,.2)
 def horn(self,name,side,points,widths,role='metal',z=13):
  centers=[(8+side*x,8+y,z+dz) for x,y,dz in points]
  p=bar(self.w,'f59_'+name,centers,widths,[max(.15,w*.9) for w in widths],role)
  p['fusion_shield59']=True
 def base(self):
  poly=self.region(OUTLINES[self.mid]);inner=poly.buffer(-1.55,join_style=2)
  self.plate('continuous_armored_body',poly,'metal',2.25,10.5,1)
  self.plate('deep_forged_rim',poly.difference(inner),'trim',2.9,10.9,.5)
  self.plate('recessed_heraldic_field',inner.buffer(-.45,join_style=2),'wood' if self.mid=='ascendite' else 'metal',.55,11.92,1)
  rim=inner.buffer(-.35,join_style=2).difference(inner.buffer(-.85,join_style=2))
  self.plate('inner_chased_keyline',rim,'engraved',.4,12.25,.5)
  # Rear hardware connects the fixed native palm to the actual thick shield.
  w=self.w
  w.c('e37_grip',8,4.7,1.3,6.6,'binding',z=6,d=1)
  for y in (4.7,10.8):
   w.c('e37_grip_mount',8,y,3.4,.7,'metal',z=7.85,d=3.5)
   w.c('e37_grip_ferrule',8,y,1.65,.45,'trim',z=6,d=1.3)
  self.plate('rear_crossbrace',[(-4,-5),(-3,-6),(4,5),(3,6)],'engraved',.45,9.15)
  for side in (-1,1):
   for j in range(3):
    x=side*(10 if self.mid!='ascendite' else 12);y=12-j*10
    self.plate('rim_square_rivet',[(x-.65,y-.65),(x+.65,y-.65),(x+.65,y+.65),(x-.65,y+.65)],'metal',.65,12.65)
 def astral(self):
  for side in (-1,1):
   for j in range(4):
    y=12-j*7;reach=19+(j%2)*2
    pts=[(side*6,y-2),(side*9,y-3),(side*reach,y+9-j),(side*(reach-4),y+5-j),(side*9,y+1)]
    self.plate('seraph_armor_pinion',pts,'crystal_blade',1.1,12.6+j*.13)
    self.line('seraph_luminous_rachis',[(side*8,y),(side*(reach-2),y+6-j)],.5,'rune',13.4+j*.13,.2)
   self.line('stellar_spine',[(side*4,17),(side*6,8),(side*3,-11)],.9,'trim',12.9,.6)
  star=[(0,17),(2,7),(8,3),(2,-1),(0,-13),(-2,-1),(-8,3),(-2,7)]
  self.plate('great_astral_cross_setting',star,'trim',2.4,13.1)
  self.jewel('astral_heart',0,3,4.7,8.5,15,'glass')
  for y in (20,-16):self.jewel('constellation_seal',0,y,1.1,1.7,13.9,'rune')
 def animic(self):
  self.plate('oni_mask_cowl',[(-10,10),(10,10),(11,-1),(7,-12),(0,-16),(-7,-12),(-11,-1)],'cloth',1.8,12.5)
  self.plate('oni_gold_face',[(-9,8),(9,8),(9,-3),(5,-10),(0,-12),(-5,-10),(-9,-3)],'trim',2.8,13.2)
  for side in (-1,1):
   self.plate('oni_cheek_muscle',[(side*3,0),(side*8,2),(side*11,-1),(side*7,-6),(side*4,-5)],'trim',1.8,14.7)
   self.plate('oni_eye_socket',[(side*2.2,4.4),(side*7,5.3),(side*6.4,1.7),(side*2.5,1.5)],'edge',.5,14.85)
   self.line('oni_jade_eye',[(side*3,3.3),(side*6,3.8)],.85,'rune',15.25,.25)
   self.line('oni_fierce_brow',[(side*1,6),(side*5.7,7.2),(side*9,5.5)],1.2,'trim',15.2,.8)
   self.plate('oni_attached_fang',[(side*3.5,-5),(side*6,-4),(side*5,-11)],'trim',1.25,15.8)
   self.horn('oni_curved_golden_horn',side,[(8,14,0),(13,18,.4),(15,24,0),(12,28,.3),(9.8,25,.8)],[4.2,3.7,2.5,1.4,.2],'trim',13)
   for j in range(3):self.line('oni_lamellar_binding',[(side*11,9-j*7),(side*12.3,6-j*7)],.7,'trim',12.6,.5)
  self.plate('oni_raised_nose',[(-2,6),(2,6),(2.7,-2),(0,-4),(-2.7,-2)],'metal',2.4,15.6)
  self.line('oni_mouth_recess',[(-5,-5.5),(0,-7),(5,-5.5)],1.3,'edge',15.3,.3)
  self.jewel('oni_forehead_jade',0,11,2,3.5,14.4,'glass')
  for x in (-8,-4,0,4,8):
   self.plate('ritual_hanging_lamella',[(x-1.3,-14),(x+1.3,-14),(x+1.2,-21),(x,-23),(x-1.2,-21)],'trim',.7,11.5)
   self.line('ritual_lamella_glyph',[(x,-16),(x,-19)],.45,'rune',12.05,.2)
 def prism(self):
  for side in (-1,1):
   self.plate('cathedral_high_buttress',[(side*4,-15),(side*10,-7),(side*12,13),(side*9,22),(side*8,9),(side*7,-5)],'trim',1.6,12.8)
   for j in range(3):
    x=side*(4.3+j*4);top=30-j*3
    self.plate('glacial_crown_spire',[(x-1.5,12),(x+1.5,12),(x+1.8,top-5),(x,top),(x-1.8,top-5)],'glass' if j!=1 else 'crystal_blade',1.8,13.6+j*.25)
    self.line('cathedral_spire_gilt',[(x,13),(x,top-5)],.6,'trim',14.75+j*.25,.35)
   for j in range(2):
    y=3-j*12
    self.plate('prismatic_outer_blade',[(side*11,y-5),(side*16,y-2),(side*19,y+7),(side*14,y+3)],'glass',1.1,12.7)
   self.line('solar_frost_arch',[(side*11,8),(side*6,12),(side*2,16)],.9,'trim',14.1,.7)
  self.jewel('great_prismatic_lens',0,1,5.2,13,15,'glass')
  self.plate('lower_prism_keel',[(-3,-12),(0,-23),(3,-12),(0,-16)],'trim',1.3,13.4)
 def tree(self):
  self.plate('elder_deep_bark',[(-4,-18),(4,-18),(3,6),(7,14),(3,13),(0,8),(-3,13),(-7,14),(-3,6)],'trim',2.7,13)
  self.line('living_sap_channel',[(0,-15),(0,3),(0,12)],.85,'rune',14.6,.35)
  for side in (-1,1):
   self.line('great_elder_branch',[(0,-3),(side*7,4),(side*11,11),(side*17,17)],2.0,'trim',13.3,1.2)
   self.line('lower_elder_root',[(0,-11),(side*7,-15),(side*12,-19)],1.5,'trim',12.7,.9)
   for j in range(4):
    x=side*(5.5+j*3);y=9+j*1.3
    self.plate('elder_armored_leaf',[(x,y-3),(x+side*5,y),(x+side*7,y+7),(x+side*2,y+5),(x-side*.7,y+1)],'metal',1.1,13.5+j*.14)
    self.line('elder_silver_leaf_vein',[(x,y),(x+side*4,y+4)],.65,'trim',14.3+j*.14,.3)
   for j in range(2):self.plate('root_side_talon',[(side*11,-j*9),(side*17,1-j*9),(side*20,6-j*9),(side*16,5-j*9),(side*10,2-j*9)],'metal',1.4,12.7)
  self.jewel('seed_of_ascension',0,4,3.3,5.4,15,'gem')
  self.jewel('lower_living_knot',0,-14,1.6,2.6,14.6,'rune')
 def valor(self):
  mane=[]
  for j in range(24):
   a=math.pi/2+j*math.tau/24;r=12 if j%2==0 else 9.3
   mane.append((math.cos(a)*r,2+math.sin(a)*r*1.1))
  self.plate('great_crimson_lion_mane',mane,'trim',2.8,13)
  self.plate('lion_armored_face',[(-7,8),(7,8),(8,1),(5,-6),(0,-9),(-5,-6),(-8,1)],'metal',3.2,14.4)
  for side in (-1,1):
   self.line('lion_heavy_brow',[(side*1.5,6.6),(side*5.5,7),(side*8,4.5)],1.7,'metal',16.1,1)
   self.line('lion_amber_eye',[(side*3,4.7),(side*6,4.6)],.7,'rune',16.2,.3)
   self.plate('lion_sculpted_muzzle',[(side*.4,1.3),(side*4,2),(side*6,-1),(side*4,-4),(side*.3,-3)],'metal',2.2,16.5)
   self.plate('lion_large_tusk',[(side*3.4,-3),(side*5.3,-2),(side*5,-8),(side*4,-10)],'ivory',1.4,17.1)
   self.plate('fortress_shoulder_merlon',[(side*11,10),(side*18,11),(side*19,20),(side*16,18),(side*14,14)],'metal',2,12.1)
   for j in range(3):self.line('fortress_lower_chevron',[(side*2,-11-j*2.4),(side*10,-8-j*2.4)],.9,'trim',12.7,.65)
  self.plate('lion_nose',[(-2.6,2.3),(2.6,2.3),(0,-1.1)],'trim',1.4,17.9)
  self.plate('sovereign_crown',[(-7,12),(-8,18),(-4,15),(0,21),(4,15),(8,18),(7,12)],'metal',1.5,13.1)
  self.jewel('royal_crown_ruby',0,15,1.5,2.2,14.6,'gem')
 def storm(self):
  def ring(name,rx,ry,thick,z,role):
   points=[(math.cos(math.tau*j/8+math.pi/8)*rx,math.sin(math.tau*j/8+math.pi/8)*ry) for j in range(9)]
   self.line(name,points,thick,role,z,.8)
  ring('outer_reactor_cage',21,24,1.65,12.2,'metal')
  ring('gilded_inductor',14,16,1.45,13.3,'trim')
  ring('raised_inner_coil',10.5,12,1.1,14.5,'metal')
  for j in range(8):
   a=math.tau*j/8+math.pi/8;x,y=math.cos(a)*16,math.sin(a)*18
   self.line('reactor_radial_clamp',[(x*.78,y*.78),(x*1.2,y*1.2)],1.35,'trim',12.9,.9)
   self.jewel('charged_reactor_node',x,y,1.1,1.6,14.1,'rune')
  self.jewel('cataclysm_reactor_core',0,0,6.5,8.5,15,'gem')
  for side in (-1,1):
   self.plate('forked_storm_conductor',[(side*11,1),(side*20,6),(side*17,9),(side*25,17),(side*22,7),(side*24,3),(side*15,-1)],'metal',1.2,12.6)
   self.line('travelling_lightning',[(side*12,2),(side*18,5),(side*16,8),(side*21,12)],.65,'rune',13.5,.25)
 def infernal(self):
  self.plate('archdemon_cranium',[(-9,10),(-5,15),(0,12),(5,15),(9,10),(10,-2),(5,-10),(0,-15),(-5,-10),(-10,-2)],'metal',3.2,13.2)
  for side in (-1,1):
   self.horn('great_volumetric_demon_horn',side,[(8.5,13,0),(14,18,.7),(16.5,24,1.1),(15.5,30,.5),(11.5,33,.1)],[5,4.5,3.3,2,.15],'metal',12.5)
   self.line('horn_ember_root',[(side*9,14),(side*13,19),(side*14.5,23)],.65,'rune',15.4,.3)
   self.line('demon_copper_brow',[(side*1,9),(side*5,10),(side*10,7)],1.2,'trim',15.2,.9)
   self.plate('demon_dark_eye_socket',[(side*2,6),(side*7,8),(side*8,3),(side*3,3)],'edge',.5,15.1)
   self.line('demon_living_eye',[(side*3,5.5),(side*6.5,6.2)],.85,'rune',15.6,.3)
   self.plate('archdemon_cheekbone',[(side*3,0),(side*10,3),(side*12,-1),(side*7,-5),(side*4,-5)],'trim',1.8,15.3)
   self.plate('great_copper_fang',[(side*4,-4),(side*6.4,-3),(side*6,-10),(side*4.5,-13)],'trim',1.4,16.1)
   for j in range(3):
    y=6-j*8
    self.plate('infernal_flank_blade',[(side*11,y-3),(side*16,y-1),(side*23,y+6),(side*18,y+4),(side*13,y+1)],'metal',1.9,12.1+j*.2)
    self.line('flank_ember_fissure',[(side*13,y),(side*18,y+3)],.55,'rune',13.3+j*.2,.25)
  self.plate('demon_raised_nasal_blade',[(-1.8,10),(1.8,10),(2.5,-2),(0,-5),(-2.5,-2)],'metal',2.2,16.2)
  for j in range(3):self.line('infernal_jaw_furnace',[(-3.6,-6-j*2),(3.6,-6-j*2)],.8,'rune',16.25,.3)
  self.jewel('eclipse_forehead_core',0,13,2.2,3.4,15.3,'gem')

def build(w):
 s=Shield(w);s.base()
 getattr(s,{'astral_crystal':'astral','animic_crystal':'animic','prismatic_crystal':'prism','ascendite':'tree','valorite':'valor','cataclysmite':'storm','infernite':'infernal'}[w.m['id']])()
 from pike_v15 import meshify
 from fusion_weapons_v58 import inverse_scale
 meshify(w);inverse_scale(w,w.meshes)
 w.fusion_shield_v59=True;w.shield_title=NAMES[w.m['id']];w.shield_size_class='colossal'
 w.shield_outline=w.m['id'];w.shield_motif=w.m['motif'];w.shield_grip=[8,8,6]
 w.hilt=8/(.8+.2*w.m['length']);w.katana_grip=[8,w.hilt,6]
 w.v2_role='v59_colossal_shield_'+w.m['id']
