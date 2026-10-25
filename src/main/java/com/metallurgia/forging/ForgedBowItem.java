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

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        int duration = getUseDuration(stack, entity);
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
