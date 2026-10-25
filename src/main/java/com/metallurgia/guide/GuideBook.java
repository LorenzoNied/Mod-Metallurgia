package com.metallurgia.guide;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModItems;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The contents of the Smith's Manual: chapters made of blocks (heading, text, recipe, picture, diagram).
 * The words live in the language files ("guide.metallurgia.&lt;chapter&gt;.&lt;n&gt;"), so the
 * book follows the player's language. Recipes are referenced by id and drawn from the
 * server's real recipes, so they are always up to date.
 * New features add chapters here (and their text in ModGuideTexts).
 */
public final class GuideBook {
    public sealed interface Block permits Heading, Text, Recipe, Diagram, Image, Showcase, Assembly, Animation, Note, MaterialPage, Progress, Locked {}

    /** A smith's note written by hand in the margin: it shows once the player reaches that smith level ("guide.metallurgia.note.&lt;key&gt;"). */
    public record Note(String key, int level) implements Block {}

    /** Everything the manual knows about a material the player found (built by the screen). */
    public record MaterialPage(Metal metal) implements Block {}

    /** How much of the manual the player has filled: materials found, chapters open. */
    public record Progress() implements Block {}

    /** A chapter not yet open: what opens it. */
    public record Locked(String chapter) implements Block {}

    /** What opens a chapter: a smith level, or (if set) finding something (a "flag:..." in GuideProgress). */
    public record Unlock(int level, String flag) {}

    public static final java.util.Map<String, Unlock> UNLOCKS = java.util.Map.ofEntries(
            java.util.Map.entry("bellows", new Unlock(2, null)), java.util.Map.entry("display", new Unlock(2, null)),
            java.util.Map.entry("decor", new Unlock(3, null)), java.util.Map.entry("furnaces", new Unlock(3, null)),
            java.util.Map.entry("levels", new Unlock(3, null)), java.util.Map.entry("arrows", new Unlock(3, null)),
            java.util.Map.entry("slag", new Unlock(4, null)), java.util.Map.entry("armor", new Unlock(4, null)),
            java.util.Map.entry("shields", new Unlock(4, null)), java.util.Map.entry("skills", new Unlock(4, null)),
            java.util.Map.entry("alloys", new Unlock(5, null)), java.util.Map.entry("archery", new Unlock(5, null)),
            java.util.Map.entry("repair", new Unlock(5, null)), java.util.Map.entry("recycling", new Unlock(5, null)),
            java.util.Map.entry("chimney", new Unlock(6, null)), java.util.Map.entry("chainmail", new Unlock(6, null)),
            java.util.Map.entry("horses", new Unlock(6, null)), java.util.Map.entry("mechanism", new Unlock(6, "flag:mechanism")),
            java.util.Map.entry("sharpening", new Unlock(7, null)), java.util.Map.entry("mark", new Unlock(8, null)),
            java.util.Map.entry("orders", new Unlock(8, null)), java.util.Map.entry("tempering", new Unlock(10, null)),
            java.util.Map.entry("gems", new Unlock(10, "flag:gem")), java.util.Map.entry("heavy", new Unlock(12, null)),
            java.util.Map.entry("damascus", new Unlock(20, null)), java.util.Map.entry("runes", new Unlock(20, null)),
            java.util.Map.entry("legendary", new Unlock(30, "flag:legendary")), java.util.Map.entry("accessories", new Unlock(30, "flag:legendary")));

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

    public static final List<Chapter> CHAPTERS = List.of(
            chapter("intro", () -> ModItems.GUIDE_BOOK.toStack(),
                    text("intro.1"), text("intro.2"), text("intro.3"), recipe("metalworking_table")),
            chapter("progress", () -> new ItemStack(Items.WRITABLE_BOOK), text("progress.1"), new Progress()),
            chapter("metals", () -> ModItems.RAW.get(Metal.TIN).toStack(), text("metals.1"), text("metals.2"), text("metals.3"), text("metals.4"), text("metals.5")),
            chapter("pickaxes", () -> ModItems.FORGED.get(ForgedKind.PICKAXE).toStack(), text("pickaxes.1"), text("pickaxes.2"), text("pickaxes.3")),
            chapter("crushing", () -> ModItems.CRUSHER.toStack(), text("crushing.1"), animation("anim_crushing", 4, 98, 77), recipe("crusher"), text("crushing.2")),
            chapter("melting_table", () -> ModItems.INGOTS.get(Metal.COBALT).toStack(), text("melting_table.1"), text("melting_table.2")),
            chapter("molten", () -> new ItemStack(Items.LAVA_BUCKET), text("molten.1"), text("molten.2")),
            chapter("molds", () -> ModItems.SHAPING_TABLE.toStack(),
                    text("molds.1"), recipe("shaping_table"),
                    text("molds.2"), recipe("refractory_clay_ball"),
                    text("molds.3"), recipe("ceramic_mold_from_firing")),
            chapter("furnace", () -> ModItems.FURNACE_CONTROLLER.toStack(),
                    image("furnace_built", 74, 61), text("furnace.0"),
                    text("furnace.1"), new Diagram("brick_chain"),
                    text("furnace.1a"), recipe("furnace_clay"),
                    text("furnace.1b"), recipe("furnace_brick_from_smelting_furnace_clay"),
                    text("furnace.1c"), recipe("furnace_bricks"),
                    text("furnace.1d"), recipe("furnace_controller"), recipe("firebox"),
                    text("furnace.2"), animation("anim_furnace_build", 4, 76, 78), new Diagram("furnace"),
                    text("furnace.3"), recipe("coke_from_smelting_coal"), recipe("brasanium_dust"),
                    text("furnace.4"), text("furnace.5"), note("furnace", 3),
                    image("furnace_slab", 74, 67), text("furnace.slab"), recipe("heating_slab")),
            chapter("furnaces", () -> ModItems.ASTRAL_BRICKS.toStack(),
                    text("furnaces.intro"),
                    heading("furnaces.l1"), image("furnace_level_1", 74, 61), text("furnaces.l1.text"), recipe("furnace_bricks"),
                    heading("furnaces.l2"), image("furnace_level_2", 74, 61), text("furnaces.l2.text"), vanillaRecipe("bricks"),
                    heading("furnaces.l3"), image("furnace_level_3", 74, 61), text("furnaces.l3.text"),
                    recipe("refractory_brick_from_smelting_refractory_clay_ball"), recipe("refractory_bricks"),
                    heading("furnaces.l4"), image("furnace_level_4", 74, 61), text("furnaces.l4.text"), recipe("nether_basalt_bricks"),
                    heading("furnaces.l5"), image("furnace_level_5", 74, 61), text("furnaces.l5.text"), recipe("astral_brick"), recipe("astral_bricks"), note("furnaces", 8)),
            chapter("casting", () -> ModItems.FAUCET.toStack(),
                    text("casting.1"), recipe("faucet"),
                    text("casting.2"), animation("anim_casting", 4, 76, 64),
                    text("casting.3"), recipe("tongs"),
                    text("casting.4"), note("casting", 2)),
            chapter("slag", () -> ModItems.SKIMMER.toStack(), text("slag.1"), animation("anim_slag", 3, 76, 64), text("slag.2"), recipe("skimmer"), recipe("slag_bricks"), note("slag", 6)),
            chapter("bellows", () -> ModItems.BLOWER.toStack(),
                    text("bellows.1"), recipe("blower"),
                    text("bellows.2"), recipe("bellows"), recipe("mechanical_bellows")),
            chapter("mechanism", () -> ModItems.KINETIC.get(com.metallurgia.kinetic.KineticBlock.Kind.WATER_WHEEL).toStack(),
                    text("mechanism.1"), recipe("water_wheel"), recipe("windmill"), text("mechanism.2"), recipe("shaft"), recipe("cogwheel"), recipe("large_cogwheel"),
                    recipe("gearbox"), text("mechanism.3"), recipe("clutch"), text("mechanism.4"), text("mechanism.5"), recipe("mechanical_hammer"), note("mechanism", 8)),
            chapter("alloys", () -> ModItems.INGOTS.get(Metal.BRONZE).toStack(),
                    text("alloys.1"), recipe("coal_dust_from_coal"),
                    text("alloys.2"), text("alloys.3"), note("alloys", 5), note("alloys.heat", 12)),
            chapter("levels", () -> ModItems.REFRACTORY_BRICKS.toStack(),
                    text("levels.1"), image("furnace_5x5", 82, 65),
                    text("levels.2"), text("levels.3")),
            chapter("chimney", () -> ModItems.CHIMNEY.toStack(), text("chimney.1"), animation("anim_chimney", 3, 64, 93), recipe("chimney"), text("chimney.2")),
            chapter("anvil", () -> ModItems.FORGING_ANVIL.toStack(),
                    text("anvil.1"), animation("anim_anvil", 3, 51, 67), recipe("forging_anvil"), recipe("smith_hammer"),
                    text("anvil.2"), text("anvil.3"), image("furnace_slab", 74, 67), text("anvil.4"), note("anvil", 4), note("anvil.streak", 12)),
            chapter("tempering", () -> new ItemStack(Items.WATER_BUCKET), text("tempering.1"), animation("anim_tempering", 4, 49, 46), text("tempering.2"), note("tempering", 12)),
            chapter("assembly", () -> ModItems.SMITHING_BENCH.toStack(),
                    text("assembly.1"), text("assembly.2"), animation("anim_bench", 4, 64, 73), recipe("smithing_bench"),
                    assembly(ForgedKind.PICKAXE), assembly(ForgedKind.AXE), assembly(ForgedKind.SHOVEL), assembly(ForgedKind.HOE),
                    assembly(ForgedKind.HAMMER), assembly(ForgedKind.TONGS),
                    text("assembly.3"), note("assembly", 6)),
            chapter("skill", () -> ModItems.SMITH_HAMMER.toStack(), text("skill.1"), animation("anim_skill", 3, 63, 63), text("skill.2")),
            chapter("mark", () -> new ItemStack(Items.NAME_TAG), text("mark.1"), animation("anim_masterwork", 3, 49, 53), text("mark.2")),
            chapter("weapons", () -> ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack(),
                    gallery(ForgedKind.Category.WEAPON, text("weapons.1"), text("weapons.2"))),
            chapter("armor", () -> ModItems.FORGED.get(ForgedKind.CHESTPLATE).toStack(),
                    gallery(ForgedKind.Category.ARMOR, text("armor.1"), text("armor.2"))),
            chapter("arrows", () -> ModItems.FORGED_ARROW.toStack(), text("arrows.1"), animation("anim_arrows", 3, 105, 71), text("arrows.2")),
            chapter("chainmail", () -> ModItems.FORGED.get(ForgedKind.MAIL_SHIRT).toStack(), text("chainmail.1"), animation("anim_chainmail", 3, 72, 66), recipe("drawplate"),
                    text("chainmail.2"), assembly(ForgedKind.MAIL_COIF), assembly(ForgedKind.MAIL_SHIRT), assembly(ForgedKind.MAIL_LEGGINGS), assembly(ForgedKind.MAIL_BOOTS)),
            chapter("archery", () -> ModItems.FORGED_BOW.toStack(), text("archery.1"), animation("anim_archery", 3, 64, 68), recipe("archery_bench"), text("archery.2")),
            chapter("combat", () -> ModItems.FORGED.get(ForgedKind.LONGSWORD).toStack(), text("combat.1"), text("combat.2"), text("combat.3"), text("combat.4"), text("combat.5"), note("combat", 5), note("combat.parry", 15)),
            chapter("skills", () -> ModItems.FORGED.get(ForgedKind.KATANA).toStack(), text("skills.1"), text("skills.2"), text("skills.3"), text("skills.4"), text("skills.5")),
            chapter("heavy", () -> ModItems.FORGED.get(ForgedKind.ANCHOR).toStack(), text("heavy.1"), assembly(ForgedKind.ANCHOR),
                    assembly(ForgedKind.THUNDER_HAMMER), assembly(ForgedKind.THROWING_AXE), text("heavy.2")),
            chapter("gems", () -> ModItems.GEMS.get(com.metallurgia.metal.Metal.RUBY).toStack(), text("gems.1"), recipe("lapidary_table"), recipe("chisel"),
                    text("gems.2"), text("gems.3"), text("gems.4"), text("gems.5"), note("gems", 12)),
            chapter("accessories", () -> ModItems.ACCESSORIES.get(com.metallurgia.accessory.AccessoryEffect.ORBITING_SWORDS).toStack(), accessoryPages()),
            chapter("shields", () -> ModItems.FORGED.get(ForgedKind.SHIELD).toStack(),
                    text("shields.1"), new Showcase(ForgedKind.SHIELD), assembly(ForgedKind.SHIELD)),
            chapter("horses", () -> ModItems.FORGED.get(ForgedKind.HORSESHOES).toStack(),
                    text("horses.1"), new Showcase(ForgedKind.HORSE_ARMOR), assembly(ForgedKind.HORSE_ARMOR),
                    text("horses.2"), new Showcase(ForgedKind.HORSESHOES), assembly(ForgedKind.HORSESHOES)),
            chapter("repair", () -> ModItems.NUGGETS.get(Metal.STEEL).toStack(), text("repair.1"), animation("anim_repair", 3, 57, 61), text("repair.2")),
            chapter("sharpening", () -> new ItemStack(Items.GRINDSTONE), text("sharpening.1"), animation("anim_sharpening", 3, 59, 53), text("sharpening.2")),
            chapter("damascus", () -> ModItems.INGOTS.get(Metal.DAMASCUS_STEEL).toStack(), text("damascus.1"), animation("anim_damascus", 4, 54, 56), text("damascus.2"), note("damascus", 22)),
            chapter("runes", () -> new ItemStack(Items.AMETHYST_SHARD), text("runes.1"), animation("anim_runes", 3, 49, 55), text("runes.2"), note("runes", 22)),
            chapter("orders", () -> new ItemStack(Items.EMERALD), text("orders.1"), new Diagram("order"), text("orders.2")),
            chapter("decor", () -> com.metallurgia.registry.ModDecor.ITEMS.get(com.metallurgia.registry.ModDecor.Kind.LANTERN).get(Metal.COBALT).toStack(),
                                        text("decor.1"), animation("anim_decor", 4, 61, 63), text("decor.2"), text("decor.3"), recipe("cobalt_tapestry")),
            chapter("legendary", () -> ModItems.INGOTS.get(Metal.SOLARITE).toStack(),
                    text("legendary.1"), animation("anim_legendary", 4, 94, 79), text("legendary.2"), note("legendary", 28),
                    heading("legendary.elements"), text("legendary.3"),
                    heading("legendary.alloys"), text("legendary.4"),
                    heading("legendary.feelings"), text("legendary.5"),
                    heading("legendary.items"), text("legendary.6"),
                    new Showcase(ForgedKind.WINGS), new Assembly(ForgedKind.WINGS),
                    new Showcase(ForgedKind.CROWN), new Assembly(ForgedKind.CROWN),
                    new Showcase(ForgedKind.SCEPTER), new Assembly(ForgedKind.SCEPTER),
                    new Showcase(ForgedKind.HALO), new Assembly(ForgedKind.HALO),
                    new Showcase(ForgedKind.HORNS), new Assembly(ForgedKind.HORNS)),
            chapter("display", () -> com.metallurgia.registry.ModDisplay.ITEMS.get("oak_katana_rack").toStack(),
                    text("display.1"), animation("anim_display", 5, 72, 72), text("display.2"), text("display.3"), recipe("mannequin"), text("display.4"), recipe("oak_ingot_shelf"),
                    recipe("oak_wall_mount"), recipe("oak_katana_rack"), recipe("oak_armory_rack"), recipe("display_case"), recipe("stone_pedestal")),
            chapter("recycling", () -> new ItemStack(Items.IRON_PICKAXE), text("recycling.1")),
            chapter("all_recipes", () -> ModItems.METALWORKING_TABLE.toStack(),
                    text("all_recipes.1"),
                    recipe("metalworking_table"), recipe("shaping_table"), recipe("refractory_clay_ball"), recipe("furnace_clay"),
                    recipe("furnace_bricks"), recipe("furnace_controller"), recipe("firebox"), recipe("chimney"), recipe("refractory_bricks"),
                    recipe("nether_basalt_bricks"), recipe("astral_brick"), recipe("astral_bricks"), recipe("bellows"),
                    recipe("mechanical_bellows"), recipe("blower"), recipe("heating_slab"), recipe("faucet"), recipe("tongs"),
                    recipe("smith_hammer"), recipe("forging_anvil"), recipe("smithing_bench"), recipe("coal_dust_from_coal"),
                    recipe("coal_dust_from_charcoal"), recipe("brasanium_dust"))
    );

    /** Every recipe id the book shows (the server sends these when the book opens). */
    public static List<Identifier> recipeIds() {
        List<Identifier> ids = new ArrayList<>();
        for (Chapter chapter : CHAPTERS) {
            for (Block block : chapter.blocks()) {
                if (block instanceof Recipe recipe && !ids.contains(recipe.id())) ids.add(recipe.id());
            }
        }
        return ids;
    }

    /** Intro texts, then each forged item of a category: shown big, then its assembly recipe. */
    private static Block[] gallery(ForgedKind.Category category, Block... intro) {
        List<Block> blocks = new ArrayList<>(List.of(intro));
        for (ForgedKind kind : ForgedKind.values()) {
            if (kind.category != category) continue;
            if (kind.isFantasy()) continue; // shown in the legendary metals chapter
            blocks.add(new Showcase(kind));
            blocks.add(new Assembly(kind));
        }
        return blocks.toArray(new Block[0]);
    }

    private static Assembly assembly(ForgedKind kind) {
        return new Assembly(kind);
    }

    private static Chapter chapter(String id, Supplier<ItemStack> icon, Block... blocks) {
        return new Chapter(id, icon, List.of(blocks));
    }

    private static Heading heading(String key) {
        return new Heading(key);
    }

    /** The accessories chapter: how they work, then one text per effect. */
    private static Block[] accessoryPages() {
        List<Block> blocks = new java.util.ArrayList<>(List.of(text("accessories.1"), text("accessories.2")));
        for (var effect : com.metallurgia.accessory.AccessoryEffect.values()) blocks.add(text("accessories.effect." + effect.id));
        return blocks.toArray(new Block[0]);
    }

    private static Note note(String key, int level) {
        return new Note(key, level);
    }

    private static Text text(String key) {
        return new Text(key);
    }

    private static Image image(String name, int width, int height) {
        return new Image(name, width, height);
    }

    private static Animation animation(String name, int frames, int width, int height) {
        return new Animation(name, frames, width, height);
    }

    private static Recipe recipe(String path) {
        return new Recipe(Identifier.fromNamespaceAndPath(Metallurgia.MODID, path));
    }

    private static Recipe vanillaRecipe(String path) {
        return new Recipe(Identifier.withDefaultNamespace(path));
    }

    private GuideBook() {}
}
