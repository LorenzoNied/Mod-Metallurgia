"""V18: true radial flanged maces and stepped, studded kanabo variants."""
import math

# Physical shaft/head length, radial reach, flange profile, radial sides,
# piercing, construction, stud rows, pommel, wrap, shaft treatment, theme, cap.
DESIGNS={
 'tin':(11,8,3.5,'plain',4,'none','mace',0,'square','bands','ash','Maça do artesão','flat'),
 'lead':(14,20,3.25,'block',4,'slot','kanabo',5,'block','double','dark','Kanabō de contrapesos','block'),
 'zinc':(12,9,3.75,'channel',4,'slot','mace',0,'fork','rail','ash','Aletas galvanizadas','fork'),
 'silver':(13,10.5,4.25,'moon',4,'moon','mace',0,'crescent','diamond','ebony','Crescente de prata','moon'),
 'nickel':(12.5,9.5,4,'parallel',8,'slot','mace',0,'cage','ladder','dark','Coroa acetinada','flat'),
 'cobalt':(13.5,11,4.5,'wing',4,'glyph','mace',0,'wing','diagonal','redwood','Asas do falcão','wing'),
 'titanium':(14,10,3.5,'lancet',4,'slot','mace',0,'fork','stitch','ash','Aletas de vanguarda','fork'),
 'platinum':(13,10,4.75,'royal',8,'eye','mace',0,'crown','diamond','ivory','Coroa palaciana','crown'),
 'brasanium':(15,22,3.5,'fang',4,'glyph','kanabo',6,'fang','embers','charred','Kanabō da fornalha','fang'),
 'umbralium':(14,12,4.75,'moon',4,'moon','mace',0,'crescent','broken','ebony','Lua oculta','moon'),
 'tungsten':(15,23,3.75,'block',8,'slot','kanabo',6,'block','rail','dark','Kanabō de cerco','block'),
 'astralium':(17,14,5.75,'comet',8,'star','mace',0,'star','stars','astral','Constelação de impacto','star'),
 'chromium':(13,10,3.75,'lancet',8,'slot','mace',0,'square','rail','ash','Aletas espelhadas','flat'),
 'bismuth':(14,11.5,5,'terrace',8,'slot','mace',0,'steps','terrace','violet','Terraços iridescentes','steps'),
 'orichalcum':(14.5,12,4.75,'wave',4,'glyph','mace',0,'anchor','wave','redwood','Relíquia das marés','anchor'),
 'mithril':(16,13,4.25,'feather',4,'eye','mace',0,'star','frost','ivory','Plumas de inverno','wing'),
 'adamantite':(16,23,4,'thorn',8,'glyph','kanabo',6,'shield','chevron','charred','Kanabō da sentinela','shield'),
 'luminium':(14,12.5,4.5,'leaf',4,'glyph','mace',0,'seed','vine','forest','Broto luminoso','seed'),
 'ignite':(16.5,24,3.75,'flame',4,'glyph','kanabo',7,'fang','embers','charred','Kanabō da caldeira','fang'),
 'glacite':(16,14,5.25,'ice',8,'bridges','mace',0,'fork','frost','frost','Coroa da geada','fork'),
 'umbrite':(16,22,3.5,'hook',4,'glyph','kanabo',6,'crescent','broken','ebony','Kanabō do exílio','moon'),
 'solarite':(15,13,5.25,'radiant',8,'eye','mace',0,'sun','sun','redwood','Sol de impacto','sun'),
 'fulgurite':(16,13.5,4.5,'bolt',4,'slot','mace',0,'bolt','lightning','violet','Relâmpago violeta','bolt'),
 'abyssite':(16,14,5.5,'fin',4,'bridges','mace',0,'anchor','wave','abyss','Barbatanas do abismo','anchor'),
 'resolvite':(15,12.5,5,'bastion',8,'bridges','mace',0,'shield','ladder','ivory','Bastião da vontade','shield'),
 'couragite':(15,12,5.25,'wing',8,'glyph','mace',0,'sun','chevron','redwood','Garras do leão','sun'),
 'furorite':(17,25,4,'barb',8,'glyph','kanabo',7,'fang','embers','charred','Kanabō carmesim','fang'),
 'esperite':(15.5,13,4.75,'willow',4,'glyph','mace',0,'seed','vine','forest','Ramos da esperança','seed'),
 'gold':(11.5,8.5,4,'royal',4,'eye','mace',0,'sun','sun','redwood','Insígnia votiva','crown'),
 'copper':(11.5,9,3.75,'leaf',4,'slot','mace',0,'seed','bands','redwood','Folhas de cobre','seed'),
 'iron':(12,9,3.75,'plain',4,'slot','mace',0,'shield','stitch','ash','Maça do ferreiro','flat'),
 'bronze':(13,19,3,'ancient',4,'glyph','kanabo',4,'anchor','wave','redwood','Kanabō do templo','anchor'),
 'brass':(12.5,9.5,4.25,'channel',8,'glyph','mace',0,'cage','ladder','dark','Lanterna de latão','cage'),
 'electrum':(14,11.5,4.75,'duality',8,'twin','mace',0,'star','duality','redwood','Duas ligas','star'),
 'steel':(13.5,10.5,4.25,'knight',4,'slot','mace',0,'shield','chevron','ash','Maça de cavalaria','shield'),
 'nickel_steel':(14.5,21,3.25,'parallel',8,'slot','kanabo',5,'block','rail','dark','Kanabō reforçado','block'),
 'tungsten_carbide':(17,24,4,'monolith',8,'slot','kanabo',7,'steps','terrace','charred','Kanabō monolítico','steps'),
 'aurorite':(18,14.5,5.5,'comet',8,'twin','mace',0,'cage','stars','astral','Aurora boreal','star'),
 'stainless_steel':(13,10.5,3.75,'lancet',4,'glyph','mace',0,'wing','diagonal','ash','Maça polida','wing'),
 'damascus_steel':(14,11.5,4.5,'wave',8,'glyph','mace',0,'crescent','folded','dark','Ondas de aço dobrado','moon'),
 'vaporite':(17,14.5,5.5,'duality',4,'twin','mace',0,'fork','duality','frost','Duas estações','fork'),
 'eclipsite':(18,15,5.25,'hook',8,'moon','mace',0,'sun','duality','ebony','Coroa do eclipse','moon'),
 'tempestite':(18,15,5,'bolt',8,'twin','mace',0,'bolt','lightning','abyss','Maça da tormenta','bolt'),
 'jade':(13,10.5,4.25,'willow',4,'eye','mace',0,'seed','vine','forest','Broto de jade','seed'),
 'ruby':(14,11.5,4.75,'royal',8,'eye','mace',0,'crown','diamond','redwood','Coração coroado','crown'),
 'sapphire':(14.5,12,4.5,'fin',8,'twin','mace',0,'anchor','wave','abyss','Coroa das marés','anchor'),
 'topaz':(13.5,11,4.5,'wing',4,'eye','mace',0,'sun','diamond','redwood','Garras de âmbar','wing'),
 'emerald':(14,12,5,'terrace',4,'slot','mace',0,'steps','vine','forest','Terraços da floresta','steps'),
 'amethyst':(14,11.5,5.25,'geode',8,'glyph','mace',0,'crown','diamond','violet','Geodo de impacto','crown'),
 'quartz':(13,10.5,4.25,'shard',4,'slot','mace',0,'fork','rail','ivory','Prisma leitoso','fork'),
 'ethereal_crystal':(18,15,5.25,'seraph',8,'twin','mace',0,'wing','stars','ivory','Asas do serafim','wing'),
 'blood_crystal':(17,24,3.75,'dragon',8,'glyph','kanabo',7,'fang','embers','charred','Kanabō dracônico','fang'),
 'void_crystal':(18,15,5,'hook',4,'moon','mace',0,'crescent','broken','ebony','Coroa espectral','moon'),
 'solar_crystal':(17,14,6,'radiant',8,'eye','mace',0,'sun','sun','redwood','Sol imperial','sun'),
 'glacial_crystal':(18,15,5.75,'ice',8,'bridges','mace',0,'fork','frost','frost','Coroa glacial','fork'),
 'spirit_crystal':(17,23,3.5,'ritual',4,'glyph','kanabo',6,'cage','spirit','forest','Kanabō do santuário','cage'),
}

PROFILES={
 'plain':[(0,.25),(.2,.85),(.5,1),(.8,.85),(1,.25)],
 'channel':[(0,.3),(.15,.9),(.35,.9),(.35,.75),(.7,.75),(.85,1),(1,.35)],
 'moon':[(0,.45),(.18,1),(.35,.72),(.5,.50),(.65,.72),(.85,1),(1,.45)],
 'parallel':[(0,.4),(.13,.95),(.86,.95),(1,.4)],
 'wing':[(0,.25),(.18,.8),(.32,.55),(.5,1),(.64,.68),(.84,.95),(1,.25)],
 'lancet':[(0,.2),(.3,.8),(.65,1),(1,.15)],
 'royal':[(0,.3),(.18,.85),(.4,1),(.67,.85),(.85,.95),(1,.25)],
 'comet':[(0,.2),(.2,.65),(.4,.85),(.72,1),(.86,.85),(1,.3)],
 'terrace':[(0,.3),(.18,.6),(.18,.8),(.4,.8),(.4,1),(.8,1),(1,.4)],
 'wave':[(0,.25),(.2,.85),(.4,.65),(.6,1),(.8,.85),(1,.25)],
 'feather':[(0,.2),(.2,.65),(.3,.5),(.45,.9),(.55,.65),(.72,1),(.85,.7),(1,.2)],
 'leaf':[(0,.2),(.25,.75),(.5,1),(.75,.7),(1,.2)],
 'ice':[(0,.3),(.18,.9),(.36,.7),(.62,1),(.83,.8),(1,.2)],
 'radiant':[(0,.25),(.16,.8),(.28,.6),(.5,1),(.7,.7),(.84,.9),(1,.3)],
 'bolt':[(0,.25),(.24,.85),(.38,.5),(.58,1),(.72,.6),(.88,.85),(1,.2)],
 'fin':[(0,.25),(.2,.85),(.38,.6),(.58,1),(.82,.85),(1,.25)],
 'bastion':[(0,.4),(.18,1),(.8,1),(1,.4)],
 'willow':[(0,.2),(.22,.65),(.46,1),(.7,.8),(1,.15)],
 'duality':[(0,.25),(.2,.9),(.4,.6),(.6,1),(.8,.75),(1,.25)],
 'knight':[(0,.3),(.22,.9),(.7,1),(.9,.7),(1,.25)],
 'geode':[(0,.3),(.2,.9),(.35,.65),(.55,1),(.78,.85),(1,.3)],
 'shard':[(0,.3),(.23,.9),(.7,1),(1,.2)],
 'seraph':[(0,.2),(.2,.8),(.32,.5),(.5,1),(.62,.6),(.8,.95),(1,.2)],
 'hook':[(0,.35),(.18,.95),(.4,.7),(.6,.55),(.85,1),(1,.3)],
}

def magical(mat):
    from greatsword_v9 import magical as magic
    return magic(mat)

def grip_center(mat):return 4.5/(.8+.2*mat['length'])

def hilt_profile(mid):
    d=DESIGNS[mid]
    return (d[11],'straight',3,.5,'cap',d[8],d[9],None)

def rectangles(cells):
    """Merge equal horizontal runs; resulting cuboids preserve true holes."""
    active={};rects=[]
    for y in range(min(y for x,y in cells),max(y for x,y in cells)+2):
        runs=[]
        for x in sorted(x for x,yy in cells if yy==y):
            if runs and x==runs[-1][1]:runs[-1]=(runs[-1][0],x+1)
            else:runs.append((x,x+1))
        nxt={r:active.pop(r,y) for r in runs}
        rects.extend((a,start,b,y) for (a,b),start in active.items());active=nxt
    return rects

def build(w):
    from weapon_mesh import Polygon,Point
    from shapely.geometry import box
    from shapely.ops import unary_union
    from pike_v15 import butt
    m=w.m;d=DESIGNS[m['id']];shaft,physical,radius,shape,sides,pattern,kind,rows=d[:8]
    sy=.8+.2*m['length'];h=shaft/sy;hh=physical/sy;start=h+.35;top=start+hh;idx=list(DESIGNS).index(m['id'])
    w.hilt=grip_center(m);w.katana_grip=[8,w.hilt,8]
    w.c('m18_shaft',8,-.6,1,h+1,'wood',d=.8)
    w.c('m18_grip',8,.5/sy,1.2,8/sy,'binding',d=1)
    for y in (.05,8.75):w.c('m18_grip_ferrule',8,y/sy,1.65,.55/sy,'trim',d=1.35)
    if kind=='kanabo':w.c('m18_second_grip',8,10/sy,1.2,2.7/sy,'binding',d=1)
    w.c('m18_butt_ferrule',8,-.5,1.8,1.2,'metal',d=1.4);butt(w,d[8])
    w.c('m18_socket',8,h-1.4,2.25,2.2,'engraved',d=2.25)
    w.c('m18_neck_ring',8,h-2.2,2.7,.65,'trim',d=2.7)
    for z in (6.75,9.25):w.c('m18_socket_seal',8,h-.85,.75,.75,'rune' if magical(m) else 'gem' if m['gem'] else 'trim',z=z,d=.3)
    def head(name,a,b,role='metal'):
        w.box('m18_'+name,a,b,role)
        if magical(m):w.boxes[-1]['light_emission']=8
    glass='glass' if m['gem'] else 'blade'
    core=2.5 if kind=='mace' else radius*1.65
    core_role='crystal_blade' if m['gem'] else 'wood' if kind=='kanabo' and m['id'] in ('bronze','brasanium','spirit_crystal') else 'metal'
    head('head_core',[8-core/2,start-.5,8-core/2],[8+core/2,top+.3,8+core/2],core_role)
    if kind=='mace':
        r0=core/2-.25;stations=PROFILES[shape]
        outer=Polygon([(r0,start)]+[(r0+(radius-r0)*f,start+t*hh) for t,f in stations]+[(r0,top)])
        region=outer;cuts=[]
        def carve(hole):
            nonlocal region
            if region.contains(hole.buffer(.5,join_style=2)):
                candidate=region.difference(hole)
                if candidate.geom_type=='Polygon':region=candidate;cuts.append(hole)
        for j in range(2 if pattern in ('bridges','twin','glyph') else 1):
            cy=round((start+hh*(.35+j*.25))*2)/2;cx=round((r0+(radius-r0)*.52)*2)/2
            if pattern in ('star','glyph','moon','eye'):
                marks=[(0,0),(0,1),(1,1)] if pattern=='glyph' else [(0,-1),(-1,0),(0,0),(1,0),(0,1)] if pattern=='star' else [(0,0),(0,1)]
                carve(unary_union([box(cx+x*.5,cy+y*.5,cx+(x+1)*.5,cy+(y+1)*.5) for x,y in marks]))
            elif pattern!='none':carve(box(cx-.25,cy,cx+.5,cy+max(.75,hh*.12)))
        cells={(x,y) for y in range(math.floor(start*2),math.ceil(top*2)) for x in range(math.floor(r0*2),math.ceil(radius*2)) if region.covers(Point((x+.5)*.5,(y+.5)*.5))}
        edge={(x,y) for x,y in cells if not outer.covers(Point((x+1.5)*.5,(y+.5)*.5))}
        groups=[(cells-edge,'crystal_blade' if m['gem'] else 'blade'),(edge,glass)] if m['gem'] else [(cells-edge,'blade'),(edge,'edge')]
        for cs,role in groups:
            if not cs:continue
            for x,y,X,Y in rectangles(cs):
                r,R=x*.5,X*.5;a,b=y*.5,Y*.5
                for sign in (-1,1):
                    lo,hi=sorted((8+sign*r,8+sign*R))
                    head('fin_x',[lo,a,7.5],[hi,b,8.5],role)
                    head('fin_z',[7.5,a,lo],[8.5,b,hi],role)
        if sides==8:
            # Four additional stepped diagonal vanes, made from overlapping
            # square bars rather than rotated planes or rounded cylinders.
            for j in range(3):
                t=(j+1)/4;y=start+hh*t;reach=radius*(.60 if j!=1 else .72)
                for s in (-1,1):
                    for q in (-1,1):
                        for r in [core/2+k*.5 for k in range(max(1,math.ceil((reach-core/2)/.5)))]:
                            head('fin_diagonal',[8+s*r-.4,y-.5,8+q*r-.4],[8+s*r+.4,y+hh*.18,8+q*r+.4],'crystal_blade' if m['gem'] else 'blade')
        w.mace_openings=len(cuts)*4;w.mace_flange_cells=cells
    else:
        # A long square/faceted club with radial stud rows. Keep a narrow
        # visible neck between the thin grip and the broader striking body.
        for j in range(rows):
            y=start+hh*(j+.65)/(rows+.3);size=.85+(idx%3)*.2
            spread=core/2;extension=.7+(j%2)*.25
            for sign in (-1,1):
                head('stud_base',[8+sign*spread-size/2,y-size/2,8-size/2],[8+sign*spread+size/2,y+size/2,8+size/2],'trim')
                lo,hi=sorted((8+sign*(spread+.2),8+sign*(spread+extension)))
                head('stud_tip',[lo,y-.35,7.65],[hi,y+.35,8.35],glass)
                head('stud_base',[8-size/2,y-size/2,8+sign*spread-size/2],[8+size/2,y+size/2,8+sign*spread+size/2],'trim')
                head('stud_tip',[7.65,y-.35,lo],[8.35,y+.35,hi],glass)
            if sides==8:
                for s in (-1,1):
                    for q in (-1,1):head('stud_corner',[8+s*(spread-.12)-.5,y+.25,8+q*(spread-.12)-.5],[8+s*(spread-.12)+.5,y+1.05,8+q*(spread-.12)+.5],glass)
        for j in range(2+idx%2):
            y=start+hh*(j+.2)/(2+idx%2)
            head('head_band',[8-core/2-.2,y,8-core/2-.2],[8+core/2+.2,y+.55,8+core/2+.2],'trim')
        w.mace_openings=0
    head('head_lower_cap',[8-core/2-.3,start-.5,8-core/2-.3],[8+core/2+.3,start+.15,8+core/2+.3],'trim')
    head('head_upper_cap',[8-core/2-.3,top-.15,8-core/2-.3],[8+core/2+.3,top+.5,8+core/2+.3],'trim')
    cap=d[12]
    for j in range(3 if cap in ('crown','star','sun','wing','fork') else 2):
        size=max(.6,core*(.8-j*.25));y=top+.45+j*.4
        head('crown_'+cap,[8-size/2,y,8-size/2],[8+size/2,y+.45,8+size/2],'crystal_blade' if m['gem'] else 'engraved')
    if cap in ('crown','fork','wing','star','sun'):
        for s in (-1,1):head('crown_prong',[8+s*(core*.40)-.3,top+.3,7.65],[8+s*(core*.40)+.3,top+1.25,8.35],glass)
    for p in w.boxes+w.meshes:
        if p['name'].startswith('p15_'):p['name']='m18_'+p['name'][4:]
    w.v2_role='v18_'+kind+'_'+shape+'_'+str(sides)+'_'+pattern

def fit(w,display):
    """Vanilla hand location, with a forward presentation for the long pole."""
    import numpy as np
    sx=.8+.2*w.m['width'];sy=.8+.2*w.m['length'];x,y,z=w.katana_grip
    grip=np.array([(x-8)*sx+w.shift[0],y*sy+w.shift[1]-8,z-8+w.shift[2]])
    def ry(a):
        a=math.radians(a);return np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]])
    def rz(a):
        a=math.radians(a);return np.array([[math.cos(a),-math.sin(a),0],[math.sin(a),math.cos(a),0],[0,0,1]])
    for view,vanangle,angle,t,scale in [('thirdperson',55,10,[0,4,.5],.85),('firstperson',25,62 if DESIGNS[w.m['id']][6]=='kanabo' else 35,[1.13,3.2,1.13],.68)]:
        vanilla=ry(-90)@rz(vanangle);rotation=ry(-90)@rz(angle)
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            native=np.array(t,dtype=float);native[0]*=sign
            anchor=native+scale*(vanilla@np.array([-4.5,-4.5,0]));result=anchor-scale*(rotation@grip);result[0]*=sign
            display[view+'_'+hand]={'rotation':[0,-90*sign,angle*sign],'translation':[round(float(q),5) for q in result],'scale':[scale]*3}


def paint(w,h,role,mat,face,frame,ident,part):
    from greatsword_v9 import paint as base
    from generate_weapons import mix,bright
    from PIL import Image
    d=DESIGNS[mat['id']];name='g9_grip' if ident in ('m18_grip','m18_second_grip') else 'g9_'+ident[4:]
    im=base(w,h,role,mat,face,frame,name,part,hilt_profile(mat['id']));p=mat['palette'];idx=list(DESIGNS).index(mat['id'])
    is_head=ident.startswith(('m18_head','m18_fin','m18_stud','m18_crown'))
    if ident=='m18_shaft' or role=='wood':
        tone={'ash':(111,87,59),'dark':(64,47,35),'redwood':(112,58,37),'ebony':(33,29,43),'ivory':(164,158,126),'charred':(40,30,28),'forest':(44,65,43),'frost':(100,132,143),'astral':(36,39,68),'abyss':(31,49,63),'violet':(57,39,65)}[d[10]]
        for y in range(h):
            for x in range(w):im.putpixel((x,y),(*bright(tone,1.08 if x==0 else .85 if y%7==idx%5 else .96),255))
    if is_head:
        for y in range(h):
            for x in range(w):
                c=im.getpixel((x,y))[:3]
                if role in ('blade','crystal_blade','glass','edge'):
                    c=mix(p['metal'],p['ivory'],.42) if role in ('edge','glass') else mix(p['metal'],p['edge'],.12)
                    yy=round(part['to'][1]-y-.5)
                    if role not in ('edge','glass') and yy%7 in (idx%5,idx%5+1):c=mix(c,p['edge'],.28)
                    if face in ('east','west'):c=bright(c,.85)
                    if mat['gem']:c=mix(c,p['accent'],.20 if (x//2+y//4+idx)%3 else .40)
                    if mat['id']=='bismuth':c=mix(c,[(206,138,188),(110,196,211),(213,177,99),(133,128,208)][(y//3+x//2)%4],.40)
                    if mat['id']=='damascus_steel' and (y//2+x)%4==0:c=mix(c,p['edge'],.35)
                if magical(mat) and (x+y//2+idx)%9 in (0,1):c=mix(c,p['accent'],.35+.30*math.sin((frame+y*.15)*math.pi/8)**2)
                if ident=='m18_head_core' and h>6 and w>2:
                    if x in (w//2-1,w//2):c=mix(c,p['edge'],.18)
                    if magical(mat):
                        marks={(0,0),(1,0),(0,1),(0,2),(1,2),(1,3)}
                        if (x-w//2,(y+idx)%7) in marks:c=mix(p['accent'],p['ivory'],.25+.20*math.sin(frame*math.pi/8)**2)
                im.putpixel((x,y),(*c,228 if role=='glass' else 255))
    return im

def finish_pbr(albedo,normal,specular,mat,frame,part):
    from greatsword_v9 import finish_pbr as base
    if part['name'].startswith(('m18_head','m18_fin','m18_stud','m18_crown')):
        return base(albedo,normal,specular,mat,frame,dict(part,greatsword_spec={}))
    return normal,specular
