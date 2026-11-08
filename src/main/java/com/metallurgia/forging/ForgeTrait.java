package com.metallurgia.forging;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

/** What a masterwork was born good at: one of these, drawn when it is made ({@link ForgeVariation}). */
public enum ForgeTrait implements StringRepresentable {
    SHARP("sharp"), NIMBLE("nimble"), BALANCED("balanced"), TOUGH("tough"),
    REINFORCED("reinforced"), LIGHT("light"), ROBUST("robust"), FIRM("firm"),
    SWIFT("swift"), DURABLE("durable");

    public static final Codec<ForgeTrait> CODEC = StringRepresentable.fromEnum(ForgeTrait::values);
    public static final StreamCodec<ByteBuf, ForgeTrait> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], ForgeTrait::ordinal);

    private final String id;

    ForgeTrait(String id) {
        this.id = id;
    }

    /** The traits this item can be born with: only the ones that would do something on it. */
    public static List<ForgeTrait> possible(ForgedKind kind, ItemStack stack) {
        boolean wears = stack.has(DataComponents.MAX_DAMAGE);
        List<ForgeTrait> traits = new ArrayList<>();
        switch (kind.category) {
            case WEAPON -> {
                traits.addAll(List.of(SHARP, NIMBLE, BALANCED));
                if (wears) traits.add(TOUGH);
            }
            case ARMOR -> traits.addAll(List.of(REINFORCED, LIGHT, ROBUST, FIRM));
            case TOOL -> {
                if (kind.mineable != null) traits.add(SWIFT);
                if (wears) traits.add(DURABLE);
            }
            case GEAR -> {
                if (kind == ForgedKind.HORSE_ARMOR) traits.add(REINFORCED);
                else if (wears) traits.add(DURABLE);
            }
        }
        return traits;
    }

    public Component displayName() {
        return Component.translatable("trait.metallurgia." + id);
    }

    public Component description() {
        return Component.translatable("trait.metallurgia." + id + ".desc");
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
