package com.metallurgia.client;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/** Material-specific native horse textures, including armor assembled before V48. */
public final class HorseArmorVisuals {
    private static final Map<Metal, ResourceKey<EquipmentAsset>> ASSETS = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.values()) {
            if (metal.hasFluid() || metal.isGem()) {
                ASSETS.put(metal, ResourceKey.create(EquipmentAssets.ROOT_ID,
                        Identifier.fromNamespaceAndPath("metallurgia", "horse_v48/" + metal.id())));
            }
        }
    }

    public static ResourceKey<EquipmentAsset> asset(Metal metal) {
        return ASSETS.getOrDefault(metal, ASSETS.get(Metal.IRON));
    }

    /** Change a render copy only. Stats, dyes, equipment rules and the saved stack stay intact. */
    public static ItemStack forRender(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ForgedItem item)
                || item.kind() != ForgedKind.HORSE_ARMOR) return stack;
        Equippable old = stack.get(DataComponents.EQUIPPABLE);
        if (old == null || old.slot() != EquipmentSlot.BODY) return stack;
        ResourceKey<EquipmentAsset> key = asset(stack.get(ModDataComponents.CAST_METAL.get()));
        if (old.assetId().filter(key::equals).isPresent()) return stack;
        ItemStack copy = stack.copy();
        copy.set(DataComponents.EQUIPPABLE, new Equippable(old.slot(), old.equipSound(), Optional.of(key),
                old.cameraOverlay(), old.allowedEntities(), old.dispensable(), old.swappable(),
                old.damageOnHurt(), old.equipOnInteract(), old.canBeSheared(), old.shearingSound()));
        return copy;
    }

    private HorseArmorVisuals() { }
}
