"""Fine RPG ornament attached to the continuous limbs, clear of the grip."""


def ornament(w,m,side,branch,point,width,style,reach):
    from bow_v29 import stroke,mesh,magical
    from weapon_fantasy_v5 import voxel
    from weapon_mesh import Polygon

    magic=magical(m)
    def rib(name,pts,role='trim',size=.35):
        mesh(w,'b32_'+name,stroke(pts,size,size,.25),role,.25,bow_detail=True)
    def plate(name,pts,role,z):
        voxel(w,'b32_'+name,Polygon(pts),role,.45,z=z,grid=.25)
        w.meshes[-1]['bow_detail']=True

    # A slender inlay follows the actual three-dimensional limb from its root.
    path=[point(side,branch,t) for t in (.0,.04,.09,.15,.22,.30)]
    rib('root_inlay',[(x-width*.24,y,z-.68) for x,y,z in path],
        'rune' if magic else 'trim',.3)
    x,y,z=point(side,branch,.13)
    r=min(2.1,reach*.62)
    if style in ('root','tide','wing'):
        # Paired leaf / feather tips with a narrow stem, rather than solid plates.
        for k in range(2):
            X,Y,Z=point(side,branch,.08+k*.11)
            plate('leaf_scroll',[(X-.2,Y-side*.2),(X-r*.65,Y+side*.2),
                  (X-r,Y+side*1.55),(X-.55,Y+side*.95),(X+.15,Y+side*.25)],
                  'wood' if style=='root' else 'metal',Z-.1)
            rib('leaf_vein',[(X-.25,Y,Z-.45),(X-r*.55,Y+side*.65,Z-.45)],
                'rune' if magic else 'trim',.25)
    elif style in ('jaw','moon'):
        # Open curved talon, translated into stepped square faces.
        pts=[(x,y,z),(x-r*.7,y+side*.35,z),
             (x-r,y+side*1.4,z),(x-r*.5,y+side*2.2,z)]
        rib('open_talon',pts,'metal',.55)
        rib('talon_border',[(X,Y,Z-.38) for X,Y,Z in pts],'trim',.25)
    elif style in ('star','sun','crown','prism'):
        # Hollow heraldic crest and faceted jewel, inspired by the golden bows.
        pts=[(x,y,z),(x-r*.65,y+side*.25,z),
             (x-r,y+side*1.2,z),(x-r*.45,y+side*2,z),
             (x+.1,y+side*1.2,z),(x,y,z)]
        rib('hollow_crest',pts,'trim',.4)
        plate('crest_jewel',[(x-r*.55,y+side*.55),(x-r*.8,y+side*1.15),
              (x-r*.45,y+side*1.65),(x-r*.2,y+side*1.1)],
              'glass' if m['gem'] else 'rune' if magic else 'gem',z-.3)
    else:
        # Reinforced narrow bindings on the common and industrial materials.
        for t in (.07,.20):
            X,Y,Z=point(side,branch,t)
            rib('reinforced_binding',[(X-width*.48,Y-side*.25,Z-.55),
                 (X,Y+side*.25,Z-.55),(X+width*.48,Y-side*.25,Z-.55)],'trim',.4)
