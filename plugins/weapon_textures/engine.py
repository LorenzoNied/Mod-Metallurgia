"""Texture-only authoring plugin for Metallurgia. No Minecraft runtime dependency."""
from __future__ import annotations

import argparse
import copy
import hashlib
import json
import math
import os
from pathlib import Path, PurePosixPath
import sys
import threading
import uuid
import zipfile
from datetime import datetime, timezone

from PIL import Image, ImageEnhance

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / 'tools'))
import generate_weapons as generator

ASSETS = ROOT / 'src/main/resources/assets/metallurgia'
WORK = ROOT / 'work/weapon_textures'
PRESETS = json.loads(Path(__file__).with_name('presets.json').read_text(encoding='utf8'))
LOCK = threading.RLock()
LABELS = dict(longsword='Espada longa', katana='Katana', rapier='Rapieira',
              greatsword='Espada grande', dagger='Adaga', stiletto='Estilete',
              pike='Pique', halberd='Alabarda', glaive='Glaiva', flanged_mace='Maça flangeada',
              warhammer='Martelo', war_axe='Machado de guerra', scythe='Foice',
              trident='Tridente', lance='Lança de cavaleiro', double_blade='Lâmina dupla',
              bow='Arco', crossbow='Besta', arrow='Flecha', shield='Escudo', scepter='Cetro', cleaver='Cutelo', pickaxe='Picareta', shovel='Pá', hoe='Enxada', axe='Machado', smith_hammer='Martelo do ferreiro', tongs='Tenaz')


def read(path):
    return json.loads(Path(path).read_text(encoding='utf-8-sig'))


def dump(path, value):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2), encoding='utf8')


def digest(path):
    return hashlib.sha256(Path(path).read_bytes()).hexdigest()


def catalog():
    inventory = read(ROOT / 'art/weapons/inventory.json')
    return dict(materials=generator.materials(), weapons=sorted({e['weapon'] for e in inventory}),
                pairs={(e['material'], e['weapon']) for e in inventory})


def layout_signature(model):
    # Only layout and geometry determine compatibility. Poses and atlas filenames do not.
    mesh = [dict(vertices=f['vertices'], uv=f['uv'], texture=f.get('texture', 'atlas'),
                 light_emission=f.get('light_emission', 0)) for f in model.get('mesh_faces', [])]
    value = dict(elements=model.get('elements', []), mesh_faces=mesh)
    return hashlib.sha256(json.dumps(value, sort_keys=True, separators=(',', ':')).encode()).hexdigest()


def states(kind):
    if kind == 'tongs':
        return [('tongs', 0), ('tongs_small', 0), ('tongs_medium', 0), ('tongs_large', 0)]
    if kind == 'bow':
        return [(kind, i) for i in range(9)]
    if kind == 'crossbow':
        return [(kind, i) for i in range(4)] + [('crossbow_arrow', 0), ('crossbow_firework', 0)]
    return [(kind, 0)]


def options(value=None):
    result = dict(preset='fantasy', animation='auto', frametime=8, crystal_alpha=228,
                  pbr=True, emission='auto', accent=None)
    if value:
        unknown = set(value) - set(result)
        if unknown:
            raise ValueError('Opções desconhecidas: ' + ', '.join(sorted(unknown)))
        result.update(value)
    if result['preset'] not in PRESETS or result['animation'] not in ('auto', 'on', 'off'):
        raise ValueError('Acabamento ou animação inválidos.')
    if result['emission'] not in ('auto', 'on', 'off'):
        raise ValueError('Brilho inválido.')
    for key, low, high in (('frametime', 1, 40), ('crystal_alpha', 32, 255)):
        if type(result[key]) is not int or not low <= result[key] <= high:
            raise ValueError(f'{key} deve ser inteiro entre {low} e {high}.')
    if type(result['pbr']) is not bool:
        raise ValueError('PBR deve ser verdadeiro ou falso.')
    if result['accent']:
        color = result['accent'].lstrip('#')
        if len(color) != 6:
            raise ValueError('Cor de destaque deve ter o formato #RRGGBB.')
        try:
            result['accent'] = '#' + bytes.fromhex(color).hex()
        except ValueError as exc:
            raise ValueError('Cor de destaque inválida.') from exc
    return result


def painter(original, config):
    style = PRESETS[config['preset']]
    depth = 0

    def paint(width, height, role, material, face, frame, ident, part=None):
        nonlocal depth
        depth += 1
        try:
            image = original(width, height, role, material, face, frame, ident, part)
            outer = depth == 1
        finally:
            depth -= 1
        if not outer:
            return image
        alpha = image.getchannel('A')
        rgb = ImageEnhance.Contrast(image.convert('RGB')).enhance(style['contrast'])
        rgb = ImageEnhance.Color(rgb).enhance(style['saturation'])
        shade = style['shade'] if role not in ('rune', 'gem', 'glass') else 1
        rgb = ImageEnhance.Brightness(rgb).enhance(shade)
        image = rgb.convert('RGBA')
        image.putalpha(alpha)
        accent = material['palette']['accent']
        if config['accent']:
            accent = tuple(bytes.fromhex(config['accent'][1:]))
        decorative = role in ('trim', 'engraved', 'rune', 'gem', 'crystal_blade', 'glass')
        pixels = image.load()
        mode = style['detail']
        for y in range(height):
            for x in range(width):
                r, g, b, a = pixels[x, y]
                if not a:
                    continue
                blend = style['tint'] if decorative else 0
                # Pixel motifs follow the surface; transparent holes and UVs stay intact.
                line = (mode == 1 and (x * 7 + y * 3) % 29 == 0 or
                        mode == 2 and x % 6 == 1 and y % 8 in (1, 2, 3) or
                        mode == 3 and (x + y // 2) % 7 == 0 or
                        mode == 4 and x % 5 == 0 and y % 6 in (1, 2, 4) or
                        mode == 5 and (x // 3 + y // 4) % 3 == 0)
                if decorative and line:
                    blend = min(.55, blend + .2)
                if config['animation'] == 'on' and decorative:
                    blend += .12 * (1 + math.sin(frame * math.pi / 4))
                color = tuple(round(c * (1 - blend) + t * blend) for c, t in zip((r, g, b), accent))
                if role == 'glass':
                    a = config['crystal_alpha']
                pixels[x, y] = (*color, a)
        return image
    return paint


def render_state(material, kind, draw, config):
    weapon = generator.Weapon(copy.deepcopy(material), kind, draw=draw).generate()
    sink = {}
    frames = None if config['animation'] == 'auto' else 8 if config['animation'] == 'on' else 1
    # The project's painting functions sometimes call each other; guard nested calls.
    with LOCK:
        original = generator.paint
        generator.paint = painter(original, config)
        try:
            model, albedo, _, entry = generator.bake(weapon, write=False, asset_sink=sink,
                                                    frames_override=frames)
        finally:
            generator.paint = original
    normal, spec = sink['normal'], sink['specular']
    if not config['pbr']:
        normal = Image.new('RGBA', albedo.size, (128, 128, 255, 255))
        spec = Image.new('RGBA', albedo.size, (0, 10, 0, 0))
    elif config['emission'] != 'auto':
        channel = spec.getchannel('A')
        if config['emission'] == 'off':
            channel.paste(0, (0, 0, *channel.size))
        else:
            for region in sink['regions']:
                if region['role'] not in ('rune', 'gem', 'glass', 'crystal_blade', 'engraved'):
                    continue
                for frame in range(sink['frames']):
                    y = region['y'] + frame * albedo.width
                    channel.paste(round(170 + 45 * math.sin(frame * math.pi / 4) ** 2),
                                  (region['x'], y, region['x'] + region['width'], y + region['height']))
        spec.putalpha(channel)
    return model, albedo, normal, spec, entry


def generate(material_ids, weapon_ids, output=None, config=None, progress=None, cancel=None):
    config = options(config)
    data = catalog()
    material_ids = [m['id'] for m in data['materials']] if material_ids == ['all'] else material_ids
    weapon_ids = data['weapons'] if weapon_ids == ['all'] else weapon_ids
    if set(material_ids) - {m['id'] for m in data['materials']} or set(weapon_ids) - set(data['weapons']):
        raise ValueError('Arma ou minério não encontrado no projeto.')
    pairs = [(m, k) for m in dict.fromkeys(material_ids) for k in dict.fromkeys(weapon_ids)
             if (m, k) in data['pairs']]
    if not pairs:
        raise ValueError('Nenhuma combinação disponível. Cetros usam apenas materiais compatíveis.')
    output = Path(output or WORK / 'exports' / (datetime.now().strftime('%Y%m%d-%H%M%S-') + uuid.uuid4().hex[:6])).resolve()
    if output.exists() and any(output.iterdir()):
        raise ValueError('Escolha uma pasta de saída vazia.')
    # Export must never write into the live assets, including through junctions.
    if output == ROOT or output.is_relative_to(ROOT / 'src'):
        raise ValueError('A saída deve ficar fora da pasta src. Use Aplicar depois da prévia.')
    output.mkdir(parents=True, exist_ok=True)
    manifest = dict(version=1, status='generating', options=config, files=[], models=[], previews=[],
                    project=str(ROOT), output=str(output), generated_states=0)
    dump(output / 'manifest.json', manifest)
    materials = {m['id']: m for m in data['materials']}
    total = sum(len(states(k)) for m, k in pairs)
    try:
        for mid, kind in pairs:
            for state_kind, draw in states(kind):
                if cancel and cancel.is_set():
                    raise InterruptedError('Geração cancelada. Os arquivos do mod não foram alterados.')
                name = state_kind + (f'_pulling_{draw-1}' if draw else '')
                live = ASSETS / f'models/item/weapons/{mid}/{name}.json'
                if not live.is_file():
                    raise ValueError(f'Modelo ausente: {mid}/{name}')
                model, albedo, normal, spec, entry = render_state(materials[mid], state_kind, draw, config)
                current = read(live)
                if layout_signature(model) != layout_signature(current):
                    raise ValueError(f'UVs ou geometria divergem do gerador: {mid}/{name}. Nenhuma textura foi aplicada.')
                with Image.open(ASSETS / f'textures/item/weapons/{mid}/{name}.png') as existing:
                    if existing.width != albedo.width:
                        raise ValueError(f'Atlas incompatível: {mid}/{name}')
                manifest['models'].append(dict(path=str(live.relative_to(ROOT)), sha256=digest(live)))
                for suffix, image in (('', albedo), ('_n', normal), ('_s', spec)):
                    relative = f'assets/metallurgia/textures/item/weapons/{mid}/{name}{suffix}.png'
                    path = output / 'pack' / relative
                    path.parent.mkdir(parents=True, exist_ok=True)
                    image.save(path)
                    manifest['files'].append(dict(path=relative, sha256=digest(path)))
                    meta = path.with_suffix('.png.mcmeta')
                    if entry['frames'] > 1:
                        dump(meta, dict(animation=dict(frametime=config['frametime'], interpolate=False,
                                                       width=albedo.width, height=albedo.width)))
                        manifest['files'].append(dict(path=relative + '.mcmeta', sha256=digest(meta)))
                    else:
                        # A static override also overrides any animation metadata supplied by the mod.
                        dump(meta, dict(animation=dict(frametime=config['frametime'], interpolate=False,
                                                       width=albedo.width, height=albedo.width, frames=[0])))
                        manifest['files'].append(dict(path=relative + '.mcmeta', sha256=digest(meta)))
                if draw == 0 and state_kind == kind:
                    preview = make_preview(output, mid, kind, model, albedo, config['frametime'])
                    manifest['previews'].append(preview)
                manifest['generated_states'] += 1
                if progress:
                    progress(manifest['generated_states'], total, f'{materials[mid]["name"]} · {LABELS.get(kind, kind)} · {name}')
        # Format taken from the project's Minecraft 26.3 version.json (97.1).
        dump(output / 'pack/pack.mcmeta', dict(pack=dict(description='Metallurgia — texturas de armas',
                                                       min_format=[97, 1], max_format=[97, 1])))
        with zipfile.ZipFile(output / 'metallurgia-texturas.zip', 'w', zipfile.ZIP_DEFLATED) as archive:
            for path in sorted((output / 'pack').rglob('*')):
                if path.is_file():
                    archive.write(path, path.relative_to(output / 'pack').as_posix())
        manifest['status'] = 'complete'
        manifest['resource_pack'] = 'metallurgia-texturas.zip'
        dump(output / 'manifest.json', manifest)
        return output / 'manifest.json'
    except Exception as exc:
        manifest.update(status='cancelled' if isinstance(exc, InterruptedError) else 'failed', error=str(exc))
        dump(output / 'manifest.json', manifest)
        raise


def make_preview(output, material, kind, model, albedo, frametime=8):
    sys.path.insert(0, str(ROOT / 'work/v5'))
    from preview import render
    folder = output / 'previews'
    folder.mkdir(exist_ok=True)
    name = material + '_' + kind
    first = albedo.crop((0, 0, albedo.width, albedo.width))
    canvas = Image.new('RGBA', (720, 500), '#202b3b')
    for i, yaw in enumerate((-25, 70)):
        picture = render(model, first, (352, 480), yaw=yaw, pitch=0)
        canvas.alpha_composite(picture, (8 + i * 360, 10))
    canvas.convert('RGB').save(folder / (name + '.png'))
    first.resize((512, 512), Image.Resampling.NEAREST).save(folder / (name + '_atlas.png'))
    frames = [albedo.crop((0, y, albedo.width, y + albedo.width)).resize((512, 512), Image.Resampling.NEAREST)
              for y in range(0, albedo.height, albedo.width)]
    if len(frames) > 1:
        frames[0].save(folder / (name + '.gif'), save_all=True, append_images=frames[1:], duration=50*frametime, loop=0, disposal=2)
    return dict(material=material, weapon=kind, image='previews/' + name + '.png',
                atlas='previews/' + name + '_atlas.png', animation='previews/' + name + '.gif' if len(frames) > 1 else None)


def texture_path(relative):
    pure = PurePosixPath(relative)
    if pure.is_absolute() or '..' in pure.parts or '\\' in relative or ':' in relative:
        raise ValueError('Caminho inválido no manifesto.')
    prefix = 'assets/metallurgia/textures/item/weapons/'
    if not relative.startswith(prefix) or not relative.endswith(('.png', '.png.mcmeta')):
        raise ValueError('O manifesto contém um arquivo que não é textura de arma.')
    return pure


def atomic(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_name(path.name + '.' + uuid.uuid4().hex + '.tmp')
    try:
        temporary.write_bytes(content)
        os.replace(temporary, path)
    finally:
        temporary.unlink(missing_ok=True)


def apply(manifest_path, project=None):
    project = Path(project or ROOT).resolve()
    manifest_path = Path(manifest_path).resolve()
    manifest = read(manifest_path)
    if manifest.get('status') != 'complete' or not manifest.get('files') or not manifest.get('models'):
        raise ValueError('Somente um lote concluído e validado pode ser aplicado.')
    pack = (manifest_path.parent / 'pack').resolve()
    changes = []
    for item in manifest['models']:
        path = (project / item['path']).resolve()
        if not path.is_relative_to(project / 'src/main/resources/assets/metallurgia/models/item/weapons'):
            raise ValueError('Modelo fora do projeto.')
        if digest(path) != item['sha256']:
            raise ValueError('O modelo mudou desde a geração. Gere a prévia novamente.')
    seen = set()
    for item in manifest['files']:
        relative = str(texture_path(item['path']))
        if relative in seen:
            raise ValueError('Arquivo duplicado no manifesto.')
        seen.add(relative)
        source = (pack / relative).resolve()
        target = (project / 'src/main/resources' / relative).resolve()
        if not source.is_relative_to(pack) or not target.is_relative_to(project / 'src/main/resources/assets/metallurgia/textures/item/weapons'):
            raise ValueError('Caminho de textura fora do projeto.')
        if digest(source) != item['sha256']:
            raise ValueError('Textura exportada foi modificada: ' + relative)
        changes.append((relative, target, source.read_bytes(), target.read_bytes() if target.exists() else None))
    backup = project / 'work/weapon_textures/backups' / (datetime.now().strftime('%Y%m%d-%H%M%S-') + uuid.uuid4().hex[:8])
    backup.mkdir(parents=True)
    record = dict(version=1, project=str(project), files=[])
    for relative, target, content, before in changes:
        if before is not None:
            atomic(backup / relative, before)
        record['files'].append(dict(path=relative, existed=before is not None,
                                    before=hashlib.sha256(before).hexdigest() if before is not None else None,
                                    after=hashlib.sha256(content).hexdigest()))
    dump(backup / 'backup.json', record)
    try:
        for relative, target, content, before in changes:
            atomic(target, content)
    except Exception:
        for relative, target, content, before in changes:
            if before is None:
                target.unlink(missing_ok=True)
            else:
                atomic(target, before)
        raise
    return backup / 'backup.json'


def restore(backup_path, project=None):
    backup_path = Path(backup_path).resolve()
    record = read(backup_path)
    project = Path(project or ROOT).resolve()
    if Path(record['project']).resolve() != project:
        raise ValueError('O backup pertence a outro projeto.')
    changes = []
    for item in record['files']:
        relative = str(texture_path(item['path']))
        target = (project / 'src/main/resources' / relative).resolve()
        if not target.is_relative_to(project / 'src/main/resources/assets/metallurgia/textures/item/weapons'):
            raise ValueError('Destino do backup fora do projeto.')
        if not target.exists() or digest(target) != item['after']:
            raise ValueError('Arquivo alterado após a aplicação; restauração interrompida: ' + relative)
        source = (backup_path.parent / relative).resolve()
        if item['existed'] and (not source.is_relative_to(backup_path.parent) or digest(source) != item['before']):
            raise ValueError('Backup inválido: ' + relative)
        changes.append((target, source.read_bytes() if item['existed'] else None, target.read_bytes()))
    try:
        for target, before, after in changes:
            target.unlink() if before is None else atomic(target, before)
    except Exception:
        for target, before, after in changes:
            atomic(target, after)
        raise
    return len(changes)


def main():
    if hasattr(sys.stdout, 'reconfigure'):
        sys.stdout.reconfigure(encoding='utf8')
    parser = argparse.ArgumentParser(description='Ateliê de Texturas de Armas — Metallurgia')
    commands = parser.add_subparsers(dest='command', required=True)
    commands.add_parser('list')
    generate_parser = commands.add_parser('generate')
    generate_parser.add_argument('--material', default='iron')
    generate_parser.add_argument('--weapon', default='katana')
    generate_parser.add_argument('--preset', choices=PRESETS, default='fantasy')
    generate_parser.add_argument('--animation', choices=('auto', 'on', 'off'), default='auto')
    generate_parser.add_argument('--emission', choices=('auto', 'on', 'off'), default='auto')
    generate_parser.add_argument('--frametime', type=int, default=8)
    generate_parser.add_argument('--crystal-alpha', type=int, default=228)
    generate_parser.add_argument('--accent')
    generate_parser.add_argument('--no-pbr', action='store_true')
    generate_parser.add_argument('--output', type=Path)
    for name, argument in (('apply', '--manifest'), ('restore', '--backup')):
        commands.add_parser(name).add_argument(argument, required=True, type=Path)
    args = parser.parse_args()
    try:
        if args.command == 'list':
            data = catalog()
            print(json.dumps(dict(materials=[dict(id=m['id'], name=m['name']) for m in data['materials']],
                                  weapons={k: LABELS.get(k, k) for k in data['weapons']}, presets=PRESETS), ensure_ascii=False, indent=2))
        elif args.command == 'generate':
            config = {k: getattr(args, k) for k in ('preset', 'animation', 'emission', 'frametime', 'crystal_alpha', 'accent')}
            config['pbr'] = not args.no_pbr
            print(generate(args.material.split(','), args.weapon.split(','), args.output, config,
                           lambda done, total, text: print(f'{done}/{total} {text}', flush=True)))
        elif args.command == 'apply':
            print('Backup:', apply(args.manifest))
        else:
            print('Arquivos restaurados:', restore(args.backup))
    except (ValueError, OSError, InterruptedError) as exc:
        parser.exit(1, str(exc) + '\n')


if __name__ == '__main__':
    main()
