package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.block.CookingPotBlockEntity;
import com.heartyharvest.food.FoodRecipes;
import com.heartyharvest.menu.CookingPotMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {
    private static final Identifier TEXTURE = HeartyHarvest.id("textures/gui/cooking_pot.png");
    private static boolean bookOpen; // remembered while the game is running, like vanilla
    private final RecipeBookPanel book;

    public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.book = new RecipeBookPanel(FoodRecipes.cookingPot(), menu::availableItems, menu, 0, CookingPotMenu.BOWL, CookingPotBlockEntity.RESULT_SLOT, new ItemStack(HeartyHarvest.COOKING_POT_ITEM.get()), bookOpen);
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = BookScreenHelper.windowLeft(this.width, this.imageWidth, book.isOpen());
        this.addRenderableWidget(book.createSearch(this.font, bookX(), this.topPos));
    }

    private int bookX() { return BookScreenHelper.bookLeft(this.leftPos); }
    private int buttonX() { return this.leftPos + 5; }
    private int buttonY() { return this.topPos + 34; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        book.extractPanel(g, this.font, bookX(), this.topPos, mouseX, mouseY);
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
        book.extractOverlay(g, this.font, bookX(), this.topPos, this.leftPos, this.topPos, mouseX, mouseY);
        int x = this.leftPos, y = this.topPos;
        if (!menu.heated() && mouseX >= x + 49 && mouseX < x + 63 && mouseY >= y + 56 && mouseY < y + 70) {
            g.setTooltipForNextFrame(this.font, Component.translatable("gui.heartyharvest.needs_heat"), mouseX, mouseY);
        }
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
