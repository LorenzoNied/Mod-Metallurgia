package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * What the Smith's Manual knows about a player: the materials they have found (the first time a raw
 * ore, ore, ingot, nugget, gem or piece of a material is in their inventory it gets its own page, and
 * a toast says so), discovery flags that open chapters (the first shaft, gem, legendary metal) and the
 * chapters they have already read (the others show "NEW").
 */
public final class GuideProgress {
    public static final AttachmentType<List<String>> DISCOVERED = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_discovered"), b -> b.persistent(Codec.STRING.listOf()).copyOnDeath());
    public static final AttachmentType<List<String>> SEEN = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_seen"), b -> b.persistent(Codec.STRING.listOf()).copyOnDeath());

    /** Server -> client: a new note in the manual (kind "material" with the metal id, or "chapter" with the chapter id). */
    public record ToastPayload(String kind, String id) implements CustomPacketPayload {
        public static final Type<ToastPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_toast"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ToastPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, ToastPayload::kind, ByteBufCodecs.STRING_UTF8, ToastPayload::id, ToastPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> server: a chapter (at this many notes) has been read. */
    public record SeenPayload(String key) implements CustomPacketPayload {
        public static final Type<SeenPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_seen"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SeenPayload> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(SeenPayload::new, SeenPayload::key).cast();

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    private GuideProgress() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(ToastPayload.TYPE, ToastPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SeenPayload.TYPE, SeenPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SeenPayload.TYPE, (payload, context) -> {
            List<String> seen = new ArrayList<>(context.player().getAttachedOrElse(SEEN, List.of()));
            if (!seen.contains(payload.key()) && payload.key().length() < 64 && seen.size() < 2000) {
                seen.add(payload.key());
                context.player().setAttached(SEEN, List.copyOf(seen));
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 40 != 0) return;
            server.getPlayerList().getPlayers().forEach(GuideProgress::scan);
        });
    }

    public static List<String> discovered(Player player) {
        return player.getAttachedOrElse(DISCOVERED, List.of());
    }

    public static List<String> seen(Player player) {
        return player.getAttachedOrElse(SEEN, List.of());
    }

    /** Looks through the inventory for materials and things the manual does not know yet. */
    public static void scan(ServerPlayer player) {
        List<String> known = discovered(player);
        List<String> found = new ArrayList<>();
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            Metal metal = materialOf(stack);
            if (metal != null) {
                add(known, found, metal.id());
                if (metal.isGem()) add(known, found, "flag:gem");
                if (metal.isLegendary()) add(known, found, "flag:legendary");
            }
            if (ModItems.KINETIC.values().stream().anyMatch(k -> stack.is(k.get()))) add(known, found, "flag:mechanism");
        }
        if (found.isEmpty()) return;
        List<String> all = new ArrayList<>(known);
        all.addAll(found);
        player.setAttached(DISCOVERED, List.copyOf(all));
        for (String id : found) {
            if (id.startsWith("flag:")) continue;
            if (ServerPlayNetworking.canSend(player, ToastPayload.TYPE)) ServerPlayNetworking.send(player, new ToastPayload("material", id));
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    private static void add(List<String> known, List<String> found, String id) {
        if (!known.contains(id) && !found.contains(id)) found.add(id);
    }

    /** The material an item is (raw ore, ore block, ingot, nugget, gem, cast piece, forged item), or null. */
    public static @Nullable Metal materialOf(ItemStack stack) {
        Metal cast = stack.get(ModDataComponents.CAST_METAL.get());
        if (cast != null && cast.hasFluid() || cast != null && cast.isGem()) return cast;
        Item item = stack.getItem();
        for (Metal metal : Metal.values()) {
            if (is(item, ModItems.RAW.get(metal)) || is(item, ModItems.INGOTS.get(metal)) || is(item, ModItems.NUGGETS.get(metal)) || is(item, ModItems.GEMS.get(metal))) return metal;
            var ores = ModBlocks.ORES.get(metal);
            if (ores != null && ores.values().stream().anyMatch(ore -> item == ore.get().asItem())) return metal;
        }
        if (item == Items.RAW_IRON || item == Items.IRON_INGOT || item == Items.IRON_ORE || item == Items.DEEPSLATE_IRON_ORE) return Metal.IRON;
        if (item == Items.RAW_GOLD || item == Items.GOLD_INGOT || item == Items.GOLD_ORE || item == Items.DEEPSLATE_GOLD_ORE || item == Items.NETHER_GOLD_ORE) return Metal.GOLD;
        if (item == Items.RAW_COPPER || item == Items.COPPER_INGOT || item == Items.COPPER_ORE || item == Items.DEEPSLATE_COPPER_ORE) return Metal.COPPER;
        if (item == Items.EMERALD || item == Items.EMERALD_ORE || item == Items.DEEPSLATE_EMERALD_ORE) return Metal.EMERALD;
        if (item == Items.AMETHYST_SHARD) return Metal.AMETHYST;
        if (item == Items.QUARTZ || item == Items.NETHER_QUARTZ_ORE) return Metal.QUARTZ;
        return null;
    }

    private static boolean is(Item item, com.metallurgia.platform.DeferredItem<? extends Item> holder) {
        return holder != null && holder.get() == item;
    }
}
