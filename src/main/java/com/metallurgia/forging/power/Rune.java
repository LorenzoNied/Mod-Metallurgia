package com.metallurgia.forging.power;

import com.mojang.serialization.Codec;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import io.netty.buffer.ByteBuf;

/**
 * Runes engraved on a forged item at the forging anvil, each with its gem:
 * - fire (nether quartz): the target burns for 4 seconds;
 * - frost (prismarine crystals): the target is slowed for 3 seconds;
 * - wind (emerald): +10% speed while held or worn;
 * - life (amethyst shard): +2 max health (one heart) while held or worn.
 * One rune per item; engraving costs the gem and 3 levels of experience.
 */
public enum Rune implements StringRepresentable {
    FIRE("fire", ChatFormatting.RED),
    FROST("frost", ChatFormatting.AQUA),
    WIND("wind", ChatFormatting.GREEN),
    LIFE("life", ChatFormatting.LIGHT_PURPLE);

    public static final Codec<Rune> CODEC = StringRepresentable.fromEnum(Rune::values);
    public static final StreamCodec<ByteBuf, Rune> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], Rune::ordinal);
    /** Experience levels an engraving costs. */
    public static final int XP_COST = 3;

    private final String id;
    private final ChatFormatting color;

    Rune(String id, ChatFormatting color) {
        this.id = id;
        this.color = color;
    }

    /** The gem that engraves this rune. */
    public Item gem() {
        return switch (this) {
            case FIRE -> Items.QUARTZ;
            case FROST -> Items.PRISMARINE_CRYSTALS;
            case WIND -> Items.EMERALD;
            case LIFE -> Items.AMETHYST_SHARD;
        };
    }

    public static Rune byGem(Item item) {
        for (Rune rune : values()) if (rune.gem() == item) return rune;
        return null;
    }

    public Component displayName() {
        return Component.translatable("rune.metallurgia." + id).withStyle(color);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
