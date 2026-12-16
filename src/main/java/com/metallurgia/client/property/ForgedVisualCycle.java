package com.metallurgia.client.property;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

/** Client-only visual clock: cycles native geometry without mutating item components or server state. */
public record ForgedVisualCycle() implements RangeSelectItemModelProperty {
    public static final MapCodec<ForgedVisualCycle> CODEC = MapCodec.unit(ForgedVisualCycle::new);
    public static void register() {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Identifier.fromNamespaceAndPath("metallurgia", "visual_cycle"), CODEC);
    }
    @Override public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        return level == null ? 0F : (level.getGameTime() % 32L) / 2F;
    }
    @Override public MapCodec<ForgedVisualCycle> type() { return CODEC; }
}
