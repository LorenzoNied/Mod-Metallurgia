package com.metallurgia.forging;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * Heavy throwing weapons (anchor, thunder hammer, throwing axe): they hit in melee like a big
 * weapon; hold right-click to wind up and let go to throw (see {@link HeavyThrownEntity}).
 * Holding one makes you a little slower (ForgedEvents).
 */
public class HeavyThrowItem extends ForgedItem {
    public HeavyThrowItem(Properties properties, ForgedKind kind) {
        super(properties, kind);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    /** Ticks of winding up before a throw (the anchor is the heaviest). */
    private int windUp() {
        return kind() == ForgedKind.ANCHOR ? 20 : 12;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.getItemInHand(hand).nextDamageWillBreak()) return InteractionResult.FAIL;
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player) || getUseDuration(stack, entity) - remainingTime < windUp() || stack.nextDamageWillBreak()) return false;
        if (level instanceof ServerLevel server) {
            stack.hurtWithoutBreaking(1, player);
            ItemStack thrown = player.hasInfiniteMaterials() ? stack.copyWithCount(1) : stack.consumeAndReturn(1, player);
            HeavyThrownEntity projectile = new HeavyThrownEntity(server, player, thrown);
            float speed = switch (kind()) {
                case ANCHOR -> 1.3F;
                case THUNDER_HAMMER -> 1.8F;
                default -> 2.0F;
            };
            projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, speed, 1.0F);
            server.addFreshEntity(projectile);
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.6F);
        }
        return true;
    }
}
