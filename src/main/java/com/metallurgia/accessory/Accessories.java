package com.metallurgia.accessory;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.metallurgia.Metallurgia;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * The looks a player wears: hair, cape and wings, each in its own inventory slot. They always show (no armor needed)
 * and do nothing, except that the wings glide like an elytra. They are saved, kept on death and sent to every player.
 * (The power accessories, guardians and ornaments were removed: backup/acessorios.)
 */
public final class Accessories {
    /**
     * The 3 slots. They keep their places in the old 8-slot list, so saved worlds keep their looks: 0 and 1 (and 5 to 7
     * in old saves) were the power and ornament slots, emptied when the player joins ({@link #cleanUpOldSave}).
     */
    public static final int HAIR_SLOT = 2, CAPE_SLOT = 3, WINGS_SLOT = 4;
    public static final int SLOTS = 5;
    public static final int[] LOOK_SLOTS = {HAIR_SLOT, CAPE_SLOT, WINGS_SLOT};
    private static final int OLD_SLOTS = 8;

    /** A saved stack whose item no longer exists (a removed accessory) loads as empty instead of losing the whole list. */
    private static final Codec<ItemStack> LENIENT_STACK = new Codec<>() {
        @Override
        public <T> DataResult<Pair<ItemStack, T>> decode(DynamicOps<T> ops, T input) {
            DataResult<Pair<ItemStack, T>> result = ItemStack.OPTIONAL_CODEC.decode(ops, input);
            return result.result().isPresent() ? result : DataResult.success(Pair.of(ItemStack.EMPTY, ops.empty()));
        }

        @Override
        public <T> DataResult<T> encode(ItemStack stack, DynamicOps<T> ops, T prefix) {
            return ItemStack.OPTIONAL_CODEC.encode(stack, ops, prefix);
        }
    };

    /** What is in the slots: saved, kept on death and sent to every player (to draw the looks). */
    public static final AttachmentType<List<ItemStack>> WORN = AttachmentRegistry.create(id("accessories"), builder -> builder
            .persistent(LENIENT_STACK.listOf()).copyOnDeath().syncWith(ItemStack.OPTIONAL_LIST_STREAM_CODEC, AttachmentSyncPredicate.all()));

    /** The attributes the old power accessories gave a bonus to (saved on the player as "accessory_slot_N"). */
    private static final List<Holder<Attribute>> OLD_BONUSES = List.of(Attributes.BURNING_TIME, Attributes.ARMOR_TOUGHNESS,
            Attributes.ATTACK_SPEED, Attributes.LUCK, Attributes.SNEAKING_SPEED, Attributes.OXYGEN_BONUS, Attributes.MOVEMENT_SPEED,
            Attributes.KNOCKBACK_RESISTANCE, Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ENTITY_INTERACTION_RANGE, Attributes.ARMOR);

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    public static void register() {
        // Fabric owns custom gliding on both sides, retaining vanilla jump input and flight physics.
        EntityElytraEvents.CUSTOM.register((entity, tick) -> {
            if (!(entity instanceof Player player) || !canUseWingSlot(player)) return false;
            if (tick && !player.level().isClientSide() && player.getFallFlyingTicks() % 10 == 0)
                player.gameEvent(GameEvent.ELYTRA_GLIDE);
            return true;
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> cleanUpOldSave(handler.player));
    }

    public static boolean isLookSlot(int slot) {
        return slot == HAIR_SLOT || slot == CAPE_SLOT || slot == WINGS_SLOT;
    }

    // ---- what is worn ----

    public static ItemStack worn(Player player, int slot) {
        List<ItemStack> list = player.getAttached(WORN);
        return list == null || slot >= list.size() || !isLookSlot(slot) ? ItemStack.EMPTY : list.get(slot);
    }

    public static void setWorn(Player player, int slot, ItemStack stack) {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) list.add(worn(player, i));
        list.set(slot, stack);
        player.setAttached(WORN, List.copyOf(list));
    }

    /** The accessory container of a player (the inventory menu's extra slots). */
    public static AccessoryContainer container(Player player) {
        return ((AccessoryHolder) player).metallurgia$accessories();
    }

    /** The looks being worn, each in its own slot. */
    public static Set<AccessoryEffect> active(Player player) {
        Set<AccessoryEffect> effects = EnumSet.noneOf(AccessoryEffect.class);
        for (int slot : LOOK_SLOTS) {
            if (worn(player, slot).getItem() instanceof AccessoryItem accessory && accessory.effect().cosmeticSlotIndex() == slot) {
                effects.add(accessory.effect());
            }
        }
        return effects;
    }

    /** Any of the crafted pairs in the wing slot grants vanilla-style gliding. */
    public static boolean canUseWingSlot(Player player) {
        var stack = worn(player, WINGS_SLOT);
        return stack.getItem() instanceof AccessoryItem item && item.effect().cosmeticSlotIndex() == WINGS_SLOT
                && !player.isSpectator() && !player.onGround() && !player.isPassenger() && !player.getAbilities().flying
                && !player.hasEffect(MobEffects.LEVITATION) && !player.isInLiquid();
    }

    /**
     * When a player joins: a look left in an old slot (power or ornament) goes to its own slot, or back to the inventory
     * if that one is taken; the removed accessories (no longer items) are already gone. The old accessories' attribute
     * bonuses are taken off too.
     */
    public static void cleanUpOldSave(ServerPlayer player) {
        List<ItemStack> list = player.getAttached(WORN);
        if (list != null) {
            boolean changed = list.size() != SLOTS;
            List<ItemStack> looks = new ArrayList<>();
            for (int i = 0; i < SLOTS; i++) looks.add(i < list.size() && isLookSlot(i) ? list.get(i) : ItemStack.EMPTY);
            for (int i = 0; i < list.size(); i++) {
                ItemStack stack = list.get(i);
                if (isLookSlot(i) || stack.isEmpty()) continue;
                changed = true;
                int slot = stack.getItem() instanceof AccessoryItem item ? item.effect().cosmeticSlotIndex() : -1;
                if (slot >= 0 && looks.get(slot).isEmpty()) looks.set(slot, stack);
                else player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
            }
            if (changed) player.setAttached(WORN, List.copyOf(looks));
        }
        for (Holder<Attribute> attribute : OLD_BONUSES) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) continue;
            for (int slot = 0; slot < OLD_SLOTS; slot++) instance.removeModifier(id("accessory_slot_" + slot));
        }
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    public static boolean accepts(int slot, ItemStack stack) {
        return stack.getItem() instanceof AccessoryItem item && item.effect().cosmeticSlotIndex() == slot;
    }

    public static ItemStack stackFor(Player player, AccessoryEffect effect) {
        for (int slot : LOOK_SLOTS) if (worn(player, slot).getItem() instanceof AccessoryItem a && a.effect() == effect) return worn(player, slot);
        return ItemStack.EMPTY;
    }

    private Accessories() {}
}
