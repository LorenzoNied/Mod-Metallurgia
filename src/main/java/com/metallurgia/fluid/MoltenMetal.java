package com.metallurgia.fluid;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import com.metallurgia.platform.DeferredBlock;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredItem;

/**
 * Everything one molten metal needs, registered together:
 * - source:  the fluid (see {@link MoltenMetalFluid}); since 26.4 one fluid holds both the
 *            full block and the spreading part (FlowingFluid.SOURCE / LEVEL);
 * - block:   the LiquidBlock that holds the fluid in the world;
 * - bucket:  the bucket item that picks it up and places it.
 * These three objects point at each other, so they are created in one place. The fluids must be
 * registered before the blocks (a LiquidBlock needs its fluid when it is created).
 */
public final class MoltenMetal {
    public final Metal metal;
    public final DeferredHolder<Fluid, MoltenMetalFluid> source;
    public final DeferredBlock<LiquidBlock> block;
    public final DeferredItem<BucketItem> bucket;

    public MoltenMetal(Metal metal) {
        this.metal = metal;
        String name = "molten_" + metal.id();

        ResourceKey<Item> bucketKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Metallurgia.MODID, name + "_bucket"));
        // Same fluid properties as vanilla lava (Fluids.LAVA).
        this.source = ModFluids.FLUIDS.register(name, () -> new MoltenMetalFluid(this, Fluid.Properties.of()
                .bucketItem(bucketKey)
                .soundEvent(SoundEvents.BUCKET_FILL_LAVA)
                .dripParticle(ParticleTypes.DRIPPING_LAVA)
                .explosionResistance(100.0F)
                .randomTicking()
                .drag(0.5F)
                .fogType(FogType.LAVA)
                .fallDistanceMultiplier(0.5F)));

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
                .noSound());

        this.bucket = ModItems.ITEMS.registerItem(name + "_bucket", p -> new BucketItem(source.get(), p),
                p -> p.craftRemainder(Items.BUCKET).stacksTo(1));
    }
}
