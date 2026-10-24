package com.metallurgia.fluid;

import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import com.metallurgia.platform.DeferredBlock;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredItem;

/**
 * Everything one molten metal needs, registered together:
 * - source / flowing: the two Fluid versions (see {@link MoltenMetalFluid});
 * - block:   the LiquidBlock that holds the fluid in the world;
 * - bucket:  the bucket item that picks it up and places it.
 * These four objects point at each other, so they are created in one place. The fluids must be
 * registered before the blocks (a LiquidBlock needs its fluid when it is created).
 */
public final class MoltenMetal {
    public final Metal metal;
    public final DeferredHolder<Fluid, MoltenMetalFluid.Source> source;
    public final DeferredHolder<Fluid, MoltenMetalFluid.Flowing> flowing;
    public final DeferredBlock<LiquidBlock> block;
    public final DeferredItem<BucketItem> bucket;

    public MoltenMetal(Metal metal) {
        this.metal = metal;
        String name = "molten_" + metal.id();

        this.source = ModFluids.FLUIDS.register(name, () -> new MoltenMetalFluid.Source(this));
        this.flowing = ModFluids.FLUIDS.register("flowing_" + name, () -> new MoltenMetalFluid.Flowing(this));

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
}
