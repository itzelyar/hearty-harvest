package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipes;
import com.heartyharvest.menu.PrepTableMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class PrepTableScreen extends AbstractContainerScreen<PrepTableMenu> {
    private static final Identifier TEXTURE = HeartyHarvest.id("textures/gui/prep_table.png");
    private final RecipeBookPanel book;

    public PrepTableScreen(PrepTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.book = new RecipeBookPanel(FoodRecipes.prepTable(), menu::availableItems, false);
    }

    private int bookX() { return Math.max(2, this.leftPos - RecipeBookPanel.WIDTH - 2); }
    private int buttonX() { return this.leftPos + 7; }
    private int buttonY() { return this.topPos + 56; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        book.extractButton(g, buttonX(), buttonY(), mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        book.extract(g, this.font, bookX(), this.topPos, mouseX, mouseY);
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
