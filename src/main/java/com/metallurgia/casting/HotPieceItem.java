package com.metallurgia.casting;

import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * A freshly cast piece, still glowing hot. While it is in a player's inventory (server side):
 * - without tongs anywhere in the inventory, it burns the player and is dropped;
 * - once it has cooled down ({@link Heat#isCold}), it turns into its cold result.
 * It does not stack, because each piece has its own heat.
 */
public class HotPieceItem extends CastPieceItem {
    public HotPieceItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
        if (!(owner instanceof Player player)) {
            return;
        }
        Heat heat = stack.get(ModDataComponents.HEAT.get());
        if (heat == null || heat.isCold(level.getGameTime())) {
            replace(player.getInventory(), stack, CastPieces.cooled(stack));
            return;
        }
        if (!player.isCreative() && !TongsItem.hasTongs(player)) {
            burn(player);
            ItemStack dropped = stack.copy();
            replace(player.getInventory(), stack, ItemStack.EMPTY);
            player.drop(dropped, false, Prediction.SERVER_ONLY);
        }
    }

    /**
     * Quenching (phase 10): using a hot piece on a water cauldron cools it at once, uses one
     * level of water, and marks the part as quenched (extra durability for the finished item).
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            ItemStack hot = context.getItemInHand();
            Heat heat = hot.get(ModDataComponents.HEAT.get());
            ItemStack cooled = CastPieces.cooled(hot);
            if (heat != null && !heat.isCold(level.getGameTime()) && cooled.is(com.metallurgia.registry.ModItems.CAST_PIECE.get())) {
                cooled.set(ModDataComponents.QUENCHED.get(), true);
                cooled.set(ModDataComponents.TEMPER_START.get(), level.getGameTime()); // now its temper color starts to change
            }
            if (context.getPlayer() != null) {
                context.getPlayer().setItemInHand(context.getHand(), cooled);
            }
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.25, 0.2, 0.25, 0.02);
        }
        return InteractionResult.SUCCESS;
    }

    /** Burning: like stepping into fire for a moment. */
    public static void burn(Player player) {
        player.igniteForSeconds(2.0F);
    }

    // inventoryTick does not say which slot the stack is in, so find this exact stack object.
    private static void replace(Inventory inventory, ItemStack target, ItemStack replacement) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i) == target) {
                inventory.setItem(i, replacement);
                return;
            }
        }
    }
}
