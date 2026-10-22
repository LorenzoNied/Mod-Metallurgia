package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;

import net.minecraft.resources.Identifier;

/**
 * The contents of the Smith's Manual: chapters made of blocks (text, a recipe, a diagram).
 * The words live in the language files ("guide.metallurgia.&lt;chapter&gt;.&lt;n&gt;"), so the
 * book follows the player's language. Recipes are referenced by id and drawn from the
 * server's real recipes, so they are always up to date.
 * New phases add chapters here (and their text in ModGuideTexts).
 */
public final class GuideBook {
    public sealed interface Block permits Text, Recipe, Diagram {}

    /** A paragraph; translation key "guide.metallurgia.&lt;key&gt;". Line breaks with \n. */
    public record Text(String key) implements Block {}

    /** A recipe drawn as a crafting grid / furnace. */
    public record Recipe(Identifier id) implements Block {}

    /** A drawing made by the screen (e.g. the furnace layers). */
    public record Diagram(String type) implements Block {}

    public record Chapter(String id, List<Block> blocks) {
        public String titleKey() {
            return "guide.metallurgia." + id + ".title";
        }
    }

    public static final List<Chapter> CHAPTERS = List.of(
            chapter("intro", text("intro.1"), text("intro.2")),
            chapter("metals", text("metals.1"), text("metals.2"), text("metals.3")),
            chapter("molten", text("molten.1"), text("molten.2")),
            chapter("molds",
                    text("molds.1"), recipe("shaping_table"),
                    text("molds.2"), recipe("refractory_clay_ball"),
                    text("molds.3"), recipe("ceramic_mold_from_firing")),
            chapter("furnace",
                    text("furnace.1"), recipe("furnace_clay"), recipe("furnace_brick_from_smelting_furnace_clay"),
                    recipe("furnace_bricks"), recipe("furnace_controller"), recipe("firebox"),
                    text("furnace.2"), new Diagram("furnace"),
                    text("furnace.3"), recipe("coke_from_smelting_coal"), recipe("brasanium_dust"),
                    text("furnace.4"), text("furnace.5")),
            chapter("casting",
                    text("casting.1"), recipe("faucet"),
                    text("casting.2"),
                    text("casting.3"), recipe("tongs"),
                    text("casting.4"))
    );

    /** Every recipe id the book shows (the server sends these when the book opens). */
    public static List<Identifier> recipeIds() {
        List<Identifier> ids = new ArrayList<>();
        for (Chapter chapter : CHAPTERS) {
            for (Block block : chapter.blocks()) {
                if (block instanceof Recipe recipe) ids.add(recipe.id());
            }
        }
        return ids;
    }

    private static Chapter chapter(String id, Block... blocks) {
        return new Chapter(id, List.of(blocks));
    }

    private static Text text(String key) {
        return new Text(key);
    }

    private static Recipe recipe(String path) {
        return new Recipe(Identifier.fromNamespaceAndPath(Metallurgia.MODID, path));
    }

    private GuideBook() {}
}
