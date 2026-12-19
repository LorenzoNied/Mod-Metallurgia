package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.AccessoryEffect;
import com.metallurgia.forge.CrucibleSize;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.Fusions;
import com.metallurgia.metal.Metal;
import com.metallurgia.metal.OreBase;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDecor;
import com.metallurgia.registry.ModDisplay;
import com.metallurgia.registry.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The contents of the Smith's Manual: chapters made of blocks (heading, text, recipe, picture, diagram).
 * The words live in the language files ("guide.metallurgia.&lt;chapter&gt;.&lt;n&gt;"), so the
 * book follows the player's language. Recipes are referenced by id and drawn from the
 * server's real recipes, so they are always up to date.
 * The manual teaches how to build and work the forge and how each mechanic works, but tells nothing
 * about the materials: each one found gets a blank page for the player's own notes, alloys only get
 * hints, and the recipes of tools, weapons and armor appear while the player works
 * ({@link GuideRecipes}); the ones not known yet are drawn as "???".
 * New features add chapters here (and their text in ModGuideTexts).
 */
public final class GuideBook {
    public sealed interface Block permits Heading, Text, Recipe, Diagram, Image, Showcase, Assembly, Animation, Note, MaterialPage, Progress, Locked,
            Recipes, AlloyHints, FusionRecipes, BenchRecipes, GemRecipes, WingRecipes, Crafts, SmithTitle {}

    /** A smith's note written by hand in the margin: it shows once the player reaches that smith level ("guide.metallurgia.note.&lt;key&gt;"). */
    public record Note(String key, int level) implements Block {}

    /** The page of a material the player found: its picture, where it was found and the player's own notes. */
    public record MaterialPage(Metal metal) implements Block {}

    /** The Smithing Bench recipes of these forged items: the known ones drawn, the others "???". */
    public record Recipes(List<ForgedKind> kinds) implements Block {}


    /** A hint per alloy (once one of its metals is found), its proportions once the player has made it. */
    public record AlloyHints() implements Block {}

    /** The armor and weapons made of cut gems and crystals: every bench recipe whose main part the Lapidary Table cuts. */
    public record GemRecipes() implements Block {}
    /** All the wings in one bench recipe, going through the materials. */
    public record WingRecipes() implements Block {}

    /** The player's crafts and their levels. */
    public record Crafts() implements Block {}
    /** The smith's title (SmithSkill.Rank) from their best craft's level, and the titles still to come. */
    public record SmithTitle() implements Block {}

    /**
     * The fusions, each once the player has found both of its materials (or made it): the mix recipe, the crucible
     * (heat and catalyst) and the 4 armor pieces and 3 weapons it makes. The others are one "???" line.
     */
    public record FusionRecipes() implements Block {}

    /** Bench recipes of items that are not forged kinds (bows, crossbows, arrows), drawn in the usual metals. */
    public record BenchRecipes(List<Supplier<Item>> items) implements Block {}

    /** How much of the manual the player has filled: materials found, chapters open. */
    public record Progress() implements Block {}

    /** A chapter not yet open: what opens it. */
    public record Locked(String chapter) implements Block {}

    /** What opens a chapter: a smith level, or (if set) finding or doing something (a "flag:..." in GuideProgress). */
    public record Unlock(int level, String flag) {
        /** Opened only by the flag (no smith level opens it). */
        public boolean flagOnly() {
            return level >= FLAG_ONLY;
        }
    }

    public static final int FLAG_ONLY = 999;

    public static final Map<String, Unlock> UNLOCKS = Map.ofEntries(
            Map.entry("bellows", new Unlock(2, null)), Map.entry("display", new Unlock(2, null)),
            Map.entry("decor", new Unlock(3, null)), Map.entry("forges", new Unlock(3, null)),
            Map.entry("arrows", new Unlock(3, null)), Map.entry("skills", new Unlock(4, null)),
            // The forging steps open as the player gets there: molds after the first metal melts, recipes after the first cast piece.
            Map.entry("molds", new Unlock(FLAG_ONLY, "flag:melted")), Map.entry("casting", new Unlock(FLAG_ONLY, "flag:melted")),
            Map.entry("parts", new Unlock(FLAG_ONLY, "flag:cast")), Map.entry("assembly", new Unlock(FLAG_ONLY, "flag:cast")), Map.entry("armor_bench", new Unlock(FLAG_ONLY, "flag:cast")), Map.entry("cosmetics", new Unlock(FLAG_ONLY, "flag:cast")), Map.entry("tools", new Unlock(FLAG_ONLY, "flag:cast")),
            Map.entry("weapons", new Unlock(FLAG_ONLY, "flag:cast")), Map.entry("armor", new Unlock(FLAG_ONLY, "flag:cast")),
            Map.entry("gear", new Unlock(FLAG_ONLY, "flag:cast")),
            Map.entry("netherite_forge", new Unlock(FLAG_ONLY, "flag:netherite_scrap")),
            Map.entry("alloys", new Unlock(5, null)), Map.entry("archery", new Unlock(5, null)),
            Map.entry("repair", new Unlock(5, null)), Map.entry("recycling", new Unlock(5, null)),
            Map.entry("chainmail", new Unlock(6, null)),
            Map.entry("sharpening", new Unlock(7, null)), Map.entry("mark", new Unlock(8, null)),
            Map.entry("orders", new Unlock(8, null)), Map.entry("tempering", new Unlock(10, null)),
            Map.entry("gems", new Unlock(10, "flag:gem")),
            Map.entry("damascus", new Unlock(20, null)), Map.entry("runes", new Unlock(20, null)),
            Map.entry("nether_metals", new Unlock(15, "flag:nether")), Map.entry("end_metals", new Unlock(25, "flag:end")),
            Map.entry("legendary", new Unlock(30, "flag:legendary")), Map.entry("fusions", new Unlock(40, "flag:legendary")));

    /** Whether a chapter is open for a player with this smith level and these discoveries. */
    public static boolean unlocked(String chapter, int level, List<String> discovered, boolean creative) {
        Unlock unlock = UNLOCKS.get(chapter);
        return creative || unlock == null || level >= unlock.level() || unlock.flag() != null && discovered.contains(unlock.flag());
    }

    /** A small title inside a chapter; translation key "guide.metallurgia.&lt;key&gt;". */
    public record Heading(String key) implements Block {}

    /** A paragraph; translation key "guide.metallurgia.&lt;key&gt;". Line breaks with \n. */
    public record Text(String key) implements Block {}

    /** A recipe drawn as a crafting grid (3x3 or the 4x4 Metalworking Table) or a furnace. */
    public record Recipe(Identifier id) implements Block {}

    /** A picture from assets/metallurgia/textures/gui/guide/&lt;name&gt;.png (made by tools/GenerateTextures.java). */
    public record Image(String name, int width, int height) implements Block {}

    /** A forged item drawn big (in iron), with its name and "guide.metallurgia.special.&lt;kind&gt;" below. */
    public record Showcase(ForgedKind kind) implements Block {}

    /** The Smithing Bench recipe of a forged item, drawn with the real parts (data/metallurgia/metallurgia/assembly). */
    public record Assembly(ForgedKind kind) implements Block {}

    /**
     * An animated scene: frames textures/gui/guide/&lt;name&gt;_0.png .. _&lt;frames-1&gt;.png (tools/GenerateTextures.java),
     * all width x height, shown one after the other with the caption "guide.metallurgia.&lt;name&gt;.&lt;frame&gt;".
     */
    public record Animation(String name, int frames, int width, int height) implements Block {}

    /** A drawing made by the screen (e.g. the furnace layers). */
    public record Diagram(String type) implements Block {}

    /** A chapter: its icon in the chapter list, and its blocks. */
    public record Chapter(String id, Supplier<ItemStack> icon, List<Block> blocks) {
        public String titleKey() {
            return "guide.metallurgia." + id + ".title";
        }
    }

    /** A part of the table of contents. */
    public record Section(String key, List<String> chapters) {}

    /** The table of contents, in reading order (a chapter that is not listed goes to the last section). */
    public static final List<Section> SECTIONS = List.of(
            new Section("start", List.of("intro", "progress", "ores", "materials", "crushing")),
            new Section("forge", List.of("forge", "heat", "crucible", "forges", "netherite_forge", "bellows", "alloys", "nether_metals", "end_metals", "legendary", "fusions")),
            new Section("anvil", List.of("molds", "casting", "anvil", "tempering", "damascus", "sharpening", "repair")),
            new Section("assembly", List.of("parts", "assembly", "armor_bench", "chainmail", "skill", "crafts", "mark")),
            new Section("items", List.of("tools", "weapons", "armor", "gear", "arrows", "archery", "gems", "cosmetics", "runes", "combat", "skills")),
            new Section("extras", List.of("orders", "decor", "display", "recycling", "all_recipes")),
            // At the end: the story of the first smith, then the reader's own title (the last page).
            new Section("history", List.of("history", "smith_title")));

    /** Which section a chapter (or a material's page, which hangs under Materials) belongs to. */
    public static int sectionOf(String chapter) {
        String id = chapter.startsWith("material:") ? "materials" : chapter;
        for (int s = 0; s < SECTIONS.size(); s++) {
            if (SECTIONS.get(s).chapters().contains(id)) return s;
        }
        return SECTIONS.size() - 1;
    }

    private static List<Chapter> ordered(List<Chapter> chapters) {
        List<Chapter> sorted = new ArrayList<>(chapters);
        sorted.sort(Comparator.comparingInt((Chapter chapter) -> sectionOf(chapter.id()))
                .thenComparingInt(chapter -> SECTIONS.get(sectionOf(chapter.id())).chapters().indexOf(chapter.id())));
        return List.copyOf(sorted);
    }

    public static final List<Chapter> CHAPTERS = ordered(List.of(
            chapter("history", () -> new ItemStack(Items.ANVIL), text("history.1"), text("history.2"), text("history.3"), text("history.4"), text("history.5"), text("history.moral")),
            chapter("intro", () -> ModItems.GUIDE_BOOK.toStack(),
                    text("intro.1"), text("intro.2"), text("intro.3"), recipe("metalworking_table"), text("intro.book"), recipe("guide_book")),
            chapter("progress", () -> new ItemStack(Items.WRITABLE_BOOK), text("progress.1"), new Progress()),
            chapter("ores", () -> new ItemStack(ModBlocks.ORES.get(Metal.COBALT).get(OreBase.DEEPSLATE).get()),
                    text("ores.1"), text("ores.2"), text("ores.3"), text("ores.4"), text("ores.5")),
            // The pages of the materials found come right after this one.
            chapter("materials", () -> new ItemStack(Items.RAW_IRON), text("materials.1"), text("materials.2")),
            chapter("crushing", () -> ModItems.CRUSHER.toStack(), text("crushing.1"), animation("anim_crushing", 4, 98, 77), recipe("crusher"), text("crushing.2")),
            chapter("forge", () -> ModItems.FORGE_HEARTH.toStack(),
                    text("forge.1"), recipe("forge_hearth"), text("forge.2"),
                    text("forge.3"), recipe("coke_from_smelting_coal"), recipe("brasanium_dust"),
                    text("forge.4"), note("forge", 3)),
            chapter("heat", () -> new ItemStack(Items.BLAZE_ROD), text("heat.1"), new Diagram("heat_colors"), text("heat.2"),
                    heading("melting_table.title"), text("melting_table.1"), text("melting_table.2")),
            chapter("crucible", () -> ModItems.CERAMIC_CRUCIBLES.get(CrucibleSize.MEDIUM).toStack(),
                    text("crucible.1"), recipe("small_ceramic_crucible"), recipe("medium_ceramic_crucible"), recipe("large_ceramic_crucible"),
                    recipe("refractory_brick_from_smelting_refractory_clay_ball"), recipe("small_refractory_crucible"),
                    text("crucible.2"), text("crucible.3"), text("crucible.4"), recipe("tongs"), text("crucible.5"),
                    text("crucible.6"), recipe("small_netherite_crucible")),
            chapter("forges", () -> ModItems.FORGE_GRILL.toStack(),
                    heading("forges.build"), new Diagram("forge_build"), text("forges.build.legend"),
                    heading("forges.one"), text("forges.one.text"),
                    heading("forges.bed"), text("forges.bed.text"),
                    heading("forges.grill"), text("forges.grill.text"), recipe("forge_grill"), recipe("forge_pulley"), recipe("forge_crank"),
                    text("forges.grill.heat"), note("forges", 8)),
            chapter("netherite_forge", () -> ModItems.NETHERITE_HEARTH.toStack(),
                    text("forges.netherite"), recipe("netherite_forge_hearth"), new Diagram("netherite_build"), text("forges.netherite.legend")),
            chapter("bellows", () -> ModItems.BELLOWS.toStack(),
                    text("bellows.1"), recipe("tuyere"),
                    text("bellows.2"), recipe("bellows"), text("bellows.mechanical"), recipe("mechanical_bellows")),
            chapter("alloys", () -> ModItems.INGOTS.get(Metal.BRONZE).toStack(),
                    text("alloys.1"), text("alloys.3"), new AlloyHints(), note("alloys", 5), note("alloys.heat", 12)),
            chapter("molds", () -> ModItems.SHAPING_TABLE.toStack(),
                    text("molds.1"), recipe("shaping_table"),
                    text("molds.2"), recipe("refractory_clay_ball"),
                    text("molds.3"), recipe("ceramic_mold_from_firing")),
            chapter("casting", () -> ModItems.CERAMIC_MOLD.toStack(),
                    text("casting.1"), text("casting.2"),
                    text("casting.3"), recipe("tongs"),
                    text("casting.4"), note("casting", 2)),
            chapter("anvil", () -> ModItems.FORGING_ANVIL.toStack(),
                    text("anvil.1"), animation("anim_anvil", 3, 51, 67), recipe("forging_anvil"), recipe("smith_hammer"),
                    text("anvil.2"), text("anvil.5"), text("anvil.3"), text("anvil.4"), text("anvil.skill"), note("anvil", 4), note("anvil.streak", 12)),
            chapter("tempering", () -> new ItemStack(Items.WATER_BUCKET), text("tempering.1"), animation("anim_tempering", 4, 49, 46), text("tempering.2"), note("tempering", 12)),
            chapter("parts", () -> ModItems.LEATHER_GRIP.toStack(),
                    text("parts.1"), recipe("wooden_handle"), recipe("long_shaft"), recipe("leather_grip"), text("parts.2"), text("parts.3")),
            chapter("assembly", () -> ModItems.SMITHING_BENCH.toStack(),
                    text("assembly.1"), text("assembly.2"), text("assembly.skill"), animation("anim_bench", 4, 64, 73), recipe("smithing_bench"),
                    text("assembly.3"), note("assembly", 6)),
            chapter("armor_bench", () -> ModItems.ARMOR_BENCH.toStack(),
                    text("armor_bench.1"), recipe("armor_bench"), text("armor_bench.2"), text("armor_bench.3")),
            chapter("tools", () -> ModItems.FORGED.get(ForgedKind.PICKAXE).toStack(),
                    text("recipes.1"), new Recipes(GuideRecipes.kinds(GuideRecipes.Family.TOOLS))),
            chapter("weapons", () -> ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack(),
                    text("weapons.1"), new Recipes(GuideRecipes.kinds(GuideRecipes.Family.BLADES, GuideRecipes.Family.POLEARMS, GuideRecipes.Family.HEAVY))),
            chapter("armor", () -> ModItems.FORGED.get(ForgedKind.CHESTPLATE).toStack(),
                    text("armor.1"), new Recipes(GuideRecipes.kinds(GuideRecipes.Family.ARMOR, GuideRecipes.Family.MAIL))),
            chapter("gear", () -> ModItems.FORGED.get(ForgedKind.SHIELD).toStack(),
                    text("shields.1"), text("horses.1"), text("horses.2"), new Recipes(GuideRecipes.kinds(GuideRecipes.Family.GEAR))),
            chapter("sharpening", () -> new ItemStack(Items.GRINDSTONE), text("sharpening.1"), animation("anim_sharpening", 3, 59, 53), text("sharpening.2"), text("sharpening.3")),
            chapter("repair", () -> ModItems.NUGGETS.get(Metal.STEEL).toStack(), text("repair.1"), animation("anim_repair", 3, 57, 61), text("repair.2")),
            chapter("skill", () -> ModItems.SMITH_HAMMER.toStack(), text("skill.1"), animation("anim_skill", 3, 63, 63), text("skill.2")),
            chapter("crafts", () -> new ItemStack(Items.GRINDSTONE), text("crafts.1"), new Crafts()),
            chapter("mark", () -> new ItemStack(Items.NAME_TAG), text("mark.1"), animation("anim_masterwork", 3, 49, 53), text("mark.2"), text("mark.variation")),
            chapter("combat", () -> ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack(), text("combat.1"), text("combat.2"), note("combat", 5)),
            chapter("skills", () -> ModItems.FORGED.get(ForgedKind.KATANA).toStack(), text("skills.1"), text("skills.2"), text("skills.3"), text("skills.5"), text("skills.6"), text("skills.7")),
            chapter("arrows", () -> ModItems.FORGED_ARROW.toStack(), text("arrows.1"), animation("anim_arrows", 3, 105, 71), text("arrows.2"), text("arrows.3"),
                    new BenchRecipes(List.of(() -> ModItems.FORGED_ARROW.get()))),
            chapter("archery", () -> ModItems.FORGED_BOW.toStack(), text("archery.1"), animation("anim_archery", 3, 64, 68), recipe("archery_bench"), text("archery.2"),
                    new BenchRecipes(List.of(() -> ModItems.FORGED_BOW.get(), () -> ModItems.FORGED_CROSSBOW.get()))),
            chapter("chainmail", () -> ModItems.FORGED.get(ForgedKind.MAIL_SHIRT).toStack(), text("chainmail.1"),
                    text("chainmail.2")),
            chapter("gems", () -> ModItems.GEMS.get(Metal.RUBY).toStack(), text("gems.0"), text("gems.1"), recipe("lapidary_table"), recipe("chisel"),
                    text("gems.2"), new GemRecipes(), note("gems", 12)),
            chapter("damascus", () -> ModItems.INGOTS.get(Metal.DAMASCUS_STEEL).toStack(), text("damascus.1"), animation("anim_damascus", 4, 54, 56), text("damascus.2"), note("damascus", 22)),
            chapter("runes", () -> new ItemStack(Items.AMETHYST_SHARD), text("runes.1"), animation("anim_runes", 3, 49, 55), text("runes.2"), note("runes", 22)),
            chapter("orders", () -> new ItemStack(Items.EMERALD), text("orders.1"), new Diagram("order"), text("orders.2")),
            chapter("nether_metals", () -> ModItems.INGOTS.get(Metal.MAGMARITE).toStack(),
                    text("nether_metals.1"), text("nether_metals.2"), text("nether_metals.3"), text("nether_metals.4"),
                    heading("nether_metals.items"), text("nether_metals.7"), recipe("magmarite_block"), recipe("magmarite_showcase"),
                    heading("nether_metals.skills"), text("nether_metals.5"), text("nether_metals.6")),
            chapter("end_metals", () -> ModItems.INGOTS.get(Metal.STELLARITE).toStack(),
                    text("end_metals.1"), text("end_metals.dragon"), text("end_metals.2"), text("end_metals.3"), text("end_metals.4"),
                    heading("end_metals.items"), text("end_metals.7"), recipe("stellarite_block"), recipe("stellarite_showcase"),
                    heading("end_metals.skills"), text("end_metals.5"), text("end_metals.6")),
            chapter("legendary", () -> ModItems.INGOTS.get(Metal.SOLARITE).toStack(),
                    text("legendary.1"), animation("anim_legendary", 4, 94, 79), text("legendary.2"), note("legendary", 28),
                    new Recipes(GuideRecipes.kinds(GuideRecipes.Family.FANTASY))),
            chapter("fusions", () -> ModItems.INGOTS.get(Metal.CATACLYSMITE).toStack(),
                    text("fusions.1"), text("fusions.2"), text("fusions.3"), text("fusions.4"), text("fusions.5"), text("fusions.6"), text("fusions.armor"), text("fusions.armor.2"), text("fusions.gear"),
                    text("fusions.mix"), new FusionRecipes()),
            chapter("cosmetics", () -> ModItems.ACCESSORIES.get(AccessoryEffect.ARMOR_CAPE_GOLD).toStack(),
                    text("cosmetics.1"), text("cosmetics.2"), recipe("accessory_armor_hair_cobalt"), recipe("accessory_armor_cape_gold"),
                    text("cosmetics.3"), text("cosmetics.4"), new WingRecipes(),
                    text("cosmetics.fusions"), recipe("accessory_armor_cape_infernite")),
            chapter("decor", () -> ModDecor.ITEMS.get(ModDecor.Kind.LANTERN).get(Metal.COBALT).toStack(),
                                        text("decor.1"), animation("anim_decor", 4, 61, 63), text("decor.2"), text("decor.3"), recipe("cobalt_tapestry"),
                    text("decor.specimens"), recipe("amethyst_specimen"), recipe("amethyst_showcase")),
            chapter("display", () -> ModDisplay.ITEMS.get("oak_katana_rack").toStack(),
                    text("display.1"), animation("anim_display", 5, 72, 72), text("display.2"), text("display.3"), recipe("mannequin"), text("display.4"), recipe("oak_ingot_shelf"),
                    recipe("oak_wall_mount"), recipe("oak_katana_rack"), recipe("oak_armory_rack"), recipe("display_case"), recipe("horizontal_display_case"), recipe("stone_pedestal")),
            chapter("recycling", () -> new ItemStack(Items.IRON_PICKAXE), text("recycling.1")),
            chapter("all_recipes", () -> ModItems.METALWORKING_TABLE.toStack(),
                    text("all_recipes.1"),
                    recipe("metalworking_table"), recipe("shaping_table"), recipe("refractory_clay_ball"), recipe("forge_hearth"),
                    recipe("small_ceramic_crucible"), recipe("medium_ceramic_crucible"), recipe("large_ceramic_crucible"),
                    recipe("small_refractory_crucible"), recipe("medium_refractory_crucible"), recipe("large_refractory_crucible"),
                    recipe("small_netherite_crucible"), recipe("medium_netherite_crucible"), recipe("large_netherite_crucible"),
                    recipe("forge_grill"), recipe("forge_pulley"), recipe("forge_crank"), recipe("tuyere"),
                    recipe("bellows"), recipe("tongs"),
                    recipe("smith_hammer"), recipe("forging_anvil"), recipe("smithing_bench"), recipe("archery_bench"),
                    recipe("crusher"), recipe("lapidary_table"), recipe("chisel"), recipe("brasanium_dust")),
            // The last page of the book: the smith's title.
            chapter("smith_title", () -> new ItemStack(Items.GOLD_INGOT), new SmithTitle(), text("smith_title.1"))
    ));

    /** Every recipe id the book shows (the server sends these when the book opens). */
    public static List<Identifier> recipeIds() {
        List<Identifier> ids = new ArrayList<>();
        for (var entry : ModItems.ACCESSORIES.entrySet()) { // every hair and cape: too many for the pages, but the search finds them
            if (entry.getKey().isDyeableCosmetic()) ids.add(BuiltInRegistries.ITEM.getKey(entry.getValue().get()));
        }
        for (Chapter chapter : CHAPTERS) {
            for (Block block : chapter.blocks()) {
                if (block instanceof Recipe recipe && !ids.contains(recipe.id())) ids.add(recipe.id());
                if (block instanceof FusionRecipes) { // the mix of each fusion (Metalworking Table)
                    for (var fusion : Fusions.all()) {
                        Identifier id = mixRecipe(fusion.result());
                        if (!ids.contains(id)) ids.add(id);
                    }
                }
            }
        }
        return ids;
    }

    private static Chapter chapter(String id, Supplier<ItemStack> icon, Block... blocks) {
        return new Chapter(id, icon, List.of(blocks));
    }

    private static Heading heading(String key) {
        return new Heading(key);
    }

    private static Note note(String key, int level) {
        return new Note(key, level);
    }

    private static Text text(String key) {
        return new Text(key);
    }

    private static Animation animation(String name, int frames, int width, int height) {
        return new Animation(name, frames, width, height);
    }

    /** The Metalworking Table recipe of a fusion's mix. */
    public static Identifier mixRecipe(Metal fusion) {
        return Identifier.fromNamespaceAndPath(Metallurgia.MODID, fusion.id() + "_mix");
    }

    private static Recipe recipe(String path) {
        return new Recipe(Identifier.fromNamespaceAndPath(Metallurgia.MODID, path));
    }

    private GuideBook() {}
}
