package com.metallurgia.guide;

import com.metallurgia.Metallurgia;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.registry.ModItems;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;

/** Networking registration and the "free manual on first join" gift. */
public final class GuideEvents {
    /** Saved on the player (survives death), so the book is given only once per player per world. */
    private static final AttachmentType<Boolean> GUIDE_GIVEN = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "guide_given"), builder -> builder.persistent(Codec.BOOL).copyOnDeath());

    public static void register() {
        // The payload goes server -> client; the client registers what to do with it (MetallurgiaClient).
        PayloadTypeRegistry.clientboundPlay().register(OpenGuidePayload.TYPE, OpenGuidePayload.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> onJoin(handler.player));
    }

    private static void onJoin(ServerPlayer player) {
        if (!FurnaceConfig.GIVE_GUIDE_ON_FIRST_JOIN.get() || Boolean.TRUE.equals(player.getAttached(GUIDE_GIVEN))) {
            return;
        }
        player.getInventory().placeItemBackInInventory(ModItems.GUIDE_BOOK.toStack(), Prediction.SERVER_ONLY);
        player.setAttached(GUIDE_GIVEN, true);
    }

    private GuideEvents() {}
}
