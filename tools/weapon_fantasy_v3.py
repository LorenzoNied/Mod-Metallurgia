"""V3 authored fantasy constructions. Different structures, not a shared sword with badges.

References and design studies: docs/REFERENCIAS_ARMAS_FANTASY_V3.md.
Beveled meshes keep continuous projected UVs at one unit per texel.
"""
import math

def smooth(points,steps=4):
 out=[]
 for i in range(len(points)-1):
  a=points[max(0,i-1)];b=points[i];c=points[i+1];d=points[min(len(points)-1,i+2)]
  for j in range(steps):
   t=j/steps
   out.append(tuple(.5*((2*b[k])+(-a[k]+c[k])*t+(2*a[k]-5*b[k]+4*c[k]-d[k])*t*t+(-a[k]+3*b[k]-3*c[k]+d[k])*t*t*t) for k in (0,1)))
 return out+[points[-1]]

LANGUAGES={
 'forge':['tin','iron','steel','nickel','zinc','stainless_steel','damascus_steel'],
 'relic':['copper','bronze','brass','gold','electrum','platinum'],
 'citadel':['lead','tungsten','tungsten_carbide','nickel_steel','chromium','bismuth','resolvite','couragite'],
 'dragon':['adamantite','brasanium','ignite','furorite','blood_crystal'],
 'moon':['silver','umbralium','umbrite','amethyst','void_crystal','eclipsite'],
 'winter':['mithril','glacite','glacial_crystal','quartz'],
 'tide':['orichalcum','sapphire','abyssite'],
 'storm':['cobalt','titanium','fulgurite','tempestite'],
 'celestial':['astralium','aurorite','ethereal_crystal'],
 'solar':['solarite','solar_crystal','ruby','topaz'],
 'ritual':['jade','emerald','luminium','esperite','spirit_crystal','vaporite'],
}
BY_ID={key:(language,i) for language,keys in LANGUAGES.items() for i,key in enumerate(keys)}

from weapon_mesh import solid, ribbon as path, cone

def poly(w,name,points,role='blade',depth=1.3,z=8,step=1,holes=True):
 # Heads follow their own material's forging language as well as their family.
 # Preserve Japanese blade curvature and the already authored sword profiles.
 sculpted={'pike_leaf','naginata','halberd_axe','halberd_top_spike','trident_prong','crescent_axe','anchor_fluke','hooked_talon'}
 if name in sculpted:
  lo=min(p[1] for p in points);hi=max(p[1] for p in points);L=max(.1,hi-lo)
  center=(min(p[0] for p in points)+max(p[0] for p in points))/2
  W=max(p[0] for p in points)-min(p[0] for p in points)
  arch=w.arch;v=w.variant
  new=[]
  for x,y in points:
   t=(y-lo)/L;f=math.sin(math.pi*t);bend=0;wide=1
   if arch=='relic':wide=.80+.40*f;bend=-W*.11*f
   elif arch=='citadel':wide=1.35-.30*t
   elif arch=='dragon':wide=1.15+.22*f;bend=-W*.18*f
   elif arch=='moon':wide=.78+.16*f;bend=W*.38*t*t
   elif arch=='winter':wide=.86+.18*f;bend=-W*.12*f
   elif arch=='tide':wide=.92+.28*f;bend=W*.25*math.sin(t*math.pi*1.4)
   elif arch=='storm':wide=.8+.28*f;bend=W*.18*math.sin(t*math.pi*2)
   elif arch=='celestial':wide=.74+.18*f;bend=-W*.24*t*f
   elif arch=='solar':wide=.85+.43*f;bend=W*.09*f
   elif arch=='ritual':wide=.90+.25*f;bend=W*.20*t*t
   # Small per-material asymmetry supplements the authored architecture.
   wide*=.94+(v%4)*.045
   new.append((center+(x-center)*wide+bend,y))
  points=new
 solid(w,name,points,role,depth,z,step,holes)

def ring(w,name,x,y,r,thickness=1,role='trim',sides=12,z=8,depth=.9,start=0,end=360):
 n=max(3,math.ceil(sides*(end-start)/360))
 pts=[(x+math.cos(math.radians(start+(end-start)*i/n))*r,y+math.sin(math.radians(start+(end-start)*i/n))*r) for i in range(n+1)]
 path(w,name,pts,thickness,role,depth,z)

def crescent(w,name,x,y,r,width,start=30,end=275,role='blade',depth=1.5):
 outer=[];inner=[];n=16
 for i in range(n+1):
  a=math.radians(start+(end-start)*i/n);t=i/n
  outer.append((x+math.cos(a)*r,y+math.sin(a)*r))
  rr=r-width*(.22+.78*math.sin(math.pi*t)**.7)
  inner.append((x+math.cos(a)*rr,y+math.sin(a)*rr))
 poly(w,name,outer+inner[::-1],role,depth)

def grip(w,height=7,shaft=False):
 w.hilt=height
 w.c('v2_tang',8,-.3,1.6,height+1.2,'obsidian',d=1.8)
 w.c('tsukamaki' if not shaft else 'haft_binding',8,.6,2.7 if not shaft else 2.2,height-1,'binding',d=2.2)
 w.c('kashira',8,-.6,3.3,1.2,'engraved',d=2.6)
 w.c('fuchi',8,height-.6,3.5,1.25,'engraved',d=2.6)
 if w.arch in ('dragon','winter'):
  poly(w,'pommel_fang',[(6.4,0),(7,-3),(8,-1.4),(9,-3),(9.6,0)],'ivory' if w.arch=='dragon' else 'crystal_blade',1.4)
 elif w.arch in ('moon','ritual','tide'):
  ring(w,'pommel_ring',8,-1.5,1.6,.7,'trim',8)
 elif w.arch in ('solar','celestial'):
  w.diamond('pommel_star',8,-1.2,2,'gem',d=1.5)
 # Raised menuki and physically separate handle end caps, rather than a plain bar.
 w.c('menuki',8,height*.55,1.5,1.8,'trim',z=6.7,d=.4,rot=45)

def tassels(w,x,y,long=False):
 for side in (-1,1):
  length=(6 if long else 3.5)+(w.variant%3)*.6
  path(w,'silk_cord',[(x,y),(x+side*1.3,y-1),(x+side*1.6,y-length)],.45,'cloth',.45,6.4)
  w.c('brocade_tassel',x+side*1.6,y-length-2.4,1.6,2.6,'binding',z=6.5,d=.5,rot=side*12)

def crest(w,x,y,r=3):
 a=w.arch
 if a=='dragon':
  for s in (-1,1):
   poly(w,'dragon_jaw',[(x+s*.8,y-.4),(x+s*4,y+1),(x+s*5.4,y+4),(x+s*3.3,y+2.2),(x+s*2.2,y+4.7)],'obsidian',1.9)
   path(w,'dragon_tooth',[(x+s*3.8,y+1),(x+s*3.4,y+3)],.85,'ivory',.8,6.8)
  w.diamond('dragon_eye',x,y+1.2,1.2,'rune',z=6.6,d=.5)
 elif a=='moon':crescent(w,'lunar_guard',x,y,r+1,1.4,35,320,'trim',1.1)
 elif a in ('solar','celestial'):
  ring(w,'open_astrolabe',x,y,r,1,'engraved',8)
  for i in range(6 if a=='solar' else 4):
   t=i*math.tau/(6 if a=='solar' else 4)
   w.diamond('corona_jewel',x+math.cos(t)*(r+.7),y+math.sin(t)*(r+.7),1,'rune' if w.epic else 'gem',z=7,d=.65)
 elif a=='winter':
  for s in (-1,1):poly(w,'ice_guard',[(x+s,y-1),(x+s*5,y+3),(x+s*3,y+2),(x+s*3.8,y+5)],'crystal_blade',1.1)
 elif a=='ritual':
  ring(w,'tsuba_inner',x,y,r,.8,'engraved',8)
  w.c('ritual_crosspiece',x,y+1.8,9,1,'trim',d=1.6)
  tassels(w,x,y,True)
 elif a=='tide':
  for s in (-1,1):crescent(w,'shell_wing',x+s*2.2,y,2.8,1.1,20 if s<0 else 160,205 if s<0 else 345,'trim',1.4)
 elif a=='storm':
  for s in (-1,1):poly(w,'bolt_quillon',[(x,y),(x+s*5,y+1),(x+s*3,y+2),(x+s*6,y+4),(x+s*1,y+2)],'trim',1.1)
 elif a=='citadel':
  for s in (-1,1):w.c('bastion_guard',x+s*3,y-1,3,3,'engraved',d=2.5,rot=s*22.5)
 else:
  w.c('swept_crossguard',x,y,8+.7*w.variant,1.3,'engraved',d=2)
  for s in (-1,1):w.c('quillon_cap',x+s*4,y-.5,1.2,2.3,'trim',d=1.4,rot=s*25)

def katana(w):
 grip(w,8);a=w.arch;v=w.variant
 # Nodachi proportions and a true single-edged, continuously curved silhouette.
 length=min(35.0,25+max(0,w.m['rank']-2)*1.6+w.m['length']*1.5);curve={'dragon':6.3,'moon':8,'winter':3.4,'ritual':5.6,'solar':3,'celestial':6.1,'tide':7,'storm':4.3,'citadel':2.4}.get(a,4)
 width={'dragon':4.6,'citadel':5.1,'winter':3.7,'moon':3.1,'ritual':3.6}.get(a,3.8)+w.m['width']*.3
 y=9;left=[];right=[]
 for i in range(17):
  t=i/16;cx=8+curve*t*t;bw=width*(1-.32*t)
  if a=='dragon':bw*=1+.13*math.sin(t*math.pi*6)
  if a=='citadel':bw*=1-.11*int(t*3)
  left.append((cx-bw*.52,y+length*t));right.append((cx+bw*.48,y+length*t))
 # Long kissaki with one sharp diagonal, instead of a stacked square tip.
 poly(w,'katana_hamon',left[:-1]+[(8+curve+1.4,y+length+1.6)]+right[-2::-1],'crystal_blade' if w.m['gem'] else 'blade',1.9)
 path(w,'mune_spine',[(8-width*.38,9),(8+curve*.25-width*.4,9+length*.50),(8+curve*.75-width*.30,9+length*.85)],.7,'obsidian' if a=='dragon' else 'metal',1.9,8.25)
 # Habaki is visibly separate from both blade and tsuba.
 w.c('habaki_collar',8,8.25,width+1,2.2,'engraved',d=2)
 if a in ('ritual','relic','forge'):
  ring(w,'tsuba_ring',8,8,3.5,.85,'engraved',12,depth=1.3)
  for s in (-1,1):w.c('tsuba_bridge',8+s*2.2,7.5,2,.8,'trim',d=1.2)
  if a!='forge' or v%2:tassels(w,8,6,True)
 else:
  ring(w,'tsuba_sukashi',8,8,3.6,.75,'engraved',16,depth=1.2)
  for side in (-1,1):path(w,'tsuba_leaf',[(8,8),(8+side*2,10.5),(8+side*3.2,8)],.55,'trim',.65,7.1)
  if w.epic:crest(w,8,10.5,2.2)
 if a=='dragon' and w.m['crystal']:
  for i in range(2):
   yy=13+i*4.8;t=(yy-9)/length;xx=8+curve*t*t-width*.52
   poly(w,'spine_barb',[(xx+.3,yy),(xx-2.6,yy+1),(xx-.2,yy+3)],'obsidian' if a=='dragon' else 'trim',1)
 if a in ('winter','celestial','moon') and w.epic:
  for i in range(3):
   xx=8+curve*(.25+i*.21)**2-width*.7-1.3;yy=16+i*6
   w.diamond('suspended_katana_seal',xx,yy,1.1,'rune',z=7,d=.5,moving=True)
 if a=='ritual':w.c('ofuda_katana',4,1.5,2,4.8,'ivory',z=7,d=.5,rot=-16)
 key=w.m['id']
 if key=='void_crystal':
  split=9+length*.65
  # Open inscription already pierces the spectral blade; suspended seals animate independently.
  pass
  xx=8+curve*.65**2
  path(w,'void_blade_tether',[(xx,split-1.6),(xx+.9,split+2)],.55,'rune',.55)
 elif key=='ethereal_crystal':
  for i in range(3):
   yy=13+i*5.5;t=(yy-9)/length;xx=8+curve*t*t-width*.5
   poly(w,'seraph_katana_plume',[(xx+1,yy),(xx-3.5,yy+6),(xx-1,yy+4),(xx+.6,yy+6.5)],'ivory',.85)
 elif key=='glacial_crystal':
  for i in range(3):
   yy=15+i*5;t=(yy-9)/length;xx=8+curve*t*t-width*.5
   poly(w,'katana_ice_razor',[(xx+.5,yy),(xx-2.8,yy+3.8),(xx-1,yy+5),(xx+1,yy+1.5)],'crystal_blade',1.05)
 elif key=='solar_crystal':
  ring(w,'katana_solar_seal',8,8,4.5,.65,'trim',12,start=35,end=325)
  for side in (-1,1):poly(w,'katana_helios_ray',[(8+side*2,10),(8+side*5.8,14),(8+side*3,12),(8+side*4.5,16)],'engraved',1)
 elif key=='blood_crystal':
  for i in range(3):
   yy=14+i*5.3;xx=8+curve*((yy-9)/length)**2-width*.45
   poly(w,'katana_dragon_fang',[(xx,yy),(xx-2.6,yy+2.3),(xx-.3,yy+1.1)],'ivory',.65)
 elif key=='spirit_crystal':
  for i in range(2):crescent(w,'katana_dragon_scroll',7+i*1.1,12+i*3,2.3,.55,10,295,'trim',.55)
 w.v2_role='nodachi_'+a

def sword(w):
 k=w.kind;a=w.arch;small=k in ('dagger','stiletto','throwing_knife');two=k=='double_blade'
 h=3.8 if small else 8 if k=='greatsword' else 6
 grip(w,h);wth={'greatsword':7.3,'longsword':4.9,'rapier':1.45,'dagger':3.6,'stiletto':1.5,'throwing_knife':2.7,'double_blade':4.4}[k]
 width=wth*(.90+w.m['width']*.14);length={'greatsword':35,'longsword':30,'rapier':32,'dagger':12,'stiletto':14,'throwing_knife':11,'double_blade':15}[k]
 if k=='rapier':
  ring(w,'swept_basket',9,h-1.1,3.6,.8,'engraved',12,depth=1.0)
  ring(w,'basket_depth',8,h-1.1,2.8,.65,'trim',10,z=9.3,depth=.8)
  w.c('ricasso',8,h,width+1.2,3,'engraved',d=1.8)
 elif not small:crest(w,8,h,3.5 if k=='greatsword' else 2.8)
 elif k!='throwing_knife':
  w.c('knife_guard',8,h,5,1,'trim',d=1.5,rot=10 if a=='tide' else 0)
 def blade(y,L,W,sgn=1):
  bend={'dragon':-4.3,'moon':5.5,'tide':3.2,'ritual':2.0}.get(a,0)
  if k in ('rapier','stiletto'):bend=0
  pointsL=[];pointsR=[]
  for i in range(13):
   t=i/12;cx=8+bend*t*t;shape=1-.72*t
   if a in ('solar','ritual','tide'):shape=.62+.55*math.sin(math.pi*t)
   if a=='dragon':shape=1.05-.35*t+(.14 if i%3==0 else 0)
   if a=='citadel':shape=1.1-(.28 if t>.70 else 0)
   if a=='storm':cx+=.65*math.sin(t*math.pi*4)
   pointsL.append((cx-W*shape/2,y+sgn*L*t));pointsR.append((cx+W*shape/2,y+sgn*L*t))
  poly(w,k+'_blade',pointsL[:-1]+[(8+bend,y+sgn*(L+1.3))]+pointsR[-2::-1],'crystal_blade' if w.m['gem'] else 'blade',2.6 if k=='greatsword' else 1.6)
  if False:
   path(w,'raised_fuller',[(8,y),(8+bend*.3,y+sgn*L*.5),(8+bend*.7,y+sgn*L*.82)],.8,'engraved',.45,6.9)
  if a=='dragon' and not small:
   for i in range(3):
    yy=y+sgn*(5+i*5);xx=8+bend*((5+i*5)/L)**2-W*.42
    poly(w,'blade_hook',[(xx+.3,yy),(xx-3,yy-1),(xx-1,yy+sgn*3.5)],'blade',1.2)
  if a=='moon' and w.epic and W>3:
   for i in range(3):w.diamond('orbiting_shard',8-W*.6-1, y+sgn*(7+i*5),1,'rune',d=.6,moving=True)
  if a=='celestial' and W>3 and not small:
   for s in (-1,1):path(w,'winged_ricasso',[(8+s*W*.2,y+4*sgn),(8+s*(W*.5+2),y+9*sgn),(8+s*(W*.3+2),y+14*sgn)],1.2,'ivory',.8)
 blade(h+1,length,width)
 if two:blade(-1,15,width,-1)
 if k=='dagger' and a in ('moon','tide','ritual'):tassels(w,8,2)
 w.v2_role=k+'_'+a

def bow(w):
 a=w.arch;v=w.variant;p=max(0,(w.draw-1)/7);grip(w,6)
 top=27.8 if a=='ritual' else 23.8;bottom=-12.5 if a=='ritual' else -16.5
 paths={
  'dragon':([(8,6),(3,10),(1,16),(5,21),(11,top)],[(8,0),(3,-4),(2,-10),(7,bottom-1),(11,bottom)]),
  'moon':([(8,6),(1,10),(-1,17),(4,23),(11,top)],[(8,0),(2,-3),(0,-10),(5,bottom),(11,bottom)]),
  'winter':([(8,6),(4,9),(1,16),(6,22),(12,top)],[(8,0),(3,-4),(2,-11),(8,bottom),(12,bottom)]),
  'citadel':([(8,6),(2,9),(2,17),(7,17),(12,top)],[(8,0),(2,-3),(2,-10),(8,-10),(12,bottom)]),
  'ritual':([(8,6),(5,11),(6,19),(10,top)],[(8,0),(5,-5),(6,-11),(11,bottom)]),
  'tide':([(8,6),(1,12),(2,20),(8,25),(12,top)],[(8,0),(2,-5),(0,-11),(7,-17),(12,bottom)]),
 }
 upper,lower=paths.get(a, ([(8,6),(2,11),(3,18),(11,top)],[(8,0),(2,-5),(3,-12),(11,bottom)]))
 def flex(points,upper):
  out=[]
  for i,(x,y) in enumerate(points):
   t=i/(len(points)-1);out.append((x+p*4.7*t*t,y+(-1 if upper else 1)*p*2*t*t))
  return out
 upper,lower=flex(upper,True),flex(lower,False)
 if a!='citadel':upper,lower=smooth(upper),smooth(lower)
 for side,pts in enumerate((upper,lower)):
  role='obsidian' if a=='dragon' else 'engraved' if a=='citadel' else 'crystal_blade' if w.m['gem'] else 'metal'
  widths=[2.6-1.1*i/max(1,len(pts)-2) for i in range(len(pts)-1)]
  if a in ('citadel','dragon','solar'):widths=[x+.8 for x in widths]
  path(w,'upper_limb' if side==0 else 'lower_limb',pts,widths,role,2.0)
  # Side plates and bevels trace each arm, rather than decorations around the grip only.
  path(w,'limb_inlay',[(x-.2,y) for x,y in pts],.65,'trim',.5,6.7)
  if a in ('celestial','solar','winter'):
   offset=-3.4 if a!='winter' else -2.5
   parallel=[(x+offset,y) for x,y in pts[1:]]
   path(w,'split_outer_limb',parallel,1.4,'ivory' if a=='celestial' else 'crystal_blade',1.1)
   path(w,'limb_bridge',[pts[1],parallel[0]],1,'engraved',1)
  if a in ('dragon','winter','storm'):
   for i,(x,y) in enumerate(pts[3:-1:4] if len(pts)>8 else pts[1:-1]):
    s=1 if side==0 else -1
    poly(w,'bow_talon',[(x,y-1),(x-4.8,y+s*2),(x-2,y+s*4),(x+.6,y+1)],'ivory' if a=='dragon' else 'crystal_blade' if a=='winter' else 'trim',1.3)
  if a=='moon':
   for x,y in (pts[3:-1:5] if len(pts)>8 else pts[1:-1]):crescent(w,'bow_moon_link',x-1,y,2.6,.85,50,300,'trim',1)
  if a=='ritual':
   x,y=pts[1];w.c('bow_ofuda',x-2,y-3,2,4,'ivory',z=7,d=.55,rot=12)
  if a=='tide':
   x,y=pts[2];s=1 if side==0 else -1
   poly(w,'bow_manta_fin',[(x+1,y),(x-5.5,y-s*2),(x-2.5,y+s*4),(x+2,y+s*3)],'crystal_blade' if w.m['gem'] else 'blade',1)
  if a=='citadel':
   x,y=pts[2];ring(w,'recurve_cam',x,y,2.3,.7,'trim',8)
   w.c('laminate_joint',x,y-1.3,4.5,2.6,'engraved',d=2.8)
 if a=='solar':ring(w,'sun_bow_halo',5,3,5.2,.8,'engraved',12,depth=1.1,start=55,end=305)
 if a=='celestial':
  for i in (-1,1):w.diamond('bow_star_core',4,3+i*5.5,2,'rune',d=1,moving=True)
 if a=='storm':path(w,'lightning_riser',[(7,0),(3,2),(7,4),(4,6),(8,8)],1.2,'rune',.8,6.5)
 # String and nock share the same exact anchor points in every draw state.
 tip_top,tip_bottom=upper[-1],lower[-1];nx=(tip_top[0]+tip_bottom[0])/2+7.4*p;ny=7.8
 if w.draw:
  path(w,'taut_bowstring',[tip_bottom,(nx,ny),tip_top],.32,'rune' if w.epic else 'ivory',.32,6.1)
  # A real arrow is drawn backward with the string; point stays clear of the riser.
  w.c('nocked_arrow_shaft',nx-11.5,ny-.28,23,.56,'wood',z=6.1,d=.56)
  poly(w,'nocked_arrowhead',[(nx-22.5,ny-1),(nx-26.8,ny),(nx-22.5,ny+1)],'rune' if w.epic else 'blade',.75,z=6.1)
  for side in (-1,1):poly(w,'nocked_fletching',[(nx-1,ny),(nx-4.8,ny+side*2),(nx-5.5,ny+side*.8)],'ivory',.35,z=6.1)
  if w.epic and p>.5:
   ring(w,'charged_arrow_seal',nx-17,ny,1.4+p,.4,'rune',8,z=6.1,depth=.4)
 else:path(w,'resting_bowstring',[tip_bottom,tip_top],.32,'ivory',.32,6.1)
 w.v2_role='greatbow_'+a

def scythe(w):
 a=w.arch;v=w.variant;grip(w,23,True);h=27
 path(w,'scythe_haft',[(8,20),(7.3,26),(8,h+1)],2,'engraved',2.2)
 if a in ('solar','moon'):
  crescent(w,'eclipse_reaper',-1,h+1,13,5.5,25,285,'crystal_blade' if w.m['gem'] else 'blade',1.8)
  path(w,'lunar_root',[(8,h),(-1,h+6),(-6,h+2)],1.4,'trim',2)
  path(w,'crescent_blade_socket',[(8,h),(7,h+5),(3,h+10)],1.4,'engraved',1.6)
 elif a=='dragon':
  poly(w,'wyrm_reaper',[(10,h+1),(3,h+9),(-7,h+10),(-16,h+5),(-20,h-5),(-16,h-1),(-12,h+1),(-11,h+5),(-7,h+3),(-4,h+7),(2,h+5),(5,h-1)],'blade',2)
  path(w,'dragon_scythe_spine',[(9,h+1),(3,h+7),(-6,h+8),(-13,h+4)],2,'obsidian',2.8)
  for i in range(4):poly(w,'reaper_fang',[(-2-i*3.8,h+6-i),(-5-i*3.8,h+8-i),(-4-i*3.8,h+4-i)],'ivory',1.3)
  w.diamond('wyrm_eye',6,h+2,2,'rune',z=6.4,d=.7)
 elif a=='winter':
  poly(w,'glacial_reaper',[(10,h),(5,h+9),(-3,h+10),(-8,h+6),(-12,h+8),(-15,h+2),(-19,h-5),(-11,h+1),(-7,h+1),(-4,h+5),(3,h+4),(6,h-1)],'crystal_blade',1.8)
  for i in range(3):poly(w,'ice_scythe_prism',[(4-i*5,h+3),(1-i*5,h+9),(-1-i*5,h+4)],'glass',1.3)
 elif a=='celestial':
  crescent(w,'seraph_reaper',-2,h+1,13.5,4.5,20,230,'blade',1.5)
  path(w,'seraph_scythe_root',[(8,h),(10,h+4),(5,h+6)],1.8,'engraved',1.6)
  for i in range(4):poly(w,'reaper_feather',[(5-i*3,h+4),(-2-i*3,h+10-i*.5),(-5-i*3,h+3),(-1-i*3,h+5)],'ivory',1.0)
 elif a=='storm':
  poly(w,'storm_reaper',[(10,h-1),(8,h+8),(-3,h+9),(-1,h+5),(-12,h+6),(-10,h+2),(-21,h-6),(-12,h-2),(-5,h+2),(3,h+2),(4,h-2)],'blade',1.8)
  path(w,'storm_trace',[(7,h+4),(-1,h+6),(-5,h+3),(-11,h+3)],.8,'rune',.4,6.6)
 elif a=='citadel':
  poly(w,'siege_reaper',[(11,h-1),(9,h+7),(-9,h+8),(-17,h+1),(-19,h-5),(-11,h+1),(3,h+2),(5,h-2)],'blade',2.4)
  w.c('reaper_countermass',13,h-1,7,6,'engraved',d=4)
 else:
  poly(w,'ritual_reaper',[(10,h),(5,h+7),(-7,h+8),(-15,h+3),(-20,h-6),(-14,h-1),(-8,h+3),(2,h+3),(6,h-1)],'crystal_blade' if w.m['gem'] else 'blade',1.7)
  if a in ('ritual','relic'):tassels(w,8,h-1,True)
  if a=='tide':crescent(w,'counter_tide',11,h,6,2.3,-95,90,'trim',1.5)
 ring(w,'scythe_socket',8,h,3,.85,'engraved',8,depth=2)
 w.c('butt_spike',8,-3,1.1,3,'blade',d=1.1,rot=45)
 w.v2_role='reaper_'+a

def polearm(w):
 a=w.arch;k=w.kind;grip(w,21,True);y=23
 w.c('polearm_throat',8,21,3.5,3,'engraved',d=2.6)
 if k=='halberd':
  poly(w,'halberd_axe',[(8,y),(3,y+7),(-5,y+9),(-9,y+4),(-8,y-4),(-3,y-1),(1,y+2),(7,y-2)],'blade',1.7)
  poly(w,'halberd_top_spike',[(6.5,y+1),(8,y+15),(10,y+2)],'blade',1.1)
  path(w,'halberd_beak',[(9,y+3),(15,y+5),(12,y-1)],1.6,'trim',1.5)
 elif k=='glaive':
  poly(w,'naginata',[(6,y),(5,y+6),(8,y+15),(14,y+18),(14,y+13),(11,y+3),(9,y)],'crystal_blade' if w.m['gem'] else 'blade',1.4)
  path(w,'naginata_spine',[(6,y),(7,y+9),(12,y+16)],.8,'engraved',1.8)
 elif k=='trident':
  path(w,'trident_traverse',[(2,y+3),(4,y),(12,y),(14,y+3)],2,'engraved',2)
  for side in (-1,0,1):
   x=8+side*6;L=14 if not side else 10
   poly(w,'trident_prong',[(x-1,y+2),(x+side*2,y+L),(x+1,y+3),(x,y-1)],'crystal_blade' if w.m['gem'] else 'blade',1.4)
  if a in ('tide','moon'):crescent(w,'trident_crescent',8,y+2,6.3,1.2,190,350,'trim',1.1)
 elif k=='lance':
  cone(w,'lance_taper',8,y,18,3.7)
  w.c('lance_vamplate',8,19,11,1.4,'engraved',d=7)
  ring(w,'vamplate_rim',8,19.8,5.2,.8,'trim',12,depth=2)
 else:
  poly(w,'pike_leaf',[(8,y),(5,y+7),(8,y+18),(11,y+7)],'crystal_blade' if w.m['gem'] else 'blade',1.4)
  if a in ('dragon','winter','storm'):
   for s in (-1,1):poly(w,'pike_wing',[(8+s,y+2),(8+s*5,y+8),(8+s*3,y+3)],'trim',1)
 if a in ('ritual','relic'):tassels(w,8,y,True)
 elif a=='dragon':crest(w,8,y,2.5)
 elif a in ('solar','celestial'):ring(w,'polearm_relic',8,y+2,4,.8,'trim',8)
 elif a=='citadel':w.c('rivet_plate',8,y+2,4,4,'engraved',d=3)
 w.v2_role=k+'_'+a

def axe(w):
 a=w.arch;small=w.kind=='throwing_axe';grip(w,10 if small else 20,True);y=10 if small else 23;s=.62 if small else 1
 # A visibly concave crescent instead of a rectangular cheek.
 double=not small and a in ('citadel','solar','storm','dragon')
 for side in (-1,1) if double else (-1,):
  pts=[(8+side*1,y-3*s),(8+side*6*s,y-6*s),(8+side*11*s,y-4*s),(8+side*13*s,y+4*s),(8+side*9*s,y+9*s),(8+side*6*s,y+5*s),(8+side*2*s,y+4*s)]
  poly(w,'crescent_axe',pts,'crystal_blade' if w.m['gem'] else 'blade',1.8)
  path(w,'axe_cheek_frame',[(8+side*2*s,y-1*s),(8+side*6*s,y+2*s),(8+side*9*s,y+3*s)],1.3,'engraved',.6,6.4)
  if a=='dragon':poly(w,'axe_fang',[(8+side*8*s,y-3*s),(8+side*10*s,y-9*s),(8+side*4*s,y-4*s)],'ivory',1.1)
 if not double:path(w,'axe_pick',[(9,y+3*s),(14,y+4*s),(12,y)],1.3,'trim',1.5)
 w.c('axe_socket',8,y-3*s,3.6,8*s,'engraved',d=3)
 if a in ('solar','celestial','moon'):ring(w,'axe_relic',8,y+1,3.5*s,.7,'rune' if w.epic else 'trim',8)
 if a=='ritual':tassels(w,8,y)
 w.v2_role=w.kind+'_'+a

def hammer(w):
 a=w.arch;thunder=w.kind=='thunder_hammer';grip(w,19,True);y=22
 w.c('hammer_neck',8,18,2.8,6,'engraved',d=2.6)
 if a in ('dragon','winter') and not thunder:
  poly(w,'hammer_dragon_maw',[(0,y),(1,y+7),(9,y+10),(14,y+6),(12,y+1),(8,y-1)],'obsidian' if a=='dragon' else 'crystal_blade',5)
  for i in range(3):poly(w,'hammer_tooth',[(1+i*3,y+1),(2+i*3,y-3),(3+i*3,y+1)],'ivory' if a=='dragon' else 'glass',1.4)
  poly(w,'hammer_dragon_cheek',[(1,y+2),(3,y+6),(9,y+7),(12,y+4),(8,y+2)],'blade' if a=='dragon' else 'glass',.65,z=5.15)
  w.diamond('hammer_dragon_eye',6,y+5,1.6,'rune',z=4.65,d=.4)
  path(w,'hammer_horn',[(10,y+6),(15,y+10),(13,y+4)],1.8,'trim',1.5)
 elif thunder or a in ('celestial','solar','storm'):
  # Open cage around a suspended core; entirely different mass distribution.
  for yy in (y,y+8):w.c('hammer_cage_cross',8,yy,17,1.7,'engraved',d=5)
  for xx in (0,16):w.c('hammer_cage_side',xx,y+1,2,7,'metal',d=5)
  w.diamond('suspended_hammer_core',8,y+4.5,6,'gem',d=3,moving=True)
  for xx in (0,16):w.c('hammer_striking_plate',xx,y-1,3,11,'blade',d=6)
  if thunder:
   path(w,'hammer_arc',[(2,y+4),(5,y+6),(8,y+3),(12,y+5),(14,y+3)],.65,'rune',.6,5)
 else:
  w.box('hammer_inset_core',[1,y,5],[14,y+8,11],'engraved')
  w.box('hammer_striking_head',[-1,y-1,4],[3,y+9,12],'blade')
  poly(w,'raven_pick',[(13,y+2),(21,y+5),(15,y+6),(13,y+8)],'blade',2.5)
  w.c('hammer_cheek',7,y+1,6,6,'obsidian',z=4.8,d=.6)
  w.diamond('hammer_sigil',7,y+4,3,'rune' if w.epic else 'gem',z=4.2,d=.5)
 if thunder:
  if a=='dragon':
   for side in (-1,1):poly(w,'thunder_dragon_horn',[(8+side*6,y+7),(8+side*13,y+14),(8+side*10,y+6),(8+side*13,y+1),(8+side*7,y+2)],'obsidian',2.4)
  elif a=='winter':
   for side in (-1,1):poly(w,'thunder_ice_crown',[(8+side*7,y+1),(8+side*11,y+7),(8+side*8,y+14),(8+side*5,y+7)],'crystal_blade',2.5)
  elif a=='moon':crescent(w,'eclipse_hammer',8,y+4,11,1.6,15,290,'trim',1.3)
  elif a=='celestial':
   for side in (-1,1):
    for i in range(3):poly(w,'thunder_seraph_wing',[(8+side*7,y+2+i*2),(8+side*(12-i),y+8+i*2),(8+side*8,y+7+i*2)],'ivory',1.5)
  elif a=='solar':
   for i in range(8):
    angle=i*math.tau/8;poly(w,'thunder_solar_ray',[(8+math.cos(angle)*8,y+4+math.sin(angle)*8),(8+math.cos(angle+.10)*13,y+4+math.sin(angle+.10)*13),(8+math.cos(angle+.18)*8,y+4+math.sin(angle+.18)*8)],'trim',1.3)
  elif a=='ritual':path(w,'thunder_torii_roof',[(-3,y+11),(3,y+10),(13,y+10),(19,y+11)],1.2,'engraved',2.6)
  elif a=='tide':
   for side in (-1,1):crescent(w,'hammer_tide_fin',8+side*8,y+4,5,1.4,-85,85,'crystal_blade' if w.m['gem'] else 'trim',1.8)
  elif a=='citadel':
   for xx in (-1,17):w.c('thunder_bastion_mass',xx,y-2,4.5,13,'obsidian',d=7)
 if a in ('ritual','relic'):tassels(w,8,y-1,True)
 w.v2_role=w.kind+'_'+a

def turn_mesh(part,x,angle):
 a=math.radians(angle)
 part['uv_size']=[part['to'][0]-part['from'][0],part['to'][1]-part['from'][1]]
 for face in part['surfaces']:
  if face['side']!='edge':face['uv_local']=[[v[0]-part['from'][0],part['to'][1]-v[1]] for v in face['vertices']]
  for v in face['vertices']:
   dx,dz=v[0]-x,v[2]-8;v[0]=x+math.cos(a)*dx+math.sin(a)*dz;v[2]=8-math.sin(a)*dx+math.cos(a)*dz
 for axis in range(3):
  part['from'][axis]=min(v[axis] for f in part['surfaces'] for v in f['vertices'])
  part['to'][axis]=max(v[axis] for f in part['surfaces'] for v in f['vertices'])

def mace_head(w,x,y,r=4.4):
 r*=1.16 if w.arch=='citadel' else .92 if w.arch in ('moon','celestial') else 1
 w.c('mace_core',x,y-r*.7,r*.85,r*1.4,'obsidian',d=r*.85)
 count={'forge':6,'relic':5,'citadel':8,'dragon':3,'moon':4,'winter':6,'tide':3,'storm':4,'celestial':5,'solar':8,'ritual':4}[w.arch]
 for i in range(count):
  poly(w,'forged_mace_flange',[(x+.4,y-r*.9),(x+r*.65,y-r*1.12),(x+r,y-r*.48),(x+r*.92,y+r*.48),(x+r*.6,y+r),(x+.4,y+r*.6)],'crystal_blade' if w.m['gem'] else 'blade',.8,holes=False)
  turn_mesh(w.meshes[-1],x,i*360/count)
 if w.arch in ('solar','celestial','moon'):ring(w,'mace_open_halo',x,y,r+1.6,.65,'trim',12,depth=.7)
 cone(w,'mace_apical_point',x,y+r*.65,3.8,1.5,'gem' if w.epic else 'blade')

def mace(w):
 grip(w,17,True)
 if w.kind=='flail':
  w.c('chain_shank',8,16,1.3,5,'engraved',d=1.3)
  # Hollow interlocked rings alternate planes along a falling curve.
  for i in range(7):
   x=8+i*.9;y=21-i*.5-.1*i*i
   ring(w,'flail_chain_'+str(i),x,y,1.0,.42,'trim',10,depth=.45)
   if i%2:turn_mesh(w.meshes[-1],x,90)
  mace_head(w,15,11,4.8)
 else:mace_head(w,8,23,5)
 if w.arch=='moon':crescent(w,'mace_moon_blade',8,23,6.5,1.2,20,310,'trim',1.0)
 if w.arch in ('ritual','relic'):tassels(w,8,17)
 w.v2_role=w.kind+'_'+w.arch

def other(w):
 k=w.kind;a=w.arch
 if k=='chakram':
  w.hilt=5;ring(w,'chakram_inner',8,8,6,1.3,'engraved',16,depth=1.4)
  count={'dragon':3,'moon':2,'winter':6,'storm':4,'ritual':5,'tide':3,'solar':6,'celestial':8,'citadel':5}.get(a,4)
  for i in range(count):
   ang=i*math.tau/count
   pts=[(0,5),(4,8),(3,13),(0,10),(-1,7)]
   rotated=[(8+x*math.cos(ang)-y*math.sin(ang),8+x*math.sin(ang)+y*math.cos(ang)) for x,y in pts]
   poly(w,'chakram_swept_blade',rotated,'crystal_blade' if w.m['gem'] else 'blade',1.1)
  w.c('chakram_inner_grip',8,.8,2,5,'binding',d=1.7)
 elif k=='claws':
  grip(w,4);w.box('talon_gauntlet',[4,4,5.2],[12,10,10.8],'engraved')
  for i in (-1,0,1):
   x=8+i*3.1;L=13 if i==0 else 10.8
   poly(w,'hooked_talon',[(x-1,8),(x-1.5,13),(x+1,8+L),(x+2.1,12),(x+1,8)],'crystal_blade' if w.m['gem'] else 'blade',1.2,z=6.5+i*.6)
  w.diamond('gauntlet_eye',8,7,2.3,'gem',z=4.7,d=.8)
 elif k=='anchor':
  grip(w,19,True);y=24
  ring(w,'anchor_eye',8,y+7,3.2,1.2,'engraved',12,depth=2)
  w.c('anchor_central_shank',8,y-10,3.8,16,'metal',d=3.3)
  w.c('anchor_stock',8,y+1,16,2.5,'engraved',d=3)
  for side in (-1,1):
   poly(w,'anchor_fluke',[(8,y-10),(8+side*7,y-8),(8+side*12,y-1),(8+side*8,y-2),(8+side*9,y+2),(8+side*4,y-4)],'crystal_blade' if w.m['gem'] else 'blade',2.4)
  for i in range(4):ring(w,'anchor_chain',11+i*.8,y+6-i*1.6,1,.4,'trim',8,depth=.5)
 elif k=='scepter':
  grip(w,21,True);y=26
  w.c('staff_neck',8,20,2.3,8,'engraved',d=2.1)
  if a in ('moon','solar','celestial'):
   crescent(w,'staff_crescent',8,y+5,7,1.7,20,340,'engraved',1.7)
   w.diamond('staff_suspended_core',8,y+5,5,'glass',d=2.5,moving=True)
   w.diamond('staff_living_light',8,y+5,2,'rune',z=6.3,d=.7,moving=True)
  else:
   for side in (-1,1):path(w,'staff_antler',[(8,y),(8+side*4,y+4),(8+side*5,y+10),(8+side*2,y+8)],1.7,'obsidian' if a=='dragon' else 'engraved',1.7)
   w.diamond('staff_core',8,y+6,5,'gem',d=3)
   if a=='ritual':tassels(w,8,y,True)
 elif k=='arrow':
  w.hilt=2;w.c('arrow_shaft',8,0,.8,18,'wood',d=.8)
  for side in (-1,1):poly(w,'feather_vane',[(8,1),(8+side*2.5,2),(8+side*2.5,6),(8,4)],'ivory',.35)
  heads={
   'dragon':[(8,24),(4.4,16),(7,17.2),(6.5,14.8),(8,16.3),(9.5,14.8),(9,17.2),(11.6,16)],
   'winter':[(5.5,22.5),(6,17),(8,23.8),(10,17),(10.5,22.5),(11.1,16),(8,17),(4.9,16)],
   'moon':[(8,24),(5,20),(5.8,16.5),(8,18.5),(10.2,16.5),(11,20)],
   'tide':[(8,24),(4,17),(6.8,18),(8,15),(9.2,18),(12,17)],
   'solar':[(8,24),(4.8,19.5),(8,16),(11.2,19.5)],
   'celestial':[(8,24),(7,20),(4.2,18),(7.2,18),(8,16),(8.8,18),(11.8,18),(9,20)],
   'storm':[(8,24),(5,19),(7,19),(5.7,16),(10.6,20),(8.7,20)],
   'citadel':[(8,24),(5,21),(5,17),(11,17),(11,21)],
   'ritual':[(8,24),(5.4,21),(5.7,18),(8,16),(10.3,18),(10.6,21)],
  }
  poly(w,'barbed_arrowhead',heads.get(a,[(8,23),(5.2,17),(7.4,18),(8,17),(8.6,18),(10.8,17)]),'crystal_blade' if w.m['gem'] else 'blade',1)
 w.v2_role=k+'_'+a

def crossbow(w):
 a=w.arch;p=max(0,(w.draw-1)/2);w.hilt=6
 w.c('crossbow_stock',8,0,3.3,18,'binding',d=3)
 w.c('bolt_rail',8,3,1.3,18,'engraved',z=5.9,d=.9)
 w.c('trigger_guard',8,2,5.5,1,'trim',z=9.8,d=2.5)
 for side in (-1,1):
  span={'citadel':14,'dragon':13.5,'moon':12.8,'winter':12.4,'celestial':14,'ritual':11.8}.get(a,12)
  sweep={'relic':3.5,'citadel':-1,'dragon':4,'moon':4.5,'winter':3,'tide':5,'storm':-2,'celestial':4,'solar':3,'ritual':2}.get(a,1)
  pts=[(8,13),(8+side*span*.5,13+sweep-p),(8+side*span,11-2*p)]
  if a not in ('citadel','storm'):pts=smooth(pts,5)
  path(w,'crossbow_prod',pts,2.4,'crystal_blade' if w.m['gem'] else 'blade',2.1)
  path(w,'crossbow_string',[pts[-1],(8,11-6*p)],.4,'rune' if w.epic else 'ivory',.4,7)
  if a in ('dragon','winter','storm'):poly(w,'crossbow_horn',[(8+side*5,13),(8+side*9,21),(8+side*10,14)],'ivory' if a=='dragon' else 'trim',1.1)
  if a in ('solar','celestial'):ring(w,'crossbow_cam',8+side*9,13,2.5,.7,'trim',8)
 if a in ('citadel','forge'):w.c('crossbow_bolt_housing',8,8,7,6,'engraved',z=9.3,d=2.3)
 else:crest(w,8,12,3)
 if '_arrow' in w.kind or '_firework' in w.kind:
  w.c('loaded_bolt',8,7,1,16,'wood',z=5,d=.7)
  w.diamond('loaded_bolt_point',8,23,2.4,'rune' if w.epic else 'blade',z=5,d=.8)
 w.v2_role='arbalest_'+a

def build(w):
 if w.kind=='shield':return False
 w.arch,w.variant=BY_ID[w.m['id']];w.m['weapon_language']=w.arch
 if w.kind=='katana':katana(w)
 elif w.kind in ('longsword','rapier','greatsword','dagger','stiletto','throwing_knife','double_blade'):sword(w)
 elif w.kind=='bow':bow(w)
 elif w.kind=='scythe':scythe(w)
 elif w.kind in ('pike','halberd','glaive','lance','trident'):polearm(w)
 elif w.kind in ('war_axe','throwing_axe'):axe(w)
 elif w.kind in ('warhammer','thunder_hammer'):hammer(w)
 elif w.kind in ('flanged_mace','flail'):mace(w)
 elif w.kind.startswith('crossbow'):crossbow(w)
 elif w.kind in ('chakram','claws','anchor','scepter','arrow'):other(w)
 else:raise ValueError(w.kind)
 if w.kind=='bow':
  for b in w.boxes+w.meshes:
   for key in ('from','to'):b[key][1]*=.89
   if 'rotation' in b:b['rotation']['origin'][1]*=.89
   for face in b.get('surfaces',[]):
    for vertex in face['vertices']:vertex[1]*=.89
  w.hilt*=.89
 # Material-specific functional fittings, so two related weapons are not just recolors.
 if w.kind not in ('arrow','bow'):
  if w.variant%3==1:ring(w,'material_socket',8,w.hilt,2.2,.7,'engraved',6,depth=1.3)
  if w.variant%3==2:
   for side in (-1,1):w.c('material_collar_wing',8+side*2,w.hilt,1.3,3,'trim',d=1.2,rot=side*25)
 return True
