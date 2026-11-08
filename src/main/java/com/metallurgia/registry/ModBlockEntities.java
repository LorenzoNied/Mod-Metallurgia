package com.metallurgia.registry;

import com.metallurgia.Metallurgia;
import com.metallurgia.casting.CastingMoldBlockEntity;
import com.metallurgia.forging.ForgingAnvilBlockEntity;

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

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.forge.HearthBlockEntity>> FORGE_HEARTH =
            BLOCK_ENTITIES.register("forge_hearth", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.forge.HearthBlockEntity::new, ModBlocks.FORGE_HEARTH.get(), ModBlocks.NETHERITE_HEARTH.get()).build());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.forge.CrucibleBlockEntity>> CRUCIBLE =
            BLOCK_ENTITIES.register("crucible", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.forge.CrucibleBlockEntity::new,
                    ModBlocks.SMALL_CRUCIBLE.get(), ModBlocks.MEDIUM_CRUCIBLE.get(), ModBlocks.LARGE_CRUCIBLE.get()).build());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.forge.GrillBlockEntity>> FORGE_GRILL =
            BLOCK_ENTITIES.register("forge_grill", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.forge.GrillBlockEntity::new, ModBlocks.FORGE_GRILL.get()).build());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.furnace.BellowsBlockEntity>> BELLOWS =
            BLOCK_ENTITIES.register("bellows", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.furnace.BellowsBlockEntity::new, ModBlocks.BELLOWS.get(), ModBlocks.MECHANICAL_BELLOWS.get()).build());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.forge.CrankBlockEntity>> FORGE_CRANK =
            BLOCK_ENTITIES.register("forge_crank", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.forge.CrankBlockEntity::new, ModBlocks.FORGE_CRANK.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastingMoldBlockEntity>> CASTING_MOLD =
            BLOCK_ENTITIES.register("casting_mold", () -> FabricBlockEntityTypeBuilder.create(CastingMoldBlockEntity::new, ModBlocks.CASTING_MOLD.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.forging.SmithingBenchBlockEntity>> SMITHING_BENCH =
            BLOCK_ENTITIES.register("smithing_bench", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.forging.SmithingBenchBlockEntity::new, ModBlocks.SMITHING_BENCH.get(), ModBlocks.ARMOR_BENCH.get(), ModBlocks.ARCHERY_BENCH.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgingAnvilBlockEntity>> FORGING_ANVIL =
            BLOCK_ENTITIES.register("forging_anvil", () -> FabricBlockEntityTypeBuilder.create(ForgingAnvilBlockEntity::new, ModBlocks.FORGING_ANVIL.get()).build());


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.gem.LapidaryTableBlockEntity>> LAPIDARY_TABLE =
            BLOCK_ENTITIES.register("lapidary_table", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.gem.LapidaryTableBlockEntity::new, ModBlocks.LAPIDARY_TABLE.get()).build());

    public static void register() {
        BLOCK_ENTITIES.register();
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.processing.CrusherBlockEntity>> CRUSHER =
            BLOCK_ENTITIES.register("crusher", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.processing.CrusherBlockEntity::new, ModBlocks.CRUSHER.get()).build());

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.metallurgia.display.DisplayBlockEntity>> DISPLAY =
            BLOCK_ENTITIES.register("display", () -> FabricBlockEntityTypeBuilder.create(com.metallurgia.display.DisplayBlockEntity::new, ModDisplay.allBlocks()).build());

    private ModBlockEntities() {}
}
