package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.Heat;
import com.metallurgia.forging.Rune;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;

/**
 * Data Components: typed pieces of data stored on an ItemStack (the modern
 * replacement for loose NBT). Each one needs a codec to be saved with the world
 * (persistent) and a stream codec to be sent to clients (networkSynchronized).
 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Metallurgia.MODID);

    /** Which shape a mold has, e.g. "metallurgia:ingot". */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceKey<MoldShape>>> MOLD_SHAPE =
            COMPONENTS.registerComponentType("mold_shape", builder -> builder
                    .persistent(ResourceKey.codec(ModRegistries.MOLD_SHAPE))
                    .networkSynchronized(ResourceKey.streamCodec(ModRegistries.MOLD_SHAPE)));

    /** Which metal a cast piece is made of. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Metal>> CAST_METAL =
            COMPONENTS.registerComponentType("cast_metal", builder -> builder
                    .persistent(Metal.CODEC)
                    .networkSynchronized(Metal.STREAM_CODEC));

    /** When a hot piece solidified and how hot it was (see {@link Heat}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Heat>> HEAT =
            COMPONENTS.registerComponentType("heat", builder -> builder
                    .persistent(Heat.CODEC)
                    .networkSynchronized(Heat.STREAM_CODEC));

    /** Purity 0-100 of a forged piece (raised by hammering on the anvil). Defines the quality. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> PURITY =
            COMPONENTS.registerComponentType("purity", builder -> builder
                    .persistent(Codec.intRange(0, 100))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** How many times a piece went back into the furnace to be reheated. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> REHEATS =
            COMPONENTS.registerComponentType("reheats", builder -> builder
                    .persistent(Codec.intRange(0, 100))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Set when a piece was quenched in water while still hot (durability bonus). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> QUENCHED =
            COMPONENTS.registerComponentType("quenched", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** Consecutive perfect strikes on the anvil right now (resets on a good strike, a miss or a reheat). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STREAK =
            COMPONENTS.registerComponentType("streak", builder -> builder
                    .persistent(Codec.intRange(0, 1000))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Best perfect-strike streak a piece ever had; forged items keep it: +1% stats per strike, up to +15%. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BEST_STREAK =
            COMPONENTS.registerComponentType("best_streak", builder -> builder
                    .persistent(Codec.intRange(0, 1000))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Cast, rough or forged: a piece must cool, be reheated and beaten on the anvil before it can be assembled. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.metallurgia.casting.PieceStage>> PIECE_STAGE =
            COMPONENTS.registerComponentType("piece_stage", builder -> builder
                    .persistent(com.metallurgia.casting.PieceStage.CODEC)
                    .networkSynchronized(com.metallurgia.casting.PieceStage.STREAM_CODEC));

    /** Good anvil strikes a rough piece has taken (a perfect one counts twice); enough of them and it is forged. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> WORK =
            COMPONENTS.registerComponentType("work", builder -> builder
                    .persistent(Codec.intRange(0, 1000))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Cracks from missed anvil strikes; the piece breaks at {@link com.metallurgia.forging.ForgingAnvilBlockEntity#MAX_CRACKS}. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CRACKS =
            COMPONENTS.registerComponentType("cracks", builder -> builder
                    .persistent(Codec.intRange(0, 100))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** How good a sharpened edge is, 0-100 (the grindstone minigame): up to +3 damage. Loose blades keep it for the weapon. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> EDGE =
            COMPONENTS.registerComponentType("edge", builder -> builder
                    .persistent(Codec.intRange(0, 100))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Hits left with a sharpened edge (grindstone): the edge's damage on each hit until it runs out. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SHARPNESS =
            COMPONENTS.registerComponentType("sharpness", builder -> builder
                    .persistent(Codec.intRange(0, 1000))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Times a hot steel piece was folded with nickel on the anvil; at 3 it becomes Damascus steel. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FOLDS =
            COMPONENTS.registerComponentType("folds", builder -> builder
                    .persistent(Codec.intRange(0, 10))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The rune engraved on a forged item (see {@link Rune}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Rune>> RUNE =
            COMPONENTS.registerComponentType("rune", builder -> builder
                    .persistent(Rune.CODEC)
                    .networkSynchronized(Rune.STREAM_CODEC));

    /** Game time a piece was quenched: its temper color changes until it is locked (see {@link Temper}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> TEMPER_START =
            COMPONENTS.registerComponentType("temper_start", builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    /** The locked temper color of a piece or forged item. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.metallurgia.forging.Temper>> TEMPER =
            COMPONENTS.registerComponentType("temper", builder -> builder
                    .persistent(com.metallurgia.forging.Temper.CODEC)
                    .networkSynchronized(com.metallurgia.forging.Temper.STREAM_CODEC));

    /** The one Sun King's Rapier of a world (see LegendNames). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SUN_KING =
            COMPONENTS.registerComponentType("sun_king", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    /** What a masterwork was born good at (see ForgeVariation). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.metallurgia.forging.ForgeTrait>> FORGE_TRAIT =
            COMPONENTS.registerComponentType("forge_trait", builder -> builder
                    .persistent(com.metallurgia.forging.ForgeTrait.CODEC)
                    .networkSynchronized(com.metallurgia.forging.ForgeTrait.STREAM_CODEC));

    /** Name of the smith who assembled a forged item ("Forjada por ..."). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> FORGER =
            COMPONENTS.registerComponentType("forger", builder -> builder
                    .persistent(Codec.string(1, 64))
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    /** What is inside a crucible: pieces, molten metal, temperature, cracks (see {@link com.metallurgia.forge.Crucibles}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<com.metallurgia.forge.CrucibleContents>> CRUCIBLE =
            COMPONENTS.registerComponentType("crucible", builder -> builder
                    .persistent(com.metallurgia.forge.CrucibleContents.CODEC)
                    .networkSynchronized(com.metallurgia.forge.CrucibleContents.STREAM_CODEC));

    /** Fusion catalysts lying in a crucible (item id -> how many): used up when a fusion forms (see forging/Fusions). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.Map<String, Integer>>> CRUCIBLE_CATALYSTS =
            COMPONENTS.registerComponentType("crucible_catalysts", builder -> builder
                    .persistent(Codec.unboundedMap(Codec.STRING, Codec.INT))
                    .networkSynchronized(ByteBufCodecs.map(java.util.HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)));

    /** How sooty a crucible is, 0-100: it darkens a little for every while it spends in the fire (see {@link com.metallurgia.forge.Crucibles#tick}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CRUCIBLE_SOOT =
            COMPONENTS.registerComponentType("crucible_soot", builder -> builder
                    .persistent(Codec.intRange(0, com.metallurgia.forge.Crucibles.MAX_SOOT))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** The crucible a pair of tongs is holding (to pour it into molds). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.world.item.ItemStack>> HELD_CRUCIBLE =
            COMPONENTS.registerComponentType("held_crucible", builder -> builder
                    .persistent(net.minecraft.world.item.ItemStack.CODEC)
                    .networkSynchronized(net.minecraft.world.item.ItemStack.STREAM_CODEC));

    /** Until which game tick a forged tool's active skill (right-click) lasts (see {@link com.metallurgia.skill.ToolSkills#activate}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> TOOL_SKILL_UNTIL =
            COMPONENTS.registerComponentType("tool_skill_until", builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    private ModDataComponents() {}
}
