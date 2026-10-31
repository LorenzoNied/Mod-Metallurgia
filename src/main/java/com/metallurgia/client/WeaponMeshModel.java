package com.metallurgia.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Transparency;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import org.joml.Vector3f;

/** Beveled blades use the regular item atlas, materials and shader render pipeline. */
public final class WeaponMeshModel {
    private WeaponMeshModel() {}

    /**
     * One face read once from the JSON: 4 corners (x, y, z in blocks) then 4 UVs (0..1), as plain floats.
     * Keeping the Gson tree instead held every weapon's mesh (millions of faces) in memory until baking.
     */
    private record MeshFace(String texture, float[] data, int light) {}

    public static void register() {
        UnbakedModelDeserializer.register(Identifier.fromNamespaceAndPath("metallurgia", "weapon_mesh"),
                (json, context) -> {
                    CuboidModel base = context.deserialize(json, CuboidModel.class);
                    MeshFace[] faces = readFaces(json.getAsJsonArray("mesh_faces"));
                    UnbakedGeometry geometry = (slots, baker, state, debugName) -> {
                        var result = new QuadCollection.Builder().addAll(base.geometry().bake(slots, baker, state, debugName));
                        for (MeshFace face : faces) {
                            var material = baker.materials().resolveSlot(slots, face.texture(), debugName);
                            var sprite = material.sprite();
                            float[] d = face.data();
                            Vector3f[] positions = new Vector3f[4];
                            long[] packed = new long[4];
                            for (int i = 0; i < 4; i++) {
                                positions[i] = new Vector3f(d[i * 3], d[i * 3 + 1], d[i * 3 + 2]);
                                positions[i].sub(.5f, .5f, .5f);
                                state.transformation().getMatrix().transformPosition(positions[i]);
                                positions[i].add(.5f, .5f, .5f);
                                packed[i] = UVPair.pack(sprite.getU(d[12 + i * 2]), sprite.getV(d[13 + i * 2]));
                            }
                            Vector3f normal = new Vector3f(positions[1]).sub(positions[0])
                                    .cross(new Vector3f(positions[2]).sub(positions[0]));
                            if (normal.lengthSquared() < 1.0e-15f) continue;
                            normal.normalize();
                            Direction direction = Direction.getApproximateNearest(normal.x, normal.y, normal.z);
                            var transparency = face.texture().equals("glass") ? Transparency.TRANSLUCENT : Transparency.NONE;
                            var info = BakedQuad.MaterialInfo.of(material, transparency, -1, null, face.light());
                            result.addUnculledFace(new BakedQuad(positions[0], positions[1], positions[2], positions[3],
                                    packed[0], packed[1], packed[2], packed[3], direction, info));
                        }
                        return result.build();
                    };
                    return new CuboidModel(geometry, base.guiLight(), base.ambientOcclusion(), base.transforms(), base.textureSlots(), base.parent());
                });
    }

    private static MeshFace[] readFaces(JsonArray array) {
        MeshFace[] faces = new MeshFace[array.size()];
        for (int f = 0; f < faces.length; f++) {
            JsonObject face = array.get(f).getAsJsonObject();
            JsonArray vertices = face.getAsJsonArray("vertices"), uvs = face.getAsJsonArray("uv");
            float[] data = new float[20];
            for (int i = 0; i < 4; i++) {
                int j = Math.min(i, vertices.size() - 1); // a triangle repeats its last corner
                JsonArray v = vertices.get(j).getAsJsonArray(), uv = uvs.get(j).getAsJsonArray();
                for (int a = 0; a < 3; a++) data[i * 3 + a] = v.get(a).getAsFloat() / 16;
                data[12 + i * 2] = uv.get(0).getAsFloat() / 16;
                data[13 + i * 2] = uv.get(1).getAsFloat() / 16;
            }
            int light = face.has("light_emission") ? face.get("light_emission").getAsInt() : 0;
            faces[f] = new MeshFace(face.get("texture").getAsString().intern(), data, light); // few texture names, millions of faces
        }
        return faces;
    }
}
