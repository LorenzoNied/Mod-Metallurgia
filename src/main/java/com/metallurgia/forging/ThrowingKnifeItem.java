package com.metallurgia.forging;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Throwing knives stack up to 16; right-click throws one. */
public class ThrowingKnifeItem extends ForgedItem {
    public ThrowingKnifeItem(Properties properties) {
        super(properties, ForgedKind.THROWING_KNIFE);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.6F, 1.6F);
        if (level instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileFromRotation(ThrowingKnifeEntity::new, serverLevel, stack, player, 0.0F, 1.8F, 0.8F);
        }
        stack.consume(1, player);
        player.getCooldowns().addCooldown(stack, 8);
        return InteractionResult.SUCCESS;
    }
}
