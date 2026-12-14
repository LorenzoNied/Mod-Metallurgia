package com.metallurgia.datagen;

import com.google.gson.JsonObject;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/** V51 model definitions shared by datagen and the native resource checks. */
public final class MineralDecorModels {
    private MineralDecorModels() {}

    private static JsonObject model(String parent, String... textures) {
        JsonObject result = new JsonObject(), mapping = new JsonObject();
        result.addProperty("parent", parent);
        for (int i = 0; i < textures.length; i += 2) mapping.addProperty(textures[i], textures[i + 1]);
        result.add("textures", mapping);
        return result;
    }

    public static JsonObject ore(Metal metal, OreBase base) {
        String rock = switch (base) {
            case STONE -> "stone";
            case DEEPSLATE -> "deepslate";
            case NETHERRACK -> "netherrack";
            case END_STONE -> "end_stone";
        };
        return model("metallurgia:block/mineral_v51/ore", "base", "minecraft:block/" + rock,
                "overlay", "metallurgia:block/mineral_v51/ores/" + metal.id());
    }

    public static JsonObject storage(Metal metal) {
        return model("minecraft:block/cube_all", "all", "metallurgia:block/mineral_v51/storage/" + metal.id());
    }

    public static JsonObject tapestry(Metal metal) {
        return model("metallurgia:block/mineral_v51/tapestry_" + metal.ordinal() % 8,
                "cloth", "metallurgia:block/mineral_v51/banners/" + metal.id(),
                "rod", "metallurgia:block/mineral_v51/storage/" + metal.id());
    }

    public static Identifier write(BlockModelGenerators output, String blockId, JsonObject json) {
        Identifier id = Identifier.fromNamespaceAndPath("metallurgia", "block/" + blockId);
        output.modelOutput.accept(id, () -> json);
        return id;
    }

    public static void storage(BlockModelGenerators output, Block block, Metal metal) {
        Identifier model = write(output, metal.id() + "_block", storage(metal));
        output.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(
                block, BlockModelGenerators.plainVariant(model)));
        output.registerSimpleItemModel(block, model);
    }
}
