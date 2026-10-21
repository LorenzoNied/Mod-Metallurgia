package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModItems;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Generates assets/metallurgia/lang/en_us.json and pt_br.json.
 * Names follow the style of the vanilla translations
 * (e.g. "Minério de Ferro de Ardosiabissal", "Lingote de Ferro").
 */
public class ModLanguageProvider extends LanguageProvider {
    private final boolean portuguese;

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, Metallurgia.MODID, locale);
        this.portuguese = locale.equals("pt_br");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.metallurgia", "Metallurgia");

        for (Metal metal : Metal.modded()) {
            if (portuguese) {
                String n = metal.portugueseName();
                ModBlocks.ORES.get(metal).forEach((base, ore) -> addBlock(ore, "Minério de " + n + switch (base) {
                    case STONE -> "";
                    case DEEPSLATE -> " de Ardosiabissal";
                    case NETHERRACK -> " do Nether";
                    case END_STONE -> " do End";
                }));
                addItem(ModItems.RAW.get(metal), n + " Bruto");
                addBlock(ModBlocks.RAW_BLOCKS.get(metal), "Bloco de " + n + " Bruto");
                addItem(ModItems.NUGGETS.get(metal), "Pepita de " + n);
                addItem(ModItems.INGOTS.get(metal), "Lingote de " + n);
                addBlock(ModBlocks.STORAGE_BLOCKS.get(metal), "Bloco de " + n);
            } else {
                String n = metal.englishName();
                ModBlocks.ORES.get(metal).forEach((base, ore) -> addBlock(ore, switch (base) {
                    case STONE -> "";
                    case DEEPSLATE -> "Deepslate ";
                    case NETHERRACK -> "Nether ";
                    case END_STONE -> "End ";
                } + n + " Ore"));
                addItem(ModItems.RAW.get(metal), "Raw " + n);
                addBlock(ModBlocks.RAW_BLOCKS.get(metal), "Block of Raw " + n);
                addItem(ModItems.NUGGETS.get(metal), n + " Nugget");
                addItem(ModItems.INGOTS.get(metal), n + " Ingot");
                addBlock(ModBlocks.STORAGE_BLOCKS.get(metal), "Block of " + n);
            }
        }
    }
}
