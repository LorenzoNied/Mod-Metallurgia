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
 * Server -> client message: "open the Smith's Manual, here are the recipes it shows".
 * In Minecraft 26.x clients do not know every recipe, so the server sends the
 * display form (ingredients and result) of the ones the book needs.
 */
public record OpenGuidePayload(List<Entry> recipes) implements CustomPacketPayload {
    public record Entry(Identifier id, RecipeDisplay display) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC, Entry::id,
                RecipeDisplay.STREAM_CODEC, Entry::display,
                Entry::new);
    }

    public static final Type<OpenGuidePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "open_guide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenGuidePayload> STREAM_CODEC =
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()).map(OpenGuidePayload::new, OpenGuidePayload::recipes);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
