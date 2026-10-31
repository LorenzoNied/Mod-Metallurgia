package com.metallurgia.forging;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

/**
 * Every kind of forged item and its numbers.
 *
 * Tools copy the vanilla tool formulas (attack damage = base + metal bonus).
 * Weapons are relative to a vanilla sword of the same metal (damage 3 + bonus, speed 1.6):
 * damage x {@link #damageMultiplier}, speed x (1 + {@link #speedChange}), the table in CLAUDE.md.
 * Armor uses the metal's protection for its slot.
 */
public enum ForgedKind {
    // ---- tools (phase 10) ----
    PICKAXE(Category.TOOL, "pickaxe", 1.0F, -2.8F, 1.0F, BlockTags.MINEABLE_WITH_PICKAXE),
    AXE(Category.TOOL, "axe", 6.0F, -3.1F, 1.0F, BlockTags.MINEABLE_WITH_AXE),
    SHOVEL(Category.TOOL, "shovel", 1.5F, -3.0F, 1.0F, BlockTags.MINEABLE_WITH_SHOVEL),
    HOE(Category.TOOL, "hoe", 0.0F, -1.0F, 1.0F, BlockTags.MINEABLE_WITH_HOE),
    HAMMER(Category.TOOL, "smith_hammer", 3.0F, -3.0F, 1.2F, BlockTags.MINEABLE_WITH_PICKAXE),
    TONGS(Category.TOOL, "tongs", 0.0F, -3.0F, 1.0F, null),

    // ---- weapons (phase 11): damage multiplier, speed change, reach bonus, two-handed ----
    LONGSWORD("longsword", 1.15F, -0.10F, 0.5F, false, Special.NONE),
    KATANA("katana", 1.00F, 0.20F, 0F, false, Special.CRITICAL),
    RAPIER("rapier", 0.85F, 0.35F, 0F, false, Special.ARMOR_PIERCING),
    GREATSWORD("greatsword", 1.40F, -0.35F, 0F, true, Special.WIDE_SWEEP),
    DAGGER("dagger", 0.65F, 0.60F, 0F, false, Special.BACKSTAB),
    STILETTO("stiletto", 0.75F, 0.45F, 0F, false, Special.OFFHAND),
    PIKE("pike", 1.10F, -0.15F, 1.5F, true, Special.NONE),
    HALBERD("halberd", 1.30F, -0.30F, 1.5F, true, Special.DISMOUNT),
    GLAIVE("glaive", 1.20F, -0.20F, 1.5F, true, Special.WIDE_SWEEP),
    FLANGED_MACE("flanged_mace", 1.20F, -0.25F, 0F, false, Special.ARMOR_PIERCING),
    WARHAMMER("warhammer", 1.50F, -0.40F, 0F, true, Special.STUN),
    WAR_AXE("war_axe", 1.35F, -0.30F, 0F, true, Special.SHIELD_BREAKER),
    CLEAVER("cleaver", 1.25F, -0.20F, 0F, false, Special.CLEAVE),     // bites through some armor; the cut bleeds
    // ---- fantasy weapons ----
    SCYTHE("scythe", 1.30F, -0.30F, 1.0F, true, Special.REAP),           // wide sweep, steals a little life
    FORGED_TRIDENT("trident", 1.20F, -0.15F, 0.5F, false, Special.NONE), // thrown and comes back (ForgedTridentItem)
    CHAKRAM("chakram", 0.70F, 0.20F, 0F, false, Special.THROWABLE),      // thrown disc that comes back (ChakramItem)
    CLAWS("claws", 0.60F, 0.70F, 0F, false, Special.DUAL),               // very fast; one in each hand hits harder
    LANCE("lance", 1.20F, -0.35F, 2.0F, true, Special.CHARGE),           // much stronger on horseback
    DOUBLE_BLADE("double_blade", 1.10F, 0.10F, 0.5F, true, Special.DOUBLE), // two blades: sometimes hits twice
    // ---- heavy throwing weapons (any metal; you are a little slower holding them, see HeavyThrowItem) ----
    ANCHOR("anchor", 1.45F, -0.45F, 0F, true, Special.HEAVY),                 // thrown: shockwave; sneak pulls it back by the chain

    // ---- armor (phase 12) ----
    HELMET(EquipmentSlot.HEAD, "helmet", 0, 11),
    // Three separately craftable head-slot appearances; each uses the existing helmet stats.
    SAMURAI_HELMET(EquipmentSlot.HEAD, "samurai_helmet", 0, 11),
    SAMURAI_MASK(EquipmentSlot.HEAD, "samurai_mask", 0, 11),
    SAMURAI_HELMET_MASK(EquipmentSlot.HEAD, "samurai_helmet_mask", 0, 11),
    CHESTPLATE(EquipmentSlot.CHEST, "chestplate", 1, 16),
    LEGGINGS(EquipmentSlot.LEGS, "leggings", 2, 15),
    BOOTS(EquipmentSlot.FEET, "boots", 3, 13),

    // ---- gear: shield (blocks like the vanilla one), horse armor, horseshoes (used on a horse) ----
    SHIELD(Category.GEAR, "shield"),
    HORSE_ARMOR(Category.GEAR, "horse_armor"),
    HORSESHOES(Category.GEAR, "horseshoes"),

    // ---- chainmail: rings from the drawplate; lighter armor (65% protection) that makes you faster ----
    MAIL_COIF(EquipmentSlot.HEAD, "mail_coif", 0, 11),
    MAIL_SHIRT(EquipmentSlot.CHEST, "mail_shirt", 1, 16),
    MAIL_LEGGINGS(EquipmentSlot.LEGS, "mail_leggings", 2, 15),
        MAIL_BOOTS(EquipmentSlot.FEET, "mail_boots", 3, 13),

    // ---- fantasy pieces (legendary metals only) ----
    WINGS(EquipmentSlot.CHEST, "wings", 1, 16),       // chestplate with wings: glides like an elytra
    CROWN(EquipmentSlot.HEAD, "crown", 0, 11),        // +2 hearts
    HALO(EquipmentSlot.HEAD, "halo", 0, 11),          // regeneration
    HORNS(EquipmentSlot.HEAD, "horns", 0, 11),        // strength
    SCEPTER(Category.GEAR, "scepter");                // casts a beam of its element

    /** Fantasy pieces can only be made of legendary metals. */
    public boolean isSamurai() {
        return this == SAMURAI_HELMET || this == SAMURAI_MASK || this == SAMURAI_HELMET_MASK;
    }

    public boolean isFantasy() {
        return this == WINGS || this == CROWN || this == HALO || this == HORNS || this == SCEPTER;
    }

    /** Chainmail pieces: less armor, more speed, their own look. */
    public boolean isMail() {
        return this == MAIL_COIF || this == MAIL_SHIRT || this == MAIL_LEGGINGS || this == MAIL_BOOTS;
    }

    public enum Category { TOOL, WEAPON, ARMOR, GEAR }

        public enum Special { NONE, CRITICAL, ARMOR_PIERCING, WIDE_SWEEP, BACKSTAB, OFFHAND, THROWABLE, DISMOUNT, STUN, SHIELD_BREAKER,
        REAP, CLEAVE, DUAL, CHARGE, DOUBLE, HEAVY }

    /** Fantasy weapons have flat pictures (no 3D model yet). */
    public boolean flatModel() {
        return category == Category.ARMOR || category == Category.GEAR
                || this == SCYTHE || this == FORGED_TRIDENT || this == CHAKRAM || this == CLAWS || this == LANCE || this == DOUBLE_BLADE
                || this == ANCHOR || this == CLEAVER;
    }

    public final Category category;
    public final String id;
    // tools
    public final float attackBase;
    public final float attackSpeed;
    public final float durabilityFactor;
    public final @Nullable TagKey<Block> mineable;
    // weapons
    public final float damageMultiplier;
    public final float speedChange;
    public final float reach;
    public final boolean twoHanded;
    public final Special special;
    // armor
    public final @Nullable EquipmentSlot slot;
    public final int armorIndex;
    public final int baseDurability;

    ForgedKind(Category category, String id, float attackBase, float attackSpeed, float durabilityFactor, @Nullable TagKey<Block> mineable) {
        this(category, id, attackBase, attackSpeed, durabilityFactor, mineable, 1F, 0F, 0F, false, Special.NONE, null, 0, 0);
    }

    ForgedKind(String id, float damageMultiplier, float speedChange, float reach, boolean twoHanded, Special special) {
        this(Category.WEAPON, id, 0F, 0F, 1F, null, damageMultiplier, speedChange, reach, twoHanded, special, null, 0, 0);
    }

    ForgedKind(Category category, String id) {
        this(category, id, 0F, 0F, 1F, null, 1F, 0F, 0F, false, Special.NONE, null, 0, 0);
    }

    ForgedKind(EquipmentSlot slot, String id, int armorIndex, int baseDurability) {
        this(Category.ARMOR, id, 0F, 0F, 1F, null, 1F, 0F, 0F, false, Special.NONE, slot, armorIndex, baseDurability);
    }

    ForgedKind(Category category, String id, float attackBase, float attackSpeed, float durabilityFactor, @Nullable TagKey<Block> mineable,
               float damageMultiplier, float speedChange, float reach, boolean twoHanded, Special special,
               @Nullable EquipmentSlot slot, int armorIndex, int baseDurability) {
        this.category = category;
        this.id = id;
        this.attackBase = attackBase;
        this.attackSpeed = attackSpeed;
        this.durabilityFactor = durabilityFactor;
        this.mineable = mineable;
        this.damageMultiplier = damageMultiplier;
        this.speedChange = speedChange;
        this.reach = reach;
        this.twoHanded = twoHanded;
        this.special = special;
        this.slot = slot;
        this.armorIndex = armorIndex;
        this.baseDurability = baseDurability;
    }

    /** Registry name of the item: "forged_pickaxe", "forged_katana", "forged_helmet"... */
    public String itemId() {
        return "forged_" + id;
    }
}
