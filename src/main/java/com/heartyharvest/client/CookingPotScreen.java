package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipes;
import com.heartyharvest.menu.CookingPotMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {
    private static final Identifier TEXTURE = HeartyHarvest.id("textures/gui/cooking_pot.png");
    private final RecipeBookPanel book;

    public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.book = new RecipeBookPanel(FoodRecipes.cookingPot(), menu::availableItems, true);
    }

    private int bookX() { return Math.max(2, this.leftPos - RecipeBookPanel.WIDTH - 2); }
    private int buttonX() { return this.leftPos + 5; }
    private int buttonY() { return this.topPos + 34; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos, y = this.topPos;
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        // progress arrow (fills left to right)
        int w = menu.progress() * 24 / menu.cookTime();
        if (w > 0) g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 91, y + 26, 176, 14, w, 17, 256, 256);
        // flame: lit when there's heat under the pot
        if (menu.heated()) g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 49, y + 56, 176, 0, 14, 14, 256, 256);
        book.extractButton(g, buttonX(), buttonY(), mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        book.extract(g, this.font, bookX(), this.topPos, mouseX, mouseY);
        int x = this.leftPos, y = this.topPos;
        if (!menu.heated() && mouseX >= x + 49 && mouseX < x + 63 && mouseY >= y + 56 && mouseY < y + 70) {
            g.setTooltipForNextFrame(this.font, Component.translatable("gui.heartyharvest.needs_heat"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (book.click(event.x(), event.y(), bookX(), this.topPos, buttonX(), buttonY())) return true;
        return super.mouseClicked(event, doubleClick);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (book.scroll(mouseX, mouseY, bookX(), this.topPos, scrollY)) return true;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
