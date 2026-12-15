package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.TongsItem;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.ForgeHeat;
import com.metallurgia.forging.item.ForgedItem;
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
 * What the Smith's Manual knows about a player, found by looking at their inventory every 2 seconds:
 * - the materials they have found (raw ore, ore, ingot, gem, cast piece...): each gets a page, with where
 *   it was first found ({@link #FOUND_AT}) and a page the player writes on ({@link #NOTES});
 * - flags of what they have done: "flag:melted" (a crucible of molten metal), "flag:cast" and "cast:&lt;shape&gt;"
 *   (a piece out of a mold), "made:&lt;kind&gt;" and "family:&lt;family&gt;" (a forged item), "flag:gem", "flag:legendary";
 *   they open chapters and recipes ({@link GuideRecipes});
 * - the chapters already read (the others show "NEW").
 * A toast tells about each new material, recipe and chapter.
 */
public final class GuideProgress {
    public static final AttachmentType<List<String>> DISCOVERED = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_discovered"), b -> b.persistent(Codec.STRING.listOf()).copyOnDeath());
    public static final AttachmentType<List<String>> SEEN = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_seen"), b -> b.persistent(Codec.STRING.listOf()).copyOnDeath());
    /** Where each material was first found: "dimension|biome|y" (ids, translated by the book). */
    public static final AttachmentType<Map<String, String>> FOUND_AT = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_found_at"), b -> b.persistent(Codec.unboundedMap(Codec.STRING, Codec.STRING)).copyOnDeath());
    /** What the player wrote on each material's page. */
    public static final AttachmentType<Map<String, String>> NOTES = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_notes"), b -> b.persistent(Codec.unboundedMap(Codec.STRING, Codec.STRING)).copyOnDeath());
    /** The longest note on a material's page. */
    public static final int NOTE_LIMIT = 1200;

    /** Server -> client: something new in the manual (kind "material", "recipe" or "chapter", and its id). */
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

    /** Client -> server: the player wrote this on a material's page. */
    public record NotePayload(String material, String text) implements CustomPacketPayload {
        public static final Type<NotePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_note"));
        public static final StreamCodec<RegistryFriendlyByteBuf, NotePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, NotePayload::material, ByteBufCodecs.STRING_UTF8, NotePayload::text, NotePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Chapters opened by a flag, with the toast they give. */
    private static final Map<String, List<String>> CHAPTERS_OF_FLAG = Map.of(
            "flag:melted", List.of("molds"),
            "flag:cast", List.of("parts", "assembly"));

    private GuideProgress() {}

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(ToastPayload.TYPE, ToastPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SeenPayload.TYPE, SeenPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(NotePayload.TYPE, NotePayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SeenPayload.TYPE, (payload, context) -> {
            List<String> seen = new ArrayList<>(context.player().getAttachedOrElse(SEEN, List.of()));
            if (!seen.contains(payload.key()) && payload.key().length() < 64 && seen.size() < 2000) {
                seen.add(payload.key());
                context.player().setAttached(SEEN, List.copyOf(seen));
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(NotePayload.TYPE, (payload, context) -> {
            // Only for materials the player found (any in creative); the text is cut to the limit.
            if (!discovered(context.player()).contains(payload.material()) && !context.player().isCreative()) return;
            Map<String, String> notes = new HashMap<>(context.player().getAttachedOrElse(NOTES, Map.of()));
            String text = payload.text().length() > NOTE_LIMIT ? payload.text().substring(0, NOTE_LIMIT) : payload.text();
            if (text.isBlank()) notes.remove(payload.material());
            else notes.put(payload.material(), text);
            context.player().setAttached(NOTES, Map.copyOf(notes));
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
        if (ForgeHeat.end(player.level())) add(known, found, "flag:end"); // reaching the End opens its metals' chapter
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.isEmpty()) continue;
            if (stack.is(Items.NETHERITE_SCRAP)) add(known, found, "flag:netherite_scrap"); // opens the Netherite Forge
            Metal metal = materialOf(stack);
            if (metal != null) {
                add(known, found, metal.id());
                if (metal.isGem()) add(known, found, "flag:gem");
                if (metal.isLegendary()) add(known, found, "flag:legendary");
                if (metal.isNether()) add(known, found, "flag:nether");
                if (metal.isEnd()) add(known, found, "flag:end");
            }
            // A piece out of a mold: its shape's recipes, in its metal.
            var shape = stack.get(ModDataComponents.MOLD_SHAPE.get());
            Metal cast = stack.get(ModDataComponents.CAST_METAL.get());
            if (shape != null && (stack.is(ModItems.CAST_PIECE.get()) || stack.is(ModItems.HOT_PIECE.get()))) {
                add(known, found, "flag:cast");
                if (cast != null) add(known, found, GuideRecipes.cast(shape.identifier().getPath(), cast));
            }
            // A forged item: its family's recipes, in its metal.
            if (stack.getItem() instanceof ForgedItem forged && cast != null) {
                add(known, found, GuideRecipes.made(forged.kind(), cast));
                add(known, found, GuideRecipes.family(GuideRecipes.family(forged.kind()), cast));
            }
            // Molten metal: in a crucible, or in one held by tongs.
            ItemStack crucible = TongsItem.isTongs(stack) ? TongsItem.heldCrucible(stack) : stack;
            if (Crucibles.isCrucible(crucible) && Crucibles.contents(crucible).liquidAmount() > 0) add(known, found, "flag:melted");
        }
        if (found.isEmpty()) return;
        Set<String> recipesBefore = GuideRecipes.known(player.level().registryAccess(), known);
        List<String> all = new ArrayList<>(known);
        all.addAll(found);
        player.setAttached(DISCOVERED, List.copyOf(all));
        boolean canSend = ServerPlayNetworking.canSend(player, ToastPayload.TYPE);
        Map<String, String> foundAt = new HashMap<>(player.getAttachedOrElse(FOUND_AT, Map.of()));
        for (String id : found) {
            if (id.contains(":")) {
                for (String chapter : CHAPTERS_OF_FLAG.getOrDefault(id, List.of())) {
                    if (canSend) ServerPlayNetworking.send(player, new ToastPayload("chapter", chapter));
                }
                continue;
            }
            foundAt.putIfAbsent(id, place(player));
            if (canSend) ServerPlayNetworking.send(player, new ToastPayload("material", id));
        }
        player.setAttached(FOUND_AT, Map.copyOf(foundAt));
        // New recipes: one toast for a single one ("KATANA:iron"), one per metal for several ("7:iron").
        Map<String, List<String>> newByMetal = new LinkedHashMap<>();
        for (String recipe : GuideRecipes.known(player.level().registryAccess(), all)) {
            if (!recipesBefore.contains(recipe)) newByMetal.computeIfAbsent(recipe.contains(":") ? recipe.substring(recipe.indexOf(':') + 1) : "", k -> new ArrayList<>()).add(recipe);
        }
        if (canSend) {
            newByMetal.forEach((metalId, recipes) -> ServerPlayNetworking.send(player, recipes.size() == 1
                    ? new ToastPayload("recipe", recipes.get(0)) : new ToastPayload("recipes", recipes.size() + ":" + metalId)));
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    /** Where the player is now: "dimension|biome|y". */
    private static String place(ServerPlayer player) {
        String dimension = player.level().dimension().identifier().toString();
        String biome = player.level().getBiome(player.blockPosition()).unwrapKey().map(k -> k.identifier().toString()).orElse("");
        return dimension + "|" + biome + "|" + player.blockPosition().getY();
    }

    private static void add(List<String> known, List<String> found, String id) {
        if (!known.contains(id) && !found.contains(id)) found.add(id);
    }

    /** The material an item is (raw ore, ore block, ingot, nugget, gem, cast piece, forged item), or null. */
    public static @Nullable Metal materialOf(ItemStack stack) {
        Metal cast = stack.get(ModDataComponents.CAST_METAL.get());
        if (cast != null && cast.hasFluid() || cast != null && cast.isGem()) return cast;
        return Materials.BY_ITEM.get(stack.getItem());
    }

    /** The metal of every raw ore, ore block, ingot, nugget and gem (the mod's and the vanilla ones), built once. */
    private static final class Materials {
        static final Map<Item, Metal> BY_ITEM = build();

        private static Map<Item, Metal> build() {
            Map<Item, Metal> map = new HashMap<>();
            for (Metal metal : Metal.values()) {
                for (var holder : List.of(ModItems.RAW, ModItems.INGOTS, ModItems.NUGGETS, ModItems.GEMS)) {
                    var item = holder.get(metal);
                    if (item != null) map.putIfAbsent(item.get(), metal);
                }
                var ores = ModBlocks.ORES.get(metal);
                if (ores != null) for (var ore : ores.values()) map.putIfAbsent(ore.get().asItem(), metal);
            }
            vanilla(map, Metal.IRON, Items.RAW_IRON, Items.IRON_INGOT, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE);
            vanilla(map, Metal.GOLD, Items.RAW_GOLD, Items.GOLD_INGOT, Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE, Items.NETHER_GOLD_ORE);
            vanilla(map, Metal.COPPER, Items.RAW_COPPER, Items.COPPER_INGOT, Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE);
            vanilla(map, Metal.EMERALD, Items.EMERALD, Items.EMERALD_ORE, Items.DEEPSLATE_EMERALD_ORE);
            vanilla(map, Metal.AMETHYST, Items.AMETHYST_SHARD);
            vanilla(map, Metal.QUARTZ, Items.QUARTZ, Items.NETHER_QUARTZ_ORE);
            return map;
        }

        private static void vanilla(Map<Item, Metal> map, Metal metal, Item... items) {
            for (Item item : items) map.putIfAbsent(item, metal);
        }
    }
}
