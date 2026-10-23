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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

/**
 * Block entity types: a block entity is extra data + logic attached to one block
 * in the world (inventory, temperature...). Normal blocks have none.
 */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Metallurgia.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FurnaceControllerBlockEntity>> FURNACE_CONTROLLER =
            BLOCK_ENTITIES.register("furnace_controller", () -> new BlockEntityType<>(FurnaceControllerBlockEntity::new, ModBlocks.FURNACE_CONTROLLER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FireboxBlockEntity>> FIREBOX =
            BLOCK_ENTITIES.register("firebox", () -> new BlockEntityType<>(FireboxBlockEntity::new, ModBlocks.FIREBOX.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastingMoldBlockEntity>> CASTING_MOLD =
            BLOCK_ENTITIES.register("casting_mold", () -> new BlockEntityType<>(CastingMoldBlockEntity::new, ModBlocks.CASTING_MOLD.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgingAnvilBlockEntity>> FORGING_ANVIL =
            BLOCK_ENTITIES.register("forging_anvil", () -> new BlockEntityType<>(ForgingAnvilBlockEntity::new, ModBlocks.FORGING_ANVIL.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeatingSlabBlockEntity>> HEATING_SLAB =
            BLOCK_ENTITIES.register("heating_slab", () -> new BlockEntityType<>(HeatingSlabBlockEntity::new, ModBlocks.HEATING_SLAB.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BellowsBlock.BlowerBlockEntity>> BLOWER =
            BLOCK_ENTITIES.register("blower", () -> new BlockEntityType<>(BellowsBlock.BlowerBlockEntity::new, ModBlocks.BLOWER.get()));

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
        // Lets hoppers and pipes insert fuel into the firebox.
        modEventBus.addListener((RegisterCapabilitiesEvent event) ->
                event.registerBlockEntity(Capabilities.Item.BLOCK, FIREBOX.get(), WorldlyContainerWrapper::new));
    }

    private ModBlockEntities() {}
}
