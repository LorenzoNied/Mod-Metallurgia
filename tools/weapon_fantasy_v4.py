"""V4 authored Minecraft fantasy weapon silhouettes.

V4 is a silhouette rebuild: thin hand-sized grips, long clean blades, real
bevelled edges, restrained material-specific geometry and readable profiles.
The old V3 helper performs pixel-aligned polygon triangulation and true rune cuts.
"""
import math
from weapon_fantasy_v3 import BY_ID, smooth, poly, ring, crescent, tassels
from weapon_mesh import ribbon, cone

def band(w,name,y,width=1.55,depth=1.05,role='trim',z=8):
    # Flush ferrule: never sticks out far enough to make the hand grip bulbous.
    w.c(name,8,y,width,.55,role,z=z,d=depth)

def grip(w,height=7,shaft=False):
    """Flat-sided Minecraft handle. The hand zone stays <= 1.45 x 1.15 px."""
    w.hilt=height
    w.c('grip_core',8,.2,1.25,height-.35,'obsidian',z=8,d=1.1)
    w.c('grip_wrap',8,.65,1.42,max(.5,height-1.0),'binding',z=8.08,d=1.16)
    # Narrow woven marks are inlaid on the front face, not raised into the palm.
    step=max(1.25,(height-1)/5)
    for i in range(1,5):
        y=.55+i*step
        if y<height-.35:
            w.c('grip_crossweave',8,y,.9,.24,'trim',z=7.38,d=.12,rot=0)
    band(w,'grip_pommel',.15,1.72,1.16,'engraved')
    band(w,'grip_ferrule',height-.55,1.78,1.22,'trim')
    # One tiny material-signature inlay sits below the palm, never on the grip.
    if w.arch in ('ritual','celestial','moon','solar'):
        w.diamond('pommel_inlay',8,-.25,.85,'gem' if w.m['gem'] else 'rune',z=7.25,d=.18)

def fuller(w,name,x,y,length,sgn=1,width=.42,role='engraved',z=7.14):
    # A shallow, fine pixel channel down the face. The raised shoulders remain visible.
    ribbon(w,name,[(x,y),(x,y+sgn*length)],width,role,.13,z)

def blade_outline(w,name,y,length,width,arch=None,kind='straight',sgn=1,depth=1.35):
    """Thin-edged full length blade with an authored shoulder and pointed tip."""
    arch=arch or w.arch
    n=max(12,int(length/2.2));left=[];right=[]
    curve={'forge':0,'relic':1.2,'citadel':.15,'dragon':-2.2,'moon':2.6,
           'winter':-.75,'tide':1.7,'storm':-1.2,'celestial':2.0,'solar':.55,'ritual':2.9}[arch]
    for i in range(n+1):
        t=i/n;xx=8+curve*t*t
        if kind=='katana': xx=8+curve*t*t
        if kind=='saber': xx=8+curve*(.28*t+.72*t*t)
        if kind=='wave': xx=8+curve*t*t+.42*math.sin(t*math.pi*2)
        taper=1-.56*t
        if kind in ('rapier','stiletto'):taper=1-.84*t
        if kind=='greatsword':taper=1-.40*t
        if kind=='leaf':taper=.68+.45*math.sin(math.pi*t*.82)-.16*t
        if kind=='dagger':taper=.96-.70*t
        if kind=='double':taper=1-.56*t
        # Mineral families alter the forged edge/profile, while keeping it clean.
        if arch=='dragon':taper*=1+.045*math.sin(t*math.pi*5)
        elif arch=='citadel':taper*=1-.08*int(t*4)
        elif arch=='winter':taper*=.94+.08*math.sin(t*math.pi*3)
        elif arch=='solar':taper*=1+.07*math.sin(t*math.pi)
        half=width*taper*.5
        left.append((xx-half,y+sgn*length*t));right.append((xx+half,y+sgn*length*t))
    tipx=8+curve+({'rapier':.28,'katana':.95,'leaf':.35,'greatsword':.35}.get(kind,.5))
    poly(w,name,left[:-1]+[(tipx,y+sgn*(length+1.25))]+right[-2::-1],
         'crystal_blade' if w.m['gem'] else 'blade',depth)
    return curve

def guard(w,y,span=7,kind='cross'):
    arch=w.arch
    # Short, elegant quillons. Their thin depth and short reach keep the grip clear.
    if kind=='katana':
        # Japanese tsuba: pierced oval iron plate, small seppa and a separate habaki.
        ring(w,'tsuba_sukashi',8,y,2.45,.72,'engraved',12,depth=.85)
        ring(w,'tsuba_inner',8,y,1.55,.48,'trim',8,depth=.62)
        band(w,'habaki',y+.65,2.25,.95,'engraved')
        if arch in ('ritual','relic'):w.c('tsuba_bridge',8,y,2.8,.35,'trim',z=7.2,d=.26)
        return
    if kind=='basket':
        ring(w,'rapier_guard_loop',8,y-1.7,3.15,.52,'engraved',12,depth=.65,start=22,end=338)
        ribbon(w,'rapier_guard_quillon',[(4.3,y),(6,y+.5),(8,y+.75),(10,y+.5),(11.7,y)],.62,'trim',.7,7)
        w.c('guard_grip_join',8,y-.45,2,.72,'engraved',z=7.35,d=.35)
        return
    # Subtle per-material crossguard end profile.
    cross=[(8-span/2,y),(8-span*.32,y-.24),(8-span*.18,y+.12),(8,y+.28),
           (8+span*.18,y+.12),(8+span*.32,y-.24),(8+span/2,y)]
    ribbon(w,'crossguard_swept',cross,.82,'trim',1.2,8)
    for s in (-1,1):
        if arch in ('dragon','winter'):
            pts=[(8+s*span*.32,y),(8+s*span*.44,y+.8),(8+s*span*.57,y+1.2)]
            ribbon(w,'guard_terminal',pts,.5,'engraved',.55,7.5)
        elif arch in ('moon','celestial'):
            w.diamond('guard_terminal',8+s*span*.5,y-.1,.8,'gem' if w.m['gem'] else 'trim',z=7.2,d=.22)
    # A single inset mineral at the blade shoulder, away from the palm.
    if w.epic or w.m['gem']:
        w.diamond('guard_signet',8,y+.2,1.15,'gem' if w.m['gem'] else 'rune',z=6.9,d=.3)

def sword(w):
    k=w.kind;arch=w.arch;small=k in ('dagger','stiletto','throwing_knife')
    two=k=='double_blade'
    h={'greatsword':10.5,'longsword':7.3,'rapier':7.0,'double_blade':8.5,
       'dagger':4.1,'stiletto':4.0,'throwing_knife':2.2}[k]
    grip(w,h)
    width={'greatsword':7.5,'longsword':4.55,'rapier':1.45,'double_blade':4.1,
           'dagger':3.0,'stiletto':1.65,'throwing_knife':2.1}[k]
    length={'greatsword':40,'longsword':35,'rapier':34,'double_blade':25,
            'dagger':14,'stiletto':16,'throwing_knife':14}[k]
    if k=='rapier':guard(w,h-1,6.5,'basket')
    elif k=='throwing_knife':pass
    else:guard(w,h-1,8.5 if k=='greatsword' else 7.3)
    style={'katana':'katana','rapier':'rapier'}.get(k,'greatsword' if k=='greatsword' else 'double' if two else 'stiletto' if k=='stiletto' else 'dagger' if small else 'saber' if arch in ('dragon','moon','tide','ritual') else 'straight')
    blade_outline(w,k+'_v4_blade',h+1,length,width,kind=style,depth=1.35 if k!='greatsword' else 1.75)
    if k not in ('throwing_knife','stiletto'):
        # Long fuller exposes the distinction between blade stock and fine cutting edges.
        groove_len=length*(.68 if k=='rapier' else .58 if k in ('dagger','double_blade') else .71)
        fuller(w,'central_fuller',8,h+3,groove_len,width=.38 if width<2 else .55,
               role='rune' if arch in ('storm','celestial') else 'engraved')
        if k in ('longsword','greatsword') and width>4:
            for s in (-1,1):fuller(w,'blade_shoulder_inlay',8+s*width*.22,h+5,length*.55,sgn=1,width=.20,role='trim',z=7.08)
    if two:
        blade_outline(w,'reverse_v4_blade',-1.5,length*.74,width,kind='double',sgn=-1,depth=1.3)
        fuller(w,'reverse_fuller',8,-3,length*.51,sgn=-1,width=.46)
        guard(w,0,8)
    # Small isolated mineral facets; keep the edge and pommel readable.
    if w.m['gem'] and k not in ('throwing_knife','stiletto'):
        w.diamond('shoulder_crystal',8,h+2.1,1.2,'gem',z=6.7,d=.28)
    w.v2_role='v4_'+k+'_'+arch

def katana(w):
    # Japanese tachi/nodachi proportions: long curved single edge, slim tsuka and sukashi tsuba.
    w.hilt=9.2;grip(w,w.hilt)
    arch=w.arch;v=w.variant
    length=36+min(4,max(0,w.m['rank']-3)*.55)+w.m['length']*.9
    width=3.6*(.93+w.m['width']*.07)
    guard(w,8.0,5.1,'katana')
    bend=blade_outline(w,'katana_hamon_blade',9.1,length,width,kind='katana',depth=1.55)
    # Shinogi ridge and a very narrow hamon on the single cutting side.
    fuller(w,'katana_shinogi',8+bend*.24,11,length*.72,width=.54,role='metal',z=8.45)
    ribbon(w,'katana_hamon',[(8+width*.31,13),(8+bend*.48+width*.2,20+length*.48),
                             (8+bend*.79+width*.1,16+length*.83)],.42,
           'ivory' if arch=='winter' else 'rune' if arch in ('storm','moon') else 'trim',.18,7.15)
    # Material-specific Japanese detail: no oversized western crossguards or horns.
    if arch in ('ritual','relic'):
        tassels(w,8,5,False)
        w.c('menuki_inlay',8,4,1.15,1.9,'gem' if w.m['gem'] else 'trim',z=7.36,d=.16,rot=45)
    elif arch=='dragon':
        for i in range(2):
            y=14+i*7;w.c('dragon_scale_inlay',8-width*.34,y,.7,1.15,'obsidian',z=7.25,d=.22,rot=45)
    elif arch=='moon':
        for y in (20,29):w.diamond('moon_katana_mark',8-width*.31+bend*((y-9)/length)**2,y,.7,'rune',z=7.2,d=.18)
    elif arch=='winter':
        for y in (19,28):poly(w,'ice_katana_chip',[(8+width*.43,y),(8+width*.43+1,y+1.8),(8+width*.33,y+1)],'crystal_blade',.5,holes=False)
    w.v2_role='v4_katana_'+arch

def scythe(w):
    """War scythe: long slender haft and one continuous, sharpened crescent blade."""
    arch=w.arch;grip(w,28,True);h=32
    w.c('scythe_haft',8,24,1.4,12,'metal',z=8,d=1.25)
    ribbon(w,'scythe_shaft',[(8,10),(8,22),(8,h+1)],1.45,'metal',1.15,8)
    # Plain flush collar at the socket; no oversized ring hiding the working grip.
    band(w,'scythe_socket',h-1,2.2,1.55,'engraved')
    # Blade reaches out and forward, then narrows continuously to a needle point.
    # Material language alters curvature, spine and shoulder, never the basic read.
    reach={'forge':25,'relic':24,'citadel':27,'dragon':29,'moon':26,'winter':23,
           'tide':25,'storm':28,'celestial':24,'solar':25,'ritual':23}[arch]
    rise={'forge':8,'relic':9,'citadel':6,'dragon':10,'moon':11,'winter':9,
          'tide':8,'storm':7,'celestial':12,'solar':10,'ritual':7}[arch]
    # Root, convex back/spine, sharp terminal point, and concave inner cutting edge.
    spine=[(8,h-1),(6,h+2),(2,h+4.2),(-4,h+6.2),(-11,h+7),(-18,h+6.8),(-reach+5,h+4.2)]
    tip=(-reach,h+3.8)
    inner=[(-reach+1.8,h+3.45),(-reach+7,h+2.5),(-reach+14,h+1.4),
           (-11,h+.8),(-5,h-.7),(1,h-1.7),(7,h-2)]
    if arch=='citadel':
        spine=[(8,h-1),(5,h+2),(0,h+4.5),(-7,h+6.8),(-16,h+7),(-22,h+5.8),(-reach+5,h+4.2)]
        tip=(-reach,h+3.8);inner=[(-reach+1.8,h+3.45),(-reach+7,h+2.5),(-reach+14,h+1.4),(-13,h+.8),(-7,h-.4),(.5,h-1.6),(7,h-2)]
    if arch=='winter':tip=(-reach+1.4,h+4.0)
    if arch=='storm':inner=[(x,y+.28*math.sin(i*math.pi/2)) for i,(x,y) in enumerate(inner)]
    # Interpolate the two long arcs independently, keeping a sharp terminal point.
    outer_curve=smooth(spine,3);inner_curve=smooth(inner,3)
    blade_pts=outer_curve[:-1]+[tip]+inner_curve
    poly(w,'reaper_main_blade',blade_pts,'crystal_blade' if w.m['gem'] else 'blade',1.18)
    # Fine midrib divides the blade stock. It follows the changing crescent instead
    # of running as a blunt straight bar across the face.
    inner_forward=inner_curve[::-1]
    centerline=[((a[0]+b[0])*.5,(a[1]+b[1])*.5) for a,b in zip(outer_curve,inner_forward)]
    ribbon(w,'scythe_center_fuller',centerline[1:-1],.34,'engraved',.12,7.14)
    ribbon(w,'scythe_spine',outer_curve[:-1],.50,'metal',.24,7.05)
    # Fine continuous edge stripe follows the inward arc, emphasizing the bevel.
    ribbon(w,'scythe_cutting_edge',[tip,*inner_curve[:12]],.33,'ivory' if arch=='winter' else 'rune' if arch=='storm' else 'trim',.10,7.12)
    if arch in ('dragon','winter'):
        # One back-side tooth/prism at the heel. The cutting edge stays smooth.
        poly(w,'scythe_back_hook',[(1,h+5),(-1,h+8),(-3,h+4)],'obsidian' if arch=='dragon' else 'crystal_blade',.8,holes=False)
    elif arch in ('celestial','solar'):
        w.diamond('scythe_heel_gem',3,h+3,1.25,'gem' if w.m['gem'] else 'rune',z=6.85,d=.25)
    elif arch=='ritual':
        w.c('scythe_kanji_plate',4,h+2.1,1.8,2.1,'engraved',z=7.22,d=.25,rot=45)
    # Lower butt cap is flush and the pole remains hand-sized.
    w.c('haft_butt_cap',8,9.7,1.75,.75,'trim',z=8,d=1.35)
    w.v2_role='v4_reaper_'+arch

def bow(w):
    """One recurved longbow silhouette. Draw stages flex the limbs and pull the nock."""
    arch=w.arch;p=max(0,(w.draw-1)/7);grip(w,6.5)
    top=25;bottom=-13
    # True recurve: each end returns slightly toward the archer, with a clear central grip.
    base=[(8,5),(5.0,7.4),(2.0,11.2),(1.4,15.8),(3.2,20.7),(6.8,25),(11.4,30)]
    def limb(sign):
        pts=[]
        for x,y in base:
            yy=5+(y-5)*sign
            f=(abs(y-5)/25)**1.6
            xx=x+p*(4.5*f)
            yy=yy-sign*(p*2.6*f)
            pts.append((xx,yy))
        # mirror around grip center x=8; the opposite limb has matching natural flex.
        return smooth(pts,3)
    upper=limb(1);lower=limb(-1)
    role='crystal_blade' if w.m['gem'] else 'metal'
    for index,pts in enumerate((upper,lower)):
        n=len(pts)-1
        widths=[2.35-.95*i/n for i in range(n)]
        if arch in ('citadel','dragon'):widths=[v+.24 for v in widths]
        ribbon(w,'upper_limb' if index==0 else 'lower_limb',pts,widths,role,1.35,8)
        # One inset filament follows the inner edge; accessory pieces stay outside the palm.
        inlay=[(x-.6,y) for x,y in pts[1:-1]]
        ribbon(w,'bow_limb_inlay',inlay,.38,'trim',.16,7.25)
        if arch in ('winter','celestial','solar'):
            offset=-1.7 if index==0 else 1.7
            ribbon(w,'bow_split_limb',[(x+offset,y) for x,y in pts[2:-1]],.55,
                   'ivory' if arch=='celestial' else 'glass' if arch=='winter' else 'rune',.55,6.8)
    # Small riser profile. The grip itself remains straight and nearly square.
    w.c('bow_riser',8,-.2,2.15,7.4,'binding',z=8,d=1.45)
    w.c('bow_riser_cap',8,5.8,2.55,.7,'engraved',z=8,d=1.55)
    if w.m['gem']:
        w.diamond('bow_riser_crystal',8,3.4,1.6,'gem',z=7.1,d=.35,moving=True)
    t0=upper[-1];t1=lower[-1];nx=(t0[0]+t1[0])*.5+7.4*p;ny=5.0
    string=[t1,(nx,ny),t0] if w.draw else [t1,t0]
    ribbon(w,'bow_string',string,.25,'rune' if w.epic else 'ivory',.25,6.15)
    if w.draw:
        w.c('nocked_arrow_shaft',nx-11.5,ny-.23,23,.46,'wood',z=6.05,d=.45)
        poly(w,'nocked_arrowhead',[(nx-22.5,ny-.8),(nx-26.2,ny),(nx-22.5,ny+.8)],'blade',.55,z=6.05,holes=False)
        for side in (-1,1):poly(w,'nocked_fletching',[(nx-1,ny),(nx-4.5,ny+side*1.5),(nx-5,ny+side*.6)],'ivory',.28,z=6.05,holes=False)
    w.hilt=6.5
    w.v2_role='v4_greatbow_'+arch

def polearm(w):
    k=w.kind;arch=w.arch
    if k=='lance':h=20
    elif k=='pike':h=24
    elif k=='trident':h=19
    else:h=18
    grip(w,h,True);y=h+1
    if k in ('lance','pike'):
        length=21 if k=='lance' else 22
        radius=2.5 if k=='lance' else 1.45
        cone(w,'lance_point' if k=='lance' else 'pike_point',8,y,length,radius,
             'crystal_blade' if w.m['gem'] else 'blade',10)
        if k=='lance':
            # Slim disk vamplate with a central through-bore, not a hand-sized ring.
            w.c('lance_vamplate',8,h-1,7.2,1.1,'engraved',z=8,d=1.2)
            w.diamond('lance_signet',8,h-.2,.8,'gem' if w.m['gem'] else 'rune',z=7.25,d=.2)
        else:
            for s in (-1,1):w.c('pike_wing',8+s*2.2,y+2,1,2.2,'trim',z=8,d=.8,rot=s*22.5)
    elif k=='glaive':
        pts=[(7,y),(5,y+4),(3.4,y+11),(4.3,y+19),(7.5,y+24),(10.8,y+20),(12.4,y+13),(10.5,y+6),(8.8,y)]
        if arch in ('dragon','storm'):pts=[(8,y),(5,y+7),(3,y+16),(6,y+25),(11,y+22),(10,y+13),(12,y+6),(9,y)]
        poly(w,'glaive_leaf_blade',pts,'crystal_blade' if w.m['gem'] else 'blade',1.35)
        fuller(w,'glaive_center_fuller',8,y+2,18,width=.42,role='engraved')
        ribbon(w,'glaive_cutting_edge',[(5,y+4),(3.4,y+11),(4.3,y+19),(7.5,y+24)],.42,'trim',.12,7.1)
    elif k=='halberd':
        # Purposeful three-part head: long top spike, inward concave axe blade and rear beak.
        poly(w,'halberd_top_blade',[(7,y),(6,y+5),(8,y+19),(10,y+5),(9,y)],'blade',1.25)
        poly(w,'halberd_crescent_blade',[(8,y+5),(4,y+9),(-2,y+10),(-8,y+7),(-11,y+1),(-7,y+3),(-3,y+4),(2,y+3),(6,y+2)],'blade',1.45)
        fuller(w,'halberd_fuller',2,y+6,5,width=.28)
        poly(w,'halberd_rear_beak',[(8,y+5),(13,y+6),(17,y+3),(12,y+9),(9,y+8)],'trim',.9,holes=False)
    elif k=='trident':
        w.c('trident_neck',8,y-2,2.4,4,'engraved',d=1.2)
        ribbon(w,'trident_crossbar',[(2,y+1),(4,y),(12,y),(14,y+1)],.8,'trim',1.05,8)
        for s in (-1,0,1):
            x=8+s*4.8;ln=17 if s==0 else 12
            wid=1.7 if s==0 else 1.35
            poly(w,'trident_prong',[(x-wid,y),(x-wid*.65,y+ln*.58),(x,y+ln),(x+wid*.65,y+ln*.58),(x+wid,y)],
                 'crystal_blade' if w.m['gem'] else 'blade',1.15)
        if arch in ('tide','moon'):ring(w,'trident_mid_seal',8,y+2,1.3,.42,'rune',8,depth=.45)
    if arch in ('ritual','relic') and k in ('glaive','halberd'):tassels(w,8,y,False)
    w.v2_role='v4_'+k+'_'+arch

def axe(w):
    arch=w.arch;small=w.kind=='throwing_axe';h=7 if small else 22;y=9 if small else 25
    grip(w,h,True);scale=.62 if small else 1.0
    # A forged axe cheek with a concave socket and long convex cutting edge.
    side=-1;reach=(11 if small else 15)*scale
    pts=[(8,y-5*scale),(8+side*5*scale,y-7*scale),(8+side*reach,y-5*scale),
         (8+side*(reach+1)*scale,y+1*scale),(8+side*(reach-2)*scale,y+8*scale),
         (8+side*8*scale,y+5*scale),(8+side*3*scale,y+3*scale)]
    if arch in ('dragon','moon','tide','storm'):pts[2]=(8+side*(reach+2)*scale,y-2*scale)
    if arch=='citadel':pts[2]=(8+side*(reach-1)*scale,y-3*scale)
    poly(w,'axe_head_blade',pts,'crystal_blade' if w.m['gem'] else 'blade',1.55)
    # Concave forged heel and socket; blade edge stays one clean arc.
    w.c('axe_socket',8,y-2.5*scale,3.2,7*scale,'engraved',d=1.7)
    fuller(w,'axe_cheek_fuller',8+side*2.7*scale,y-1*scale,4*scale,width=.26,role='trim')
    if not small and arch in ('dragon','citadel','solar'):
        pts2=[(8,y-6),(8+reach*.8,y-7),(8+reach*1.05,y-2),(8+reach*.8,y+5),(8,y+4)]
        poly(w,'axe_reverse_cheek',pts2,'metal',1.1,holes=False)
    if arch in ('solar','celestial'):
        w.diamond('axe_heel_gem',8,y+1,1.25,'gem' if w.m['gem'] else 'rune',z=6.8,d=.25)
    w.v2_role='v4_'+w.kind+'_'+arch

def hammer(w):
    arch=w.arch;thunder=w.kind=='thunder_hammer';h=24 if thunder else 21
    grip(w,h,True);y=24 if thunder else 22
    span=17 if thunder else 14;head_h=9 if thunder else 8
    # Big, simple mass and broad metal faces sell the weight; small style details add identity.
    w.c('hammer_head_core',8,y,span-2,head_h-1,'obsidian' if arch=='dragon' else 'engraved',z=8,d=6.2 if thunder else 5.2)
    for s in (-1,1):
        w.c('hammer_striking_face',8+s*(span-2)/2,y-1,(2.2 if thunder else 1.8),head_h+1,'trim',z=8,d=6.3 if thunder else 5.4)
    w.c('hammer_crown_band',8,y+head_h*.5,span-1,.75,'metal',z=4.9,d=.32)
    if thunder:
        # Open window through the head, centered around a suspended mineral core.
        w.c('hammer_window_top',8,y+head_h*.34,span-4,1.3,'engraved',z=5.1,d=1.0)
        w.c('hammer_window_bottom',8,y-head_h*.34,span-4,1.3,'engraved',z=5.1,d=1.0)
        for s in (-1,1):w.c('hammer_window_post',8+s*(span-5)/2,y,1.3,head_h*.52,'metal',z=5.1,d=1.0)
        w.diamond('suspended_hammer_crystal',8,y,4.1,'glass' if w.m['gem'] else 'gem',z=5.7,d=1.1,moving=True)
    else:
        w.diamond('hammer_signet',8,y,2.5,'gem' if w.m['gem'] else 'rune',z=5.1,d=.7)
    if arch in ('dragon','winter'):
        for s in (-1,1):
            poly(w,'hammer_top_horn',[(8+s*4,y+head_h*.43),(8+s*7,y+head_h*.95),(8+s*2.3,y+head_h*.55)],'obsidian' if arch=='dragon' else 'crystal_blade',1.25,holes=False)
    elif arch=='citadel':
        w.c('hammer_buttress',8,y-head_h*.45,span+2,1.0,'metal',z=8,d=1.2)
    elif arch in ('solar','celestial'):
        ring(w,'hammer_sun_mark',8,y,2.35,.48,'trim',8,depth=.5)
    w.v2_role='v4_'+w.kind+'_'+arch

def mace(w):
    arch=w.arch;flail=w.kind=='flail';h=18
    grip(w,h,True)
    if flail:
        # Five thin hollow chain links, alternating face orientation.
        for i in range(6):
            x=8+(i%2)*.55;y=21-i*1.35
            ring(w,'flail_chain_link',x,y,1.05,.30,'trim',8,depth=.34)
            if i%2:
                # Rotate the most recently authored ring mesh to its edge-on plane.
                from weapon_fantasy_v3 import turn_mesh
                turn_mesh(w.meshes[-1],x,90)
        hx,hy=11,13;radius=5.7
    else:hx,hy,radius=8,23,5.5
    # Compact core with six distinct forged flanges; true radial volume but no huge spikes.
    w.c('mace_core',hx,hy-radius*.68,radius*1.0,radius*1.36,'obsidian' if arch=='dragon' else 'metal',d=4.3)
    count={'forge':6,'relic':5,'citadel':8,'dragon':4,'moon':5,'winter':6,'tide':5,'storm':6,'celestial':5,'solar':8,'ritual':5}[arch]
    for i in range(count):
        s=i*360/count
        angle=math.radians(s);cx=hx+math.cos(angle)*radius*.65;cy=hy+math.sin(angle)*radius*.65
        poly(w,'mace_forged_flange',[(cx-1,cy-2),(cx+1,cy-2.6),(cx+2.2,cy),(cx+1,cy+2.6),(cx-1,cy+2)],
             'crystal_blade' if w.m['gem'] else 'blade',.72,holes=False)
        from weapon_fantasy_v3 import turn_mesh
        turn_mesh(w.meshes[-1],hx,s)
    if arch in ('moon','celestial','solar'):
        ring(w,'mace_open_halo',hx,hy,radius+1,.42,'trim',10,depth=.48)
    if w.epic:w.diamond('mace_signet',hx,hy,1.1,'rune',z=5.0,d=.22)
    w.v2_role='v4_'+w.kind+'_'+arch

def bow_geometry(w): return bow(w)

def crossbow(w):
    arch=w.arch;p=max(0,(w.draw-1)/2);w.hilt=6
    w.c('crossbow_stock',8,.7,2.15,17,'binding',d=1.55)
    w.c('crossbow_stock_end',8,.2,2.55,1.0,'engraved',d=1.7)
    w.c('crossbow_rail',8,4,1.0,17,'metal',z=6.6,d=.75)
    w.c('crossbow_trigger_guard',8,2.5,4.0,1.15,'trim',z=9.35,d=1.1)
    for side in (-1,1):
        pts=[(8,14),(8+side*4.2,16.5-p),(8+side*10.2,16-p*1.5),(8+side*13,12.5-p*2)]
        pts=smooth(pts,3)
        ribbon(w,'crossbow_prod',pts,[2.2-1.0*i/(len(pts)-2) for i in range(len(pts)-1)],
               'crystal_blade' if w.m['gem'] else 'metal',1.55,8)
        ribbon(w,'crossbow_cable',[pts[-1],(8,12-p*5)],.27,'ivory',.25,6.1)
    w.c('crossbow_limb_center',8,14,2.5,2,'engraved',z=7.25,d=.45)
    if 'arrow' in w.kind or 'firework' in w.kind:
        w.c('crossbow_bolt',8,7,.55,17,'wood',z=5.8,d=.45)
        poly(w,'crossbow_bolt_head',[(8,24),(7.2,21),(8,20),(8.8,21)],'blade',.5,z=5.8,holes=False)
    if arch in ('solar','celestial'):w.diamond('crossbow_cocking_signet',8,12,1.2,'gem' if w.m['gem'] else 'rune',z=6.3,d=.3)
    w.v2_role='v4_'+w.kind+'_'+arch

def chakram(w):
    # Thin ring with separated hooked sectors leaves a real opening and a crisp outer edge.
    ring(w,'chakram_core',8,8,6.1,.85,'engraved',16,depth=1.05)
    count={'forge':8,'relic':6,'citadel':8,'dragon':4,'moon':6,'winter':8,'tide':5,'storm':6,'celestial':8,'solar':8,'ritual':6}[w.arch]
    for i in range(count):
        a=math.tau*i/count;cx=8+math.cos(a)*5.7;cy=8+math.sin(a)*5.7
        dx=math.cos(a);dy=math.sin(a);tx=-dy;ty=dx
        pts=[(cx+tx*.9,cy+ty*.9),(cx+dx*2.2+tx*.55,cy+dy*2.2+ty*.55),
             (cx+dx*2.8,cy+dy*2.8),(cx+dx*1.3-tx*.9,cy+dy*1.3-ty*.9)]
        poly(w,'chakram_hooked_edge',pts,'crystal_blade' if w.m['gem'] else 'blade',.8,holes=False)
    w.c('chakram_hand_window',8,.2,1.65,4,'binding',z=7,d=.9)

def claws(w):
    grip(w,5.5)
    w.c('claw_palm_plate',8,4.1,6.2,2.0,'engraved',z=8,d=2.0)
    for i,off in enumerate((-2.6,0,2.6)):
        length=(12.5 if i==1 else 10.4)*(1+.04*(w.variant%3))
        x=8+off
        pts=[(x-.7,5.3),(x-1.0,8),(x-.4,8+length*.62),(x+1.1,8+length),
             (x+.45,8+length*.54),(x+.8,7.2)]
        poly(w,'claw_talon_'+str(i),pts,'crystal_blade' if w.m['gem'] else 'blade',.92)
    if w.m['gem']:w.diamond('claw_palm_gem',8,4.6,1,'gem',z=6.8,d=.25)

def anchor(w):
    grip(w,22,True);y=26
    w.c('anchor_shank',8,y-12,2.2,15,'metal',d=2.0)
    ring(w,'anchor_eye',8,y+5,2.5,.6,'engraved',10,depth=.8)
    ribbon(w,'anchor_stock',[(1,y+1),(8,y),(15,y+1)],1.25,'engraved',1.4,8)
    for s in (-1,1):
        pts=[(8,y-10),(8+s*6,y-8),(8+s*11,y-2),(8+s*9,y+3),
             (8+s*8,y),(8+s*4,y-3)]
        poly(w,'anchor_fluke',pts,'crystal_blade' if w.m['gem'] else 'blade',1.65)
        fuller(w,'anchor_fluke_groove',8+s*4,y-6,5,sgn=-1 if s>0 else 1,width=.25)

def scepter(w):
    grip(w,25,True);y=30
    w.c('scepter_neck',8,y-5,2.2,7,'engraved',d=1.8)
    arch=w.arch
    # Each ore language chooses a distinct open head: crystal seat, crescent, or split crown.
    if arch in ('moon','solar','celestial','winter'):
        ring(w,'scepter_open_crown',8,y+3,5.0,.8,'trim',10,depth=1.0,start=22,end=338)
        w.diamond('scepter_floating_crystal',8,y+3,3.5,'glass' if w.m['gem'] else 'gem',z=6.3,d=1.0,moving=True)
    else:
        for s in (-1,1):
            pts=[(8+s*1.2,y),(8+s*2.4,y+4),(8+s*4.6,y+7),(8+s*5.1,y+10),(8+s*1.8,y+8)]
            poly(w,'scepter_crown_tine',pts,'obsidian' if arch=='dragon' else 'engraved',1.25,holes=False)
        w.diamond('scepter_crown_core',8,y+5,3.2,'gem' if w.m['gem'] else 'rune',z=6.7,d=1.0,moving=True)
    if arch=='ritual':tassels(w,8,y-3,False)

def arrow(w):
    w.hilt=2
    w.c('arrow_shaft',8,0,.72,21,'wood',d=.68)
    for side in (-1,1):
        poly(w,'arrow_fletching',[(8,2),(8+side*2.8,3.3),(8+side*2.2,7),(8,5.2)],'ivory',.3,holes=False)
    width=2.0*(.9+w.m['width']*.1)
    poly(w,'arrowhead',[(8-width*.5,20),(8-width*.45,23),(8,26),(8+width*.45,23),(8+width*.5,20)],
         'crystal_blade' if w.m['gem'] else 'blade',.8)
    if w.m['gem']:w.diamond('arrowhead_gem',8,22,0.75,'gem',z=7.1,d=.16)

def miscellaneous(w):
    k=w.kind
    if k=='anchor':anchor(w)
    elif k=='scepter':scepter(w)
    elif k=='chakram':chakram(w)
    elif k=='claws':claws(w)
    elif k=='arrow':arrow(w)
    else:return False
    return True

def build(w):
    if w.kind=='shield':return False
    w.arch,w.variant=BY_ID[w.m['id']];w.m['weapon_language']=w.arch
    k=w.kind
    if k=='katana':katana(w)
    elif k in ('longsword','rapier','greatsword','dagger','stiletto','throwing_knife','double_blade'):sword(w)
    elif k=='bow':bow(w)
    elif k=='scythe':scythe(w)
    elif k in ('pike','halberd','glaive','lance','trident'):polearm(w)
    elif k in ('war_axe','throwing_axe'):axe(w)
    elif k in ('warhammer','thunder_hammer'):hammer(w)
    elif k in ('flanged_mace','flail'):mace(w)
    elif k.startswith('crossbow'):crossbow(w)
    elif not miscellaneous(w):raise ValueError('Unsupported V4 weapon: '+k)
    # All ore distinctions are authored in the profile, relief and inlay; no oversized
    # collars or wings encroach on the player's palm.
    return True
