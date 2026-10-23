package com.metallurgia.metal;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * How good a metal is for forged tools, weapons and armor, loaded from
 * data/metallurgia/metallurgia/metal_stats/&lt;metal&gt;.json. Iron at Common quality matches vanilla iron.
 *
 * @param durability          tool/weapon durability (vanilla iron = 250)
 * @param miningSpeed         mining speed with the right tool (vanilla iron = 6)
 * @param attackBonus         extra attack damage (vanilla iron = 2)
 * @param enchantability      enchanting quality (vanilla iron = 14)
 * @param incorrectBlocks     block tag this metal's tools cannot harvest (sets the mining tier)
 * @param armor               protection of helmet, chestplate, leggings, boots
 * @param toughness           armor toughness per piece
 * @param knockbackResistance knockback resistance per piece (0.1 = 10%)
 * @param armorDurability     armor durability multiplier (vanilla iron = 15)
 * @param movementSpeed       movement speed change per armor piece (0.02 = +2%)
 * @param undeadProtection    damage reduction against undead per armor piece (0.05 = 5%)
 * @param fireSeconds         weapons set the target on fire for this long
 * @param undeadMultiplier    weapon damage multiplier against undead (1 = normal)
 * @param lifesteal           fraction of weapon damage healed back
 * @param knockbackBonus      extra knockback dealt by weapons
 */
public record MetalStats(int durability, float miningSpeed, float attackBonus, int enchantability, TagKey<Block> incorrectBlocks,
                         List<Integer> armor, float toughness, float knockbackResistance, int armorDurability, float movementSpeed,
                         float undeadProtection, int fireSeconds, float undeadMultiplier, float lifesteal, float knockbackBonus) {

    public static final Codec<MetalStats> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 100000).fieldOf("durability").forGetter(MetalStats::durability),
            Codec.FLOAT.fieldOf("mining_speed").forGetter(MetalStats::miningSpeed),
            Codec.FLOAT.fieldOf("attack_bonus").forGetter(MetalStats::attackBonus),
            Codec.INT.fieldOf("enchantability").forGetter(MetalStats::enchantability),
            TagKey.hashedCodec(Registries.BLOCK).fieldOf("incorrect_blocks").forGetter(MetalStats::incorrectBlocks),
            Codec.INT.listOf(4, 4).fieldOf("armor").forGetter(MetalStats::armor),
            Codec.FLOAT.optionalFieldOf("toughness", 0F).forGetter(MetalStats::toughness),
            Codec.FLOAT.optionalFieldOf("knockback_resistance", 0F).forGetter(MetalStats::knockbackResistance),
            Codec.INT.fieldOf("armor_durability").forGetter(MetalStats::armorDurability),
            Codec.FLOAT.optionalFieldOf("movement_speed", 0F).forGetter(MetalStats::movementSpeed),
            Codec.FLOAT.optionalFieldOf("undead_protection", 0F).forGetter(MetalStats::undeadProtection),
            Codec.INT.optionalFieldOf("fire_seconds", 0).forGetter(MetalStats::fireSeconds),
            Codec.FLOAT.optionalFieldOf("undead_multiplier", 1F).forGetter(MetalStats::undeadMultiplier),
            Codec.FLOAT.optionalFieldOf("lifesteal", 0F).forGetter(MetalStats::lifesteal),
            Codec.FLOAT.optionalFieldOf("knockback_bonus", 0F).forGetter(MetalStats::knockbackBonus)
    ).apply(i, MetalStats::new));
}
