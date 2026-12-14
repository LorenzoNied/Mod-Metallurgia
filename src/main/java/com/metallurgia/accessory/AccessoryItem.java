package com.metallurgia.accessory;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.TooltipDisplay;

/** A look (hair, cape or wings): goes in its own inventory slot and always shows. */
public class AccessoryItem extends Item {
    private final AccessoryEffect effect;

    public AccessoryItem(Properties properties, AccessoryEffect effect) {
        super(effect.isDyeableCosmetic()?properties.stacksTo(1).component(DataComponents.DYED_COLOR,new DyedItemColor(effect.defaultDyeColor())):properties.stacksTo(1));
        this.effect = effect;
    }

    public AccessoryEffect effect() {
        return effect;
    }

    @Override
    @SuppressWarnings("deprecation") // still the hook the game calls for item tooltips
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("accessory.metallurgia." + effect.id + ".desc").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("accessory.metallurgia.slot." + switch (effect.cosmeticSlotIndex()) {
            case Accessories.HAIR_SLOT -> "hair";
            case Accessories.CAPE_SLOT -> "cape";
            default -> "wings";
        }).withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("accessory.metallurgia.cosmetic").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
