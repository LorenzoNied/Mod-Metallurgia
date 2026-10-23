package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.metal.Metal;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** One molten fluid for each of the 22 metals (12 new, 3 vanilla, 7 alloys). */
public final class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, Metallurgia.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Metallurgia.MODID);

    public static final Map<Metal, MoltenMetal> MOLTEN = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.values()) {
            if (!metal.hasFluid()) continue; // carbon only exists inside the furnace tank
            MOLTEN.put(metal, new MoltenMetal(metal));
        }
    }

    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
        modEventBus.addListener(ModFluids::commonSetup);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        // Touching water: the source turns into obsidian, flowing metal into cobblestone (like lava).
        // enqueueWork runs it on the main thread, because the registry is not thread-safe.
        event.enqueueWork(() -> {
            for (MoltenMetal molten : MOLTEN.values()) {
                FluidInteractionRegistry.addInteraction(molten.type.get(), new FluidInteractionRegistry.InteractionInformation(
                        NeoForgeMod.WATER_TYPE.value(),
                        fluidState -> fluidState.isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState()));
            }
        });
    }

    private ModFluids() {}
}
