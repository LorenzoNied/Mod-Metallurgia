package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Entry point of data generation for the remaining files: models, translations, tags and data maps.
 * Kept separate (Dist.CLIENT) because model generation uses client-only classes,
 * which do not exist on a dedicated server.
 */
@EventBusSubscriber(modid = Metallurgia.MODID, value = Dist.CLIENT)
public final class ModClientDataGenerators {
    @SubscribeEvent
    static void gatherData(GatherDataEvent.Client event) {
        event.createProvider(ModModelProvider::new);
        event.createProvider(output -> new ModLanguageProvider(output, "en_us"));
        event.createProvider(output -> new ModLanguageProvider(output, "pt_br"));
        event.createProvider(ModBlockTagsProvider::new);
        event.createProvider(ModDataMapProvider::new);
        event.createProvider(ModItemTagsProvider::new);
    }

    private ModClientDataGenerators() {}
}
