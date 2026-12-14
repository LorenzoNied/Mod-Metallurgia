"""Item pictures of the 7 fusions: ingot, nugget and "mix" (Mistura de fusão).

Run from the project folder:  python tools/generate_fusion_textures.py
Templates (already in the mod): vaporite_ingot.png, vaporite_nugget.png and coal_dust.png.
- ingot / nugget: the legendary-alloy ingot repainted in the fusion's color, with veins of its two materials;
- mix: the coal dust pile, each grain painted with one of the two materials (half and half).
Needs Pillow (pip install pillow).
"""
import os
import sys
from PIL import Image

ITEMS = sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/metallurgia/textures/item'

# fusion: (its color, material A color, material B color) - the colors of the Metal enum.
FUSIONS = {
    'astral_crystal': (0x8C7CE8, 0xCFF6FF, 0x3A1A5A),     # ethereal + void crystal
    'animic_crystal': (0xB0306A, 0x9A0A1E, 0x7FE0D0),     # blood + spirit crystal
    'prismatic_crystal': (0xF4E6B0, 0xFFC84A, 0xA8E8FF),  # solar + glacial crystal
    'ascendite': (0xE6FFF4, 0xE8E8F0, 0x7CFFC8),          # resolvite + esperite
    'valorite': (0xD8582A, 0xD4AF37, 0xB0102A),           # couragite + furorite
    'cataclysmite': (0x8E62E8, 0xE07AE0, 0x5A7AE0),       # vaporite + tempestite
    'infernite': (0x5A1E3A, 0x6A4A20, 0xFF4A10),          # eclipsite + ignite
}


def rgb(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)


def lum(p):
    return (0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2]) / 255


def shade(color, factor):
    return tuple(max(0, min(255, round(v * factor))) for v in color)


def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def repaint(template, base, vein_a, vein_b):
    """Keeps the template's light and dark (its shape) and paints it in base, with diagonal veins of a and b."""
    src = Image.open(template).convert('RGBA')
    pixels = [src.getpixel((x, y)) for y in range(16) for x in range(16) if src.getpixel((x, y))[3]]
    middle = sorted(lum(p) for p in pixels)[len(pixels) // 2] or 0.5
    out = Image.new('RGBA', src.size)
    for y in range(16):
        for x in range(16):
            p = src.getpixel((x, y))
            if not p[3]:
                continue
            factor = max(0.35, min(1.8, lum(p) / middle))
            c = shade(base, factor)
            band = (x + y) % 6
            if band == 0:
                c = mix(c, shade(vein_a, factor), 0.55)
            elif band == 3:
                c = mix(c, shade(vein_b, factor), 0.55)
            out.putpixel((x, y), c + (p[3],))
    return out


def grains(template, a, b):
    """The dust pile of the template, every grain one of the two materials."""
    src = Image.open(template).convert('RGBA')
    pixels = [src.getpixel((x, y)) for y in range(16) for x in range(16) if src.getpixel((x, y))[3]]
    middle = sorted(lum(p) for p in pixels)[len(pixels) // 2] or 0.2
    out = Image.new('RGBA', src.size)
    for y in range(16):
        for x in range(16):
            p = src.getpixel((x, y))
            if not p[3]:
                continue
            factor = max(0.55, min(1.5, lum(p) / middle))
            # 2x2 grains, a checker broken by a little hash so it does not look like a grid.
            pick = ((x // 2) + (y // 2) + ((x * 7 + y * 13) // 5)) % 2
            c = shade(a if pick == 0 else b, factor)
            out.putpixel((x, y), c + (p[3],))
    return out


def main():
    for fusion, (color, a, b) in FUSIONS.items():
        base, ca, cb = rgb(color), rgb(a), rgb(b)
        repaint(os.path.join(ITEMS, 'vaporite_ingot.png'), base, ca, cb).save(os.path.join(ITEMS, fusion + '_ingot.png'))
        repaint(os.path.join(ITEMS, 'vaporite_nugget.png'), base, ca, cb).save(os.path.join(ITEMS, fusion + '_nugget.png'))
        grains(os.path.join(ITEMS, 'coal_dust.png'), ca, cb).save(os.path.join(ITEMS, fusion + '_mix.png'))
        print('ok', fusion)


if __name__ == '__main__':
    main()
