package com.metallurgia.crafting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

/**
 * "metallurgia:metalworking": a recipe of the Metalworking Table (4x4 grid). The mod's blocks and
 * tools are made only here, never in the vanilla crafting table.
 * Shaped (pattern of up to 4 rows of 4 symbols + key) or shapeless (a list of ingredients):
 * <pre>
 * { "type": "metallurgia:metalworking", "pattern": ["CCCC", " SS ", " SS "],
 *   "key": { "C": "minecraft:copper_ingot", "S": "minecraft:stick" }, "result": { "id": "metallurgia:tongs" } }
 * </pre>
 * The pattern may be placed anywhere in the grid and mirrored left-right.
 */
public record MetalworkingRecipe(List<String> pattern, Map<String, Ingredient> key, List<Ingredient> ingredients,
                                 ItemStackTemplate result) implements Recipe<CraftingInput> {
    public static final int SIZE = 4;

    public MetalworkingRecipe {
        pattern = trim(pattern);
    }

    /** Drops empty rows and columns at the edges: the grid is trimmed to its filled area before matching. */
    private static List<String> trim(List<String> pattern) {
        int top = 0, bottom = pattern.size();
        while (top < bottom && pattern.get(top).isBlank()) top++;
        while (bottom > top && pattern.get(bottom - 1).isBlank()) bottom--;
        List<String> rows = pattern.subList(top, bottom);
        int left = rows.stream().filter(r -> !r.isBlank()).mapToInt(r -> r.length() - r.stripLeading().length()).min().orElse(0);
        int right = rows.stream().mapToInt(r -> r.stripTrailing().length()).max().orElse(0);
        return rows.stream().map(r -> r.length() <= left ? "" : r.substring(left, Math.min(right, r.length()))).toList();
    }

    public static final MapCodec<MetalworkingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.listOf().optionalFieldOf("pattern", List.of()).forGetter(MetalworkingRecipe::pattern),
            Codec.unboundedMap(Codec.STRING, Ingredient.CODEC).optionalFieldOf("key", Map.of()).forGetter(MetalworkingRecipe::key),
            Ingredient.CODEC.listOf().optionalFieldOf("ingredients", List.of()).forGetter(MetalworkingRecipe::ingredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(MetalworkingRecipe::result)
    ).apply(instance, MetalworkingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MetalworkingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), MetalworkingRecipe::pattern,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, Ingredient.CONTENTS_STREAM_CODEC), MetalworkingRecipe::key,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), MetalworkingRecipe::ingredients,
            ItemStackTemplate.STREAM_CODEC, MetalworkingRecipe::result,
            MetalworkingRecipe::new);
    public static final RecipeSerializer<MetalworkingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public boolean shaped() {
        return !pattern.isEmpty();
    }

    private int width() {
        return pattern.stream().mapToInt(String::length).max().orElse(0);
    }

    /** The ingredient at a pattern cell, or null for a space. */
    private Ingredient cell(int x, int y) {
        String row = pattern.get(y);
        if (x >= row.length() || row.charAt(x) == ' ') return null;
        return key.get(String.valueOf(row.charAt(x)));
    }

    /** The input must already be trimmed to its filled area (CraftingInput.ofPositioned). */
    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (!shaped()) return matchesShapeless(input);
        if (input.width() != width() || input.height() != pattern.size()) return false;
        return matchesShaped(input, false) || matchesShaped(input, true);
    }

    private boolean matchesShaped(CraftingInput input, boolean mirror) {
        int w = width();
        for (int y = 0; y < pattern.size(); y++) {
            for (int x = 0; x < w; x++) {
                Ingredient want = cell(mirror ? w - 1 - x : x, y);
                ItemStack have = input.getItem(x, y);
                if (want == null ? !have.isEmpty() : !want.test(have)) return false;
            }
        }
        return true;
    }

    /** Every ingredient used exactly once, in any order (small backtracking: at most 16 items). */
    private boolean matchesShapeless(CraftingInput input) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            if (!input.getItem(i).isEmpty()) items.add(input.getItem(i));
        }
        return items.size() == ingredients.size() && assign(items, new boolean[ingredients.size()], 0);
    }

    private boolean assign(List<ItemStack> items, boolean[] used, int index) {
        if (index == items.size()) return true;
        for (int i = 0; i < ingredients.size(); i++) {
            if (!used[i] && ingredients.get(i).test(items.get(index))) {
                used[i] = true;
                if (assign(items, used, index + 1)) return true;
                used[i] = false;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return result.create();
    }

    /** What the Smith's Manual draws: the grid (up to 4x4) and the result. */
    @Override
    public List<RecipeDisplay> display() {
        SlotDisplay out = new SlotDisplay.ItemStackSlotDisplay(result);
        SlotDisplay station = new SlotDisplay.ItemSlotDisplay(ModItems.METALWORKING_TABLE.get());
        if (!shaped()) {
            return List.of(new ShapelessCraftingRecipeDisplay(ingredients.stream().map(Ingredient::display).toList(), out, station));
        }
        int w = width();
        List<SlotDisplay> slots = new ArrayList<>();
        for (int y = 0; y < pattern.size(); y++) {
            for (int x = 0; x < w; x++) {
                Ingredient ingredient = cell(x, y);
                slots.add(ingredient == null ? SlotDisplay.Empty.INSTANCE : ingredient.display());
            }
        }
        return List.of(new ShapedCraftingRecipeDisplay(w, pattern.size(), slots, out, station));
    }

    @Override
    public boolean isSpecial() {
        return true; // no vanilla recipe book: the manual shows these
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<MetalworkingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<MetalworkingRecipe> getType() {
        return ModRecipes.METALWORKING.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
