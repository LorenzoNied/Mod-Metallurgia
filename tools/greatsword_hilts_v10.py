"""Material-authored greatsword hilts and attached blade-root ornaments.

All geometry uses square strokes or flat voxel plates. The upper grip is kept
clear; decorative braces sit at the lower end, away from the vanilla hand anchor.
"""
import math

# theme, guard family, span, rise, terminal, pommel, wrap, blade-root ornament
# Span and rise are authored per material, not derived from rarity or palette.
HILTS = {
 'tin':('Rebites da forja','straight',9,0,'rivet','square','bands',None),
 'lead':('Contrapesos','fortress',12,1,'weight','block','double',None),
 'zinc':('Forquilha galvanizada','fork',10,2,'notch','fork','stitch',None),
 'silver':('Caçador lunar','crescent',12,3,'moon','crescent','chevron',None),
 'nickel':('Engrenagem acetinada','frame',11,1.5,'rivet','cage','ladder',None),
 'cobalt':('Falcão azul','wing',14,-3,'feather','wing','diagonal',None),
 'titanium':('Aletas leves','fork',13,3,'blade','fork','rail',None),
 'platinum':('Coroa de platina','crown',13,2.5,'jewel','crown','diamond',None),
 'brasanium':('Mandíbula em brasa','talon',18,4,'fang','fang','embers','claws'),
 'umbralium':('Lua velada','crescent',16,4.5,'moon','crescent','chevron','crescent'),
 'tungsten':('Bastião de cerco','fortress',20,1.5,'weight','block','double',None),
 'astralium':('Astrolábio de cometa','star',20,3.5,'star','star','stars','constellation'),
 'chromium':('Arcos cromados','frame',12,2.5,'blade','cage','rail',None),
 'bismuth':('Terraços iridescentes','stairs',14,3,'step','steps','terrace',None),
 'orichalcum':('Marés antigas','tide',17,3.5,'fin','anchor','wave','fins'),
 'mithril':('Penas da geada','wing',16,-3.5,'feather','wing','frost','feathers'),
 'adamantite':('Dentes do dragão','talon',19,3.5,'fang','fang','chevron','claws'),
 'luminium':('Broto luminoso','roots',15,3.5,'leaf','seed','vine','roots'),
 'ignite':('Cratera de obsidiana','talon',21,5,'ember','crown','embers','flame'),
 'glacite':('Presas de gelo','ice',19,4.5,'prism','fork','frost','prisms'),
 'umbrite':('Garras do eclipse','crescent',19,5,'fang','crescent','broken','crescent'),
 'solarite':('Coroa da aurora','sun',18,3.5,'sun','sun','sun','rays'),
 'fulgurite':('Raio condutor','lightning',17,4.5,'bolt','bolt','lightning','circuit'),
 'abyssite':('Barbatanas abissais','tide',20,4,'fin','anchor','wave','fins'),
 'resolvite':('Portão da vontade','fortress',19,3,'shield','shield','ladder',None),
 'couragite':('Leão alado','wing',19,-2.5,'claw','shield','chevron',None),
 'furorite':('Presas da fúria','talon',22,4.5,'fang','fang','embers','claws'),
 'esperite':('Raízes da esperança','roots',18,4,'leaf','seed','vine','roots'),
 'gold':('Sol cerimonial','sun',13,2,'sun','sun','sun',None),
 'copper':('Folha rebitada','leaf',11,2,'leaf','seed','stitch',None),
 'iron':('Cruz do ferreiro','straight',10,0,'cap','square','bands',None),
 'bronze':('Volutas antigas','tide',13,2.5,'rivet','anchor','wave',None),
 'brass':('Janelas de latão','frame',12.5,1.5,'jewel','cage','ladder',None),
 'electrum':('Duas luzes','sun',14,3,'jewel','sun','double',None),
 'steel':('Asas do cavaleiro','wing',14.5,-2,'blade','shield','diagonal',None),
 'nickel_steel':('Ombros blindados','fortress',16,2,'plate','block','rail',None),
 'tungsten_carbide':('Monólito de cerco','stairs',23,3.5,'weight','steps','terrace',None),
 'aurorite':('Estrela da aurora','star',22,4.5,'star','star','stars','constellation'),
 'stainless_steel':('Pontes polidas','straight',12,1,'blade','fork','stitch',None),
 'damascus_steel':('Falcão de aço dobrado','wing',15,-3,'feather','wing','folded',None),
 'vaporite':('Duas estações','duality',21,4,'prism','fork','duality','duality'),
 'eclipsite':('Sol e sombra','eclipse',22,5,'moon','sun','duality','crescent'),
 'tempestite':('Crista da tormenta','lightning',22,5.5,'bolt','bolt','lightning','circuit'),
 'jade':('Ramos de jade','leaf',14,3,'leaf','seed','vine','roots'),
 'ruby':('Coração real','crown',16,3.5,'jewel','crown','diamond',None),
 'sapphire':('Três marés','tide',16,4,'fin','anchor','wave','fins'),
 'topaz':('Asas de âmbar','wing',15.5,-2.5,'jewel','wing','diamond',None),
 'emerald':('Raízes dos terraços','roots',17,4.5,'leaf','steps','vine','roots'),
 'amethyst':('Coroa do geodo','crystal',16,4,'prism','crown','diamond',None),
 'quartz':('Prismas leitosos','crystal',14,3,'prism','fork','rail',None),
 'ethereal_crystal':('Asas do serafim','wing',23,-4,'feather','star','stars','feathers'),
 'blood_crystal':('Coração dracônico','talon',24,5.5,'fang','fang','embers','claws'),
 'void_crystal':('Órbita fraturada','crescent',21,5.5,'moon','crescent','broken','fractures'),
 'solar_crystal':('Regalia imperial','sun',20,4.5,'sun','sun','sun','rays'),
 'glacial_crystal':('Coroa dracônica de gelo','ice',23,5.5,'prism','fork','frost','prisms'),
 'spirit_crystal':('Portal e raízes espirituais','torii',22,3.5,'talisman','cage','spirit','roots'),
}

def build_grip(w,h,profile=None):
    """A thin grip with an individual lower brace and a small voxel pommel."""
    from weapon_fantasy_v5 import voxel
    theme,kind,span,rise,terminal,pommel,wrap,graft=profile or HILTS[w.m['id']]
    idx=list(HILTS).index(w.m['id'])
    gw=[1.15,1.25,1.2,1.1][idx%4];gd=.9 if kind in ('fork','wing','crescent') else 1
    w.c('g9_grip',8,0,gw,h-.65,'binding',d=gd)
    w.boxes[-1]['hilt_spec']={'wrap':wrap,'index':idx,'theme':theme}
    w.c('g9_ferrule',8,h-.9,1.6,.65,'trim',d=1.25)
    # These thin bands sit well below the palm, including on the shortest hilt.
    for j in range(1+idx%2):
        w.c('g9_v10_lower_brace',8,.6+j*(.65+idx%3*.25),gw+.18,.25,'trim',d=gd+.14)
    w.c('g9_v10_pommel_tang',8,-1,.65,1.3,'metal',d=1.1)
    silhouettes={
     'square':[(-1,0),(-1,-1),(1,-1),(1,0)],
     'block':[(-1.3,.2),(-1.3,-1.4),(1.3,-1.4),(1.3,.2)],
     'fork':[(-.9,.3),(-1.2,-1.5),(-.4,-1.5),(0,-.7),(.4,-1.5),(1.2,-1.5),(.9,.3)],
     'crescent':[(-.7,.2),(-1.5,-.4),(-1,-1.6),(.5,-1.6),(1.5,-.5),(.7,-.8),(-.4,-.8),(-.7,-.2),(.7,.2)],
     'cage':[(-1,.3),(-1.2,-1.4),(1.2,-1.4),(1,.3)],
     'wing':[(-.6,.2),(-1.6,-.2),(-1,-1.2),(0,-1.7),(1,-1.2),(1.6,-.2),(.6,.2)],
     'crown':[(-.7,.3),(-1.5,-.4),(-1.2,-1.6),(-.5,-1),(0,-1.8),(.5,-1),(1.2,-1.6),(1.5,-.4),(.7,.3)],
     'fang':[(-.6,.2),(-1.3,-.3),(-.8,-1.2),(0,-2),(.9,-1),(.6,-.6),(1.3,-.3),(.6,.2)],
     'star':[(-.6,.2),(-1.5,-.4),(-.7,-.8),(0,-1.8),(.7,-.8),(1.5,-.4),(.6,.2)],
     'steps':[(-.7,.2),(-1.3,-.2),(-1.3,-.7),(-.8,-.7),(-.8,-1.4),(.8,-1.4),(.8,-.7),(1.3,-.7),(1.3,-.2),(.7,.2)],
     'seed':[(-.6,.3),(-1,-.3),(-.7,-1.2),(0,-1.7),(.7,-1.2),(1,-.3),(.6,.3)],
     'anchor':[(-.6,.2),(-.6,-.6),(-1.4,-.3),(-1.2,-1.2),(0,-1.7),(1.2,-1.2),(1.4,-.3),(.6,-.6),(.6,.2)],
     'sun':[(-.7,.3),(-1.4,-.2),(-.9,-.6),(-1.3,-1.2),(-.4,-1.1),(0,-1.8),(.4,-1.1),(1.3,-1.2),(.9,-.6),(1.4,-.2),(.7,.3)],
     'bolt':[(-.6,.3),(-1,-.5),(-.2,-.5),(-.7,-1.8),(1,-.5),(.3,-.5),(.6,.3)],
     'shield':[(-1,.2),(-1.1,-.7),(0,-1.7),(1.1,-.7),(1,.2)],
    }
    # A few paired pommels share a family but have distinct shoulder sizes.
    size=1+(idx%3)*.08
    voxel(w,'g9_v10_pommel_'+pommel,[(8+x*size,y) for x,y in silhouettes[pommel]],'engraved',1.3,grid=.5)
    px,py=min(w.meshes[-1]['voxel_cells'],key=lambda cell:abs((cell[0]+.5)*.5-8)+abs((cell[1]+.5)*.5+.65))
    px=(px+.5)*.5;py=(py+.5)*.5
    for z in (7.29,8.71):
        w.c('g9_v10_pommel_seal',px,py-.2,.4,.4,'gem' if w.m['gem'] else 'trim',z=z,d=.16)

def build_guard(w,y,width,profile=None):
    from weapon_fantasy_v5 import line,voxel,frame
    theme,kind,span,rise,end,pommel,wrap,graft=profile or HILTS[w.m['id']]
    idx=list(HILTS).index(w.m['id']);half=span/2
    w.c('g9_guard_v10_hub',8,y-.4,2.4,1.3,'engraved',d=1.9)
    thick=1 if span<15 else 1.25
    for side in (-1,1):
        s=side
        if kind in ('straight','fortress','stairs','torii','frame'):
            if kind=='stairs':pts=[(0,.2),(.35,.2),(.35,rise*.45),(.68,rise*.45),(.68,rise),(1,rise)]
            elif kind=='fortress':pts=[(0,.2),(.6,.2),(.6,rise),(1,rise)]
            elif kind=='frame':pts=[(0,.2),(.55,.2),(.55,rise),(1,rise)]
            elif kind=='torii':pts=[(0,.3),(1,.3)]
            else:pts=[(0,.2),(1,rise)]
        elif kind in ('crescent','eclipse'):
            r=rise*(1.20 if s<0 else .62)
            pts=[(0,.2),(.46,-.5),(.82,r*.3),(1,r)]
        elif kind=='tide':pts=[(0,.2),(.35,rise*.55),(.70,-.4),(1,rise*.85)]
        elif kind=='lightning':pts=[(0,.2),(.3,rise*.5),(.6,rise*.2),(.66,rise*.85),(1,rise)]
        elif kind=='talon':pts=[(0,.2),(.45,-.4),(.82,rise*.28),(1,rise)]
        elif kind=='duality':pts=[(0,.2),(.5,rise*.5 if s<0 else -.5),(1,rise if s<0 else rise*.45)]
        else:pts=[(0,.2),(.45,rise*.32),(.76,rise*.58),(1,rise)]
        path=[(8+s*x*half,y+yy) for x,yy in pts]
        line(w,'g9_guard_v10_'+kind,path,thick,'trim',1.2,grid=.5)
        tipx,tipy=path[-1]
        if end in ('weight','plate','shield'):
            w.c('g9_guard_v10_'+end,tipx,tipy-.9,2 if end=='weight' else 1.5,2,'metal',d=1.6)
            if end=='shield':line(w,'g9_guard_v10_shield_mark',[(tipx,tipy-.6),(tipx,tipy+.5)],.5,'trim',1.7,grid=.5)
        elif end in ('feather','fang','blade','fin','leaf','prism','bolt'):
            for j in range(2 if end in ('feather','prism','fang') else 1):
                bx=8+s*half*(.54+j*.20);by=y+rise*(.36+j*.17)
                # Every prong starts on a thick arm, with a continuous stem.
                anchor=path[1] if j==0 else path[-2]
                line(w,'g9_guard_v10_'+end+'_stem',[anchor,(bx,by),(bx+s*.7,by+1.8+j*.55)],.75,'metal' if end=='fang' else 'trim',1.3,grid=.5)
        elif end in ('star','sun','ember'):
            line(w,'g9_guard_v10_ray',[(8+s*half*.35,y+.2),(8+s*half*.55,y+2.8+(idx%3)*.5)],.75,'trim',1.25,grid=.5)
        elif end=='moon':
            line(w,'g9_guard_v10_moon_hook',[path[-2],(tipx,tipy),(tipx-s*1.4,tipy+.8)],.75,'metal',1.25,grid=.5)
        elif end=='notch':
            frame(w,'g9_guard_v10_notch',tipx,tipy+.3,2,2,.5,'trim',1.2)
        if kind=='frame':frame(w,'g9_guard_v10_window',8+s*half*.78,y+rise*.4,2.5,2.5,.5,'trim',1.1)
        if kind=='torii':
            w.c('g9_guard_v10_torii_post',8+s*half*.72,y-1,.75,3,'trim',d=1.3)
            w.c('g9_guard_v10_ofuda',8+s*half*.72,y-2.6,1,1.8,'ivory',d=.8)
        # Per-material square settings also distinguish ordinary metal guards.
        ax,ay=path[1];w.c('g9_guard_v10_setting',ax,ay-.4,1,.8,'metal',d=1.4)
        for z in (7.24,8.76):
            w.c('g9_guard_v10_inset',ax,ay-.2,.5,.4,'gem' if w.m['gem'] else 'rune' if graft else 'engraved',z=z,d=.16)
    if kind=='torii':w.c('g9_guard_v10_torii_roof',8,y+1.6,span+1.5,.6,'ivory',d=1.3)
    # The collar joins the blade and provides a solid base for grafted details.
    w.c('g9_blade_collar',8,y+.7,2.5,1.4,'trim',d=1.6)
    for z in (6.99,9.01):w.c('g9_guard_v10_seal',8,y,1.2,.9,'gem' if w.m['gem'] else 'engraved',z=z,d=.18)

def blade_graft(w,start,width,length,depth,profile=None):
    """Short attached roots, claws, feathers and braces climbing the blade faces."""
    from weapon_fantasy_v5 import line
    theme,kind,span,rise,end,pommel,wrap,graft=profile or HILTS[w.m['id']]
    if not graft:return
    idx=list(HILTS).index(w.m['id']);height=min(11,5.5+(idx%5)*1.0)
    margin=max(1.5,width*.28)
    for z in (8-depth/2-.035,8+depth/2+.035):
        for s in (-1,1):
            root=(8+s*.7,start-.45)
            if graft=='roots':
                path=[root,(8+s*margin,start+1.5),(8+s*(margin-.5),start+3.5),(8+s*(margin+.5),start+height)]
            elif graft in ('claws','flame'):
                path=[root,(8+s*(margin+1),start+1),(8+s*margin,start+height*.65),(8+s*(margin-.5),start+height)]
            elif graft in ('prisms','feathers'):
                path=[root,(8+s*margin,start+2),(8+s*(margin+.5),start+height)]
            elif graft in ('constellation','rays'):
                path=[root,(8+s*margin,start+2),(8+s*margin,start+height*.65),(8+s*(margin-.5),start+height)]
            elif graft in ('crescent','fractures'):
                path=[root,(8+s*(margin+.5),start+1.5),(8+s*(margin-.5),start+4),(8+s*margin,start+height)]
            elif graft=='circuit':
                path=[root,(8+s*margin,start+1),(8+s*margin,start+3),(8+s*(margin+.75),start+3),(8+s*(margin+.75),start+height)]
            else:path=[root,(8+s*margin,start+2),(8+s*(margin+.5),start+height)]
            role='wood' if graft=='roots' and w.m['id'] in ('jade','emerald') else 'trim'
            line(w,'g9_v10_graft_'+graft,path,.6 if width<7 else .75,role,.18,z=z,grid=.5)
            # Side twigs attach to the middle of the stem and stay outside the
            # central glyph column; they do not paint over the blade windows.
            if graft in ('roots','feathers','claws','fins','prisms'):
                for j in range(2):
                    base=path[min(j+1,len(path)-2)]
                    branch=[base,(base[0]+s*(1+j*.25),base[1]+1.3),(base[0]+s*(1+j*.25),base[1]+2+j*.3)]
                    line(w,'g9_v10_graft_branch',branch,.5,role,.18,z=z,grid=.5)
            if graft in ('constellation','circuit','rays','duality'):
                base=path[-2]
                line(w,'g9_v10_graft_light',[base,(base[0],base[1]+1)],.5,'rune',.2,z=z,grid=.5)

def grip_color(p,x,y,w,h,mat,face,profile=None):
    """Discrete wraps, stitches and inlays; no raised geometry in the palm."""
    from generate_weapons import mix
    _,_,_,_,_,_,style,_=profile or HILTS[mat['id']];idx=list(HILTS).index(mat['id'])
    cloth=mix(p['cloth'],p['edge'],.28);light=mix(p['cloth'],p['ivory'],.32)
    row=y+idx%3;mark=False;color=cloth
    if style=='bands':mark=row%(4+idx%2)==0
    elif style=='double':mark=row%6 in (0,1)
    elif style in ('stitch','ladder'):mark=(row%4==0 or style=='ladder' and x==w//2)
    elif style in ('diagonal','chevron','diamond'):mark=(x+row)%4==0 or style!='diagonal' and (x-row)%4==0
    elif style=='rail':mark=x==w//2 and row%5!=0
    elif style in ('vine','wave'):mark=x==(0 if row%6<3 else w-1) or row%6==3
    elif style=='terrace':mark=row%6 in (0,3) or x==w//2 and row%6<3
    elif style=='folded':mark=(x+row//2)%3==0
    elif style in ('embers','lightning','broken'):mark=(x+row//2)%5==0
    elif style in ('stars','frost','sun','spirit'):mark=row%7 in (1,2) and x==w//2
    elif style=='duality':color=mix(cloth,(100,193,218) if x<w/2 else (222,105,170),.36);mark=row%5==0
    if mark:color=mix(light,p['trim'],.28 if style in ('bands','stitch','ladder') else .15)
    if row%11==idx%4 and x==0:color=mix(color,p['accent'],.35)
    return color
