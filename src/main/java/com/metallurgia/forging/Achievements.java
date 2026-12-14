package com.metallurgia.forging;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The Metallurgia achievements (data/metallurgia/advancement: each has one "done" criterion, given from here) and the
 * Grand Smith title. To be a Grand Smith: every craft at level 30, a full armor (head, chest, legs, feet) of every
 * metal, and every kind of weapon (any metal) forged by the player. What a player has forged is kept on the player.
 */
public final class Achievements {
    /** What this player has made at a bench: "KIND:metal" (BOW and CROSSBOW for bows). */
    public static final AttachmentType<List<String>> FORGED = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_collection"), builder -> builder.persistent(Codec.STRING.listOf()).copyOnDeath());
    /** The Grand Smith title (everyone sees it: chat, name tag, player list). */
    public static final AttachmentType<Boolean> GRAND_SMITH = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "grand_smith"), builder -> builder.persistent(Codec.BOOL).copyOnDeath()
                    .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

    public static final int GRAND_LEVEL = 30;
    private static final Set<EquipmentSlot> ARMOR_SLOTS = EnumSet.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    /** The kinds of weapon a Grand Smith must have made (bows and crossbows too). */
    public static final List<String> WEAPONS = List.of("LONGSWORD", "KATANA", "RAPIER", "GREATSWORD", "DAGGER", "STILETTO", "PIKE", "HALBERD", "GLAIVE",
            "FLANGED_MACE", "WARHAMMER", "WAR_AXE", "CLEAVER", "SCYTHE", "FORGED_TRIDENT", "LANCE", "DOUBLE_BLADE", "BOW", "CROSSBOW");

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (player instanceof ServerPlayer serverPlayer && id.getNamespace().equals(Metallurgia.MODID) && id.getPath().endsWith("_ore")) award(serverPlayer, "ore");
        });
    }

    /** Gives this achievement (and the tab's root), if the player does not have it yet. */
    public static void award(ServerPlayer player, String id) {
        var server = player.level().getServer();
        if (server == null) return;
        for (String key : id.equals("root") ? List.of("root") : List.of("root", id)) {
            var holder = server.getAdvancements().get(Identifier.fromNamespaceAndPath(Metallurgia.MODID, key));
            if (holder != null) player.getAdvancements().award(holder, "done");
        }
    }

    public static boolean isGrandSmith(Player player) {
        return player.getAttachedOrElse(GRAND_SMITH, false);
    }

    /** A craft went up a level: its achievements at 10, 20 and 30. */
    public static void onLevel(ServerPlayer player, SmithSkill.Craft craft, int level) {
        for (int step : new int[]{10, 20, 30}) if (level >= step) award(player, craft.id + "_" + step);
        checkGrandSmith(player);
    }

    /** An item came out of a bench. */
    public static void onAssembled(ServerPlayer player, ItemStack item) {
        award(player, "assembled");
        Metal metal = item.get(ModDataComponents.CAST_METAL.get());
        if (Quality.of(item.getOrDefault(ModDataComponents.PURITY.get(), 0)) == Quality.MASTERWORK) award(player, "masterwork");
        if (metal != null && metal.isLegendary()) award(player, "legendary");
        if (metal != null && Fusions.isFusion(metal)) award(player, "fusion");
        String kind = null;
        if (item.getItem() instanceof ForgedItem forged) kind = forged.kind().name();
        else if (item.getItem() instanceof ForgedBowItem) kind = "BOW";
        else if (item.getItem() instanceof ForgedCrossbowItem) kind = "CROSSBOW";
        if (kind != null && (kind.equals("BOW") || kind.equals("CROSSBOW"))) award(player, "bowyer");
        if (BuiltInRegistries.ITEM.getKey(item.getItem()).getPath().contains("wings")) award(player, "wings");
        if (kind == null || metal == null) return;
        List<String> list = new ArrayList<>(player.getAttachedOrElse(FORGED, List.of()));
        String key = kind + ":" + metal.id();
        if (!list.contains(key)) {
            list.add(key);
            player.setAttached(FORGED, list);
        }
        if (armorSlots(list).getOrDefault(metal.id(), EnumSet.noneOf(EquipmentSlot.class)).containsAll(ARMOR_SLOTS)) award(player, "armor_set");
        checkGrandSmith(player);
    }

    /** For each metal, which armor slots the player has made a piece for. */
    private static Map<String, Set<EquipmentSlot>> armorSlots(List<String> forged) {
        Map<String, Set<EquipmentSlot>> slots = new HashMap<>();
        for (String entry : forged) {
            int colon = entry.indexOf(':');
            if (colon < 0) continue;
            try {
                EquipmentSlot slot = ForgedKind.valueOf(entry.substring(0, colon)).slot;
                if (slot != null && ARMOR_SLOTS.contains(slot)) slots.computeIfAbsent(entry.substring(colon + 1), k -> EnumSet.noneOf(EquipmentSlot.class)).add(slot);
            } catch (IllegalArgumentException notAKind) {
                // BOW, CROSSBOW
            }
        }
        return slots;
    }

    /** The metals a full armor must be made of (every metal but the additives). */
    public static List<Metal> armorMetals() {
        return Arrays.stream(Metal.values()).filter(m -> m.kind() != Metal.Kind.ADDITIVE).toList();
    }

    /** How many things a player is still missing to be a Grand Smith (0 = a Grand Smith). */
    public static int missing(List<String> forged, Map<SmithSkill.Craft, Integer> levels) {
        int missing = 0;
        for (SmithSkill.Craft craft : SmithSkill.Craft.values()) if (levels.getOrDefault(craft, 1) < GRAND_LEVEL) missing++;
        Map<String, Set<EquipmentSlot>> slots = armorSlots(forged);
        for (Metal metal : armorMetals()) {
            Set<EquipmentSlot> made = slots.getOrDefault(metal.id(), Set.of());
            for (EquipmentSlot slot : ARMOR_SLOTS) if (!made.contains(slot)) missing++;
        }
        Set<String> kinds = new HashSet<>();
        for (String entry : forged) kinds.add(entry.substring(0, Math.max(0, entry.indexOf(':'))));
        for (String weapon : WEAPONS) if (!kinds.contains(weapon)) missing++;
        return missing;
    }

    private static void checkGrandSmith(ServerPlayer player) {
        if (isGrandSmith(player)) return;
        Map<SmithSkill.Craft, Integer> levels = new EnumMap<>(SmithSkill.Craft.class);
        for (SmithSkill.Craft craft : SmithSkill.Craft.values()) levels.put(craft, SmithSkill.level(player, craft));
        if (missing(player.getAttachedOrElse(FORGED, List.of()), levels) > 0) return;
        player.setAttached(GRAND_SMITH, true);
        award(player, "grand_smith");
        var server = player.level().getServer();
        if (server != null) {
            server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, player));
            server.getPlayerList().broadcastSystemMessage(Component.translatable("metallurgia.title.grand_smith.announce", player.getName()).withStyle(ChatFormatting.GOLD), false);
        }
    }

    /** "[Grand Smith] " before the name. */
    public static Component title() {
        return Component.translatable("metallurgia.title.grand_smith").withStyle(ChatFormatting.GOLD).append(" ");
    }

    private Achievements() {}
}
