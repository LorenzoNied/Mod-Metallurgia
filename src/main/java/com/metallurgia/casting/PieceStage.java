package com.metallurgia.casting;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Where a metal piece is on its way from the mold to the bench (Data Component "metallurgia:piece_stage"):
 * - CAST: just out of the mold, still hot. It must cool down (in water, or slowly in the air) first;
 * - ROUGH: cooled, full of impurities. It is reheated until red and beaten on the anvil;
 * - FORGED: the anvil drove the impurities out. Only forged parts can be assembled.
 * A piece without the component (made before this existed) counts as ROUGH.
 */
public enum PieceStage implements StringRepresentable {
    CAST("cast"),
    ROUGH("rough"),
    FORGED("forged");

    public static final Codec<PieceStage> CODEC = StringRepresentable.fromEnum(PieceStage::values);
    public static final StreamCodec<ByteBuf, PieceStage> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], PieceStage::ordinal);

    private final String name;

    PieceStage(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
