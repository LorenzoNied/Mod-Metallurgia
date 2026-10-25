package com.metallurgia.forging;

import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * A thrown knife. It hits for the knife's attack damage (a bit more, thanks to the throw)
 * and then drops on the ground so it can be picked up again (not in creative mode).
 */
public class ThrowingKnifeEntity extends ThrowableItemProjectile {
    public ThrowingKnifeEntity(EntityType<? extends ThrowingKnifeEntity> type, Level level) {
        super(type, level);
    }

    public ThrowingKnifeEntity(Level level, LivingEntity owner, ItemStack knife) {
        super(ModEntities.THROWING_KNIFE.get(), owner, level, knife);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FORGED.get(ForgedKind.THROWING_KNIFE).get();
    }

    /** Attack damage stored on the knife (player base 1 + the knife's modifier), +20% for the throw. */
    private float damage() {
        ItemAttributeModifiers modifiers = getItem().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double amount = 1;
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) amount += entry.modifier().amount();
        }
        return (float) (amount * 1.2);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        Entity target = hit.getEntity();
        target.hurt(damageSources().thrown(this, getOwner()), damage());
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) {
            boolean creative = getOwner() instanceof Player player && player.isCreative();
                        if (getItem().getItem() instanceof ChakramItem && getOwner() instanceof Player thrower) {
                // The chakram flies back to the hand that threw it.
                thrower.getInventory().placeItemBackInInventory(getItem().copyWithCount(1), net.minecraft.util.Prediction.SERVER_ONLY);
                level().playSound(null, thrower.blockPosition(), net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.PLAYERS, 0.6F, 1.4F);
            } else if (!creative) {
                Block.popResource(level(), blockPosition(), getItem().copyWithCount(1));
            }
            discard();
        }
    }
}
