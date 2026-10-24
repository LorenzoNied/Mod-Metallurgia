package com.metallurgia.client;

import com.metallurgia.registry.ModEntities;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** Client setup of the later smithing mechanics (forged arrows...). A second "client" entrypoint next to MetallurgiaClient. */
public class MechanicsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.FORGED_ARROW.get(), ForgedArrowRenderer::new);
    }
}
