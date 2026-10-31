package com.metallurgia.accessory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.LegendaryPowers;
import com.metallurgia.metal.Metal;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Accessories: two power slots and four typed cosmetic slots. Powered accessories only work while the
 * player wears a full legendary armor set; its effect then shows around the player (drawn by
 * client.AccessoryLayer) in that metal's color, and does something small (this class).
 */
public final class Accessories {
    /** Power slots: 0 and 1, then 6 and 7 (added later, after the looks slots, so old saves keep their places). */
    public static final int POWER_SLOTS = 2;
    public static final int SLOTS = 8;
    public static final int HAIR_SLOT = 2, CAPE_SLOT = 3, WINGS_SLOT = 4, ORNAMENT_SLOT = 5;

    public static boolean isPowerSlot(int slot) {
        return slot < POWER_SLOTS || slot > ORNAMENT_SLOT;
    }

    /** What is in the six slots: saved, kept on death and sent to every player (to draw the effects). */
    public static final AttachmentType<List<ItemStack>> WORN = AttachmentRegistry.create(id("accessories"), builder -> builder
            .persistent(ItemStack.OPTIONAL_CODEC.listOf()).copyOnDeath().syncWith(ItemStack.OPTIONAL_LIST_STREAM_CODEC, AttachmentSyncPredicate.all()));
    /** Game time when the guardian angel can save the player again. */
    public static final AttachmentType<Long> ANGEL_READY = AttachmentRegistry.create(id("angel_ready"), builder -> builder.persistent(Codec.LONG).copyOnDeath());

    public static final int ANGEL_COOLDOWN = 20 * 60 * 10; // 10 minutes
    private static final Identifier NO_KNOCKBACK = id("gravity_stones");
    /** Where each spirit lantern put its light block (to remove it when the player moves). */
    private static final Map<UUID, GlobalPos> LIGHTS = new HashMap<>();
    /** Where each player stood a second ago (for the light pillar: standing still). */
    private static final Map<UUID, Vec3> LAST_POSITION = new HashMap<>();

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    public static void register() {
        // Fabric owns custom gliding on both sides, retaining vanilla jump input and flight physics.
        net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents.CUSTOM.register((entity,tick)->{
            if(!(entity instanceof Player player)||!canUseWingSlot(player))return false;
            if(tick&&!player.level().isClientSide()&&player.getFallFlyingTicks()%10==0)
                player.gameEvent(net.minecraft.world.level.gameevent.GameEvent.ELYTRA_GLIDE);
            return true;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long time = server.getTickCount();
            server.getPlayerList().getPlayers().forEach(player -> tick(player, time));
        });
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> !(entity instanceof ServerPlayer player) || !guardianAngel(player));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> migrateLegacyCosmetics(handler.player)); // once, when an old save loads
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            removeLight(handler.player);
            LAST_POSITION.remove(handler.player.getUUID());
        });
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> AccessoryAttributes.update(newPlayer));
    }

    // ---- what is worn ----

    public static ItemStack worn(Player player, int slot) {
        List<ItemStack> list = player.getAttached(WORN);
        return list == null || slot >= list.size() ? ItemStack.EMPTY : list.get(slot);
    }

    public static void setWorn(Player player, int slot, ItemStack stack) {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) list.add(worn(player, i));
        list.set(slot, stack);
        player.setAttached(WORN, List.copyOf(list));
    }

    /** The accessory container of a player (the inventory menu's six extra slots). */
    public static AccessoryContainer container(Player player) {
        return ((AccessoryHolder) player).metallurgia$accessories();
    }

    /** Cosmetic ornaments always display; powered accessories still require a full legendary set. */
    public static Set<AccessoryEffect> active(Player player) {
        Set<AccessoryEffect> effects = EnumSet.noneOf(AccessoryEffect.class);
        boolean legendary = LegendaryPowers.fullSet(player) != null;
        for (int i = 0; i < SLOTS; i++) {
            if (worn(player, i).getItem() instanceof AccessoryItem accessory) {
                var effect=accessory.effect();
                if(!isPowerSlot(i) && effect.cosmeticSlotIndex()!=i)continue;
                if(isPowerSlot(i)&&effect.isArmorAdornment()&&!worn(player,effect.cosmeticSlotIndex()).isEmpty())continue;
                if(legendary || effect.isArmorAdornment())effects.add(effect);
            }
        }
        return effects;
    }

    /** Any of the nineteen crafted pairs in the dedicated wing slot grants vanilla-style gliding. */
    public static boolean canUseWingSlot(Player player){
        var stack=worn(player,WINGS_SLOT);
        return stack.getItem() instanceof AccessoryItem item&&item.effect().cosmeticSlotIndex()==WINGS_SLOT
                &&!player.isSpectator()&&!player.onGround()&&!player.isPassenger()&&!player.getAbilities().flying
                &&!player.hasEffect(MobEffects.LEVITATION)&&!player.isInLiquid();
    }

    /** The metal that colors the effects (the full legendary set), or null. */
    public static @Nullable Metal metal(Player player) {
        return LegendaryPowers.fullSet(player);
    }

    /** Old saves kept cosmetics in slots 0/1 (run when the player joins); move only when their own destination is empty. */
    public static void migrateLegacyCosmetics(Player player) {
        for(int i=0;i<SLOTS;i++)if(isPowerSlot(i)&&worn(player,i).getItem() instanceof AccessoryItem item){
            int destination=item.effect().cosmeticSlotIndex();
            if(destination>=0&&!isPowerSlot(destination)&&worn(player,destination).isEmpty()){
                ItemStack stack=worn(player,i);setWorn(player,i,ItemStack.EMPTY);setWorn(player,destination,stack);
            }
        }
    }
    public static boolean accepts(int slot,ItemStack stack){
        if(!(stack.getItem() instanceof AccessoryItem item))return false;
        return isPowerSlot(slot) ? !item.effect().isArmorAdornment() : item.effect().cosmeticSlotIndex()==slot;
    }
    public static ItemStack stackFor(Player player,AccessoryEffect effect){
        for(int i=0;i<SLOTS;i++)if(worn(player,i).getItem() instanceof AccessoryItem a&&a.effect()==effect)return worn(player,i);
        return ItemStack.EMPTY;
    }
    // ---- every tick ----

    private static void tick(ServerPlayer player, long time) {
        if (time % 10 == 0) AccessoryAttributes.update(player); // every accessory's small bonus, full set or not
        Set<AccessoryEffect> effects = player.isSpectator() ? EnumSet.noneOf(AccessoryEffect.class) : active(player);
        AttributeInstance knockback = player.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (knockback != null) {
            // Added once, not every tick: a new modifier each tick would resend the player's attributes every tick.
            boolean stones = effects.contains(AccessoryEffect.GRAVITY_STONES);
            if (stones && !knockback.hasModifier(NO_KNOCKBACK)) knockback.addTransientModifier(new AttributeModifier(NO_KNOCKBACK, 1.0, AttributeModifier.Operation.ADD_VALUE));
            else if (!stones && knockback.hasModifier(NO_KNOCKBACK)) knockback.removeModifier(NO_KNOCKBACK);
        }
        if (effects.contains(AccessoryEffect.SPIRIT_LANTERN)) updateLight(player);
        else removeLight(player);
        if (effects.isEmpty()) return;
        ServerLevel level = player.level();

        if (effects.contains(AccessoryEffect.WINGS_OF_LIGHT) && !player.onGround() && player.fallDistance > 2 && !player.isFallFlying()
                && !player.getAbilities().flying && !player.isShiftKeyDown()) {
            effect(player, MobEffects.SLOW_FALLING, 10, 0);
        }
        if (effects.contains(AccessoryEffect.FAMILIAR) && time % 5 == 0) { // pulls items in
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(6))) {
                Vec3 pull = player.position().add(0, 0.5, 0).subtract(item.position()).normalize().scale(0.35);
                item.setDeltaMovement(pull);
            }
        }
        if (time % 20 == 0) {
            if (effects.contains(AccessoryEffect.ARCANE_BLADES)) effect(player, MobEffects.HASTE, 60, 0);
            if (effects.contains(AccessoryEffect.DRAGON_SPIRIT)) effect(player, MobEffects.FIRE_RESISTANCE, 60, 0);
            if (effects.contains(AccessoryEffect.VOID_RIFT)) effect(player, MobEffects.NIGHT_VISION, 240, 0);
            if (effects.contains(AccessoryEffect.STORM_CROWN)) effect(player, MobEffects.SPEED, 60, 0);
            if (effects.contains(AccessoryEffect.CELESTIAL_MANTLE) && !player.onGround() && !player.getAbilities().flying) effect(player, MobEffects.SLOW_FALLING, 40, 0);
            if (effects.contains(AccessoryEffect.GRIMOIRE)) effect(player, MobEffects.HASTE, 60, 0);
            if (effects.contains(AccessoryEffect.FLAME_CROWN)) effect(player, MobEffects.FIRE_RESISTANCE, 60, 0);
            if (effects.contains(AccessoryEffect.ELEMENTAL_STEPS)) effect(player, MobEffects.SPEED, 60, 0);
            if (effects.contains(AccessoryEffect.FALLING_FEATHERS)) effect(player, MobEffects.JUMP_BOOST, 60, 0);
            Vec3 last = LAST_POSITION.put(player.getUUID(), player.position());
            if (effects.contains(AccessoryEffect.LIGHT_PILLAR) && last != null && last.distanceToSqr(player.position()) < 0.01) {
                effect(player, MobEffects.RESISTANCE, 40, 0);
            }
        }
        if (effects.contains(AccessoryEffect.MAGIC_CIRCLE) && time % 60 == 0) player.heal(1.0F);
        if ((effects.contains(AccessoryEffect.CRYSTALS) || effects.contains(AccessoryEffect.CRYSTAL_CHOIR)) && time % 600 == 0) effect(player, MobEffects.ABSORPTION, 600, 0);
        if (effects.contains(AccessoryEffect.ORBITING_SWORDS) && time % 40 == 0) {
            LivingEntity target = nearestEnemy(player, 2.5);
            if (target != null) {
                target.hurtServer(level, level.damageSources().magic(), 3.0F);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5), target.getZ(), 1, 0, 0, 0, 0);
            }
        }
        if (effects.contains(AccessoryEffect.COMETS) && time % 60 == 0) {
            LivingEntity target = nearestEnemy(player, 5);
            if (target != null) {
                beam(level, player, target, ParticleTypes.FLAME);
                target.igniteForSeconds(4);
                target.hurtServer(level, level.damageSources().magic(), 2.0F);
            }
        }
        if (effects.contains(AccessoryEffect.ELEMENTAL_ORBS) && time % 50 == 0) {
            LivingEntity target = nearestEnemy(player, 6);
            if (target != null) {
                beam(level, player, target, ParticleTypes.END_ROD);
                target.hurtServer(level, level.damageSources().magic(), 2.0F);
            }
        }
    }

    private static void effect(Player player, Holder<MobEffect> effect, int ticks, int amplifier) {
        com.metallurgia.skill.PassiveEffects.keep(player, effect, ticks, amplifier);
    }

    private static @Nullable LivingEntity nearestEnemy(Player player, double range) {
        return player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                        e -> e instanceof Enemy && e.isAlive() && e.distanceTo(player) <= range + 0.5)
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(player))).orElse(null);
    }

    private static void beam(ServerLevel level, Player from, LivingEntity to, net.minecraft.core.particles.ParticleOptions particle) {
        Vec3 start = from.position().add(0, 1.2, 0), end = to.position().add(0, to.getBbHeight() / 2, 0);
        for (int i = 0; i <= 8; i++) {
            Vec3 p = start.lerp(end, i / 8.0);
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    // ---- damage ----

    /** Changes the damage a player takes (and adds the chains to their own hits); called from ForgedEvents.modifyDamage. */
    public static float modifyDamage(LivingEntity target, DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof Player attacker && active(attacker).contains(AccessoryEffect.SPECTRAL_CHAINS)
                && attacker.getRandom().nextFloat() < 0.2F) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1));
        }
        if (!(target instanceof Player player)) return amount;
        Set<AccessoryEffect> effects = active(player);
        if (effects.isEmpty()) return amount;
        boolean melee = source.getDirectEntity() instanceof LivingEntity && !source.is(DamageTypeTags.IS_PROJECTILE);
        if (effects.contains(AccessoryEffect.ORBITING_SHIELDS) && source.is(DamageTypeTags.IS_PROJECTILE) && player.getRandom().nextFloat() < 0.35F) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
            return 0;
        }
        if (effects.contains(AccessoryEffect.SHADOW_CLONE) && melee && player.getRandom().nextFloat() < 0.15F) {
            if (player.level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(1), player.getZ(), 12, 0.3, 0.5, 0.3, 0.02);
            return 0;
        }
        if (effects.contains(AccessoryEffect.PLANETARY_RINGS) && melee && source.getEntity() instanceof LivingEntity attacker) {
            attacker.knockback(1.0, player.getX() - attacker.getX(), player.getZ() - attacker.getZ(), source, amount);
        }
        if (effects.contains(AccessoryEffect.RUNE_HALO)) amount *= 0.9F;
        if (effects.contains(AccessoryEffect.FALLING_FEATHERS) && source.is(DamageTypeTags.IS_FALL)) amount *= 0.5F;
        return amount;
    }

    /** The guardian angel: a deadly hit leaves the player at 5 hearts instead (once every 10 minutes). */
    private static boolean guardianAngel(ServerPlayer player) {
        if (active(player).stream().noneMatch(AccessoryEffect::isGuardian)) return false;
        long now = player.level().getGameTime();
        if (now < player.getAttachedOrElse(ANGEL_READY, 0L)) return false;
        player.setAttached(ANGEL_READY, now + ANGEL_COOLDOWN);
        player.setHealth(10.0F);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.level().sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY(1), player.getZ(), 40, 0.5, 1, 0.5, 0.3);
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
        player.sendSystemMessage(Component.translatable("accessory.metallurgia.guardian_angel.saved"));
        return true;
    }

    // ---- spirit lantern: a real light block at the head ----

    private static void updateLight(ServerPlayer player) {
        BlockPos pos = player.blockPosition().above();
        GlobalPos here = GlobalPos.of(player.level().dimension(), pos);
        GlobalPos old = LIGHTS.get(player.getUUID());
        if (here.equals(old)) return;
        removeLight(player);
        if (player.level().getBlockState(pos).isAir()) {
            player.level().setBlock(pos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14), 3);
            LIGHTS.put(player.getUUID(), here);
        }
    }

    private static void removeLight(ServerPlayer player) {
        GlobalPos old = LIGHTS.remove(player.getUUID());
        if (old == null) return;
        ServerLevel level = player.level().getServer().getLevel(old.dimension());
        if (level != null && level.getBlockState(old.pos()).is(Blocks.LIGHT)) level.setBlock(old.pos(), Blocks.AIR.defaultBlockState(), 3);
    }

    private Accessories() {}
}
