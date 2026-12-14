"""An arched, square-edged pair of mining points with ore-specific furniture."""
def build(w,p):
 from weapon_mesh import Polygon
 from shapely.ops import unary_union
 p.handle();H=p.H;span=p.S;arms=[]
 for s in (-1,1):
  reach=span/2*(1 if s>0 else .94+(p.i%3)*.035)
  bend=2.5+(p.i%4)*.4+(1 if p.theme in ('moon','dragon','ice') else 0)
  xy=[(8,H+.5),(8+s*reach*.36,H+.5),(8+s*reach*.70,H-bend*.35),(8+s*reach,H-bend-2),
      (8+s*reach*.84,H-bend-1.5),(8+s*reach*.61,H-bend*.35-1.3),(8+s*reach*.30,H-1.3),(8,H-1.3)]
  arms.append(Polygon(xy))
 region=unary_union(arms);p.head(region,'tips',cut=p.i%3==0);p.decorate()
