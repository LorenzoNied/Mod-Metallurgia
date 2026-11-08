package com.metallurgia.forging;

import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;

/**
 * No two great pieces come out alike. When an item is finished at a bench, Excellent and Masterwork ones get their
 * strength and durability moved by up to {@link #SPREAD} either way, and a Masterwork is also born with one {@link ForgeTrait}.
 * Done once, on the finished item: the stats are written on it, so they never change afterwards.
 */
public final class ForgeVariation {
    /** How far (up or down) strength and durability can move. */
    public static final double SPREAD = 0.08;

    /** An item just finished at a bench (stacking items stay alike, or they would not stack). */
    public static void apply(ItemStack stack, RandomSource random) {
        if (!(stack.getItem() instanceof ForgedItem forged) || stack.getMaxStackSize() > 1) return;
        Quality quality = Quality.of(stack.getOrDefault(ModDataComponents.PURITY.get(), 0));
        if (quality != Quality.EXCELLENT && quality != Quality.MASTERWORK) return;
        double strength = 1 + (random.nextDouble() * 2 - 1) * SPREAD, durability = 1 + (random.nextDouble() * 2 - 1) * SPREAD;
        scaleAttribute(stack, Attributes.ATTACK_DAMAGE, strength);
        scaleAttribute(stack, Attributes.ARMOR, strength);
        scaleMining(stack, strength);
        scaleDurability(stack, durability);
        if (quality != Quality.MASTERWORK) return;
        List<ForgeTrait> traits = ForgeTrait.possible(forged.kind(), stack);
        if (!traits.isEmpty()) give(stack, forged.kind(), traits.get(random.nextInt(traits.size())));
    }

    /** Gives an item its trait and what the trait does. */
    public static void give(ItemStack stack, ForgedKind kind, ForgeTrait trait) {
        stack.set(ModDataComponents.FORGE_TRAIT.get(), trait);
        EquipmentSlotGroup worn = armorSlot(stack);
        switch (trait) {
            case SHARP -> scaleAttribute(stack, Attributes.ATTACK_DAMAGE, 1.12);
            case NIMBLE -> add(stack, Attributes.ATTACK_SPEED, kind, trait, 0.2, AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
            case BALANCED -> add(stack, Attributes.ENTITY_INTERACTION_RANGE, kind, trait, 0.5, AttributeModifier.Operation.ADD_VALUE, EquipmentSlotGroup.MAINHAND);
            case TOUGH -> scaleDurability(stack, 1.25);
            case REINFORCED -> add(stack, Attributes.ARMOR, kind, trait, 1, AttributeModifier.Operation.ADD_VALUE, worn);
            case LIGHT -> add(stack, Attributes.MOVEMENT_SPEED, kind, trait, 0.03, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, worn);
            case ROBUST -> add(stack, Attributes.ARMOR_TOUGHNESS, kind, trait, 1, AttributeModifier.Operation.ADD_VALUE, worn);
            case FIRM -> add(stack, Attributes.KNOCKBACK_RESISTANCE, kind, trait, 0.1, AttributeModifier.Operation.ADD_VALUE, worn);
            case SWIFT -> scaleMining(stack, 1.25);
            case DURABLE -> scaleDurability(stack, 1.4);
        }
    }

    /** Where an armor piece is worn (a trait applies there). */
    private static EquipmentSlotGroup armorSlot(ItemStack stack) {
        ItemAttributeModifiers current = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (current != null) {
            for (var entry : current.modifiers()) {
                if (entry.attribute().equals(Attributes.ARMOR)) return entry.slot();
            }
        }
        return EquipmentSlotGroup.ARMOR;
    }

    private static void scaleAttribute(ItemStack stack, Holder<Attribute> attribute, double factor) {
        ItemAttributeModifiers current = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (current == null) return;
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (var entry : current.modifiers()) {
            AttributeModifier modifier = entry.modifier();
            builder.add(entry.attribute(), entry.attribute().equals(attribute) ? new AttributeModifier(modifier.id(), modifier.amount() * factor, modifier.operation()) : modifier,
                    entry.slot(), entry.display());
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
    }

    private static void add(ItemStack stack, Holder<Attribute> attribute, ForgedKind kind, ForgeTrait trait, double amount, AttributeModifier.Operation operation, EquipmentSlotGroup slot) {
        ItemAttributeModifiers current = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (var entry : current.modifiers()) builder.add(entry.attribute(), entry.modifier(), entry.slot(), entry.display());
        // One id per kind of piece: two pieces of a set must both count.
        Identifier id = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "trait." + trait.getSerializedName() + "." + kind.id);
        builder.add(attribute, new AttributeModifier(id, amount, operation), slot);
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
    }

    private static void scaleMining(ItemStack stack, double factor) {
        Tool tool = stack.get(DataComponents.TOOL);
        if (tool == null) return;
        List<Tool.Rule> rules = tool.rules().stream()
                .map(rule -> new Tool.Rule(rule.blocks(), rule.speed().map(speed -> (float) (speed * factor)), rule.correctForDrops())).toList();
        stack.set(DataComponents.TOOL, new Tool(rules, tool.defaultMiningSpeed(), tool.damagePerBlock(), tool.canDestroyBlocksInCreative()));
    }

    private static void scaleDurability(ItemStack stack, double factor) {
        if (stack.has(DataComponents.MAX_DAMAGE)) stack.set(DataComponents.MAX_DAMAGE, (int) Math.max(1, Math.round(stack.getMaxDamage() * factor)));
    }

    private ForgeVariation() {}
}
