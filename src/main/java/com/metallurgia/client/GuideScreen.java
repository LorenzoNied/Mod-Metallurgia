package com.metallurgia.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.Metallurgia;
import com.metallurgia.guide.GuideBook;
import com.metallurgia.guide.OpenGuidePayload;
import com.metallurgia.registry.ModItems;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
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
 * The Smith's Manual screen. It uses the vanilla book background and lays the chapters
 * out automatically: text is wrapped to the page width and flows to the next page when
 * a page is full; recipes and diagrams take a fixed height. Page 0 is the index
 * (click a chapter to jump to it).
 */
public class GuideScreen extends Screen {
    private static final Identifier BOOK = Identifier.withDefaultNamespace("textures/gui/book.png");
    private static final int BOOK_W = 192;
    private static final int TEXT_X = 36, TEXT_Y = 30, TEXT_W = 114, TEXT_H = 128;
    private static final int LINE = 9, RECIPE_H = 78, DIAGRAM_H = 74, CHAIN_H = 30;
    private static final int TEXT_COLOR = 0xFF000000;

    /** Something placed on a page at a vertical offset. */
    private sealed interface Element permits TextLine, RecipeElement, DiagramElement, ImageElement, ChapterLink {}
    private record TextLine(FormattedCharSequence text, int y) implements Element {}
    private record RecipeElement(RecipeDisplay display, int y) implements Element {}
    private record DiagramElement(String type, int y) implements Element {}
    private record ImageElement(GuideBook.Image image, int y) implements Element {}
    private record ChapterLink(Component title, int page, int y) implements Element {}

    private final Map<Identifier, RecipeDisplay> recipes = new HashMap<>();
    private final List<List<Element>> pages = new ArrayList<>();
    private int page;
    private PageButton forward;
    private PageButton back;
    // Stack shown under the mouse this frame, for the tooltip.
    private @Nullable ItemStack hovered;

    public GuideScreen(OpenGuidePayload payload) {
        super(Component.translatable("item.metallurgia.guide_book"));
        payload.recipes().forEach(e -> recipes.put(e.id(), e.display()));
    }

    @Override
    protected void init() {
        layoutPages();
        int left = (width - BOOK_W) / 2;
        forward = addRenderableWidget(new PageButton(left + 116, 159, true, b -> turn(1), true));
        back = addRenderableWidget(new PageButton(left + 43, 159, false, b -> turn(-1), true));
        updateButtons();
    }

    private void turn(int delta) {
        page = Math.max(0, Math.min(pages.size() - 1, page + delta));
        updateButtons();
    }

    private void updateButtons() {
        forward.visible = page < pages.size() - 1;
        back.visible = page > 0;
    }

    // ---- layout ----

    private void layoutPages() {
        pages.clear();
        List<Element> index = new ArrayList<>();
        pages.add(index);
        List<int[]> links = new ArrayList<>(); // filled after the chapter pages are known

        for (GuideBook.Chapter chapter : GuideBook.CHAPTERS) {
            int firstPage = pages.size();
            links.add(new int[]{firstPage});
            Layout layout = new Layout();
            layout.text(Component.translatable(chapter.titleKey()).withStyle(ChatFormatting.BOLD, ChatFormatting.UNDERLINE));
            layout.y += 4;
            for (GuideBook.Block block : chapter.blocks()) {
                switch (block) {
                    case GuideBook.Text text -> {
                        for (String paragraph : Component.translatable("guide.metallurgia." + text.key()).getString().split("\n")) {
                            layout.text(Component.literal(paragraph));
                        }
                        layout.y += 4;
                    }
                    case GuideBook.Recipe recipe -> {
                        RecipeDisplay display = recipes.get(recipe.id());
                        if (display != null) layout.fixed(RECIPE_H, y -> new RecipeElement(display, y));
                    }
                    case GuideBook.Diagram diagram -> layout.fixed(diagram.type().equals("brick_chain") ? CHAIN_H : DIAGRAM_H,
                            y -> new DiagramElement(diagram.type(), y));
                    case GuideBook.Image image -> layout.fixed(image.height() + 4, y -> new ImageElement(image, y));
                }
            }
        }

        // Index page: title and one clickable line per chapter.
        index.add(new TextLine(Component.translatable("guide.metallurgia.index").withStyle(ChatFormatting.BOLD).getVisualOrderText(), 0));
        int y = 16;
        for (int i = 0; i < GuideBook.CHAPTERS.size(); i++) {
            Component title = Component.literal((i + 1) + ". ").append(Component.translatable(GuideBook.CHAPTERS.get(i).titleKey()));
            index.add(new ChapterLink(title, links.get(i)[0], y));
            y += LINE + 3;
        }
    }

    /** Places elements top to bottom and opens a new page when one does not fit. */
    private final class Layout {
        List<Element> current;
        int y;

        Layout() {
            newPage();
        }

        void newPage() {
            current = new ArrayList<>();
            pages.add(current);
            y = 0;
        }

        void text(Component component) {
            List<FormattedCharSequence> lines = font.split(component, TEXT_W);
            if (lines.isEmpty()) {
                y += LINE / 2;
                return;
            }
            for (FormattedCharSequence line : lines) {
                if (y + LINE > TEXT_H) newPage();
                current.add(new TextLine(line, y));
                y += LINE;
            }
        }

        void fixed(int height, java.util.function.IntFunction<Element> factory) {
            if (y + height > TEXT_H) newPage();
            current.add(factory.apply(y));
            y += height;
        }
    }

    // ---- drawing ----

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int left = (width - BOOK_W) / 2;
        int x0 = left + TEXT_X, y0 = 2 + TEXT_Y;
        hovered = null;
        ContextMap context = SlotDisplayContext.fromLevel(minecraft.level);

        for (Element element : pages.get(page)) {
            switch (element) {
                case TextLine line -> graphics.text(font, line.text(), x0, y0 + line.y(), TEXT_COLOR, false);
                case ChapterLink link -> {
                    boolean over = mouseX >= x0 && mouseX < x0 + TEXT_W && mouseY >= y0 + link.y() && mouseY < y0 + link.y() + LINE;
                    graphics.text(font, link.title().copy().withStyle(over ? ChatFormatting.DARK_RED : ChatFormatting.DARK_BLUE),
                            x0, y0 + link.y(), TEXT_COLOR, false);
                }
                case RecipeElement recipe -> drawRecipe(graphics, recipe.display(), x0, y0 + recipe.y(), mouseX, mouseY, context);
                case DiagramElement diagram -> {
                    if (diagram.type().equals("brick_chain")) drawBrickChain(graphics, x0, y0 + diagram.y(), mouseX, mouseY);
                    else drawFurnaceDiagram(graphics, x0, y0 + diagram.y(), mouseX, mouseY);
                }
                case ImageElement image -> {
                    GuideBook.Image img = image.image();
                    Identifier texture = Identifier.fromNamespaceAndPath(Metallurgia.MODID, "textures/gui/guide/" + img.name() + ".png");
                    graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x0 + (TEXT_W - img.width()) / 2, y0 + image.y() + 2,
                            0.0F, 0.0F, img.width(), img.height(), img.width(), img.height());
                }
            }
        }
        String pageText = (page + 1) + " / " + pages.size();
        graphics.text(font, pageText, left + 148 - font.width(pageText), 18, TEXT_COLOR, false);
        if (hovered != null && !hovered.isEmpty()) {
            graphics.setTooltipForNextFrame(font, hovered, mouseX, mouseY);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BOOK, (width - BOOK_W) / 2, 2, 0.0F, 0.0F, BOOK_W, BOOK_W, 256, 256);
    }

    /** Crafting grid (3x3) or furnace (input + fuel), an arrow, and the result. */
    private void drawRecipe(GuiGraphicsExtractor graphics, RecipeDisplay display, int x, int y, int mx, int my, ContextMap context) {
        // Metalworking Table recipes use a 4x4 grid; the result moves right to make room.
        int n = gridSize(display);
        int resultX = x + n * 18 + 24, resultY = y + n * 9 - 8;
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
            case FurnaceRecipeDisplay furnace -> {
                cell(graphics, x + 19, y + 1);
                slot(graphics, furnace.ingredient(), x + 20, y + 2, mx, my, context);
                slot(graphics, furnace.craftingStation(), x + 20, y + 20, mx, my, context);
                cell(graphics, x + 19, y + 37);
                slot(graphics, furnace.fuel(), x + 20, y + 38, mx, my, context);
                arrow(graphics, x + 58, y + 23);
            }
            default -> graphics.text(font, "?", x, y, TEXT_COLOR, false);
        }
        cell(graphics, resultX - 1, resultY - 1);
        // The result cell is drawn last, then the result on top of it.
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
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                cell(graphics, x + col * 18, y + row * 18);
            }
        }
    }

    private static void cell(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF8B7355);
        graphics.fill(x + 1, y + 1, x + 17, y + 17, 0xFFD9C9A3);
    }

    private void arrow(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(font, "→", x + 4, y, 0xFF5A4A30, false);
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

    /** Clay + sand -> furnace clay -> (fired) furnace brick -> (x4) furnace bricks block, as icons with arrows. */
    private void drawBrickChain(GuiGraphicsExtractor graphics, int x, int y, int mx, int my) {
        icon(graphics, new ItemStack(Items.CLAY_BALL), x, y + 2, mx, my);
        graphics.text(font, "+", x + 17, y + 6, 0xFF5A4A30, false);
        icon(graphics, new ItemStack(Items.SAND), x + 22, y + 2, mx, my);
        arrow(graphics, x + 36, y + 6);
        icon(graphics, ModItems.FURNACE_CLAY.toStack(), x + 48, y + 2, mx, my);
        arrow(graphics, x + 62, y + 6);
        graphics.text(font, Component.translatable("guide.metallurgia.diagram.fire"), x + 60, y + 19, 0xFF8A3A10, false);
        icon(graphics, ModItems.FURNACE_BRICK.toStack(), x + 74, y + 2, mx, my);
        arrow(graphics, x + 86, y + 6);
        graphics.text(font, "x4", x + 89, y + 19, 0xFF5A4A30, false);
        icon(graphics, ModItems.FURNACE_BRICKS.toStack(), x + 98, y + 2, mx, my);
    }

    private void icon(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int mx, int my) {
        graphics.item(stack, x, y);
        if (mx >= x && mx < x + 16 && my >= y && my < y + 16) hovered = stack;
    }

    /** The two layers of the smallest furnace, drawn with the real blocks' icons. */
    private void drawFurnaceDiagram(GuiGraphicsExtractor graphics, int x, int y, int mx, int my) {
        ItemStack brick = ModItems.FURNACE_BRICKS.toStack();
        ItemStack[][] base = {{brick, brick, brick}, {brick, brick, brick}, {brick, ModItems.FIREBOX.toStack(), brick}};
        ItemStack[][] body = {{brick, brick, brick}, {brick, ItemStack.EMPTY, brick}, {brick, ModItems.FURNACE_CONTROLLER.toStack(), brick}};
        layer(graphics, Component.translatable("guide.metallurgia.diagram.body"), body, x, y, mx, my);
        layer(graphics, Component.translatable("guide.metallurgia.diagram.base"), base, x + 60, y, mx, my);
        graphics.text(font, Component.translatable("guide.metallurgia.diagram.front"), x, y + 66, 0xFF5A4A30, false);
    }

    private void layer(GuiGraphicsExtractor graphics, Component label, ItemStack[][] cells, int x, int y, int mx, int my) {
        graphics.text(font, label, x, y, TEXT_COLOR, false);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int cx = x + col * 17, cy = y + 10 + row * 17;
                graphics.fill(cx, cy, cx + 17, cy + 17, 0xFF8B7355);
                graphics.fill(cx + 1, cy + 1, cx + 16, cy + 16, 0xFFD9C9A3);
                ItemStack stack = cells[row][col];
                if (!stack.isEmpty()) {
                    graphics.item(stack, cx, cy);
                    if (mx >= cx && mx < cx + 16 && my >= cy && my < cy + 16) hovered = stack;
                }
            }
        }
    }

    // ---- input ----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int x0 = (width - BOOK_W) / 2 + TEXT_X, y0 = 2 + TEXT_Y;
        for (Element element : pages.get(page)) {
            if (element instanceof ChapterLink link && event.x() >= x0 && event.x() < x0 + TEXT_W
                    && event.y() >= y0 + link.y() && event.y() < y0 + link.y() + LINE) {
                page = link.page();
                updateButtons();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
