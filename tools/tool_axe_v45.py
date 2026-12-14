"""Single-bit working axes: beards, fan bits, squared wedges and prism cuts."""
def build(w,p):
 from weapon_mesh import Polygon
 H=p.H-1;p.head_y=H;p.handle(H);reach=5.8+(p.S-14)*.45;rise=8+(p.i%4)*.65
 if p.theme in ('forge','bastion','rails','terrace'):
  xy=[(.12,.06),(-.30,.06),(-.52,.40),(-.98,.38),(-1,-.48),(-.7,-.62),(-.50,-.22),(-.15,-.22),(.12,-.08)]
 elif p.theme in ('dragon','flame','void'):
  xy=[(.12,.08),(-.25,.12),(-.55,.48),(-1,.39),(-.93,-.32),(-.65,-.70),(-.52,-.35),(-.35,-.22),(-.15,-.25),(.12,-.10)]
 elif p.theme in ('ice','star','ritual','crown'):
  xy=[(.12,.07),(-.25,.08),(-.55,.38),(-.84,.47),(-1,.14),(-.90,-.38),(-.62,-.58),(-.48,-.23),(-.15,-.21),(.12,-.06)]
 else:xy=[(.12,.07),(-.25,.1),(-.60,.44),(-.91,.38),(-1,.02),(-.91,-.40),(-.58,-.65),(-.48,-.25),(-.15,-.21),(.12,-.08)]
 region=Polygon([(8+x*reach,H+y*rise) for x,y in xy]);p.head(region,'left',cut=p.i%4==0)
 p.box('axe_poll',9.8,H-.85,3,.95+(p.i%3)*.25,'metal',p.D+.35)
 if p.theme in ('ice','dragon','bolt'):p.poly('poll_spur',[(10.4,H-.5),(12.6,H+1.1),(10.5,H+.7)],'glass' if p.m['gem'] else 'trim',.75)
 p.decorate(y=H-.4)
 for z in (8-p.D/2-.16,8+p.D/2+.16):
  p.line('axe_keyline',[(7.3,H),(8-reach*.48,H+rise*.22),(8-reach*.78,H+rise*.14)],.5,'trim',.24,z)
  p.line('axe_lower_rib',[(7.3,H-.5),(8-reach*.5,H-rise*.25)],.5,'engraved',.20,z)
  if p.i%3==0:p.box('axe_bit_rivet',8-reach*.60,H-.7,.65,.65,'trim',.25,z)
