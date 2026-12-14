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
 * - a HOT piece right after solidifying (metal + shape + heat), at stage {@link PieceStage#CAST};
 * - when it cools: an ingot or nugget of the metal for those shapes, otherwise a cold
 *   cast piece (e.g. "Copper Katana Blade") used by later phases.
 */
public final class CastPieces {
    public static final ResourceKey<MoldShape> INGOT = ModRegistries.shapeKey("ingot");
    public static final ResourceKey<MoldShape> NUGGET = ModRegistries.shapeKey("nugget");
    public static final ResourceKey<MoldShape> BLOCK = ModRegistries.shapeKey("block");
    /** Purity a fresh cast loses when it is left to cool in the air instead of in water (the metal is stressed). */
    public static final int AIR_COOLING_LOSS = 5;

    public static ItemStack hot(Metal metal, ResourceKey<MoldShape> shape, Heat heat) {
        ItemStack stack = new ItemStack(ModItems.HOT_PIECE.get());
        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        stack.set(ModDataComponents.MOLD_SHAPE.get(), shape);
        stack.set(ModDataComponents.HEAT.get(), heat);
        stack.set(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get()); // raised on the anvil
        stack.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.CAST);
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

    /** Small pieces (wire, mail rings), several from one cast: thin enough to come out finished, with no anvil work. */
    public static ItemStack finishedSmall(Metal metal, ResourceKey<MoldShape> shape, int count) {
        ItemStack stack = cold(metal, shape).copyWithCount(count);
        stack.set(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get());
        stack.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.FORGED);
        return stack;
    }

    /** A fresh cast that went cold in its mold: rough, and stressed by the slow cooling. */
    public static ItemStack airCooled(Metal metal, ResourceKey<MoldShape> shape) {
        ItemStack stack = cold(metal, shape);
        if (stack.is(ModItems.CAST_PIECE.get())) {
            stack.set(ModDataComponents.PURITY.get(), Math.max(0, FurnaceConfig.START_PURITY.get() - AIR_COOLING_LOSS));
            stack.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH);
        }
        return stack;
    }

    public static PieceStage stage(ItemStack piece) {
        return piece.getOrDefault(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH);
    }

    /** Beaten on the anvil (or cast as a small piece): ready to be assembled. */
    public static boolean isForged(ItemStack piece) {
        return stage(piece) == PieceStage.FORGED;
    }

    /** Cools a hot piece stack in the air (keeps the count). Forging data (purity, reheats) stays on parts. */
    public static ItemStack cooled(ItemStack hot) {
        return cooled(hot, false);
    }

    /** A fresh cast becomes rough; cooling it in the air instead of in water costs it {@link #AIR_COOLING_LOSS} purity. */
    public static ItemStack cooled(ItemStack hot, boolean inWater) {
        Metal metal = hot.get(ModDataComponents.CAST_METAL.get());
        ResourceKey<MoldShape> shape = hot.get(ModDataComponents.MOLD_SHAPE.get());
        if (metal == null || shape == null) {
            return ItemStack.EMPTY;
        }
        ItemStack cold = cold(metal, shape).copyWithCount(hot.getCount());
        if (cold.is(ModItems.CAST_PIECE.get())) {
            copyForging(hot, cold);
            if (stage(hot) == PieceStage.CAST) {
                cold.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.ROUGH);
                if (!inWater) cold.set(ModDataComponents.PURITY.get(), Math.max(0, cold.getOrDefault(ModDataComponents.PURITY.get(), 0) - AIR_COOLING_LOSS));
            }
        }
        return cold;
    }

    /** Copies what the anvil gave a piece (stage, work, cracks, purity, reheats, quenching, best streak) to its next form. */
    public static void copyForging(ItemStack from, ItemStack to) {
        to.set(ModDataComponents.PURITY.get(), from.getOrDefault(ModDataComponents.PURITY.get(), FurnaceConfig.START_PURITY.get()));
        to.set(ModDataComponents.REHEATS.get(), from.getOrDefault(ModDataComponents.REHEATS.get(), 0));
        if (from.has(ModDataComponents.QUENCHED.get())) to.set(ModDataComponents.QUENCHED.get(), true);
        if (from.has(ModDataComponents.BEST_STREAK.get())) to.set(ModDataComponents.BEST_STREAK.get(), from.get(ModDataComponents.BEST_STREAK.get()));
        to.set(ModDataComponents.PIECE_STAGE.get(), stage(from));
        if (from.has(ModDataComponents.WORK.get())) to.set(ModDataComponents.WORK.get(), from.get(ModDataComponents.WORK.get()));
        if (from.has(ModDataComponents.CRACKS.get())) to.set(ModDataComponents.CRACKS.get(), from.get(ModDataComponents.CRACKS.get()));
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
