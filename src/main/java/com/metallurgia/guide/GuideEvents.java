package com.metallurgia.guide;

import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.registry.ModItems;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Networking registration and the "free manual on first join" gift. */
public final class GuideEvents {
    private static final String GIVEN_KEY = "metallurgia_guide_given";

    public static void register(IEventBus modEventBus) {
        // The payload goes server -> client; the client registers what to do with it (MetallurgiaClient).
        modEventBus.addListener((RegisterPayloadHandlersEvent event) ->
                event.registrar("1").playToClient(OpenGuidePayload.TYPE, OpenGuidePayload.STREAM_CODEC));
        NeoForge.EVENT_BUS.addListener(GuideEvents::onLogin);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!FurnaceConfig.GIVE_GUIDE_ON_FIRST_JOIN.get()) {
            return;
        }
        // "PlayerPersisted" survives death, so the book is given only once per player per world.
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        if (!persisted.getBooleanOr(GIVEN_KEY, false)) {
            player.getInventory().placeItemBackInInventory(ModItems.GUIDE_BOOK.toStack(), Prediction.SERVER_ONLY);
            persisted.putBoolean(GIVEN_KEY, true);
            data.put(Player.PERSISTED_NBT_TAG, persisted);
        }
    }

    private GuideEvents() {}
}
