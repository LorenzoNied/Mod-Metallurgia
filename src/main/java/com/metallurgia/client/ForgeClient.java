package com.metallurgia.client;

import com.metallurgia.registry.ModBlockEntities;

import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;

/** Client side of the forge: the hearth (embers and ash, the heap of a 3x3 bed), crucibles on the ground, the grill and its chains, the turning crank, the pumping bellows. The slab's renderer is registered with the others. */
public final class ForgeClient {
    private ForgeClient() {}

    public static void register() {
        BlockEntityRendererRegistry.register(ModBlockEntities.FORGE_HEARTH.get(), HearthRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.CRUCIBLE.get(), CrucibleRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.FORGE_GRILL.get(), GrillRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.FORGE_CRANK.get(), CrankRenderer::new);
        BlockEntityRendererRegistry.register(ModBlockEntities.BELLOWS.get(), BellowsRenderer::new);
    }
}
