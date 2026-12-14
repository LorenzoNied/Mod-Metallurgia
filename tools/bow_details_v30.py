"""Material-authored bow ornaments; all attach to the moving limb or riser."""
import math

# Riser language, terminal language, ornament reach and number of panels.
DETAILS={
 'tin':('strap','rivet',1.2,1),'lead':('fortress','counterweight',2.1,2),
 'zinc':('fork','circuit',1.5,2),'silver':('moon','crescent',2,2),
 'nickel':('cage','rails',1.6,3),'cobalt':('wing','feather',2.3,2),
 'titanium':('fork','fin',1.7,2),'platinum':('crown','royal',2.2,3),
 'brasanium':('jaw','dragon',2.9,3),'umbralium':('moon','hook',2.5,2),
 'tungsten':('fortress','counterweight',2.5,3),'astralium':('star','orbit',2.8,3),
 'chromium':('cage','rails',1.8,2),'bismuth':('terrace','stairs',2.2,3),
 'orichalcum':('tide','fin',2.5,3),'mithril':('wing','feather',2.5,3),
 'adamantite':('jaw','fang',3,3),'luminium':('root','leaf',2.2,2),
 'ignite':('jaw','flame',3.1,3),'glacite':('prism','crystal',2.7,3),
 'umbrite':('moon','hook',2.7,3),'solarite':('sun','ray',2.6,3),
 'fulgurite':('bolt','circuit',2.4,3),'abyssite':('tide','fin',2.9,3),
 'resolvite':('shield','plate',2.4,2),'couragite':('crown','royal',2.5,3),
 'furorite':('jaw','fang',3.2,3),'esperite':('root','leaf',2.5,3),
 'gold':('crown','royal',1.8,2),'copper':('root','leaf',1.5,1),
 'iron':('strap','rivet',1.6,2),'bronze':('tide','fin',1.9,2),
 'brass':('cage','lantern',1.8,2),'electrum':('star','orbit',2.2,2),
 'steel':('shield','plate',2,2),'nickel_steel':('fortress','rails',2.2,3),
 'tungsten_carbide':('terrace','stairs',3,4),'aurorite':('star','orbit',3.1,4),
 'stainless_steel':('fork','fin',1.8,2),'damascus_steel':('wing','feather',2.2,3),
 'vaporite':('prism','crystal',2.9,3),'eclipsite':('moon','crescent',3,3),
 'tempestite':('bolt','circuit',3,4),'jade':('root','leaf',2,2),
 'ruby':('crown','royal',2.3,3),'sapphire':('tide','fin',2.4,3),
 'topaz':('wing','feather',2.1,2),'emerald':('terrace','leaf',2.5,3),
 'amethyst':('prism','crystal',2.6,3),'quartz':('prism','crystal',1.8,2),
 'ethereal_crystal':('wing','seraph',3.1,4),'blood_crystal':('jaw','dragon',3.3,4),
 'void_crystal':('moon','hook',3,3),'solar_crystal':('sun','ray',3.2,4),
 'glacial_crystal':('prism','crystal',2.7,3),'spirit_crystal':('torii','talisman',2.8,3),
}

def add(w,m,side,branch,point,width):
    from weapon_mesh import Polygon
    from weapon_fantasy_v5 import voxel,line
    from bow_v29 import stroke,mesh,magical
    style,terminal,R,count=DETAILS[m['id']];magic=magical(m)
    from bow_shapes_v31 import FORMS
    if FORMS[m['id']][0]=='yumi':
        # Slender lacquered staves and binding strips keep the Japanese outline
        # readable instead of covering it with the broad fantasy flanges.
        for j,t in enumerate((.12,.31,.53,.73,.90)):
            x,y,z=point(side,branch,t)
            w.c('b30_yumi_binding',x,y-.25,width+.25,.5,'binding' if j%2==0 else 'trim',z=z,d=1.5)
            if magic and j in (1,3):w.c('b30_yumi_script',x,y+(.25 if side>0 else -.90),.4,.65,'rune',z=z-.7,d=.25)
        x,y,z=point(side,branch,.04)
        w.c('b30_yumi_socket',x,y-.35,width+.45,.7,'engraved',z=z,d=1.5)
        if m['gem']:
            voxel(w,'b30_yumi_collet',Polygon([(x-.4,y-side*.4),(x+.4,y-side*.4),(x+.4,y+side*.8),(x,y+side*1.2),(x-.4,y+side*.8)]),'trim',1,z=z,grid=.25)
            w.meshes[-1]['bow_detail']=True
        return
    def plate(name,xy,role='metal',depth=.65,z=4):
        before=len(w.meshes);voxel(w,'b30_'+name,Polygon(xy),role,depth,z=z,grid=.25)
        if len(w.meshes)>before:w.meshes[-1]['bow_detail']=True
    def rib(name,pts,role='trim',thick=.45):
        mesh(w,'b30_'+name,stroke(pts,thick,thick,.25),role,.25,bow_detail=True)
    from bow_risers_v32 import ornament
    ornament(w,m,side,branch,point,width,style,R)
    R*=.78  # Thin ornament silhouettes, adapted from the supplied RPG references.
    for j in range(count):
        t=.31+j*(.49/max(1,count-1)) if count>1 else .58
        x,y,z=point(side,branch,t);front=x-width*.34
        # Distinct silhouettes: windows, sweeping prongs, leaves, prisms, teeth.
        if terminal in ('rivet','rails','counterweight','stairs','plate','lantern'):
            h=.8+j*.2;reach=R*(.65 if terminal=='rivet' else 1)
            pts=[(x+.25,y-side*.45),(front-reach,y-side*.45),(front-reach,y+side*h),(x+.25,y+side*(h+.3))]
            if terminal=='stairs':pts=[(x+.2,y-side*.3),(front-.8,y-side*.3),(front-.8,y+side*.4),(front-R,y+side*.4),(front-R,y+side*1.3),(x+.2,y+side*1.3)]
            plate('panel_'+terminal,pts,'engraved',.85,z)
            if terminal in ('rails','lantern'):rib('panel_loop',[(x,y,z-.5),(front-R*.8,y,z-.5),(front-R*.8,y+side*1.1,z-.5),(x,y+side*1.1,z-.5)],'trim',.3)
            else:w.c('b30_panel_rivet',front-R*.45,y+(side*.65 if terminal=='stairs' else 0),.4,.4,'trim',z=z-.55,d=.3)
        elif terminal in ('feather','seraph','fin','royal'):
            feathers=3 if terminal in ('feather','seraph') else 2
            for k in range(feathers):
                reach=R*(.65+k*.16);dy=k*.40
                plate('pinion_'+terminal,[(x-.1,y+side*dy),(front-reach,y+side*(dy+.5)),(front-reach-.45,y+side*(dy+1.2)),(x-.35,y+side*(dy+1.1))],'ivory' if terminal=='seraph' else 'metal',.55,z)
                rib('pinion_inlay',[(x-.2,y+side*(dy+.35),z-.35),(front-reach+.2,y+side*(dy+.7),z-.35)],'trim',.25)
        elif terminal in ('dragon','fang','flame','hook','crescent'):
            plate('talon_'+terminal,[(x+.2,y-side*.3),(front-R*.55,y),(front-R,y+side*.9),(front-R*.65,y+side*2),(front-R*.50,y+side*.8),(x+.2,y+side*.65)],'metal',.9,z)
            rib('talon_mark',[(x,y,z-.55),(front-R*.5,y+side*.4,z-.55),(front-R*.65,y+side*1.15,z-.55)],'rune' if magic else 'trim',.3)
        elif terminal=='crystal':
            for k in range(2):
                reach=R*(.6+k*.2)
                plate('crystal_growth',[(x-.2,y-side*.3),(front-reach,y+side*.4),(front-reach-.4,y+side*(1.6+k*.4)),(front-reach+.8,y+side*1.2),(x+.2,y+side*.4)],'glass' if m['gem'] and k else 'crystal_blade',.85,z)
                w.c('b30_crystal_setting',x-.3,y-.3,1,.6,'trim',z=z,d=1.2)
        elif terminal=='leaf':
            plate('leaf',[(x+.2,y),(front-R*.7,y-side*.5),(front-R,y+side*.5),(front-R*.4,y+side*1.5),(x+.2,y+side*.7)],'crystal_blade' if m['gem'] else 'wood' if m['id'] in ('jade','esperite') else 'metal',.7,z)
            rib('leaf_vein',[(x,y,z-.45),(front-R*.55,y+side*.55,z-.45),(front-R*.8,y+side*.6,z-.45)],'trim',.3)
        elif terminal in ('orbit','ray','circuit','talisman'):
            if terminal=='orbit':pts=[(x,y,z),(front-R*.7,y-side*.2,z),(front-R,y+side*.8,z),(front-R*.55,y+side*1.7,z),(x,y+side*1.2,z)]
            elif terminal=='circuit':pts=[(x,y,z),(front-R*.5,y,z),(front-R*.5,y+side*.8,z),(front-R,y+side*.8,z),(front-R,y+side*1.5,z)]
            elif terminal=='talisman':pts=[(x,y,z),(front-R*.6,y+side*.4,z),(front-R*.6,y+side*1.8,z)]
            else:pts=[(x,y,z),(front-R,y+side*.9,z),(front-R*.5,y+side*.7,z),(front-R*.65,y+side*1.8,z)]
            rib('outline_'+terminal,pts,'trim',.55)
            if terminal in ('orbit','talisman'):
                q=pts[-2];plate('hanging_seal',[(q[0]-.4,q[1]-.45),(q[0]+.4,q[1]-.45),(q[0]+.4,q[1]+.55),(q[0]-.4,q[1]+.55)],'rune' if magic else 'engraved',.7,q[2])
