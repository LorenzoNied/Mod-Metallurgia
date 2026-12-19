// Inventory icons for the forged weapons and tools: each metal's 3D hand model (models/item/weapons/<metal>/<kind>.json)
// seen from its flat side, turned diagonal like the vanilla sword, shaded and shrunk to a 32x32 pixel picture.
// Writes textures/item/icons/<metal>/<kind>.png. Usage: node tools/render_icons.mjs [outDir] [metal/kind ...]
import fs from "node:fs";
import path from "node:path";
import zlib from "node:zlib";

const ASSETS = path.resolve("src/main/resources/assets/metallurgia");
const OUT = path.resolve(process.argv[2] || path.join(ASSETS, "textures/item/icons"));
const ONLY = process.argv.slice(3);

// The icon kinds and the hand model each one comes from (the resting one).
const KINDS = ["arrow", "axe", "bow", "cleaver", "crossbow", "dagger", "double_blade", "flanged_mace", "glaive", "greatsword", "halberd",
    "hoe", "katana", "lance", "longsword", "pickaxe", "pike", "rapier", "scepter", "scythe", "shield", "shovel", "smith_hammer",
    "stiletto", "tongs", "trident", "war_axe", "warhammer"];
const UPRIGHT = new Set(["shield"]); // seen straight; the rest diagonal

// ---------- PNG ----------
function readPng(file) {
    const b = fs.readFileSync(file);
    let pos = 8, w, h, depth, type, palette, trns, idat = [];
    while (pos < b.length) {
        const len = b.readUInt32BE(pos), name = b.toString("latin1", pos + 4, pos + 8), data = b.subarray(pos + 8, pos + 8 + len);
        if (name === "IHDR") { w = data.readUInt32BE(0); h = data.readUInt32BE(4); depth = data[8]; type = data[9]; if (data[12]) throw new Error("interlaced " + file); }
        else if (name === "PLTE") palette = data;
        else if (name === "tRNS") trns = data;
        else if (name === "IDAT") idat.push(data);
        pos += 12 + len;
    }
    const raw = zlib.inflateSync(Buffer.concat(idat));
    const channels = { 0: 1, 2: 3, 3: 1, 4: 2, 6: 4 }[type];
    const bpp = Math.max(1, channels * depth / 8), stride = Math.ceil(w * channels * depth / 8);
    const px = Buffer.alloc(h * stride);
    for (let y = 0; y < h; y++) {
        const f = raw[y * (stride + 1)], line = raw.subarray(y * (stride + 1) + 1, (y + 1) * (stride + 1));
        for (let x = 0; x < stride; x++) {
            const a = x >= bpp ? px[y * stride + x - bpp] : 0, up = y ? px[(y - 1) * stride + x] : 0, c = x >= bpp && y ? px[(y - 1) * stride + x - bpp] : 0;
            let v = line[x];
            if (f === 1) v += a; else if (f === 2) v += up; else if (f === 3) v += (a + up) >> 1;
            else if (f === 4) { const p = a + up - c, pa = Math.abs(p - a), pb = Math.abs(p - up), pc = Math.abs(p - c); v += pa <= pb && pa <= pc ? a : pb <= pc ? up : c; }
            px[y * stride + x] = v & 255;
        }
    }
    const rgba = new Uint8Array(w * h * 4);
    const sample = (y, i) => { // i-th sample of a row, any bit depth
        if (depth === 8) return px[y * stride + i];
        if (depth === 16) return px[y * stride + i * 2];
        const bit = i * depth, byte = px[y * stride + (bit >> 3)];
        return (byte >> (8 - depth - (bit & 7))) & ((1 << depth) - 1);
    };
    const scale = depth < 8 && type !== 3 ? 255 / ((1 << depth) - 1) : 1;
    for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
        const o = (y * w + x) * 4;
        if (type === 6) for (let k = 0; k < 4; k++) rgba[o + k] = sample(y, x * 4 + k);
        else if (type === 2) { for (let k = 0; k < 3; k++) rgba[o + k] = sample(y, x * 3 + k); rgba[o + 3] = 255; }
        else if (type === 3) { const i = sample(y, x); rgba.set(palette.subarray(i * 3, i * 3 + 3), o); rgba[o + 3] = trns && i < trns.length ? trns[i] : 255; }
        else if (type === 0) { const g = sample(y, x) * scale; rgba[o] = rgba[o + 1] = rgba[o + 2] = g; rgba[o + 3] = 255; }
        else if (type === 4) { const g = sample(y, x * 2); rgba[o] = rgba[o + 1] = rgba[o + 2] = g; rgba[o + 3] = sample(y, x * 2 + 1); }
    }
    return { w, h, rgba };
}

const CRC = new Int32Array(256).map((_, n) => { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1; return c; });
function crc(buf) { let c = -1; for (const v of buf) c = CRC[(c ^ v) & 255] ^ (c >>> 8); return (c ^ -1) >>> 0; }
function chunk(name, data) {
    const out = Buffer.alloc(12 + data.length);
    out.writeUInt32BE(data.length, 0); out.write(name, 4, "latin1"); data.copy(out, 8);
    out.writeUInt32BE(crc(out.subarray(4, 8 + data.length)), 8 + data.length);
    return out;
}
function writePng(file, w, h, rgba) {
    const raw = Buffer.alloc(h * (w * 4 + 1));
    for (let y = 0; y < h; y++) Buffer.from(rgba.buffer, rgba.byteOffset + y * w * 4, w * 4).copy(raw, y * (w * 4 + 1) + 1);
    const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4); ihdr[8] = 8; ihdr[9] = 6;
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk("IHDR", ihdr),
        chunk("IDAT", zlib.deflateSync(raw, { level: 9 })), chunk("IEND", Buffer.alloc(0))]));
}

// ---------- models ----------
const textures = new Map();
function texture(id) { // "metallurgia:item/weapons/iron/axe" -> first animation frame
    if (textures.has(id)) return textures.get(id);
    const [ns, p] = id.includes(":") ? id.split(":") : ["minecraft", id];
    if (ns !== "metallurgia") throw new Error("texture outside the mod: " + id);
    const file = path.join(ASSETS, "textures", p + ".png");
    const img = readPng(file);
    let fw = img.w, fh = img.h;
    if (fs.existsSync(file + ".mcmeta")) {
        const a = JSON.parse(fs.readFileSync(file + ".mcmeta", "utf8")).animation || {};
        fw = a.width || Math.min(img.w, img.h); fh = a.height || fw;
    }
    const t = { ...img, fw, fh };
    textures.set(id, t);
    return t;
}

function loadModel(id) {
    const p = id.replace(/^metallurgia:/, "");
    const file = path.join(ASSETS, "models", p + ".json");
    if (!fs.existsSync(file)) return null;
    const j = JSON.parse(fs.readFileSync(file, "utf8"));
    if (j.parent && j.parent.startsWith("metallurgia:")) {
        const parent = loadModel(j.parent);
        return { ...parent, ...j, textures: { ...(parent?.textures || {}), ...(j.textures || {}) },
            elements: j.elements || parent?.elements, mesh_faces: j.mesh_faces || parent?.mesh_faces };
    }
    return j;
}

function resolve(model, key) {
    let v = model.textures?.[key.replace(/^#/, "")];
    for (let i = 0; i < 8 && typeof v === "string" && v.startsWith("#"); i++) v = model.textures[v.slice(1)];
    if (v && typeof v === "object") v = v.sprite;
    return v;
}

// Corners of each element face (top-left, top-right, bottom-right, bottom-left as seen from outside).
const FACES = {
    north: (a, b) => [[b[0], b[1], a[2]], [a[0], b[1], a[2]], [a[0], a[1], a[2]], [b[0], a[1], a[2]]],
    south: (a, b) => [[a[0], b[1], b[2]], [b[0], b[1], b[2]], [b[0], a[1], b[2]], [a[0], a[1], b[2]]],
    west: (a, b) => [[a[0], b[1], a[2]], [a[0], b[1], b[2]], [a[0], a[1], b[2]], [a[0], a[1], a[2]]],
    east: (a, b) => [[b[0], b[1], b[2]], [b[0], b[1], a[2]], [b[0], a[1], a[2]], [b[0], a[1], b[2]]],
    up: (a, b) => [[a[0], b[1], a[2]], [b[0], b[1], a[2]], [b[0], b[1], b[2]], [a[0], b[1], b[2]]],
    down: (a, b) => [[a[0], a[1], b[2]], [b[0], a[1], b[2]], [b[0], a[1], a[2]], [a[0], a[1], a[2]]],
};

function quads(model) {
    const out = [];
    for (const e of model.elements || []) for (const [dir, f] of Object.entries(e.faces || {})) {
        const tex = resolve(model, f.texture || "#atlas");
        if (!tex || !f.uv) continue;
        const [u1, v1, u2, v2] = f.uv;
        let uv = [[u1, v1], [u2, v1], [u2, v2], [u1, v2]];
        for (let r = (f.rotation || 0) / 90; r > 0; r--) uv = [uv[3], uv[0], uv[1], uv[2]];
        out.push({ v: FACES[dir](e.from, e.to), uv, tex });
    }
    for (const q of model.mesh_faces || []) {
        const tex = resolve(model, q.texture || "atlas");
        if (tex) out.push({ v: q.vertices, uv: q.uv, tex });
    }
    return out;
}

// ---------- drawing ----------
const SIZE = 32, SS = 8, BIG = SIZE * SS;
const sub = (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]];
const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const norm = a => { const l = Math.hypot(...a) || 1; return a.map(x => x / l); };

function render(model, kind) {
    const qs = quads(model);
    if (!qs.length) return null;
    // Y is the length; the flat side faces Z.
    let lo = [1e9, 1e9, 1e9], hi = [-1e9, -1e9, -1e9];
    for (const q of qs) for (const p of q.v) for (let k = 0; k < 3; k++) { lo[k] = Math.min(lo[k], p[k]); hi[k] = Math.max(hi[k], p[k]); }
    const c = [(lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2];
    // View: side on, turned a little so the edges show (not the bows: many have four limbs, which would split apart), then (most kinds) laid diagonal.
    const yaw = (kind === "bow" ? 0 : 22) * Math.PI / 180, pitch = 12 * Math.PI / 180, roll = UPRIGHT.has(kind) ? 0 : -45 * Math.PI / 180;
    const light = norm([0.35, 0.6, 1]);
    const view = p => {
        let [x, y, z] = sub(p, c);
        [x, z] = [x * Math.cos(yaw) + z * Math.sin(yaw), -x * Math.sin(yaw) + z * Math.cos(yaw)];
        [y, z] = [y * Math.cos(pitch) - z * Math.sin(pitch), y * Math.sin(pitch) + z * Math.cos(pitch)];
        [x, y] = [x * Math.cos(roll) - y * Math.sin(roll), x * Math.sin(roll) + y * Math.cos(roll)];
        return [x, y, z];
    };
    const tris = [];
    let vlo = [1e9, 1e9], vhi = [-1e9, -1e9];
    for (const q of qs) {
        const v = q.v.map(view);
        const n = norm(cross(sub(v[1], v[0]), sub(v[2], v[0])));
        if (!Number.isFinite(n[0]) || Math.hypot(...n) === 0) continue;
        const shade = 0.55 + 0.45 * Math.max(0, Math.abs(n[0] * light[0] + n[1] * light[1] + n[2] * light[2]));
        for (const p of v) { vlo = [Math.min(vlo[0], p[0]), Math.min(vlo[1], p[1])]; vhi = [Math.max(vhi[0], p[0]), Math.max(vhi[1], p[1])]; }
        for (let k = 1; k + 1 < v.length; k++) tris.push({ v: [v[0], v[k], v[k + 1]], uv: [q.uv[0], q.uv[k], q.uv[k + 1]], tex: q.tex, shade });
    }
    const margin = 1 * SS, span = Math.max(vhi[0] - vlo[0], vhi[1] - vlo[1]);
    const s = (BIG - 2 * margin) / span;
    const ox = BIG / 2 - (vlo[0] + vhi[0]) / 2 * s, oy = BIG / 2 + (vlo[1] + vhi[1]) / 2 * s;
    const color = new Float32Array(BIG * BIG * 4), depth = new Float32Array(BIG * BIG).fill(-1e9);
    for (const t of tris) {
        const tex = texture(t.tex);
        const P = t.v.map(p => [ox + p[0] * s, oy - p[1] * s, p[2]]);
        const area = (P[1][0] - P[0][0]) * (P[2][1] - P[0][1]) - (P[2][0] - P[0][0]) * (P[1][1] - P[0][1]);
        if (Math.abs(area) < 1e-9) continue;
        const x0 = Math.max(0, Math.floor(Math.min(P[0][0], P[1][0], P[2][0]))), x1 = Math.min(BIG - 1, Math.ceil(Math.max(P[0][0], P[1][0], P[2][0])));
        const y0 = Math.max(0, Math.floor(Math.min(P[0][1], P[1][1], P[2][1]))), y1 = Math.min(BIG - 1, Math.ceil(Math.max(P[0][1], P[1][1], P[2][1])));
        for (let y = y0; y <= y1; y++) for (let x = x0; x <= x1; x++) {
            const px = x + 0.5, py = y + 0.5;
            const w1 = ((px - P[0][0]) * (P[2][1] - P[0][1]) - (P[2][0] - P[0][0]) * (py - P[0][1])) / area;
            const w2 = ((P[1][0] - P[0][0]) * (py - P[0][1]) - (px - P[0][0]) * (P[1][1] - P[0][1])) / area;
            const w0 = 1 - w1 - w2;
            if (w0 < -1e-6 || w1 < -1e-6 || w2 < -1e-6) continue;
            const z = w0 * P[0][2] + w1 * P[1][2] + w2 * P[2][2];
            const i = y * BIG + x;
            if (z <= depth[i]) continue;
            const u = w0 * t.uv[0][0] + w1 * t.uv[1][0] + w2 * t.uv[2][0], v = w0 * t.uv[0][1] + w1 * t.uv[1][1] + w2 * t.uv[2][1];
            const tx = Math.min(tex.fw - 1, Math.max(0, Math.floor(u / 16 * tex.fw))), ty = Math.min(tex.fh - 1, Math.max(0, Math.floor(v / 16 * tex.fh)));
            const o = (ty * tex.w + tx) * 4;
            if (tex.rgba[o + 3] < 16) continue;
            depth[i] = z;
            color.set([tex.rgba[o] * t.shade, tex.rgba[o + 1] * t.shade, tex.rgba[o + 2] * t.shade, tex.rgba[o + 3]], i * 4);
        }
    }
    // Shrink: a pixel is drawn if enough of it is covered, in the covered samples' average color.
    const out = new Uint8Array(SIZE * SIZE * 4);
    for (let y = 0; y < SIZE; y++) for (let x = 0; x < SIZE; x++) {
        let n = 0, r = 0, g = 0, b = 0, a = 0;
        for (let dy = 0; dy < SS; dy++) for (let dx = 0; dx < SS; dx++) {
            const i = ((y * SS + dy) * BIG + x * SS + dx) * 4;
            if (color[i + 3] > 0) { n++; r += color[i]; g += color[i + 1]; b += color[i + 2]; a += color[i + 3]; }
        }
        if (n < SS * SS * (kind === "bow" ? 0.12 : 0.3)) continue; // (a bow's string is thin)
        const o = (y * SIZE + x) * 4;
        out.set([r / n, g / n, b / n, a / n], o);
    }
    outline(out);
    return out;
}

// A dark rim around the shape, like the vanilla item pictures.
function outline(px) {
    const solid = i => px[i * 4 + 3] > 0, copy = px.slice();
    for (let y = 0; y < SIZE; y++) for (let x = 0; x < SIZE; x++) {
        const i = y * SIZE + x;
        if (!solid(i)) continue;
        const edge = [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([dx, dy]) => {
            const nx = x + dx, ny = y + dy;
            return nx < 0 || ny < 0 || nx >= SIZE || ny >= SIZE || !solid(ny * SIZE + nx);
        });
        if (edge) for (let k = 0; k < 3; k++) copy[i * 4 + k] = px[i * 4 + k] * 0.55;
    }
    px.set(copy);
}

// ---------- run ----------
const metals = fs.readdirSync(path.join(ASSETS, "models/item/weapons")).filter(m => fs.statSync(path.join(ASSETS, "models/item/weapons", m)).isDirectory());
let made = 0, skipped = [];
for (const metal of metals) for (const kind of KINDS) {
    if (ONLY.length && !ONLY.includes(metal + "/" + kind)) continue;
    const model = loadModel(`metallurgia:item/weapons/${metal}/${kind}`);
    if (!model) continue;
    try {
        const px = render(model, kind);
        if (!px) { skipped.push(metal + "/" + kind); continue; }
        writePng(path.join(OUT, metal, kind + ".png"), SIZE, SIZE, px);
        made++;
    } catch (e) { skipped.push(metal + "/" + kind + " (" + e.message + ")"); }
}
console.log(`icons: ${made}`);
if (skipped.length) console.log("skipped: " + skipped.join(", "));
