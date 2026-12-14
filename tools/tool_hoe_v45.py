"""Agricultural head with a shallow continuous bend and a thin squared cutting lip."""
def build(w,p):
 from weapon_mesh import Polygon
 import math
 H=p.H;p.handle();reach=6.2+(p.S-14)*.43;drop=2.3+(p.i%4)*.22
 # Sample a gently bending ribbon instead of an abrupt right-angle elbow.
 # Voxelization below keeps the curve in small Minecraft-style square steps.
 def centre(t):return (8.7-(reach+.9)*t,H-.35-.3*t-(drop-1.2)*t*t)
 top=[];bottom=[]
 for j in range(17):
  t=j/16;x,y=centre(t);stock=1.45+.28*math.sin(math.pi*t)+.15*t
  top.append((x,y+stock/2));bottom.append((x,y-stock/2))
 region=Polygon(top+bottom[::-1])
 p.head(region,'left',cut=p.i%3==1)
 p.box('hoe_poll',9.1,H-1,2.5,.9,'metal',p.D)
 p.decorate(y=H-.5)
 for z in (8-p.D/2-.16,8+p.D/2+.16):
  p.line('hoe_spine',[(centre(t)[0],centre(t)[1]+.28) for t in (.08,.28,.5,.72,.9)],.4,'trim',.2,z)
  if p.theme in ('leaf','wing','tide'):
   p.poly('hoe_leaf',[(8-reach*.55,H),(8-reach*.7,H+2),(8-reach*.35,H+.8)],'trim',.35,z)
  elif p.theme in ('ice','dragon','flame'):
   p.poly('hoe_crest',[(8-reach*.5,H),(8-reach*.65,H+2.6),(8-reach*.2,H+.6)],'glass' if p.m['gem'] else 'metal',.55,z)
