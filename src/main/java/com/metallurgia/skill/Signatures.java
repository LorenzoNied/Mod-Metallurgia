package com.metallurgia.skill;

import java.util.List;

import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.power.EndPowers;
import com.metallurgia.forging.power.NetherPowers;
import com.metallurgia.metal.Metal;
import com.metallurgia.skill.SkillEffectEntity.Shape;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The exclusive power of each magic metal and crystal: it goes off at the end of every weapon
 * skill (and charged shot) made of it, on top of the element.
 */
public final class Signatures {
    private Signatures() {}

    /** Name key of a material's exclusive power ("signature.metallurgia.ignite"), or null if it has none. */
    public static @Nullable String key(@Nullable Metal metal) {
        return metal != null && metal.hasPowers() ? "signature.metallurgia." + Fusions.primary(metal).id() : null;
    }

    public static void trigger(ServerLevel level, LivingEntity user, Vec3 at, @Nullable Metal material, float power) {
        if (material == null || !material.hasPowers()) return;
        if (material.isNether()) { // the Nether metals' skills
            NetherPowers.signature(level, user, at, material, power);
            return;
        }
        if (material.isEnd()) { // the End metals' skills
            EndPowers.signature(level, user, at, material, power);
            return;
        }
        Metal metal = Fusions.primary(material); // a fusion uses the signature of its first material
        Element element = Element.of(metal);
        switch (metal) {
            case IGNITE -> { // Meteor: a fireball falls from the sky
                WeaponSkills.schedule(level, 15, () -> {
                    ElementEffects.burst(level, user, at, 4, Element.FIRE, power);
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                    level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F, 0.8F);
                });
                for (int i = 0; i < 15; i++) level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 15 - i, at.z, 3, 0.3, 0.3, 0.3, 0);
            }
            case GLACITE -> enemies(level, user, at, 5).forEach(e -> { // Ice Prison: frozen in place
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 9));
                e.setTicksFrozen(300);
                level.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY(1), e.getZ(), 20, 0.4, 0.6, 0.4, 0.02);
            });
            case UMBRITE -> WeaponSkills.blackHole(level, user, at, 6, 80, power * 0.2F); // Black Hole
            case SOLARITE -> { // Solar Pillar: a column of light burns for 2 seconds
                SkillEffectEntity.spawn(level, Shape.BEAM, at.add(0, 12, 0), 0, 90, 2.5F, 12, Element.LIGHT.color, 40);
                for (int t = 0; t < 4; t++) WeaponSkills.schedule(level, t * 10, () -> ElementEffects.burst(level, user, at, 2.5, Element.LIGHT, power * 0.4F));
            }
            case FULGURITE -> { // Chain Lightning: jumps between 5 enemies
                List<LivingEntity> chain = enemies(level, user, at, 10);
                for (int i = 0; i < Math.min(5, chain.size()); i++) {
                    LivingEntity e = chain.get(i);
                    WeaponSkills.schedule(level, i * 4, () -> {
                        ElementEffects.lightning(level, e.position(), user);
                        ElementEffects.hit(user, e, Element.LIGHTNING, power * 0.5F);
                    });
                }
            }
            case ABYSSITE -> enemies(level, user, at, 7).forEach(e -> { // Tidal Wave: everything is swept away
                Vec3 away = e.position().subtract(at).normalize().scale(2.2);
                e.push(away.x, 0.5, away.z);
                e.needsSync = true;
                level.sendParticles(ParticleTypes.SPLASH, e.getX(), e.getY(), e.getZ(), 30, 0.5, 0.3, 0.5, 0.2);
            });
            case RESOLVITE -> { // Unbreakable Will: almost untouchable for 3 seconds
                user.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 60, 3));
                SkillEffectEntity.spawn(level, Shape.ORB, user.position().add(0, 1, 0), 0, 0, 2.5F, 0, element.color, 60);
            }
            case COURAGITE -> { // War Cry: you and the players near you get strength and speed
                for (Player ally : level.getEntitiesOfClass(Player.class, user.getBoundingBox().inflate(8))) {
                    ally.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 200, 1));
                    ally.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1));
                }
                level.playSound(null, user.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0F, 1.3F);
            }
            case FURORITE -> { // Frenzy: strength III and fast attacks
                user.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 120, 2));
                user.addEffect(new MobEffectInstance(MobEffects.HASTE, 120, 2));
            }
            case ESPERITE -> { // Pulse of Hope: heals you and the players near you
                for (Player ally : level.getEntitiesOfClass(Player.class, user.getBoundingBox().inflate(8))) {
                    ally.heal(8);
                    ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                }
                SkillEffectEntity.spawn(level, Shape.RING, user.position().add(0, 0.05, 0), 0, 0, 16, 0, element.color, 20);
            }
            case VAPORITE -> enemies(level, user, at, 5).forEach(e -> { // Steam Blast: burns and blinds
                e.igniteForSeconds(4);
                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0));
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                level.sendParticles(ParticleTypes.CLOUD, e.getX(), e.getY(1), e.getZ(), 15, 0.4, 0.5, 0.4, 0.05);
            });
            case ECLIPSITE -> { // Eclipse: darkness on enemies, you vanish for 5 seconds
                enemies(level, user, at, 10).forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0)));
                enemies(level, user, at, 10).forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0)));
                user.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0));
            }
            case TEMPESTITE -> { // Storm: 6 bolts fall around
                for (int i = 0; i < 6; i++) {
                    double angle = Math.PI * 2 * i / 6;
                    Vec3 p = at.add(Math.cos(angle) * 4, 0, Math.sin(angle) * 4);
                    WeaponSkills.schedule(level, i * 5, () -> {
                        ElementEffects.lightning(level, p, user);
                        ElementEffects.burst(level, user, p, 2, Element.LIGHTNING, power * 0.4F);
                    });
                }
            }
            case ETHEREAL_CRYSTAL -> { // Ethereal Phase: untouchable for 2 seconds, a leap forward
                user.setInvulnerableTime(40);
                user.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 4));
                Vec3 look = user.getLookAngle();
                user.push(look.x * 1.5, 0.6, look.z * 1.5);
                user.needsSync = true;
            }
            case BLOOD_CRYSTAL -> { // Blood Nova: hurts all around and heals you for each one
                int count = ElementEffects.burst(level, user, user.position(), 5, Element.BLOOD, power * 0.6F).size();
                user.heal(2 * count);
            }
            case VOID_CRYSTAL -> enemies(level, user, at, 6).forEach(e -> { // Rift: enemies are thrown away through space
                double angle = level.getRandom().nextDouble() * Math.PI * 2;
                e.teleportTo(e.getX() + Math.cos(angle) * 10, e.getY() + 1, e.getZ() + Math.sin(angle) * 10);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getY(1), e.getZ(), 30, 0.4, 0.6, 0.4, 0.1);
            });
            case SOLAR_CRYSTAL -> { // Sunburst: a ring of fire that marks everything it touches
                ElementEffects.burst(level, user, user.position(), 6, Element.FIRE, power * 0.7F)
                        .forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0)));
            }
            case GLACIAL_CRYSTAL -> { // Blizzard: 5 seconds of storm that slows and hurts
                for (int t = 0; t < 5; t++) WeaponSkills.schedule(level, t * 20, () -> {
                    for (LivingEntity e : enemies(level, user, at, 6)) ElementEffects.hit(user, e, Element.ICE, power * 0.25F);
                    level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 2, at.z, 80, 5, 2, 5, 0.05);
                });
            }
            case SPIRIT_CRYSTAL -> { // Guardian Spirits: two spirit wolves fight for you for 20 seconds
                if (!(user instanceof Player player)) return;
                for (int i = 0; i < 2; i++) {
                    var wolf = EntityTypes.WOLF.create(level, EntitySpawnReason.MOB_SUMMONED);
                    if (wolf == null) continue;
                    wolf.snapTo(user.getX() + (i == 0 ? 1 : -1), user.getY(), user.getZ(), user.getYRot(), 0);
                    wolf.tame(player);
                    wolf.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0));
                    wolf.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 400, 1));
                    level.addFreshEntity(wolf);
                    WeaponSkills.schedule(level, 400, () -> {
                        level.sendParticles(ParticleTypes.SOUL, wolf.getX(), wolf.getY(0.5), wolf.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
                        wolf.discard();
                    });
                }
            }
            default -> {
            }
        }
    }

    private static List<LivingEntity> enemies(ServerLevel level, LivingEntity user, Vec3 at, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius),
                e -> e != user && e.isAlive() && !(e instanceof Player) && !(e instanceof TamableAnimal t && t.isTame()));
    }
}
