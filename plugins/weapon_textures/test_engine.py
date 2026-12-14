"""Run: python -m unittest discover -s plugins/weapon_textures -p test_*.py -v"""
import hashlib
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import zipfile

from PIL import Image
import engine
import install


class TextureStudioTests(unittest.TestCase):
    def setUp(self):
        test_root = engine.WORK / 'tests'
        test_root.mkdir(parents=True, exist_ok=True)
        self.temp = tempfile.TemporaryDirectory(dir=test_root)
        self.folder = Path(self.temp.name)
        self.assertTrue(self.folder.resolve().is_relative_to(test_root.resolve()))
        self.addCleanup(self.temp.cleanup)

    def fixture(self, two=False):
        project = self.folder / 'project'
        model = project / 'src/main/resources/assets/metallurgia/models/item/weapons/iron/katana.json'
        engine.dump(model, dict(elements=[], mesh_faces=[]))
        job = self.folder / 'job'
        files = []
        for suffix in ('', '_n') if two else ('',):
            relative = f'assets/metallurgia/textures/item/weapons/iron/katana{suffix}.png'
            source = job / 'pack' / relative
            source.parent.mkdir(parents=True, exist_ok=True)
            source.write_bytes(b'new-' + suffix.encode())
            target = project / 'src/main/resources' / relative
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(b'old-' + suffix.encode())
            files.append(dict(path=relative, sha256=engine.digest(source)))
        manifest = dict(status='complete', files=files, models=[dict(path=model.relative_to(project).as_posix(), sha256=engine.digest(model))])
        path = job / 'manifest.json'
        engine.dump(path, manifest)
        return project, path

    def test_apply_and_restore_exact_bytes(self):
        project, manifest = self.fixture(two=True)
        before = {p: p.read_bytes() for p in (project / 'src').rglob('*') if p.is_file()}
        backup = engine.apply(manifest, project)
        self.assertEqual(engine.restore(backup, project), 2)
        self.assertTrue(all(p.read_bytes() == value for p, value in before.items()))

    def test_stale_model_blocks_application(self):
        project, manifest = self.fixture()
        model = next((project / 'src').rglob('*.json'))
        model.write_text('{}')
        with self.assertRaisesRegex(ValueError, 'modelo mudou'):
            engine.apply(manifest, project)

    def test_failed_application_rolls_back_every_file(self):
        project, manifest = self.fixture(two=True)
        before = {p: p.read_bytes() for p in (project / 'src').rglob('*.png')}
        original = engine.atomic
        calls = 0
        def fail_once(path, content):
            nonlocal calls
            if path.is_relative_to(project / 'src'):
                calls += 1
                if calls == 2:
                    raise OSError('simulated write failure')
            return original(path, content)
        with patch.object(engine, 'atomic', side_effect=fail_once):
            with self.assertRaises(OSError):
                engine.apply(manifest, project)
        self.assertTrue(all(p.read_bytes() == value for p, value in before.items()))

    def test_restore_does_not_overwrite_later_edits(self):
        project, manifest = self.fixture()
        backup = engine.apply(manifest, project)
        texture = next((project / 'src').rglob('*.png'))
        texture.write_bytes(b'user edit')
        with self.assertRaisesRegex(ValueError, 'alterado após'):
            engine.restore(backup, project)
        self.assertEqual(texture.read_bytes(), b'user edit')

    def test_restore_removes_new_files(self):
        project, manifest = self.fixture()
        texture = next((project / 'src').rglob('*.png'))
        texture.unlink()
        backup = engine.apply(manifest, project)
        engine.restore(backup, project)
        self.assertFalse(texture.exists())

    def test_path_traversal_and_external_models_are_rejected(self):
        for value in ('../outside.png', '/tmp/test.png', 'assets/metallurgia/textures/item/weapons/../../x.png', 'assets/metallurgia/models/item/x.png'):
            with self.assertRaises(ValueError):
                engine.texture_path(value)
        project, path = self.fixture()
        manifest = engine.read(path)
        manifest['models'][0]['path'] = '../../outside.json'
        engine.dump(path, manifest)
        with self.assertRaisesRegex(ValueError, 'Modelo fora'):
            engine.apply(path, project)

    def test_invalid_options_and_incomplete_jobs(self):
        for value in ({'frametime': 0}, {'frametime': True}, {'crystal_alpha': 256}, {'accent': '#xxx'}, {'surprise': 1}):
            with self.assertRaises(ValueError):
                engine.options(value)
        project, path = self.fixture()
        manifest = engine.read(path)
        manifest['status'] = 'generating'
        engine.dump(path, manifest)
        with self.assertRaises(ValueError):
            engine.apply(path, project)

    def test_default_bake_contract_is_unchanged_and_painter_is_restored(self):
        material = next(m for m in engine.generator.materials() if m['id'] == 'iron')
        weapon = engine.generator.Weapon(material, 'katana').generate()
        expected = engine.generator.bake(weapon, write=False)
        sink = {}
        actual = engine.generator.bake(weapon, write=False, asset_sink=sink)
        self.assertEqual(len(expected), 4)
        self.assertEqual(expected[0], actual[0])
        self.assertEqual(expected[1].tobytes(), actual[1].tobytes())
        self.assertEqual(sink['normal'].size, actual[1].size)
        original = engine.generator.paint
        with patch.object(engine.generator, 'bake', side_effect=RuntimeError('paint failure')):
            with self.assertRaises(RuntimeError):
                engine.render_state(material, 'katana', 0, engine.options())
        self.assertIs(engine.generator.paint, original)

    def test_animation_override_is_visible_and_static_override_has_one_frame(self):
        material = next(m for m in engine.generator.materials() if m['id'] == 'iron')
        _, animated, _, _, entry = engine.render_state(material, 'katana', 0, engine.options({'animation': 'on'}))
        self.assertEqual(entry['frames'], 8)
        self.assertNotEqual(animated.crop((0, 0, animated.width, animated.width)).tobytes(),
                            animated.crop((0, animated.width, animated.width, 2 * animated.width)).tobytes())
        material = next(m for m in engine.generator.materials() if m['id'] == 'spirit_crystal')
        _, static, normal, spec, entry = engine.render_state(material, 'katana', 0, engine.options({'animation': 'off', 'pbr': False}))
        self.assertEqual(static.width, static.height)
        self.assertEqual(spec.getchannel('A').getextrema(), (0, 0))
        self.assertEqual(normal.size, static.size)

    def test_export_preserves_live_models_and_textures_and_contains_no_models(self):
        live = engine.ASSETS / 'models/item/weapons/iron/katana.json'
        texture = engine.ASSETS / 'textures/item/weapons/iron/katana.png'
        before = (engine.digest(live), engine.digest(texture))
        manifest = engine.generate(['iron'], ['katana'], self.folder / 'export', {'animation': 'off'})
        data = engine.read(manifest)
        self.assertEqual(data['status'], 'complete')
        self.assertEqual(before, (engine.digest(live), engine.digest(texture)))
        with zipfile.ZipFile(manifest.parent / data['resource_pack']) as archive:
            self.assertIsNone(archive.testzip())
            self.assertFalse(any('/models/' in name for name in archive.namelist()))
            meta = json.loads(archive.read('pack.mcmeta'))
            self.assertEqual(meta['pack']['min_format'], [97, 1])
            animation = json.loads(archive.read('assets/metallurgia/textures/item/weapons/iron/katana.png.mcmeta'))
            self.assertEqual(animation['animation']['frames'], [0])

    def test_uv_mismatch_is_rejected_before_export(self):
        material = next(m for m in engine.generator.materials() if m['id'] == 'iron')
        data = engine.render_state(material, 'katana', 0, engine.options())
        data[0]['mesh_faces'][0]['uv'][0][0] += .125
        with patch.object(engine, 'render_state', return_value=data):
            with self.assertRaisesRegex(ValueError, 'UVs ou geometria'):
                engine.generate(['iron'], ['katana'], self.folder / 'mismatch')
        self.assertEqual(engine.read(self.folder / 'mismatch/manifest.json')['status'], 'failed')

    def test_installer_is_idempotent_and_keeps_a_backup(self):
        source = (engine.ROOT / 'tools/generate_weapons.py').read_text(encoding='utf8')
        legacy = source.replace('def bake(weapon,write=True,asset_sink=None,frames_override=None):', 'def bake(weapon,write=True):')
        legacy = legacy.replace(' if frames_override is not None:\n  if frames_override not in (1,8):raise ValueError("Texture frames must be 1 or 8")\n  frames=frames_override\n', '')
        legacy = legacy.replace(" if asset_sink is not None:\n  asset_sink.update(normal=normal,specular=specular,frames=frames,regions=[dict(role=b['role'],x=x,y=y,width=iw,height=ih) for b,face,x,y,iw,ih,pw,ph in faces])\n", '')
        project = self.folder / 'installation'
        target = project / 'tools/generate_weapons.py'
        target.parent.mkdir(parents=True)
        target.write_text(legacy, encoding='utf8')
        self.assertTrue(install.integrate(project))
        self.assertEqual(target.read_text(encoding='utf8'), source)
        self.assertFalse(install.integrate(project))
        self.assertEqual(len(list((project / 'work/weapon_textures/installation').glob('*.py'))), 1)


if __name__ == '__main__':
    unittest.main()
