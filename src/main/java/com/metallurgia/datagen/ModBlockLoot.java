package com.metallurgia.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.metallurgia.forging.WeaponBenchBlock;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModDisplay;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModSpecimens;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Generates the loot tables (what drops when a block is broken).
 * Ores drop 1 raw ore (level 1 ores 1 to 3, like vanilla copper ore), more with Fortune,
 * and the ore block itself with Silk Touch. Raw and metal blocks drop themselves.
 */
public class ModBlockLoot extends FabricBlockLootSubProvider {
    public ModBlockLoot(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        for (Metal metal : Metal.oreMetals()) {
            ModBlocks.ORES.get(metal).values().forEach(ore ->
                    add(ore.get(), metal.tier().level() == 1 ? oreDrops(ore.get(), ModItems.RAW.get(metal).get(), 3) : createOreDrop(ore.get(), ModItems.RAW.get(metal).get())));
            dropSelf(ModBlocks.RAW_BLOCKS.get(metal).get());
            dropSelf(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        }
        for (Metal metal : Metal.alloys()) {
            dropSelf(ModBlocks.STORAGE_BLOCKS.get(metal).get());
        }
        for (Metal gem : Metal.gemOres()) { // gem ores drop the gem (more with Fortune)
            ModBlocks.ORES.get(gem).values().forEach(ore -> add(ore.get(), createOreDrop(ore.get(), ModItems.GEMS.get(gem).get())));
        }
        dropSelf(ModBlocks.LAPIDARY_TABLE.get());
        dropSelf(ModBlocks.SHAPING_TABLE.get());
        dropSelf(ModBlocks.CRUSHER.get());
        dropSelf(ModBlocks.SLAG_BRICKS.get());
        dropSelf(ModBlocks.DRAWPLATE.get());
        dropSelf(ModBlocks.ARCHERY_BENCH.get());
        ModDecor.TAPESTRIES.values().forEach(block -> dropSelf(block.get()));
        ModDecor.BLOCKS.values().forEach(map -> map.values().forEach(block -> dropSelf(block.get())));
        ModDisplay.BLOCKS.values().forEach(block -> dropSelf(block.get()));
        ModSpecimens.SMALL.values().forEach(block -> dropSelf(block.get()));
        // A showcase: either half broken by the player drops it (the other half just goes).
        ModSpecimens.LARGE.values().forEach(block -> dropSelf(block.get()));
        dropSelf(ModBlocks.FORGING_ANVIL.get());
        add(ModBlocks.SMITHING_BENCH.get(), block -> createSinglePropConditionTable(block, WeaponBenchBlock.PART, BedPart.FOOT)); // two halves, one bench
        add(ModBlocks.ARMOR_BENCH.get(), block -> createSinglePropConditionTable(block, WeaponBenchBlock.PART, BedPart.FOOT));
        dropSelf(ModBlocks.METALWORKING_TABLE.get());
        // The forge (crucibles have no loot table: their block entity drops the crucible with what is inside).
        for (var block : List.of(ModBlocks.BELLOWS, ModBlocks.MECHANICAL_BELLOWS, ModBlocks.FORGE_HEARTH, ModBlocks.NETHERITE_HEARTH, ModBlocks.FORGE_GRILL,
                ModBlocks.FORGE_PULLEY, ModBlocks.FORGE_CRANK, ModBlocks.TUYERE)) {
            dropSelf(block.get());
        }
    }

    /** An ore that drops 1 to max raw pieces (more with Fortune), or itself with Silk Touch: like vanilla copper ore. */
    private LootTable.Builder oreDrops(Block ore, Item raw, int max) {
        return createSilkTouchDispatchTable(ore, applyExplosionDecay(ore, LootItem.lootTableItem(raw)
                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, max)))
                .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }
}
