package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipe;
import com.heartyharvest.network.FillRecipePacket;
import com.heartyharvest.network.Network;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * A recipe book that looks and works like the vanilla one:
 * category tabs on the left, a search box, a "show only what I can make" toggle,
 * a 5x4 grid of recipes (green = you have everything, red = you don't) and page arrows.
 * Clicking a recipe moves its ingredients from your inventory into the grid; if you're missing
 * something it shows a see-through "ghost" of the recipe in the slots instead.
 */
public final class RecipeBookPanel {
    private static final Identifier TEXTURE = HeartyHarvest.id("textures/gui/recipe_book.png");
    public static final int WIDTH = 147, HEIGHT = 166;
    private static final int COLS = 5, ROWS = 4, PER_PAGE = COLS * ROWS;

    private enum Category { ALL, BOWLS, MEALS, SNACKS }

    private final List<FoodRecipe> recipes;
    private final Supplier<List<ItemStack>> available;
    private final AbstractContainerMenu menu;
    private final int gridStart, bowlSlot, resultSlot;
    private final ItemStack[] tabIcons;
    private EditBox search;

    private boolean open;
    private boolean craftableOnly;
    private Category category = Category.ALL;
    private int page;
    private int tick;
    private FoodRecipe ghost;

    public RecipeBookPanel(List<FoodRecipe> recipes, Supplier<List<ItemStack>> available, AbstractContainerMenu menu,
                           int gridStart, int bowlSlot, int resultSlot, ItemStack allIcon, boolean startOpen) {
        this.recipes = recipes;
        this.available = available;
        this.menu = menu;
        this.gridStart = gridStart;
        this.bowlSlot = bowlSlot;
        this.resultSlot = resultSlot;
        this.open = startOpen;
        this.tabIcons = new ItemStack[] {allIcon, new ItemStack(HeartyHarvest.TOMATO_SOUP.get()),
                new ItemStack(HeartyHarvest.BURGER.get()), new ItemStack(HeartyHarvest.POPCORN.get())};
    }

    public boolean isOpen() { return open; }

    /** The search box; the screen adds it as a widget. */
    public EditBox createSearch(Font font, int x, int y) {
        search = new EditBox(font, x + 26, y + 14, 78, 10, Component.translatable("gui.heartyharvest.search"));
        search.setMaxLength(40);
        search.setBordered(false);
        search.setTextColor(0xFFFFFFFF);
        search.setHint(Component.translatable("gui.heartyharvest.search").withStyle(s -> s.withColor(0xFF808080)));
        search.visible = open;
        return search;
    }

    public void moveTo(int x, int y) {
        if (search != null) {
            search.setX(x + 26);
            search.setY(y + 14);
            search.visible = open;
        }
    }

    public boolean searchFocused() {
        return open && search != null && search.isFocused();
    }

    public EditBox search() { return search; }

    // ------------------------------------------------------------------ which recipes to show

    private static Category categoryOf(FoodRecipe r) {
        boolean bowl = r.needsBowl();
        for (int i = 0; i < r.size(); i++) if (r.options(i).contains(Items.BOWL)) bowl = true;
        if (bowl) return Category.BOWLS;
        FoodProperties food = r.result().get(DataComponents.FOOD);
        return food != null && food.nutrition() >= 9 ? Category.MEALS : Category.SNACKS;
    }

    private List<FoodRecipe> visible(List<ItemStack> have) {
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        List<FoodRecipe> out = new ArrayList<>();
        for (FoodRecipe r : recipes) {
            if (category != Category.ALL && categoryOf(r) != category) continue;
            if (!query.isEmpty() && !r.result().getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)) continue;
            if (craftableOnly && !r.canMakeFrom(have)) continue;
            out.add(r);
        }
        return out;
    }

    private int pages(int count) {
        return Math.max(1, (count + PER_PAGE - 1) / PER_PAGE);
    }

    // ------------------------------------------------------------------ drawing

    /** The green book button on the pot/table window. */
    public void extractButton(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, bx, by, 20, 18);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, bx, by, hover ? 172 : 152, 110, 20, 18, 256, 256);
    }

    /** Drawn in the background pass, so the search box widget appears on top. */
    public void extractPanel(GuiGraphicsExtractor g, Font font, int x, int y, int mouseX, int mouseY) {
        if (!open) return;
        tick++;
        // tabs (behind the panel's left edge)
        for (int i = 0; i < 4; i++) {
            boolean sel = category.ordinal() == i;
            int tx = x - 30 - (sel ? 2 : 0), ty = y + 3 + i * 28;
            g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, tx, ty, sel ? 187 : 152, 42, 35, 27, 256, 256);
            g.item(tabIcons[i], tx + 9, ty + 5);
        }
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, WIDTH, HEIGHT, 256, 256);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 110, y + 11, craftableOnly ? 178 : 152, 26, 26, 16, 256, 256);

        List<ItemStack> have = available.get();
        List<FoodRecipe> list = visible(have);
        int pages = pages(list.size());
        if (page >= pages) page = pages - 1;
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            if (index >= list.size()) break;
            FoodRecipe r = list.get(index);
            int bx = x + 11 + (i % COLS) * 25, by = y + 31 + (i / COLS) * 25;
            boolean can = r.canMakeFrom(have);
            g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, bx, by, can ? 152 : 177, 0, 25, 25, 256, 256);
            ItemStack result = r.result();
            g.item(result, bx + 4, by + 4);
            if (result.getCount() > 1) g.text(font, Component.literal(String.valueOf(result.getCount())), bx + 15, by + 13, 0xFFFFFFFF, true);
            if (inside(mouseX, mouseY, bx, by, 25, 25)) g.fill(bx + 1, by + 1, bx + 24, by + 24, 0x40FFFFFF);
        }
        if (list.isEmpty()) {
            g.text(font, Component.translatable("gui.heartyharvest.no_recipes"), x + 20, y + 80, 0xFFA0A0A0, false);
        }
        // page arrows and "1/2"
        if (pages > 1) {
            g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 38, y + 137, page > 0 ? 164 : 188, 70, 12, 17, 256, 256);
            g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 93, y + 137, page < pages - 1 ? 152 : 176, 70, 12, 17, 256, 256);
            String text = (page + 1) + "/" + pages;
            g.text(font, Component.literal(text), x + 73 - font.width(text) / 2, y + 141, 0xFFFFFFFF, false);
        }
    }

    /** Tooltips and the ghost recipe; drawn after the slots. */
    public void extractOverlay(GuiGraphicsExtractor g, Font font, int x, int y, int left, int top, int mouseX, int mouseY) {
        // ghost recipe in the empty slots
        if (ghost != null) {
            List<ItemStack> ings = ghost.displayIngredients(tick);
            for (int i = 0; i < ings.size(); i++) ghostItem(g, menu.getSlot(gridStart + i), ings.get(i), left, top);
            if (bowlSlot >= 0 && ghost.needsBowl()) ghostItem(g, menu.getSlot(bowlSlot), new ItemStack(Items.BOWL), left, top);
            ghostItem(g, menu.getSlot(resultSlot), ghost.result(), left, top);
        }
        if (!open) return;
        for (int i = 0; i < 4; i++) {
            if (inside(mouseX, mouseY, x - 30, y + 3 + i * 28, 32, 27)) {
                g.setTooltipForNextFrame(font, Component.translatable("gui.heartyharvest.tab." + Category.values()[i].name().toLowerCase(Locale.ROOT)), mouseX, mouseY);
            }
        }
        if (inside(mouseX, mouseY, x + 110, y + 11, 26, 16)) {
            g.setTooltipForNextFrame(font, Component.translatable(craftableOnly ? "gui.heartyharvest.show_all" : "gui.heartyharvest.show_craftable"), mouseX, mouseY);
        }
        List<FoodRecipe> list = visible(available.get());
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            if (index >= list.size()) break;
            int bx = x + 11 + (i % COLS) * 25, by = y + 31 + (i / COLS) * 25;
            if (inside(mouseX, mouseY, bx, by, 25, 25)) g.setTooltipForNextFrame(font, list.get(index).result(), mouseX, mouseY);
        }
    }

    private static void ghostItem(GuiGraphicsExtractor g, Slot slot, ItemStack stack, int left, int top) {
        if (slot.hasItem() || stack.isEmpty()) return;
        int sx = left + slot.x, sy = top + slot.y;
        g.item(stack, sx, sy);
        g.fill(sx, sy, sx + 16, sy + 16, 0x908B8B8B); // see-through look
    }

    // ------------------------------------------------------------------ input

    /** Returns true if the click was used by the book (or its button). bx/by = the book button on the window. */
    public boolean click(double mouseX, double mouseY, int x, int y, int bx, int by) {
        if (inside(mouseX, mouseY, bx, by, 20, 18)) {
            open = !open;
            if (!open) ghost = null;
            if (search != null) { search.visible = open; search.setFocused(false); }
            return true;
        }
        if (!open) return false;
        for (int i = 0; i < 4; i++) {
            if (inside(mouseX, mouseY, x - 32, y + 3 + i * 28, 34, 27)) {
                category = Category.values()[i];
                page = 0;
                return true;
            }
        }
        if (!inside(mouseX, mouseY, x, y, WIDTH, HEIGHT)) return false;
        if (search != null) search.setFocused(inside(mouseX, mouseY, x + 24, y + 12, 82, 14));
        if (inside(mouseX, mouseY, x + 110, y + 11, 26, 16)) {
            craftableOnly = !craftableOnly;
            page = 0;
            return true;
        }
        List<ItemStack> have = available.get();
        List<FoodRecipe> list = visible(have);
        int pages = pages(list.size());
        if (pages > 1 && inside(mouseX, mouseY, x + 38, y + 137, 12, 17) && page > 0) { page--; return true; }
        if (pages > 1 && inside(mouseX, mouseY, x + 93, y + 137, 12, 17) && page < pages - 1) { page++; return true; }
        for (int i = 0; i < PER_PAGE; i++) {
            int index = page * PER_PAGE + i;
            if (index >= list.size()) break;
            int rx = x + 11 + (i % COLS) * 25, ry = y + 31 + (i / COLS) * 25;
            if (inside(mouseX, mouseY, rx, ry, 25, 25)) {
                FoodRecipe r = list.get(index);
                ghost = r;
                if (r.canMakeFrom(have)) Network.sendToServer(new FillRecipePacket(menu.containerId, recipes.indexOf(r)));
                return true;
            }
        }
        return true; // clicks on the book never drop your item
    }

    public boolean scroll(double mouseX, double mouseY, int x, int y, double amount) {
        if (!open || !inside(mouseX, mouseY, x, y, WIDTH, HEIGHT)) return false;
        int pages = pages(visible(available.get()).size());
        page = (int) Math.max(0, Math.min(pages - 1, page - Math.signum(amount)));
        return true;
    }

    /** True if (mouseX, mouseY) is over the book, including the tabs. */
    public boolean isOver(double mouseX, double mouseY, int x, int y) {
        return open && (inside(mouseX, mouseY, x, y, WIDTH, HEIGHT) || inside(mouseX, mouseY, x - 32, y, 34, 4 * 28 + 3));
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
