package com.metallurgia.datagen;

import java.util.function.BiConsumer;

/**
 * Texts of the Smith's Manual that grow with the player: the smith's notes that appear with the smith
 * level, locked chapters and progress.
 */
public final class ModGuideMaterialTexts {
    private ModGuideMaterialTexts() {}

    /** The smith's notes: key, pt, en. */
    private static final String[][] NOTES = {
            {"forge", "A vara de blaze esquenta quase o dobro de rápido que o carvão e chega a 3.000 °C: guarde para os metais duros.",
                    "A blaze rod heats almost twice as fast as coal and reaches 3,000 °C: keep it for the hard metals."},
            {"forges", "Os metais mais duros só derretem com vara de blaze ou pó de brasânio na forja 3x3, com o fole soprando.",
                    "The hardest metals only melt with blaze rods or brasanium dust in a 3x3 forge, with the bellows blowing."},
            {"casting", "Acima de 2.000 °C o molde de cerâmica racha: use o molde refratário.", "Above 2,000 °C the ceramic mold cracks: use the refractory mold."},
            {"alloys", "Na liga, conta a proporção, não a ordem: coloque os metais em qualquer ordem.", "In an alloy the proportions count, not the order: add the metals in any order."},
            {"alloys.heat", "O cadinho precisa chegar no ponto de fusão da liga para ela se formar.", "The crucible must reach the alloy's melting point for it to form."},
            {"anvil", "Bata enquanto a peça brilha: abaixo de 60% do ponto de fusão ela não aceita golpes. A forja esquenta de novo.",
                    "Strike while the piece glows: below 60% of its melting point it takes no blows. The forge warms it again."},
            {"anvil.streak", "Golpes perfeitos seguidos ficam guardados na peça e viram bônus no item pronto.", "Perfect strikes in a row are kept on the piece and become a bonus on the finished item."},
            {"tempering", "Cada cor da têmpera muda o dano e a durabilidade: olhe a dica no item antes de travar a cor.",
                    "Each temper color changes damage and durability: read the hint on the item before you lock the color."},
            {"assembly", "Na bancada, bata os rebites no brilho: cada acerto dá +2 de pureza; fora do ritmo o rebite fica frouxo.",
                    "On the bench, strike the rivets on the spark: each hit gives +2 purity; off the beat the rivet is loose."},
            {"combat", "Espere a barrinha ficar rosa antes de soltar: a habilidade carregada bate 50% mais forte.", "Wait for the bar to turn pink before letting go: the charged skill hits 50% harder."},
            {"gems", "Os cortes limpos sobem a pureza da peça: lapide no ritmo do brilho.", "Clean cuts raise the piece's purity: cut on the beat of the sparkle."},
            {"damascus", "Três dobras com níquel transformam o aço em Damasco.", "Three folds with nickel turn steel into Damascus."},
            {"runes", "As runas gravadas ficam na arma para sempre: escolha bem.", "Engraved runes stay on the weapon for good: choose well."},
            {"legendary", "Prepare a grelha bem baixa sobre a brasa, com pó de brasânio ou vara de blaze, o fole soprando e um cadinho refratário.",
                    "Lower the grill right over the embers, with brasanium dust or blaze rods, the bellows blowing and a refractory crucible."}};

    public static void add(BiConsumer<String, String> out, boolean pt) {
        for (String[] n : NOTES) out.accept("guide.metallurgia.note." + n[0], pt ? n[1] : n[2]);
        String[][] keys = {
                {"note.label", "✎ Anotação (nível %s): ", "✎ Note (level %s): "},
                {"note.heat", "Trabalhe na bigorna acima de %s °C; abaixo disso a peça não aceita golpes.", "Work it on the anvil above %s °C; below that the piece takes no blows."},
                {"locked.title", "???", "???"},
                {"locked.short", "??? (nível %s)", "??? (level %s)"},
                {"locked.text", "Esta parte do manual ainda está em branco.", "This part of the manual is still blank."},
                {"locked.level", "Alcance ferreiro nível %s.", "Reach smith level %s."},
                {"locked.flag.gem", "Ou encontre a sua primeira pedra preciosa.", "Or find your first gem."},
                {"locked.flag.legendary", "Ou encontre um metal lendário (Nether ou End).", "Or find a legendary metal (Nether or End)."},
                {"progress.title", "Progresso", "Progress"},
                {"progress.1", "O manual se escreve conforme você trabalha: cada material novo ganha uma página, e novas anotações surgem quando você sobe de nível como ferreiro.",
                        "The manual writes itself as you work: every new material gets a page, and new notes appear as you rise as a smith."},
                {"progress.level", "Ferreiro nível %s", "Smith level %s"},
                {"progress.materials", "Materiais descobertos: %s de %s", "Materials found: %s of %s"},
                {"progress.chapters", "Capítulos abertos: %s", "Chapters open: %s"},
                {"progress.next", "Próximo nível %s abre: %s", "Next, level %s opens: %s"},
                {"material.kind.ore", "Metal de minério", "Ore metal"},
                {"material.kind.vanilla", "Metal do Minecraft", "Minecraft metal"},
                {"material.kind.alloy", "Liga", "Alloy"},
                {"material.kind.legendary", "Metal lendário", "Legendary metal"},
                {"material.kind.gem", "Pedra preciosa", "Gem"},
                {"material.kind.crystal", "Cristal mágico (lendário)", "Magic crystal (legendary)"},
                {"material.alloy_of", "Liga de: %s", "Alloy of: %s"},
                {"material.melts", "Funde a %s °C · cadinho %s", "Melts at %s °C · %s crucible"},
                {"material.cut", "Não derrete: é lapidado na Mesa de Lapidação.", "Does not melt: it is cut on the Lapidary Table."},
                {"material.element", "Elemento: %s", "Element: %s"},
                {"material.signature", "Poder exclusivo: %s", "Exclusive power: %s"},
                {"material.makes", "Forma as ligas: %s", "Makes the alloys: %s"},
                {"material.gear", "Peças forjadas", "Forged gear"},
                {"toast.title", "Manual do Ferreiro", "Smith's Manual"},
                {"toast.material", "Nova página: %s", "New page: %s"},
                {"new", "NOVO", "NEW"}};
        for (String[] k : keys) out.accept("guide.metallurgia." + k[0], pt ? k[1] : k[2]);
    }
}
