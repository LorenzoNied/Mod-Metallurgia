package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.item.ForgedArrowEntity;
import com.metallurgia.forging.item.ForgedTridentEntity;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;
import com.metallurgia.skill.SkillEffectEntity;
import com.metallurgia.skill.SkillProjectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Entity types: forged arrows, thrown forged tridents and skill effects. */
public final class ModEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(Metallurgia.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<ForgedArrowEntity>> FORGED_ARROW =
            ENTITIES.registerEntityType("forged_arrow", ForgedArrowEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).noLootTable());

    public static final DeferredHolder<EntityType<?>, EntityType<SkillEffectEntity>> SKILL_EFFECT =
            ENTITIES.registerEntityType("skill_effect", SkillEffectEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noLootTable().noSave());

    public static final DeferredHolder<EntityType<?>, EntityType<SkillProjectile>> SKILL_PROJECTILE =
            ENTITIES.registerEntityType("skill_projectile", SkillProjectile::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).noLootTable());

    /** A thrown forged trident: drawn with its own forged model, bursts with the element of its metal. */
    public static final DeferredHolder<EntityType<?>, EntityType<ForgedTridentEntity>> FORGED_TRIDENT =
            ENTITIES.registerEntityType("forged_trident", ForgedTridentEntity::new, MobCategory.MISC,
                    builder -> builder.sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).noLootTable());

    private ModEntities() {}
}
