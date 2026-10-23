package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ThrowingKnifeEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Entity types: the thrown knife. */
public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Metallurgia.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrowingKnifeEntity>> THROWING_KNIFE =
            ENTITIES.registerEntityType("throwing_knife", ThrowingKnifeEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).noLootTable());

    private ModEntities() {}
}
