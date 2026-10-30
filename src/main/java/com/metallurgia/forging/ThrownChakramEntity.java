package com.metallurgia.forging;

import com.metallurgia.registry.ModEntities;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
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
 * A thrown chakram. It hits for the chakram's attack damage (a bit more, thanks to the throw)
 * and flies back to the hand that threw it (it drops on the ground if the thrower is gone).
 */
public class ThrownChakramEntity extends ThrowableItemProjectile {
    public ThrownChakramEntity(EntityType<? extends ThrownChakramEntity> type, Level level) {
        super(type, level);
    }

    public ThrownChakramEntity(Level level, LivingEntity owner, ItemStack chakram) {
        super(ModEntities.THROWN_CHAKRAM.get(), owner, level, chakram);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.FORGED.get(ForgedKind.CHAKRAM).get();
    }

    /** Attack damage stored on the chakram (player base 1 + its modifier), +20% for the throw. */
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
        if (level().isClientSide()) return;
        if (getOwner() instanceof Player thrower) {
            if (!thrower.isCreative()) thrower.getInventory().placeItemBackInInventory(getItem().copyWithCount(1), Prediction.SERVER_ONLY);
            level().playSound(null, thrower.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6F, 1.4F);
        } else {
            Block.popResource(level(), blockPosition(), getItem().copyWithCount(1));
        }
        discard();
    }
}
