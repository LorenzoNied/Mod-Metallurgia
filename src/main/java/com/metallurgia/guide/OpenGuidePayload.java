package com.metallurgia.guide;

import java.util.List;

import com.metallurgia.Metallurgia;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

/**
 * Server -> client message: "open the Smith's Manual, here are the recipes it shows" (in Minecraft
 * 26.x clients do not know every recipe, so the server sends the display form of the ones the book
 * needs), and what this player has unlocked: smith level, found materials (with their melting point
 * and furnace level, which only the server knows), discovery flags and the chapters already read.
 */
public record OpenGuidePayload(List<Entry> recipes, int level, boolean creative, List<String> discovered, List<String> seen,
                               List<Material> materials) implements CustomPacketPayload {
    public record Entry(Identifier id, RecipeDisplay display) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC, Entry::id,
                RecipeDisplay.STREAM_CODEC, Entry::display,
                Entry::new);
    }

    /** What the server knows about a material: melting point (°C) and the furnace level it needs. */
    public record Material(String id, int meltingPoint, int furnaceLevel) {
        static final StreamCodec<RegistryFriendlyByteBuf, Material> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Material::id, ByteBufCodecs.VAR_INT, Material::meltingPoint, ByteBufCodecs.VAR_INT, Material::furnaceLevel,
                Material::new);
    }

    public static final Type<OpenGuidePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "open_guide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenGuidePayload> STREAM_CODEC = StreamCodec.composite(
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenGuidePayload::recipes,
            ByteBufCodecs.VAR_INT, OpenGuidePayload::level,
            ByteBufCodecs.BOOL, OpenGuidePayload::creative,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenGuidePayload::discovered,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenGuidePayload::seen,
            Material.STREAM_CODEC.apply(ByteBufCodecs.list()), OpenGuidePayload::materials,
            OpenGuidePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
