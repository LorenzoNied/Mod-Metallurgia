"""Minecraft pixel materials and matching item/world models for the display furniture."""
from pathlib import Path
from PIL import Image,ImageDraw
import argparse,json

WOODS={'oak':(139,98,53),'spruce':(92,66,41),'dark_oak':(67,45,32)}
COLORS={'iron':(74,91,107),'brass':(169,121,48),'stone':(67,73,86),'velvet':(63,24,43),'glass':(166,215,234)}

def save(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,indent=2,ensure_ascii=False)+'\n',encoding='utf8')

def material(name,color):
    im=Image.new('RGBA',(32,32));draw=ImageDraw.Draw(im)
    wood=any(name.startswith(w+'_') for w in WOODS)
    for y in range(32):
        for x in range(32):
            delta=0
            if wood:
                plank=name.endswith('_planks');a,b=(y,x) if plank else(x,y)
                delta=-24 if a%8==0 else 15 if a%8==1 else 0
                if b%16 in (4+(a//4)%3,11-(a//3)%2):delta-=8
                if a%8==5 and b%16 in (7,8,9):delta+=6
            elif name=='iron':
                delta=14 if y in (0,1) or x==0 else -16 if y==31 or x==31 else 4 if (x+2*y)%17==0 else 0
            elif name=='brass':
                delta=29 if x in (1,2) or y==1 else -24 if x in (29,30) or y==30 else 6 if (x+y)%13==0 else 0
            elif name=='stone':
                border=y%16==0 or (x+(16 if y>=16 else 0))%32==0
                delta=-25 if border else 15 if y%16==1 else 4 if (x+3*y)%19==0 else 0
            elif name=='velvet':delta=4 if (x+y)%6==0 else -3 if (x-y)%7==0 else 0
            rgba=tuple(max(0,min(255,c+delta)) for c in color)+(255,)
            if name=='glass':
                alpha=9
                rgba=(*color,alpha)
            im.putpixel((x,y),rgba)
    if wood:
        # Sparse squared knots; visible wood grain rather than repeated emblems.
        shade=tuple(max(0,c-19) for c in color)+(255,)
        if name.endswith('_planks'):
            draw.rectangle((20,11,24,13),outline=shade);draw.point((22,12),fill=shade)
        else:draw.line([(11,7),(11,11),(13,13),(13,19),(11,21),(11,27)],fill=shade,width=1)
    smooth,metal=(37,10) if wood else {'iron':(169,230),'brass':(205,231),'stone':(32,10),'velvet':(12,10),'glass':(246,10)}[name]
    return im,Image.new('RGBA',(32,32),(128,128,255,255)),Image.new('RGBA',(32,32),(smooth,metal,0,0))

def case_parts(half=.9,top=2.75):
    left,right=.5-half,.5+half;out=[]
    def box(m,*v):out.append((m,list(v[:3]),list(v[3:])))
    box('stone',left-.14,0,left-.14,right+.14,.09,right+.14)
    box('stone',left-.09,.09,left-.09,right+.09,.20,right+.09)
    box('stone',left-.035,.20,left-.035,right+.035,.28,right+.035)
    box('velvet',left+.055,.28,left+.055,right-.055,.30,right-.055)
    for x in (left,right):
        for z in (left,right):
            box('iron',x-.045,.28,z-.045,x+.045,top+.035,z+.045)
            box('brass',x-.065,.30,z-.065,x+.065,.405,z+.065)
            box('brass',x-.065,top-.125,z-.065,x+.065,top+.06,z+.065)
    for y in (.30,top-.09):
        box('iron',left,y,left-.045,right,y+.075,left+.045)
        box('iron',left,y,right-.045,right,y+.075,right+.045)
        box('iron',left-.045,y,left,left+.045,y+.075,right)
        box('iron',right-.045,y,left,right+.045,y+.075,right)
    box('brass',.395,.315,left-.065,.605,.44,left-.045)
    box('glass',left+.045,.375,left-.012,right-.045,top-.09,left+.012)
    box('glass',left+.045,.375,right-.012,right-.045,top-.09,right+.012)
    box('glass',left-.012,.375,left+.045,left+.012,top-.09,right-.045)
    box('glass',right-.012,.375,left+.045,right+.012,top-.09,right-.045)
    box('glass',left+.045,top-.035,left+.045,right-.045,top-.015,right-.045)
    return out

def case_item():
    faces=[];shift=8-(2.75+.06)*8
    for role,lo,hi in case_parts():
        x,y,z=lo;X,Y,Z=hi
        quads=[[[X,y,z],[x,y,z],[x,Y,z],[X,Y,z]],[[x,y,Z],[X,y,Z],[X,Y,Z],[x,Y,Z]],
               [[x,y,z],[x,y,Z],[x,Y,Z],[x,Y,z]],[[X,y,Z],[X,y,z],[X,Y,z],[X,Y,Z]],
               [[x,Y,z],[x,Y,Z],[X,Y,Z],[X,Y,z]],[[x,y,Z],[x,y,z],[X,y,z],[X,y,Z]]]
        for q in quads:
            faces.append(dict(texture=role,vertices=[[round(a*16,6),round(b*16+shift,6),round(c*16,6)] for a,b,c in q],uv=[[0,16],[16,16],[16,0],[0,0]]))
    slots={m:'metallurgia:block/display_v64/'+m for m in COLORS}
    slots['glass']={'sprite':slots['glass'],'force_translucent':True};slots['particle']=slots['stone']
    return dict(type='metallurgia:weapon_mesh',ambientocclusion=False,gui_light='side',textures=slots,elements=[],mesh_faces=faces,
        display={'gui':dict(rotation=[18,35,0],translation=[0,0,0],scale=[.27]*3),
                 'ground':dict(rotation=[0,0,0],translation=[0,4,0],scale=[.16]*3),
                 'thirdperson_righthand':dict(rotation=[0,0,0],translation=[0,3,0],scale=[.20]*3),
                 'firstperson_righthand':dict(rotation=[0,-90,0],translation=[1,2,0],scale=[.20]*3),
                 'fixed':dict(rotation=[0,180,0],translation=[0,0,0],scale=[.30]*3)})

def generate(root,out):
    main=out/'src/main/resources/assets/metallurgia';generated=out/'src/generated/resources/assets/metallurgia'
    directory=main/'textures/block/display_v64';directory.mkdir(parents=True,exist_ok=True)
    palettes={**{w+'_'+part:c for w,c in WOODS.items() for part in ('planks','log')},**COLORS}
    for name,color in palettes.items():
        for suffix,image in zip(('', '_n','_s'),material(name,color)):image.save(directory/(name+suffix+'.png'))
    for kind in ('wall_mount','shield_mount','katana_rack','armory_rack','pedestal','display_case'):
        relative=Path('src/main/resources/assets/metallurgia/models/block/display')/(kind+'.json')
        model=json.loads((root/relative).read_text(encoding='utf8'))
        for key,name in [('iron','iron'),('brass','brass'),('velvet','velvet')]:
            if key in model['textures']:model['textures'][key]='metallurgia:block/display_v64/'+name
        if kind=='display_case':model['elements']=[]
        save(out/relative,model)
    for wood in WOODS:
        for kind in ('wall_mount','shield_mount','katana_rack','armory_rack'):
            relative=Path('src/generated/resources/assets/metallurgia/models/block')/(wood+'_'+kind+'.json')
            model=json.loads((root/relative).read_text(encoding='utf8'))
            model['textures'].update({part:'metallurgia:block/display_v64/'+wood+'_'+part for part in ('planks','log')})
            save(out/relative,model)
    for kind in ('display_case','stone_pedestal'):
        relative=Path('src/generated/resources/assets/metallurgia/models/block')/(kind+'.json')
        model=json.loads((root/relative).read_text(encoding='utf8'))
        if kind=='display_case':model['textures'].update(base='metallurgia:block/display_v64/stone',glass='metallurgia:block/display_v64/glass')
        else:model['textures'].update(stone='metallurgia:block/display_v64/stone',top='metallurgia:block/display_v64/stone')
        save(out/relative,model)
    save(main/'models/item/display_case_v64.json',case_item())
    save(generated/'items/display_case.json',{'model':{'type':'minecraft:model','model':'metallurgia:item/display_case_v64'}})
    relative=Path('src/main/java/com/metallurgia/datagen/ModModelProvider.java')
    source=(root/relative).read_text(encoding='utf8')
    if 'block/display_v64/' not in source:
        source=source.replace('new Material(Identifier.withDefaultNamespace("block/" + wood.planksTexture()))','new Material(type.stacking()?Identifier.withDefaultNamespace("block/" + wood.planksTexture()):id("block/display_v64/"+wood.id()+"_planks"))')
        source=source.replace('new Material(Identifier.withDefaultNamespace("block/" + wood.logTexture()))','new Material(type.stacking()?Identifier.withDefaultNamespace("block/" + wood.logTexture()):id("block/display_v64/"+wood.id()+"_log"))')
        source=source.replace('new Material(Identifier.withDefaultNamespace("block/smooth_stone"))','new Material(id("block/display_v64/stone"))')
        source=source.replace('new Material(Identifier.withDefaultNamespace("block/glass"))','new Material(id("block/display_v64/glass"))')
        source=source.replace('new Material(Identifier.withDefaultNamespace("block/stone_bricks"))','new Material(id("block/display_v64/stone"))')
        source=source.replace('new Material(Identifier.withDefaultNamespace("block/mossy_stone_bricks"))','new Material(id("block/display_v64/stone"))')
        needle='''                    .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        });'''
        assert needle in source
        source=source.replace(needle,'''                    .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
            if(type==com.metallurgia.display.DisplayType.DISPLAY_CASE)
                blockModels.registerSimpleItemModel(block.get(),id("item/display_case_v64"));
        });''',1)
    path=out/relative;path.parent.mkdir(parents=True,exist_ok=True);path.write_text(source,encoding='utf8')
    return source

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--root',type=Path,default=Path(__file__).resolve().parents[1]);parser.add_argument('--out',type=Path)
    args=parser.parse_args();generate(args.root,args.out or args.root)
    print('Generated 11 pixel materials with PBR, wider glass-cabinet item and persistent furniture texture routes',flush=True)
