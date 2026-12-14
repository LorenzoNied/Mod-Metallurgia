"""Fit stepped scabbards to the actual weapon faces in their raw item coordinates."""
import argparse
import json
import math
from pathlib import Path

import numpy as np

BLADE_ABOVE_GRIP = {"katana": 3.85, "rapier": 4.8, "longsword": 3.05, "dagger": 3.7, "stiletto": 3.7}
CUBOID_FACES = ((0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3))

def rotate(axis, angle):
    c, s = math.cos(math.radians(angle)), math.sin(math.radians(angle))
    return np.array({"x": ((1, 0, 0), (0, c, -s), (0, s, c)),
                     "y": ((c, 0, s), (0, 1, 0), (-s, 0, c)),
                     "z": ((c, -s, 0), (s, c, 0), (0, 0, 1))}[axis])

def faces(model):
    for face in model.get("mesh_faces", []):
        yield np.array(face["vertices"], dtype=float)
    for box in model.get("elements", []):
        v = np.array([[box["to" if x else "from"][0], box["to" if y else "from"][1], box["to" if z else "from"][2]]
                      for x in (0, 1) for y in (0, 1) for z in (0, 1)], dtype=float)
        rotation = box.get("rotation")
        if rotation:
            origin = np.array(rotation["origin"])
            if "axis" in rotation:
                axis, angle = rotation["axis"], rotation["angle"]
                relative = (v - origin) @ rotate(axis, angle).T
                if rotation.get("rescale"):
                    relative[:, [i for i in range(3) if i != "xyz".index(axis)]] /= abs(math.cos(math.radians(angle)))
            else:
                matrix = rotate("x", rotation.get("x", 0)) @ rotate("y", rotation.get("y", 0)) @ rotate("z", rotation.get("z", 0))
                relative = (v - origin) @ matrix.T
            v = relative + origin
        for face in CUBOID_FACES:
            yield v[list(face)]

def grip_y(model, family):
    if "metallurgia:grip_anchor" in model:
        return model["metallurgia:grip_anchor"][1]
    held = model["display"]["thirdperson_righthand"]
    x, y, z = held["rotation"]
    matrix = rotate("x", x) @ rotate("y", y) @ rotate("z", z)
    scale = np.array(held["scale"])
    # Invert the same vanilla grip target the weapon generator uses.
    vanilla = rotate("y", -90) @ rotate("z", 55)
    target = np.array([0, 4, .5]) + .85 * (vanilla @ np.array([-4.5, -4.5, 0]))
    grip = matrix.T @ (target - np.array(held["translation"])) / scale
    return 8 + grip[1] + (.5 if family in ("katana", "rapier", "longsword") else 0)

def scabbard(model, family):
    fs = [np.array([*f, *([f[-1]] * (4 - len(f)))]) for f in faces(model)]
    f = np.array(fs)
    coords = np.concatenate(fs)
    low, high = coords.min(axis=0), coords.max(axis=0)
    mouth = grip_y(model, family) + BLADE_ABOVE_GRIP[family]
    assert low[1] + 2 < mouth < high[1] - 4, (family, mouth, low, high)
    # Clip polygon edges to each band. Long diagonal faces must not widen every band.
    a = f.reshape((-1, 3))
    b = np.roll(f, -1, axis=1).reshape((-1, 3))
    dy = b[:, 1] - a[:, 1]
    rows = []
    for l, r in zip(np.linspace(mouth, high[1], 13)[:-1], np.linspace(mouth, high[1], 13)[1:]):
        points = [a[(l <= a[:, 1]) & (a[:, 1] <= r)]]
        for y in (l, r):
            crossing = ((a[:, 1] < y) & (b[:, 1] > y)) | ((a[:, 1] > y) & (b[:, 1] < y))
            t = (y - a[crossing, 1]) / dy[crossing]
            points.append(a[crossing] + t[:, None] * (b[crossing] - a[crossing]))
        p = np.concatenate(points)
        assert p.size, (family, l, r)
        # Keep a little clearance and enough material around the edge to read as leather.
        minimum, maximum = p.min(axis=0), p.max(axis=0)
        thickness = max((maximum[2] - minimum[2]) / 2 + .34, .64)
        center = (minimum[2] + maximum[2]) / 2
        rows.append([minimum[0] - .35, l, center - thickness,
                     maximum[0] + .35, r, center + thickness])
    rows[-1][4] += .55
    return [[round((v - 8) / 16, 6) for v in row] for row in rows]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--output", type=Path)
    args = parser.parse_args()
    assets = args.project / "src/main/resources/assets/metallurgia"
    output = args.output or assets / "weapon_scabbards.json"
    profiles = {}
    for model_file in sorted((assets / "models/item/weapons").glob("*/*.json")):
        family = model_file.stem
        if family not in BLADE_ABOVE_GRIP:
            continue
        model = json.loads(model_file.read_text(encoding="utf8"))
        profiles[model_file.parent.name + "/" + family] = scabbard(model, family)
    assert profiles
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(profiles, separators=(",", ":")) + "\n", encoding="utf8")
    print(f"Fitted {len(profiles)} scabbards to weapon geometry.")

if __name__ == "__main__":
    main()
