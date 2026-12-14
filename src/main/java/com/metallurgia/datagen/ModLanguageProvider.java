package com.metallurgia.datagen;

import com.metallurgia.fluid.MoltenMetal;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModFluids;
import com.metallurgia.registry.ModItems;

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
            var mix = ModItems.FUSION_MIXES.get(metal);
            if (mix != null) addItem(mix, portuguese ? "Mistura de " + n : n + " Mix");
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
        ModForgeTexts.add(this::add, portuguese);
        ModGuideJournalTexts.add(this::add, portuguese);
        ModSpecimenTexts.add(this::add, portuguese);
    }

    // ---- bellows and alloys ----

    private void laterTranslations() {
        if (portuguese) {
            addBlock(ModBlocks.BELLOWS, "Fole");
            addItem(ModItems.COAL_DUST, "Pó de Carvão");
            addItem(ModItems.REFRACTORY_BRICK, "Tijolo Refratário");
        } else {
            addBlock(ModBlocks.BELLOWS, "Bellows");
            addItem(ModItems.COAL_DUST, "Coal Dust");
            addItem(ModItems.REFRACTORY_BRICK, "Refractory Brick");
        }
    }

    // ---- casting (phase 5) ----

    private void castingTranslations() {
        for (Metal metal : Metal.values()) {
            add("metal.metallurgia." + metal.id(), portuguese ? metal.portugueseName() : metal.englishName());
        }
        String f = "metallurgia.pour.";
        if (portuguese) {
            addBlock(ModBlocks.CASTING_MOLD, "Molde");
            addItem(ModItems.TONGS, "Tenaz");
            addItem(ModItems.HOT_PIECE, "Peça Quente");
            add(ModItems.HOT_PIECE.get().getDescriptionId() + ".shaped", "%s de %s (quente)");
            addItem(ModItems.CAST_PIECE, "Peça Fundida");
            add(ModItems.CAST_PIECE.get().getDescriptionId() + ".shaped", "%s de %s");
            add("tooltip.metallurgia.temperature", "Temperatura: %s °C");
            add(f + "empty", "O cadinho não tem metal derretido.");
            add(f + "solid", "O metal esfriou e endureceu: esquente o cadinho de novo.");
            add(f + "mold_busy", "O molde já tem outro metal ou uma peça dentro.");
            add(f + "needs_refractory", "Esse metal passa de 2.000 °C: use um molde refratário.");
            add(f + "crystal_alone", "Cristal derretido sozinho não se despeja: funda com o seu par e o catalisador.");
        } else {
            addBlock(ModBlocks.CASTING_MOLD, "Mold");
            addItem(ModItems.TONGS, "Tongs");
            addItem(ModItems.HOT_PIECE, "Hot Piece");
            add(ModItems.HOT_PIECE.get().getDescriptionId() + ".shaped", "Hot %2$s %1$s");
            addItem(ModItems.CAST_PIECE, "Cast Piece");
            add(ModItems.CAST_PIECE.get().getDescriptionId() + ".shaped", "%2$s %1$s");
            add("tooltip.metallurgia.temperature", "Temperature: %s °C");
            add(f + "empty", "The crucible has no molten metal.");
            add(f + "solid", "The metal cooled down and set: heat the crucible again.");
            add(f + "mold_busy", "The mold already holds another metal or a piece.");
            add(f + "needs_refractory", "This metal is above 2,000 °C: use a refractory mold.");
            add(f + "crystal_alone", "A molten crystal alone cannot be poured: fuse it with its pair and the catalyst.");
        }
    }

    // ---- forge fuels ----

    private void furnaceTranslations() {
        if (portuguese) {
            addItem(ModItems.COKE, "Coque");
            addItem(ModItems.BRASANIUM_DUST, "Pó de Brasânio");
        } else {
            addItem(ModItems.COKE, "Coke");
            addItem(ModItems.BRASANIUM_DUST, "Brasanium Dust");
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
