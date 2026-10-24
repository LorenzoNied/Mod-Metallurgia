package com.metallurgia.registry;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.metal.Metal;
import com.metallurgia.platform.DeferredRegister;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;

/**
 * One molten fluid for each of the 22 metals (12 new, 3 vanilla, 7 alloys).
 * Touching water: the fluids are in the vanilla "minecraft:lava" fluid tag
 * (data/minecraft/tags/fluid/lava.json), so the source turns into obsidian and the flowing
 * metal into cobblestone, exactly like lava.
 */
public final class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Metallurgia.MODID);
    public static final Map<Metal, MoltenMetal> MOLTEN = new EnumMap<>(Metal.class);

    static {
        for (Metal metal : Metal.values()) {
            if (!metal.hasFluid()) continue; // carbon only exists inside the furnace tank
            MOLTEN.put(metal, new MoltenMetal(metal));
        }
    }

    /** Must run before the blocks are registered: each LiquidBlock needs its fluid. */
    public static void register() {
        FLUIDS.register();
    }

    private ModFluids() {}
}
