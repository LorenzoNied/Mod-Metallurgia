"""Welded rectangular swept bars: shared rings, square section, pixel UVs."""
import math


def norm(v):
    length=math.sqrt(sum(x*x for x in v))
    if length<1e-9:raise ValueError('Zero-length curve tangent')
    return tuple(x/length for x in v)


def cross(a,b):
    return (a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0])


def bar(w,name,points,width,depth,role='metal',**extra):
    points=[tuple(p) for p in points]
    assert len(points)>=2 and all(math.dist(a,b)>1e-7 for a,b in zip(points,points[1:]))
    widths=[width]*len(points) if isinstance(width,(int,float)) else list(width)
    depths=[depth]*len(points) if isinstance(depth,(int,float)) else list(depth)
    assert len(widths)==len(depths)==len(points) and min(widths+depths)>0
    rings=[];width_axes=[];depth_axes=[];lengths=[0.]
    for i,p in enumerate(points):
        a=points[max(0,i-1)];b=points[min(len(points)-1,i+1)]
        tangent=norm(tuple(B-A for A,B in zip(a,b)))
        W=norm((tangent[1],-tangent[0],0))
        D=norm(cross(W,tangent));width_axes.append(W);depth_axes.append(D)
        rings.append([[p[j]+sw*widths[i]*W[j]/2+sd*depths[i]*D[j]/2 for j in range(3)]
                      for sw,sd in ((-1,-1),(1,-1),(1,1),(-1,1))])
        if i:lengths.append(lengths[-1]+math.dist(points[i-1],p))
    maximum_width=max(widths);maximum_depth=max(depths)
    offsets=(0,maximum_width+1,maximum_width+maximum_depth+2,2*maximum_width+maximum_depth+3)
    faces=[]
    for i in range(len(points)-1):
        for side in range(4):
            nxt=(side+1)%4;u=offsets[side]
            A=widths[i] if side%2==0 else depths[i]
            B=widths[i+1] if side%2==0 else depths[i+1]
            faces.append(dict(side='north',vertices=[rings[i][side],rings[i+1][side],rings[i+1][nxt],rings[i][nxt]],
                              uv_local=[[u,1+lengths[i]],[u,1+lengths[i+1]],[u+B,1+lengths[i+1]],[u+A,1+lengths[i]]]))
    cap_y=lengths[-1]+2
    for i,order in ((0,(0,1,2,3)),(len(points)-1,(3,2,1,0))):
        uv=[[0,cap_y],[widths[i],cap_y],[widths[i],cap_y+depths[i]],[0,cap_y+depths[i]]]
        faces.append(dict(side='north',vertices=[rings[i][j] for j in order],uv_local=[uv[j] for j in order]))
    # The authoring pipeline transforms each face independently. Preserve shared
    # coordinates without aliasing mutable vertex lists across multiple faces.
    for face in faces:face['vertices']=[list(v) for v in face['vertices']]
    vertices=[v for ring in rings for v in ring]
    part=dict(name=name,role=role,moving=False,cutouts=0,surfaces=faces,
              uv_size=[2*(maximum_width+maximum_depth)+4,lengths[-1]+maximum_depth+3],
              curve_centers=points,curve_rings=rings,curve_widths=widths,curve_depths=depths,
              curve_width_axes=width_axes,curve_depth_axes=depth_axes,
              **{'from':[min(v[j] for v in vertices) for j in range(3)],'to':[max(v[j] for v in vertices) for j in range(3)]},**extra)
    w.meshes.append(part)
    return part


def plate(w,name,points,depth=.4,role='trim',**extra):
    """Small convex fantasy inlay, extruded directly without voxel stairs."""
    points=[tuple(p) for p in points]
    if sum(a[0]*b[1]-b[0]*a[1] for a,b in zip(points,points[1:]+points[:1]))<0:points.reverse()
    n=len(points)
    lo=[min(p[j] for p in points) for j in range(3)];hi=[max(p[j] for p in points) for j in range(3)]
    front=[[x,y,z-depth/2] for x,y,z in points];back=[[x,y,z+depth/2] for x,y,z in points]
    faces=[]
    for i in range(1,n-1):
        for layer,order in ((front,(0,i+1,i)),(back,(0,i,i+1))):
            vertices=[layer[j] for j in order]
            faces.append(dict(side='north',vertices=vertices,uv_local=[[v[0]-lo[0],hi[1]-v[1]] for v in vertices]))
    for i in range(n):
        j=(i+1)%n;L=math.dist(points[i],points[j])
        faces.append(dict(side='north',vertices=[front[i],front[j],back[j],back[i]],uv_local=[[0,0],[L,0],[L,depth],[0,depth]]))
    for face in faces:face['vertices']=[list(v) for v in face['vertices']]
    p=dict(name=name,role=role,moving=False,cutouts=0,surfaces=faces,
           uv_size=[max(hi[0]-lo[0],max(math.dist(a,b) for a,b in zip(points,points[1:]+points[:1]))),max(hi[1]-lo[1],depth)],
           **{'from':[lo[0],lo[1],lo[2]-depth/2],'to':[hi[0],hi[1],hi[2]+depth/2]},**extra)
    w.meshes.append(p);return p


def ornament(w,m,point,core,width):
    from bow_details_v33 import PROFILES
    from greatsword_v9 import magical
    theme,kind,R,t=PROFILES[m['id']]
    R*=.70
    role='rune' if magical(m) else 'trim'
    centers=core['curve_centers'];axes=core['curve_depth_axes'];depths=core['curve_depths']
    vein=[tuple(p[j]-D[j]*(d/2+.035) for j in range(3)) for p,D,d in zip(centers[4:-3],axes[4:-3],depths[4:-3])]
    if len(vein)>1:bar(w,'b29_curve_inlay',vein,.25,.12,role,bow_detail=True)
    x,y,z=point(t)
    def rib(name,xy,material='trim',thick=.28):
        pts=[(x+a,y+b,z-.4) for a,b in xy]
        return bar(w,'b29_curve_'+name,pts,thick,.22,material,bow_detail=True,bow_attachment=[x,y,z])
    def leaf(name,xy,material='metal'):
        return plate(w,'b29_curve_'+name,[(x+a,y+b,z-.18) for a,b in xy],.42,material,bow_detail=True,bow_attachment=[x,y,z])
    if kind in ('moon','star','sun','lantern'):
        rib(kind,[(0,0),(-R*.55,.25),(-R,.9),(-R*.75,1.65),(-R*.2,1.9),(0,1.2),(0,0)],'trim',.3)
        if kind in ('star','sun'):
            for k in range(2):rib('ray'+str(k),[(-R*.7,.6+k*.65),(-R*1.25,1+k*.7)],role,.22)
    elif kind in ('wing','leaf','fang','flame','crystal'):
        for k in range(2 if kind!='wing' else 3):
            b=k*.72;L=R*(1-.18*k)
            leaf(kind+str(k),[(0,b),(-L,b+.65),(-L*.8,b+1.6),(-L*.18,b+1)],
                 'glass' if kind=='crystal' and m['gem'] else 'wood' if kind=='leaf' and m['id'] in ('jade','esperite','copper') else 'metal')
            rib('vein'+str(k),[(0,b+.2),(-L*.65,b+.9)],role,.2)
    elif kind in ('wave','bolt','torii'):
        pts=[(0,0),(-R,.6),(-R*.4,1.25),(-R,1.9),(0,2.5)] if kind!='torii' else [(0,0),(-R*.7,0),(-R*.7,1.8),(0,1.8)]
        rib(kind,pts,'trim',.3)
        if kind=='torii':rib('torii_roof',[(-R-.25,2.05),(.3,2.05)],role,.25)
    else:
        rib(kind,[(0,0),(-R,.3),(-R,1.65),(0,1.9)],'metal',.35)
        rib('binding',[(0,.35),(-R,.7),(-R,1.2),(0,1.5)],role,.2)
    enrich(w,m,point,core,kind,R)
    w.bow_identity=theme


def enrich(w,m,point,core,kind,reach):
    """Small attached fittings; the bent structural bar stays clearly visible."""
    from greatsword_v9 import magical
    centers=core['curve_centers'];widths=core['curve_widths'];depths=core['curve_depths']
    # Physical metal bands follow the same welded rectangular section.
    for j,t in enumerate((.34,.77)):
        i=max(3,min(len(centers)-2,round(2+t*(len(centers)-3))))
        bar(w,'b36_limb_band_'+str(j),centers[i-1:i+2],
            [v+.18 for v in widths[i-1:i+2]],[v+.14 for v in depths[i-1:i+2]],
            'trim',bow_detail=True)
    if w.bow_arms==2:
        vein=[(p[0],p[1],p[2]+d/2+.045) for p,d in zip(centers[4:-3],depths[4:-3])]
        bar(w,'b36_reverse_inlay',vein,.19,.10,'rune' if magical(m) else 'trim',bow_detail=True)
    x,y,z=point(.65)
    role='rune' if magical(m) else 'gem' if m['gem'] else 'trim'
    def rib(name,xy,material=role,thick=.21):
        return bar(w,'b36_'+name,[(x+a,y+b,z-.44) for a,b in xy],thick,.18,
                   material,bow_detail=True,bow_attachment=[x,y,z])
    def fin(name,xy,material=role):
        return plate(w,'b36_'+name,[(x+a,y+b,z-.36) for a,b in xy],.20,
                     material,bow_detail=True,bow_attachment=[x,y,z])
    R=min(1.5,max(.75,reach*.65))
    if kind in ('moon','star','sun','lantern'):
        rib('astral_seal',[(0,-.5),(-R,-.1),(-R*1.1,.65),(-.25,1.2),(0,.5),(0,-.5)])
        fin('seal_core',[(-.25,.15),(-.62,.45),(-.3,.77),(.03,.45)])
    elif kind in ('wing','leaf'):
        for k in range(2):
            b=k*.65
            fin('small_leaf_'+str(k),[(.05,b),(-R,b+.3),(-R*.75,b+.85),(-.16,b+.6)],'wood' if kind=='leaf' and not magical(m) and not m['gem'] else 'trim')
            rib('leaf_engraving_'+str(k),[(.05,b+.1),(-R*.68,b+.53)])
    elif kind in ('fang','flame'):
        for k in range(2):
            b=k*.75
            rib('swept_horn_'+str(k),[(.05,b),(-R*.8,b+.18),(-R,b+.9)],'metal',.27)
            rib('horn_light_'+str(k),[(-R*.8,b+.18),(-R,b+.9)],role,.13)
    elif kind=='crystal':
        for k in range(2):
            b=k*.65
            fin('crystal_shard_'+str(k),[(0,b),(-R*.8,b+.3),(-R,b+1.15),(-R*.25,b+.8)],'glass' if m['gem'] else 'crystal_blade')
            rib('shard_facet_'+str(k),[(0,b+.1),(-R*.7,b+.7)],role,.14)
    elif kind in ('wave','bolt','torii'):
        for k in range(2):
            b=k*.6
            rib('etched_branch_'+str(k),[(0,b),(-R*.7,b+.25),(-R,b+.8),(-R*.45,b+1.1)])
    else:
        rib('heraldic_frame',[(.05,-.1),(-R*.75,.15),(-R,.7),(-R*.5,1.1),(.05,.7)],'metal',.28)
        fin('heraldic_gem',[(-.25,.25),(-.7,.55),(-.3,.9),(.08,.55)])
        for k in range(2):
            a,b=point(.44+k*.08)[:2]
            plate(w,'b36_rivet_'+str(k),[(a-.19,b-.19,z-.44),(a+.19,b-.19,z-.44),
                  (a+.19,b+.19,z-.44),(a-.19,b+.19,z-.44)],.17,'trim',bow_detail=True)
