package com.metallurgia.datagen;

import java.util.concurrent.CompletableFuture;

import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.registry.ModFluids;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.Fluid;

/**
 * Every molten metal is in the vanilla "minecraft:lava" fluid tag, so it acts like lava: water turns
 * the source into obsidian and the flowing metal into cobblestone, entities burn, it lights fires.
 */
public class ModFluidTagsProvider extends FabricTagsProvider<Fluid> {
    public ModFluidTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.FLUID, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        var lava = builder(FluidTags.LAVA);
        for (MoltenMetal molten : ModFluids.MOLTEN.values()) {
            lava.add(molten.source.key()).add(molten.flowing.key());
        }
    }
}
