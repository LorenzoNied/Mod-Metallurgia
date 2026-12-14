"""Idempotent integration of the texture plugin with a supported project generator."""
import ast
import hashlib
import os
from pathlib import Path
import sys
import uuid


def integrate(project=None):
    root = Path(project or Path(__file__).resolve().parents[2]).resolve()
    target = root / 'tools/generate_weapons.py'
    source = target.read_text(encoding='utf8')
    tree = ast.parse(source)
    bake = next((node for node in tree.body if isinstance(node, ast.FunctionDef) and node.name == 'bake'), None)
    if bake is None:
        raise ValueError('Gerador incompatível: função bake não encontrada.')
    arguments = {arg.arg for arg in bake.args.args}
    if {'asset_sink', 'frames_override'} <= arguments:
        return False
    markers = ('def bake(weapon,write=True):', ' for atlas_size in (64,128,256):',
               " if write:\n  dest=ASSETS/f'textures/item/{path}.png'")
    if not all(source.count(marker) == 1 for marker in markers):
        raise ValueError('Esta revisão do gerador precisa de integração manual. Nenhum arquivo foi alterado.')
    result = source.replace(markers[0], 'def bake(weapon,write=True,asset_sink=None,frames_override=None):')
    result = result.replace(markers[1], ' if frames_override is not None:\n  if frames_override not in (1,8):raise ValueError("Texture frames must be 1 or 8")\n  frames=frames_override\n'+markers[1])
    result = result.replace(markers[2], " if asset_sink is not None:\n  asset_sink.update(normal=normal,specular=specular,frames=frames,regions=[dict(role=b['role'],x=x,y=y,width=iw,height=ih) for b,face,x,y,iw,ih,pw,ph in faces])\n if write:\n  dest=ASSETS/f'textures/item/{path}.png'")
    ast.parse(result)
    backup = root / 'work/weapon_textures/installation' / (hashlib.sha256(target.read_bytes()).hexdigest() + '.py')
    backup.parent.mkdir(parents=True, exist_ok=True)
    if not backup.exists():
        backup.write_bytes(target.read_bytes())
    temporary = target.with_name(target.name + '.' + uuid.uuid4().hex + '.tmp')
    try:
        temporary.write_text(result, encoding='utf8')
        os.replace(temporary, target)
    finally:
        temporary.unlink(missing_ok=True)
    return True


if __name__ == '__main__':
    try:
        print('Integração instalada.' if integrate() else 'Integração já disponível.')
    except (OSError, ValueError) as exc:
        sys.exit(str(exc))
