package com.metallurgia.forging;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The drawplate: an iron plate with holes that metal is pulled through.
 * - Right-click with an ingot: 4 wires of that metal.
 * - Right-click with a wire: 2 mail rings.
 * Wires and rings are pieces (like cast pieces) of Common quality; rings make chainmail on the Smithing Bench.
 */
public class DrawplateBlock extends Block {
    public static final int WIRES_PER_INGOT = 4, RINGS_PER_WIRE = 2;
    private static final int PURITY = 30; // Common quality

    public DrawplateBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        ItemStack result = draw(stack);
        if (result.isEmpty()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (level instanceof ServerLevel serverLevel) {
            if (!player.isCreative()) stack.shrink(1);
            player.getInventory().placeItemBackInInventory(result, Prediction.SERVER_ONLY);
            serverLevel.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
            serverLevel.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 5, 0.2, 0.05, 0.2, 0.05);
        }
        return InteractionResult.SUCCESS;
    }

    /** What pulling this item through the plate gives (empty if it cannot be drawn). */
    public static ItemStack draw(ItemStack stack) {
        Metal ingotMetal = ingotMetal(stack);
        if (ingotMetal != null) return piece(ingotMetal, "wire", WIRES_PER_INGOT);
        if (stack.is(ModItems.CAST_PIECE.get()) && ModRegistries.shapeKey("wire").equals(stack.get(ModDataComponents.MOLD_SHAPE.get()))) {
            Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
            if (metal != null) return piece(metal, "rings", RINGS_PER_WIRE);
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack piece(Metal metal, String shape, int count) {
        ItemStack piece = CastPieces.cold(metal, ModRegistries.shapeKey(shape)).copyWithCount(count);
        piece.set(ModDataComponents.PURITY.get(), PURITY);
        piece.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.FORGED); // drawing works the metal like the anvil does
        return piece;
    }

    /** The metal of an ingot (vanilla iron, gold, copper or a mod ingot), or null. */
    public static @Nullable Metal ingotMetal(ItemStack stack) {
        if (stack.is(Items.IRON_INGOT)) return Metal.IRON;
        if (stack.is(Items.GOLD_INGOT)) return Metal.GOLD;
        if (stack.is(Items.COPPER_INGOT)) return Metal.COPPER;
        for (var entry : ModItems.INGOTS.entrySet()) {
            if (stack.is(entry.getValue().get())) return entry.getKey();
        }
        return null;
    }
}
