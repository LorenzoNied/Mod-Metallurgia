package com.metallurgia.registry;

import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.metallurgia.Metallurgia;
import com.metallurgia.furnace.FurnaceFuel;
import com.metallurgia.furnace.FurnaceWall;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Extra data attached to existing blocks and items through JSON, e.g. "coal burns at 1300 °C":
 * - data/&lt;namespace&gt;/data_maps/block/furnace_wall.json: which blocks are furnace walls (level, limit),
 * - data/&lt;namespace&gt;/data_maps/item/furnace_fuel.json: which items are fuel (temperature, burn time).
 * Format: {"values": {"minecraft:bricks": {...}, "#minecraft:planks": {...}}} (a "#" key is a block/item tag).
 * Changing the JSON (or a datapack) rebalances without recompiling, and /reload applies it.
 * Fuels are also sent to the players, so the furnace screen knows what it accepts.
 */
public final class ModDataMaps {
    private static final String WALL_FILE = "data_maps/block/furnace_wall.json";
    private static final String FUEL_FILE = "data_maps/item/furnace_fuel.json";

    private static Map<String, FurnaceWall> walls = Map.of();
    private static Map<String, FurnaceFuel> fuels = Map.of();

    public static @Nullable FurnaceWall wall(BlockState state) {
        FurnaceWall direct = walls.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        if (direct != null) return direct;
        for (Map.Entry<String, FurnaceWall> e : walls.entrySet()) {
            if (e.getKey().startsWith("#") && state.is(TagKey.create(Registries.BLOCK, Identifier.parse(e.getKey().substring(1))))) {
                return e.getValue();
            }
        }
        return null;
    }

    public static @Nullable FurnaceFuel fuel(ItemStack stack) {
        if (stack.isEmpty()) return null;
        FurnaceFuel direct = fuels.get(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (direct != null) return direct;
        for (Map.Entry<String, FurnaceFuel> e : fuels.entrySet()) {
            if (e.getKey().startsWith("#") && stack.is(TagKey.create(Registries.ITEM, Identifier.parse(e.getKey().substring(1))))) {
                return e.getValue();
            }
        }
        return null;
    }

    // ---- loading ----

    private record Loaded(Map<String, FurnaceWall> walls, Map<String, FurnaceFuel> fuels) {}

    public static void register() {
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "data_maps"),
                new SimplePreparableReloadListener<Loaded>() {
                    @Override
                    protected Loaded prepare(ResourceManager manager, ProfilerFiller profiler) {
                        return new Loaded(read(manager, WALL_FILE, FurnaceWall.CODEC), read(manager, FUEL_FILE, FurnaceFuel.CODEC));
                    }

                    @Override
                    protected void apply(Loaded loaded, ResourceManager manager, ProfilerFiller profiler) {
                        walls = loaded.walls();
                        fuels = loaded.fuels();
                        Metallurgia.LOGGER.info("Loaded {} furnace walls and {} furnace fuels", walls.size(), fuels.size());
                    }
                });

        // Send the fuels to players when they join and after /reload.
        PayloadTypeRegistry.clientboundPlay().register(FuelSync.TYPE, FuelSync.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sync(handler.player));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> server.getPlayerList().getPlayers().forEach(ModDataMaps::sync));
    }

    private static void sync(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, FuelSync.TYPE)) ServerPlayNetworking.send(player, new FuelSync(Map.copyOf(fuels)));
    }

    /** Client side: the fuels received from the server. */
    public static void receiveFuels(Map<String, FurnaceFuel> received) {
        fuels = Map.copyOf(received);
    }

    /** Reads every namespace's file; later packs (datapacks) override earlier ones. */
    private static <T> Map<String, T> read(ResourceManager manager, String file, Codec<T> codec) {
        Map<String, T> values = new HashMap<>();
        for (String namespace : manager.getNamespaces()) {
            List<Resource> stack = manager.getResourceStack(Identifier.fromNamespaceAndPath(namespace, file));
            for (Resource resource : stack) {
                try (Reader reader = resource.openAsReader()) {
                    JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                    if (root.has("replace") && root.get("replace").getAsBoolean()) values.clear();
                    for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("values").entrySet()) {
                        codec.parse(JsonOps.INSTANCE, e.getValue())
                                .resultOrPartial(error -> Metallurgia.LOGGER.warn("Bad entry {} in {}: {}", e.getKey(), file, error))
                                .ifPresent(value -> values.put(e.getKey(), value));
                    }
                } catch (Exception ex) {
                    Metallurgia.LOGGER.warn("Could not read {} from {}", file, resource.sourcePackId(), ex);
                }
            }
        }
        return values;
    }

    /** Server → client: the fuel table. */
    public record FuelSync(Map<String, FurnaceFuel> fuels) implements CustomPacketPayload {
        public static final Type<FuelSync> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "fuel_sync"));
        private static final StreamCodec<RegistryFriendlyByteBuf, FurnaceFuel> FUEL_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, FurnaceFuel::temperature, ByteBufCodecs.VAR_INT, FurnaceFuel::burnTime, FurnaceFuel::new);
        public static final StreamCodec<RegistryFriendlyByteBuf, FuelSync> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, FUEL_CODEC), FuelSync::fuels, FuelSync::new);

        @Override
        public Type<FuelSync> type() {
            return TYPE;
        }
    }

    private ModDataMaps() {}
}
