package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * The Smith's Manual. Right-click: the server gathers the recipes the book shows and
 * sends them to the player, whose client then opens the book screen.
 */
public class GuideBookItem extends Item {
    public GuideBookItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            ServerPlayNetworking.send(serverPlayer, createPayload(serverLevel));
        }
        return InteractionResult.SUCCESS;
    }

    public static OpenGuidePayload createPayload(ServerLevel level) {
        List<OpenGuidePayload.Entry> entries = new ArrayList<>();
        for (Identifier id : GuideBook.recipeIds()) {
            level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, id)).ifPresent(holder -> {
                var displays = holder.value().display();
                if (!displays.isEmpty()) {
                    entries.add(new OpenGuidePayload.Entry(id, displays.getFirst()));
                }
            });
        }
        return new OpenGuidePayload(entries);
    }
}
