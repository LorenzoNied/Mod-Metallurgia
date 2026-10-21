package com.metallurgia.fluid;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Everything one molten metal needs, registered together:
 * - type:    the FluidType (NeoForge), physical properties shared by source and flowing;
 * - source / flowing: the two Fluid versions (see {@link MoltenMetalFluid});
 * - block:   the LiquidBlock that holds the fluid in the world;
 * - bucket:  the bucket item that picks it up and places it.
 * These five objects point at each other, so they are created in one place.
 */
public final class MoltenMetal {
    public final Metal metal;
    public final DeferredHolder<FluidType, FluidType> type;
    public final DeferredHolder<Fluid, MoltenMetalFluid.Source> source;
    public final DeferredHolder<Fluid, MoltenMetalFluid.Flowing> flowing;
    public final DeferredBlock<LiquidBlock> block;
    public final DeferredItem<BucketItem> bucket;

    public MoltenMetal(Metal metal) {
        this.metal = metal;
        String name = "molten_" + metal.id();

        // Same physical properties as vanilla lava.
        this.type = ModFluids.FLUID_TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                .descriptionId("block.metallurgia." + name)
                .canSwim(false)
                .canDrown(false)
                .pathType(PathType.LAVA)
                .adjacentPathType(null)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .lightLevel(15)
                .density(3000)
                .viscosity(6000)
                .temperature(1300)));

        this.source = ModFluids.FLUIDS.register(name, () -> new MoltenMetalFluid.Source(properties()));
        this.flowing = ModFluids.FLUIDS.register("flowing_" + name, () -> new MoltenMetalFluid.Flowing(properties()));

        // Same block properties as vanilla lava.
        this.block = ModBlocks.BLOCKS.registerBlock(name, p -> new LiquidBlock(source.get(), p), () -> BlockBehaviour.Properties.of()
                .mapColor(MapColor.FIRE)
                .replaceable()
                .noCollision()
                .randomTicks()
                .strength(100.0F)
                .lightLevel(state -> 15)
                .pushReaction(PushReaction.POPPED)
                .noLootTable()
                .liquid()
                .sound(SoundType.EMPTY));

        this.bucket = ModItems.ITEMS.registerItem(name + "_bucket", p -> new BucketItem(source.get(), p),
                p -> p.craftRemainder(Items.BUCKET).stacksTo(1));
    }

    // Called lazily (only when the fluids are created), when all holders above already exist.
    private BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(type, source, flowing)
                .block(block)
                .bucket(bucket)
                .explosionResistance(100.0F);
    }
}
