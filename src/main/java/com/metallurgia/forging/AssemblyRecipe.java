package com.metallurgia.forging;

import java.util.List;
import java.util.Optional;

import com.metallurgia.accessory.AccessoryItem;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.forging.item.ForgedArrowItem;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedBows;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jspecify.annotations.Nullable;

/**
 * A smithing bench recipe, from data/&lt;namespace&gt;/metallurgia/assembly/&lt;name&gt;.json.
 * The main part (cast pieces of one shape, all the same metal) decides the metal and quality
 * of the result; extras are other cast pieces (any metal) or plain items (sticks, leather...).
 * The bench grid must hold exactly these things.
 *
 * @param mainShape cast shape of the main part (e.g. pickaxe_head)
 * @param mainCount how many main pieces (armor needs several plates)
 * @param extras    the other ingredients
 * @param result    the forged item made
 * @param count     how many (throwing knives: 4)
 * @param metal     when set, the main parts must be this metal (decorative blocks, one per metal)
 */
public record AssemblyRecipe(ResourceKey<MoldShape> mainShape, int mainCount, List<Extra> extras, Item result, int count, Optional<Metal> metal) {
    /** A recipe for any metal. */
    public AssemblyRecipe(ResourceKey<MoldShape> mainShape, int mainCount, List<Extra> extras, Item result, int count) {
        this(mainShape, mainCount, extras, result, count, Optional.empty());
    }

    /** Either a cast piece of a shape (any metal) or an ingredient, with a count. */
    public record Extra(Optional<ResourceKey<MoldShape>> shape, Optional<Ingredient> ingredient, int count) {
        public static final Codec<Extra> CODEC = RecordCodecBuilder.create(i -> i.group(
                ResourceKey.codec(ModRegistries.MOLD_SHAPE).optionalFieldOf("shape").forGetter(Extra::shape),
                Ingredient.CODEC.optionalFieldOf("ingredient").forGetter(Extra::ingredient),
                Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(Extra::count)
        ).apply(i, Extra::new));

        public boolean matches(ItemStack stack) {
            if (shape.isPresent()) {
                return stack.is(ModItems.CAST_PIECE.get()) && shape.get().equals(stack.get(ModDataComponents.MOLD_SHAPE.get()));
            }
            return ingredient.isPresent() && ingredient.get().test(stack);
        }
    }

    public static final Codec<AssemblyRecipe> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceKey.codec(ModRegistries.MOLD_SHAPE).fieldOf("main_shape").forGetter(AssemblyRecipe::mainShape),
            Codec.intRange(1, 64).optionalFieldOf("main_count", 1).forGetter(AssemblyRecipe::mainCount),
            Extra.CODEC.listOf().optionalFieldOf("extras", List.of()).forGetter(AssemblyRecipe::extras),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("result").forGetter(AssemblyRecipe::result),
            Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(AssemblyRecipe::count),
            Metal.CODEC.optionalFieldOf("metal").forGetter(AssemblyRecipe::metal) // only parts of this metal (decorative blocks)
    ).apply(i, AssemblyRecipe::new));

    private boolean isMain(ItemStack stack) {
        return stack.is(ModItems.CAST_PIECE.get()) && mainShape.equals(stack.get(ModDataComponents.MOLD_SHAPE.get())) && forgedEnough(stack);
    }

    /**
     * Metal parts of tools, weapons, armor and accessories must have been beaten on the anvil first.
     * Decorative blocks (recipes for one metal) and arrowheads are cast and used as they are.
     */
    private boolean forgedEnough(ItemStack stack) {
        return metal.isPresent() || result instanceof ForgedArrowItem || !stack.is(ModItems.CAST_PIECE.get()) || CastPieces.isForged(stack);
    }

    /**
     * If the grid holds exactly this recipe's ingredients, returns the finished item
     * (metal from the main parts, purity and best streak = their averages, quenched only if all were). Otherwise null.
     */
    public @Nullable ItemStack assemble(List<ItemStack> grid, HolderLookup.Provider registries) {
        return assemble(grid, registries, 1);
    }

    /** skillLevel: the smith's level, which makes the item a little better (see SmithSkill). */
    public @Nullable ItemStack assemble(List<ItemStack> grid, HolderLookup.Provider registries, int skillLevel) {
        Metal metal = null;
        int mainFound = 0;
        int puritySum = 0;
        int streakSum = 0;
        boolean allQuenched = true;
        Temper temper = null; // the temper of the first main part (unlocked = it went all the way to blue)
        Integer edge = null;  // a loose blade sharpened at the grindstone passes its edge on
        int[] extraFound = new int[extras.size()];
        for (ItemStack stack : grid) {
            if (stack.isEmpty()) continue;
            if (isMain(stack)) {
                Metal pieceMetal = stack.get(ModDataComponents.CAST_METAL.get());
                if (pieceMetal == null || (metal != null && metal != pieceMetal)) return null; // main parts must match
                metal = pieceMetal;
                mainFound += stack.getCount();
                puritySum += stack.getOrDefault(ModDataComponents.PURITY.get(), 0) * stack.getCount();
                streakSum += stack.getOrDefault(ModDataComponents.BEST_STREAK.get(), 0) * stack.getCount();
                allQuenched &= Boolean.TRUE.equals(stack.get(ModDataComponents.QUENCHED.get()));
                if (edge == null) edge = stack.get(ModDataComponents.EDGE.get());
                if (temper == null) {
                    if (stack.has(ModDataComponents.TEMPER.get())) temper = stack.get(ModDataComponents.TEMPER.get());
                    else if (stack.has(ModDataComponents.TEMPER_START.get())) temper = Temper.BLUE;
                }
                continue;
            }
            boolean used = false;
            for (int e = 0; e < extras.size(); e++) {
                if (extras.get(e).matches(stack) && forgedEnough(stack)) {
                    extraFound[e] += stack.getCount();
                    used = true;
                    break;
                }
            }
            if (!used) return null; // something that does not belong here
        }
        if (metal == null || mainFound != mainCount) return null;
        if (this.metal.isPresent() && this.metal.get() != metal) return null;
        if (this.result instanceof ForgedItem forged && forged.kind().isFantasy() && !metal.isLegendary()) return null; // fantasy pieces: legendary metals only
        if (this.result instanceof AccessoryItem && !metal.isLegendary()) return null; // wings too
        if (this.result instanceof ForgedItem forged && !forged.kind().madeOf(metal)) return null; // no Nether / End chainmail, samurai or horse armor
        // Fusions: only their armor, weapons, scepter and shield, and their own wings (looks).
        if (Fusions.isFusion(metal) && !(this.result instanceof AccessoryItem accessory && accessory.effect().armorMetal == metal
                || this.result instanceof ForgedItem forged && Fusions.allows(metal, forged.kind()))) return null;
        for (int e = 0; e < extras.size(); e++) {
            if (extraFound[e] != extras.get(e).count()) return null;
        }
        ItemStack result = new ItemStack(this.result, count);
        if (this.result instanceof ForgedItem forged) {
            ForgedStats.apply(result, forged.kind(), metal, puritySum / mainCount, allQuenched, streakSum / mainCount, temper, skillLevel, registries);
            if (edge != null && Sharpening.sharpenable(result)) {
                result.set(ModDataComponents.EDGE.get(), edge);
                result.set(ModDataComponents.SHARPNESS.get(), Sharpening.hits(result));
            }
                } else if (this.result instanceof ForgedBowItem || this.result instanceof ForgedCrossbowItem) {
            ForgedBows.apply(result, metal, puritySum / mainCount, registries);
        } else if (this.result instanceof ForgedArrowItem) {
            ForgedArrowItem.setMetal(result, metal); // arrows only keep their metal
        }
        return result;
    }

    /** The recipe the grid matches at this bench (null: any bench but the Archery Bench), or null. */
    public static @Nullable AssemblyRecipe findRecipe(List<ItemStack> grid, HolderLookup.Provider registries, @Nullable BenchStation station) {
        for (var holder : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            if (recipe.madeAt(station) && recipe.assemble(grid, registries, 1) != null) return recipe;
        }
        return null;
    }

    /** A main part of this recipe: the blade, the head... */
    public boolean isMainPart(ItemStack stack) {
        return isMain(stack);
    }

    /** Finds the recipe the grid matches, among all assembly recipes. */
    public static @Nullable ItemStack find(List<ItemStack> grid, HolderLookup.Provider registries) {
        return find(grid, registries, 1);
    }

    /** The bench that puts this recipe together. */
    public BenchStation station() {
        return BenchStation.of(result);
    }

    /** Made at this bench (null: any bench but the Archery Bench, for tests and the book). */
    private boolean madeAt(@Nullable BenchStation station) {
        return station == null ? station() != BenchStation.ARCHERY : station() == station;
    }

    public static @Nullable ItemStack find(List<ItemStack> grid, HolderLookup.Provider registries, int skillLevel) {
        return find(grid, registries, skillLevel, null);
    }

    /** The bench, other than this one, whose recipe the grid matches (one pass over the recipes), or null. */
    public static @Nullable BenchStation otherStation(List<ItemStack> grid, HolderLookup.Provider registries, BenchStation except) {
        for (var holder : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            if (recipe.station() != except && recipe.assemble(grid, registries, 1) != null) return recipe.station();
        }
        return null;
    }

    /** Only the recipes of this bench (null: any bench but the Archery Bench). */
    public static @Nullable ItemStack find(List<ItemStack> grid, HolderLookup.Provider registries, int skillLevel, @Nullable BenchStation station) {
        for (AssemblyRecipe recipe : registries.lookupOrThrow(ModRegistries.ASSEMBLY).listElements().map(h -> h.value()).toList()) {
            if (!recipe.madeAt(station)) continue;
            ItemStack result = recipe.assemble(grid, registries, skillLevel);
            if (result != null) return result;
        }
        return null;
    }
}
