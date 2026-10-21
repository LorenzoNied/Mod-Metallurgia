package com.metallurgia;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Client-only entry point. Because of dist = Dist.CLIENT, this class is never loaded
 * on a dedicated server, so it is the safe place for rendering, screens and
 * other code that touches client classes (net.minecraft.client.*).
 */
@Mod(value = Metallurgia.MODID, dist = Dist.CLIENT)
public class MetallurgiaClient {
    public MetallurgiaClient(ModContainer container) {
        // Client setup (renderers, screens, colors) will be added in later phases.
    }
}
