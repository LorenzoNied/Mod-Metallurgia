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

/** The chakram: right-click throws the disc; it hits and comes back to your hand (it wears 1 durability per throw). */
public class ChakramItem extends ForgedItem {
    public ChakramItem(Properties properties) {
        super(properties, ForgedKind.CHAKRAM);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.6F, 1.9F);
        if (level instanceof ServerLevel server) {
            stack.hurtWithoutBreaking(1, player);
            ItemStack thrown = stack.copyWithCount(1);
            Projectile.spawnProjectileFromRotation(ThrownChakramEntity::new, server, thrown, player, 0.0F, 1.6F, 0.5F);
            if (!player.isCreative()) stack.shrink(1);
        }
        player.getCooldowns().addCooldown(stack, 20);
        return InteractionResult.SUCCESS;
    }
}
