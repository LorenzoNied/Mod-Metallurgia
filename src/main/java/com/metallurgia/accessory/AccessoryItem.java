package com.metallurgia.accessory;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** An accessory: goes in one of the 2 accessory slots of the inventory and works with a full legendary armor set. */
public class AccessoryItem extends Item {
    private final AccessoryEffect effect;

    public AccessoryItem(Properties properties, AccessoryEffect effect) {
        super(properties.stacksTo(1));
        this.effect = effect;
    }

    public AccessoryEffect effect() {
        return effect;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("accessory.metallurgia." + effect.id + ".desc").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("accessory.metallurgia.needs_set").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
