"""Bow silhouettes inspired by the supplied chart; fantasy voxel adaptations."""
import math

# Family, total physical height, fraction above the grip, optional limb width.
FORMS={
 'tin':('flatbow',18,.5,0),'lead':('angular',25,.5,0),
 'zinc':('egyptian',22,.5,0),'silver':('yumi',40,.5,1.55),
 'nickel':('longbow',30,.5,0),'cobalt':('yumi',44,.5,1.65),
 'titanium':('persian',25,.5,0),'platinum':('yumi',44,.5,1.75),
 'brasanium':('mongol',34,.5,0),'umbralium':('korean',30,.5,0),
 'tungsten':('assyrian',34,.5,0),'astralium':('chinese',34,.5,0),
 'chromium':('longbow',32,.5,0),'bismuth':('angular',27,.5,0),
 'orichalcum':('turkish',30,.5,0),'mithril':('yumi',46,.5,1.6),
 'adamantite':('mongol',32,.5,0),'luminium':('flatbow',25,.5,0),
 'ignite':('turkish',34,.5,0),'glacite':('korean',32,.5,0),
 'umbrite':('persian',31,.5,0),'solarite':('assyrian',31,.5,0),
 'fulgurite':('angular',29,.5,0),'abyssite':('chinese',34,.5,0),
 'resolvite':('longbow',28,.5,0),'couragite':('persian',29,.5,0),
 'furorite':('assyrian',34,.5,0),'esperite':('egyptian',30,.5,0),
 'gold':('egyptian',20,.5,0),'copper':('flatbow',19,.5,0),
 'iron':('longbow',30,.5,0),'bronze':('turkish',24,.5,0),
 'brass':('angular',23,.5,0),'electrum':('persian',26,.5,0),
 'steel':('yumi',42,.5,1.7),'nickel_steel':('longbow',34,.5,0),
 'tungsten_carbide':('angular',34,.5,0),'aurorite':('chinese',34,.5,0),
 'stainless_steel':('korean',26,.5,0),'damascus_steel':('yumi',44,.5,1.7),
 'vaporite':('turkish',33,.5,0),'eclipsite':('korean',33,.5,0),
 'tempestite':('angular',34,.5,0),'jade':('yumi',40,.5,1.65),
 'ruby':('persian',28,.5,0),'sapphire':('mongol',28,.5,0),
 'topaz':('turkish',26,.5,0),'emerald':('angular',27,.5,0),
 'amethyst':('korean',26,.5,0),'quartz':('egyptian',24,.5,0),
 'ethereal_crystal':('chinese',36,.5,0),'blood_crystal':('assyrian',36,.5,0),
 'void_crystal':('persian',34,.5,0),'solar_crystal':('egyptian',34,.5,0),
 'glacial_crystal':('korean',28,.5,0),'spirit_crystal':('yumi',48,.5,1.8),
}
LABELS={'yumi':'Japonês simétrico','longbow':'Longo inglês','flatbow':'Plano inglês',
        'angular':'Angular','egyptian':'Egípcio','persian':'Persa','mongol':'Mongol',
        'korean':'Coreano','chinese':'Chinês','turkish':'Turco','assyrian':'Assírio'}

def design(mid,previous):
    family,height,fraction,width=FORMS[mid];d=list(previous);d[0]=height
    if width:d[3]=width
    if family=='yumi':d[1]=2;d[2]=0
    return tuple(d)

def offset(mid,t,side,recurve,brace):
    family=FORMS[mid][0];end=brace+.7
    if t<=0:return 0.0
    if t>=1:return end
    s=math.sin(math.pi*t)
    if family=='yumi':
        return end*t**4-recurve*(.55*s+.13*math.sin(2*math.pi*t))
    if family=='longbow':return end*t**1.8
    if family=='flatbow':return end*t**1.6-recurve*.20*s
    if family=='egyptian':return end*t-recurve*.13*s
    if family=='assyrian':return end*t**1.05-recurve*.30*s
    if family=='angular':
        nodes=[(0,0),(.28,-recurve*.72),(.58,-recurve*.55),(.81,end*.23),(1,end)]
        for (a,x),(b,X) in zip(nodes,nodes[1:]):
            if a<=t<=b:return x+(X-x)*(t-a)/(b-a)
    if family=='mongol':return end*max(0,(t-.62)/.38)-recurve*.82*s
    if family=='chinese':return end*t**5-recurve*.58*s
    if family=='korean':return end*t**6-recurve*(.70*s-.32*math.sin(2*math.pi*t))
    if family=='turkish':return end*t**4-recurve*(.68*s+.18*math.sin(3*math.pi*t))
    return end*t**4-recurve*.80*s  # Persian-inspired recurve
