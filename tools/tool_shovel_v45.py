"""Slender spades with a thin plate, raised shoulder and material-specific relief."""
def build(w,p):
 from weapon_mesh import Polygon
 H=p.H-2;p.head_y=H;W=4.0+(p.S-14)*.25;L=7.5+(p.i%5)*.55+(1.5 if p.m['legendary'] else 0)
 # Narrower face and shallower stock; the grip and shaft remain unchanged.
 p.D=max(.65,min(1.15,p.D*.42))
 p.handle(H);theme=p.theme
 if theme in ('bastion','forge','rails','terrace'):
  outline=[(-.30,0),(-.52,.2),(-.52,.75),(-.36,.95),(0,1),(.36,.95),(.52,.75),(.52,.2),(.3,0)]
 elif theme in ('dragon','flame'):
  outline=[(-.24,0),(-.52,.22),(-.4,.55),(-.48,.73),(0,1),(.48,.73),(.4,.55),(.52,.22),(.24,0)]
 elif theme in ('ice','star','crown','ritual'):
  outline=[(-.24,0),(-.5,.16),(-.5,.55),(-.26,.86),(0,1),(.26,.86),(.5,.55),(.5,.16),(.24,0)]
 else:outline=[(-.2,0),(-.44,.18),(-.50,.45),(-.32,.78),(0,1),(.32,.78),(.5,.45),(.44,.18),(.2,0)]
 shift=(-.25,0,.25)[p.i%3]
 region=Polygon([(8+x*W+shift*t,H+t*L) for x,t in outline]);p.head(region,'upper',cut=p.i%4==0)
 for z in (8-p.D/2-.16,8+p.D/2+.16):
  p.line('spade_ridge',[(8,H+.5),(8,H+L*.7)],.38,'trim',.16,z)
  for s in (-1,1):p.line('spade_keyline',[(8+s*W*.24,H+1.8),(8+s*W*.34,H+L*.5),(8+s*W*.16,H+L*.72)],.32,'engraved',.14,z)
 p.decorate(y=H-.5,span=W)
