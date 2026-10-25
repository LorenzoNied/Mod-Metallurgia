package com.metallurgia.casting;

import java.util.List;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import org.jspecify.annotations.Nullable;

/**
 * Creates the items that come out of a mold:
 * - a HOT piece right after solidifying (metal + shape + heat);
 * - when it cools: an ingot or nugget of the metal for those shapes, otherwise a cold
 *   cast piece (e.g. "Copper Katana Blade") used by later phases.
 */
public final class CastPieces {
    public static final ResourceKey<MoldShape> INGOT = ModRegistries.shapeKey("ingot");
    public static final ResourceKey<MoldShape> NUGGET = ModRegistries.shapeKey("nugget");
    public static final ResourceKey<MoldShape> BLOCK = ModRegistries.shapeKey("block");

    public static ItemStack hot(Metal metal, ResourceKey<MoldShape> shape, Heat heat) {
        ItemStack stack = new ItemStack(ModItems.HOT_PIECE.get());
        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        stack.set(ModDataComponents.MOLD_SHAPE.get(), shape);
        stack.set(ModDataComponents.HEAT.get(), heat);
        stack.set(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get()); // raised on the anvil
        return stack;
    }

    /** The cooled-down result of a piece with this metal and shape. */
    public static ItemStack cold(Metal metal, ResourceKey<MoldShape> shape) {
                Item simple = shape.equals(INGOT) ? ingot(metal) : shape.equals(NUGGET) ? nugget(metal) : shape.equals(BLOCK) ? block(metal) : null;
        if (simple != null) {
            return new ItemStack(simple);
        }
        ItemStack stack = new ItemStack(ModItems.CAST_PIECE.get());
        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        stack.set(ModDataComponents.MOLD_SHAPE.get(), shape);
        // The item model reads color 0 of custom_model_data to paint the piece in the metal's color.
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(metal.color())));
        return stack;
    }

    /** Cools a hot piece stack (keeps the count). Forging data (purity, reheats) stays on parts. */
    public static ItemStack cooled(ItemStack hot) {
        Metal metal = hot.get(ModDataComponents.CAST_METAL.get());
        ResourceKey<MoldShape> shape = hot.get(ModDataComponents.MOLD_SHAPE.get());
        if (metal == null || shape == null) {
            return ItemStack.EMPTY;
        }
        ItemStack cold = cold(metal, shape).copyWithCount(hot.getCount());
        if (cold.is(ModItems.CAST_PIECE.get())) copyForging(hot, cold);
        return cold;
    }

    /** Copies what the anvil gave a piece (purity, reheats, quenching, best streak) to its next form. */
    public static void copyForging(ItemStack from, ItemStack to) {
        to.set(ModDataComponents.PURITY.get(), from.getOrDefault(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get()));
        to.set(ModDataComponents.REHEATS.get(), from.getOrDefault(ModDataComponents.REHEATS.get(), 0));
        if (from.has(ModDataComponents.QUENCHED.get())) to.set(ModDataComponents.QUENCHED.get(), true);
        if (from.has(ModDataComponents.BEST_STREAK.get())) to.set(ModDataComponents.BEST_STREAK.get(), from.get(ModDataComponents.BEST_STREAK.get()));
    }

    public static @Nullable Item ingot(Metal metal) {
        return switch (metal) {
            case IRON -> Items.IRON_INGOT;
            case GOLD -> Items.GOLD_INGOT;
            case COPPER -> Items.COPPER_INGOT;
            default -> ModItems.INGOTS.containsKey(metal) ? ModItems.INGOTS.get(metal).get() : null; // alloy ingots: phase 7
        };
    }

    /** The block of a metal (vanilla iron, gold, copper or a mod metal block): what the block mold makes. */
    public static @Nullable Item block(Metal metal) {
        return switch (metal) {
            case IRON -> Items.IRON_BLOCK;
            case GOLD -> Items.GOLD_BLOCK;
            case COPPER -> Items.COPPER_BLOCK.weathering().unaffected();
            default -> ModBlocks.STORAGE_BLOCKS.containsKey(metal) ? ModBlocks.STORAGE_BLOCKS.get(metal).get().asItem() : null;
        };
    }

    public static @Nullable Item nugget(Metal metal) {
        return switch (metal) {
            case IRON -> Items.IRON_NUGGET;
            case GOLD -> Items.GOLD_NUGGET;
            case COPPER -> Items.COPPER_NUGGET;
            default -> ModItems.NUGGETS.containsKey(metal) ? ModItems.NUGGETS.get(metal).get() : null;
        };
    }

    /** Translated metal name, e.g. "Cobre". */
    public static Component metalName(Metal metal) {
        return Component.translatable("metal.metallurgia." + metal.id());
    }

    private CastPieces() {}
}
