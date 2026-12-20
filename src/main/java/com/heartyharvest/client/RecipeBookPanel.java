package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipe;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

/**
 * The recipe book: a panel on the left side of the screen that lists every recipe.
 * Recipes you can make right now (you have everything) get a green background.
 * Scroll with the mouse wheel or the arrows. Hover an item to see its name.
 */
public final class RecipeBookPanel {
    private static final Identifier TEXTURE = HeartyHarvest.id("textures/gui/recipe_book.png");
    public static final int WIDTH = 120, HEIGHT = 166;
    private static final int ROW_H = 20, ROWS = 6, LIST_TOP = 22;

    private final List<FoodRecipe> recipes;
    private final Supplier<List<ItemStack>> available;
    private final boolean showBowl;
    private boolean open;
    private int scroll;
    private int tick;

    public RecipeBookPanel(List<FoodRecipe> recipes, Supplier<List<ItemStack>> available, boolean showBowl) {
        this.recipes = recipes;
        this.available = available;
        this.showBowl = showBowl;
    }

    public boolean isOpen() { return open; }

    private int maxScroll() { return Math.max(0, recipes.size() - ROWS); }

    /** The book button sits on the GUI at (bx, by). */
    public void extractButton(GuiGraphicsExtractor g, int bx, int by, int mouseX, int mouseY) {
        boolean hover = inside(mouseX, mouseY, bx, by, 20, 18);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, bx, by, hover ? 140 : 120, 0, 20, 18, 256, 256);
    }

    public void extract(GuiGraphicsExtractor g, Font font, int x, int y, int mouseX, int mouseY) {
        if (!open) return;
        tick++;
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, WIDTH, HEIGHT, 256, 256);
        g.text(font, Component.translatable("gui.heartyharvest.recipes"), x + 8, y + 7, 0xFF3F2A14, false);

        List<ItemStack> have = available.get();
        ItemStack hovered = ItemStack.EMPTY;
        for (int row = 0; row < ROWS; row++) {
            int index = scroll + row;
            if (index >= recipes.size()) break;
            FoodRecipe recipe = recipes.get(index);
            int ry = y + LIST_TOP + row * ROW_H;
            boolean canMake = recipe.canMakeFrom(have);
            g.fill(x + 5, ry, x + WIDTH - 12, ry + ROW_H - 1, canMake ? 0x6047B04A : 0x30000000);

            // result, then "=", then the ingredients
            ItemStack result = recipe.result();
            g.item(result, x + 7, ry + 1);
            if (result.getCount() > 1) g.text(font, Component.literal("" + result.getCount()), x + 19, ry + 10, 0xFFFFFFFF, true);
            if (inside(mouseX, mouseY, x + 7, ry + 1, 16, 16)) hovered = result;
            g.text(font, Component.literal("="), x + 26, ry + 6, 0xFF3F2A14, false);

            List<ItemStack> ingredients = recipe.displayIngredients(tick);
            if (showBowl && recipe.needsBowl()) ingredients = new java.util.ArrayList<>(ingredients);
            if (showBowl && recipe.needsBowl()) ingredients.add(new ItemStack(Items.BOWL));
            int ix = x + 33;
            int size = ingredients.size() > 5 ? 12 : 14; // squeeze when there are 6
            for (ItemStack ing : ingredients) {
                g.pose().pushMatrix();
                g.pose().translate(ix, ry + 2);
                g.pose().scale(size / 16.0F, size / 16.0F);
                g.item(ing, 0, 0);
                g.pose().popMatrix();
                if (inside(mouseX, mouseY, ix, ry + 2, size, size)) hovered = ing;
                ix += size + 1;
            }
        }

        // scroll arrows
        int ax = x + WIDTH - 11;
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, ax, y + LIST_TOP, scroll > 0 ? 160 : 168, 0, 8, 8, 256, 256);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, ax, y + LIST_TOP + ROWS * ROW_H - 9, scroll < maxScroll() ? 160 : 168, 8, 8, 8, 256, 256);
        g.text(font, Component.literal((scroll + 1) + "-" + Math.min(recipes.size(), scroll + ROWS) + " / " + recipes.size()),
                x + 8, y + HEIGHT - 16, 0xFF6B5132, false);

        if (!hovered.isEmpty()) g.setTooltipForNextFrame(font, hovered, mouseX, mouseY);
    }

    /** Returns true if the click was used by the panel or its button. */
    public boolean click(double mouseX, double mouseY, int x, int y, int bx, int by) {
        if (inside(mouseX, mouseY, bx, by, 20, 18)) {
            open = !open;
            return true;
        }
        if (!open || !inside(mouseX, mouseY, x, y, WIDTH, HEIGHT)) return false;
        int ax = x + WIDTH - 11;
        if (inside(mouseX, mouseY, ax, y + LIST_TOP, 8, 8)) scroll = Math.max(0, scroll - 1);
        if (inside(mouseX, mouseY, ax, y + LIST_TOP + ROWS * ROW_H - 9, 8, 8)) scroll = Math.min(maxScroll(), scroll + 1);
        return true; // clicks on the panel never drop your item
    }

    public boolean scroll(double mouseX, double mouseY, int x, int y, double amount) {
        if (!open || !inside(mouseX, mouseY, x, y, WIDTH, HEIGHT)) return false;
        scroll = (int) Math.max(0, Math.min(maxScroll(), scroll - Math.signum(amount)));
        return true;
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
