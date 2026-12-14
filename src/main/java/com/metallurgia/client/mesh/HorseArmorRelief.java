package com.metallurgia.client.mesh;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.equine.AbstractEquineModel;
import net.minecraft.client.model.animal.equine.HorseModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.renderer.entity.state.EquineRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Immutable per-material horse armor geometry on the vanilla animated bones. */
public final class HorseArmorRelief {
    private static final Identifier DESIGNS = Identifier.fromNamespaceAndPath("metallurgia", "horse_armor_relief_v49.json");
    private static final Set<String> VANILLA = Set.of("leather", "copper", "iron", "gold", "diamond", "netherite");
    private static final Set<String> MATERIALS = Arrays.stream(Metal.values())
            .filter(m -> m.hasFluid() || m.isGem()).map(Metal::id).collect(Collectors.toUnmodifiableSet());

    // Entity renderers and their native models are rebuilt on resource reload.
    // Weak template keys discard the old definitions/models with those renderers.
    // Geometry is never swapped on a model already queued for another material.
    private static final Map<EntityModel<?>, Cache> CACHE = new WeakHashMap<>();
    private static final class Cache {
        final JsonObject profiles;
        final Map<String, HorseModel> models = new HashMap<>();
        Cache() {
            JsonObject data;
            try (var reader = Minecraft.getInstance().getResourceManager().getResource(DESIGNS).orElseThrow().openAsReader()) {
                data = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("profiles");
            } catch (Exception e) {
                Metallurgia.LOGGER.warn("Horse relief unavailable; keeping native armor surfaces", e);
                data = new JsonObject();
            }
            profiles = data;
        }
    }

    public static String key(ItemStack stack) {
        if (stack.isEmpty()) return null;
        if (stack.getItem() instanceof ForgedItem item && item.kind() == ForgedKind.HORSE_ARMOR) {
            Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
            return "metallurgia:" + (metal != null && MATERIALS.contains(metal.id()) ? metal.id() : "iron");
        }
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null || !id.getNamespace().equals("minecraft")) return null;
        String path = id.getPath();
        if (!path.endsWith("_horse_armor")) return null;
        String material = path.substring(0, path.length() - "_horse_armor".length());
        if (material.equals("golden")) material = "gold";
        return VANILLA.contains(material) ? "minecraft:" + material : null;
    }

    /** Keep the native living/undead scale, chosen from the actual supplied model. */
    public static synchronized EntityModel<?> model(EntityModel<?> original, ItemStack equipment, LivingEntityRenderState state) {
        if (!(state instanceof EquineRenderState) || state.isBaby || !original.root().hasChild("body")) return original;
        String key = key(equipment);
        if (key == null) return original;
        Cache cache = CACHE.computeIfAbsent(original, ignored -> new Cache());
        float scale = original.root().xScale;
        return cache.models.computeIfAbsent(key, ignored -> create(cache.profiles.has(key)
                ? cache.profiles.getAsJsonObject(key) : new JsonObject(), scale));
    }

    /** Data-driven cuboids; parents supply all walking, grazing and rearing motion. */
    public static HorseModel create(JsonObject design, float scale) {
        var mesh = AbstractEquineModel.createBodyMesh(new CubeDeformation(.1F));
        int index = 0;
        if (design.has("cubes")) for (var entry : design.getAsJsonArray("cubes")) {
            JsonObject cube = entry.getAsJsonObject();
            var parent = mesh.getRoot();
            for (String part : cube.get("parent").getAsString().split("/")) parent = parent.getChild(part);
            var from = cube.getAsJsonArray("from");var to = cube.getAsJsonArray("to");
            float x = from.get(0).getAsFloat(), y = from.get(1).getAsFloat(), z = from.get(2).getAsFloat();
            float w = to.get(0).getAsFloat()-x, h = to.get(1).getAsFloat()-y, d = to.get(2).getAsFloat()-z;
            var uv = cube.getAsJsonArray("uv");
            PartPose pose = PartPose.ZERO;
            if (cube.has("rotation")) {
                var origin = cube.getAsJsonArray("origin");var rotation = cube.getAsJsonArray("rotation");
                float ox=origin.get(0).getAsFloat(), oy=origin.get(1).getAsFloat(), oz=origin.get(2).getAsFloat();
                x-=ox;y-=oy;z-=oz;
                pose=PartPose.offsetAndRotation(ox,oy,oz,(float)Math.toRadians(rotation.get(0).getAsFloat()),
                        (float)Math.toRadians(rotation.get(1).getAsFloat()),(float)Math.toRadians(rotation.get(2).getAsFloat()));
            }
            parent.addOrReplaceChild("relief49_" + index++, CubeListBuilder.create()
                    .texOffs(uv.get(0).getAsInt(),uv.get(1).getAsInt()).addBox(x,y,z,w,h,d),pose);
        }
        var layer=LayerDefinition.create(mesh,128,128);
        if (Math.abs(scale-1F)>.00001F) layer=layer.apply(MeshTransformer.scaling(scale));
        return new HorseModel(layer.bakeRoot());
    }

    private HorseArmorRelief() { }
}
