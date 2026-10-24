package com.metallurgia.processing;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModItems;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Ore processing: the crusher turns 1 raw ore into 2 crushed ore; washing 2 crushed ore in a water
 * cauldron gives 1 ingot and 4 nuggets (+50% chance of one more), about 1.5 ingots per raw ore
 * instead of 1. Crushed ore can also be melted in the furnace (half of a raw ore each).
 */
public final class Crushing {
    /** Crushed ore washed at once. */
    public static final int WASH_COUNT = 2;

    public static void register() {
        // Sneak or not: right-click a water cauldron holding crushed ore to wash it.
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack stack = player.getItemInHand(hand);
            BlockState state = level.getBlockState(hit.getBlockPos());
            Metal metal = crushedMetal(stack);
            if (metal == null || !state.is(Blocks.WATER_CAULDRON)) return InteractionResult.PASS;
            if (stack.getCount() < WASH_COUNT && !player.isCreative()) return InteractionResult.PASS;
            if (level instanceof ServerLevel serverLevel) wash(serverLevel, hit.getBlockPos(), state, player, stack, metal);
            return InteractionResult.SUCCESS;
        });
    }

    /** The metal of a raw ore (mod or vanilla), or null. */
    public static @Nullable Metal rawMetal(ItemStack stack) {
        if (stack.is(Items.RAW_IRON)) return Metal.IRON;
        if (stack.is(Items.RAW_GOLD)) return Metal.GOLD;
        if (stack.is(Items.RAW_COPPER)) return Metal.COPPER;
        for (Metal metal : Metal.oreMetals()) {
            if (stack.is(ModItems.RAW.get(metal).get())) return metal;
        }
        return null;
    }

    /** The metal of a crushed ore, or null. */
    public static @Nullable Metal crushedMetal(ItemStack stack) {
        for (var entry : ModItems.CRUSHED.entrySet()) {
            if (stack.is(entry.getValue().get())) return entry.getKey();
        }
        return null;
    }

    /** What crushing one raw ore gives: 2 crushed ore of its metal (empty if it is not a raw ore). */
    public static ItemStack crush(ItemStack raw) {
        Metal metal = rawMetal(raw);
        return metal == null ? ItemStack.EMPTY : new ItemStack(ModItems.CRUSHED.get(metal).get(), 2);
    }

    private static void wash(ServerLevel level, BlockPos pos, BlockState cauldron, Player player, ItemStack stack, Metal metal) {
        Item ingot = CastPieces.ingot(metal), nugget = CastPieces.nugget(metal);
        if (ingot == null || nugget == null) return;
        if (!player.isCreative()) stack.shrink(WASH_COUNT);
        int nuggets = 4 + (level.getRandom().nextBoolean() ? 1 : 0);
        player.getInventory().placeItemBackInInventory(new ItemStack(ingot), Prediction.SERVER_ONLY);
        player.getInventory().placeItemBackInInventory(new ItemStack(nugget, nuggets), Prediction.SERVER_ONLY);
        LayeredCauldronBlock.lowerFillLevel(cauldron, level, pos);
        level.playSound(null, pos, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.6F, 1.2F);
        level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 15, 0.25, 0.1, 0.25, 0.1);
    }

    private Crushing() {}
}
