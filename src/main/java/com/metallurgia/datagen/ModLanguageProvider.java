package com.metallurgia.datagen;

import com.metallurgia.Metallurgia;
import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredItem;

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

        for (Metal metal : Metal.oreMetals()) {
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

        // Molten metals (all 22). The block key is also the fluid's name (FluidType descriptionId).
        for (MoltenMetal molten : ModFluids.MOLTEN.values()) {
            String fluidName;
            if (portuguese) {
                String n = molten.metal.portugueseName();
                // Prata, Platina and Aurorita are feminine words in Portuguese.
                fluidName = n + (n.endsWith("a") ? " Fundida" : " Fundido");
                addItem(molten.bucket, "Balde de " + fluidName);
            } else {
                fluidName = "Molten " + molten.metal.englishName();
                addItem(molten.bucket, fluidName + " Bucket");
            }
            addBlock(molten.block, fluidName);
        }

        moldTranslations();
    }

    // ---- molds (phase 3) ----

    private void moldTranslations() {
        // "<item key>" is the name without a shape; "<item key>.shaped" has %s for the shape name.
        if (portuguese) {
            addBlock(ModBlocks.SHAPING_TABLE, "Mesa de Modelagem");
            add("container.metallurgia.shaping_table", "Mesa de Modelagem");
            add("gui.metallurgia.shaping_table.cost", "Custo: %s argila");
            addItem(ModItems.REFRACTORY_CLAY_BALL, "Argila Refratária");
            mold(ModItems.UNFIRED_MOLD, "Molde Cru", "Molde Cru de %s");
            mold(ModItems.CERAMIC_MOLD, "Molde de Cerâmica", "Molde de Cerâmica de %s");
            mold(ModItems.UNFIRED_REFRACTORY_MOLD, "Molde Refratário Cru", "Molde Refratário Cru de %s");
            mold(ModItems.REFRACTORY_MOLD, "Molde Refratário", "Molde Refratário de %s");
        } else {
            addBlock(ModBlocks.SHAPING_TABLE, "Shaping Table");
            add("container.metallurgia.shaping_table", "Shaping Table");
            add("gui.metallurgia.shaping_table.cost", "Cost: %s clay");
            addItem(ModItems.REFRACTORY_CLAY_BALL, "Refractory Clay");
            mold(ModItems.UNFIRED_MOLD, "Unfired Mold", "Unfired %s Mold");
            mold(ModItems.CERAMIC_MOLD, "Ceramic Mold", "Ceramic %s Mold");
            mold(ModItems.UNFIRED_REFRACTORY_MOLD, "Unfired Refractory Mold", "Unfired Refractory %s Mold");
            mold(ModItems.REFRACTORY_MOLD, "Refractory Mold", "Refractory %s Mold");
        }
        for (ModMoldShapes.Entry shape : ModMoldShapes.SHAPES) {
            add("mold_shape.metallurgia." + shape.id(), portuguese ? shape.portuguese() : shape.english());
        }
    }

    private void mold(DeferredItem<? extends Item> item, String plain, String shaped) {
        addItem(item, plain);
        add(item.get().getDescriptionId() + ".shaped", shaped);
    }
}
