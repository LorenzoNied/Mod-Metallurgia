package com.metallurgia.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.metallurgia.Metallurgia;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.metal.Metal;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.datagen.ModAlloys;
import com.metallurgia.furnace.Alloy;
import com.metallurgia.guide.GuideBook;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.skill.Signatures;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.registry.ModItems;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.Nullable;

/**
 * The Smith's Manual: a big open book (about 85% of the screen).
 * - Left: the chapter list with an icon per chapter (click to jump; the current one is marked).
 * - Right: two parchment pages side by side. Chapters flow over the pages; every chapter starts
 *   on a new page. Text is wrapped to the page width; recipes, pictures and diagrams are centered,
 *   and pictures are drawn as big as the page allows.
 * - Turn pages with the arrows at the bottom, the mouse wheel or the left/right keys.
 * The manual grows with the player: chapters above their smith level show "???" and what opens
 * them, the smith's notes appear with the level, every material they found gets a page of its own,
 * and what appeared since they last looked is marked "NEW" (creative: everything is open).
 */
public class GuideScreen extends Screen {
    // Colors: leather cover, parchment, ink.
    private static final int COVER = 0xFF4A2E1A, COVER_EDGE = 0xFF2A180C, COVER_LIGHT = 0xFF6B4528;
    private static final int PAGE = 0xFFF4E8CC, PAGE_SHADE = 0xFFE2D2AE, INK = 0xFF3B2A1A, TITLE = 0xFF8A2A10, HEADING = 0xFF6A3A12;
    private static final int SIDEBAR_W = 132, MARGIN = 10, PAD = 12, FOOTER = 22, LINE = 11, ROW = 20;

    /** Something placed on a page at a vertical offset (relative to the page's text area). */
    private sealed interface Element permits Title, TextLine, HeadingLine, RecipeElement, DiagramElement, ImageElement, ShowcaseElement, AssemblyElement, AnimationElement, GridElement, GearElement {}
    private record Title(Component text, int y) implements Element {}
    private record TextLine(FormattedCharSequence text, int y) implements Element {}
    private record HeadingLine(Component text, int y) implements Element {}
    private record RecipeElement(RecipeDisplay display, int y) implements Element {}
    private record DiagramElement(String type, int y) implements Element {}
    private record ImageElement(GuideBook.Image image, int scale, int y) implements Element {}
    /** A forged item in several metals (shown one after the other). */
    private record ShowcaseElement(List<ItemStack> stacks, ForgedKind kind, int y) implements Element {}
    /** A Smithing Bench recipe in several metals: the parts and the result of each, shown one after the other. */
    private record AssemblyElement(List<List<Cell>> variants, List<ItemStack> results, int y) implements Element {}
    private record AnimationElement(GuideBook.Animation animation, int scale, int y) implements Element {}
    /** Icons in rows (the materials of the progress page; the ones not found yet are drawn as "?"). */
    private record GridElement(List<ItemStack> icons, List<Boolean> found, int y) implements Element {}
    /** The forged items of one material: a big one that changes, and all of them small below it. */
    private record GearElement(List<ItemStack> stacks, int y) implements Element {}
    /** A chapter as this player sees it: open or locked, and the key it is saved under once read (null: never "NEW"). */
    private record Shown(String id, Component title, ItemStack icon, List<GuideBook.Block> blocks, boolean locked, boolean material, @Nullable String seenKey) {}
    /** One grid cell of an assembly: a real part (stack) or an ingredient that may cycle (display), and how many. */
    private record Cell(@Nullable ItemStack stack, @Nullable SlotDisplay display, int count) {}

    /** Metals the showcases and assembly recipes cycle through (a new one every METAL_MILLIS ms). */
    private static final List<Metal> SHOWN_METALS = List.of(Metal.IRON, Metal.BRONZE, Metal.STEEL, Metal.MITHRIL, Metal.COBALT,
            Metal.DAMASCUS_STEEL, Metal.ADAMANTITE, Metal.ASTRALIUM);
    private static final long METAL_MILLIS = 1600, FRAME_MILLIS = 1300;
    /** What each material page shows in its gear showcase (fantasy pieces only for legendary metals). */
    private static final List<ForgedKind> GEAR = List.of(ForgedKind.PICKAXE, ForgedKind.AXE, ForgedKind.SHOVEL, ForgedKind.LONGSWORD, ForgedKind.KATANA,
            ForgedKind.GREATSWORD, ForgedKind.WARHAMMER, ForgedKind.ANCHOR, ForgedKind.HELMET, ForgedKind.CHESTPLATE, ForgedKind.LEGGINGS, ForgedKind.BOOTS,
            ForgedKind.SHIELD, ForgedKind.WINGS, ForgedKind.CROWN, ForgedKind.SCEPTER);
    /** A piece can be worked above this fraction of its melting point (the default of the server setting). */
    private static final double WORK_FRACTION = 0.6;
    private static final int NOTE_COLOR = 0x2A4A8A, LOCKED_COLOR = 0x7A6A58, LINK_COLOR = 0x6A3A12;

    private final Map<Identifier, RecipeDisplay> recipes = new HashMap<>();
    private final List<List<Element>> pages = new ArrayList<>();
    private final List<Integer> chapterStart = new ArrayList<>();
    private int spread; // index of the left page shown (always even)
    private int sidebarScroll; // first chapter shown in the list
    // Book geometry, computed in init().
    private int bookX, bookY, bookW, bookH, pageW, pageH, leftPageX, rightPageX, pageY;
    private @Nullable ItemStack hovered;
    // What this player has unlocked (from the server).
    private final int level;
    private final boolean creative;
    private final List<String> discovered;
    private final Set<String> seen;
    private final Map<String, OpenGuidePayload.Material> materials = new HashMap<>();
    private final List<Shown> shown = new ArrayList<>();

    public GuideScreen(OpenGuidePayload payload) {
        super(Component.translatable("item.metallurgia.guide_book"));
        payload.recipes().forEach(e -> recipes.put(e.id(), e.display()));
        level = payload.level();
        creative = payload.creative();
        discovered = payload.discovered();
        seen = new HashSet<>(payload.seen());
        payload.materials().forEach(m -> materials.put(m.id(), m));
        buildChapters();
    }

    /** The chapters this player sees: locked ones as "???", and a page per material found right after "Metals". */
    private void buildChapters() {
        for (GuideBook.Chapter chapter : GuideBook.CHAPTERS) {
            if (!GuideBook.unlocked(chapter.id(), level, discovered, creative)) {
                shown.add(new Shown(chapter.id(), Component.translatable("guide.metallurgia.locked.title"), new ItemStack(Items.BOOK),
                        List.of(new GuideBook.Locked(chapter.id())), true, false, null));
                continue;
            }
            long notes = chapter.blocks().stream().filter(b -> b instanceof GuideBook.Note n && noteVisible(n)).count();
            // Only what appeared later is "NEW": chapters opened by a level or a discovery, and chapters with new notes.
            String key = GuideBook.UNLOCKS.containsKey(chapter.id()) || notes > 0 ? chapter.id() + "#" + notes : null;
            shown.add(new Shown(chapter.id(), Component.translatable(chapter.titleKey()), chapter.icon().get(), chapter.blocks(), false, false, key));
            if (chapter.id().equals("metals")) {
                for (Metal metal : Metal.values()) {
                    if (metal.kind() == Metal.Kind.ADDITIVE || !creative && !discovered.contains(metal.id())) continue;
                    shown.add(new Shown("material:" + metal.id(), Component.translatable("metal.metallurgia." + metal.id()), materialIcon(metal),
                            List.of(new GuideBook.MaterialPage(metal)), false, true, "m:" + metal.id()));
                }
            }
        }
    }

    /** "??? (level 7)" for the chapter list. */
    private static String lockedShort(String chapter) {
        GuideBook.Unlock unlock = GuideBook.UNLOCKS.get(chapter);
        return unlock == null ? "???" : Component.translatable("guide.metallurgia.locked.short", unlock.level()).getString();
    }

    private boolean noteVisible(GuideBook.Note note) {
        return creative || level >= note.level();
    }

    private boolean isNew(Shown chapter) {
        return !creative && chapter.seenKey() != null && !seen.contains(chapter.seenKey());
    }

    /** Marks a chapter on the open pages as read (tells the server once). */
    private void markSeen(int index) {
        if (index < 0 || index >= shown.size()) return;
        Shown chapter = shown.get(index);
        if (!isNew(chapter)) return;
        seen.add(chapter.seenKey());
        if (ClientPlayNetworking.canSend(GuideProgress.SeenPayload.TYPE)) ClientPlayNetworking.send(new GuideProgress.SeenPayload(chapter.seenKey()));
    }

    /** The ingot, gem or (for vanilla metals) the Minecraft item of a material. */
    private static ItemStack materialIcon(Metal metal) {
        if (ModItems.INGOTS.get(metal) != null) return ModItems.INGOTS.get(metal).toStack();
        if (ModItems.GEMS.get(metal) != null) return ModItems.GEMS.get(metal).toStack();
        return new ItemStack(switch (metal) {
            case IRON -> Items.IRON_INGOT;
            case GOLD -> Items.GOLD_INGOT;
            case COPPER -> Items.COPPER_INGOT;
            case EMERALD -> Items.EMERALD;
            case AMETHYST -> Items.AMETHYST_SHARD;
            case QUARTZ -> Items.QUARTZ;
            default -> ModItems.RAW.get(metal) != null ? ModItems.RAW.get(metal).get() : Items.BOOK;
        });
    }

    @Override
    protected void init() {
        bookW = Math.min(width - 16, Math.max(420, (int) (width * 0.85)));
        bookH = Math.min(height - 12, Math.max(220, (int) (height * 0.88)));
        bookX = (width - bookW) / 2;
        bookY = (height - bookH) / 2;
        int pagesX = bookX + SIDEBAR_W + MARGIN;
        pageW = (bookW - SIDEBAR_W - MARGIN * 3) / 2;
        pageH = bookH - MARGIN * 2 - FOOTER;
        leftPageX = pagesX;
        rightPageX = pagesX + pageW + MARGIN;
        pageY = bookY + MARGIN;
        layoutPages();
        spread = Math.min(spread, Math.max(0, (pages.size() - 1) & ~1));
    }

    private int textW() {
        return pageW - PAD * 2;
    }

    private int textH() {
        return pageH - PAD * 2;
    }

    // ---- layout ----

    private void layoutPages() {
        pages.clear();
        chapterStart.clear();
        for (Shown chapter : shown) {
            Layout layout = new Layout();
            chapterStart.add(pages.size() - 1);
            layout.place(18, y -> new Title(chapter.title(), y));
            layout.y += 6;
            List<GuideBook.Block> blocks = chapter.blocks();
            for (int b = 0; b < blocks.size(); b++) {
                GuideBook.Block block = blocks.get(b);
                if (block instanceof GuideBook.Text text && b + 1 < blocks.size() && !(blocks.get(b + 1) instanceof GuideBook.Text)) {
                    int together = textHeight(text) + blockHeight(blocks.get(b + 1));
                    // (not when the page holds only the chapter title: the title stays with its first text)
                    if (layout.hasContent() && layout.y + together > textH() && together <= textH()) layout.newPage();
                }
                switch (block) {
                    case GuideBook.Heading heading -> {
                        layout.y += 4;
                        layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("guide.metallurgia." + heading.key()), y));
                    }
                    case GuideBook.Text text -> {
                        int th = textHeight(text);
                        if (layout.hasContent() && layout.y + th > textH() && th <= textH()) layout.newPage();
                        for (String paragraph : Component.translatable("guide.metallurgia." + text.key()).getString().split("\n")) {
                            layout.text(Component.literal(paragraph));
                            layout.y += 2;
                        }
                        layout.y += 5;
                    }
                    case GuideBook.Recipe recipe -> {
                        RecipeDisplay display = recipes.get(recipe.id());
                        if (display != null) layout.place(recipeHeight(display) + 8, y -> new RecipeElement(display, y));
                    }
                    case GuideBook.Diagram diagram -> layout.place(diagram.type().equals("brick_chain") ? 34 : diagram.type().equals("order") ? 44 : 136,
                            y -> new DiagramElement(diagram.type(), y));
                    case GuideBook.Image image -> {
                        int scale = Math.max(1, Math.min(3, Math.min(textW() / image.width(), (textH() - 20) / image.height())));
                        layout.place(image.height() * scale + 8, y -> new ImageElement(image, scale, y));
                    }
                    case GuideBook.Showcase showcase -> {
                        List<ItemStack> stacks = forgedVariants(showcase.kind());
                        if (!stacks.isEmpty()) layout.place(76, y -> new ShowcaseElement(stacks, showcase.kind(), y));
                    }
                    case GuideBook.Animation animation -> {
                        int scale = Math.max(1, Math.min(3, Math.min(textW() / animation.width(), (textH() - 50) / animation.height())));
                        layout.place(animation.height() * scale + 8 + 3 * LINE + 8, y -> new AnimationElement(animation, scale, y));
                    }
                    case GuideBook.Assembly assembly -> {
                        List<List<Cell>> variants = new ArrayList<>();
                        List<ItemStack> results = forgedVariants(assembly.kind());
                        for (Metal metal : shownMetals()) variants.add(assemblyCells(assembly.kind(), metal));
                        if (!variants.isEmpty() && !variants.get(0).isEmpty() && results.size() == variants.size()) {
                            layout.place(3 * 18 + 12, y -> new AssemblyElement(variants, results, y));
                        }
                    }
                    case GuideBook.Note note -> {
                        if (noteVisible(note)) {
                            layout.y += 2;
                            layout.text(noteText(note.level(), Component.translatable("guide.metallurgia.note." + note.key())));
                            layout.y += 5;
                        }
                    }
                    case GuideBook.Locked locked -> layoutLocked(layout, locked.chapter());
                    case GuideBook.Progress progress -> layoutProgress(layout);
                    case GuideBook.MaterialPage page -> layoutMaterial(layout, page.metal());
                }
            }
        }
    }

    /** A smith's note: blue italic, with the level it came at. */
    private static Component noteText(int noteLevel, Component text) {
        return Component.translatable("guide.metallurgia.note.label", noteLevel).append(text).withColor(NOTE_COLOR).withStyle(ChatFormatting.ITALIC);
    }

    /** A locked chapter: a blank page, and the level or discovery that opens it. */
    private void layoutLocked(Layout layout, String chapter) {
        layout.text(Component.translatable("guide.metallurgia.locked.text").withColor(LOCKED_COLOR).withStyle(ChatFormatting.ITALIC));
        layout.y += 6;
        GuideBook.Unlock unlock = GuideBook.UNLOCKS.get(chapter);
        if (unlock == null) return;
        layout.text(Component.literal("» ").append(Component.translatable("guide.metallurgia.locked.level", unlock.level())).withColor(LINK_COLOR));
        if (unlock.flag() != null) {
            layout.y += 2;
            layout.text(Component.literal("» ").append(Component.translatable("guide.metallurgia.locked." + unlock.flag().replace(':', '.'))).withColor(LINK_COLOR));
        }
    }

    /** Smith level, materials and chapters found, what the next level opens, and every material as an icon. */
    private void layoutProgress(Layout layout) {
        List<Metal> all = java.util.Arrays.stream(Metal.values()).filter(m -> m.kind() != Metal.Kind.ADDITIVE).toList();
        long found = all.stream().filter(m -> creative || discovered.contains(m.id())).count();
        long open = shown.stream().filter(c -> !c.material() && !c.locked()).count();
        long chapters = shown.stream().filter(c -> !c.material()).count();
        Component levelLine = Component.translatable("guide.metallurgia.progress.level", creative ? "∞" : String.valueOf(level));
        layout.place(LINE + 4, y -> new HeadingLine(levelLine, y));
        layout.text(Component.translatable("guide.metallurgia.progress.materials", found, all.size()));
        layout.text(Component.translatable("guide.metallurgia.progress.chapters", open, chapters));
        // The next level that opens something, and what.
        int next = GuideBook.UNLOCKS.values().stream().mapToInt(GuideBook.Unlock::level).filter(l -> l > level).min().orElse(-1);
        if (!creative && next > 0) {
            String names = GuideBook.UNLOCKS.entrySet().stream().filter(e -> e.getValue().level() == next)
                    .map(e -> Component.translatable("guide.metallurgia." + e.getKey() + ".title").getString()).sorted()
                    .collect(java.util.stream.Collectors.joining(", "));
            layout.y += 3;
            layout.text(Component.translatable("guide.metallurgia.progress.next", next, names).withColor(NOTE_COLOR).withStyle(ChatFormatting.ITALIC));
        }
        layout.y += 6;
        int perRow = Math.max(1, textW() / 18);
        List<ItemStack> icons = all.stream().map(GuideScreen::materialIcon).toList();
        List<Boolean> flags = all.stream().map(m -> creative || discovered.contains(m.id())).toList();
        for (int start = 0; start < icons.size(); start += perRow * 4) {
            int end = Math.min(icons.size(), start + perRow * 4);
            int rows = (end - start + perRow - 1) / perRow;
            List<ItemStack> part = icons.subList(start, end);
            List<Boolean> partFound = flags.subList(start, end);
            layout.place(rows * 18 + 4, y -> new GridElement(part, partFound, y));
        }
    }

    /** A material's page: what it is, where to find it, how hot it melts, its element and powers, the alloys it makes, and its gear. */
    private void layoutMaterial(Layout layout, Metal metal) {
        String kind = metal.isGem() ? metal.isLegendary() ? "crystal" : "gem"
                : metal.isLegendary() ? "legendary" : switch (metal.kind()) {
                    case ALLOY -> "alloy";
                    case VANILLA -> "vanilla";
                    default -> "ore";
                };
        layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("guide.metallurgia.material.kind." + kind), y));
        String where = "guide.metallurgia.material." + metal.id() + ".where";
        if (Language.getInstance().has(where)) line(layout, "⛏ ", Component.translatable(where));
        Alloy recipe = ModAlloys.ALLOYS.stream().filter(a -> a.result() == metal).findFirst().orElse(null);
        if (recipe != null) {
            MutableComponent parts = Component.empty();
            for (int i = 0; i < recipe.ingredients().size(); i++) {
                Alloy.Ingredient part = recipe.ingredients().get(i);
                if (i > 0) parts.append(", ");
                parts.append(part.min() + "–" + part.max() + "% ").append(Component.translatable("metal.metallurgia." + part.metal().id()));
            }
            line(layout, "⚗ ", Component.translatable("guide.metallurgia.material.alloy_of", parts));
        }
        OpenGuidePayload.Material heat = materials.get(metal.id());
        if (metal.isGem()) line(layout, "◆ ", Component.translatable("guide.metallurgia.material.cut"));
        else if (heat != null) line(layout, "♨ ", Component.translatable("guide.metallurgia.material.melts", heat.meltingPoint(), heat.furnaceLevel()));
        com.metallurgia.skill.Element element = com.metallurgia.skill.Element.of(metal);
        if (element != com.metallurgia.skill.Element.NONE) {
            line(layout, "✦ ", Component.translatable("guide.metallurgia.material.element",
                    Component.translatable("element.metallurgia." + element.id).withColor(element.color & 0xFFFFFF)));
        }
        String effect = "guide.metallurgia.material." + metal.id() + ".effect";
        if (Language.getInstance().has(effect)) line(layout, "", Component.translatable(effect));
        String signature = Signatures.key(metal);
        if (signature != null) {
            line(layout, "★ ", Component.translatable("guide.metallurgia.material.signature", Component.translatable(signature)).withColor(0x7A2A9A));
        }
        List<Alloy> makes = ModAlloys.ALLOYS.stream().filter(a -> a.ingredients().stream().anyMatch(i -> i.metal() == metal)).toList();
        if (!makes.isEmpty()) {
            MutableComponent names = Component.empty();
            for (int i = 0; i < makes.size(); i++) {
                if (i > 0) names.append(", ");
                names.append(Component.translatable("metal.metallurgia." + makes.get(i).result().id()));
            }
            line(layout, "⚗ ", Component.translatable("guide.metallurgia.material.makes", names));
        }
        // The heat note comes with smith level 5.
        if (heat != null && !metal.isGem() && (creative || level >= 5)) {
            layout.y += 2;
            layout.text(noteText(5, Component.translatable("guide.metallurgia.note.heat", Math.round(heat.meltingPoint() * WORK_FRACTION))));
            layout.y += 5;
        }
        List<ItemStack> gear = gearOf(metal);
        if (!gear.isEmpty()) {
            layout.y += 4;
            layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("guide.metallurgia.material.gear"), y));
            int perRow = Math.max(1, textW() / 18);
            layout.place(58 + (gear.size() + perRow - 1) / perRow * 18 + 4, y -> new GearElement(gear, y));
        }
    }

    /** One line of a material page (wrapped), with a small symbol in front. */
    private void line(Layout layout, String symbol, Component text) {
        layout.text(Component.literal(symbol).append(text));
        layout.y += 3;
    }

    /** The tools, weapons and armor of a material, at Common quality (only what this server has stats for). */
    private List<ItemStack> gearOf(Metal metal) {
        List<ItemStack> stacks = new ArrayList<>();
        if (minecraft.level == null || ForgedStats.stats(minecraft.level.registryAccess(), metal) == null) return stacks;
        for (ForgedKind kind : GEAR) {
            if ((kind.isFantasy() || kind == ForgedKind.SCEPTER) && !metal.isLegendary()) continue;
            ItemStack stack = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(stack, kind, metal, 30, false, minecraft.level.registryAccess());
            stacks.add(stack);
        }
        return stacks;
    }

    /** Height a text takes on the page (wrapped lines and paragraph gaps). */
    private int textHeight(GuideBook.Text text) {
        int h = 5;
        for (String paragraph : Component.translatable("guide.metallurgia." + text.key()).getString().split("\n")) {
            h += font.split(Component.literal(paragraph), textW()).size() * LINE + 2;
        }
        return h;
    }

    /** Height a picture, recipe or diagram takes (the same numbers layoutPages uses), 0 for others. */
    private int blockHeight(GuideBook.Block block) {
        return switch (block) {
            case GuideBook.Recipe recipe -> recipes.containsKey(recipe.id()) ? recipeHeight(recipes.get(recipe.id())) + 8 : 0;
            case GuideBook.Diagram diagram -> diagram.type().equals("brick_chain") ? 34 : diagram.type().equals("order") ? 44 : 136;
            case GuideBook.Image image -> image.height() * Math.max(1, Math.min(3, Math.min(textW() / image.width(), (textH() - 20) / image.height()))) + 8;
            case GuideBook.Animation a -> a.height() * Math.max(1, Math.min(3, Math.min(textW() / a.width(), (textH() - 50) / a.height()))) + 8 + 3 * LINE + 8;
            case GuideBook.Showcase showcase -> 76;
            case GuideBook.Assembly assembly -> 3 * 18 + 12;
            default -> 0;
        };
    }

    /** Places elements top to bottom; opens a new page when one does not fit. */
    private final class Layout {
        List<Element> current;
        int y;

        Layout() {
            newPage();
        }

        /** True when the page holds something besides a chapter title (a title stays with its first text). */
        boolean hasContent() {
            return !current.isEmpty() && !(current.size() == 1 && current.get(0) instanceof Title);
        }

        void newPage() {
            current = new ArrayList<>();
            pages.add(current);
            y = 0;
        }

        void text(Component component) {
            for (FormattedCharSequence line : font.split(component, textW())) {
                if (y + LINE > textH()) newPage();
                current.add(new TextLine(line, y));
                y += LINE;
            }
        }

        void place(int height, java.util.function.IntFunction<Element> factory) {
            if (y + height > textH() && y > 0) newPage();
            current.add(factory.apply(y));
            y += height;
        }
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        // Leather cover with a lighter rim.
        graphics.fill(bookX - 3, bookY - 3, bookX + bookW + 3, bookY + bookH + 3, COVER_EDGE);
        graphics.fill(bookX - 1, bookY - 1, bookX + bookW + 1, bookY + bookH + 1, COVER_LIGHT);
        graphics.fill(bookX, bookY, bookX + bookW, bookY + bookH, COVER);
        // Sidebar strip (chapter list) on the cover.
        graphics.fill(bookX + 6, bookY + 6, bookX + SIDEBAR_W - 2, bookY + bookH - 6, 0xFF3A2212);
        // Two pages with a shadow towards the spine.
        drawPage(graphics, leftPageX, true);
        drawPage(graphics, rightPageX, false);
    }

    private void drawPage(GuiGraphicsExtractor graphics, int x, boolean left) {
        graphics.fill(x + 2, pageY + 2, x + pageW + 2, pageY + pageH + 2, 0x60000000);
        graphics.fill(x, pageY, x + pageW, pageY + pageH, PAGE);
        int spineX = left ? x + pageW - 14 : x;
        graphics.fillGradient(spineX, pageY, spineX + 14, pageY + pageH, PAGE_SHADE, PAGE_SHADE);
        if (left) graphics.fill(x + pageW - 2, pageY, x + pageW, pageY + pageH, 0xFFC8B48C);
        else graphics.fill(x, pageY, x + 2, pageY + pageH, 0xFFC8B48C);
        graphics.outline(x, pageY, pageW, pageH, 0xFFB09870);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        hovered = null;
        markSeen(currentChapterLeft());
        markSeen(currentChapter());
        drawSidebar(graphics, mouseX, mouseY);
        ContextMap context = SlotDisplayContext.fromLevel(minecraft.level);
        drawPageContent(graphics, spread, leftPageX, mouseX, mouseY, context);
        drawPageContent(graphics, spread + 1, rightPageX, mouseX, mouseY, context);
        drawFooter(graphics, mouseX, mouseY);
        if (hovered != null && !hovered.isEmpty()) {
            graphics.setTooltipForNextFrame(font, hovered, mouseX, mouseY);
        }
    }

    private void drawSidebar(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = bookX + 10, y = bookY + 12;
        graphics.text(font, Component.translatable("guide.metallurgia.index"), x, y, 0xFFF0D8A0, false);
        y += 14;
        int current = currentChapter();
        int row = rowHeight();
        float iconScale = Math.min(1F, (row - 1) / 16F);
        int visible = visibleRows();
        sidebarScroll = Math.max(0, Math.min(sidebarScroll, shown.size() - visible));
        if (sidebarScroll > 0) graphics.text(font, "▲", bookX + SIDEBAR_W - 16, y - 12, 0xFFF0D8A0, false);
        if (sidebarScroll + visible < shown.size()) graphics.text(font, "▼", bookX + SIDEBAR_W - 16, y + visible * row, 0xFFF0D8A0, false);
        for (int i = sidebarScroll; i < shown.size() && i < sidebarScroll + visible; i++) {
            Shown chapter = shown.get(i);
            int indent = chapter.material() ? 8 : 0; // material pages hang under Metals
            int rowY = y + (i - sidebarScroll) * row;
            boolean over = mouseX >= x - 2 && mouseX < bookX + SIDEBAR_W - 4 && mouseY >= rowY && mouseY < rowY + row;
            if (i == current) graphics.fill(x - 2, rowY, bookX + SIDEBAR_W - 4, rowY + row, 0xFF6B4528);
            else if (over) graphics.fill(x - 2, rowY, bookX + SIDEBAR_W - 4, rowY + row, 0xFF553420);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + indent, rowY + (row - 16 * iconScale) / 2);
            graphics.pose().scale(iconScale, iconScale);
            graphics.item(chapter.icon(), 0, 0);
            graphics.pose().popMatrix();
            String title = chapter.locked() ? lockedShort(chapter.id()) : chapter.title().getString();
            String badge = isNew(chapter) ? Component.translatable("guide.metallurgia.new").getString() : "";
            int maxW = SIDEBAR_W - 34 - indent - (badge.isEmpty() ? 0 : font.width(badge) + 3);
            if (font.width(title) > maxW) title = font.plainSubstrByWidth(title, maxW - font.width("…")) + "…";
            int color = chapter.locked() ? 0xFF8A7458 : i == current ? 0xFFFFE8B0 : 0xFFE0C898;
            graphics.text(font, title, x + 20 + indent, rowY + (row - 8) / 2, color, false);
            if (!badge.isEmpty()) {
                // A small yellow "NEW" tag at the end of the row, blinking softly.
                int bx = bookX + SIDEBAR_W - 8 - font.width(badge), by = rowY + (row - 8) / 2;
                boolean bright = System.currentTimeMillis() / 600 % 2 == 0;
                graphics.fill(bx - 2, by - 1, bx + font.width(badge) + 1, by + 8, bright ? 0xFFE0B020 : 0xFFC09018);
                graphics.text(font, badge, bx, by, 0xFF3A2212, false);
            }
        }
    }

    /** Height of one chapter row: up to 20 pixels, smaller when the list would not fit (but at least 13; then the list scrolls). */
    private int rowHeight() {
        return Math.max(13, Math.min(ROW, (bookH - 44) / Math.max(1, shown.size())));
    }

    /** How many chapter rows fit in the list. */
    private int visibleRows() {
        return Math.max(1, (bookH - 44) / rowHeight());
    }

    private int currentChapter() {
        int current = 0;
        for (int i = 0; i < chapterStart.size(); i++) {
            if (chapterStart.get(i) <= spread + 1) current = i;
        }
        return current;
    }

    /** The chapter the left page belongs to (the right page may already start the next one). */
    private int currentChapterLeft() {
        int current = 0;
        for (int i = 0; i < chapterStart.size(); i++) {
            if (chapterStart.get(i) <= spread) current = i;
        }
        return current;
    }

    private void drawPageContent(GuiGraphicsExtractor graphics, int page, int pageX, int mouseX, int mouseY, ContextMap context) {
        if (page < 0 || page >= pages.size()) return;
        int x0 = pageX + PAD, y0 = pageY + PAD, w = textW();
        for (Element element : pages.get(page)) {
            switch (element) {
                case Title title -> {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(x0, y0 + title.y());
                    float titleScale = Math.min(1.5F, (float) w / Math.max(1, font.width(title.text())));
                    graphics.pose().scale(titleScale, titleScale);
                    graphics.text(font, title.text(), 0, 0, TITLE, false);
                    graphics.pose().popMatrix();
                    graphics.fill(x0, y0 + title.y() + 15, x0 + w, y0 + title.y() + 16, 0xFFB08050);
                }
                case HeadingLine heading -> {
                    graphics.text(font, heading.text(), x0, y0 + heading.y() + 2, HEADING, false);
                    graphics.fill(x0, y0 + heading.y() + 12, x0 + font.width(heading.text()), y0 + heading.y() + 13, 0xFFC09060);
                }
                case TextLine line -> graphics.text(font, line.text(), x0, y0 + line.y(), INK, false);
                case RecipeElement recipe -> {
                    int rw = recipeWidth(recipe.display());
                    drawRecipe(graphics, recipe.display(), x0 + (w - rw) / 2, y0 + recipe.y() + 4, mouseX, mouseY, context);
                }
                case DiagramElement diagram -> {
                    if (diagram.type().equals("brick_chain")) drawBrickChain(graphics, x0 + (w - 114) / 2, y0 + diagram.y(), mouseX, mouseY);
                    else if (diagram.type().equals("order")) drawOrderDiagram(graphics, x0 + (w - 110) / 2, y0 + diagram.y(), mouseX, mouseY);
                    else drawFurnaceDiagram(graphics, x0, w, y0 + diagram.y(), mouseX, mouseY);
                }
                case AnimationElement animation -> drawAnimation(graphics, animation, x0, y0, w);
                case ShowcaseElement showcase -> drawShowcase(graphics, showcase, x0, y0, w, mouseX, mouseY);
                case AssemblyElement assembly -> drawAssembly(graphics, assembly, x0 + (w - (3 * 18 + 42)) / 2, y0 + assembly.y() + 4, mouseX, mouseY, context);
                case GridElement grid -> drawGrid(graphics, grid, x0, y0 + grid.y(), w, mouseX, mouseY);
                case GearElement gear -> drawGear(graphics, gear, x0, y0 + gear.y(), w, mouseX, mouseY);
                case ImageElement image -> {
                    GuideBook.Image img = image.image();
                    int iw = img.width() * image.scale(), ih = img.height() * image.scale();
                    Identifier texture = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/gui/guide/" + img.name() + ".png");
                    graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x0 + (w - iw) / 2, y0 + image.y() + 4,
                            0.0F, 0.0F, iw, ih, img.width(), img.height(), img.width(), img.height());
                }
            }
        }
    }

    private void drawFooter(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int y = bookY + bookH - FOOTER + 4;
        String counter = (spread + 1) + "-" + Math.min(pages.size(), spread + 2) + " / " + pages.size();
        int pagesCenter = (leftPageX + rightPageX + pageW) / 2;
        graphics.text(font, counter, pagesCenter - font.width(counter) / 2, y + 3, 0xFFF0D8A0, false);
        if (spread > 0) arrowButton(graphics, leftPageX, y, "◀", mouseX, mouseY);
        if (spread + 2 < pages.size()) arrowButton(graphics, rightPageX + pageW - 24, y, "▶", mouseX, mouseY);
    }

    private void arrowButton(GuiGraphicsExtractor graphics, int x, int y, String label, int mouseX, int mouseY) {
        boolean over = mouseX >= x && mouseX < x + 24 && mouseY >= y && mouseY < y + 14;
        graphics.fill(x, y, x + 24, y + 14, over ? 0xFF8A5A30 : 0xFF6B4528);
        graphics.outline(x, y, 24, 14, 0xFF2A180C);
        graphics.text(font, label, x + 12 - font.width(label) / 2, y + 3, 0xFFFFE8B0, false);
    }

    // ---- recipes ----

    private static int recipeWidth(RecipeDisplay display) {
        return display instanceof FurnaceRecipeDisplay ? 96 : gridSize(display) * 18 + 42;
    }

    private static int recipeHeight(RecipeDisplay display) {
        return display instanceof FurnaceRecipeDisplay ? 56 : gridSize(display) * 18;
    }

    /** Crafting grid (3x3, or 4x4 for the Metalworking Table) or furnace (input + fuel), an arrow, and the result. */
    private void drawRecipe(GuiGraphicsExtractor graphics, RecipeDisplay display, int x, int y, int mx, int my, ContextMap context) {
        int n = gridSize(display);
        boolean furnace = display instanceof FurnaceRecipeDisplay;
        int resultX = furnace ? x + 78 : x + n * 18 + 24, resultY = furnace ? y + 19 : y + n * 9 - 8;
        switch (display) {
            case ShapedCraftingRecipeDisplay shaped -> {
                grid(graphics, x, y, n);
                for (int row = 0; row < shaped.height(); row++) {
                    for (int col = 0; col < shaped.width(); col++) {
                        slot(graphics, shaped.ingredients().get(row * shaped.width() + col), x + 1 + col * 18, y + 1 + row * 18, mx, my, context);
                    }
                }
                arrow(graphics, x + n * 18 + 4, resultY + 4);
            }
            case ShapelessCraftingRecipeDisplay shapeless -> {
                grid(graphics, x, y, n);
                for (int i = 0; i < shapeless.ingredients().size() && i < n * n; i++) {
                    slot(graphics, shapeless.ingredients().get(i), x + 1 + i % n * 18, y + 1 + i / n * 18, mx, my, context);
                }
                arrow(graphics, x + n * 18 + 4, resultY + 4);
            }
            case FurnaceRecipeDisplay f -> {
                cell(graphics, x + 19, y + 1);
                slot(graphics, f.ingredient(), x + 20, y + 2, mx, my, context);
                slot(graphics, f.craftingStation(), x + 20, y + 20, mx, my, context);
                cell(graphics, x + 19, y + 37);
                slot(graphics, f.fuel(), x + 20, y + 38, mx, my, context);
                arrow(graphics, x + 58, y + 23);
            }
            default -> graphics.text(font, "?", x, y, INK, false);
        }
        graphics.fill(resultX - 4, resultY - 4, resultX + 20, resultY + 20, 0xFF8B6A40);
        cell(graphics, resultX - 1, resultY - 1);
        slot(graphics, resultSlot(display), resultX, resultY, mx, my, context);
    }

    private static @Nullable SlotDisplay resultSlot(RecipeDisplay display) {
        return switch (display) {
            case ShapedCraftingRecipeDisplay s -> s.result();
            case ShapelessCraftingRecipeDisplay s -> s.result();
            case FurnaceRecipeDisplay f -> f.result();
            default -> null;
        };
    }

    /** 4 for Metalworking Table recipes (station = the table, or wider than 3), else 3. */
    private static int gridSize(RecipeDisplay display) {
        return switch (display) {
            case ShapedCraftingRecipeDisplay s -> s.width() > 3 || s.height() > 3 || isMetalworking(s.craftingStation()) ? 4 : 3;
            case ShapelessCraftingRecipeDisplay s -> s.ingredients().size() > 9 || isMetalworking(s.craftingStation()) ? 4 : 3;
            default -> 3;
        };
    }

    private static boolean isMetalworking(SlotDisplay station) {
        return station instanceof SlotDisplay.ItemSlotDisplay item && item.item().value() == ModItems.METALWORKING_TABLE.get();
    }

    private void grid(GuiGraphicsExtractor graphics, int x, int y, int n) {
        graphics.fill(x - 2, y - 2, x + n * 18 + 2, y + n * 18 + 2, 0xFF8B6A40);
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                cell(graphics, x + col * 18, y + row * 18);
            }
        }
    }

    private static void cell(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF8B7355);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFFE6D8B4);
    }

    /** An arrow with a little bar under it that keeps filling up, like the progress arrow of a furnace. */
    private void arrow(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(font, "→", x + 4, y, 0xFF5A4A30, false);
        int fill = (int) (System.currentTimeMillis() % 1500 * 14 / 1500);
        graphics.fill(x + 2, y + 10, x + 16, y + 12, 0xFFC8B48C);
        graphics.fill(x + 2, y + 10, x + 2 + fill, y + 12, 0xFFD06A20);
    }

    /** Frames name_0..name_N one after the other (the last one stays twice as long), with the step caption and dots. */
    private void drawAnimation(GuiGraphicsExtractor graphics, AnimationElement element, int x0, int y0, int w) {
        GuideBook.Animation anim = element.animation();
        int n = anim.frames();
        long cycle = FRAME_MILLIS * (n + 1);
        int frame = (int) Math.min(n - 1, System.currentTimeMillis() % cycle / FRAME_MILLIS);
        int iw = anim.width() * element.scale(), ih = anim.height() * element.scale();
        int ix = x0 + (w - iw) / 2, iy = y0 + element.y() + 4;
        Identifier texture = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/gui/guide/" + anim.name() + "_" + frame + ".png");
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, ix, iy, 0.0F, 0.0F, iw, ih, anim.width(), anim.height(), anim.width(), anim.height());
        // Step dots: the current step is filled.
        int dotsX = x0 + (w - n * 8) / 2, dotsY = iy + ih + 3;
        for (int i = 0; i < n; i++) {
            graphics.fill(dotsX + i * 8, dotsY, dotsX + i * 8 + 5, dotsY + 5, i == frame ? 0xFFD06A20 : 0xFFC8B48C);
        }
        // Caption of this step, centered, up to two lines.
        Component caption = Component.translatable("guide.metallurgia." + anim.name() + "." + frame);
        List<FormattedCharSequence> lines = font.split(caption, w);
        for (int i = 0; i < lines.size() && i < 3; i++) {
            graphics.text(font, lines.get(i), x0 + (w - font.width(lines.get(i))) / 2, dotsY + 9 + i * LINE, HEADING, false);
        }
    }

    /** Smith order: a villager asks for a forged item (it cycles) of a quality, and pays emeralds. */
    private void drawOrderDiagram(GuiGraphicsExtractor graphics, int x, int y, int mx, int my) {
        ForgedKind[] kinds = {ForgedKind.LONGSWORD, ForgedKind.CHESTPLATE, ForgedKind.PICKAXE, ForgedKind.SHIELD};
        String[] qualities = {"good", "excellent", "masterwork", "good"};
        int[] pay = {8, 16, 32, 8};
        int i = variant(kinds.length);
        icon(graphics, new ItemStack(Items.VILLAGER_SPAWN_EGG), x, y + 4, mx, my);
        arrow(graphics, x + 18, y + 8);
        ItemStack item = ModItems.FORGED.get(kinds[i]).toStack();
        if (minecraft.level != null) ForgedStats.apply(item, kinds[i], Metal.IRON, 30, false, minecraft.level.registryAccess());
        icon(graphics, item, x + 40, y + 4, mx, my);
        arrow(graphics, x + 58, y + 8);
        ItemStack emeralds = new ItemStack(Items.EMERALD, pay[i]);
        icon(graphics, emeralds, x + 80, y + 4, mx, my);
        graphics.itemDecorations(font, emeralds, x + 80, y + 4);
        Component quality = Component.translatable("quality.metallurgia." + qualities[i]);
        graphics.text(font, quality, x + 48 - font.width(quality) / 2, y + 26, HEADING, false);
    }

    /** Draws one ingredient; tags (e.g. any planks) cycle through their items every second. */
    private void slot(GuiGraphicsExtractor graphics, @Nullable SlotDisplay display, int x, int y, int mx, int my, ContextMap context) {
        if (display == null) return;
        List<ItemStack> stacks = display.resolveForStacks(context);
        if (stacks.isEmpty()) return;
        ItemStack stack = stacks.get((int) (System.currentTimeMillis() / 1000 % stacks.size()));
        graphics.item(stack, x, y);
        graphics.itemDecorations(font, stack, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hovered = stack;
    }

    // ---- forged items: showcase and assembly ----

    /** The metals of SHOWN_METALS that have stats on this server. */
    private List<Metal> shownMetals() {
        if (minecraft.level == null) return List.of();
        return SHOWN_METALS.stream().filter(m -> ForgedStats.stats(minecraft.level.registryAccess(), m) != null).toList();
    }

    /** A forged item at Common quality in each shown metal, as the book shows it. */
    private List<ItemStack> forgedVariants(ForgedKind kind) {
        List<ItemStack> stacks = new ArrayList<>();
        // Fantasy pieces exist only in legendary metals: show those instead.
        List<Metal> metals = kind.isFantasy()
                ? java.util.Arrays.stream(Metal.values()).filter(Metal::isLegendary).filter(m -> ForgedStats.stats(minecraft.level.registryAccess(), m) != null).toList()
                : shownMetals();
        for (Metal metal : metals) {
            ItemStack stack = ModItems.FORGED.get(kind).toStack();
            ForgedStats.apply(stack, kind, metal, 30, false, minecraft.level.registryAccess());
            stacks.add(stack);
        }
        return stacks;
    }

    /** Which of n variants to show now (they change every METAL_MILLIS ms). */
    private static int variant(int n) {
        return n <= 0 ? 0 : (int) (System.currentTimeMillis() / METAL_MILLIS % n);
    }

    /** The parts of the Smithing Bench recipe of a forged item: main parts of the given metal, copper extra parts, other ingredients. */
    private List<Cell> assemblyCells(ForgedKind kind, Metal metal) {
        List<Cell> cells = new ArrayList<>();
        if (minecraft.level == null) return cells;
        var registry = minecraft.level.registryAccess().lookup(ModRegistries.ASSEMBLY);
        if (registry.isEmpty()) return cells;
        for (var holder : registry.get().listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            if (recipe.result() != ModItems.FORGED.get(kind).get()) continue;
            cells.add(new Cell(CastPieces.cold(metal, recipe.mainShape()), null, recipe.mainCount()));
            for (AssemblyRecipe.Extra extra : recipe.extras()) {
                if (extra.shape().isPresent()) cells.add(new Cell(CastPieces.cold(Metal.COPPER, extra.shape().get()), null, extra.count()));
                else extra.ingredient().ifPresent(i -> cells.add(new Cell(null, i.display(), extra.count())));
            }
            break;
        }
        return cells;
    }

    /** The item drawn 3 times bigger, its name and what it does. */
    private void drawShowcase(GuiGraphicsExtractor graphics, ShowcaseElement showcase, int x0, int y0, int w, int mouseX, int mouseY) {
        int y = y0 + showcase.y();
        int ix = x0 + (w - 48) / 2;
        graphics.fill(ix - 6, y - 2, ix + 54, y + 52, 0xFFE8D8B0);
        graphics.outline(ix - 6, y - 2, 60, 54, 0xFFB09870);
        graphics.pose().pushMatrix();
        graphics.pose().translate(ix, y + 1);
        graphics.pose().scale(3F, 3F);
        ItemStack stack = showcase.stacks().get(variant(showcase.stacks().size()));
        graphics.item(stack, 0, 0);
        graphics.pose().popMatrix();
        if (mouseX >= ix && mouseX < ix + 48 && mouseY >= y && mouseY < y + 48) hovered = stack;
        Component name = stack.getHoverName(); // the name with the metal, which changes with it
        graphics.text(font, name, x0 + (w - font.width(name)) / 2, y + 55, HEADING, false);
        Component special = Component.translatable("guide.metallurgia.special." + showcase.kind().id);
        graphics.text(font, special, x0 + (w - font.width(special)) / 2, y + 65, INK, false);
    }

    /** Material icons in rows; the ones not found yet are a dark "?" (no tooltip, so nothing is spoiled). */
    private void drawGrid(GuiGraphicsExtractor graphics, GridElement grid, int x0, int y, int w, int mx, int my) {
        int perRow = Math.max(1, w / 18);
        int left = x0 + (w - perRow * 18) / 2;
        for (int i = 0; i < grid.icons().size(); i++) {
            int cx = left + i % perRow * 18, cy = y + 2 + i / perRow * 18;
            cell(graphics, cx, cy);
            if (grid.found().get(i)) icon(graphics, grid.icons().get(i), cx + 1, cy + 1, mx, my);
            else {
                graphics.fill(cx + 1, cy + 1, cx + 17, cy + 17, 0xFFB8A888);
                graphics.text(font, "?", cx + 9 - font.width("?") / 2, cy + 5, 0xFF6A5A48, false);
            }
        }
    }

    /** The material's gear: the current piece bigger (bobbing on its stand) with its name, and every piece small below (the current one framed). */
    private void drawGear(GuiGraphicsExtractor graphics, GearElement gear, int x0, int y, int w, int mx, int my) {
        int v = variant(gear.stacks().size());
        ItemStack stack = gear.stacks().get(v);
        int ix = x0 + (w - 48) / 2;
        graphics.fill(ix - 6, y - 2, ix + 54, y + 44, 0xFFE8D8B0);
        graphics.outline(ix - 6, y - 2, 60, 46, 0xFFB09870);
        graphics.pose().pushMatrix();
        float bob = (float) Math.sin(System.currentTimeMillis() / 400.0) * 1.5F;
        graphics.pose().translate(ix + 4, y + 1 + bob);
        graphics.pose().scale(2.5F, 2.5F);
        graphics.item(stack, 0, 0);
        graphics.pose().popMatrix();
        if (mx >= ix && mx < ix + 48 && my >= y && my < y + 44) hovered = stack;
        Component name = stack.getHoverName();
        // Long names ("Tungsten Carbide Greatsword") are shrunk to fit the page.
        float nameScale = Math.min(1F, (float) w / Math.max(1, font.width(name)));
        graphics.pose().pushMatrix();
        graphics.pose().translate(x0 + (w - font.width(name) * nameScale) / 2, y + 46);
        graphics.pose().scale(nameScale, nameScale);
        graphics.text(font, name, 0, 0, HEADING, false);
        graphics.pose().popMatrix();
        int perRow = Math.max(1, w / 18);
        int left = x0 + (w - Math.min(perRow, gear.stacks().size()) * 18) / 2;
        for (int i = 0; i < gear.stacks().size(); i++) {
            int cx = left + i % perRow * 18, cy = y + 58 + i / perRow * 18;
            if (i == v) graphics.fill(cx - 1, cy - 1, cx + 19, cy + 19, 0xFFD06A20);
            cell(graphics, cx, cy);
            icon(graphics, gear.stacks().get(i), cx + 1, cy + 1, mx, my);
        }
    }

    /** A 3x3 Smithing Bench grid with the parts (count in the corner), an arrow and the finished item. */
    private void drawAssembly(GuiGraphicsExtractor graphics, AssemblyElement assembly, int x, int y, int mx, int my, ContextMap context) {
        grid(graphics, x, y, 3);
        int v = variant(assembly.variants().size());
        List<Cell> cells = assembly.variants().get(v);
        for (int i = 0; i < cells.size() && i < 9; i++) {
            Cell cell = cells.get(i);
            int cx = x + 1 + i % 3 * 18, cy = y + 1 + i / 3 * 18;
            if (cell.stack() != null) icon(graphics, cell.stack(), cx, cy, mx, my);
            else slot(graphics, cell.display(), cx, cy, mx, my, context);
            if (cell.count() > 1) {
                String n = String.valueOf(cell.count());
                graphics.pose().pushMatrix();
                graphics.pose().translate(0, 0);
                graphics.text(font, n, cx + 17 - font.width(n), cy + 9, 0xFFFFFFFF, true);
                graphics.pose().popMatrix();
            }
        }
        arrow(graphics, x + 3 * 18 + 4, y + 23);
        int rx = x + 3 * 18 + 24, ry = y + 19;
        graphics.fill(rx - 4, ry - 4, rx + 20, ry + 20, 0xFF8B6A40);
        cell(graphics, rx - 1, ry - 1);
        icon(graphics, assembly.results().get(v), rx, ry, mx, my);
    }

    // ---- diagrams ----

    /** Clay + sand -> furnace clay -> (fired) furnace brick -> (x4) furnace bricks block, as icons with arrows. */
    private void drawBrickChain(GuiGraphicsExtractor graphics, int x, int y, int mx, int my) {
        icon(graphics, new ItemStack(Items.CLAY_BALL), x, y + 2, mx, my);
        graphics.text(font, "+", x + 17, y + 6, 0xFF5A4A30, false);
        icon(graphics, new ItemStack(Items.SAND), x + 22, y + 2, mx, my);
        arrow(graphics, x + 36, y + 6);
        icon(graphics, ModItems.FURNACE_CLAY.toStack(), x + 48, y + 2, mx, my);
        arrow(graphics, x + 62, y + 6);
        Component fire = Component.translatable("guide.metallurgia.diagram.fire");
        graphics.text(font, fire, x + 69 - font.width(fire) / 2, y + 21, 0xFF8A3A10, false);
        icon(graphics, ModItems.FURNACE_BRICK.toStack(), x + 74, y + 2, mx, my);
        arrow(graphics, x + 86, y + 6);
        graphics.text(font, "x4", x + 89, y - 6, 0xFF5A4A30, false);
        icon(graphics, ModItems.FURNACE_BRICKS.toStack(), x + 98, y + 2, mx, my);
    }

    private void icon(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int mx, int my) {
        graphics.item(stack, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hovered = stack;
    }

    /** The two layers of the smallest furnace, drawn with the real blocks' icons. */
    private void drawFurnaceDiagram(GuiGraphicsExtractor graphics, int x, int w, int y, int mx, int my) {
        ItemStack brick = ModItems.FURNACE_BRICKS.toStack();
        ItemStack[][] base = {{brick, brick, brick}, {brick, ItemStack.EMPTY, brick}, {brick, ModItems.FIREBOX.toStack(), brick}};
        ItemStack[][] body = {{brick, brick, brick}, {brick, ItemStack.EMPTY, brick}, {brick, ModItems.FURNACE_CONTROLLER.toStack(), brick}};
        layer(graphics, Component.translatable("guide.metallurgia.diagram.body"), body, x, w, y, mx, my);
        layer(graphics, Component.translatable("guide.metallurgia.diagram.base"), base, x, w, y + 56, mx, my);
        List<FormattedCharSequence> note = font.split(Component.translatable("guide.metallurgia.diagram.front"), w);
        for (int i = 0; i < note.size() && i < 2; i++) graphics.text(font, note.get(i), x, y + 114 + i * LINE, 0xFF5A4A30, false);
    }

    /** One ring as a 3x3 grid, with its name to the right (wrapped). */
    private void layer(GuiGraphicsExtractor graphics, Component label, ItemStack[][] cells, int x, int w, int y, int mx, int my) {
        List<FormattedCharSequence> lines = font.split(label, Math.max(20, w - 58));
        for (int i = 0; i < lines.size() && i < 3; i++) graphics.text(font, lines.get(i), x + 57, y + 14 + i * LINE, HEADING, false);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int cx = x + col * 17, cy = y + row * 17;
                graphics.fill(cx, cy, cx + 17, cy + 17, 0xFF8B7355);
                graphics.fill(cx + 1, cy + 1, cx + 16, cy + 16, 0xFFE6D8B4);
                ItemStack stack = cells[row][col];
                if (!stack.isEmpty()) {
                    graphics.item(stack, cx, cy);
                    if (mx >= cx && mx < cx + 16 && my >= cy && my < cy + 16) hovered = stack;
                }
            }
        }
    }

    // ---- input ----

    /** Jumps to a chapter by id (used by the client tests that take pictures of the book). */
    public void openChapter(String id) {
        for (int i = 0; i < shown.size() && i < chapterStart.size(); i++) {
            if (shown.get(i).id().equals(id)) {
                spread = chapterStart.get(i) & ~1;
                sidebarScroll = Math.max(0, i - 3);
            }
        }
    }

    /** Turns n spreads forward (negative: back). */
    public void turnPages(int n) {
        turn(n);
    }

    private void turn(int delta) {
        int last = Math.max(0, (pages.size() - 1) & ~1);
        spread = Math.max(0, Math.min(last, spread + delta * 2));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        // Chapter list.
        int x = bookX + 10, y = bookY + 26;
        if (mx >= x - 2 && mx < bookX + SIDEBAR_W - 4 && my >= y) {
            int row = (int) ((my - y) / rowHeight());
            int i = row + sidebarScroll;
            if (row >= 0 && row < visibleRows() && i < chapterStart.size()) {
                spread = chapterStart.get(i) & ~1;
                return true;
            }
        }
        // Arrows.
        int fy = bookY + bookH - FOOTER + 4;
        if (my >= fy && my < fy + 14) {
            if (spread > 0 && mx >= leftPageX && mx < leftPageX + 24) {
                turn(-1);
                return true;
            }
            if (spread + 2 < pages.size() && mx >= rightPageX + pageW - 24 && mx < rightPageX + pageW) {
                turn(1);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY != 0 && x < bookX + SIDEBAR_W) sidebarScroll += scrollY < 0 ? 3 : -3; // over the chapter list: scroll it
        else if (scrollY != 0) turn(scrollY < 0 ? 1 : -1);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_RIGHT || event.key() == InputConstants.KEY_PAGEDOWN) {
            turn(1);
            return true;
        }
        if (event.key() == InputConstants.KEY_LEFT || event.key() == InputConstants.KEY_PAGEUP) {
            turn(-1);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
