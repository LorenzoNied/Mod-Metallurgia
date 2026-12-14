package com.metallurgia.client.mesh;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.platform.Transparency;

import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedModelDeserializer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.cuboid.CuboidModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** Beveled blades use the regular item atlas, materials and shader render pipeline. */
public final class WeaponMeshModel {
    private WeaponMeshModel() {}

    /** The last bake of a mesh: identical variant files bake to the same quads, so they share them. */
    private record Baked(Matrix4fc matrix, Material.Baked[] materials, List<BakedQuad> quads) {}

    private static final Map<WeaponMesh, Baked> BAKED = new WeakHashMap<>();

    public static void register() {
        UnbakedModelDeserializer.register(Identifier.fromNamespaceAndPath("metallurgia", "weapon_mesh"),
                (json, context) -> {
                    CuboidModel base = context.deserialize(json, CuboidModel.class);
                    WeaponMesh mesh = WeaponMesh.read(json.getAsJsonArray("mesh_faces"));
                    UnbakedGeometry geometry = (slots, baker, state, debugName) -> {
                        var result = new QuadCollection.Builder().addAll(base.geometry().bake(slots, baker, state, debugName));
                        Matrix4fc matrix = state.transformation().getMatrix();
                        Material.Baked[] materials = new Material.Baked[mesh.size()];
                        for (int f = 0; f < materials.length; f++) materials[f] = baker.materials().resolveSlot(slots, mesh.texture(f), debugName);
                        Baked baked;
                        synchronized (BAKED) { // the models are baked in parallel
                            baked = BAKED.get(mesh);
                        }
                        if (baked == null || !baked.matrix().equals(matrix) || !Arrays.equals(baked.materials(), materials)) {
                            baked = new Baked(matrix, materials, bake(mesh, materials, matrix));
                            synchronized (BAKED) {
                                BAKED.put(mesh, baked);
                            }
                        }
                        for (BakedQuad quad : baked.quads()) result.addUnculledFace(quad);
                        return result.build();
                    };
                    return new CuboidModel(geometry, base.guiLight(), base.ambientOcclusion(), base.transforms(), base.textureSlots(), base.parent());
                });
    }

    private static List<BakedQuad> bake(WeaponMesh mesh, Material.Baked[] materials, Matrix4fc matrix) {
        float[] d = mesh.data();
        List<BakedQuad> quads = new ArrayList<>(mesh.size());
        for (int f = 0; f < mesh.size(); f++) {
            var material = materials[f];
            var sprite = material.sprite();
            int o = f * WeaponMesh.FLOATS_PER_FACE;
            Vector3f[] positions = new Vector3f[4];
            long[] packed = new long[4];
            for (int i = 0; i < 4; i++) {
                positions[i] = new Vector3f(d[o + i * 3], d[o + i * 3 + 1], d[o + i * 3 + 2]);
                positions[i].sub(.5f, .5f, .5f);
                matrix.transformPosition(positions[i]);
                positions[i].add(.5f, .5f, .5f);
                packed[i] = UVPair.pack(sprite.getU(d[o + 12 + i * 2]), sprite.getV(d[o + 13 + i * 2]));
            }
            Vector3f normal = new Vector3f(positions[1]).sub(positions[0])
                    .cross(new Vector3f(positions[2]).sub(positions[0]));
            if (normal.lengthSquared() < 1.0e-15f) continue; // a scaled-down state can still flatten a face
            normal.normalize();
            Direction direction = Direction.getApproximateNearest(normal.x, normal.y, normal.z);
            var transparency = mesh.texture(f).equals("glass") ? Transparency.TRANSLUCENT : Transparency.NONE;
            var info = BakedQuad.MaterialInfo.of(material, transparency, -1, null, mesh.light(f));
            quads.add(new BakedQuad(positions[0], positions[1], positions[2], positions[3],
                    packed[0], packed[1], packed[2], packed[3], direction, info));
        }
        return quads;
    }
}
