package com.metallurgia.accessory;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** An accessory: goes in one of the 4 power slots; its core's metal always gives a small bonus, its effect needs a full legendary armor set. */
public class AccessoryItem extends Item {
    private final AccessoryEffect effect;

    public AccessoryItem(Properties properties, AccessoryEffect effect) {
        super(effect.isDyeableCosmetic()?properties.stacksTo(1).component(net.minecraft.core.component.DataComponents.DYED_COLOR,new net.minecraft.world.item.component.DyedItemColor(effect.defaultDyeColor())):properties.stacksTo(1));
        this.effect = effect;
    }

    public AccessoryEffect effect() {
        return effect;
    }

    @Override
    @SuppressWarnings("deprecation") // still the hook the game calls for item tooltips
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("accessory.metallurgia." + effect.id + ".desc").withStyle(ChatFormatting.GRAY));
        Component bonus = AccessoryAttributes.describe(stack);
        if (bonus != null) builder.accept(bonus.copy().withStyle(ChatFormatting.BLUE));
        if(effect.isArmorAdornment())builder.accept(Component.translatable("accessory.metallurgia.slot."+switch(effect.cosmeticSlotIndex()){case 2->"hair";case 3->"cape";case 4->"wings";default->"ornament";}).withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable(effect.isArmorAdornment() ? "accessory.metallurgia.cosmetic" : "accessory.metallurgia.needs_set").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
