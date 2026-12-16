package com.metallurgia.client.property;

import com.metallurgia.forging.item.ForgedBows;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.UseDuration;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

/** Eight native bow meshes follow the forged bow's real, material-dependent draw speed. */
public record ForgedBowDraw() implements RangeSelectItemModelProperty {
    public static final MapCodec<ForgedBowDraw> CODEC = MapCodec.unit(ForgedBowDraw::new);
    public static void register() {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Identifier.fromNamespaceAndPath("metallurgia", "bow_draw"), CODEC);
    }
    @Override public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        var living = owner == null ? null : owner.asLivingEntity();
        if (level == null || living == null || living.getUseItem() != stack) return 0F;
        return Math.min(1F, UseDuration.useDuration(stack, living) * ForgedBows.drawSpeed(stack, level) / 20F);
    }
    @Override public MapCodec<ForgedBowDraw> type() { return CODEC; }
}
