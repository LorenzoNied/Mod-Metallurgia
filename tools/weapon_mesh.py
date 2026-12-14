"""Original low-poly bevels, pierced inscriptions and continuous pixel UVs.

Authoring dependency: pip install shapely==2.1.2 (or --target work/v3deps).
No dependency is needed by the built mod.
"""
import math, sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]/'work/v3deps'))
from shapely import constrained_delaunay_triangles, set_precision
from shapely.geometry import Polygon, LineString, Point
from shapely.geometry.polygon import orient
from shapely.ops import unary_union, triangulate
from shapely.errors import GEOSException

def polygons(g):
 if g.is_empty:return []
 if g.geom_type=='Polygon':return [g]
 return [p for p in getattr(g,'geoms',[]) if p.geom_type=='Polygon']

def mesh_triangles(region):
 try:return list(constrained_delaunay_triangles(region).geoms)
 except GEOSException:
  # Precision snapping can leave coincident corners on unusual anchor/crystal
  # pieces. Repair that local polygon, then triangulate only covered faces.
  clean=region.buffer(0)
  try:return list(constrained_delaunay_triangles(clean).geoms)
  except GEOSException:return [t for t in triangulate(clean) if clean.covers(t)]

def inscription(w, poly, name):
 """Cut original abstract glyphs completely through the solid, with intact ligaments."""
 if w.kind in ('rapier','stiletto','throwing_knife','arrow') or poly.area<35:return poly,0
 if not any(s in name for s in ('blade','hamon','reaper','axe','fluke','naginata','pike')):return poly,0
 safe=poly.buffer(-.85 if not w.m['crystal'] else -.65,join_style=2)
 if safe.is_empty:return poly,0
 minx,miny,maxx,maxy=poly.bounds;vertical=maxy-miny>maxx-minx
 holes=[];n=4 if w.epic else 2
 for i in range(n):
  f=.26+i*.15
  # Each material gets its own glyph cadence and alternation, not pseudo-Japanese text.
  line=LineString([(minx-1,miny+(maxy-miny)*f),(maxx+1,miny+(maxy-miny)*f)]) if vertical else LineString([(minx+(maxx-minx)*f,miny-1),(minx+(maxx-minx)*f,maxy+1)])
  seg=safe.intersection(line)
  if seg.is_empty:continue
  if seg.geom_type=='MultiLineString':seg=max(seg.geoms,key=lambda a:a.length)
  if seg.geom_type!='LineString' or seg.length<1.1:continue
  p=seg.interpolate(.5,normalized=True);x,y=p.x,p.y
  # Cutouts need to survive the one-unit pixel grid as deliberate glyphs,
  # rather than shrinking into sub-pixel hairlines.
  r=min(.72,seg.length*.24);h=1.05 if vertical else .75
  mode=(w.s+i)%4
  if mode==0:shape=Polygon([(x,y-h),(x+r,y),(x,y+h),(x-r,y)])
  elif mode==1:shape=LineString([(x-r,y-h*.6),(x+r*.6,y),(x-r,y+h*.6)]).buffer(.23,join_style=2,cap_style=2)
  elif mode==2:shape=unary_union([LineString([(x,y-h),(x,y+h)]).buffer(.20,cap_style=2),LineString([(x-r,y),(x+r,y)]).buffer(.20,cap_style=2)])
  else:shape=Polygon([(x-r,y-h*.7),(x+r,y-h*.7),(x,y+h)])
  # A cut may not reach the outer blade boundary, including narrow curved tips.
  if safe.contains(shape):holes.append(shape)
 if holes:return poly.difference(unary_union(holes)),len(holes)
 return poly,0

def solid(w,name,points,role='blade',depth=1.3,z=8,step=1,holes=True):
 p=points if hasattr(points,'geom_type') else Polygon(points)
 if not p.is_valid:p=p.buffer(0)
 if p.is_empty:return
 is_blade=role in ('blade','crystal_blade')
 # Lock blade silhouettes to the Minecraft pixel grid. This keeps the edge
 # stepped and square instead of reading as a smoothly rounded bevel.
 pixel_detail=is_blade or any(mark in name for mark in ('fuller','hamon','spine','cutting_edge','blade_rune','blade_glyph'))
 if pixel_detail:
  p=set_precision(p,.5 if is_blade else .25,mode='valid_output')
  if p.is_empty:return
 p,cutouts=inscription(w,p,name) if is_blade and holes else (p,0)
 for index,piece in enumerate(polygons(p)):
  piece=orient(piece,sign=1)
  # A compact, flat-sided Minecraft bevel: blade stock stays visibly thick,
  # while the outer cutting edge is a crisp pixel-wide step.
  bw=min(.8 if not w.m['gem'] else .9,math.sqrt(piece.area)*.14) if is_blade else min(.28,math.sqrt(piece.area)*.08)
  inset=piece.buffer(-bw,join_style=2)
  surfaces=[]
  def level(x,y):
   distance=piece.boundary.distance(Point(x,y))
   if 'katana_hamon' in name:
    # Mune retains its full thickness. Ha on the right side gets a broad bevel.
    cross=piece.intersection(LineString([(-100,y),(100,y)]))
    if cross.geom_type=='LineString' and cross.length>.1:
     left,right=cross.bounds[0],cross.bounds[2]
     if x<left+bw*.6 and distance<.01:return depth*.5
   return .04+(depth*.5-.04)*min(1,distance/max(.05,bw))
  # Include inset boundary in triangulation so bevels are geometric, not painted.
  regions=polygons(inset)+polygons(piece.difference(inset)) if not inset.is_empty else [piece]
  for region in regions:
   for tri in mesh_triangles(region):
    pts=list(orient(tri,sign=1).exterior.coords)[:3]
    for side in (-1,1):
     vertices=[[x,y,z+side*level(x,y)] for x,y in pts]
     if side<0:vertices.reverse()
     surfaces.append(dict(vertices=vertices,side='north' if side<0 else 'south'))
  # Both exterior cutting edge and the walls of every actual rune opening.
  for loop in [piece.exterior,*piece.interiors]:
   coords=list(loop.coords)
   for a,b in zip(coords,coords[1:]):
    da,db=level(*a),level(*b)
    surfaces.append(dict(vertices=[[a[0],a[1],z-da],[b[0],b[1],z-db],[b[0],b[1],z+db],[a[0],a[1],z+da]],side='edge'))
  minx,miny,maxx,maxy=piece.bounds
  w.meshes.append(dict(name=name+('_'+str(index) if index else ''),role=role,moving=False,cutouts=cutouts,
   **{'from':[minx,miny,z-depth/2],'to':[maxx,maxy,z+depth/2]},surfaces=surfaces))

def ribbon(w,name,points,width=1,role='trim',depth=1,z=8):
 """Continuous joined ribbons avoid the gaps between independently rotated boxes."""
 if isinstance(width,list):
  for i,(a,b) in enumerate(zip(points,points[1:])):ribbon(w,name+str(i),[a,b],width[i],role,depth,z)
  return
 shape=LineString(points).buffer(width/2,cap_style=2,join_style=2)
 for p in polygons(shape):solid(w,name,p,role,depth,z,holes=False)

def cone(w,name,x,y,length,radius,role='blade',sides=8):
 # Tapered octagonal lance instead of a stack of square boxes.
 faces=[]
 for i in range(sides):
  a=i*math.tau/sides;b=(i+1)*math.tau/sides
  faces.append(dict(vertices=[[x+radius*math.cos(a),y,8+radius*math.sin(a)],
   [x+radius*math.cos(b),y,8+radius*math.sin(b)],[x,y+length,8]],side='north',uv_local=[[0,length],[radius*math.tau/sides,length],[radius*math.pi/sides,0]]))
 w.meshes.append(dict(name=name,role=role,moving=False,cutouts=0,uv_size=[radius*math.tau/sides,length],**{'from':[x-radius,y,8-radius],'to':[x+radius,y+length,8+radius]},surfaces=faces))
