package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.metallurgia.forging.SmithSkill;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
import org.jspecify.annotations.Nullable;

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
            ServerPlayNetworking.send(serverPlayer, createPayload(serverLevel, serverPlayer));
        }
        return InteractionResult.SUCCESS;
    }

    public static OpenGuidePayload createPayload(ServerLevel level, @Nullable ServerPlayer player) {
        List<OpenGuidePayload.Entry> entries = new ArrayList<>();
        for (Identifier id : GuideBook.recipeIds()) {
            level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, id)).ifPresent(holder -> {
                var displays = holder.value().display();
                if (!displays.isEmpty()) {
                    entries.add(new OpenGuidePayload.Entry(id, displays.getFirst()));
                }
            });
        }
        if (player == null) return new OpenGuidePayload(entries, 99, true, List.of(), List.of(), Map.of(), Map.of());
        return new OpenGuidePayload(entries, SmithSkill.highest(player), player.isCreative(),
                GuideProgress.discovered(player), GuideProgress.seen(player),
                player.getAttachedOrElse(GuideProgress.FOUND_AT, Map.of()), player.getAttachedOrElse(GuideProgress.NOTES, Map.of()));
    }
}
