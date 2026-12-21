package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipes;
import com.heartyharvest.menu.PrepTableMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class PrepTableScreen extends AbstractContainerScreen<PrepTableMenu> {
    private static final Identifier TEXTURE = HeartyHarvest.id("textures/gui/prep_table.png");
    private static boolean bookOpen; // remembered while the game is running, like vanilla
    private final RecipeBookPanel book;

    public PrepTableScreen(PrepTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.book = new RecipeBookPanel(FoodRecipes.prepTable(), menu::availableItems, menu, 0, -1, PrepTableMenu.RESULT, new ItemStack(HeartyHarvest.PREP_TABLE_ITEM.get()), bookOpen);
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = BookScreenHelper.windowLeft(this.width, this.imageWidth, book.isOpen());
        this.addRenderableWidget(book.createSearch(this.font, bookX(), this.topPos));
    }

    private int bookX() { return BookScreenHelper.bookLeft(this.leftPos); }
    private int buttonX() { return this.leftPos + 150; }
    private int buttonY() { return this.topPos + 58; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        book.extractPanel(g, this.font, bookX(), this.topPos, mouseX, mouseY);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        book.extractButton(g, buttonX(), buttonY(), mouseX, mouseY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        book.extractOverlay(g, this.font, bookX(), this.topPos, this.leftPos, this.topPos, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // the search box is a normal widget: let the screen give it focus
        if (book.isOpen() && book.search() != null && book.search().isMouseOver(event.x(), event.y())) {
            book.search().setFocused(true);
            return super.mouseClicked(event, doubleClick);
        }
        boolean wasOpen = book.isOpen();
        if (book.click(event.x(), event.y(), bookX(), this.topPos, buttonX(), buttonY())) {
            if (wasOpen != book.isOpen()) {
                bookOpen = book.isOpen();
                this.leftPos = BookScreenHelper.windowLeft(this.width, this.imageWidth, book.isOpen());
                book.moveTo(bookX(), this.topPos);
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // while typing in the search box, keys like E don't close the window
        if (book.searchFocused() && event.key() != 256) {
            book.search().keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (book.scroll(mouseX, mouseY, bookX(), this.topPos, scrollY)) return true;
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
        return super.hasClickedOutside(mouseX, mouseY, left, top) && !book.isOver(mouseX, mouseY, bookX(), this.topPos);
    }
}
