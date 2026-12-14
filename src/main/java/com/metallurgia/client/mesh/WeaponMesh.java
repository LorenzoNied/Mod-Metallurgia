package com.metallurgia.client.mesh;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/**
 * The extra faces of a "weapon_mesh" model, read once from the JSON as plain numbers. Per face: 4 corners
 * (x, y, z in blocks) then 4 UVs (0..1) in {@link #data()}, 20 floats. Keeping the Gson tree instead held every
 * weapon's mesh (millions of faces) in memory until baking. No client classes here, so the GameTests can read meshes.
 */
public final class WeaponMesh {
    public static final int FLOATS_PER_FACE = 20;
    /** Variants (phases, _n/_s) often repeat the same mesh: they share one copy. Weak, so a reload frees the old meshes. */
    private static final Map<WeaponMesh, WeakReference<WeaponMesh>> SHARED = new WeakHashMap<>();

    private final String[] textures;
    private final float[] data;
    private final int[] light;
    private final int hash;

    private WeaponMesh(String[] textures, float[] data, int[] light) {
        this.textures = textures;
        this.data = data;
        this.light = light;
        this.hash = 31 * (31 * Arrays.hashCode(textures) + Arrays.hashCode(data)) + Arrays.hashCode(light);
    }

    public int size() {
        return textures.length;
    }

    public String texture(int face) {
        return textures[face];
    }

    public int light(int face) {
        return light[face];
    }

    public float[] data() {
        return data;
    }

    /**
     * Reads the "mesh_faces" array. "texture" defaults to "atlas" and "light_emission" to 0. A triangle repeats its last corner; a face whose corners are all on one line
     * (no area) is dropped here, since turning the model never gives it one. A broken face names its index.
     */
    public static WeaponMesh read(JsonArray array) {
        if (array == null) throw new JsonParseException("weapon_mesh model without mesh_faces");
        int n = array.size(), kept = 0;
        String[] textures = new String[n];
        float[] data = new float[n * FLOATS_PER_FACE];
        int[] light = new int[n];
        for (int f = 0; f < n; f++) {
            try {
                JsonObject face = array.get(f).getAsJsonObject();
                JsonArray vertices = face.getAsJsonArray("vertices"), uvs = face.getAsJsonArray("uv");
                if (vertices == null || vertices.isEmpty() || uvs == null || uvs.isEmpty()) throw new JsonParseException("no vertices or uv");
                int o = kept * FLOATS_PER_FACE;
                for (int i = 0; i < 4; i++) {
                    JsonArray v = vertices.get(Math.min(i, vertices.size() - 1)).getAsJsonArray();
                    JsonArray uv = uvs.get(Math.min(i, uvs.size() - 1)).getAsJsonArray();
                    for (int a = 0; a < 3; a++) data[o + i * 3 + a] = v.get(a).getAsFloat() / 16;
                    data[o + 12 + i * 2] = uv.get(0).getAsFloat() / 16;
                    data[o + 13 + i * 2] = uv.get(1).getAsFloat() / 16;
                }
                if (degenerate(data, o)) continue;
                // few texture names, millions of faces; no "texture" = the weapon's atlas (the generator leaves the default out)
                textures[kept] = face.has("texture") ? face.get("texture").getAsString().intern() : "atlas";
                light[kept] = face.has("light_emission") ? face.get("light_emission").getAsInt() : 0;
                kept++;
            } catch (RuntimeException e) {
                throw new JsonParseException("mesh_faces[" + f + "]: " + e.getMessage(), e);
            }
        }
        WeaponMesh mesh = new WeaponMesh(Arrays.copyOf(textures, kept), Arrays.copyOf(data, kept * FLOATS_PER_FACE), Arrays.copyOf(light, kept));
        synchronized (SHARED) { // the models are read in parallel
            var known = SHARED.get(mesh);
            WeaponMesh same = known == null ? null : known.get();
            if (same != null) return same;
            SHARED.put(mesh, new WeakReference<>(mesh));
            return mesh;
        }
    }

    /** Same test the bake did on the turned corners: (c1 - c0) x (c2 - c0) is (almost) zero. */
    private static boolean degenerate(float[] d, int o) {
        float ax = d[o + 3] - d[o], ay = d[o + 4] - d[o + 1], az = d[o + 5] - d[o + 2];
        float bx = d[o + 6] - d[o], by = d[o + 7] - d[o + 1], bz = d[o + 8] - d[o + 2];
        float cx = ay * bz - az * by, cy = az * bx - ax * bz, cz = ax * by - ay * bx;
        return cx * cx + cy * cy + cz * cz < 1.0e-15f;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof WeaponMesh m && hash == m.hash && Arrays.equals(textures, m.textures)
                && Arrays.equals(light, m.light) && Arrays.equals(data, m.data);
    }

    @Override
    public int hashCode() {
        return hash;
    }
}
