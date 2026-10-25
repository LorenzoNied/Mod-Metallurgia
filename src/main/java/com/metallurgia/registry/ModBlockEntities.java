package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.forging.ForgingAnvilBlockEntity;
import com.metallurgia.furnace.FireboxBlockEntity;
import com.metallurgia.furnace.BellowsBlock;
import com.metallurgia.furnace.FurnaceControllerBlockEntity;
import com.metallurgia.furnace.HeatingSlabBlockEntity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.metallurgia.platform.DeferredHolder;
import com.metallurgia.platform.DeferredRegister;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

/**
 * Block entity types: a block entity is extra data + logic attached to one block
 * in the world (inventory, temperature...). Normal blocks have none.
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Metallurgia.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FurnaceControllerBlockEntity>> FURNACE_CONTROLLER =
            BLOCK_ENTITIES.register("furnace_controller", () -> FabricBlockEntityTypeBuilder.create(FurnaceControllerBlockEntity::new, ModBlocks.FURNACE_CONTROLLER.get()).build());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireboxBlockEntity>> FIREBOX =
            BLOCK_ENTITIES.register("firebox", () -> FabricBlockEntityTypeBuilder.create(FireboxBlockEntity::new, ModBlocks.FIREBOX.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastingMoldBlockEntity>> CASTING_MOLD =
            BLOCK_ENTITIES.register("casting_mold", () -> FabricBlockEntityTypeBuilder.create(CastingMoldBlockEntity::new, ModBlocks.CASTING_MOLD.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.forging.SmithingBenchBlockEntity>> SMITHING_BENCH =
            BLOCK_ENTITIES.register("smithing_bench", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.forging.SmithingBenchBlockEntity::new, ModBlocks.SMITHING_BENCH.get(), ModBlocks.ARCHERY_BENCH.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgingAnvilBlockEntity>> FORGING_ANVIL =
            BLOCK_ENTITIES.register("forging_anvil", () -> FabricBlockEntityTypeBuilder.create(ForgingAnvilBlockEntity::new, ModBlocks.FORGING_ANVIL.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatingSlabBlockEntity>> HEATING_SLAB =
            BLOCK_ENTITIES.register("heating_slab", () -> FabricBlockEntityTypeBuilder.create(HeatingSlabBlockEntity::new, ModBlocks.HEATING_SLAB.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BellowsBlock.BlowerBlockEntity>> BLOWER =
            BLOCK_ENTITIES.register("blower", () -> FabricBlockEntityTypeBuilder.create(BellowsBlock.BlowerBlockEntity::new, ModBlocks.BLOWER.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.kinetic.MechanicalHammerBlock.Entity>> MECHANICAL_HAMMER =
            BLOCK_ENTITIES.register("mechanical_hammer", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.kinetic.MechanicalHammerBlock.Entity::new, ModBlocks.MECHANICAL_HAMMER.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.gem.LapidaryTableBlockEntity>> LAPIDARY_TABLE =
            BLOCK_ENTITIES.register("lapidary_table", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.gem.LapidaryTableBlockEntity::new, ModBlocks.LAPIDARY_TABLE.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.kinetic.KineticBlockEntity>> KINETIC =
            BLOCK_ENTITIES.register("kinetic", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.kinetic.KineticBlockEntity::new,
                    ModBlocks.KINETIC.values().stream().map(b -> b.get()).toArray(net.minecraft.world.level.block.Block[]::new)).build());

    public static void register() {
        BLOCK_ENTITIES.register();
        // Hoppers insert fuel into the firebox by themselves: it is a WorldlyContainer (sided slots).
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.processing.CrusherBlockEntity>> CRUSHER =
            BLOCK_ENTITIES.register("crusher", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.processing.CrusherBlockEntity::new, ModBlocks.CRUSHER.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.display.DisplayBlockEntity>> DISPLAY =
            BLOCK_ENTITIES.register("display", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.display.DisplayBlockEntity::new, ModDisplay.allBlocks()).build());

    private ModBlockEntities() {}
}
