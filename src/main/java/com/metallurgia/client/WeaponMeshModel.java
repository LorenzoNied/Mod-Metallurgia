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

    public static void register() {
        UnbakedModelDeserializer.register(Identifier.fromNamespaceAndPath("metallurgia", "weapon_mesh"),
                (json, context) -> {
                    CuboidModel base = context.deserialize(json, CuboidModel.class);
                    JsonArray faces = json.getAsJsonArray("mesh_faces");
                    UnbakedGeometry geometry = (slots, baker, state, debugName) -> {
                        var result = new QuadCollection.Builder().addAll(base.geometry().bake(slots, baker, state, debugName));
                        for (var entry : faces) {
                            JsonObject face = entry.getAsJsonObject();
                            var material = baker.materials().resolveSlot(slots, face.get("texture").getAsString(), debugName);
                            var sprite = material.sprite();
                            JsonArray vertices = face.getAsJsonArray("vertices"), uvs = face.getAsJsonArray("uv");
                            Vector3f[] positions = new Vector3f[4];
                            long[] packed = new long[4];
                            for (int i = 0; i < 4; i++) {
                                int j = Math.min(i, vertices.size() - 1);
                                JsonArray v = vertices.get(j).getAsJsonArray(), uv = uvs.get(j).getAsJsonArray();
                                positions[i] = new Vector3f(v.get(0).getAsFloat()/16, v.get(1).getAsFloat()/16, v.get(2).getAsFloat()/16);
                                positions[i].sub(.5f, .5f, .5f);
                                state.transformation().getMatrix().transformPosition(positions[i]);
                                positions[i].add(.5f, .5f, .5f);
                                packed[i] = UVPair.pack(sprite.getU(uv.get(0).getAsFloat()/16), sprite.getV(uv.get(1).getAsFloat()/16));
                            }
                            Vector3f normal = new Vector3f(positions[1]).sub(positions[0])
                                    .cross(new Vector3f(positions[2]).sub(positions[0]));
                            if (normal.lengthSquared() < 1.0e-15f) continue;
                            normal.normalize();
                            Direction direction = Direction.getApproximateNearest(normal.x, normal.y, normal.z);
                            int light = face.has("light_emission") ? face.get("light_emission").getAsInt() : 0;
                            var transparency = face.get("texture").getAsString().equals("glass") ? Transparency.TRANSLUCENT : Transparency.NONE;
                            var info = BakedQuad.MaterialInfo.of(material, transparency, -1, null, light);
                            result.addUnculledFace(new BakedQuad(positions[0], positions[1], positions[2], positions[3],
                                    packed[0], packed[1], packed[2], packed[3], direction, info));
                        }
                        return result.build();
                    };
                    return new CuboidModel(geometry, base.guiLight(), base.ambientOcclusion(), base.transforms(), base.textureSlots(), base.parent());
                });
    }
}
