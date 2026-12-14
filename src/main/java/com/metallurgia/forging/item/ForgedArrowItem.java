package com.metallurgia.forging.item;

import java.util.List;

import com.metallurgia.casting.CastPieces;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

/** Forged arrows: one item for every metal (kept in a component), shot as a {@link ForgedArrowEntity}. */
public class ForgedArrowItem extends ArrowItem {
    public ForgedArrowItem(Properties properties) {
        super(properties);
    }

    /** Forged arrows of a metal: the metal and its color (for the tinted arrowhead in the inventory). */
    public static void setMetal(ItemStack stack, Metal metal) {
        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(), List.of(metal.color())));
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity owner, @Nullable ItemStack weapon) {
        return new ForgedArrowEntity(level, owner, stack.copyWithCount(1), weapon);
    }

    @Override
    public Projectile asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        ForgedArrowEntity arrow = new ForgedArrowEntity(level, position.x(), position.y(), position.z(), stack.copyWithCount(1), null);
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }

    @Override
    public Component getName(ItemStack stack) {
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) return super.getName(stack);
        return Component.translatable(getDescriptionId() + ".named", CastPieces.metalName(metal));
    }
}
