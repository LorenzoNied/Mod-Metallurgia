"""Individual voxel tsuba blueprints for fantasy metals, gemstones and crystals.

Each blueprint is a different occupied-cell silhouette, including its windows.
The flat guard stays perpendicular to the blade, above the vanilla hand anchor.
"""
# # metal, + trim, o inset gemstone, * luminous inlay, c/w cold/warm inlay.
# Dots are real openings. The shared center bore clears the tsuka and tang.
BLUEPRINTS={
 'brasanium':('Chama partida',
 '..+.....+../.##.....##./.##o...o##./..##...##../...#####.../..##...##../.##.....##./##o.....o##/.###+++###./..#######../....+++....'),
 'umbralium':('Lua crescente',
 '...++++..../..##......./.##......../##.....++../#o....###../##....#o#../.##...###../..##...++../...##....../....####++./.....++++..'),
 'astralium':('Rosa dos astros',
 '.....*...../.....+...../..+..#..+../...#####.../..##...##../*+##...##+*/..##...##../...#####.../..+..#..+../.....+...../.....*.....'),
 'orichalcum':('Duas mares',
 '....+++..../.####o##.../##....###../#......##../#o.....+.../##.....##../.###....##./..##.....o#/...+.....##/..###....##/...##o####./....+++....'),
 'mithril':('Penas de geada',
 '..+.....+../.##.....##./##o.....o##/.###...###./..##...##../...##.##.../..##...##../.###...###./##o.....o##/.##.....##./..+.....+..'),
 'adamantite':('Mandibula draconica',
 '+.........+/##.......##/.##o...o##./..##...##../.###...###./##.......##/.###...###./..##...##../...#####.../....###..../.....+.....'),
 'luminium':('Broto luminoso',
 '.....o...../....###..../...##+##.../.+##...##+./##o.....o##/.###...###./..##...##../...#####.../..o..+..o../.....+...../.....o.....'),
 'ignite':('Cratera vulcanica',
 '.+...+...+./.##..#..##./..##o#o##../...##.##.../.###...###./##.......##/##o.....o##/.##.....##./..#######../...####..../....+++....'),
 'glacite':('Tres lancas de gelo',
 '..o..+..o../..#..#..#../.###.#.###./..#######../...##.##.../++##...##++/...##.##.../..#######../..#..#..#../..o..#..o../.....+.....'),
 'umbrite':('Garra do eclipse',
 '.......++../.....####../...###..##/..##.....o#/###.......#/#o#.......#/###.....##./..##...##../...#####.../.###......./+..........'),
 'solarite':('Coroa de oito raios',
 '..+..o..+../...##+##.../+.#######.+/.##.....##./.##.....##./o+#.....#+o/.##.....##./.##.....##./+.#######.+/...##+##.../..+..o..+..'),
 'fulgurite':('Raio escalonado',
 '........+../......###../....####.../..####...../###..#..+../.#o#...###./..+#..###../.....####../...####..../..###....../.+.........'),
 'abyssite':('Barbatanas abissais',
 '.++.....++./###.....###/#o##...##o#/.###...###./..##...##../###.....###/.##.....##./..###.###../...##o##.../..##...##../.++.....++.'),
 'resolvite':('Bastiao vazado',
 '.##..+..##./.##..#..##./.#########./..#.....#../+##.....##+/###.....###/+##.....##+/..#.....#../.#########./.##..o..##./.++.....++.'),
 'couragite':('Asas do leao',
 '++.......++/###.....###/.###...###./..##o.o##../...##.##.../..###.###../.##.....##./##.......##/.##.....##./..#######../...++o++...'),
 'furorite':('Presas carmesins',
 '.+.......+./.##.....##./..##o.o##../...#####.../###.....###/#o#.....#o#/###.....###/..##...##../.##.....##./##.......##/+.........+'),
 'esperite':('Ramos da esperanca',
 'o....+....o/##...#...##/.##o.#.o##./..#######../...##.##.../..##...##../.##.....##./.###...###./..##o.o##../...#####.../.....o.....'),
 'aurorite':('Astrolabio da aurora',
 '....+++..../..###o###../.##.....##./.##..+..##./##.##.##.##/+#.#...#.#+/##.##.##.##/.##..+..##./.##.....##./..###o###../....+++....'),
 'vaporite':('Chama e gelo opostos',
 'c+........./###......w+/.###....###/..##w..###./...##.##.../..##...##../.###..c##../###....###./+w......###/.........+c/...........'),
 'eclipsite':('Dois crescentes',
 '..++++...../.###o##..../##....##.../#......##../##......#o./.##.....##./.o#......##/..##......#/...##....##/....##o###./.....++++..'),
 'tempestite':('Catavento da tormenta',
 '...+###..../...#o##..../...#..#..../..##..##+++/###.....#o#/##o.....###/+++##..##../....#..#.../....##o#.../....###+.../...........'),
 'jade':('Disco bi entalhado',
 '...+++++.../..##...##../.##.o.o.##./##.#####.##/+#.#...#.#+/+#.#...#.#+/+#.#...#.#+/##.#####.##/.##.o.o.##./..##...##../...+++++...'),
 'ruby':('Coracao lapidado',
 '..###.###../.##o###o##./##.......##/##.......##/.##.....##./..##...##../...##.##.../..#######../...#####.../....###..../.....o.....'),
 'sapphire':('Leque de tres mares',
 '..+.....+../.###...###./##o##.##o##/.##.###.##./..##...##../.##.....##./##.......##/###.....###/.###...###./..###o###../....+++....'),
 'topaz':('Asas do falcao',
 '+.........+/##.......##/.###...###./..###.###../...##o##.../..##...##../.###...###./##.......##/+..#####..+/....###..../.....+.....'),
 'emerald':('Pagoda de esmeralda',
 '...+++++.../..#######../.##o...o##./###.....###/.##.....##./###.....###/.##.....##./###.....###/.##o...o##./..#######../...+++++...'),
 'amethyst':('Geodo de tres prismas',
 '..o....+.../.###..###../.###.#####./..####o###./...##.##.../+###...###o/..##...##../.###...##../.##o####.../..#####..../...+++.....'),
 'quartz':('Prismas cruzados',
 '.....o...../....###..../...##.##.../..##...##../.##.....##./o##.....##o/.##.....##./..##...##../...##.##.../....###..../.....o.....'),
 'ethereal_crystal':('Asas de serafim',
 '+...........+/##.........##/.###.....###./..###...###../...##...##.../..##.....##../.###.....###./##o##...##o##/..###...###../...###+###.../.....*.....'),
 'blood_crystal':('Mandibula de cristal',
 '+o.......o+/###.....###/.##.....##./..##...##../###o...o###/#.........#/##.......##/.##.....##./..#######../...##+##.../....+++....'),
 'void_crystal':('Orbita fraturada',
 '..*..+++.../...###o##../..##....##./.##.....#o./+#.......##/##.......#+/.o#.....##./.##....##../..##o###.../...+++..*../...........'),
 'solar_crystal':('Disco imperial',
 '.....*...../..+..#..+../...#####.../.###o.o###./.##.....##./*##.....##*/.##.....##./.###o.o###./...#####.../..+..#..+../.....*.....'),
 'glacial_crystal':('Floco de seis presas',
 '..o..*..o../..#..#..#../.###.#.###./..#######../...##.##.../*###...###*/...##.##.../..#######../.###.#.###./..#..#..#../..o..*..o..'),
 'spirit_crystal':('Portal ritual',
 '.+++++++++./###o###o###/..##...##../..##...##../.###...###./##.......##/.###...###./..##...##../..#######../.##..*..##./.+.......+.'),
}


def cells(material):
    title,source=BLUEPRINTS[material];rows=source.split('/')
    width=max(map(len,rows));width+=1-width%2
    if len(rows)%2==0:rows.append('.')
    height=len(rows);result={}
    for y,row in enumerate(rows):
        row=row.center(width,'.')
        for x,c in enumerate(row):
            if c!='.':result[x-width//2,y-height//2]=c
    # The standard tang socket and its structural ring are common fittings.
    for x in range(-2,3):
        for y in range(-2,3):
            if abs(x)<2 and abs(y)<2:result.pop((x,y),None)
            elif (x,y) not in result:result[x,y]='+'
    # Connect a thin ornamental arm to the central plate with deliberate stems.
    todo=set(result);groups=[]
    while todo:
        group={min(todo)};todo.difference_update(group);queue=list(group)
        while queue:
            x,y=queue.pop()
            for p in ((x-1,y),(x+1,y),(x,y-1),(x,y+1)):
                if p in todo:todo.remove(p);group.add(p);queue.append(p)
        groups.append(group)
    groups.sort(key=lambda g:(-len(g),min(g)));connected=groups[0]
    for group in groups[1:]:
        _,a,b=min((abs(a[0]-b[0])+abs(a[1]-b[1]),a,b) for a in connected for b in group)
        x,y=a
        while (x,y)!=b:
            if x!=b[0]:x+=1 if b[0]>x else -1
            else:y+=1 if b[1]>y else -1
            if abs(x)<2 and abs(y)<2:
                raise ValueError((material,'ornament bridge crosses grip socket'))
            result.setdefault((x,y),'#');connected.add((x,y))
        connected.update(group)
    return result


def build(w,y):
    pattern=cells(w.m['id']);step=.5
    # Merge runs with the same material to avoid a cube per pixel.
    rows={}
    for (x,z),c in pattern.items():rows.setdefault(z,[]).append((x,c))
    for z,row in sorted(rows.items()):
        runs=[]
        for x,c in sorted(row):
            if runs and runs[-1][1]==x and runs[-1][2]==c:runs[-1]=(runs[-1][0],x+1,c)
            else:runs.append((x,x+1,c))
        for left,right,c in runs:
            role={'#':'metal','+':'trim','o':'gem','*':'rune','c':'gem','w':'gem'}[c]
            name='v6_guard_v8_'+('cold' if c=='c' else 'warm' if c=='w' else role)
            w.c(name,8+(left+right-1)*step/2,y,(right-left)*step,.5,role,z=8+z*step,d=step)
    # Low inset settings add relief on the top of the plate, away from the palm.
    for (x,z),c in sorted(pattern.items()):
        if c in ('o','*','c','w'):
            role='rune' if c=='*' else 'gem'
            name='v6_guard_v8_'+('cold' if c=='c' else 'warm' if c=='w' else 'inlay')
            w.c(name,8+x*step,y+.5,.32,.14,role,z=8+z*step,d=.32)
    w.guard_design=BLUEPRINTS[w.m['id']][0]
