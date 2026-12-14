package com.metallurgia.furnace;

import java.util.List;
import java.util.Map;

import com.metallurgia.metal.Metal;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * An alloy recipe, loaded from data/&lt;namespace&gt;/metallurgia/alloy/&lt;alloy&gt;.json.
 * When all ingredients are molten together in a furnace and each one's share (in mB,
 * counting only these ingredients) is inside its range, they all turn into the result.
 * Example: bronze = copper 85-92% + tin 8-15%.
 *
 * @param result      the alloy metal produced
 * @param ingredients each metal with its allowed percentage range
 */
public record Alloy(Metal result, List<Ingredient> ingredients) {
    public record Ingredient(Metal metal, int min, int max) {
        public static final Codec<Ingredient> CODEC = RecordCodecBuilder.create(i -> i.group(
                Metal.CODEC.fieldOf("metal").forGetter(Ingredient::metal),
                Codec.intRange(0, 100).fieldOf("min_percent").forGetter(Ingredient::min),
                Codec.intRange(0, 100).fieldOf("max_percent").forGetter(Ingredient::max)
        ).apply(i, Ingredient::new));
    }

    /**
     * Total mB of this alloy's ingredients in the tank, or 0 if any ingredient is missing.
     */
    public int ingredientTotal(Map<Metal, Integer> tank) {
        int total = 0;
        for (Ingredient ingredient : ingredients) {
            int amount = tank.getOrDefault(ingredient.metal(), 0);
            if (amount <= 0) return 0;
            total += amount;
        }
        return total;
    }

    /** True when every ingredient is present and its share (among these ingredients) is in range. */
    public boolean inProportion(Map<Metal, Integer> tank) {
        int total = ingredientTotal(tank);
        if (total <= 0) return false;
        for (Ingredient ingredient : ingredients) {
            double percent = 100.0 * tank.get(ingredient.metal()) / total;
            if (percent < ingredient.min() || percent > ingredient.max()) return false;
        }
        return true;
    }

    public static final Codec<Alloy> CODEC = RecordCodecBuilder.create(i -> i.group(
            Metal.CODEC.fieldOf("result").forGetter(Alloy::result),
            Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(Alloy::ingredients)
    ).apply(i, Alloy::new));
}
