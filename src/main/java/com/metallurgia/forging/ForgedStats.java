package com.metallurgia.forging;

import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.config.FurnaceConfig;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MetalStats;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

/**
 * Turns a plain forged item into a real tool, weapon or armor piece by setting its Data
 * Components from the metal's stats (metal_stats JSON), the quality (purity) and quenching.
 * Called once, when the item is assembled on the smithing bench.
 */
public final class ForgedStats {
    /** One equipment model for all forged armor; the metal color comes from DYED_COLOR. */
    public static final ResourceKey<EquipmentAsset> FORGED_ARMOR_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged"));

    /** Winged chestplate look: the plate armor plus elytra-like wings in the metal color. */
    public static final ResourceKey<EquipmentAsset> FORGED_WINGS_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_wings"));

    /** Chainmail look (rings), also tinted with the metal color. */
    public static final ResourceKey<EquipmentAsset> FORGED_MAIL_ASSET =
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "forged_mail"));

    public static MetalStats stats(HolderLookup.Provider registries, Metal metal) {
        return registries.lookupOrThrow(ModRegistries.METAL_STATS).get(ModRegistries.statsKey(metal)).map(h -> h.value()).orElse(null);
    }

    public static void apply(ItemStack stack, ForgedKind kind, Metal metal, int purity, boolean quenched, HolderLookup.Provider registries) {
        apply(stack, kind, metal, purity, quenched, 0, registries);
    }

    /**
     * streak = best run of perfect strikes on the anvil: +1% to every stat per strike, up to +15%.
     * Masterwork items also get a flat extra: +1 attack damage, +2 mining speed, +1 armor.
     */
    public static void apply(ItemStack stack, ForgedKind kind, Metal metal, int purity, boolean quenched, int streak,
                             HolderLookup.Provider registries) {
        apply(stack, kind, metal, purity, quenched, streak, null, 1, registries);
    }

    /** temper = the locked temper color of the parts (harder: more damage, less durability), or null. */
    public static void apply(ItemStack stack, ForgedKind kind, Metal metal, int purity, boolean quenched, int streak,
                             @org.jspecify.annotations.Nullable Temper temper, HolderLookup.Provider registries) {
        apply(stack, kind, metal, purity, quenched, streak, temper, 1, registries);
    }

    /** skillLevel = the smith's level (SmithSkill): +0.5% stats per level, +10% durability from level 40. */
    public static void apply(ItemStack stack, ForgedKind kind, Metal metal, int purity, boolean quenched, int streak,
                             @org.jspecify.annotations.Nullable Temper temper, int skillLevel, HolderLookup.Provider registries) {
        MetalStats stats = stats(registries, metal);
        if (stats == null) return;
        Quality quality = Quality.of(purity);
        double bonus = 1 + quality.statBonus() + Math.min(0.15, 0.01 * streak);
        if (temper != null) {
            bonus += temper.statBonus();
            stack.set(ModDataComponents.TEMPER.get(), temper);
        }
        int master = quality == Quality.MASTERWORK ? 1 : 0;
        if (streak > 0) stack.set(ModDataComponents.BEST_STREAK.get(), streak);
        double durability = quality.durability() * (quenched ? 1 + FurnaceConfig.QUENCH_DURABILITY_BONUS.get() : 1);
        if (temper != null) durability *= 1 + temper.durabilityBonus();
        bonus += SmithSkill.statBonus(skillLevel);
        if (skillLevel >= 40) durability *= 1.10;

        stack.set(ModDataComponents.CAST_METAL.get(), metal);
        stack.set(ModDataComponents.PURITY.get(), purity);
        if (quenched) stack.set(ModDataComponents.QUENCHED.get(), true);
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(metal.color())));
        stack.set(DataComponents.ENCHANTABLE, new Enchantable(stats.enchantability() + (quality == Quality.MASTERWORK ? 5 : 0)));

        ItemAttributeModifiers.Builder attributes = ItemAttributeModifiers.builder();
        switch (kind.category) {
            case TOOL -> {
                stack.set(DataComponents.MAX_DAMAGE, (int) Math.max(1, Math.round(stats.durability() * kind.durabilityFactor * durability)));
                if (kind.mineable != null) {
                    float speed = (float) (stats.miningSpeed() * bonus + 2 * master);
                    if (com.metallurgia.skill.Element.of(metal) == com.metallurgia.skill.Element.EARTH) speed *= 1.3F; // earth metals dig faster
                    stack.set(DataComponents.TOOL, new Tool(List.of(
                            Tool.Rule.deniesDrops(BuiltInRegistries.BLOCK.getOrThrow(stats.incorrectBlocks())),
                            Tool.Rule.minesAndDrops(BuiltInRegistries.BLOCK.getOrThrow(kind.mineable), speed)), 1.0F, 1, true));
                }
                double damage = kind == ForgedKind.HOE || kind == ForgedKind.TONGS ? 0 : (kind.attackBase + stats.attackBonus()) * bonus + master;
                attributes.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                attributes.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, kind.attackSpeed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                stack.set(DataComponents.WEAPON, new Weapon(2, kind == ForgedKind.AXE ? 5.0F : 0.0F));
                // Right-click actions (strip logs, till dirt, make paths) are a component in 26.x: copy the vanilla one.
                net.minecraft.world.item.Item vanilla = switch (kind) {
                    case AXE -> net.minecraft.world.item.Items.IRON_AXE;
                    case SHOVEL -> net.minecraft.world.item.Items.IRON_SHOVEL;
                    case HOE -> net.minecraft.world.item.Items.IRON_HOE;
                    default -> null;
                };
                if (vanilla != null) {
                    var transformer = vanilla.getDefaultInstance().get(DataComponents.BLOCK_TRANSFORMER);
                    if (transformer != null) stack.set(DataComponents.BLOCK_TRANSFORMER, transformer);
                }
            }
            case WEAPON -> {
                if (kind.special != ForgedKind.Special.THROWABLE) { // knives stack, so they cannot have durability
                    stack.set(DataComponents.MAX_DAMAGE, (int) Math.max(1, Math.round(stats.durability() * durability)));
                }
                // Relative to a vanilla sword of the same metal: damage 3 + bonus, speed 1.6.
                double damage = (3 + stats.attackBonus()) * kind.damageMultiplier * bonus + master;
                double speed = 1.6 * (1 + kind.speedChange);
                attributes.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                attributes.add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed - 4.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                if (kind.reach > 0) {
                    attributes.add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(id("weapon_reach"), kind.reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                }
                if (kind.special == ForgedKind.Special.WIDE_SWEEP) {
                    attributes.add(Attributes.SWEEPING_DAMAGE_RATIO, new AttributeModifier(id("wide_sweep"), 0.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                }
                if (stats.knockbackBonus() > 0) {
                    attributes.add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(id("weapon_knockback"), stats.knockbackBonus(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
                }
                stack.set(DataComponents.WEAPON, new Weapon(1, kind.special == ForgedKind.Special.SHIELD_BREAKER ? 5.0F : 0.0F));
                if (kind == ForgedKind.FLAIL) stack.set(DataComponents.WEAPON, new Weapon(1, 3.0F)); // knocks the shield away for 3 s
                if (kind == ForgedKind.FORGED_TRIDENT) { // comes back like a trident with Loyalty
                    registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                            .get(net.minecraft.world.item.enchantment.Enchantments.LOYALTY).ifPresent(loyalty -> stack.enchant(loyalty, 1));
                }
            }
            case ARMOR -> {
                stack.set(DataComponents.MAX_DAMAGE, (int) Math.max(1, Math.round(kind.baseDurability * stats.armorDurability() * durability)));
                EquipmentSlotGroup group = EquipmentSlotGroup.bySlot(kind.slot);
                String slot = kind.id;
                double mail = kind.isMail() ? 0.65 : 1.0; // chainmail protects less
                double armor = Math.round(stats.armor().get(kind.armorIndex) * bonus * mail * 2) / 2.0 + master; // keep half points
                attributes.add(Attributes.ARMOR, new AttributeModifier(id("armor." + slot), armor, AttributeModifier.Operation.ADD_VALUE), group);
                if (stats.toughness() > 0) {
                    attributes.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id("toughness." + slot), stats.toughness() * bonus, AttributeModifier.Operation.ADD_VALUE), group);
                }
                if (stats.knockbackResistance() > 0) {
                    attributes.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id("knockback." + slot), stats.knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), group);
                }
                if (kind.isMail()) { // ...but is light: +2% speed per piece
                    attributes.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(id("mail_speed." + slot), 0.02, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), group);
                }
                if (stats.movementSpeed() != 0) {
                    attributes.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(id("speed." + slot), stats.movementSpeed(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), group);
                }
                stack.set(DataComponents.EQUIPPABLE, Equippable.builder(kind.slot).setAsset(kind.isMail() ? FORGED_MAIL_ASSET : FORGED_ARMOR_ASSET)
                        .setEquipSound(kind.isMail() ? SoundEvents.ARMOR_EQUIP_CHAIN : SoundEvents.ARMOR_EQUIP_IRON).build());
                if (kind == ForgedKind.WINGS) { // glides like an elytra, with its own look (plate + wings)
                    stack.set(DataComponents.GLIDER, net.minecraft.util.Unit.INSTANCE);
                    stack.set(DataComponents.EQUIPPABLE, Equippable.builder(kind.slot).setAsset(FORGED_WINGS_ASSET)
                            .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA).build());
                }
                if (kind == ForgedKind.CROWN) { // a crown: +2 hearts
                    attributes.add(Attributes.MAX_HEALTH, new AttributeModifier(id("crown"), 4.0, AttributeModifier.Operation.ADD_VALUE), group);
                }
                stack.set(DataComponents.DYED_COLOR, new DyedItemColor(metal.color()));
            }
            case GEAR -> gear(stack, kind, metal, stats, bonus, master, durability, registries, attributes);
        }
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes.build());
    }

    /**
     * Shield: blocks like the vanilla one; stronger metals are disabled by axes for less time.
     * Horse armor: about a third of the metal's full armor set. Horseshoes: only durability here,
     * the speed goes to the horse when they are put on ({@link HorseGear}).
     */
    private static void gear(ItemStack stack, ForgedKind kind, Metal metal, MetalStats stats, double bonus, int master, double durability,
                             HolderLookup.Provider registries, ItemAttributeModifiers.Builder attributes) {
        int level = metalLevel(registries, metal);
        switch (kind) {
            case SHIELD -> {
                stack.set(DataComponents.MAX_DAMAGE, (int) Math.max(1, Math.round(stats.durability() * 0.75 * durability)));
                ItemStack vanilla = Items.SHIELD.getDefaultInstance();
                BlocksAttacks blocks = vanilla.get(DataComponents.BLOCKS_ATTACKS);
                if (blocks != null) {
                    float scale = (float) Math.max(0.3, 1.0 - 0.12 * level);
                    stack.set(DataComponents.BLOCKS_ATTACKS, new BlocksAttacks(blocks.blockDelaySeconds(), scale, blocks.damageReductions(),
                            blocks.itemDamage(), blocks.bypassedBy(), blocks.blockSound(), blocks.disableSound()));
                }
                stack.set(DataComponents.EQUIPPABLE, vanilla.get(DataComponents.EQUIPPABLE));
                if (stats.knockbackResistance() > 0) {
                    attributes.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id("knockback.shield"), stats.knockbackResistance(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.OFFHAND);
                }
            }
            case HORSE_ARMOR -> {
                double total = stats.armor().stream().mapToDouble(Number::doubleValue).sum();
                double armor = Math.round(total * 0.35 * bonus * 2) / 2.0 + master;
                attributes.add(Attributes.ARMOR, new AttributeModifier(id("armor.horse"), armor, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY);
                if (stats.toughness() > 0) {
                    attributes.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id("toughness.horse"), stats.toughness() * bonus, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.BODY);
                }
                stack.set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.BODY).setEquipSound(SoundEvents.HORSE_ARMOR)
                        .setAsset(FORGED_ARMOR_ASSET).setAllowedEntities(BuiltInRegistries.ENTITY_TYPE.getOrThrow(EntityTypeTags.CAN_WEAR_HORSE_ARMOR))
                        .setDamageOnHurt(false).setCanBeSheared(true).setShearingSound(SoundEvents.HORSE_ARMOR_UNEQUIP).build());
                stack.set(DataComponents.DYED_COLOR, new DyedItemColor(metal.color()));
            }
            default -> { } // horseshoes: nothing to set, HorseGear reads the metal
        }
    }

    /** The furnace level a metal needs (1 to 5): how "strong" it is. */
    public static int metalLevel(HolderLookup.Provider registries, Metal metal) {
        return registries.lookupOrThrow(ModRegistries.METAL).get(ModRegistries.key(metal)).map(h -> h.value().furnaceLevel()).orElse(1);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }

    private ForgedStats() {}
}
