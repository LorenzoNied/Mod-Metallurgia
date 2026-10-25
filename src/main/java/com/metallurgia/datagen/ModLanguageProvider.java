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
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import com.metallurgia.platform.DeferredItem;

/**
 * Generates assets/metallurgia/lang/en_us.json and pt_br.json.
 * Names follow the style of the vanilla translations
 * (e.g. "Minério de Ferro de Ardosiabissal", "Lingote de Ferro").
 */
public class ModLanguageProvider extends LanguageProvider {
    private final boolean portuguese;

    public ModLanguageProvider(FabricPackOutput output, String locale, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, locale, registries);
        this.portuguese = locale.equals("pt_br");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.metallurgia.metals", portuguese ? "Metallurgia: Metais e Minérios" : "Metallurgia: Metals and Ores");
        add("itemGroup.metallurgia.smelting", portuguese ? "Metallurgia: Fundição" : "Metallurgia: Smelting");
        add("itemGroup.metallurgia.tools", portuguese ? "Metallurgia: Ferramentas" : "Metallurgia: Tools");
        add("itemGroup.metallurgia.weapons", portuguese ? "Metallurgia: Armas e Armaduras" : "Metallurgia: Weapons and Armor");
        addBlock(ModBlocks.METALWORKING_TABLE, portuguese ? "Bancada de Metalurgia" : "Metalworking Table");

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

        // Gems and crystals: the rough gem and its ores.
        for (Metal gem : Metal.gemOres()) {
            String n = portuguese ? gem.portugueseName() : gem.englishName();
            addItem(ModItems.GEMS.get(gem), n);
            ModBlocks.ORES.get(gem).forEach((base, ore) -> addBlock(ore, portuguese ? "Minério de " + n + switch (base) {
                case STONE -> "";
                case DEEPSLATE -> " de Ardosiabissal";
                case NETHERRACK -> " do Nether";
                case END_STONE -> " do End";
            } : switch (base) {
                case STONE -> "";
                case DEEPSLATE -> "Deepslate ";
                case NETHERRACK -> "Nether ";
                case END_STONE -> "End ";
            } + n + " Ore"));
        }

        // Alloys (phase 7): nugget, ingot and block.
        for (Metal metal : Metal.alloys()) {
            String n = portuguese ? metal.portugueseName() : metal.englishName();
            addItem(ModItems.NUGGETS.get(metal), portuguese ? "Pepita de " + n : n + " Nugget");
            addItem(ModItems.INGOTS.get(metal), portuguese ? "Lingote de " + n : n + " Ingot");
            addBlock(ModBlocks.STORAGE_BLOCKS.get(metal), portuguese ? "Bloco de " + n : "Block of " + n);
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
        castingTranslations();
        laterTranslations();
        ModForgingTexts.add(this::add, portuguese);
        ModGuideTexts.add(this::add, portuguese);
        ModMechanicTexts.add(this::add, portuguese);
        ModGuideMaterialTexts.add(this::add, portuguese);
    }

    // ---- phases 6 to 8 ----

    private void laterTranslations() {
        String g = "gui.metallurgia.furnace.";
        if (portuguese) {
            addBlock(ModBlocks.BELLOWS, "Fole");
            addBlock(ModBlocks.MECHANICAL_BELLOWS, "Fole Mecânico");
            addBlock(ModBlocks.BLOWER, "Soprador");
            addBlock(ModBlocks.HEATING_SLAB, "Laje de Aquecimento");
            add("gui.metallurgia.furnace.blower_on", "Soprador ligado: chega a 100% do combustível, 3x mais rápido");
            add("gui.metallurgia.furnace.blower_off", "Sem soprador: só chega a 60% do combustível");
            addItem(ModItems.COAL_DUST, "Pó de Carvão");
            addItem(ModItems.REFRACTORY_BRICK, "Tijolo Refratário");
            addItem(ModItems.ASTRAL_BRICK, "Tijolo Astral");
            addBlock(ModBlocks.CRACKED_BRICKS, "Tijolos Rachados");
            addBlock(ModBlocks.REFRACTORY_BRICKS, "Tijolos Refratários");
            addBlock(ModBlocks.CRACKED_REFRACTORY_BRICKS, "Tijolos Refratários Rachados");
            addBlock(ModBlocks.NETHER_BASALT_BRICKS, "Tijolos de Basalto do Nether");
            addBlock(ModBlocks.CRACKED_NETHER_BASALT_BRICKS, "Tijolos de Basalto do Nether Rachados");
            addBlock(ModBlocks.ASTRAL_BRICKS, "Tijolos Astrais");
            addBlock(ModBlocks.CRACKED_ASTRAL_BRICKS, "Tijolos Astrais Rachados");
            add(g + "bellows", "Fole: +%s%% acima do combustível");
            add(g + "alloy_hint", "Mistura para %s: proporção fora da faixa ou frio demais");
            add("metallurgia.faucet.not_castable", "Esse metal não pode sair pela torneira (só serve para ligas).");
            add("metallurgia.furnace.error.too_tall_5", "O forno 5x5 pode ter no máximo 4 camadas acima da base (em %s, %s, %s).");
        } else {
            addBlock(ModBlocks.BELLOWS, "Bellows");
            addBlock(ModBlocks.MECHANICAL_BELLOWS, "Mechanical Bellows");
            addBlock(ModBlocks.BLOWER, "Blower");
            addBlock(ModBlocks.HEATING_SLAB, "Heating Slab");
            add("gui.metallurgia.furnace.blower_on", "Blower on: reaches 100% of the fuel, 3x faster");
            add("gui.metallurgia.furnace.blower_off", "No blower: only reaches 60% of the fuel");
            addItem(ModItems.COAL_DUST, "Coal Dust");
            addItem(ModItems.REFRACTORY_BRICK, "Refractory Brick");
            addItem(ModItems.ASTRAL_BRICK, "Astral Brick");
            addBlock(ModBlocks.CRACKED_BRICKS, "Cracked Bricks");
            addBlock(ModBlocks.REFRACTORY_BRICKS, "Refractory Bricks");
            addBlock(ModBlocks.CRACKED_REFRACTORY_BRICKS, "Cracked Refractory Bricks");
            addBlock(ModBlocks.NETHER_BASALT_BRICKS, "Nether Basalt Bricks");
            addBlock(ModBlocks.CRACKED_NETHER_BASALT_BRICKS, "Cracked Nether Basalt Bricks");
            addBlock(ModBlocks.ASTRAL_BRICKS, "Astral Bricks");
            addBlock(ModBlocks.CRACKED_ASTRAL_BRICKS, "Cracked Astral Bricks");
            add(g + "bellows", "Bellows: +%s%% over the fuel");
            add(g + "alloy_hint", "Mix for %s: proportions out of range or too cold");
            add("metallurgia.faucet.not_castable", "This metal cannot be poured (it is only for alloys).");
            add("metallurgia.furnace.error.too_tall_5", "A 5x5 furnace can have at most 4 layers above the base (at %s, %s, %s).");
        }
    }

    // ---- casting (phase 5) ----

    private void castingTranslations() {
        for (Metal metal : Metal.values()) {
            add("metal.metallurgia." + metal.id(), portuguese ? metal.portugueseName() : metal.englishName());
        }
        String f = "metallurgia.faucet.";
        if (portuguese) {
            addBlock(ModBlocks.FAUCET, "Torneira");
            addBlock(ModBlocks.CASTING_MOLD, "Molde");
            addItem(ModItems.TONGS, "Tenaz");
            addItem(ModItems.HOT_PIECE, "Peça Quente");
            add(ModItems.HOT_PIECE.get().getDescriptionId() + ".shaped", "%s de %s (quente)");
            addItem(ModItems.CAST_PIECE, "Peça Fundida");
            add(ModItems.CAST_PIECE.get().getDescriptionId() + ".shaped", "%s de %s");
            add("tooltip.metallurgia.temperature", "Temperatura: %s °C");
            add("gui.metallurgia.furnace.tank_line_selected", "▶ %s: %s mB (%s%%) - sai pela torneira");
            add("gui.metallurgia.furnace.tank_hint", "Clique num metal para escolher o que sai pela torneira");
            add(f + "no_furnace", "A torneira precisa estar encostada num forno válido, virada para fora.");
            add(f + "no_mold", "Coloque um molde queimado logo abaixo da torneira.");
            add(f + "empty", "O forno não tem metal fundido.");
            add(f + "mold_busy", "O molde já tem outro metal ou uma peça dentro.");
            add(f + "needs_refractory", "Esse metal passa de 2.000 °C: use um molde refratário.");
        } else {
            addBlock(ModBlocks.FAUCET, "Faucet");
            addBlock(ModBlocks.CASTING_MOLD, "Mold");
            addItem(ModItems.TONGS, "Tongs");
            addItem(ModItems.HOT_PIECE, "Hot Piece");
            add(ModItems.HOT_PIECE.get().getDescriptionId() + ".shaped", "Hot %2$s %1$s");
            addItem(ModItems.CAST_PIECE, "Cast Piece");
            add(ModItems.CAST_PIECE.get().getDescriptionId() + ".shaped", "%2$s %1$s");
            add("tooltip.metallurgia.temperature", "Temperature: %s °C");
            add("gui.metallurgia.furnace.tank_line_selected", "▶ %s: %s mB (%s%%) - poured by faucets");
            add("gui.metallurgia.furnace.tank_hint", "Click a metal to choose what the faucets pour");
            add(f + "no_furnace", "The faucet must be attached to a valid furnace, pointing outwards.");
            add(f + "no_mold", "Place a fired mold right below the faucet.");
            add(f + "empty", "The furnace has no molten metal.");
            add(f + "mold_busy", "The mold already holds another metal or a piece.");
            add(f + "needs_refractory", "This metal is above 2,000 °C: use a refractory mold.");
        }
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
            add("gui.metallurgia.furnace.tank_line", "%s: %s mB (%s%%)");
            add(p + "wall", "Falta parede de forno em %s, %s, %s.");
            add(p + "interior", "O meio do forno precisa ser oco (vazio até o chão). Tire o bloco em %s, %s, %s (marcado em vermelho).");
            add(p + "too_tall", "O forno 3x3 pode ter no máximo 3 camadas acima da base (em %s, %s, %s).");
            add(p + "firebox_missing", "Falta a Boca de Fogo em %s, %s, %s: ela fica no anel de baixo, logo abaixo do controlador.");
            add(p + "firebox_many", "A base só pode ter uma Boca de Fogo (outra em %s, %s, %s).");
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
            add("gui.metallurgia.furnace.tank_line", "%s: %s mB (%s%%)");
            add(p + "wall", "Furnace wall missing at %s, %s, %s.");
            add(p + "interior", "The middle of the furnace must be hollow (empty down to the ground). Remove the block at %s, %s, %s (marked in red).");
            add(p + "too_tall", "A 3x3 furnace can have at most 3 layers above the base (at %s, %s, %s).");
            add(p + "firebox_missing", "The firebox is missing at %s, %s, %s: it goes in the bottom ring, right under the controller.");
            add(p + "firebox_many", "The base can only have one firebox (another at %s, %s, %s).");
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
