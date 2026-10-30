package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ThrownChakramEntity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;

/** Entity types: the thrown chakram, forged arrows, heavy weapons in flight and skill effects. */
public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Metallurgia.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownChakramEntity>> THROWN_CHAKRAM =
            ENTITIES.registerEntityType("thrown_chakram", ThrownChakramEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).noLootTable());

    public static final DeferredHolder<EntityType<?>, EntityType<com.metallurgia.forging.ForgedArrowEntity>> FORGED_ARROW =
            ENTITIES.registerEntityType("forged_arrow", com.metallurgia.forging.ForgedArrowEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).noLootTable());

    public static final DeferredHolder<EntityType<?>, EntityType<com.metallurgia.forging.HeavyThrownEntity>> HEAVY_THROWN =
            ENTITIES.registerEntityType("heavy_thrown", com.metallurgia.forging.HeavyThrownEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.6F, 0.6F).clientTrackingRange(6).updateInterval(2).noLootTable());

    public static final DeferredHolder<EntityType<?>, EntityType<com.metallurgia.skill.SkillEffectEntity>> SKILL_EFFECT =
            ENTITIES.registerEntityType("skill_effect", com.metallurgia.skill.SkillEffectEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noLootTable().noSave());

    public static final DeferredHolder<EntityType<?>, EntityType<com.metallurgia.skill.SkillProjectile>> SKILL_PROJECTILE =
            ENTITIES.registerEntityType("skill_projectile", com.metallurgia.skill.SkillProjectile::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noLootTable());

    private ModEntities() {}
}
