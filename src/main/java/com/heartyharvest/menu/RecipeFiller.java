package com.heartyharvest.menu;

import com.heartyharvest.food.FoodRecipe;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Server side: puts a recipe's ingredients from the player's inventory into the grid (what the recipe book does). */
public final class RecipeFiller {
    private RecipeFiller() {}

    /**
     * @param gridStart, gridEnd  menu slot range of the ingredient grid
     * @param bowlSlot            menu slot of the bowl slot, or -1
     */
    public static void fill(AbstractContainerMenu menu, Player player, FoodRecipe recipe, int gridStart, int gridEnd, int bowlSlot, int invStart) {
        if (recipe.size() > gridEnd - gridStart) return;
        // everything you have: your inventory plus what's already in the grid
        List<ItemStack> have = new ArrayList<>();
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) have.add(inv.getItem(i));
        for (int s = gridStart; s < gridEnd; s++) have.add(menu.getSlot(s).getItem());
        if (bowlSlot >= 0) have.add(menu.getSlot(bowlSlot).getItem());
        if (!recipe.canMakeFrom(have)) return;

        // 1. put back what's in the grid
        for (int s = gridStart; s < gridEnd; s++) {
            Slot slot = menu.getSlot(s);
            if (slot.hasItem()) {
                ItemStack stack = slot.getItem().copy();
                slot.set(ItemStack.EMPTY);
                if (!inv.add(stack)) player.drop(stack, false);
            }
        }
        // 2. take one of each ingredient
        for (int i = 0; i < recipe.size(); i++) {
            ItemStack taken = takeOne(inv, recipe.options(i));
            if (taken.isEmpty()) break; // shouldn't happen, we checked above
            menu.getSlot(gridStart + i).set(taken);
        }
        // 3. a bowl, if the recipe needs one and the bowl slot is empty
        if (bowlSlot >= 0 && recipe.needsBowl() && !menu.getSlot(bowlSlot).hasItem()) {
            ItemStack bowl = takeOne(inv, List.of(Items.BOWL));
            if (!bowl.isEmpty()) menu.getSlot(bowlSlot).set(bowl);
        }
        menu.broadcastChanges();
    }

    private static ItemStack takeOne(Inventory inv, List<Item> options) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && options.contains(stack.getItem())) {
                return stack.split(1);
            }
        }
        return ItemStack.EMPTY;
    }
}
