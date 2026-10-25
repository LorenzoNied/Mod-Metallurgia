package com.metallurgia.forging;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A forged bow: like the vanilla bow, but its metal makes it draw faster and shoot harder (see {@link ForgedBows}). */
public class ForgedBowItem extends BowItem {
    public ForgedBowItem(Properties properties) {
        super(properties);
    }

    /** Ticks of drawing for the charged magic shot (a magic circle forms in front of the archer). */
    public static final int CHARGE_TICKS = 60;
    private static final java.util.Map<java.util.UUID, com.metallurgia.skill.SkillEffectEntity> CIRCLES = new java.util.HashMap<>();

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTime) {
        super.onUseTick(level, entity, stack, remainingTime);
        if (!(level instanceof net.minecraft.server.level.ServerLevel server) || !(entity instanceof net.minecraft.world.entity.player.Player player)) return;
        if (player.getCooldowns().isOnCooldown(stack)) return;
        int used = getUseDuration(stack, entity) - remainingTime;
        if (used == CHARGE_TICKS) {
            var element = com.metallurgia.skill.Element.of(stack.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get()));
            CIRCLES.put(player.getUUID(), com.metallurgia.skill.SkillEffectEntity.circleFor(server, player, 1.6F, element.color, 72000));
            server.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.ILLUSIONER_PREPARE_MIRROR, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.2F);
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        int duration = getUseDuration(stack, entity);
        var circle = CIRCLES.remove(entity.getUUID());
        if (circle != null) circle.discard();
        if (circle != null && level instanceof net.minecraft.server.level.ServerLevel server && entity instanceof net.minecraft.world.entity.player.Player player
                && duration - remainingTime >= CHARGE_TICKS) {
            // The charged shot of the bow's element (no arrow used), then the bow rests.
            var metal = stack.get(com.metallurgia.registry.ModDataComponents.CAST_METAL.get());
            float damage = 6 * ForgedBows.power(stack, level);
            com.metallurgia.skill.ElementEffects.chargedShot(server, player, com.metallurgia.skill.Element.of(metal), damage, metal);
            player.getCooldowns().addCooldown(stack, 160);
            stack.hurtAndBreak(2, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            return true;
        }
        return super.releaseUsing(stack, level, entity, ForgedBows.fasterRemaining(duration, remainingTime, ForgedBows.drawSpeed(stack, level)));
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack projectile, boolean isCrit) {
        return ForgedBows.boost(super.createProjectile(level, shooter, weapon, projectile, isCrit), weapon, level);
    }

    @Override
    public Component getName(ItemStack stack) {
        return ForgedBows.name(stack, getDescriptionId(), super.getName(stack));
    }
}
