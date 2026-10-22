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
        furnaceTranslations();
    }

    // ---- furnace (phase 4) ----

    private void furnaceTranslations() {
        String p = "metallurgia.furnace.error.";
        if (portuguese) {
            addItem(ModItems.FURNACE_CLAY, "Barro");
            addItem(ModItems.FURNACE_BRICK, "Tijolo de Barro");
            addBlock(ModBlocks.FURNACE_BRICKS, "Bloco de Tijolos de Barro");
            addBlock(ModBlocks.CRACKED_FURNACE_BRICKS, "Bloco de Tijolos de Barro Rachado");
            addBlock(ModBlocks.FURNACE_CONTROLLER, "Controlador do Forno");
            addBlock(ModBlocks.FIREBOX, "Boca de Fogo");
            addItem(ModItems.COKE, "Coque");
            addItem(ModItems.BRASANIUM_DUST, "Pó de Brasânio");
            add("container.metallurgia.furnace", "Forno de Fundição");
            add("gui.metallurgia.furnace.temperature", "Temperatura: %s °C");
            add("gui.metallurgia.furnace.limit", "Nível %s, paredes aguentam até %s °C");
            add("gui.metallurgia.furnace.fuel", "Combustível: até %s °C");
            add("gui.metallurgia.furnace.no_fuel", "Sem combustível queimando");
            add("gui.metallurgia.furnace.cracking", "Acima do limite: as paredes estão rachando!");
            add("gui.metallurgia.furnace.tank", "Metal: %s / %s mB");
            add("gui.metallurgia.furnace.tank_line", "%s: %s mB");
            add(p + "no_base", "Falta a base do forno embaixo do interior (camada cheia de tijolos com a Boca de Fogo).");
            add(p + "wall", "Falta parede de forno em %s, %s, %s.");
            add(p + "interior", "O interior do forno em %s, %s, %s precisa estar vazio.");
            add(p + "too_tall", "O forno 3x3 pode ter no máximo 3 camadas acima da base (em %s, %s, %s).");
            add(p + "firebox_missing", "A base precisa de uma Boca de Fogo no meio de um dos lados.");
            add(p + "firebox_many", "A base só pode ter uma Boca de Fogo (outra em %s, %s, %s).");
            add(p + "firebox_position", "A Boca de Fogo em %s, %s, %s precisa ficar no meio de um lado, não no canto.");
        } else {
            addItem(ModItems.FURNACE_CLAY, "Furnace Clay");
            addItem(ModItems.FURNACE_BRICK, "Furnace Brick");
            addBlock(ModBlocks.FURNACE_BRICKS, "Furnace Bricks");
            addBlock(ModBlocks.CRACKED_FURNACE_BRICKS, "Cracked Furnace Bricks");
            addBlock(ModBlocks.FURNACE_CONTROLLER, "Furnace Controller");
            addBlock(ModBlocks.FIREBOX, "Firebox");
            addItem(ModItems.COKE, "Coke");
            addItem(ModItems.BRASANIUM_DUST, "Brasanium Dust");
            add("container.metallurgia.furnace", "Smelting Furnace");
            add("gui.metallurgia.furnace.temperature", "Temperature: %s °C");
            add("gui.metallurgia.furnace.limit", "Level %s, walls hold up to %s °C");
            add("gui.metallurgia.furnace.fuel", "Fuel: up to %s °C");
            add("gui.metallurgia.furnace.no_fuel", "No fuel burning");
            add("gui.metallurgia.furnace.cracking", "Above the limit: the walls are cracking!");
            add("gui.metallurgia.furnace.tank", "Metal: %s / %s mB");
            add("gui.metallurgia.furnace.tank_line", "%s: %s mB");
            add(p + "no_base", "The furnace base is missing below the interior (a full layer of bricks with the firebox).");
            add(p + "wall", "Furnace wall missing at %s, %s, %s.");
            add(p + "interior", "The furnace interior at %s, %s, %s must be empty.");
            add(p + "too_tall", "A 3x3 furnace can have at most 3 layers above the base (at %s, %s, %s).");
            add(p + "firebox_missing", "The base needs a firebox in the middle of one side.");
            add(p + "firebox_many", "The base can only have one firebox (another at %s, %s, %s).");
            add(p + "firebox_position", "The firebox at %s, %s, %s must be in the middle of a side, not in a corner.");
        }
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
