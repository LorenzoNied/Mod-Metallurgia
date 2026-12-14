package com.metallurgia.forging.power;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** What runes do (see {@link Rune}): wind and life are attribute modifiers on the item, fire and frost act on hit. */
public final class Runes {
    private static final Identifier RUNE_MODIFIER = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "rune");

    /** Stores the rune on the item and, for wind and life, adds its modifier in the slot where the item is used. */
    public static void engrave(ItemStack stack, Rune rune) {
        stack.set(ModDataComponents.RUNE.get(), rune);
        if (rune != Rune.WIND && rune != Rune.LIFE) return;
        ItemAttributeModifiers current = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        EquipmentSlotGroup group = slotOf(stack);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, rune == Rune.WIND
                ? current.withModifierAdded(Attributes.MOVEMENT_SPEED, new AttributeModifier(RUNE_MODIFIER, 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), group)
                : current.withModifierAdded(Attributes.MAX_HEALTH, new AttributeModifier(RUNE_MODIFIER, 2.0, AttributeModifier.Operation.ADD_VALUE), group));
    }

    /** Fire and frost runes on the attacker's weapon or tool. */
    public static void onHit(ItemStack weapon, LivingEntity target) {
        Rune rune = weapon.get(ModDataComponents.RUNE.get());
        if (rune == Rune.FIRE) target.igniteForSeconds(4);
        else if (rune == Rune.FROST) target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
    }

    private static EquipmentSlotGroup slotOf(ItemStack stack) {
        if (!(stack.getItem() instanceof ForgedItem forged)) return EquipmentSlotGroup.MAINHAND;
        ForgedKind kind = forged.kind();
        if (kind.slot != null) return EquipmentSlotGroup.bySlot(kind.slot);
        return switch (kind) {
            case SHIELD -> EquipmentSlotGroup.OFFHAND;
            case HORSE_ARMOR -> EquipmentSlotGroup.BODY;
            default -> EquipmentSlotGroup.MAINHAND;
        };
    }

    private Runes() {}
}
