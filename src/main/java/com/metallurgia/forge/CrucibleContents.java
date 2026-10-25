package com.metallurgia.forge;

import java.util.List;

import com.metallurgia.metal.Metal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * What is inside a crucible (Data Component "metallurgia:crucible", on the crucible item; a placed
 * crucible or one held by tongs keeps the same item). Changed only through {@link Crucibles}.
 *
 * @param solids      the pieces put in, not melted yet (drawn inside the crucible), in order
 * @param liquid      the molten metal (or solidified again, if it cooled below its melting point)
 * @param temperature temperature at {@code time}, in °C; out of the forge it cools from there
 * @param time        game time of the last update
 * @param cracks      0-3 cracks; one more and it bursts
 * @param progress    ticks spent melting the first meltable solid
 * @param crackTimer  ticks spent above the crucible's limit since the last crack
 * @param slag        slag from raw ore; every 4 makes one Slag that rises out
 */
public record CrucibleContents(List<Solid> solids, List<Liquid> liquid, int temperature, long time, int cracks, int progress, int crackTimer, int slag) {
    /** A piece waiting to melt: the item (for the drawing and to take it back), its metal and how much it gives. */
    public record Solid(ItemStack stack, Metal metal, int amount, boolean raw) {
        static final Codec<Solid> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.CODEC.fieldOf("stack").forGetter(Solid::stack),
                Metal.CODEC.fieldOf("metal").forGetter(Solid::metal),
                Codec.INT.fieldOf("amount").forGetter(Solid::amount),
                Codec.BOOL.optionalFieldOf("raw", false).forGetter(Solid::raw)
        ).apply(i, Solid::new));
    }

    /** Molten metal of one kind, in mB. */
    public record Liquid(Metal metal, int amount) {
        static final Codec<Liquid> CODEC = RecordCodecBuilder.create(i -> i.group(
                Metal.CODEC.fieldOf("metal").forGetter(Liquid::metal),
                Codec.INT.fieldOf("amount").forGetter(Liquid::amount)
        ).apply(i, Liquid::new));
    }

    public static final Codec<CrucibleContents> CODEC = RecordCodecBuilder.create(i -> i.group(
            Solid.CODEC.listOf().optionalFieldOf("solids", List.of()).forGetter(CrucibleContents::solids),
            Liquid.CODEC.listOf().optionalFieldOf("liquid", List.of()).forGetter(CrucibleContents::liquid),
            Codec.INT.optionalFieldOf("temperature", 20).forGetter(CrucibleContents::temperature),
            Codec.LONG.optionalFieldOf("time", 0L).forGetter(CrucibleContents::time),
            Codec.INT.optionalFieldOf("cracks", 0).forGetter(CrucibleContents::cracks),
            Codec.INT.optionalFieldOf("progress", 0).forGetter(CrucibleContents::progress),
            Codec.INT.optionalFieldOf("crack_timer", 0).forGetter(CrucibleContents::crackTimer),
            Codec.INT.optionalFieldOf("slag", 0).forGetter(CrucibleContents::slag)
    ).apply(i, CrucibleContents::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrucibleContents> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static CrucibleContents empty(int ambient) {
        return new CrucibleContents(List.of(), List.of(), ambient, 0L, 0, 0, 0, 0);
    }

    public boolean isEmpty() {
        return solids.isEmpty() && liquid.isEmpty();
    }

    /** mB inside, solid and molten. */
    public int total() {
        return solids.stream().mapToInt(Solid::amount).sum() + liquid.stream().mapToInt(Liquid::amount).sum();
    }

    public int liquidAmount() {
        return liquid.stream().mapToInt(Liquid::amount).sum();
    }
}
