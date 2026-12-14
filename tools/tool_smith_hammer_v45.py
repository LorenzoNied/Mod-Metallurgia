"""Compact forging hammers: flat strike faces, peens, collars and maker marks."""
def build(w,p):
 from weapon_mesh import Polygon
 H=14+(p.H-19)*.55;W=7.5+(p.S-14)*.35;D=3+(p.D-1.6)*1.5;HH=3.8+(p.i%3)*.5
 p.head_y=H;p.handle(H);p.D=D
 if p.theme in ('ice','star','crown','void'):
  xy=[(8-W*.5+.8,H-HH*.45),(8+W*.5-.8,H-HH*.45),(8+W*.5,H-.5),(8+W*.5,H+HH*.35),
      (8+W*.5-.8,H+HH*.55),(8-W*.5+.8,H+HH*.55),(8-W*.5,H+HH*.35),(8-W*.5,H-.5)]
  core=p.poly('hammer_head',xy,'blade',D,grid=.5)
 else:core=p.box('hammer_head',8,H-HH*.45,W,HH,'blade',D)
 core['tool_spec']=dict(family='smith_hammer',theme=p.theme,index=p.i)
 # Wide square strike face, no spherical mace body.
 p.box('strike_face',8-W*.5-.25,H-HH*.5,.65,HH+.35,'glass' if p.m['gem'] else 'edge',D+.4)
 if p.theme in ('wing','leaf','tide','bolt'):
  p.poly('cross_peen',[(8+W*.45,H-1),(8+W*.5+3,H+.35),(8+W*.45,H+1.6)],'metal',max(1,D*.5),grid=.5)
 elif p.theme in ('dragon','flame','duality'):
  p.poly('diagonal_peen',[(8+W*.45,H-1.3),(8+W*.5+3.3,H-.6),(8+W*.5+2,H+1.8),(8+W*.45,H+1.6)],'metal',max(1.2,D*.6),grid=.5)
 else:p.box('rear_face',8+W*.5+.4,H-HH*.30,1.2,HH*.75,'metal',D*.72)
 for z in (8-D/2-.18,8+D/2+.18):
  p.box('maker_plate',8,H-.7,2.6,2.4,'engraved',.25,z)
  p.line('maker_mark',[(7.6,H-.4),(7.6,H+1.1),(8.4,H+1.1),(8.4,H+.3)],.4,'rune' if p.m['legendary'] else 'trim',.18,z+(-.2 if z<8 else .2))
  for s in (-1,1):p.box('head_band',8+s*W*.30,H-HH*.43,.45,HH*.96,'trim',.25,z)
 p.decorate(y=H)
