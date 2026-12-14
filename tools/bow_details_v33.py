"""Authored signature emblems; upper half is mirrored by the bow generator."""

# Theme, signature, reach and position on each upper limb.
PROFILES={
 'tin':('Artesão rebitado','rivets',1.0,.45),
 'lead':('Bastião pesado','bastion',1.8,.48),
 'zinc':('Forquilha galvanizada','fork',1.25,.57),
 'silver':('Lua de prata','moon',1.65,.25),
 'nickel':('Trilhos paralelos','ladder',1.3,.50),
 'cobalt':('Asas do falcão','wing',1.8,.27),
 'titanium':('Agulha alada','fork',1.6,.42),
 'platinum':('Coroa imperial','crown',1.9,.26),
 'brasanium':('Mandíbula da fornalha','fang',2.6,.46),
 'umbralium':('Eclipse oculto','moon',2.2,.52),
 'tungsten':('Fortaleza de cerco','bastion',2.5,.48),
 'astralium':('Astrolábio estelar','star',2.5,.43),
 'chromium':('Lâminas polidas','fork',1.4,.60),
 'bismuth':('Terraços prismáticos','terrace',2.0,.45),
 'orichalcum':('Maré antiga','wave',2.1,.42),
 'mithril':('Penas élficas','wing',1.65,.23),
 'adamantite':('Presas do colosso','fang',2.5,.43),
 'luminium':('Folhagem luminosa','leaf',1.8,.52),
 'ignite':('Chama bifurcada','flame',2.4,.49),
 'glacite':('Coroa de gelo','crystal',2.3,.44),
 'umbrite':('Garras da noite','fang',2.15,.55),
 'solarite':('Aurora radiante','sun',2.2,.46),
 'fulgurite':('Circuito de relâmpagos','bolt',1.9,.45),
 'abyssite':('Barbatanas abissais','wave',2.4,.55),
 'resolvite':('Escudo do guardião','bastion',2.2,.43),
 'couragite':('Heráldica do leão','crown',2.35,.48),
 'furorite':('Espinha do berserker','fang',2.7,.51),
 'esperite':('Galhos do bosque','leaf',2.0,.50),
 'gold':('Joia do soberano','crown',1.5,.46),
 'copper':('Ramos de cobre','leaf',1.05,.52),
 'iron':('Cavaleiro rebitado','rivets',1.3,.56),
 'bronze':('Escamas da maré','wave',1.5,.51),
 'brass':('Lanterna vazada','lantern',1.6,.48),
 'electrum':('Órbita dupla','star',1.9,.54),
 'steel':('Armadura de samurai','bastion',1.3,.25),
 'nickel_steel':('Arcos da fortaleza','ladder',1.9,.47),
 'tungsten_carbide':('Monólito escalonado','terrace',2.7,.46),
 'aurorite':('Constelação boreal','star',2.65,.50),
 'stainless_steel':('Dentes de lanceta','fork',1.4,.49),
 'damascus_steel':('Ondas de aço dobrado','wave',1.4,.25),
 'vaporite':('Prisma das estações','crystal',2.4,.52),
 'eclipsite':('Crescente do eclipse','moon',2.6,.45),
 'tempestite':('Trovão serrilhado','bolt',2.5,.50),
 'jade':('Folhas do santuário','leaf',1.65,.26),
 'ruby':('Coroa rubra','crown',2.0,.54),
 'sapphire':('Tridente das marés','wave',2.0,.46),
 'topaz':('Falcão de âmbar','wing',1.75,.53),
 'emerald':('Raízes esculpidas','leaf',2.2,.43),
 'amethyst':('Geodo real','crystal',2.1,.50),
 'quartz':('Facetas leitosas','crystal',1.5,.58),
 'ethereal_crystal':('Asas do serafim','wing',2.65,.45),
 'blood_crystal':('Costelas do dragão','fang',2.8,.47),
 'void_crystal':('Órbita do vazio','moon',2.5,.53),
 'solar_crystal':('Disco do sol','sun',2.7,.48),
 'glacial_crystal':('Estilhaços glaciais','crystal',2.4,.54),
 'spirit_crystal':('Portão dos espíritos','torii',1.9,.23),
}


def add(w,m,branch,point,width):
    from bow_v29 import mesh,stroke,magical
    from weapon_fantasy_v5 import voxel
    from weapon_mesh import Polygon
    theme,kind,R,t=PROFILES[m['id']]
    x,y,z=point(1,branch,t);x-=width*.25
    role='rune' if magical(m) else 'gem' if m['gem'] else 'trim'
    def rib(name,pts,material='trim',thick=.4):
        mesh(w,'b33_'+name,stroke([(x+a,y+b,z+c) for a,b,c in pts],thick,thick,.25),material,.25,bow_detail=True)
    def plate(name,pts,material='metal',holes=None):
        poly=Polygon([(x+a,y+b) for a,b in pts],holes=[[(x+a,y+b) for a,b in hole] for hole in (holes or [])])
        voxel(w,'b33_'+name,poly,material,.55,z=z,grid=.25)
        w.meshes[-1]['bow_detail']=True

    if kind in ('moon','star','sun','lantern'):
        # Readable hollow crest, with an open center instead of a solid slab.
        h=R*(1.15 if kind=='lantern' else .95)
        pts=[(0,0,0),(-R*.8,.25,0),(-R,h,0),(-R*.55,h*1.7,0),(0,h*.9,0),(0,0,0)]
        rib(kind+'_aperture',pts,'trim',.45)
        if kind in ('star','sun'):
            for a,b in ((-R,.5),(-R*.55,h*1.7)):
                rib('crest_ray',[(a,b,0),(a-.65,b+.7,0)],role,.3)
        elif kind=='moon':rib('crescent_tip',[(0,h*.9,0),(-.2,h*1.6,0)],role,.3)
        else:rib('lantern_bar',[(-R*.8,.25,0),(-R*.55,h*1.7,0)],role,.25)
    elif kind in ('wing','leaf','fang','flame','crystal'):
        count=3 if kind in ('wing','fang') else 2
        for i in range(count):
            b=i*.65;L=R*(1-i*.17)
            if kind=='crystal':pts=[(0,b),(-L*.7,b+.2),(-L,b+1.7),(-L*.25,b+1.1)]
            elif kind=='leaf':pts=[(0,b),(-L,b+.4),(-L*.8,b+1.5),(-L*.25,b+1.2)]
            elif kind=='fang':pts=[(0,b),(-L*.6,b+.1),(-L,b+1.8),(-L*.3,b+.8)]
            elif kind=='flame':pts=[(0,b),(-L,b+.2),(-L*.6,b+.9),(-L,b+2),(-L*.2,b+1)]
            else:pts=[(0,b),(-L,b+.65),(-L-.25,b+1.4),(-.2,b+1)]
            plate(kind+'_fin',pts,'glass' if m['gem'] and kind=='crystal' else 'wood' if kind=='leaf' and m['id'] in ('jade','esperite','copper') else 'metal')
            rib(kind+'_vein',[(0,b+.25,-.4),(-L*.65,b+.8,-.4)],role,.25)
    elif kind in ('wave','bolt','torii'):
        if kind=='wave':pts=[(0,0,0),(-R*.65,.4,0),(-R,1.15,0),(-R*.4,1.75,0),(0,2.4,0)]
        elif kind=='bolt':pts=[(0,0,0),(-R,.6,0),(-R*.3,1.1,0),(-R*1.1,1.8,0),(-R*.3,2.6,0)]
        else:pts=[(0,0,0),(-R*.7,0,0),(-R*.7,2,0),(0,2,0)]
        rib(kind+'_filigree',pts,'trim',.5)
        if kind=='torii':rib('torii_roof',[(-R-0.3,2.2,0),(.25,2.2,0)],role,.35)
        else:rib(kind+'_light',[(a,b,c-.35) for a,b,c in pts],role,.25)
    else:
        # Industrial and knightly bows: separate bars, teeth and riveted plates.
        if kind=='terrace':pts=[(0,0,0),(-R*.5,0,0),(-R*.5,.75,0),(-R,.75,0),(-R,1.5,0),(0,1.5,0)]
        elif kind=='fork':pts=[(0,0,0),(-R,.75,0),(-R,2.1,0)]
        else:pts=[(0,0,0),(-R,0,0),(-R,1.8,0),(0,1.8,0)]
        rib(kind+'_frame',pts,'metal',.5)
        for b in (.35,1.35):rib('rivet_bar',[(-R,b,-.35),(0,b,-.35)],role,.3)
    w.bow_identity=theme
