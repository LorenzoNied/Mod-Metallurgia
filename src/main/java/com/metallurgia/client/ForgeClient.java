package com.metallurgia.client;

import com.metallurgia.client.render.BellowsRenderer;
import com.metallurgia.client.render.CrankRenderer;
import com.metallurgia.client.render.CrucibleRenderer;
import com.metallurgia.client.render.GrillRenderer;
import com.metallurgia.client.render.HearthRenderer;
import com.metallurgia.registry.ModBlockEntities;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/** Client side of the forge: the hearth (embers and ash, the heap of a 3x3 bed), crucibles on the ground, the grill and its chains, the turning crank, the pumping bellows. The slab's renderer is registered with the others. */
public final class ForgeClient {
    private ForgeClient() {}

    public static void register() {
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.FORGE_HEARTH.get(), HearthRenderer::new);
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.CRUCIBLE.get(), CrucibleRenderer::new);
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.FORGE_GRILL.get(), GrillRenderer::new);
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.FORGE_CRANK.get(), CrankRenderer::new);
        com.metallurgia.client.ClientRegs.blockEntity(ModBlockEntities.BELLOWS.get(), BellowsRenderer::new);
    }
}
