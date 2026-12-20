package com.heartyharvest.menu;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipe;
import com.heartyharvest.food.FoodRecipes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Prep Table: 5 ingredient slots in a row and a result slot.
 * Put foods in, take the new food out. Items left in the grid go back to you when you close it.
 */
public class PrepTableMenu extends AbstractContainerMenu {
    public static final int INPUTS = 5;
    public static final int RESULT = 5;
    private static final int INV_START = 6, INV_END = 42;

    private final SimpleContainer grid = new SimpleContainer(INPUTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            PrepTableMenu.this.slotsChanged(this);
        }
    };
    private final SimpleContainer result = new SimpleContainer(1);
    private final ContainerLevelAccess access;
    private final Player player;

    /** Client side. */
    public PrepTableMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public PrepTableMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(HeartyHarvest.PREP_TABLE_MENU.get(), id);
        this.access = access;
        this.player = inventory.player;
        for (int i = 0; i < INPUTS; i++) {
            this.addSlot(new Slot(grid, i, 17 + i * 18, 35));
        }
        this.addSlot(new Slot(result, 0, 143, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
            @Override public void onTake(Player p, ItemStack stack) {
                consumeIngredients();
                super.onTake(p, stack);
            }
        });
        MenuSlots.addPlayerInventory(this::addSlot, inventory, 8, 84);
    }

    /** The recipe that matches what's in the grid right now, or null. */
    public FoodRecipe currentRecipe() {
        return FoodRecipes.find(FoodRecipes.prepTable(), grid, 0, INPUTS);
    }

    @Override
    public void slotsChanged(Container container) {
        if (container == grid) {
            FoodRecipe recipe = currentRecipe();
            result.setItem(0, recipe == null ? ItemStack.EMPTY : recipe.result());
            this.broadcastChanges();
        }
        super.slotsChanged(container);
    }

    private void consumeIngredients() {
        FoodRecipe recipe = currentRecipe();
        if (recipe == null) return;
        int[] used = recipe.match(grid, 0, INPUTS);
        if (used == null) return;
        for (int slot : used) grid.removeItem(slot, 1);
        slotsChanged(grid);
    }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        if (index == RESULT) {
            // shift-click the result: make as many as you can
            ItemStack made = ItemStack.EMPTY;
            for (int i = 0; i < 64 && slot.hasItem(); i++) {
                ItemStack stack = slot.getItem().copy();
                if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) break;
                if (made.isEmpty()) made = slot.getItem().copy();
                slot.onTake(p, slot.getItem());
            }
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < INPUTS) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, 0, INPUTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    @Override
    public boolean stillValid(Player p) {
        return stillValid(access, p, HeartyHarvest.PREP_TABLE.get());
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        this.access.execute((level, pos) -> this.clearContainer(p, grid));
    }

    /** Everything in the player's inventory plus the grid, for the recipe book's "you can make this" check. */
    public java.util.List<ItemStack> availableItems() {
        java.util.List<ItemStack> list = new java.util.ArrayList<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) list.add(player.getInventory().getItem(i));
        for (int i = 0; i < INPUTS; i++) list.add(grid.getItem(i));
        return list;
    }
}
