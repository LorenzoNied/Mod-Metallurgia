package com.metallurgia.datagen;

import java.util.function.BiConsumer;

/**
 * Texts of the Smith's Manual as a journal: the materials chapter and pages (the player writes on them),
 * the recipes that appear while working ("???" before), the alloy hints, the steps opened by doing
 * something, and the toasts. Portuguese and English.
 */
public final class ModGuideJournalTexts {
    private static BiConsumer<String, String> out;
    private static boolean pt;

    private ModGuideJournalTexts() {}

    private static void g(String key, String portuguese, String english) {
        out.accept("guide.metallurgia." + key, pt ? portuguese : english);
    }

    public static void add(BiConsumer<String, String> add, boolean portuguese) {
        out = add;
        pt = portuguese;
        // ---- materials: a blank page each ----
        g("materials.title", "Materiais", "Materials");
        g("materials.1", "Cada material encontrado ganha uma página abaixo deste capítulo.",
                "Each material you find gets a page under this chapter.");
        g("materials.2", "Anote na página o que aprender. Clique no espaço para escrever.",
                "Write down what you learn on its page. Click the space to write.");
        g("material.notes", "Anotações", "Notes");
        g("material.notes_hint", "Escreva aqui...", "Write here...");
        g("material.found_at", "Encontrado em: %s · %s · altura %s", "Found in: %s · %s · height %s");
        g("dimension.overworld", "Mundo Normal", "Overworld");
        g("dimension.the_nether", "Nether", "Nether");
        g("dimension.the_end", "End", "End");
        g("progress.found", "Materiais encontrados: %s", "Materials found: %s");

        // ---- the recipes appear while working ----
        g("recipes.1", "As receitas aparecem conforme você trabalha, no metal em que trabalhou.",
                "Recipes appear as you work, in the metal you worked with.");
        g("recipe.unknown", "???", "???");
        g("tools.title", "Ferramentas", "Tools");
        g("gear.title", "Escudos e Cavalos", "Shields and Horses");
        g("locked.flag.netherite_scrap", "Pegue um fragmento de netherita.", "Pick up a netherite scrap.");
        g("locked.flag.melted", "Derreta seu primeiro metal num cadinho.", "Melt your first metal in a crucible.");
        g("locked.flag.cast", "Tire sua primeira peça de um molde.", "Take your first piece out of a mold.");

        // ---- alloys: hints, never the recipe until the player has made it ----
        g("alloy.unknown", "??? Há ligas que você ainda não conhece: procure novos metais.", "??? There are alloys you do not know yet: look for new metals.");
        String[][] hints = {
                {"bronze", "Muito do metal avermelhado e uma pitada de um metal mole e prateado, que derrete fácil.",
                        "Plenty of the reddish metal and a pinch of a soft, silvery metal that melts easily."},
                {"brass", "O metal avermelhado com um terço de um metal cinza-azulado.", "The reddish metal with a third of a bluish-gray metal."},
                {"electrum", "Dois metais preciosos, meio a meio: um dourado e um prateado.", "Two precious metals, half and half: a golden one and a silvery one."},
                {"steel", "Ferro com quase nada do pó negro do carvão.", "Iron with almost nothing of the black dust of coal."},
                {"nickel_steel", "Aço com um pouco de um metal duro e claro das cavernas.", "Steel with a little of a hard, pale metal from the caves."},
                {"tungsten_carbide", "O metal mais pesado de todos, com um pouco do pó negro.", "The heaviest metal of all, with a little of the black dust."},
                {"aurorite", "O metal das estrelas, com um quarto de um metal nobre e branco.", "The star metal, with a quarter of a noble white metal."},
                {"stainless_steel", "Aço com um pouco de um metal brilhante das terras vermelhas.", "Steel with a little of a shiny metal from the red lands."},
                {"vaporite", "Fogo e gelo, em partes iguais.", "Fire and ice, in equal parts."},
                {"eclipsite", "Sombra e sol, em partes iguais.", "Shadow and sun, in equal parts."},
                {"tempestite", "Raio e abismo, em partes iguais.", "Lightning and abyss, in equal parts."},
                // fusions: the two materials, half and half, with a catalyst
                {"astral_crystal", "O cristal do vento com o cristal do vazio, em partes iguais, e o sopro de um dragão.", "The wind crystal with the void crystal, in equal parts, and a dragon's breath."},
                {"animic_crystal", "O cristal de sangue com o cristal do espírito, em partes iguais, e o sopro de um dragão.", "The blood crystal with the spirit crystal, in equal parts, and a dragon's breath."},
                {"prismatic_crystal", "O cristal do sol com o cristal do gelo, em partes iguais, e o sopro de um dragão.", "The sun crystal with the ice crystal, in equal parts, and a dragon's breath."},
                {"ascendite", "Vontade e esperança, em partes iguais, e a estrela de um chefe do Nether.", "Willpower and hope, in equal parts, and the star of a Nether boss."},
                {"valorite", "Coragem e fúria, em partes iguais, e a estrela de um chefe do Nether.", "Courage and fury, in equal parts, and the star of a Nether boss."},
                {"cataclysmite", "Duas ligas lendárias, vapor e tormenta, em partes iguais, e a estrela de um chefe do Nether.", "Two legendary alloys, vapor and storm, in equal parts, and the star of a Nether boss."},
                {"infernite", "O eclipse e o fogo, em partes iguais, e a estrela de um chefe do Nether.", "The eclipse and fire, in equal parts, and the star of a Nether boss."}};
        for (String[] h : hints) g("alloy." + h[0] + ".hint", h[1], h[2]);
        g("alloy.catalyst", "+ %s (catalisador)", "+ %s (catalyst)");

        // ---- fusions chapter: one entry per fusion once both materials are found ----
        g("fusion.crucible", "No cadinho refratário a %s °C, com %s: vira a fusão (metade do que entrou). Faz:",
                "In a refractory crucible at %s °C, with %s: it becomes the fusion (half of what went in). It makes:");
        g("fusion.unknown", "??? Há fusões que você ainda não conhece: encontre os dois materiais de cada uma.",
                "??? There are fusions you do not know yet: find both materials of each one.");

        // ---- toasts ----
        g("toast.recipe", "Nova receita: %s", "New recipe: %s");
        g("toast.chapter", "Nova etapa: %s", "New step: %s");
        g("toast.recipes", "%s novas receitas em %s", "%s new recipes in %s");
        g("toast.recipe_metal", "%s (%s)", "%s (%s)");
    }
}
