"""Katana-only revision: restrained sori, near-parallel edges, vanilla grip anchor.

The six concept studies precede this implementation. Museum references and
the vanilla 26.3 handheld transforms are recorded in docs/KATANAS_V6.md.
"""
import math
from PIL import Image

# blade length, handle length, blade width, small lateral bend, tsuba, hamon.
# Every material has its own construction/proportions, not a palette fallback.
DESIGNS={
 'tin':(29,7,2.5,.55,'square','straight'),
 'lead':(31,8,3.25,.60,'block','straight'),
 'zinc':(32,7.5,2.5,.65,'pierced','steps'),
 'silver':(35,8,2.5,.70,'moon','mist'),
 'nickel':(34,8,2.75,.65,'square','straight'),
 'cobalt':(40,9,2.5,.85,'bolt','steps'),
 'titanium':(42,9.5,2.25,.80,'pierced','straight'),
 'platinum':(37,8.5,2.75,.70,'mokko','mist'),
 'brasanium':(52,12,3,.95,'block','embers'),
 'umbralium':(45,10,2.75,.90,'moon','mist'),
 'tungsten':(47,11,3.5,.80,'block','straight'),
 'astralium':(63,14,2.75,1.20,'star','stars'),
 'chromium':(36,8,2.5,.60,'pierced','straight'),
 'bismuth':(38,9,3,.70,'terrace','steps'),
 'orichalcum':(43,10,2.75,.85,'mokko','tide'),
 'mithril':(57,13,2.5,1.05,'snow','mist'),
 'adamantite':(49,11,3.25,.90,'mokko','embers'),
 'luminium':(42,10,2.5,.75,'sun','mist'),
 'ignite':(59,13,3.25,1.10,'block','embers'),
 'glacite':(60,13.5,2.75,1.10,'snow','ice'),
 'umbrite':(55,12,3,1.00,'moon','mist'),
 'solarite':(58,12.5,3,1.00,'sun','sun'),
 'fulgurite':(56,12,2.5,1.05,'bolt','steps'),
 'abyssite':(54,12,3,1.00,'mokko','tide'),
 'resolvite':(53,12,3.25,.85,'block','straight'),
 'couragite':(51,11.5,3.25,.90,'sun','sun'),
 'furorite':(55,12.5,3.5,1.00,'mokko','embers'),
 'esperite':(56,12,2.75,1.00,'pierced','mist'),
 'gold':(32,8,2.75,.60,'sun','sun'),
 'copper':(30,7.5,2.75,.55,'square','straight'),
 'iron':(33,8,2.75,.65,'square','straight'),
 'bronze':(34,8.5,3,.65,'mokko','straight'),
 'brass':(35,8.25,2.75,.60,'pierced','steps'),
 'electrum':(39,9,2.75,.75,'sun','sun'),
 'steel':(41,9.5,3,.75,'square','straight'),
 'nickel_steel':(44,10,3.25,.80,'block','straight'),
 'tungsten_carbide':(58,13,3.5,.95,'terrace','straight'),
 'aurorite':(65,14.5,2.75,1.25,'star','stars'),
 'stainless_steel':(40,9,2.5,.70,'pierced','straight'),
 'damascus_steel':(46,10.5,3,.90,'mokko','folded'),
 'vaporite':(61,13.5,3.25,1.15,'snow','ice'),
 'eclipsite':(62,14,3.25,1.10,'moon','sun'),
 'tempestite':(64,14,3,1.20,'bolt','tide'),
 'jade':(38,9,3,.70,'mokko','straight'),
 'ruby':(41,10,3,.75,'sun','embers'),
 'sapphire':(44,10.5,2.75,.85,'mokko','tide'),
 'topaz':(43,10,2.75,.80,'sun','sun'),
 'emerald':(42,10.25,3,.75,'terrace','steps'),
 'amethyst':(45,10.5,2.75,.90,'moon','mist'),
 'quartz':(39,9.5,3,.70,'snow','straight'),
 'ethereal_crystal':(66,15,2.75,1.25,'star','mist'),
 'blood_crystal':(61,14,3.25,1.10,'mokko','embers'),
 'void_crystal':(68,15.5,3,1.30,'moon','stars'),
 'solar_crystal':(64,14.5,3.25,1.15,'sun','sun'),
 'glacial_crystal':(67,15,2.75,1.25,'snow','ice'),
 'spirit_crystal':(63,14,3,1.15,'terrace','steps'),
}

ANIMATED={'brasanium','ignite','mithril','glacite','astralium','aurorite',
          'umbralium','umbrite','solarite','fulgurite','vaporite','tempestite',
          'ethereal_crystal','blood_crystal','void_crystal','solar_crystal',
          'glacial_crystal','spirit_crystal'}

PIERCED={'steel','damascus_steel','umbralium','brasanium','astralium','aurorite',
         'adamantite','resolvite','esperite','eclipsite','tempestite',
         'ethereal_crystal','blood_crystal','void_crystal','solar_crystal',
         'glacial_crystal','spirit_crystal'}

def blade_width(design):
    length,_,width,*_=design
    if length<40:return max(1.5,math.floor(width*.68*2)/2)
    if length<50:return max(1.75,math.floor(width*.85*4)/4)
    return width

def magical(mat):return mat['id'] in ANIMATED or mat['legendary']

def handle_length(design):
    # The extra-long blades get a visibly longer two-hand tsuka, never thicker.
    return round(design[1]*(1.30 if design[0]>=50 else 1)*4)/4


def build(w):
    from weapon_fantasy_v5 import voxel
    m=w.m;length,_,width,bend,tsuba,hamon=DESIGNS[m['id']]
    width=blade_width(DESIGNS[m['id']])
    h=handle_length(DESIGNS[m['id']])
    w.hilt=h;w.katana_design=DESIGNS[m['id']]
    # The hand closes around the upper tsuka, under fuchi and tsuba. A nodachi
    # can have a much longer free lower handle without moving the hand to its end.
    w.katana_grip=[8,h-2.25,8]
    w.c('v6_tsuka',8,0,1.25,h-.65,'binding',d=1)
    w.c('v6_kashira',8,-.5,1.5,.75,'engraved',d=1.25)
    w.c('v6_fuchi',8,h-.9,1.5,.65,'engraved',d=1.25)
    g=h-.1
    span={'square':4,'block':4.5,'pierced':5,'moon':4.5,'mokko':5,
          'bolt':4.5,'terrace':5,'star':5,'sun':5,'snow':4.5}[tsuba]
    # Tsuba lies in X/Z, perpendicular to the blade's Y axis. It is a small
    # pierced plate, never a large loop running up and down the blade face.
    depth=3.5 if tsuba in ('mokko','sun','star') else 3
    from katana_guards_v8 import BLUEPRINTS,build as build_guard
    custom_guard=m['id'] in BLUEPRINTS
    if custom_guard:build_guard(w,g)
    else:
        for sign in (-1,1):
            w.c('v6_tsuba_side',8+sign*(span/2-.375),g,.75,.5,'trim',z=8,d=depth)
            w.c('v6_tsuba_rim',8,g,span-1.5,.5,'trim',z=8+sign*(depth/2-.375),d=.75)
    w.c('v6_seppa',8,g+.5,2,.25,'engraved',d=1.5)
    w.c('v6_habaki',8,g+.75,width,1.25,'trim',d=1)
    if custom_guard:pass
    elif tsuba in ('mokko','snow','terrace','block'):
        for sign in (-1,1):w.c('v6_tsuba_lobe',8+sign*span/2,g,1,.5,'engraved',d=1.5)
    elif tsuba in ('bolt','moon'):
        for sign in (-1,1):w.c('v6_tsuba_offset',8+sign*(span/2-.5),g,.75,.5,'engraved',z=8+sign*1.5,d=1)
    else:
        for sign in (-1,1):w.c('v6_tsuba_signet',8+sign*1.25,g+.5,.5,.25,'gem' if m['gem'] else 'trim',z=8+sign*.75,d=.5)
    start=g+1.75
    # Quantize whole rows rather than rounding both edges independently.
    # Independent rounding makes a constant-width curved strip gain/lose a
    # half-pixel at each turn, creating exactly the unwanted belly in the edge.
    from weapon_mesh import Polygon,unary_union
    step=.5;columns=math.ceil(width/step);width=columns*step;rows=[]
    for iy in range(math.floor(start/step),math.ceil((start+length)/step)):
        yy=(iy+.5)*step;t=max(0,min(1,(yy-start)/length))
        # Keep the upper spine straight through the kissaki. A rounding change
        # in its final row would otherwise leave a diagonal, disconnected pixel.
        center=8+bend*min(t,1-3/length)**2
        left=round((center-width/2)/step)*step
        count=columns
        if start+length-yy<3:
            count=max(1,math.ceil(columns*(max(0,start+length-yy)/3)**.65))
            if iy==math.ceil((start+length)/step)-1:count=1
            # Keep the upper/dorsal side all the way to the terminal point.
            # The lower cutting side rises into it, never the reverse.
            left+=(columns-count)*step
        rows.append(Polygon([(left,iy*step),(left+count*step,iy*step),
                             (left+count*step,(iy+1)*step),(left,(iy+1)*step)]))
    region=unary_union(rows);cuts=[]
    if m['id'] in PIERCED and width>=2.25:
        # Connected stepped T/L glyph openings, inspired by brush-stroke writing.
        # They do not claim a Japanese reading and contain no floating islands.
        for i in range(2):
            cy=round((start+3+i*3.5)*2)/2
            cx=round((8+bend*((cy-start)/length)**2)*2)/2
            cells=([(0,0),(0,1),(0,2),(-1,2)] if (w.index+i)%2 else
                   [(-1,0),(0,0),(0,1),(0,2)])
            shape=unary_union([Polygon([(cx+x*.5,cy+y*.5),(cx+(x+1)*.5,cy+y*.5),
                              (cx+(x+1)*.5,cy+(y+1)*.5),(cx+x*.5,cy+(y+1)*.5)]) for x,y in cells])
            if region.contains(shape.buffer(.45,join_style=2)):
                candidate=region.difference(shape)
                if candidate.geom_type=='Polygon':region=candidate;cuts.append(shape)
    voxel(w,'v6_katana_blade',region,'crystal_blade' if m['gem'] else 'blade',.65 if length<40 else .75 if length<50 else .85,
          glyphs=False,split=False,grid=.5)
    part=w.meshes[-1]
    part['cutouts']=len(cuts)
    part['translucent']=m['gem']
    part['light_emission']=10 if magical(m) else 0
    part['katana_spec']={'start':start,'length':length,'width':width,'bend':bend,'hamon':hamon,
                         'glyph_zone_end':start+11,'tip_side':'upper'}
    # One small, safely enclosed mineral signature near the habaki. Keep the
    # actual cutting edge clean; these are inlays, not repeated giant holes.
    if w.epic or m['gem']:
        w.c('v6_katana_menuki',8,h-4,.5,1,'gem' if m['gem'] else 'trim',z=7.42,d=.12)
    w.v2_role=('v8' if custom_guard else 'v7')+'_katana_'+('nodachi' if length>=50 else 'long' if length>=40 else 'classic')+'_'+tsuba


def fit(weapon,display):
    """Map the upper tsuka to the vanilla iron-sword handle's anchor.

    Vanilla texture handle center is (3.5,3.5,8); its diagonal blade axis is
    +45 degrees. Our blade is upright, so pre-rotate -45 degrees. Compensate
    translation around the grip, preserving vanilla rotation and display scale.
    ItemTransform.apply mirrors translation X and rotation Y/Z for the left hand.
    """
    import numpy as np
    sx=.8+.2*weapon.m['width'];sy=.8+.2*weapon.m['length']
    x,y,z=weapon.katana_grip
    grip=np.array([(x-8)*sx+weapon.shift[0],y*sy+weapon.shift[1]-8,z-8+weapon.shift[2]])
    def ry(a):
        a=math.radians(a);return np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]])
    def rz(a):
        a=math.radians(a);return np.array([[math.cos(a),-math.sin(a),0],[math.sin(a),math.cos(a),0],[0,0,1]])
    for view,zangle,translation,scale in [('thirdperson',55,[0,4,.5],.85),('firstperson',25,[1.13,3.2,1.13],.68)]:
        vanilla=ry(-90)@rz(zangle);rotation=vanilla@rz(-45)
        for hand,sign in [('righthand',1),('lefthand',-1)]:
            native=np.array(translation,dtype=float);native[0]*=sign
            anchor=native+scale*(vanilla@np.array([-4.5,-4.5,0]))
            result=anchor-scale*(rotation@grip)
            # Convert actual left-hand transform back to stored model fields.
            result[0]*=sign
            display[view+'_'+hand]={'rotation':[0,-90*sign,(zangle-45)*sign],
                'translation':[round(float(q),5) for q in result],'scale':[scale]*3}
    from sword_grip_v52 import KINDS,lift
    if weapon.kind in KINDS:lift(display)


def paint(w,h,role,mat,face,frame,ident,part):
    from generate_weapons import mix,bright
    p=mat['palette'];im=Image.new('RGBA',(w,h));pix=im.load()
    aliases={'binding':'cloth','engraved':'trim','blade':'metal','crystal_blade':'metal','gem':'accent','rune':'accent'}
    base=p.get(aliases.get(role,role),p['metal'])
    spec=part.get('katana_spec') if part else None
    transform=part.get('voxel_transform',[1,1,0,0]) if part else [1,1,0,0]
    hamon=DESIGNS[mat['id']][5];index=list(DESIGNS).index(mat['id'])
    for y in range(h):
        for x in range(w):
            color=base;tone=1
            if spec:
                xx=(part['from'][0]+x+.5-transform[2])/transform[0]
                yy=(part['to'][1]-y-.5-transform[3])/transform[1]
                t=max(0,min(1,(yy-spec['start'])/spec['length']))
                center=8+spec['bend']*t*t;bw=spec['width']
                across=1-(xx-(center-bw/2))/bw
                # The lower cutting edge rises to the upper dorsal point.
                color=mix(base,p['ivory'],.58) if across>.70 else mix(base,p['edge'],.32) if across<.26 else base
                tone=1.05 if across>.70 else .88 if across<.26 else .98
                if .45<across<.72 and int(yy)%7 in (0,1) and hamon not in ('straight','folded'):
                    color=mix(color,p['accent'],.4)
                if hamon=='folded' and (int(yy)//3+int(xx))%4==0:color=mix(color,p['edge'],.22)
                if hamon=='stars' and int(yy)%11==index%4 and .15<across<.48:color=mix(p['accent'],p['ivory'],.45)
                # Quiet one-pixel ornament, rather than noise across the blade.
                if .22<across<.52 and int(yy)%13 in (2,3):color=mix(color,p['trim'],.32)
                if mat['id'] in ANIMATED:
                    phase=(int(yy)//2-frame)%12
                    # A travelling narrow temper-line highlight; the metal stays still.
                    if across>.66 and phase in (0,1):
                        color=mix(p['accent'],p['ivory'],.40 if phase==0 else .16)
                        tone=1.2
                    # Sparse constellations and frost/fire marks pulse in place.
                    if .15<across<.56 and int(yy)%11==index%4:
                        pulse=.28+.52*math.sin((frame+int(yy)//11)*math.pi/8)**2
                        color=mix(base,mix(p['accent'],p['ivory'],.40),pulse)
                if mat['id']=='bismuth':color=mix(color,[(185,139,196),(112,190,204),(211,179,103)][int(yy//5)%3],.35)
                if mat['id']=='vaporite':color=mix(color,(113,217,255) if int(yy//5)%2 else (242,123,196),.35)
            elif ident=='v6_tsuka':
                # Interleaved two-texel diagonal weave, no raised bands in the palm.
                row=(y+index%3)%4
                opening=(row in (1,2) and x==(0 if row==1 else w-1))
                color=mix(p['ivory'],p['trim'],.15) if opening else mix(p['cloth'],p['edge'],.40)
                if mat['id']=='mithril':color=p['cloth'] if opening else mix(p['ivory'],p['metal'],.12)
                if y%9==4 and x==w//2:color=mix(p['trim'],p['accent'],.20)
            elif ident.startswith('v6_guard_v8_'):
                tone=1.16 if x==0 or y==0 else .73 if y==h-1 else .98
                if ident.endswith('cold'):color=(115,213,250)
                elif ident.endswith('warm'):color=(238,117,177)
                if role in ('gem','rune'):tone*=1+.12*math.sin(frame*math.pi/4)**2
            else:
                tone=1.12 if y==0 else .73 if y==h-1 else .96
                if role in ('gem','rune'):tone*=1+.12*math.sin(frame*math.pi/4)**2
            tone*= {'north':1,'south':.93,'east':.78,'west':.90,'up':1.08,'down':.64}[face]
            alpha=(212 if mat['crystal'] else 228) if spec and mat['gem'] else 255
            pix[x,y]=(*bright(color,tone),alpha)
    return im


def finish_pbr(albedo,normal,specular,mat,frame,part):
    """Blade-only LabPBR 1.3 gloss/emission; albedo alpha is separate opacity."""
    if 'katana_spec' not in part:return normal,specular
    for y in range(albedo.height):
        for x in range(albedo.width):
            r,g,b,a=specular.getpixel((x,y))
            if mat['gem']:
                r,g,b=238,12,115
                normal.putpixel((x,y),(128,128,255,245))
            if magical(mat):
                pulse=math.sin((frame+y*.12)*math.pi/4)**2
                # 255 means disabled in LabPBR; keep emission in 0..254.
                a=round(110+45*pulse)
                if (x+y//3)%7==0:a=round(195+35*pulse)
                r=max(r,224)
            specular.putpixel((x,y),(r,g,b,a))
    return normal,specular
