package com.metallurgia.client.screen;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.Accessories;
import com.metallurgia.casting.CastPieces;
import com.metallurgia.casting.PieceStage;
import com.metallurgia.datagen.ModAlloys;
import com.metallurgia.forge.Crucibles;
import com.metallurgia.forge.HeatColor;
import com.metallurgia.forging.AssemblyRecipe;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.ForgedStats;
import com.metallurgia.forging.Fusions;
import com.metallurgia.forging.SmithSkill;
import com.metallurgia.forging.item.ForgedArrowItem;
import com.metallurgia.forging.item.ForgedBows;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.forging.station.BenchStation;
import com.metallurgia.furnace.Alloy;
import com.metallurgia.gem.Gems;
import com.metallurgia.guide.GuideBook;
import com.metallurgia.guide.GuideProgress;
import com.metallurgia.guide.GuideRecipes;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.metal.Metal;
import com.metallurgia.mold.MoldItem;
import com.metallurgia.mold.MoldShape;
import com.metallurgia.registry.ModBlocks;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModRegistries;
import com.metallurgia.registry.ModSpecimens;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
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
    private static final int COVER = 0xFF3B2414, COVER_EDGE = 0xFF1E1008, COVER_LIGHT = 0xFFB8923F;
    private static final int PAGE = 0xFFE9D7AE, PAGE_SHADE = 0xFFD8C291, INK = 0xFF33200F, TITLE = 0xFF6E1E0E, HEADING = 0xFF5A3210, PAGE_RULE = 0xFF9C7A45, GILT = 0xFFB8923F;
    private static final int SIDEBAR_W = 132, MARGIN = 10, PAD = 12, FOOTER = 22, LINE = 11, ROW = 20;

    /** Something placed on a page at a vertical offset (relative to the page's text area). */
    private sealed interface Element permits Title, TextLine, HeadingLine, RecipeElement, DiagramElement, ImageElement, ShowcaseElement, AssemblyElement, AnimationElement,
            GridElement, IconsElement, UnknownElement, NoteElement {}
    private record Title(Component text, int y) implements Element {}
    private record TextLine(FormattedCharSequence text, int y) implements Element {}
    private record HeadingLine(Component text, int y) implements Element {}
    private record RecipeElement(RecipeDisplay display, int y) implements Element {}
    private record DiagramElement(String type, int y) implements Element {}
    private record ImageElement(GuideBook.Image image, int scale, int y) implements Element {}
    /** A forged item in several metals (shown one after the other). */
    private record ShowcaseElement(List<ItemStack> stacks, ForgedKind kind, int y) implements Element {}
    /** A Smithing Bench recipe in several metals: the parts and the result of each, shown one after the other. */
    private record AssemblyElement(List<List<Cell>> variants, List<ItemStack> results, ItemStack bench, int y) implements Element {}
    private record AnimationElement(GuideBook.Animation animation, int scale, int y) implements Element {}
    /** Icons in rows (the materials of the progress page; the ones not found yet are drawn as "?"). */
    private record GridElement(List<ItemStack> icons, List<Boolean> found, int y) implements Element {}
    /** A few items drawn bigger, side by side (the pictures of a material). */
    private record IconsElement(List<ItemStack> icons, int scale, int y) implements Element {}
    /** A recipe the player does not know yet: an empty bench grid and "?". */
    private record UnknownElement(ItemStack bench, int y) implements Element {}
    /** The space where the player writes on a material's page (a text box is placed over it). */
    private record NoteElement(String material, int y, int height) implements Element {}
    /** A chapter as this player sees it: open or locked, and the key it is saved under once read (null: never "NEW"). */
    private record Shown(String id, Component title, ItemStack icon, List<GuideBook.Block> blocks, boolean locked, boolean material, @Nullable String seenKey) {}
    /** One grid cell of an assembly: a real part (stack) or an ingredient that may cycle (display), and how many. */
    private record Cell(@Nullable ItemStack stack, @Nullable SlotDisplay display, int count) {}

    /** Metals the showcases and assembly recipes cycle through (a new one every METAL_MILLIS ms). */
    private static final List<Metal> SHOWN_METALS = List.of(Metal.IRON, Metal.BRONZE, Metal.STEEL, Metal.MITHRIL, Metal.COBALT,
            Metal.DAMASCUS_STEEL, Metal.ADAMANTITE, Metal.ASTRALIUM);
    private static final long METAL_MILLIS = 1600, FRAME_MILLIS = 1300;
    private static final int NOTE_COLOR = 0x2A4A8A, LOCKED_COLOR = 0x7A6A58, LINK_COLOR = 0x6A3A12;

    private final Map<Identifier, RecipeDisplay> recipes = new HashMap<>();
    private final List<List<Element>> pages = new ArrayList<>();
    private final List<Integer> chapterStart = new ArrayList<>();
    private int spread; // index of the left page shown (always even)
    private int sidebarScroll; // first chapter shown in the list
    /** The search box over the chapter list, what it holds, and the open chapters that match (with the first page that does). */
    private net.minecraft.client.gui.components.@Nullable EditBox search;
    private String query = "";
    private final List<String> pageText = new ArrayList<>();
    private final List<Integer> results = new ArrayList<>(), resultPage = new ArrayList<>();
    private List<Integer> allRows = List.of();
    /** The pages of the book itself; the pages of what a search found come after them, from searchStart (-1: none). */
    private int bookPages, searchStart = -1, foundRecipes;
    /** Where the book was open when the search began, to go back when it is cleared (-1: not searching). */
    private int beforeSearch = -1;
    /** Whether the search matches whole words (some page has the word) or only the start of one. */
    private boolean wholeWord;
    private static final int MAX_FOUND = 150;
    // Book geometry, computed in init().
    private int bookX, bookY, bookW, bookH, pageW, pageH, leftPageX, rightPageX, pageY;
    private @Nullable ItemStack hovered;
    // What this player has unlocked (from the server).
    private final int level;
    private final boolean creative;
    private final List<String> discovered;
    private final Set<String> seen;
    private final Map<String, String> foundAt;
    // What the player wrote on the material pages; the changed ones go to the server when the book closes.
    private final Map<String, String> notes = new HashMap<>();
    private final Set<String> changedNotes = new HashSet<>();
    private final Map<String, MultiLineEditBox> noteBoxes = new HashMap<>();
    private final List<Shown> shown = new ArrayList<>();

    public GuideScreen(OpenGuidePayload payload) {
        super(Component.translatable("item.metallurgia.guide_book"));
        payload.recipes().forEach(e -> recipes.put(e.id(), e.display()));
        level = payload.level();
        creative = payload.creative();
        discovered = payload.discovered();
        seen = new HashSet<>(payload.seen());
        foundAt = payload.foundAt();
        notes.putAll(payload.notes());
        buildChapters();
    }

    /** The chapters this player sees: locked ones as "???", and a page per material found right after "Materials". */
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
            if (chapter.id().equals("materials")) {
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
        return unlock == null || unlock.flagOnly() ? "???" : Component.translatable("guide.metallurgia.locked.short", unlock.level()).getString();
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
        boolean wasOnResults = onResults();
        layoutPages();
        bookPages = pages.size();
        searchStart = -1;
        indexPages();
        spread = Math.min(spread, Math.max(0, (pages.size() - 1) & ~1));
        if (beforeSearch >= 0) beforeSearch = Math.min(beforeSearch, Math.max(0, (pages.size() - 1) & ~1));
        search = new net.minecraft.client.gui.components.EditBox(font, bookX + 10, bookY + 8, SIDEBAR_W - 34, 13, Component.translatable("guide.metallurgia.search"));
        search.setHint(Component.translatable("guide.metallurgia.search").withColor(0xFF8A7458));
        search.setMaxLength(40);
        search.setValue(query);
        search.setResponder(text -> {
            query = text;
            sidebarScroll = 0;
            findMatches();
            buildFoundPages();
            showSearch();
        });
        addRenderableWidget(search);
        findMatches();
        buildFoundPages();
        if (wasOnResults && searchStart >= 0) spread = searchStart;
        noteBoxes.clear(); // the screen's widgets were cleared: the boxes are made again when their page shows
    }

    private int textW() {
        return pageW - PAD * 2;
    }

    // ---- search ----

    /** Lower case, without accents: "Fusões" and "fusoes" are the same word. */
    private static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    /** What each page says, to search it: its titles and text, and the names of the items drawn on it. */
    private void indexPages() {
        List<Integer> contents = new ArrayList<>(); // the chapters, each section after its heading (a row of -2 - section)
        int section = -1;
        for (int i = 0; i < shown.size(); i++) {
            int s = GuideBook.sectionOf(shown.get(i).id());
            if (s != section) contents.add(-2 - s);
            section = s;
            contents.add(i);
        }
        allRows = contents;
        pageText.clear();
        for (List<Element> page : pages) {
            StringBuilder text = new StringBuilder();
            for (Element element : page) {
                switch (element) {
                    case Title title -> text.append(title.text().getString()).append('\n');
                    case HeadingLine heading -> text.append(heading.text().getString()).append('\n');
                    case TextLine line -> {
                        line.text().accept((index, style, codePoint) -> {
                            text.appendCodePoint(codePoint);
                            return true;
                        });
                        text.append('\n');
                    }
                    case AssemblyElement assembly -> assembly.results().forEach(s -> text.append(s.getHoverName().getString()).append('\n'));
                    case RecipeElement recipe -> {
                        if (minecraft.level != null) {
                            var context = SlotDisplayContext.fromLevel(minecraft.level);
                            recipe.display().result().resolveForStacks(context).forEach(s -> text.append(s.getHoverName().getString()).append('\n'));
                        }
                    }
                    case ShowcaseElement showcase -> showcase.stacks().forEach(s -> text.append(s.getHoverName().getString()).append('\n'));
                    case IconsElement icons -> icons.icons().forEach(s -> text.append(s.getHoverName().getString()).append('\n'));
                    default -> {}
                }
            }
            pageText.add(plain(text.toString()));
        }
    }

    /** The open chapters whose pages hold the search (locked ones never: the search must not tell what is still hidden). */
    private void findMatches() {
        results.clear();
        resultPage.clear();
        String q = plain(query.strip());
        if (q.isEmpty()) return;
        wholeWord = pageText.stream().anyMatch(text -> matches(text, q, true));
        for (int i = 0; i < shown.size() && i < chapterStart.size(); i++) {
            if (shown.get(i).locked()) continue;
            int from = Math.max(0, chapterStart.get(i)), to = i + 1 < chapterStart.size() ? chapterStart.get(i + 1) : bookPages;
            for (int p = from; p < to && p < pageText.size(); p++) {
                if (matches(pageText.get(p), q, wholeWord)) {
                    results.add(i);
                    resultPage.add(p);
                    break;
                }
            }
        }
    }

    /** The chapters in the list: all of them, or while searching the ones that match (after a row, -1, for the recipes found). */
    private List<Integer> rows() {
        if (query.isBlank()) return allRows;
        if (searchStart < 0) return results;
        List<Integer> rows = new ArrayList<>(results.size() + 1);
        rows.add(-1);
        rows.addAll(results);
        return rows;
    }

    private boolean onResults() {
        return searchStart >= 0 && spread >= searchStart;
    }

    /** Whether the words start a word in the text ({@code whole}: and end it too). The text is already plain. */
    private static boolean matches(String text, String words, boolean whole) {
        for (int i = text.indexOf(words); i >= 0; i = text.indexOf(words, i + 1)) {
            int end = i + words.length();
            boolean starts = i == 0 || !Character.isLetterOrDigit(text.charAt(i - 1));
            if (starts && (!whole || end == text.length() || !Character.isLetterOrDigit(text.charAt(end)))) return true;
        }
        return false;
    }

    /** The first page and one past the last page of what is open: the book, or what the search found. */
    private int firstPage() {
        return onResults() ? searchStart : 0;
    }

    private int endPage() {
        return onResults() || searchStart < 0 ? pages.size() : searchStart;
    }

    /**
     * Every recipe of the open chapters whose result has the search in its name, each by itself and standing still: searching
     * "iron" shows each iron recipe once, in iron, never a recipe that keeps changing metal. They go on pages after the book's.
     */
    private void buildFoundPages() {
        if (pages.size() > bookPages) pages.subList(bookPages, pages.size()).clear();
        searchStart = -1;
        foundRecipes = 0;
        String q = plain(query.strip());
        if (q.length() < 2) return;
        Set<String> already = new HashSet<>();
        List<Consumer<Layout>> found = new ArrayList<>();
        for (int i = 0; i < shown.size() && i < chapterStart.size() && found.size() < MAX_FOUND; i++) {
            if (shown.get(i).locked()) continue;
            int from = Math.max(0, chapterStart.get(i)), to = i + 1 < chapterStart.size() ? chapterStart.get(i + 1) : bookPages;
            for (int p = from; p < to; p++) {
                for (Element element : pages.get(p)) {
                    if (element instanceof AssemblyElement assembly) {
                        for (int v = 0; v < assembly.results().size() && found.size() < MAX_FOUND; v++) {
                            ItemStack result = assembly.results().get(v);
                            Component name = result.getHoverName();
                            if (!matches(plain(name.getString()), q, wholeWord) || !already.add("a" + name.getString())) continue;
                            List<Cell> cells = assembly.variants().get(v);
                            found.add(layout -> {
                                layout.keep(LINE + 4 + ASSEMBLY_H);
                                layout.place(LINE + 4, y -> new HeadingLine(name, y));
                                layout.place(ASSEMBLY_H, y -> new AssemblyElement(List.of(cells), List.of(result), assembly.bench(), y));
                                layout.y += 8;
                            });
                        }
                    } else if (element instanceof RecipeElement recipe && minecraft.level != null) {
                        var context = SlotDisplayContext.fromLevel(minecraft.level);
                        boolean match = recipe.display().result().resolveForStacks(context).stream().anyMatch(s -> matches(plain(s.getHoverName().getString()), q, wholeWord));
                        if (match && already.add("r" + System.identityHashCode(recipe.display()))) {
                            found.add(layout -> layout.place(recipeHeight(recipe.display()) + 8, y -> new RecipeElement(recipe.display(), y)));
                        }
                    }
                }
            }
        }
        if (minecraft.level != null && shown.stream().anyMatch(chapter -> chapter.id().equals("cosmetics") && !chapter.locked())) { // every hair and cape
            var context = SlotDisplayContext.fromLevel(minecraft.level);
            for (var entry : recipes.entrySet()) {
                if (found.size() >= MAX_FOUND) break;
                if (!entry.getKey().getPath().startsWith("accessory_")) continue;
                RecipeDisplay display = entry.getValue();
                boolean match = display.result().resolveForStacks(context).stream().anyMatch(s -> matches(plain(s.getHoverName().getString()), q, wholeWord));
                if (match && already.add("r" + System.identityHashCode(display))) found.add(layout -> layout.place(recipeHeight(display) + 8, y -> new RecipeElement(display, y)));
            }
        }
        if (found.isEmpty()) return;
        if (pages.size() % 2 != 0) pages.add(new ArrayList<>()); // the found pages start on a left page
        searchStart = pages.size();
        foundRecipes = found.size();
        Layout layout = new Layout();
        Component title = Component.translatable("guide.metallurgia.search.results", query.strip(), found.size());
        layout.place(18, y -> new Title(title, y));
        layout.y += 6;
        found.forEach(place -> place.accept(layout));
    }

    /** Goes to what the search found: the recipes, or else the first page with the words. Cleared, back to where the book was. */
    private void showSearch() {
        if (query.isBlank()) {
            if (beforeSearch >= 0) spread = beforeSearch;
            beforeSearch = -1;
            return;
        }
        if (beforeSearch < 0) beforeSearch = spread;
        if (searchStart >= 0) spread = searchStart;
        else spread = results.isEmpty() ? beforeSearch : resultPage.get(0) & ~1;
    }

    /** Searches the book (the client tests use it; a player types in the box). */
    public void search(String text) {
        if (search != null) search.setValue(text);
        else {
            query = text;
            findMatches();
            buildFoundPages();
            showSearch();
        }
    }

    /** Opens the first chapter found, on the page where the search is. */
    public void openFirstResult() {
        if (searchStart >= 0) spread = searchStart;
        else if (!results.isEmpty()) spread = resultPage.get(0) & ~1;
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
                    case GuideBook.Diagram diagram -> layout.place(diagramHeight(diagram),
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
                        for (ItemStack stack : results) variants.add(assemblyCells(ModItems.FORGED.get(assembly.kind()).get(), stack.get(ModDataComponents.CAST_METAL.get())));
                        placeAssembly(layout, null, ModItems.FORGED.get(assembly.kind()).get(), variants, results);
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
                    case GuideBook.Crafts crafts -> layoutCrafts(layout);
                    case GuideBook.SmithTitle title -> layoutSmithTitle(layout);
                    case GuideBook.MaterialPage page -> layoutMaterial(layout, page.metal());
                    case GuideBook.Recipes list -> layoutRecipes(layout, list.kinds());
                    case GuideBook.GemRecipes gems -> layoutGemRecipes(layout);
                    case GuideBook.WingRecipes wings -> layoutWings(layout);
                    case GuideBook.AlloyHints hints -> layoutAlloys(layout);
                    case GuideBook.FusionRecipes fusions -> layoutFusions(layout);
                    case GuideBook.BenchRecipes bench -> layoutBench(layout, bench.items());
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
        if (!unlock.flagOnly()) layout.text(Component.literal("» ").append(Component.translatable("guide.metallurgia.locked.level", unlock.level())).withColor(LINK_COLOR));
        if (unlock.flag() != null) {
            layout.y += 2;
            layout.text(Component.literal("» ").append(Component.translatable("guide.metallurgia.locked." + unlock.flag().replace(':', '.'))).withColor(LINK_COLOR));
        }
    }

    /** Smith level, how many materials and chapters are open (never how many there are), what the next level opens, the materials found. */
    /** The player's five crafts: level and how far to the next one. */
    private void layoutCrafts(Layout layout) {
        if (minecraft.player == null) return;
        layout.y += 4;
        for (var craft : SmithSkill.Craft.values()) {
            int craftLevel = SmithSkill.level(minecraft.player, craft);
            int progress = SmithSkill.progress(minecraft.player, craft) / 10;
            layout.place(LINE + 2, y -> new HeadingLine(craft.displayName(), y));
            layout.text(Component.translatable("guide.metallurgia.crafts.level", craftLevel, progress));
            layout.y += 3;
        }
    }

    /** The smith's title, big, from their best craft's level; then every title and the levels it covers (this one marked). */
    private void layoutSmithTitle(Layout layout) {
        int smithLevel = Math.min(level, SmithSkill.MAX_LEVEL);
        SmithSkill.Rank rank = SmithSkill.Rank.of(smithLevel);
        layout.place(40, y -> new IconsElement(List.of(rankIcon(rank)), 2, y));
        layout.place(22, y -> new Title(rank.displayName(), y));
        layout.text(Component.translatable("guide.metallurgia.smith_title.level", smithLevel));
        SmithSkill.Rank next = rank.next();
        if (next != null) {
            layout.y += 3;
            layout.text(Component.translatable("guide.metallurgia.smith_title.next", next.displayName(), next.from).withColor(NOTE_COLOR).withStyle(ChatFormatting.ITALIC));
        }
        layout.y += 8;
        layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("guide.metallurgia.smith_title.all"), y));
        for (SmithSkill.Rank each : SmithSkill.Rank.values()) {
            Component line = each.next() == null
                    ? Component.translatable("guide.metallurgia.smith_title.from", each.displayName(), each.from)
                    : Component.translatable("guide.metallurgia.smith_title.range", each.displayName(), each.from, each.to());
            layout.text(each == rank ? Component.literal("» ").append(line).withColor(LINK_COLOR).withStyle(ChatFormatting.BOLD) : line);
            layout.y += 1;
        }
    }

    /** The metal of each title: bronze, silver, gold, mithril, adamantite; a Grandmaster gets a star. */
    private static ItemStack rankIcon(SmithSkill.Rank rank) {
        return switch (rank) {
            case BRONZE -> ModItems.INGOTS.get(Metal.BRONZE).toStack();
            case SILVER -> ModItems.INGOTS.get(Metal.SILVER).toStack();
            case GOLD -> new ItemStack(Items.GOLD_INGOT);
            case MITHRIL -> ModItems.INGOTS.get(Metal.MITHRIL).toStack();
            case ADAMANTITE -> ModItems.INGOTS.get(Metal.ADAMANTITE).toStack();
            case GRANDMASTER -> new ItemStack(Items.NETHER_STAR);
        };
    }

    private void layoutProgress(Layout layout) {
        List<Metal> found = Arrays.stream(Metal.values()).filter(m -> m.kind() != Metal.Kind.ADDITIVE && (creative || discovered.contains(m.id()))).toList();
        long open = shown.stream().filter(c -> !c.material() && !c.locked()).count();
        Component levelLine = Component.translatable("guide.metallurgia.progress.level", creative ? "∞" : String.valueOf(level));
        layout.place(LINE + 4, y -> new HeadingLine(levelLine, y));
        layout.text(Component.translatable("guide.metallurgia.progress.found", found.size()));
        layout.text(Component.translatable("guide.metallurgia.progress.chapters", open));
        // The next level that opens something, and what (the chapters opened by doing something are not told).
        int next = GuideBook.UNLOCKS.values().stream().filter(u -> !u.flagOnly()).mapToInt(GuideBook.Unlock::level).filter(l -> l > level).min().orElse(-1);
        if (!creative && next > 0) {
            String names = GuideBook.UNLOCKS.entrySet().stream().filter(e -> e.getValue().level() == next)
                    .map(e -> Component.translatable("guide.metallurgia." + e.getKey() + ".title").getString()).sorted()
                    .collect(Collectors.joining(", "));
            layout.y += 3;
            layout.text(Component.translatable("guide.metallurgia.progress.next", next, names).withColor(NOTE_COLOR).withStyle(ChatFormatting.ITALIC));
        }
        layout.y += 6;
        int perRow = Math.max(1, textW() / 18);
        List<ItemStack> icons = found.stream().map(GuideScreen::materialIcon).toList();
        for (int start = 0; start < icons.size(); start += perRow * 4) {
            int end = Math.min(icons.size(), start + perRow * 4);
            int rows = (end - start + perRow - 1) / perRow;
            List<ItemStack> part = icons.subList(start, end);
            layout.place(rows * 18 + 4, y -> new GridElement(part, Collections.nCopies(part.size(), true), y));
        }
    }

    /** A material's page: its pictures, where it was first found, and the rest of the page for the player's own notes. Nothing else. */
    private void layoutMaterial(Layout layout, Metal metal) {
        List<ItemStack> icons = materialPictures(metal);
        layout.place(36, y -> new IconsElement(icons, 2, y));
        List<ItemStack> made = materialProducts(metal);
        if (!made.isEmpty()) layout.place(36, y -> new IconsElement(made, 2, y));
        String place = foundAt.get(metal.id());
        if (place != null) {
            layout.text(foundAtText(place).withColor(LINK_COLOR).withStyle(ChatFormatting.ITALIC));
            layout.y += 4;
        }
        layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("guide.metallurgia.material.notes"), y));
        if (textH() - layout.y < LINE * 5) layout.newPage();
        int height = textH() - layout.y;
        layout.place(height, y -> new NoteElement(metal.id(), y, height));
    }

    /** The ore block, the raw ore and the ingot (or the gem) of a material: the pictures on its page. */
    private static List<ItemStack> materialPictures(Metal metal) {
        List<ItemStack> pictures = new ArrayList<>();
        var ores = ModBlocks.ORES.get(metal);
        if (ores != null && !ores.isEmpty()) pictures.add(new ItemStack(ores.values().iterator().next().get()));
        switch (metal) {
            case IRON -> pictures.addAll(List.of(new ItemStack(Items.IRON_ORE), new ItemStack(Items.RAW_IRON)));
            case GOLD -> pictures.addAll(List.of(new ItemStack(Items.GOLD_ORE), new ItemStack(Items.RAW_GOLD)));
            case COPPER -> pictures.addAll(List.of(new ItemStack(Items.COPPER_ORE), new ItemStack(Items.RAW_COPPER)));
            case EMERALD -> pictures.add(new ItemStack(Items.EMERALD_ORE));
            case QUARTZ -> pictures.add(new ItemStack(Items.NETHER_QUARTZ_ORE));
            default -> {
                if (ModItems.RAW.get(metal) != null) pictures.add(ModItems.RAW.get(metal).toStack());
            }
        }
        pictures.add(materialIcon(metal));
        return pictures;
    }

    /** What the material becomes besides the ingot: its dust, its block and its showcase (the second row of its page). */
    private static List<ItemStack> materialProducts(Metal metal) {
        List<ItemStack> made = new ArrayList<>();
        if (ModItems.CRUSHED.get(metal) != null) made.add(ModItems.CRUSHED.get(metal).toStack());
        var block = ModBlocks.STORAGE_BLOCKS.get(metal);
        if (block != null) made.add(new ItemStack(block.get()));
        var showcase = ModSpecimens.LARGE_ITEMS.get(metal);
        if (showcase != null) made.add(showcase.toStack());
        return made;
    }

    /** "Found in: Overworld · Plains · height 12" from "minecraft:overworld|minecraft:plains|12". */
    private static MutableComponent foundAtText(String place) {
        String[] parts = place.split("\\|", -1);
        Identifier dimension = Identifier.tryParse(parts[0]);
        Identifier biome = parts.length > 1 ? Identifier.tryParse(parts[1]) : null;
        String dimensionKey = "guide.metallurgia.dimension." + (dimension == null ? "" : dimension.getPath());
        Component dimensionName = Language.getInstance().has(dimensionKey) ? Component.translatable(dimensionKey) : Component.literal(parts[0]);
        Component biomeName = biome == null ? Component.literal("?") : Component.translatable("biome." + biome.getNamespace() + "." + biome.getPath());
        return Component.translatable("guide.metallurgia.material.found_at", dimensionName, biomeName, parts.length > 2 ? parts[2] : "?");
    }

    /** The Smithing Bench recipes of these items: the known ones drawn (cycling through metals), the others "???". */
    private void layoutRecipes(Layout layout, List<ForgedKind> kinds) {
        if (minecraft.level == null) return;
        assemblyIntro(layout);
        var registries = minecraft.level.registryAccess();
        for (ForgedKind kind : kinds) {
            Item result = ModItems.FORGED.get(kind).get();
            if (GuideRecipes.recipe(registries, result) == null) continue;
            layout.y += 2;
            // Only the metals the player has worked this item in (creative: the usual ones); "???" if none.
            List<Metal> metals = creative ? null : GuideRecipes.knownMetals(registries, kind, discovered, false).stream()
                    .filter(m -> ForgedStats.stats(registries, m) != null).toList();
            if (metals != null && metals.isEmpty()) {
                layout.keep(LINE + 2 + ASSEMBLY_H);
                layout.place(LINE + 2, y -> new HeadingLine(Component.translatable("guide.metallurgia.recipe.unknown"), y));
                ItemStack bench = benchItem(result);
                layout.place(ASSEMBLY_H, y -> new UnknownElement(bench, y));
                continue;
            }
            List<List<Cell>> variants = new ArrayList<>();
            List<ItemStack> results = metals == null ? forgedVariants(kind) : forgedIn(kind, metals);
            for (ItemStack stack : results) variants.add(assemblyCells(result, stack.get(ModDataComponents.CAST_METAL.get())));
            placeAssembly(layout, Component.translatable(result.getDescriptionId()), result, variants, results);
        }
    }

    /**
     * The alloys: hidden until one of an alloy's metals is found, then a hint (not the recipe), and once the
     * player has found all of its metals (or made the alloy), its proportions; a fusion also tells its catalyst.
     * The hidden ones are one line at the end, not counted.
     */
    private void layoutAlloys(Layout layout) {
        boolean hidden = false;
        for (Alloy alloy : ModAlloys.ALLOYS) {
            boolean made = creative || discovered.contains(alloy.result().id())
                    || alloy.ingredients().stream().allMatch(i -> discovered.contains(i.metal().id()));
            boolean hinted = made || alloy.ingredients().stream().anyMatch(i -> discovered.contains(i.metal().id()));
            if (!hinted) {
                hidden = true;
                continue;
            }
            Component body;
            if (made) {
                MutableComponent parts = Component.empty();
                for (int i = 0; i < alloy.ingredients().size(); i++) {
                    Alloy.Ingredient part = alloy.ingredients().get(i);
                    if (i > 0) parts.append(" · ");
                    parts.append(part.min() + "–" + part.max() + "% ").append(Component.translatable("metal.metallurgia." + part.metal().id()));
                }
                var fusion = Fusions.of(alloy.result());
                if (fusion != null) parts.append(" · ").append(Component.translatable("guide.metallurgia.alloy.catalyst",
                        Component.translatable(fusion.catalyst().getDescriptionId())));
                body = parts;
            } else {
                body = Component.translatable("guide.metallurgia.alloy." + alloy.result().id() + ".hint").withColor(NOTE_COLOR).withStyle(ChatFormatting.ITALIC);
            }
            layout.y += 4;
            layout.keep(LINE + 4 + font.split(body, textW()).size() * LINE); // the name stays on the page of its text
            layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("metal.metallurgia." + alloy.result().id()), y));
            layout.text(body);
        }
        if (hidden) {
            layout.y += 4;
            layout.text(Component.translatable("guide.metallurgia.alloy.unknown").withColor(LOCKED_COLOR).withStyle(ChatFormatting.ITALIC));
        }
    }

    /**
     * The fusions the player knows (both materials found, or the fusion made; creative: all): the mix on the
     * Metalworking Table, the crucible (heat, catalyst) and the 4 armor pieces and 3 weapons it makes.
     */
    private void layoutFusions(Layout layout) {
        if (minecraft.level == null) return;
        var registries = minecraft.level.registryAccess();
        boolean hidden = false;
        for (var fusion : Fusions.all()) {
            Metal metal = fusion.result();
            boolean known = creative || discovered.contains(metal.id())
                    || discovered.contains(fusion.a().id()) && discovered.contains(fusion.b().id());
            if (!known) {
                hidden = true;
                continue;
            }
            layout.y += 4;
            RecipeDisplay mix = recipes.get(GuideBook.mixRecipe(metal));
            layout.keep(LINE + 4 + (mix == null ? 0 : recipeHeight(mix) + 8)); // the name stays with its mix
            layout.place(LINE + 4, y -> new HeadingLine(Component.translatable("metal.metallurgia." + metal.id()), y));
            if (mix != null) layout.place(recipeHeight(mix) + 8, y -> new RecipeElement(mix, y));
            layout.text(Component.translatable("guide.metallurgia.fusion.crucible",
                    Crucibles.meltingPoint(registries, metal), Component.translatable(fusion.catalyst().getDescriptionId())));
            layout.y += 3;
            // Its armor, weapons, scepter and shield as bench recipes, each once known (same rules as every metal).
            if (ForgedStats.stats(registries, metal) != null) {
                List<ForgedKind> kinds = new ArrayList<>(Fusions.ARMOR);
                kinds.addAll(fusion.weapons());
                kinds.addAll(Fusions.GEAR);
                for (ForgedKind kind : kinds) placeKnownIn(layout, kind, metal);
            }
        }
        if (hidden) {
            layout.y += 4;
            layout.text(Component.translatable("guide.metallurgia.fusion.unknown").withColor(LOCKED_COLOR).withStyle(ChatFormatting.ITALIC));
        }
    }

    /** Bench recipes of bows, crossbows and arrows, in the usual metals (their parts drawn with the real pieces). */
    private void layoutBench(Layout layout, List<Supplier<Item>> items) {
        if (minecraft.level == null) return;
        assemblyIntro(layout);
        var registries = minecraft.level.registryAccess();
        for (var supplier : items) {
            Item result = supplier.get();
            AssemblyRecipe recipe = GuideRecipes.recipe(registries, result);
            if (recipe == null) continue;
            List<List<Cell>> variants = new ArrayList<>();
            List<ItemStack> results = new ArrayList<>();
            for (Metal metal : shownMetals()) {
                ItemStack stack = new ItemStack(result, recipe.count());
                if (result instanceof ForgedArrowItem) ForgedArrowItem.setMetal(stack, metal);
                else ForgedBows.apply(stack, metal, 30, registries);
                List<Cell> cells = assemblyCells(result, metal);
                if (cells.isEmpty()) continue;
                variants.add(cells);
                results.add(stack);
            }
            if (variants.isEmpty()) continue;
            layout.y += 2;
            placeAssembly(layout, Component.translatable(result.getDescriptionId()), result, variants, results);
        }
    }

    /** The wings, all in one bench recipe that goes through the materials. */
    private void layoutWings(Layout layout) {
        if (minecraft.level == null) return;
        var registries = minecraft.level.registryAccess();
        List<List<Cell>> variants = new ArrayList<>();
        List<ItemStack> results = new ArrayList<>();
        Item first = null;
        for (var entry : ModItems.ACCESSORIES.entrySet()) {
            if (entry.getKey().cosmeticSlotIndex() != Accessories.WINGS_SLOT) continue;
            Item item = entry.getValue().get();
            AssemblyRecipe recipe = GuideRecipes.recipe(registries, item);
            if (recipe == null) continue;
            List<Cell> cells = assemblyCells(item, recipe.metal().orElse(Metal.IGNITE));
            if (cells.isEmpty()) continue;
            if (first == null) first = item;
            variants.add(cells);
            results.add(new ItemStack(item));
        }
        if (first != null) placeAssembly(layout, Component.translatable("guide.metallurgia.cosmetics.wings"), first, variants, results);
    }

    /** Height of a bench recipe drawing: the parts row, then the bench and the item. */
    private static final int ASSEMBLY_H = 54;

    /**
     * A bench recipe as it is really made: the parts side by side, the bench that puts them together and the item;
     * under it, what to do at the bench and where each metal part comes from (its mold, its metal, the anvil).
     */
    private void placeAssembly(Layout layout, @Nullable Component heading, Item result, List<List<Cell>> variants, List<ItemStack> results) {
        AssemblyRecipe recipe = minecraft.level == null ? null : GuideRecipes.recipe(minecraft.level.registryAccess(), result);
        placeAssembly(layout, heading, result, variants, results, recipe == null ? List.of() : partNotes(recipe));
    }

    /** A bench recipe with these notes under it (where each part comes from). */
    private void placeAssembly(Layout layout, @Nullable Component heading, Item result, List<List<Cell>> variants, List<ItemStack> results,
                               List<Component> notes) {
        if (variants.isEmpty() || variants.get(0).isEmpty() || results.size() != variants.size()) return;
        if (heading != null) {
            layout.keep(LINE + 2 + ASSEMBLY_H); // the name stays on the page of its recipe
            layout.place(LINE + 2, y -> new HeadingLine(heading, y));
        }
        ItemStack bench = benchItem(result);
        layout.place(ASSEMBLY_H, y -> new AssemblyElement(variants, results, bench, y));
        for (Component note : notes) layout.text(note);
        layout.y += 4;
    }

    /**
     * The gems chapter: every bench recipe whose main part the Lapidary Table cuts (armor, blades, tool and weapon heads),
     * with the same rules as the metals: drawn in the gems and crystals the player has cut that part in (or made the item in),
     * "???" before that (fantasy pieces in crystals only).
     */
    private void layoutGemRecipes(Layout layout) {
        if (minecraft.level == null) return;
        var registries = minecraft.level.registryAccess();
        var registry = registries.lookup(ModRegistries.ASSEMBLY);
        if (registry.isEmpty()) return;
        layout.y += 4;
        layout.text(Component.translatable("guide.metallurgia.gems.recipes"));
        layout.y += 4;
        List<AssemblyRecipe> list = new ArrayList<>();
        for (var holder : registry.get().listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            if (recipe.metal().isEmpty() && recipe.result() instanceof ForgedItem
                    && Gems.CUTS.contains(recipe.mainShape().identifier().getPath())) list.add(recipe);
        }
        list.sort(Comparator.comparingInt(r -> ((ForgedItem) r.result()).kind().ordinal()));
        for (AssemblyRecipe recipe : list) {
            ForgedKind kind = ((ForgedItem) recipe.result()).kind();
            List<Metal> usable = GuideRecipes.knownMetals(registries, kind, discovered, creative).stream()
                    .filter(g -> g.isGem() && ForgedStats.stats(registries, g) != null && (!kind.isFantasy() || g.isLegendary())).toList();
            if (usable.isEmpty()) {
                layout.y += 2;
                placeUnknown(layout, recipe.result());
                continue;
            }
            List<ItemStack> results = forgedIn(kind, usable);
            List<List<Cell>> variants = new ArrayList<>();
            for (ItemStack stack : results) variants.add(gemCells(recipe, stack.get(ModDataComponents.CAST_METAL.get())));
            layout.y += 2;
            placeAssembly(layout, Component.translatable(recipe.result().getDescriptionId()), recipe.result(), variants, results, gemPartNotes(recipe));
        }
    }

    /** A recipe not known yet: "???" and the bench it is made at. */
    private void placeUnknown(Layout layout, Item result) {
        layout.keep(LINE + 2 + ASSEMBLY_H);
        layout.place(LINE + 2, y -> new HeadingLine(Component.translatable("guide.metallurgia.recipe.unknown"), y));
        ItemStack bench = benchItem(result);
        layout.place(ASSEMBLY_H, y -> new UnknownElement(bench, y));
    }

    /** The bench recipe of this item in one metal, once the player knows it (cast its main part or made it); "???" before. */
    private void placeKnownIn(Layout layout, ForgedKind kind, Metal metal) {
        Item result = ModItems.FORGED.get(kind).get();
        var registries = minecraft.level.registryAccess();
        if (GuideRecipes.recipe(registries, result) == null) return;
        layout.y += 2;
        if (!GuideRecipes.knows(registries, kind, metal, discovered, creative)) {
            placeUnknown(layout, result);
            return;
        }
        List<ItemStack> results = forgedIn(kind, List.of(metal));
        if (results.isEmpty()) return;
        placeAssembly(layout, Component.translatable(result.getDescriptionId()), result, List.of(assemblyCells(result, metal)), results);
    }

    private static boolean gemCut(ResourceKey<MoldShape> shape) {
        return Gems.CUTS.contains(shape.identifier().getPath());
    }

    /** The parts of a recipe in this gem: the parts a gem can be cut into in the gem, the others (a shield's handle) in iron. */
    private static List<Cell> gemCells(AssemblyRecipe recipe, Metal gem) {
        List<Cell> cells = new ArrayList<>();
        cells.add(new Cell(benchPiece(gem, recipe.mainShape(), true), null, recipe.mainCount()));
        for (AssemblyRecipe.Extra extra : recipe.extras()) {
            if (extra.shape().isPresent()) {
                var shape = extra.shape().get();
                cells.add(new Cell(benchPiece(gemCut(shape) ? gem : Metal.IRON, shape, true), null, extra.count()));
            } else {
                extra.ingredient().ifPresent(i -> cells.add(new Cell(null, i.display(), extra.count())));
            }
        }
        return cells;
    }

    /** Where each part of a gem recipe comes from: "• Plate: Lapidary Table · 2 gems", or its mold for a metal part. */
    private List<Component> gemPartNotes(AssemblyRecipe recipe) {
        List<Component> notes = new ArrayList<>();
        var registries = minecraft.level.registryAccess();
        var shapes = registries.lookup(ModRegistries.MOLD_SHAPE);
        if (shapes.isEmpty()) return notes;
        BiConsumer<ResourceKey<MoldShape>, String> add = (key, suffix) -> {
            Component name = MoldItem.shapeName(key);
            MutableComponent line = gemCut(key)
                    ? Component.translatable("guide.metallurgia.part.cut", name, Gems.cost(registries, key.identifier().getPath()))
                    : shapes.get().get(key).map(h -> h.value().pieces() > 1
                            ? Component.translatable("guide.metallurgia.part.small", name, h.value().clayCost(), h.value().amount(), h.value().pieces())
                            : Component.translatable("guide.metallurgia.part.mold", name, h.value().clayCost(), h.value().amount())).orElse(null);
            if (line == null) return;
            if (suffix != null) line.append(Component.translatable(suffix));
            notes.add(line);
        };
        add.accept(recipe.mainShape(), recipe.mainCount() > 1 ? "guide.metallurgia.part.same_gem" : null);
        for (AssemblyRecipe.Extra extra : recipe.extras()) {
            extra.shape().ifPresent(key -> add.accept(key, gemCut(key) ? "guide.metallurgia.part.gem_or_metal" : "guide.metallurgia.part.any_metal"));
        }
        return notes;
    }

    /** The bench that puts this item together, as an icon. */
    private static ItemStack benchItem(Item result) {
        return new ItemStack(switch (BenchStation.of(result)) {
            case WEAPONS -> ModItems.SMITHING_BENCH.get();
            case ARMOR -> ModItems.ARMOR_BENCH.get();
            case ARCHERY -> ModItems.ARCHERY_BENCH.get();
        });
    }

    /** How to read the bench recipes that follow (once per list). */
    private void assemblyIntro(Layout layout) {
        layout.text(Component.translatable("guide.metallurgia.part.how"));
        layout.y += 4;
    }

    /** Whether the metal parts of this recipe must be beaten on the anvil first (not arrowheads nor one-metal decor). */
    private static boolean needsAnvil(AssemblyRecipe recipe) {
        return recipe.metal().isEmpty() && !(recipe.result() instanceof ForgedArrowItem);
    }

    /** Where each metal part comes from: "• Plate: 2-clay mold, 180 mB of metal, then the anvil, all of one metal". */
    private List<Component> partNotes(AssemblyRecipe recipe) {
        List<Component> notes = new ArrayList<>();
        var shapes = minecraft.level.registryAccess().lookup(ModRegistries.MOLD_SHAPE);
        if (shapes.isEmpty()) return notes;
        String moldKey = needsAnvil(recipe) ? "guide.metallurgia.part.mold" : "guide.metallurgia.part.cast";
        BiConsumer<ResourceKey<MoldShape>, String> add = (key, suffix) ->
                shapes.get().get(key).ifPresent(holder -> {
                    var shape = holder.value();
                    Component name = MoldItem.shapeName(key);
                    MutableComponent line = shape.pieces() > 1
                            ? Component.translatable("guide.metallurgia.part.small", name, shape.clayCost(), shape.amount(), shape.pieces())
                            : Component.translatable(moldKey, name, shape.clayCost(), shape.amount());
                    if (suffix != null) line.append(Component.translatable(suffix));
                    notes.add(line);
                });
        add.accept(recipe.mainShape(), recipe.mainCount() > 1 ? "guide.metallurgia.part.same_metal" : null);
        for (AssemblyRecipe.Extra extra : recipe.extras()) extra.shape().ifPresent(key -> add.accept(key, "guide.metallurgia.part.any_metal"));
        return notes;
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
            case GuideBook.Diagram diagram -> diagramHeight(diagram);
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

        /** Starts a new page unless the next {@code height} pixels still fit on this one. */
        void keep(int height) {
            if (y + height > textH() && y > 0) newPage();
        }

        void place(int height, IntFunction<Element> factory) {
            if (y + height > textH() && y > 0) newPage();
            current.add(factory.apply(y));
            y += height;
        }
    }

    // ---- drawing ----

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        super.extractBackground(graphics);
        // Leather cover with a lighter rim.
        graphics.fill(bookX - 3, bookY - 3, bookX + bookW + 3, bookY + bookH + 3, COVER_EDGE);
        graphics.fill(bookX - 1, bookY - 1, bookX + bookW + 1, bookY + bookH + 1, COVER_LIGHT);
        graphics.fill(bookX, bookY, bookX + bookW, bookY + bookH, COVER);
        // Sidebar strip (chapter list) on the cover.
        graphics.fill(bookX + 6, bookY + 6, bookX + SIDEBAR_W - 2, bookY + bookH - 6, 0xFF3A2212);
        // Two pages with a shadow towards the spine.
        drawPage(graphics, leftPageX, true);
        drawPage(graphics, rightPageX, false);
        graphics.outline(bookX + 2, bookY + 2, bookW - 4, bookH - 4, GILT);
        graphics.outline(bookX + 4, bookY + 4, bookW - 8, bookH - 8, 0x90B8923F);
        agePage(graphics, leftPageX, true);
        agePage(graphics, rightPageX, false);
    }

    /** Old paper: spots, edges darkened by time and a thin ruled frame. */
    private void agePage(GuiGraphicsExtractor graphics, int x, boolean left) {
        Random spots = new Random(left ? 17 : 43); // the same spots every frame
        for (int i = 0; i < 110; i++) {
            int size = 1 + spots.nextInt(4), sx = x + spots.nextInt(pageW - size), sy = pageY + spots.nextInt(pageH - size);
            graphics.fill(sx, sy, sx + size, sy + size, (0x0C + spots.nextInt(0x16)) << 24 | 0x6B4A20);
        }
        for (int i = 0; i < 5; i++) {
            int shade = (0x30 - i * 9) << 24 | 0x5A3A14;
            graphics.fill(x, pageY + i, x + pageW, pageY + i + 1, shade);
            graphics.fill(x, pageY + pageH - 1 - i, x + pageW, pageY + pageH - i, shade);
            graphics.fill(x + i, pageY, x + i + 1, pageY + pageH, shade);
            graphics.fill(x + pageW - 1 - i, pageY, x + pageW - i, pageY + pageH, shade);
        }
        graphics.outline(x + 5, pageY + 5, pageW - 10, pageH - 10, PAGE_RULE);
        for (int[] corner : new int[][]{{x + 5, pageY + 5}, {x + pageW - 6, pageY + 5}, {x + 5, pageY + pageH - 6}, {x + pageW - 6, pageY + pageH - 6}}) {
            graphics.fill(corner[0] - 1, corner[1] - 1, corner[0] + 2, corner[1] + 2, PAGE_RULE);
        }
    }

    private static void diamond(GuiGraphicsExtractor graphics, int x, int y, int color) {
        graphics.fill(x - 1, y - 2, x + 1, y + 3, color);
        graphics.fill(x - 2, y - 1, x + 2, y + 2, color);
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
    public void extractRenderState(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTick = graphics.partialTicks();
        placeNoteBoxes(); // before the widgets are drawn
        super.extractRenderState(graphics);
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
        if (search == null) graphics.text(font, Component.translatable("guide.metallurgia.index"), x, y, 0xFFF0D8A0, false); // the search box sits here
        y += 14;
        int current = currentChapter();
        int row = rowHeight();
        float iconScale = Math.min(1F, (row - 1) / 16F);
        int visible = visibleRows();
        List<Integer> rows = rows();
        sidebarScroll = Math.max(0, Math.min(sidebarScroll, rows.size() - visible));
        if (sidebarScroll > 0) graphics.text(font, "▲", bookX + SIDEBAR_W - 16, y - 12, 0xFFF0D8A0, false);
        if (sidebarScroll + visible < rows.size()) graphics.text(font, "▼", bookX + SIDEBAR_W - 16, y + visible * row, 0xFFF0D8A0, false);
        if (rows.isEmpty()) graphics.text(font, Component.translatable("guide.metallurgia.search.none"), x, y + 4, 0xFF8A7458, false);
        for (int r = sidebarScroll; r < rows.size() && r < sidebarScroll + visible; r++) {
            int i = rows.get(r);
            if (i <= -2) { // the heading of a section
                Component name = Component.translatable("guide.metallurgia.section." + GuideBook.SECTIONS.get(-2 - i).key());
                int top = y + (r - sidebarScroll) * row, right = bookX + SIDEBAR_W - 6, nameW = font.width(name), nameX = x + (right - x - nameW) / 2, mid = top + row / 2;
                graphics.text(font, name, nameX, top + (row - 8) / 2, 0xFFD8B25A, false);
                graphics.fill(x, mid, nameX - 4, mid + 1, 0xFF8A6A30);
                graphics.fill(nameX + nameW + 4, mid, right, mid + 1, 0xFF8A6A30);
                continue;
            }
            if (i < 0) { // the recipes found
                int rowTop = y + (r - sidebarScroll) * row;
                if (onResults()) graphics.fill(x - 2, rowTop, bookX + SIDEBAR_W - 4, rowTop + row, 0xFF6B4528);
                else if (mouseX >= x - 2 && mouseX < bookX + SIDEBAR_W - 4 && mouseY >= rowTop && mouseY < rowTop + row) graphics.fill(x - 2, rowTop, bookX + SIDEBAR_W - 4, rowTop + row, 0xFF553420);
                graphics.pose().pushMatrix();
                graphics.pose().translate(x, rowTop + (row - 16 * iconScale) / 2);
                graphics.pose().scale(iconScale, iconScale);
                graphics.item(new ItemStack(Items.CRAFTING_TABLE), 0, 0);
                graphics.pose().popMatrix();
                graphics.text(font, Component.translatable("guide.metallurgia.search.found", foundRecipes), x + 20, rowTop + (row - 8) / 2, 0xFFFFE8B0, false);
                continue;
            }
            Shown chapter = shown.get(i);
            int indent = chapter.material() && query.isBlank() ? 8 : 0; // material pages hang under Metals
            int rowY = y + (r - sidebarScroll) * row;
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
        if (onResults()) return -1; // the pages of a search belong to no chapter
        int current = 0;
        for (int i = 0; i < chapterStart.size(); i++) {
            if (chapterStart.get(i) <= spread + 1) current = i;
        }
        return current;
    }

    /** The chapter the left page belongs to (the right page may already start the next one). */
    private int currentChapterLeft() {
        if (onResults()) return -1;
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
                    graphics.pose().translate(x0 + (w - font.width(title.text()) * Math.min(1.5F, (float) w / Math.max(1, font.width(title.text())))) / 2, y0 + title.y());
                    float titleScale = Math.min(1.5F, (float) w / Math.max(1, font.width(title.text())));
                    graphics.pose().scale(titleScale, titleScale);
                    graphics.text(font, title.text(), 0, 0, TITLE, false);
                    graphics.pose().popMatrix();
                    int ruleX = x0 + w / 2, ruleY = y0 + title.y() + 16;
                    graphics.fill(x0 + 6, ruleY, ruleX - 6, ruleY + 1, HEADING);
                    graphics.fill(ruleX + 6, ruleY, x0 + w - 6, ruleY + 1, HEADING);
                    diamond(graphics, ruleX, ruleY, TITLE);
                }
                case HeadingLine heading -> {
                    int headingW = font.width(heading.text()), headingX = x0 + (w - headingW) / 2, headingY = y0 + heading.y() + 2;
                    graphics.text(font, heading.text(), headingX, headingY, HEADING, false);
                    diamond(graphics, headingX - 6, headingY + 3, HEADING);
                    diamond(graphics, headingX + headingW + 5, headingY + 3, HEADING);
                }
                case TextLine line -> graphics.text(font, line.text(), x0, y0 + line.y(), INK, false);
                case RecipeElement recipe -> {
                    int rw = recipeWidth(recipe.display());
                    drawRecipe(graphics, recipe.display(), x0 + (w - rw) / 2, y0 + recipe.y() + 4, mouseX, mouseY, context);
                }
                case DiagramElement diagram -> {
                    if (diagram.type().equals("order")) drawOrderDiagram(graphics, x0 + (w - 110) / 2, y0 + diagram.y(), mouseX, mouseY);
                    else if (diagram.type().endsWith("_build")) drawForgeBuild(graphics, x0, w, y0 + diagram.y(), diagram.type().equals("netherite_build"), mouseX, mouseY);
                    else drawHeatColors(graphics, x0, w, y0 + diagram.y());
                }
                case AnimationElement animation -> drawAnimation(graphics, animation, x0, y0, w);
                case ShowcaseElement showcase -> drawShowcase(graphics, showcase, x0, y0, w, mouseX, mouseY);
                case AssemblyElement assembly -> drawAssembly(graphics, assembly, x0, w, y0 + assembly.y() + 4, mouseX, mouseY, context);
                case GridElement grid -> drawGrid(graphics, grid, x0, y0 + grid.y(), w, mouseX, mouseY);
                case IconsElement icons -> drawIcons(graphics, icons, x0, y0 + icons.y(), w, mouseX, mouseY);
                case UnknownElement unknown -> drawUnknown(graphics, unknown, x0, w, y0 + unknown.y() + 4, mouseX, mouseY);
                case NoteElement note -> {
                    // A slightly darker area for the writing, with faint lines (the text box draws the words).
                    int top = y0 + note.y();
                    graphics.fill(x0 - 2, top, x0 + w + 2, top + note.height(), 0x18A07850);
                    for (int lineY = top + 13; lineY < top + note.height(); lineY += 9) graphics.fill(x0, lineY, x0 + w, lineY + 1, 0x30A07850);
                }
                case ImageElement image -> {
                    GuideBook.Image img = image.image();
                    int iw = img.width() * image.scale(), ih = img.height() * image.scale();
                    Identifier texture = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/gui/guide/" + img.name() + ".png");
                    graphics.blit(GuiPipeline.TEXTURED, texture, x0 + (w - iw) / 2, y0 + image.y() + 4,
                            0.0F, 0.0F, iw, ih, img.width(), img.height(), img.width(), img.height());
                }
            }
        }
    }

    private void drawFooter(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int y = bookY + bookH - FOOTER + 4;
        int first = firstPage(), end = endPage();
        String counter = (spread - first + 1) + "-" + Math.min(end - first, spread - first + 2) + " / " + (end - first);
        int pagesCenter = (leftPageX + rightPageX + pageW) / 2;
        graphics.text(font, counter, pagesCenter - font.width(counter) / 2, y + 3, 0xFFF0D8A0, false);
        if (spread > first) arrowButton(graphics, leftPageX, y, "◀", mouseX, mouseY);
        if (spread + 2 < end) arrowButton(graphics, rightPageX + pageW - 24, y, "▶", mouseX, mouseY);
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
        graphics.blit(GuiPipeline.TEXTURED, texture, ix, iy, 0.0F, 0.0F, iw, ih, anim.width(), anim.height(), anim.width(), anim.height());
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
        slot(graphics, display, x, y, mx, my, context, 1);
    }

    /** A recipe slot (the items it accepts take turns), showing {@code count} of them when more than one is needed. */
    private void slot(GuiGraphicsExtractor graphics, @Nullable SlotDisplay display, int x, int y, int mx, int my, ContextMap context, int count) {
        if (display == null) return;
        List<ItemStack> stacks = display.resolveForStacks(context);
        if (stacks.isEmpty()) return;
        ItemStack stack = stacks.get((int) (System.currentTimeMillis() / 1000 % stacks.size()));
        if (count > 1) stack = stack.copyWithCount(count);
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
        // Fantasy pieces exist only in legendary metals: show those instead.
        return forgedIn(kind, kind.isFantasy()
                ? Arrays.stream(Metal.values()).filter(Metal::isLegendary).filter(m -> ForgedStats.stats(minecraft.level.registryAccess(), m) != null).toList()
                : shownMetals());
    }

    /** A forged item at Common quality in each of these metals. */
    private List<ItemStack> forgedIn(ForgedKind kind, List<Metal> metals) {
        List<ItemStack> stacks = new ArrayList<>();
        for (Metal metal : metals) {
            if (!Fusions.allows(metal, kind)) continue; // fusions: their armor and 3 weapons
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

    /** The parts of the bench recipe of an item, as they go on the bench: metal parts in the given metal (already forged), other ingredients. */
    private List<Cell> assemblyCells(Item result, Metal metal) {
        List<Cell> cells = new ArrayList<>();
        if (minecraft.level == null) return cells;
        var registry = minecraft.level.registryAccess().lookup(ModRegistries.ASSEMBLY);
        if (registry.isEmpty()) return cells;
        for (var holder : registry.get().listElements().toList()) {
            AssemblyRecipe recipe = holder.value();
            if (recipe.result() != result) continue;
            boolean forged = needsAnvil(recipe);
            cells.add(new Cell(benchPiece(metal, recipe.mainShape(), forged), null, recipe.mainCount()));
            for (AssemblyRecipe.Extra extra : recipe.extras()) {
                if (extra.shape().isPresent()) cells.add(new Cell(benchPiece(metal, extra.shape().get(), forged), null, extra.count()));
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

    /** A material's pictures, side by side and bigger. */
    private void drawIcons(GuiGraphicsExtractor graphics, IconsElement icons, int x0, int y, int w, int mx, int my) {
        int size = 16 * icons.scale(), gap = 8;
        int total = icons.icons().size() * size + (icons.icons().size() - 1) * gap;
        int x = x0 + (w - total) / 2;
        for (ItemStack stack : icons.icons()) {
            graphics.fill(x - 2, y - 1, x + size + 2, y + size + 3, 0xFFE8D8B0);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y + 1);
            graphics.pose().scale(icons.scale(), icons.scale());
            graphics.item(stack, 0, 0);
            graphics.pose().popMatrix();
            if (mx >= x && mx < x + size && my >= y && my < y + size) hovered = stack;
            x += size + gap;
        }
    }

    /** A recipe not known yet, drawn like the known ones: "?" parts, the bench it is made at and a "?" item. */
    private void drawUnknown(GuiGraphicsExtractor graphics, UnknownElement unknown, int x0, int w, int y, int mx, int my) {
        int x = x0 + (w - (3 * 28 - 10)) / 2;
        for (int i = 0; i < 3; i++) {
            if (i > 0) graphics.text(font, "+", x - 5 - font.width("+") / 2, y + 5, 0xFF5A4A30, false);
            cell(graphics, x, y);
            graphics.text(font, "?", x + 9 - font.width("?") / 2, y + 5, 0xFF6A5A48, false);
            x += 28;
        }
        int bx = x0 + (w - 62) / 2, by = y + 30;
        icon(graphics, unknown.bench(), bx, by, mx, my);
        arrow(graphics, bx + 20, by + 4);
        int rx = bx + 46;
        graphics.fill(rx - 4, by - 4, rx + 20, by + 20, 0xFF8B6A40);
        cell(graphics, rx - 1, by - 1);
        graphics.text(font, "?", rx + 8 - font.width("?") / 2, by + 4, 0xFF6A5A48, false);
    }

    // ---- the player's notes on material pages ----

    /** Puts a text box over each note area on the open pages (and hides the others). */
    private void placeNoteBoxes() {
        Set<String> visible = new HashSet<>();
        for (int side = 0; side < 2; side++) {
            int page = spread + side;
            if (page < 0 || page >= pages.size()) continue;
            int pageX = side == 0 ? leftPageX : rightPageX;
            for (Element element : pages.get(page)) {
                if (!(element instanceof NoteElement note)) continue;
                MultiLineEditBox box = noteBoxes.computeIfAbsent(note.material(), this::noteBox);
                box.setRectangle(textW() + 4, note.height(), pageX + PAD - 2, pageY + PAD + note.y());
                box.setVisible(true);
                visible.add(note.material());
            }
        }
        noteBoxes.forEach((material, box) -> {
            if (visible.contains(material)) return;
            box.setVisible(false);
            if (getFocused() == box) setFocused(null);
        });
    }

    private MultiLineEditBox noteBox(String material) {
        MultiLineEditBox box = MultiLineEditBox.builder().setTextColor(INK).setCursorColor(INK).setTextShadow(false)
                .setShowBackground(false).setShowDecorations(false)
                .setPlaceholder(Component.translatable("guide.metallurgia.material.notes_hint").withColor(LOCKED_COLOR))
                .build(font, textW(), LINE * 4, Component.translatable("guide.metallurgia.material.notes"));
        box.setCharacterLimit(GuideProgress.NOTE_LIMIT);
        box.setValue(notes.getOrDefault(material, ""));
        box.setValueListener(text -> {
            notes.put(material, text);
            changedNotes.add(material);
        });
        addRenderableWidget(box);
        return box;
    }

    /** The book closes: what was written goes to the server. */
    @Override
    public void removed() {
        super.removed();
        if (!ClientPlayNetworking.canSend(GuideProgress.NotePayload.TYPE)) return;
        for (String material : changedNotes) ClientPlayNetworking.send(new GuideProgress.NotePayload(material, notes.getOrDefault(material, "")));
        changedNotes.clear();
    }

    /** A metal part as it goes on the bench: beaten on the anvil when the recipe asks for it. */
    private static ItemStack benchPiece(Metal metal, ResourceKey<MoldShape> shape, boolean forged) {
        ItemStack stack = CastPieces.cold(metal, shape);
        if (forged && stack.is(ModItems.CAST_PIECE.get())) stack.set(ModDataComponents.PIECE_STAGE.get(), PieceStage.FORGED);
        return stack;
    }

    /** A bench recipe: the parts side by side with "+" between them, then the bench → the item (not a crafting grid). */
    private void drawAssembly(GuiGraphicsExtractor graphics, AssemblyElement assembly, int x0, int w, int y, int mx, int my, ContextMap context) {
        int v = variant(assembly.variants().size());
        List<Cell> cells = assembly.variants().get(v);
        int n = cells.size();
        int x = x0 + Math.max(0, (w - (n * 28 - 10)) / 2);
        for (int i = 0; i < n; i++) {
            if (i > 0) graphics.text(font, "+", x - 5 - font.width("+") / 2, y + 5, 0xFF5A4A30, false);
            cell(graphics, x, y);
            Cell cell = cells.get(i);
            if (cell.stack() != null) {
                ItemStack stack = cell.stack().copyWithCount(cell.count());
                icon(graphics, stack, x + 1, y + 1, mx, my);
                graphics.itemDecorations(font, stack, x + 1, y + 1); // the count, drawn over the item like in a slot
            } else slot(graphics, cell.display(), x + 1, y + 1, mx, my, context, cell.count());
            x += 28;
        }
        // The bench that puts them together, then the finished item.
        int bx = x0 + (w - 62) / 2, by = y + 30;
        icon(graphics, assembly.bench(), bx, by, mx, my);
        arrow(graphics, bx + 20, by + 4);
        int rx = bx + 46;
        graphics.fill(rx - 4, by - 4, rx + 20, by + 20, 0xFF8B6A40);
        cell(graphics, rx - 1, by - 1);
        icon(graphics, assembly.results().get(v), rx, by, mx, my);
    }

    // ---- diagrams ----

    /** Height of a diagram on the page. */
    private static int diagramHeight(GuideBook.Diagram diagram) {
        return diagram.type().equals("order") ? 44 : diagram.type().endsWith("_build") ? BUILD_H : HeatColor.CHART_KEYS.length * 13 + 6;
    }

    private static final int BUILD_H = 108;
    /** Block icons drawn this big make a perspective: one block over and across moves the icon this much. */
    private static final float ISO_SCALE = 1.25F, ISO_ACROSS = 7.07F * ISO_SCALE, ISO_DEPTH = 3.54F * ISO_SCALE, ISO_UP = 8.66F * ISO_SCALE;

    /**
     * How to build a forge, in perspective and with the game's own blocks, numbered (the text after it says what each number is):
     * the 3x3 bed, the tuyere and bellows at its side, and the grill hanging from a pulley, worked by a crank on a chain.
     */
    private void drawForgeBuild(GuiGraphicsExtractor graphics, int x, int w, int y, boolean netherite, int mx, int my) {
        int ox = x + w / 2 - 12, oy = y + 70;
        ItemStack hearth = (netherite ? ModItems.NETHERITE_HEARTH : ModItems.FORGE_HEARTH).toStack();
        for (int sum = 0; sum <= 4; sum++) {
            for (int gx = 0; gx <= 2; gx++) {
                int gz = sum - gx;
                if (gz >= 0 && gz <= 2) isoBlock(graphics, hearth, ox, oy, gx, gz, 0, mx, my);
            }
        }
        int[] tuyere = isoBlock(graphics, ModItems.TUYERE.toStack(), ox, oy, 3.3F, 1, 0, mx, my);
        int[] bellows = isoBlock(graphics, (netherite ? ModItems.MECHANICAL_BELLOWS : ModItems.BELLOWS).toStack(), ox, oy, 4.8F, 1, 0, mx, my);
        if (netherite) isoBlock(graphics, new ItemStack(Items.REDSTONE_BLOCK), ox, oy, 6.3F, 1, 0, mx, my);
        int[] crank = isoBlock(graphics, ModItems.FORGE_CRANK.toStack(), ox, oy, 1, 4, 1, mx, my);
        int[] grill = isoBlock(graphics, ModItems.FORGE_GRILL.toStack(), ox, oy, 1, 1, 2.6F, mx, my);
        int[] pulley = isoBlock(graphics, ModItems.FORGE_PULLEY.toStack(), ox, oy, 1, 1, 5.4F, mx, my);
        dottedLine(graphics, pulley[0], pulley[1] + 8, grill[0], grill[1] - 2);
        dottedLine(graphics, crank[0] + 4, crank[1] - 6, pulley[0] - 7, pulley[1] + 2);
        buildNumber(graphics, 1, ox - 24, oy + 22);
        buildNumber(graphics, 2, tuyere[0] - 2, tuyere[1] - 18);
        buildNumber(graphics, 3, bellows[0] + 4, bellows[1] - 18);
        buildNumber(graphics, 4, pulley[0] + 12, pulley[1] - 6);
        buildNumber(graphics, 5, grill[0] + 13, grill[1] - 7);
        buildNumber(graphics, 6, crank[0] - 18, crank[1] - 4);
    }

    /** A block's icon at a place of the drawing; returns the middle of the icon on the screen. */
    private int[] isoBlock(GuiGraphicsExtractor graphics, ItemStack stack, int ox, int oy, float gx, float gz, float up, int mx, int my) {
        int sx = Math.round(ox + (gx - gz) * ISO_ACROSS), sy = Math.round(oy + (gx + gz) * ISO_DEPTH - up * ISO_UP);
        graphics.pose().pushMatrix();
        graphics.pose().translate(sx - 8 * ISO_SCALE, sy - 8 * ISO_SCALE);
        graphics.pose().scale(ISO_SCALE, ISO_SCALE);
        graphics.item(stack, 0, 0);
        graphics.pose().popMatrix();
        if (Math.abs(mx - sx) < 8 * ISO_SCALE && Math.abs(my - sy) < 8 * ISO_SCALE) hovered = stack;
        return new int[]{sx, sy};
    }

    /** A chain in the drawing. */
    private static void dottedLine(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1) {
        int steps = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) / 3);
        for (int i = 0; i <= steps; i++) {
            int px = x0 + (x1 - x0) * i / steps, py = y0 + (y1 - y0) * i / steps;
            graphics.fill(px, py, px + 2, py + 2, 0xFF5A5A5A);
        }
    }

    private void buildNumber(GuiGraphicsExtractor graphics, int number, int x, int y) {
        String text = String.valueOf(number);
        graphics.fill(x - 2, y - 2, x + font.width(text) + 1, y + 9, 0xFF6A3A12);
        graphics.text(font, text, x, y, 0xFFFFE8B0, false);
    }

    /** The heat colors: a glowing swatch per step, its name and about how hot it is. */
    private void drawHeatColors(GuiGraphicsExtractor graphics, int x, int w, int y) {
        for (int i = 0; i < HeatColor.CHART_KEYS.length; i++) {
            int temperature = HeatColor.CHART_TEMPERATURES[i];
            int color = 0xFF000000 | HeatColor.rgb(temperature);
            int top = y + 3 + i * 13;
            graphics.fill(x, top, x + 20, top + 11, 0xFF3A2A1A);
            graphics.fill(x + 1, top + 1, x + 19, top + 10, color);
            Component name = Component.translatable("guide.metallurgia.heat.color." + HeatColor.CHART_KEYS[i]);
            String degrees = "~" + String.format("%,d", temperature).replace(',', '.') + "°";
            // Name on the left, degrees on the right; both shrink if the page is narrow.
            float scale = Math.min(1F, (w - 26) / (float) (font.width(name) + font.width(degrees) + 6));
            graphics.pose().pushMatrix();
            graphics.pose().translate(x + 24, top + 2 + (1 - scale) * 4);
            graphics.pose().scale(scale, scale);
            graphics.text(font, name, 0, 0, INK, false);
            graphics.text(font, degrees, Math.round((w - 24) / scale) - font.width(degrees), 0, HEADING, false);
            graphics.pose().popMatrix();
        }
    }

    private void icon(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int mx, int my) {
        graphics.item(stack, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hovered = stack;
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
        int first = firstPage(), last = Math.max(first, (endPage() - 1) & ~1);
        spread = Math.max(first, Math.min(last, spread + delta * 2));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        // Chapter list.
        int x = bookX + 10, y = bookY + 26;
        if (mx >= x - 2 && mx < bookX + SIDEBAR_W - 4 && my >= y) {
            int row = (int) ((my - y) / rowHeight());
            int r = row + sidebarScroll;
            List<Integer> rows = rows();
            if (row >= 0 && row < visibleRows() && r < rows.size() && rows.get(r) > -2 && rows.get(r) < chapterStart.size()) {
                // Searching: straight to the recipes found, or to the page where the words are.
                int chapter = rows.get(r);
                spread = chapter < 0 ? searchStart : (query.isBlank() ? chapterStart.get(chapter) : resultPage.get(results.indexOf(chapter))) & ~1;
                return true;
            }
        }
        // Arrows.
        int fy = bookY + bookH - FOOTER + 4;
        if (my >= fy && my < fy + 14) {
            if (spread > firstPage() && mx >= leftPageX && mx < leftPageX + 24) {
                turn(-1);
                return true;
            }
            if (spread + 2 < endPage() && mx >= rightPageX + pageW - 24 && mx < rightPageX + pageW) {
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
        // Writing on a page: the keys go to the text (Escape still closes the book).
        if (getFocused() instanceof MultiLineEditBox && event.key() != InputConstants.KEY_ESCAPE) return super.keyPressed(event);
        // Searching: Enter opens the first chapter found; the other keys go to the box.
        if (getFocused() == search && search != null && event.key() != InputConstants.KEY_ESCAPE) {
            if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
                openFirstResult();
                return true;
            }
            return super.keyPressed(event);
        }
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
