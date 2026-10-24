package com.metallurgia.forging;

import java.util.List;

import com.metallurgia.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

/**
 * The smith's mark: every item assembled on the Smithing Bench says who forged it. Masterworks also
 * get a legendary name ("Longsword of the Ancient Winter") and a line of story. The name is picked
 * from the item itself (metal, kind, purity, smith), so it stays the same while the bench recomputes.
 */
public final class MakersMark {
    public static final int EPITHETS = 16, STORIES = 8;

    public static void apply(ItemStack stack, Player smith) {
        if (!(stack.getItem() instanceof ForgedItem forged)) return;
        String name = smith.getName().getString();
        stack.set(ModDataComponents.FORGER.get(), name);
        int purity = stack.getOrDefault(ModDataComponents.PURITY.get(), 0);
        if (Quality.of(purity) != Quality.MASTERWORK) return;
        int seed = (name + forged.kind() + stack.get(ModDataComponents.CAST_METAL.get()) + purity).hashCode() & Integer.MAX_VALUE;
        Component base = Component.translatable("item.metallurgia." + forged.kind().itemId());
        Component epithet = Component.translatable("legend.metallurgia.epithet." + seed % EPITHETS);
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable("legend.metallurgia.name", base, epithet)
                .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false)));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
                Component.translatable("legend.metallurgia.story." + (seed / EPITHETS) % STORIES)
                        .withStyle(style -> style.withColor(ChatFormatting.DARK_PURPLE).withItalic(true)))));
    }

    private MakersMark() {}
}
