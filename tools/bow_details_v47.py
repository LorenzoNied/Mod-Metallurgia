"""Attached RPG fittings, authored once above the nock and mirrored by the bow.

The approved structural bar, palm, strings and projectile lane are untouched.
All dimensions use the same physical pixel density as the existing bow.
"""
from bow_curve_v35 import bar,plate
from greatsword_v9 import magical

# Signature, outward reach, upper-limb attachment and number of small fittings.
PROFILES={
 'tin':('smith',1.45,.32,2), 'lead':('bastion',2.20,.34,3),
 'zinc':('lancet',1.65,.30,2), 'silver':('crescent',2.45,.48,2),
 'nickel':('lattice',1.85,.32,3), 'cobalt':('plume',2.75,.48,3),
 'titanium':('lancet',2.30,.32,3), 'platinum':('crown',2.65,.49,3),
 'brasanium':('horn',3.85,.27,3), 'umbralium':('crescent',3.15,.30,3),
 'tungsten':('bastion',2.85,.28,4), 'astralium':('astrolabe',3.30,.28,3),
 'chromium':('lancet',1.95,.34,2), 'bismuth':('terrace',2.55,.28,3),
 'orichalcum':('tide',2.85,.28,3), 'mithril':('plume',2.65,.49,3),
 'adamantite':('horn',3.60,.28,3), 'luminium':('leaf',2.55,.30,3),
 'ignite':('flame',3.50,.27,3), 'glacite':('geode',3.10,.28,3),
 'umbrite':('horn',3.10,.28,2), 'solarite':('sun',3.00,.29,3),
 'fulgurite':('bolt',2.85,.29,3), 'abyssite':('tide',3.30,.29,4),
 'resolvite':('bastion',2.65,.28,3), 'couragite':('crown',2.85,.28,3),
 'furorite':('horn',4.10,.27,4), 'esperite':('antler',3.30,.28,3),
 'gold':('crown',2.05,.29,2), 'copper':('antler',1.90,.28,2),
 'iron':('smith',1.85,.29,3), 'bronze':('tide',2.10,.29,2),
 'brass':('lattice',2.30,.28,3), 'electrum':('astrolabe',2.65,.28,2),
 'steel':('bastion',2.25,.49,2), 'nickel_steel':('lattice',2.70,.28,3),
 'tungsten_carbide':('terrace',3.40,.28,4), 'aurorite':('astrolabe',3.60,.28,4),
 'stainless_steel':('lancet',2.15,.28,3), 'damascus_steel':('tide',2.55,.49,3),
 'vaporite':('geode',3.25,.28,3), 'eclipsite':('crescent',3.50,.28,3),
 'tempestite':('bolt',3.45,.28,4), 'jade':('leaf',2.35,.49,2),
 'ruby':('crown',2.90,.28,3), 'sapphire':('tide',2.90,.28,3),
 'topaz':('plume',2.60,.28,3), 'emerald':('antler',3.00,.28,3),
 'amethyst':('geode',2.85,.28,3), 'quartz':('geode',2.15,.28,2),
 'ethereal_crystal':('plume',3.65,.28,4), 'blood_crystal':('horn',4.00,.27,3),
 'void_crystal':('crescent',3.55,.28,3), 'solar_crystal':('sun',3.60,.28,4),
 'glacial_crystal':('geode',3.10,.28,4), 'spirit_crystal':('shrine',2.95,.49,3),
}


def add(w,m,point,core):
    kind,L,t,count=PROFILES[m['id']];idx=list(PROFILES).index(m['id'])
    x,y,z=point(t);glow='rune' if magical(m) else 'gem' if m['gem'] else 'trim'
    crystal='glass' if m['gem'] else 'crystal_blade'
    def rib(name,xy,role='trim',width=.38,depth=.30,at=None):
        a,b,c=(x,y,z) if at is None else at
        return bar(w,'b29_rpg_'+name,[(a+u,b+v,c) for u,v in xy],width,depth,role,
                   bow_detail=True,rpg47_kind=kind,bow_attachment=[a,b,c])
    def fin(name,xy,role='metal',at=None,depth=.38):
        a,b,c=(x,y,z) if at is None else at
        return plate(w,'b29_rpg_'+name,[(a+u,b+v,c) for u,v in xy],depth,role,
                     bow_detail=True,rpg47_kind=kind,bow_attachment=[a,b,c])
    # A physical cuff sinks into the limb; fittings grow from it instead of floating.
    i=min(range(len(core['curve_centers'])),key=lambda j:abs(core['curve_centers'][j][1]-y))
    i=max(1,min(len(core['curve_centers'])-2,i))
    bar(w,'b29_rpg_socket',core['curve_centers'][i-1:i+2],
        [a+.24 for a in core['curve_widths'][i-1:i+2]],
        [a+.22 for a in core['curve_depths'][i-1:i+2]],'trim',
        bow_detail=True,rpg47_kind=kind)
    skew=.08*(idx%4)
    if kind=='horn':
        # Square-section horns: broad socket, curved hook, genuinely tapered tip.
        bone='crystal_blade' if m['gem'] else 'ivory' if m['id']=='furorite' else 'metal'
        pts=[(0,0),(-L*.32,.18),(-L*.67,.65),(-L*.92,1.40),(-L,2.25),(-L*.80,3.05+skew)]
        rib('great_horn',pts,bone,[1.05,.95,.74,.52,.30,.12],[.88,.82,.66,.46,.28,.12])
        for j in range(count):
            a,b=pts[j+1]
            fin('horn_ridge_'+str(j),[(a+.20,b-.19),(a-.35,b+.02),(a-.33,b+.40),(a+.07,b+.32)],'trim',at=(x,y,z-.43),depth=.18)
        # Smaller swept spur, visibly separate from the main horn.
        at=point(.76)
        rib('secondary_horn',[(0,0),(-L*.32,.25),(-L*.48,1.10),(-L*.35,1.85)],bone,[.65,.53,.28,.12],[.62,.48,.25,.12],at)
        rib('horn_sigil',[(0,.15),(-L*.3,.35),(-L*.55,.77)],glow,.24,.18,at=(x,y,z-.46))
    elif kind in ('antler','leaf'):
        rib('living_branch',[(0,0),(-L*.35,.45),(-L*.70,1.30),(-L*.82,2.30),(-L*.68,3.15)],'wood' if kind=='antler' else 'metal',[.72,.62,.46,.30,.15],.48)
        for j in range(count):
            b=.65+j*.72;a=-L*(.37+.15*j)
            rib('branch_tine_'+str(j),[(a,b),(a-L*.33,b+.30),(a-L*.40,b+1.10)],'wood' if kind=='antler' else 'trim',[.4,.29,.13],.28)
            if kind=='leaf':fin('leaf_'+str(j),[(a,b),(a-L*.42,b+.35),(a-L*.45,b+1.15),(a-L*.05,b+.75)],crystal if m['gem'] else 'trim')
        rib('root_inlay',[(0,0),(-L*.35,.45),(-L*.70,1.30)],glow,.25,.16,at=(x,y,z-.30))
    elif kind in ('crescent','astrolabe','sun'):
        xy=[(0,0),(-L*.50,-.10),(-L*.91,.50),(-L,1.45),(-L*.65,2.35),(-L*.13,2.65)]
        rib('open_orbit',xy,'metal' if kind=='crescent' else 'trim',[.60,.56,.48,.40,.28,.13],.40)
        if kind!='crescent':rib('orbit_return',[xy[-1],(.18,1.30),(0,0)],'trim',.27,.28)
        fin('orbit_jewel',[(-L*.48,.65),(-L*.74,1.30),(-L*.45,1.90),(-L*.18,1.25)],crystal if m['gem'] else glow)
        if kind in ('sun','astrolabe'):
            for j in range(count):
                a,b=xy[j+1]
                rib('orbit_ray_'+str(j),[(a,b),(a-.55-j*.10,b+.45)],glow,[.3,.12],.22)
    elif kind in ('plume','tide','flame'):
        for j in range(count):
            q=point(.28+j*.12);l=L*(1-j*.12)
            xy=[(0,0),(-l*.52,.25),(-l,1.25+skew),(-l*.86,2.15),(-l*.30,1.35)]
            if kind=='tide':xy=[(0,0),(-l*.70,-.10),(-l,1.0),(-l*.55,2.15),(-l*.12,1.10)]
            if kind=='flame':xy=[(0,0),(-l*.75,.15),(-l*.55,.80),(-l,1.90),(-l*.22,1.10)]
            # Concave shapes are split into convex facets before extrusion.
            for k in range(1,len(xy)-1):fin(kind+'_'+str(j)+'_'+str(k),[xy[0],xy[k],xy[k+1]],crystal if m['gem'] else 'metal',q)
            rib('feather_spine_'+str(j),[(0,.1),(-l*.44,.62),(-l*.84,1.52)],glow,.25,.18,(q[0],q[1],q[2]-.31))
    elif kind=='geode':
        for j in range(count):
            q=point(.26+j*.13);l=L*(.68+.16*((j+idx)%3))
            fin('crystal_cage_'+str(j),[(.15,-.20),(-l*.85,.40),(-l,2.20),(-l*.24,1.20)],'metal',q,.58)
            # Recessed facet leaves a readable dark metal border around the shard.
            fin('growing_crystal_'+str(j),[(0,.12),(-l*.66,.55),(-l*.84,1.89),(-l*.27,1.12)],crystal,(q[0],q[1],q[2]-.38),.32)
    elif kind in ('crown','shrine'):
        rib('royal_arch',[(0,0),(-L*.70,.15),(-L,.85),(-L*.70,1.65),(.1,1.90)],'trim',.40,.35)
        for j in range(count):
            a=-L*.85+j*L*.65/max(1,count-1);b=.65+j*.27
            fin('crown_point_'+str(j),[(a-.25,b),(a-.22,b+1.10),(a+.14,b+1.70),(a+.26,b+.3)],'metal')
        fin('regal_jewel',[(-L*.32,.45),(-L*.62,.95),(-L*.34,1.48),(-L*.07,.95)],crystal if m['gem'] else 'gem',at=(x,y,z-.35))
        if kind=='shrine':rib('shrine_roof',[(-L*1.05,2.25),(-L*.50,2.42),(.3,2.25)],glow,.30,.25)
    elif kind=='bolt':
        rib('thunder_fork',[(0,0),(-L*.66,.50),(-L*.33,1.0),(-L,1.75),(-L*.74,2.75)],'metal',[.65,.60,.50,.36,.14],.43)
        rib('charged_trace',[(0,.1),(-L*.55,.53),(-L*.25,1.05),(-L*.87,1.8)],glow,.24,.17,at=(x,y,z-.30))
        rib('forked_lightning',[(-L*.33,1),(-L*.18,1.95),(-L*.44,2.60)],'trim',[.34,.24,.12],.25)
    else:
        # Armoured and craft bows: open braces, crenels and separate rivet heads.
        rib('open_brace',[(0,0),(-L*.78,.05),(-L,1.15),(-L*.65,2.1),(0,1.85)],'metal',.45,.42)
        for j in range(count):
            b=.25+j*.48
            if kind=='terrace':
                rib('stepped_inlay_'+str(j),[(0,b),(-L*.32,b),(-L*.32,b+.25),(-L*.76,b+.25)],glow,.27,.20)
            elif kind=='lancet':
                fin('lancet_'+str(j),[(0,b),(-L*.65,b+.12),(-L*.93,b+.75),(-L*.20,b+.55)],'trim')
            else:
                rib('brace_crossbar_'+str(j),[(0,b),(-L*.78,b+.36)],'trim',.28,.24)
                fin('rivet_'+str(j),[(-L*.78-.16,b+.20),(-L*.78+.16,b+.20),(-L*.78+.16,b+.52),(-L*.78-.16,b+.52)],'trim',at=(x,y,z-.32),depth=.20)
        if kind=='bastion':
            fin('battlement',[(-L*.9,.6),(-L*1.12,.6),(-L*1.12,1.55),(-L*.75,1.55)],'metal')
    w.bow_rpg_signature=kind


def add_riser(w,m):
    """Two slim mirrored fins around the arrow-rest grip, matching the reference.

    Only the upper fitting is authored here. The existing bow reflection makes
    its exact lower counterpart and the X-bow's two matching depth halves.
    """
    kind,reach,_,count=PROFILES[m['id']];idx=list(PROFILES).index(m['id'])
    x,y,z=8,11.75,4;L=1.1+reach*.64
    accent='rune' if magical(m) else 'gem' if m['gem'] else 'trim'
    def rib(name,xy,role='metal',width=.36,depth=.45,front=0):
        return bar(w,'b29_rpg_riser_'+name,[(x+a,y+b,z+front) for a,b in xy],width,depth,role,
                   bow_detail=True,rpg47_kind=kind,rpg47_riser=True,bow_attachment=[x,y,z])
    def fin(name,xy,role='metal',depth=.42,front=0):
        return plate(w,'b29_rpg_riser_'+name,[(x+a,y+b,z+front) for a,b in xy],depth,role,
                     bow_detail=True,rpg47_kind=kind,rpg47_riser=True,bow_attachment=[x,y,z])
    # Both roots overlap the existing straight grip; the outer point sweeps
    # toward the centre but stays above Y=9.45, leaving the Y=8 arrow lane clear.
    outline=[(.05,.04),(-L*.25,-.08),(-L*.59,-.91),(-L,-1.93),(-L*.47,-1.65),(-.02,-.91)]
    if kind in ('horn','flame','bolt'):
        rib('swept_fang',outline[:4],'metal',[.54,.59,.43,.12],[.60,.58,.43,.14])
        rib('fang_return',outline[3:]+[outline[0]],'trim',[.15,.28,.35,.45],.30)
        rib('fang_inlay',[(-.18,-.20),(-L*.54,-.99),(-L*.85,-1.68)],accent,.22,.14,-.34)
    elif kind in ('leaf','antler','plume','tide'):
        # Separate facets outline a narrow leaf, with a visibly open upper bay.
        fin('leaf_point',[(-.06,-.06),(-L*.58,-.78),(-L,-1.93),(-L*.40,-1.49)],'metal')
        rib('leaf_inner',[(-L,-1.93),(-L*.37,-1.61),(.04,-.94)],'trim',.25,.30)
        rib('leaf_vein',[(-.16,-.24),(-L*.45,-.99),(-L*.85,-1.78)],accent,.21,.15,-.29)
        if kind=='antler':rib('branch_tip',[(-L*.54,-1.02),(-L*.88,-.90),(-L*.94,-.64)],'wood',[.29,.22,.11],.25)
    elif kind=='geode':
        rib('crystal_cradle',outline+[outline[0]],'metal',.32,.48)
        fin('crystal_point',[(-.14,-.24),(-L*.53,-.76),(-L*.89,-1.76),(-L*.32,-1.33)],'glass' if m['gem'] else 'crystal_blade',.31,-.24)
        rib('crystal_facet',[(-.23,-.41),(-L*.51,-1.03),(-L*.76,-1.55)],accent,.19,.13,-.45)
    elif kind in ('crescent','astrolabe','sun'):
        arc=[(.02,0),(-L*.44,-.18),(-L*.78,-.87),(-L,-1.91),(-L*.44,-1.51),(-.02,-.96)]
        rib('moon_frame',arc,'trim',[.42,.42,.35,.12,.25,.31],.40)
        fin('moon_jewel',[(-.05,-.18),(-L*.30,-.51),(-L*.42,-1.02),(-.03,-.88)],'glass' if m['gem'] else accent,.32,-.20)
        if kind=='sun':rib('sun_ray',[(-L*.68,-.67),(-L*.91,-.46)],accent,[.25,.11],.22)
    else:
        rib('armoured_frame',outline+[outline[0]],'metal',.34,.44)
        # Material-specific stepped crest, lancet or rivet; no solid block fills
        # the bay between the fin and the grip.
        if kind in ('crown','shrine'):
            fin('royal_crest',[(-.11,.03),(-L*.52,-.28),(-L*.78,-1.03),(-L*.17,-.67)],'trim',.32)
            rib('royal_engraving',[(-.17,-.22),(-L*.41,-.55),(-L*.62,-1.03)],accent,.20,.13,-.28)
        else:
            rib('cross_inlay',[(-.10,-.23),(-L*.45,-.62),(-L*.70,-1.24)],accent,.23,.15,-.29)
            b=-.38-.06*(idx%3)
            fin('rivet',[(-.38,b),(-.68,b-.08),(-.58,b-.36),(-.28,b-.23)],'trim',.19,-.29)
