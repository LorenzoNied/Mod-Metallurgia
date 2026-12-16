package com.metallurgia.client.property;

import com.metallurgia.forging.item.ArrowAppearance;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

/** The same ammunition selection used by BowItem when releasing the shot. */
public record ForgedBowAmmo() implements RangeSelectItemModelProperty {
    public static final MapCodec<ForgedBowAmmo> CODEC = MapCodec.unit(ForgedBowAmmo::new);
    public static void register() {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, Identifier.fromNamespaceAndPath("metallurgia", "bow_ammunition"), CODEC);
    }
    @Override public float get(ItemStack bow, ClientLevel level, ItemOwner owner, int seed) {
        var living = owner == null ? null : owner.asLivingEntity();
        return living == null ? 0 : ArrowAppearance.code(living.getProjectile(bow));
    }
    @Override public MapCodec<ForgedBowAmmo> type() { return CODEC; }
}
