package com.metallurgia.accessory;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.skill.Element;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The small bonus every power accessory gives, always (no full armor set needed): it comes from the element of the
 * metal its core was cast in. The big effect still needs the full legendary set ({@link Accessories#active}).
 */
public final class AccessoryAttributes {
    /** One element's bonus. */
    public record Bonus(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {}

    private AccessoryAttributes() {}

    public static Bonus of(Element element) {
        return switch (element) {
            case FIRE -> new Bonus(Attributes.BURNING_TIME, -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            case ICE -> new Bonus(Attributes.ARMOR_TOUGHNESS, 1, AttributeModifier.Operation.ADD_VALUE);
            case LIGHTNING -> new Bonus(Attributes.ATTACK_SPEED, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            case LIGHT -> new Bonus(Attributes.LUCK, 1, AttributeModifier.Operation.ADD_VALUE);
            case SHADOW -> new Bonus(Attributes.SNEAKING_SPEED, 0.15, AttributeModifier.Operation.ADD_VALUE);
            case WATER -> new Bonus(Attributes.OXYGEN_BONUS, 1, AttributeModifier.Operation.ADD_VALUE);
            case WIND -> new Bonus(Attributes.MOVEMENT_SPEED, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
            case EARTH -> new Bonus(Attributes.KNOCKBACK_RESISTANCE, 0.1, AttributeModifier.Operation.ADD_VALUE);
            case LIFE -> new Bonus(Attributes.MAX_HEALTH, 2, AttributeModifier.Operation.ADD_VALUE);
            case BLOOD -> new Bonus(Attributes.ATTACK_DAMAGE, 1, AttributeModifier.Operation.ADD_VALUE);
            case ARCANE -> new Bonus(Attributes.ENTITY_INTERACTION_RANGE, 0.5, AttributeModifier.Operation.ADD_VALUE);
            case WILL -> new Bonus(Attributes.ARMOR, 2, AttributeModifier.Operation.ADD_VALUE);
            case NONE -> new Bonus(Attributes.ARMOR, 1, AttributeModifier.Operation.ADD_VALUE);
        };
    }

    /** The metal of an accessory's core (null: an old accessory made before the metal was kept, or a cosmetic). */
    public static @Nullable Metal metal(ItemStack stack) {
        if (!(stack.getItem() instanceof AccessoryItem item) || item.effect().isArmorAdornment()) return null;
        return stack.get(ModDataComponents.CAST_METAL.get());
    }

    /** The tooltip line: "Earth (Adamantite): +10% knockback resistance". */
    public static @Nullable Component describe(ItemStack stack) {
        Metal metal = metal(stack);
        if (metal == null) return null;
        Element element = Element.of(metal);
        return Component.translatable("accessory.metallurgia.attribute", Component.translatable("metal.metallurgia." + metal.id()),
                Component.translatable("accessory.metallurgia.attribute." + element.id));
    }

    private static Identifier id(int slot) {
        return Identifier.fromNamespaceAndPath("metallurgia", "accessory_slot_" + slot);
    }

    /** Puts each power slot's bonus on the player (and takes away the ones of accessories taken off). */
    public static void update(ServerPlayer player) {
        for (int slot = 0; slot < Accessories.SLOTS; slot++) {
            if (!Accessories.isPowerSlot(slot)) continue;
            Identifier id = id(slot);
            Metal metal = player.isSpectator() ? null : metal(Accessories.worn(player, slot));
            Bonus wanted = metal == null ? null : of(Element.of(metal));
            // Only what changed is touched: taking a max health bonus off and on again would cost the health it gave.
            for (Element element : Element.values()) {
                AttributeInstance instance = player.getAttribute(of(element).attribute());
                if (instance == null) continue;
                AttributeModifier current = instance.getModifier(id);
                boolean keep = wanted != null && wanted.attribute().equals(of(element).attribute()) && current != null && current.amount() == wanted.amount();
                if (current != null && !keep) instance.removeModifier(id);
            }
            if (wanted == null) continue;
            AttributeInstance instance = player.getAttribute(wanted.attribute());
            // Permanent: saved with the player, so a bonus heart is still there when the saved health loads on login.
            if (instance != null && instance.getModifier(id) == null) instance.addPermanentModifier(new AttributeModifier(id, wanted.amount(), wanted.operation()));
        }
    }
}
