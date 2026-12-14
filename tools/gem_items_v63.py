"""Four original faceted Minecraft gem items, using Metallurgia's existing mesh loader.

Run after datagen. No Blender, image service or new client renderer is required.
"""
from pathlib import Path
import argparse
import hashlib
import json
import math
from PIL import Image

GEMS = {
    'ruby': dict(name='Rubi', color=(208, 32, 58), sides=8, rx=4.9, rz=3.7,
                 rings=[(2.1, .13), (5.6, 1), (7.2, 1), (11.0, .68), (12.2, .43)],
                 cut='coroa octogonal e pavilhão profundo'),
    'jade': dict(name='Jade', color=(63, 175, 106), sides=8, rx=4.15, rz=2.8,
                 rings=[(1.8, .52), (3.5, .91), (11.4, 1), (13.0, .65)],
                 cut='peça alongada de cantos chanfrados'),
    'sapphire': dict(name='Safira', color=(42, 85, 208), sides=6, rx=4.5, rz=3.8,
                 rings=[(2.1, .19), (4.0, .94), (9.2, 1), (13.1, .12)],
                 cut='prisma hexagonal com terminação facetada'),
    'topaz': dict(name='Topázio', color=(240, 168, 48), sides=6, rx=3.5, rz=2.85,
                 rings=[(1.0, .13), (3.5, .91), (10.3, 1), (14.7, .07)],
                 cut='prisma âmbar comprido com duas terminações'),
}


def dump(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf8')


def normal(vertices):
    a, b, c = vertices[:3]
    ab = [b[i] - a[i] for i in range(3)]
    ac = [c[i] - a[i] for i in range(3)]
    n = [ab[1]*ac[2]-ab[2]*ac[1], ab[2]*ac[0]-ab[0]*ac[2], ab[0]*ac[1]-ab[1]*ac[0]]
    length = math.sqrt(sum(v*v for v in n))
    assert length > 1e-6
    return [v/length for v in n]


def mesh(mid, spec):
    rings = []
    for y, scale in spec['rings']:
        if mid == 'jade':
            # A chamfered rectangular section, visibly different from the other prisms.
            outline = [(-.66, -1), (.66, -1), (1, -.55), (1, .55),
                       (.66, 1), (-.66, 1), (-1, .55), (-1, -.55)]
        else:
            outline = [(math.cos(math.tau*i/spec['sides'] + math.pi/8),
                        math.sin(math.tau*i/spec['sides'] + math.pi/8))
                       for i in range(spec['sides'])]
        rings.append([[round(8+x*spec['rx']*scale, 6), y,
                       round(8+z*spec['rz']*scale, 6)] for x, z in outline])
    faces = []
    for low, high in zip(rings, rings[1:]):
        for i in range(spec['sides']):
            j = (i+1) % spec['sides']
            faces.append([low[i], low[j], high[j], high[i]])
    for ring in (rings[0], rings[-1]):
        center = [8, ring[0][1], 8]
        for i in range(spec['sides']):
            faces.append([center, ring[i], ring[(i+1) % spec['sides']]])
    center = [8, sum(y for y, _ in spec['rings']) / len(rings), 8]
    result = []
    for i, vertices in enumerate(faces):
        n = normal(vertices)
        centroid = [sum(v[a] for v in vertices)/len(vertices) for a in range(3)]
        if sum(n[a]*(centroid[a]-center[a]) for a in range(3)) < 0:
            vertices = list(reversed(vertices))
        u, v = (i % 8)*16, (i//8)*16
        uv = ([[u+.5, v+15.5], [u+15.5, v+15.5], [u+8, v+.5]] if len(vertices) == 3
              else [[u+.5, v+15.5], [u+15.5, v+15.5], [u+15.5, v+.5], [u+.5, v+.5]])
        result.append(dict(vertices=vertices, uv=[[a/8, b/8] for a, b in uv]))
    return result


def textures(mid, spec, faces, directory):
    atlas = Image.new('RGBA', (128, 128))
    specular = Image.new('RGBA', (128, 128))
    normals = Image.new('RGBA', (128, 128))
    base = spec['color']
    for i, face in enumerate(faces):
        n = normal(face['vertices'])
        light = max(-1, min(1, n[0]*-.42+n[1]*.68+n[2]*-.60))
        # Crisp painted planes, restricted palette and broad pixel streaks.
        tone = .76 + light*.22
        for y in range(16):
            for x in range(16):
                streak = ((x + y//4 + i*3) % 13)
                delta = .045 if streak in (0, 1) else (-.035 if streak == 7 else 0)
                if mid == 'jade':
                    delta = (.065 if ((y//3 + x//5+i) % 4 == 0) else -.015)
                border = (x == 0 or y == 15)
                highlight = i % 3 != 1 and 2 <= y <= 9 and x == 2+y//5
                if border:
                    delta -= .09
                if highlight and light > -.4:
                    delta += .23
                value = max(.3, min(1.2, tone+delta))
                rgb = [min(255, round(c*value + max(0, value-.91)*145)) for c in base]
                # Occasional two-pixel inclusions, never smooth gradients or random noise.
                if (x, y) in ((10, 10), (11, 10)) and i % 5 == 0:
                    rgb = [min(255, c+23) for c in rgb]
                px, py = (i % 8)*16+x, (i//8)*16+y
                atlas.putpixel((px, py), (*rgb, 255))
                # LabPBR: smooth dielectric crystal, no metallic flag or emission.
                specular.putpixel((px, py), (226 if highlight else 204, 10, 0, 0))
                normals.putpixel((px, py), (128, 128, 255, 255))
    directory.mkdir(parents=True, exist_ok=True)
    atlas.save(directory/(mid+'.png'))
    normals.save(directory/(mid+'_n.png'))
    specular.save(directory/(mid+'_s.png'))


def generate(root, out):
    main = out/'src/main/resources/assets/metallurgia'
    generated = out/'src/generated/resources/assets/metallurgia'
    from zipfile import ZipFile
    client = Path.home()/'.gradle/caches/fabric-loom/26.3/minecraft-client.jar'
    with ZipFile(client) as archive:
        native = json.loads(archive.read('assets/minecraft/models/item/generated.json'))
    report = {}
    for mid, spec in GEMS.items():
        faces = mesh(mid, spec)
        display = native['display']
        # ItemTransform.apply mirrors the shared vanilla transform for the left hand.
        display = json.loads(json.dumps(display))
        display['firstperson_lefthand'] = json.loads(json.dumps(display['firstperson_righthand']))
        display['thirdperson_lefthand'] = json.loads(json.dumps(display['thirdperson_righthand']))
        display['gui'] = dict(rotation=[20, 35, -12], translation=[0, 0, 0], scale=[.82]*3)
        model = {'type': 'metallurgia:weapon_mesh', 'ambientocclusion': False,
                 'gui_light': 'front', 'textures': {'atlas': 'metallurgia:item/gems_v63/'+mid,
                 'particle': 'metallurgia:item/'+mid}, 'elements': [], 'mesh_faces': faces,
                 'display': display, 'metallurgia:gem_cut': spec['cut']}
        dump(main/f'models/item/gems_v63/{mid}.json', model)
        dump(generated/f'items/{mid}.json', {'model': {'type': 'minecraft:model',
             'model': 'metallurgia:item/gems_v63/'+mid}})
        textures(mid, spec, faces, main/'textures/item/gems_v63')
        report[mid] = dict(name=spec['name'], faces=len(faces), cut=spec['cut'])
    # Keep the route through future datagen runs; other natural/magic gems stay as they are.
    relative = 'src/main/java/com/metallurgia/datagen/ModModelProvider.java'
    source = (root/relative).read_text(encoding='utf8')
    old = '            itemModels.generateFlatItem(ModItems.GEMS.get(gem).get(), ModelTemplates.FLAT_ITEM);'
    new = '''            if (gem == Metal.RUBY || gem == Metal.JADE || gem == Metal.SAPPHIRE || gem == Metal.TOPAZ) {
                itemModels.itemModelOutput.accept(ModItems.GEMS.get(gem).get(),
                        ItemModelUtils.plainModel(id("item/gems_v63/" + gem.id())));
            } else {
                itemModels.generateFlatItem(ModItems.GEMS.get(gem).get(), ModelTemplates.FLAT_ITEM);
            }'''
    if old in source and 'item/gems_v63/' not in source:
        source = source.replace(old, new, 1)
        source = source.replace('flat gem items, the chisel', 'faceted natural gems, other flat gems, the chisel')
    assert 'item/gems_v63/' in source
    path = out/relative
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(source, encoding='utf8')
    paths = [out/relative]
    for mid in GEMS:
        paths.extend([main/f'models/item/gems_v63/{mid}.json', generated/f'items/{mid}.json'])
        paths.extend(main/f'textures/item/gems_v63/{mid}{suffix}.png' for suffix in ('', '_n', '_s'))
    manifest = {p.relative_to(out).as_posix(): hashlib.sha256(p.read_bytes()).hexdigest() for p in paths}
    return report, manifest


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--root', type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument('--out', type=Path)
    args = parser.parse_args()
    output = args.out or args.root
    report, manifest = generate(args.root, output)
    print(json.dumps({'status': 'GENERATED', 'gems': report, 'files': len(manifest)}, ensure_ascii=False, indent=2))
