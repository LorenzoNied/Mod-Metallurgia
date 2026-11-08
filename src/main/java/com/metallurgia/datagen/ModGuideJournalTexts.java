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
        g("materials.1", "Cada material que você encontrar ganha uma página logo abaixo deste capítulo. O manual não diz nada sobre ele: descubra você mesmo.",
                "Every material you find gets a page right below this chapter. The manual says nothing about it: find out for yourself.");
        g("materials.2", "Escreva na página o que aprender: a cor em que derreteu, onde achou, para que serve. Clique no espaço da página para escrever.",
                "Write on the page what you learn: the color it melted at, where you found it, what it is good for. Click the space on the page to write.");
        g("material.notes", "Anotações", "Notes");
        g("material.notes_hint", "Escreva aqui...", "Write here...");
        g("material.found_at", "Encontrado em: %s · %s · altura %s", "Found in: %s · %s · height %s");
        g("dimension.overworld", "Mundo Normal", "Overworld");
        g("dimension.the_nether", "Nether", "Nether");
        g("dimension.the_end", "End", "End");
        g("progress.found", "Materiais encontrados: %s", "Materials found: %s");

        // ---- the recipes appear while working ----
        g("recipes.1", "As receitas aparecem enquanto você trabalha, no metal em que trabalhou: tire uma peça de ferro do molde e a montagem dela em ferro aparece aqui; monte um item de ferro e aparecem os parecidos em ferro.",
                "Recipes appear while you work, in the metal you worked: take an iron piece out of a mold and its iron assembly shows here; make an iron item and the similar ones appear in iron.");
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
                {"tempestite", "Raio e abismo, em partes iguais.", "Lightning and abyss, in equal parts."}};
        for (String[] h : hints) g("alloy." + h[0] + ".hint", h[1], h[2]);

        // ---- toasts ----
        g("toast.recipe", "Nova receita: %s", "New recipe: %s");
        g("toast.chapter", "Nova etapa: %s", "New step: %s");
        g("toast.recipes", "%s novas receitas em %s", "%s new recipes in %s");
        g("toast.recipe_metal", "%s (%s)", "%s (%s)");
    }
}
