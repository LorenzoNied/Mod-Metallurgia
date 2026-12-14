package com.metallurgia.forging.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A forged crossbow: like the vanilla crossbow, but its metal makes the bolt hit harder (see {@link ForgedBows}). */
public class ForgedCrossbowItem extends CrossbowItem {
    public ForgedCrossbowItem(Properties properties) {
        super(properties);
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
