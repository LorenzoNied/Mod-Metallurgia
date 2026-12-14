package com.metallurgia.gametest;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.item.ForgedArrowEntity;
import com.metallurgia.forging.item.ForgedArrowItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.MiningTier;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRecipes;
import com.metallurgia.registry.ModRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;

/** What several game test classes share: building test pieces, reading stats and pickaxes for a mining tier. */
final class GameTestSupport {
    private GameTestSupport() {}

    static void checkMelting(GameTestHelper helper, ServerLevel level, Item item, Metal metal, int amount) {
        var recipe = level.recipeAccess().getRecipeFor(ModRecipes.MELTING.get(), new SingleRecipeInput(new ItemStack(item)), level);
        helper.assertTrue(recipe.isPresent(), "No melting recipe for " + item);
        helper.assertTrue(recipe.get().value().metal() == metal && recipe.get().value().amount() == amount,
                item + " melts into " + recipe.get().value().amount() + " mB of " + recipe.get().value().metal());
    }

    static double armor(ItemStack stack) {
        var modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ARMOR)) return entry.modifier().amount();
        }
        return 0;
    }

    static ForgedArrowEntity arrow(ServerLevel level, Metal metal, BlockPos at) {
        ItemStack item = new ItemStack(ModItems.FORGED_ARROW.get());
        ForgedArrowItem.setMetal(item, metal);
        return new ForgedArrowEntity(level, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, item, null);
    }

    static ItemStack part(Metal metal, String shape, int purity, boolean quenched, int count) {
        ItemStack stack = CastPieces.cold(metal, ModRegistries.shapeKey(shape)).copyWithCount(count);
        stack.set(ModDataComponents.PURITY.get(), purity);
        if (quenched) stack.set(ModDataComponents.QUENCHED.get(), true);
        stack.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.FORGED); // already beaten on the anvil
        return stack;
    }

    static double attack(ItemStack stack) {
        var modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,
                ItemAttributeModifiers.EMPTY);
        for (var entry : modifiers.modifiers()) {
            if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)) return entry.modifier().amount();
        }
        return 0;
    }

    static List<Block> blocksOf(Metal metal) {
        List<Block> blocks = new ArrayList<>();
        ModBlocks.ORES.get(metal).values().forEach(b -> blocks.add(b.get()));
        blocks.add(ModBlocks.RAW_BLOCKS.get(metal).get());
        blocks.add(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        return blocks;
    }

    /** A forged pickaxe of the given level (Common quality). */
    static ItemStack pickaxe(MiningTier tier, HolderLookup.Provider registries) {
        Metal metal = switch (tier) {
            case STONE -> Metal.TIN;
            case IRON -> Metal.SILVER;
            case STEEL -> Metal.STEEL;
            case COBALT -> Metal.COBALT;
            case ADAMANTITE -> Metal.ADAMANTITE;
            case ASTRAL -> Metal.ASTRALIUM;
            case LEGENDARY -> Metal.IGNITE;
        };
        ItemStack stack = ModItems.FORGED.get(ForgedKind.PICKAXE).toStack();
        ForgedStats.apply(stack, ForgedKind.PICKAXE, metal, 30, false, registries);
        return stack;
    }

    /** A pickaxe one level too weak (a wooden pickaxe below level 1). */
    static ItemStack pickaxeBelow(MiningTier tier, HolderLookup.Provider registries) {
        return tier.level() == 1 ? new ItemStack(Items.WOODEN_PICKAXE) : pickaxe(MiningTier.ofLevel(tier.level() - 1), registries);
    }

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path);
    }
}
