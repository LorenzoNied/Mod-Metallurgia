"""Gently curved voxel scythes with a thin cutting lip and distinct fittings."""
import math

# Physical shaft/reach/drop, blade breadth, heel depth, spine profile,
# aperture, rear architecture/reach/rise, wood, wrap, pommel, theme.
DESIGNS={
 'tin':(42.0, 21.0, 3.5, 2.75, 1.0, 'forge', 'slot', 'hammer', 4.0, 4.0, 'ash', 'bands', 'square', 'Foice do artesão'),
 'lead':(46.0, 24.0, 4.0, 3.5, 1.75, 'bastion', 'bridges', 'bastion', 5.5, 4.0, 'dark', 'double', 'block', 'Ceifadora de contrapesos'),
 'zinc':(44.0, 22.0, 3.5, 2.75, 1.0, 'channel', 'glyph', 'fork', 4.0, 4.0, 'ash', 'rail', 'fork', 'Espinha galvanizada'),
 'silver':(48.0, 29.0, 4.5, 2.75, 1.0, 'moon', 'moon', 'crescent', 7.0, 5.5, 'ebony', 'diamond', 'crescent', 'Crescente de prata'),
 'nickel':(45.0, 23.0, 4.0, 3.0, 1.0, 'parallel', 'twin', 'cage', 5.0, 4.0, 'dark', 'ladder', 'cage', 'Ceifadora acetinada'),
 'cobalt':(48.0, 24.5, 4.5, 3.0, 1.25, 'wing', 'glyph', 'wing', 7.0, 5.0, 'redwood', 'diagonal', 'wing', 'Asas do falcão'),
 'titanium':(49.5, 24.5, 4.5, 2.75, 1.0, 'lancet', 'slot', 'fork', 4.5, 4.5, 'ash', 'stitch', 'fork', 'Ceifadora de vanguarda'),
 'platinum':(47.5, 25.5, 4.5, 3.0, 1.25, 'royal', 'eye', 'crown', 7.0, 5.5, 'ivory', 'diamond', 'crown', 'Coroa palaciana'),
 'brasanium':(54.0, 34, 5.0, 4.0, 2.0, 'fang', 'bridges', 'jaw', 11.0, 7.0, 'charred', 'embers', 'fang', 'Mandíbula da fornalha'),
 'umbralium':(52.0, 26.5, 5.0, 3.0, 1.5, 'moon', 'offset', 'crescent', 9.0, 6.5, 'ebony', 'broken', 'crescent', 'Lua oculta'),
 'tungsten':(51.0, 26.5, 4.5, 4.25, 2.0, 'bastion', 'slot', 'bastion', 7.5, 4.5, 'dark', 'rail', 'block', 'Ceifadora de cerco'),
 'astralium':(59.5, 42, 5.5, 4.0, 2.25, 'comet', 'star', 'orbit', 13.5, 9.0, 'astral', 'stars', 'star', 'Órbita das constelações'),
 'chromium':(47.0, 23.5, 4.0, 2.75, 1.0, 'lancet', 'twin', 'fork', 5.5, 4.5, 'ash', 'rail', 'square', 'Crescente espelhado'),
 'bismuth':(50.0, 26.5, 4.5, 3.5, 1.75, 'terrace', 'slot', 'stairs', 8.5, 6.0, 'violet', 'terrace', 'steps', 'Terraços iridescentes'),
 'orichalcum':(52.0, 27.5, 5.0, 3.5, 1.75, 'wave', 'glyph', 'anchor', 9.0, 6.0, 'redwood', 'wave', 'anchor', 'Relíquia das marés'),
 'mithril':(56.0, 38, 5.5, 2.75, 1.25, 'feather', 'eye', 'wing', 11.0, 7.5, 'ivory', 'frost', 'star', 'Plumas do inverno'),
 'adamantite':(56.5, 36.5, 5.0, 4.25, 2.25, 'thorn', 'twin', 'jaw', 11.0, 6.5, 'charred', 'chevron', 'shield', 'Espinhos da sentinela'),
 'luminium':(52.0, 26.5, 5.0, 3.0, 1.5, 'leaf', 'glyph', 'roots', 10.0, 6.5, 'forest', 'vine', 'seed', 'Ramos luminosos'),
 'ignite':(58.0, 31.0, 6.0, 4.5, 2.5, 'flame', 'bridges', 'jaw', 12.5, 8.0, 'charred', 'embers', 'fang', 'Fornalha do ceifador'),
 'glacite':(57.5, 30.0, 6.0, 4.0, 2.0, 'ice', 'bridges', 'prism', 11.0, 9.0, 'frost', 'frost', 'fork', 'Coroa da geada'),
 'umbrite':(57.0, 30.0, 6.0, 3.5, 2.0, 'hook', 'offset', 'eclipse', 12.0, 9.0, 'ebony', 'broken', 'crescent', 'Ceifadora do exílio'),
 'solarite':(56.0, 29.0, 5.0, 4.0, 2.0, 'radiant', 'eye', 'sun', 11.5, 7.5, 'redwood', 'sun', 'sun', 'Sol da aurora'),
 'fulgurite':(57.0, 30.0, 5.5, 3.0, 1.75, 'bolt', 'offset', 'bolt', 11.0, 8.0, 'violet', 'lightning', 'bolt', 'Relâmpago violeta'),
 'abyssite':(57.5, 30.5, 6.0, 4.0, 2.0, 'fin', 'twin', 'anchor', 11.5, 7.5, 'abyss', 'wave', 'anchor', 'Barbatanas do abismo'),
 'resolvite':(54.5, 28.0, 5.0, 4.0, 2.0, 'channel', 'bridges', 'bastion', 10.0, 5.5, 'ivory', 'ladder', 'shield', 'Bastião da vontade'),
 'couragite':(54.0, 28.5, 5.0, 4.0, 1.75, 'royal', 'glyph', 'wing', 10.5, 6.5, 'redwood', 'chevron', 'sun', 'Garras do leão'),
 'furorite':(59.5, 32.5, 6.0, 4.5, 2.75, 'barb', 'slot', 'jaw', 13.5, 9.0, 'charred', 'embers', 'fang', 'Mandíbula carmesim'),
 'esperite':(55.0, 28.5, 5.5, 3.5, 1.75, 'willow', 'glyph', 'roots', 11.0, 7.5, 'forest', 'vine', 'seed', 'Raízes da esperança'),
 'gold':(43.0, 22.0, 4.0, 2.75, 1.0, 'royal', 'eye', 'sun', 5.5, 4.0, 'redwood', 'sun', 'sun', 'Foice votiva'),
 'copper':(42.5, 21.5, 3.5, 2.75, 1.0, 'leaf', 'slot', 'roots', 4.5, 4.0, 'redwood', 'bands', 'seed', 'Folha de cobre'),
 'iron':(44.5, 27, 4.0, 2.75, 1.0, 'forge', 'slot', 'hammer', 4.0, 4.0, 'ash', 'stitch', 'shield', 'Ceifadora do ferreiro'),
 'bronze':(46.5, 24.0, 4.5, 3.0, 1.25, 'ancient', 'glyph', 'anchor', 6.5, 4.5, 'dark', 'wave', 'anchor', 'Foice do templo'),
 'brass':(46.0, 23.5, 4.0, 3.0, 1.25, 'channel', 'glyph', 'cage', 6.0, 5.0, 'dark', 'ladder', 'cage', 'Lanterna de latão'),
 'electrum':(50.0, 26.0, 4.5, 3.25, 1.5, 'duality', 'twin', 'eclipse', 9.0, 6.0, 'redwood', 'duality', 'star', 'Dois crescentes'),
 'steel':(49.0, 24.5, 4.5, 3.0, 1.25, 'knight', 'slot', 'hammer', 6.0, 4.0, 'ash', 'chevron', 'shield', 'Foice de cavalaria'),
 'nickel_steel':(52.0, 27.5, 4.5, 4.0, 1.75, 'parallel', 'bridges', 'bastion', 8.0, 5.0, 'dark', 'rail', 'block', 'Espinha reforçada'),
 'tungsten_carbide':(59.0, 42, 5.5, 4.5, 2.75, 'monolith', 'bridges', 'stairs', 12.0, 7.0, 'charred', 'terrace', 'steps', 'Monólito da ruptura'),
 'aurorite':(61.0, 41.5, 6.0, 4.0, 2.25, 'comet', 'twin', 'orbit', 14.0, 9.5, 'astral', 'stars', 'cage', 'Aurora boreal'),
 'stainless_steel':(48.0, 24.5, 4.5, 2.75, 1.25, 'lancet', 'glyph', 'wing', 6.5, 4.5, 'ash', 'diagonal', 'wing', 'Ceifadora polida'),
 'damascus_steel':(51.0, 26.5, 5.0, 3.25, 1.5, 'wave', 'glyph', 'crescent', 8.0, 5.5, 'dark', 'folded', 'crescent', 'Ondas de aço dobrado'),
 'vaporite':(59.5, 32.0, 6.0, 4.25, 2.25, 'duality', 'twin', 'prism', 13.0, 8.0, 'frost', 'duality', 'fork', 'Duas estações'),
 'eclipsite':(61.5, 33.0, 6.5, 4.0, 2.25, 'hook', 'offset', 'eclipse', 14.5, 10.0, 'ebony', 'duality', 'sun', 'Crescente do eclipse'),
 'tempestite':(61.0, 39.0, 6.0, 3.5, 2.25, 'bolt', 'twin', 'bolt', 13.0, 9.5, 'abyss', 'lightning', 'bolt', 'Ceifadora da tormenta'),
 'jade':(48.0, 24.5, 4.5, 3.0, 1.25, 'willow', 'eye', 'roots', 7.5, 5.5, 'forest', 'vine', 'seed', 'Foice de jade'),
 'ruby':(51.0, 26.5, 4.5, 4.0, 1.75, 'royal', 'slot', 'crown', 9.0, 6.5, 'redwood', 'diamond', 'crown', 'Coração coroado'),
 'sapphire':(52.0, 27.5, 5.0, 3.25, 1.5, 'fin', 'twin', 'anchor', 9.5, 6.5, 'abyss', 'wave', 'anchor', 'Maré da safira'),
 'topaz':(49.5, 26.0, 4.5, 3.0, 1.25, 'wing', 'eye', 'wing', 8.5, 6.0, 'redwood', 'diamond', 'sun', 'Garras de âmbar'),
 'emerald':(51.5, 26.5, 5.0, 4.0, 1.75, 'terrace', 'slot', 'roots', 10.0, 7.0, 'forest', 'vine', 'steps', 'Terraços da floresta'),
 'amethyst':(51.0, 26.5, 5.0, 4.0, 1.75, 'geode', 'glyph', 'prism', 10.0, 7.0, 'violet', 'diamond', 'crown', 'Geodo do ceifador'),
 'quartz':(48.0, 24.5, 4.5, 3.0, 1.25, 'shard', 'slot', 'prism', 7.0, 5.5, 'ivory', 'rail', 'fork', 'Crescente leitoso'),
 'ethereal_crystal':(62.0, 44, 6.0, 3.25, 2.0, 'seraph', 'twin', 'wing', 14.5, 10.0, 'ivory', 'stars', 'wing', 'Asas do serafim'),
 'blood_crystal':(61.0, 42, 6.5, 4.5, 2.75, 'dragon', 'glyph', 'jaw', 14.0, 9.5, 'charred', 'embers', 'fang', 'Mandíbula dracônica'),
 'void_crystal':(62.0, 43, 6.5, 4.0, 2.5, 'hook', 'offset', 'eclipse', 15.0, 11.0, 'ebony', 'broken', 'crescent', 'Eclipse espectral'),
 'solar_crystal':(59.0, 32.0, 5.5, 4.5, 2.25, 'radiant', 'eye', 'sun', 13.5, 9.0, 'redwood', 'sun', 'sun', 'Sol imperial'),
 'glacial_crystal':(61.5, 42, 6.5, 4.25, 2.25, 'ice', 'bridges', 'prism', 14.0, 10.5, 'frost', 'frost', 'fork', 'Coroa glacial'),
 'spirit_crystal':(60.0, 39, 6.0, 4.0, 2.25, 'ritual', 'glyph', 'torii', 12.5, 8.0, 'forest', 'spirit', 'cage', 'Santuário dos espíritos'),
}

DORSAL_RISE={
 'iron':2.0,'lead':3.0,'tungsten':3.5,'nickel_steel':3.0,'tungsten_carbide':5.0,
 'mithril':3.5,'adamantite':4.5,'brasanium':5.0,'ignite':5.5,'furorite':6.0,
 'astralium':6.0,'aurorite':4.5,'eclipsite':4.5,'glacite':4.0,'umbrite':3.5,
 'resolvite':3.0,'couragite':3.0,'orichalcum':2.5,'bismuth':2.5,
 'glacial_crystal':5.0,'void_crystal':4.5,'blood_crystal':5.5,'solar_crystal':4.5,
 'ethereal_crystal':3.5,'spirit_crystal':3.5,'amethyst':3.0,'emerald':2.5,'ruby':3.0,
}

def magical(m):
    from greatsword_v9 import magical as magic
    return magic(m)
def grip_center(m):return DESIGNS[m['id']][0]*.36/(.8+.2*m['length'])
def hilt_profile(mid):
    d=DESIGNS[mid];return (d[13],'straight',6,.5,'cap',d[12],d[11],None)

def components(cells):
    left=set(cells)
    while left:
        group={left.pop()};stack=list(group)
        while stack:
            x,y=stack.pop()
            for q in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                if q in left:left.remove(q);group.add(q);stack.append(q)
        yield group

def region_for(m):
    from scythe_references_v21 import region_for as reference_region
    return reference_region(m)


def crystal_sprout(w,x,y,vector,index,prefix='s19_rear_crystal_sprout_'):
    """A tapered 3D crystal, rasterized as connected quarter-unit voxels."""
    from greatsword_v9 import extrude
    from collections import defaultdict
    grid=.25;a=(x,y,8);v=vector;vv=sum(q*q for q in v);radius=.65+.1*(index%3)
    lo=[math.floor((min(a[i],a[i]+v[i])-radius)/grid) for i in range(3)]
    hi=[math.ceil((max(a[i],a[i]+v[i])+radius)/grid) for i in range(3)]
    solid=set()
    for ix in range(lo[0],hi[0]+1):
        for iy in range(lo[1],hi[1]+1):
            for iz in range(lo[2],hi[2]+1):
                p=[(q+.5)*grid for q in (ix,iy,iz)];u=sum((p[i]-a[i])*v[i] for i in range(3))/vv
                if not 0<=u<=1:continue
                r=radius*(1-u)+.1
                if sum((p[i]-a[i]-u*v[i])**2 for i in range(3))<=r*r:solid.add((ix,iy,iz))
    # Supercover centerline guarantees a face-connected pointed tip in XYZ.
    last=tuple(math.floor(q/grid) for q in a);solid.add(last)
    for j in range(1,101):
        target=tuple(math.floor((a[i]+v[i]*j/100)/grid) for i in range(3));p=list(last)
        for axis in range(3):
            while p[axis]!=target[axis]:p[axis]+=1 if p[axis]<target[axis] else -1;solid.add(tuple(p))
        last=tuple(p)
    slices=defaultdict(set)
    for ix,iy,iz in solid:slices[iz].add((ix,iy))
    for iz,cs in slices.items():
        for group in components(cs):
            extrude(w,prefix+str(index),group,'crystal_blade',grid,grid=grid)
            part=w.meshes[-1];shift=(iz+.5)*grid-8
            for f in part['surfaces']:
                for vertex in f['vertices']:vertex[2]+=shift
            for key in ('from','to'):part[key][2]+=shift
            part.update(crystal_sprout=True,crystal_direction=list(vector),light_emission=8 if magical(w.m) else 0)

def rear_details(w,cells,rear,br,rh,h,depth):
    """Supported square ornaments, specific to each rear architecture."""
    from weapon_mesh import Polygon
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    m=w.m;idx=list(DESIGNS).index(m['id']);rd=max(.65,depth*.45)
    first=len(w.meshes)+len(w.boxes)
    def anchor(u,v):
        x,y=min(cells,key=lambda q:abs((q[0]+.5)*.5-(8+br*u))+abs((q[1]+.5)*.5-(h+rh*v+2)))
        return (x+.5)*.5,(y+.5)*.5
    def spike(u,v,j,style='fin'):
        x,y=anchor(u,v);sign=1 if v>=0 else -1
        size=min(2.6,max(1.15,br*.15))*(.90+j*.12)
        points=[(-.25,-.25),(-.25,.25),(.65,size),(1.0,size*.65),(.4,.1),(.25,-.25)]
        voxel(w,'s19_rear_detail_'+style,Polygon([(x+a,y+sign*b) for a,b in points]),'crystal_blade' if m['gem'] else 'metal',max(.4,rd*.55),grid=.25)
    if rear in ('hammer','bastion','stairs','fork','jaw','wing','prism','anchor','bolt','roots'):
        # Layered seams follow occupied rear pixels and cannot cover its holes.
        seams={(x,y) for x,y in cells if (x+y+idx)%8 in (0,1) and (x,y-1) in cells and (x,y+1) in cells}
        for group in components(seams):extrude(w,'s19_rear_detail_diagonal',group,'engraved',rd+.18)
    if rear=='roots':
        for j,(u,v) in enumerate(((.70,.35),(.72,-.18))):
            x,y=anchor(u,v);sign=1 if j==0 else -1
            points=[(-.4,-.35),(-.3,.35),(.8,.65),(1.8,1.8),(2.25,2.1),(2.25,1.2),(1.45,.3),(2.7,-.35),(2.85,-.8),(1.9,-.65),(.6,-.1)]
            voxel(w,'s19_rear_detail_branch',Polygon([(x+a*.8,y+sign*b*.7) for a,b in points]),'metal',max(.45,rd*.5),grid=.25)
    elif rear in ('jaw','wing','prism','fork','anchor','bolt'):
        spike(.55,.45,0,'crystal' if rear=='prism' else 'fin')
        spike(.84,-.20,1,'crystal' if rear=='prism' else 'fin')
    elif rear in ('sun','crown'):
        for j,u in enumerate((.24,.55,.86)):spike(u,.65,j,'crown')
    elif rear=='torii':
        top=max(y for x,y in cells)*.5+.25
        center=8+br*.5
        w.c('s19_rear_detail_roof',center,top-.25,br+1,.35,'engraved',d=rd+.15)
        for sign in (-1,1):w.c('s19_rear_detail_eave',center+sign*(br*.5+.3),top+.05,.75,.3,'trim',d=rd+.25)
    elif rear=='cage':
        x,y=anchor(.55,.60);length=min(2,rh*.35)
        w.c('s19_rear_detail_chain',x,y-length,.25,length+.25,'trim',d=.35)
        w.c('s19_rear_detail_pendant',x,y-length-.4,.5,.6,'rune' if magical(m) else 'trim',d=.5)
    # Inset studs on both faces. Their locations follow the solid rim rather
    # than a bounding rectangle, leaving orbit/eclipse centers open.
    positions=((.28,.45),(.84,.15),(.50,-.20)) if rear in ('orbit','eclipse','crescent','sun','crown','cage','torii') else ((.30,.23),(.75,-.08))
    for j,(u,v) in enumerate(positions):
        x,y=anchor(u,v);size=.35 if j!=idx%3 else .5
        w.c('s19_rear_detail_stud',x,y-size/2,size,size,'trim',d=rd+.3)
        for sign in (-1,1):
            w.c('s19_rear_detail_inlay',x,y-.125,.25,.25,'rune' if magical(m) else 'gem' if m['gem'] else 'metal',z=8+sign*(rd/2+.17),d=.12)
    if m['gem']:
        # Crystals grow from the frame in different XY and depth directions.
        for j,(u,v) in enumerate(((.34,.35),(.66,.45),(.84,.12))):
            x,y=anchor(u,v);size=2.8+(idx+j)%4*.55
            crystal_sprout(w,x,y,(size*(.25+j*.1),size*(.8 if j!=2 else -.55),size*(.65 if j%2==0 else -.55)),j)
    w.scythe_rear_detail_count=len(w.meshes)+len(w.boxes)-first

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box,LineString
    from shapely.ops import unary_union
    from weapon_fantasy_v5 import voxel
    from greatsword_v9 import extrude
    from pike_v15 import butt,meshify
    m=w.m;d=DESIGNS[m['id']];shaft,reach,drop,breadth,depth,shape,pattern,rear,back,rise=d[:10];sx=.8+.2*m['width'];sy=.8+.2*m['length'];g=grip_center(m)
    w.hilt=g;w.katana_grip=[8,g,8];outer,h,r,crest,tipx,tipy,spine,cut=region_for(m);assert outer.is_valid,m['id']
    voxel(w,'s19_haft',Polygon([(7.5,-.75),(8.5,-.75),(8.5,h+3),(7.5,h+3)]),'wood',.8,grid=.5)
    length=9.5
    w.c('p15_grip',8,g-4.75,1.2,9.5,'binding',d=1)
    w.c('p15_second_grip',8,g+7.5,1.2,5,'binding',d=1)
    for y in (g-5.4,g+4.8,g+7,g+12.6):w.c('s19_grip_ferrule',8,y,1.65,.55,'trim',d=1.35)
    for j in range(4):
        y=4+(h-8)*(j+1)/5
        if abs(y-g)<6 or g+6.5<y<g+13.5:continue
        w.c('s19_haft_band',8,y,1.75,.65,'trim',d=1.4)
        if magical(m):w.c('s19_haft_sigil',8,y+.2,.5,.4,'rune',z=7.25,d=.2)
    w.c('s19_butt_ferrule',8,-.4,1.8,1.4,'metal',d=1.4);butt(w,d[12])
    w.c('s19_socket',8,h-1.1,2,4.2,'engraved',d=depth)
    for z in (8-depth/2-.05,8+depth/2+.05):w.c('s19_socket_seal',8,h,.75,1.1,'rune' if magical(m) else 'gem' if m['gem'] else 'trim',z=z,d=.2)
    region=outer;cuts=[]
    def carve(hole):
        nonlocal region
        if region.contains(hole.buffer(.4,join_style=2)):
            candidate=region.difference(hole)
            if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
    from scythe_references_v21 import STYLES,openings,mount_details
    from scythe_rear_v22 import rear_geometry
    openings(m,outer,h,r,crest,carve)
    blade_depth=.8 if breadth<3.5 else .95
    voxel(w,'s19_blade',region,'crystal_blade' if m['gem'] else 'blade',blade_depth,grid=.5)
    whole=w.meshes.pop();cells=set(map(tuple,whole['voxel_cells']))
    # Keep the crescent's steep final stair pointed rather than a two-cell cap.
    left=min(x for x,y in cells);tiprow=math.floor(tipy*2)
    cells={(x,y) for x,y in cells if x!=left or y==tiprow}
    cells.update({(left,tiprow),(left+1,tiprow)})
    outcells={(x,y) for y in range(math.floor(outer.bounds[1]*2),math.ceil(outer.bounds[3]*2)) for x in range(math.floor(outer.bounds[0]*2),math.ceil(outer.bounds[2]*2)) if outer.covers(Point((x+.5)*.5,(y+.5)*.5))}
    outcells|=cells  # Include the square elbow inserted by rasterization at a thin tip.
    low={x:min(y for xx,y in outcells if xx==x) for x in {x for x,y in outcells}}
    edge={p for p in cells if p[1]==low[p[0]] and p[0]*.5<7.5}
    bevel={(x,y+1) for x,y in edge if (x,y+1) in cells}-edge
    body=cells-edge-bevel
    midrows={str(x):((low[x]+max(y for xx,y in outcells if xx==x)+1)*.25) for x in low}
    spec=dict(midrows=midrows,start=h-drop/sy,length=crest+drop/sy,width=r,reach=r,heel=h,shape=shape,pattern=pattern,tip_center=tipx,tip_end=tipy,curve_spine=spine,curve_cut=cut,reference_style=STYLES[m['id']])
    for name,cs,role,dd,tier in [
        ('s19_blade_core',body,'crystal_blade' if m['gem'] else 'blade',blade_depth,'body'),
        ('s19_blade_bevel',bevel,'crystal_blade' if m['gem'] else 'blade',.45,'bevel'),
        ('s19_cutting_edge',edge,'glass' if m['gem'] else 'edge',.18,'cutting')]:
        extrude(w,name,cs,role,dd);w.meshes[-1].update(scythe_spec=spec,edge_tier=tier,translucent=role=='glass',light_emission=8 if magical(m) else 0)
    w.meshes[-3]['cutouts']=len(cuts)
    core=body
    high={x:max(y for xx,y in outcells if xx==x) for x in {x for x,y in outcells}}
    for name,cs,dd,role in [
        ('heel', {p for p in core if 8-r*.12<(p[0]+.5)*.5<9 and h-2<(p[1]+.5)*.5<h+crest*.8},min(1.1,depth),'metal'),
        ('spine',{p for p in core if (p[0]+.5)*.5>8-r*.55 and p[1]==high[p[0]]},max(1.1,depth*.35),'metal')]:
        for group in components(cs):extrude(w,'s19_relief_'+name,group,role,dd)
    # Thin supports leave the new framed escutcheon visible on both faces.
    for t in (.14,.30,.46):
        cx,cy=min(core,key=lambda p:abs((p[0]+.5)*.5-(8-r*t))+abs(p[1]-(high[p[0]]-1)))
        cx=(cx+.5)*.5;cy=(cy+.5)*.5
        w.c('s19_spine_rivet',cx,cy-.15,.3,.3,'trim',d=max(1.1,depth*.35)+.2)
    mount_details(w,core,h,r,crest,depth,spine)
    # Compact hooks, feather tufts and organic counterweights from the supplied references.
    br=back/sx;rh=rise/sy
    rcells,rd=rear_geometry(w,h,br,rh,depth)
    # A short offset neck is a visible structural bracket. It raises the
    # compact cutting head clear of the floor in the glaive holding pose.
    offset_phys=3+(reach-16)*.15;offset=offset_phys/sx
    prefixes=('s19_blade','s19_cutting','s19_relief','s19_rear','s19_socket','s19_heel','s19_spine_rivet','s19_mount')
    for part in w.boxes+w.meshes:
        if not part['name'].startswith(prefixes):continue
        for key in ('from','to'):part[key][0]+=offset
        for f in part.get('surfaces',[]):
            for v in f['vertices']:v[0]+=offset
        if 'voxel_cells' in part:part['author_transform']=[1,1,offset,0]
    bridge_depth=max(1.05,depth*.65)
    w.c('s19_neck_bridge',8+offset/2,h-.9,offset+1.5,1.1,'engraved',d=bridge_depth)
    for z in (8-bridge_depth/2-.04,8+bridge_depth/2+.04):
        w.c('s19_bridge_trim',8+offset/2,h+.05,offset+1.7,.25,'trim',z=z,d=.15)
    meshify(w)
    for p in w.meshes:
        if p['name'].startswith('p15_'):p['name']='s19_'+p['name'][4:]
    w.scythe_cells=cells;w.v2_role='v22_reference_'+STYLES[m['id']]+'_'+w.scythe_rear_motif+'_'+shape+'_'+pattern

def fit(w,display):
    # Exactly the approved glaive hand transforms and display angles.
    from glaive_v17 import fit as glaive_fit
    glaive_fit(w,display)


def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base
    from generate_weapons import mix,bright
    from PIL import Image
    d=DESIGNS[mat['id']];local=dict(part);spec=part.get('scythe_spec')
    if spec:local['greatsword_spec']=spec
    if ident=='s19_haft':
        tones={'ash':(111,87,59),'dark':(64,47,35),'redwood':(112,58,37),'ebony':(33,29,43),'ivory':(164,158,126),'charred':(40,30,28),'forest':(44,65,43),'frost':(100,132,143),'astral':(36,39,68),'abyss':(31,49,63),'violet':(57,39,65)}
        im=Image.new('RGBA',(w,h));color=tones[d[10]]
        for y in range(h):
            for x in range(w):im.putpixel((x,y),(*bright(color,1.08 if x==0 else .85 if y%9==0 else .96),255))
        return im
    if spec:
        # The narrow bright line belongs to the cutting lip only. Do not paint
        # every partition boundary white: that made the old blade look tubular.
        p=mat['palette'];tier=part['edge_tier'];idx=list(DESIGNS).index(mat['id'])
        tr=part['voxel_transform'];im=Image.new('RGBA',(w,h))
        for y in range(h):
            for x in range(w):
                xx=(part['from'][0]+x+.5-tr[2])/tr[0];yy=(part['to'][1]-y-.5-tr[3])/tr[1]
                col=math.floor(xx);row=math.floor(yy);color=p['metal'];tone=1
                if tier=='cutting':color=mix(color,p['ivory'],.75)
                elif tier=='bevel':color=mix(color,p['ivory'],.25)
                else:
                    if mat['id'] in ('astralium','aurorite'):color=mix(color,(25,43,100),.62)
                    center=spec['midrows'].get(str(math.floor(xx*2)))
                    if center is not None and abs(yy-center)<.28:color=mix(color,p['trim'],.20)
                    if mat['gem']:
                        color=mix(color,p['accent'],.18)
                        tone=1.08 if (col//3+row//3+idx)%4==0 else .92
                    elif mat['id']=='damascus_steel' and (col//3+row//2)%4==0:color=mix(color,p['edge'],.22)
                    elif mat['id']=='bismuth':color=mix(color,[(206,138,188),(110,196,211),(213,177,99),(133,128,208)][(row//3+col//3)%4],.35)
                    if magical(mat) and (col+row//2+idx)%7==0:
                        pulse=.30+.20*math.sin((frame+col*.13)*math.pi/8)**2
                        color=mix(color,p['accent'],pulse)
                if mat['id']=='vaporite':color=mix(color,(114,218,249) if col%6<3 else (241,119,187),.22)
                tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
                im.putpixel((x,y),(*bright(color,tone),228 if role=='glass' else 255))
        return im
    name='g9_grip' if ident in ('s19_grip','s19_second_grip') else 'g9_'+ident[4:]
    im=base(w,h,role,mat,face,frame,name,local,hilt_profile(mat['id']))
    if ident.startswith('s19_mount_panel'):
        for yy in range(h):
            for xx in range(w):
                color=im.getpixel((xx,yy))[:3]
                im.putpixel((xx,yy),(*bright(color,.42),255))
    if ident.startswith('s19_mount_symbol'):
        color=mix(mat['palette']['accent'] if magical(mat) else mat['palette']['trim'],mat['palette']['ivory'],.65 if magical(mat) else .28)
        color=bright(color,.92+.08*math.sin(frame*math.pi/8)**2)
        im=Image.new('RGBA',(w,h),(*color,255))
    if ident.startswith('s19_rear') and role!='glass':
        p=mat['palette'];idx=list(DESIGNS).index(mat['id'])
        for y in range(h):
            for x in range(w):
                c=im.getpixel((x,y))[:3]
                if mat['gem'] and role!='trim':c=mix(c,p['accent'],.25 if (x//3+y//5)%3 else .40)
                if role!='trim' and (x//4+y//3+idx)%7==0:c=mix(c,p['edge'],.25)
                if magical(mat) and (x%7,y%9) in {(1,1),(2,1),(1,2),(1,3),(2,3),(2,4)}:c=mix(p['accent'],p['ivory'],.25+.20*math.sin(frame*math.pi/8)**2)
                im.putpixel((x,y),(*c,255))
    if ident.startswith('s19_rear_detail_eye_socket'):
        im=Image.new('RGBA',(w,h),(27,25,34,255))
    elif ident.startswith('s19_rear_detail_raven_feather') and 'quill' not in ident:
        color=bright(mix(mat['palette']['cloth'],mat['palette']['metal'],.25),.55)
        im=Image.new('RGBA',(w,h),(*color,255))
    elif ident=='s19_rear_'+d[7]:
        from scythe_rear_v22 import MOTIFS
        if MOTIFS[mat['id']] in ('jewelled','raven'):
            for yy in range(h):
                for xx in range(w):
                    color=im.getpixel((xx,yy))[:3]
                    im.putpixel((xx,yy),(*bright(color,.58),255))
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if part['name'].startswith(('s19_blade','s19_cutting','s19_relief','s19_rear','s19_mount')):
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec=part.get('scythe_spec',{})))
    return normal,specular
