package com.metallurgia.forging.item;

import com.metallurgia.forging.ForgedKind;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/**
 * The forged trident: hold right-click and let go to throw it, like the vanilla trident. It comes
 * with Loyalty I (set when it is assembled), so it flies back to the thrower. In flight it is a
 * {@link ForgedTridentEntity}: drawn with the mod's model and bursting with the element of its metal.
 */
public class ForgedTridentItem extends ForgedItem {
    public ForgedTridentItem(Properties properties) {
        super(properties, ForgedKind.FORGED_TRIDENT);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TRIDENT;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.getItemInHand(hand).nextDamageWillBreak()) return InteractionResult.FAIL;
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof Player player) || getUseDuration(stack, entity) - remainingTime < 10 || stack.nextDamageWillBreak()) return false;
        if (level instanceof ServerLevel server) {
            stack.hurtWithoutBreaking(1, player);
            ItemStack thrown = stack.consumeAndReturn(1, player);
            ForgedTridentEntity trident = Projectile.spawnProjectileFromRotation(ForgedTridentEntity::new, server, thrown, player, 0.0F, 2.5F, 1.0F);
            if (player.hasInfiniteMaterials()) trident.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            level.playSound(null, trident, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }
}
