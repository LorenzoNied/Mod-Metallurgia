package com.metallurgia.casting;

import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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

    /** Into a water cauldron: uses one level of water (see {@link #quench}). */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel && context.getPlayer() != null) {
            context.getPlayer().setItemInHand(context.getHand(), quench(serverLevel, context.getItemInHand()));
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            hiss(serverLevel, Vec3.atCenterOf(pos).add(0, 0.5, 0));
        }
        return InteractionResult.SUCCESS;
    }

    /** Into water in the world (a river, a lake, a pool): right-click while looking at it. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK || !level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            player.setItemInHand(hand, quench(serverLevel, player.getItemInHand(hand)));
            hiss(serverLevel, hit.getLocation());
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Quenching cools a hot piece at once. A fresh cast just becomes a rough piece (without the stress
     * of cooling in the air); a forged piece is hardened: it is marked as quenched (extra durability for
     * the finished item) and starts its temper colors.
     */
    public static ItemStack quench(ServerLevel level, ItemStack hot) {
        Heat heat = hot.get(ModDataComponents.HEAT.get());
        boolean forged = CastPieces.isForged(hot);
        ItemStack cooled = CastPieces.cooled(hot, true);
        if (forged && heat != null && !heat.isCold(level.getGameTime()) && cooled.is(ModItems.CAST_PIECE.get())) {
            cooled.set(ModDataComponents.QUENCHED.get(), true);
            cooled.set(ModDataComponents.TEMPER_START.get(), level.getGameTime()); // now its temper color starts to change
        }
        return cooled;
    }

    private static void hiss(ServerLevel level, Vec3 at) {
        level.playSound(null, BlockPos.containing(at), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 12, 0.25, 0.2, 0.25, 0.02);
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
