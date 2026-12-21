package com.heartyharvest.block;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.food.FoodRecipe;
import com.heartyharvest.food.FoodRecipes;
import com.heartyharvest.menu.CookingPotMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Holds the pot's items and cooks the recipe in it, 10 seconds per dish, while there is heat below. */
public class CookingPotBlockEntity extends BlockEntity implements MenuProvider {
    public static final int SLOTS = 8;            // 0-5 ingredients, 6 bowl, 7 result
    public static final int BOWL_SLOT = 6;
    public static final int RESULT_SLOT = 7;
    public static final int COOK_TIME = 200;

    final SimpleContainer items = new SimpleContainer(SLOTS) {
        @Override
        public void setChanged() {
            super.setChanged();
            CookingPotBlockEntity.this.setChanged(); // save the pot when its items change
        }
    };
    private int progress;
    private boolean heated;

    private final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? progress : i == 1 ? COOK_TIME : (heated ? 1 : 0); }
        @Override public void set(int i, int value) { if (i == 0) progress = value; else if (i == 2) heated = value != 0; }
        @Override public int getCount() { return 3; }
    };

    public CookingPotBlockEntity(BlockPos pos, BlockState state) {
        super(HeartyHarvest.COOKING_POT_BE.get(), pos, state);
    }

    public SimpleContainer getItems() {
        return items;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CookingPotBlockEntity pot) {
        boolean hot = CookingPotBlock.isHeated(level, pos);
        if (hot != state.getValue(CookingPotBlock.HEATED)) {
            level.setBlock(pos, state.setValue(CookingPotBlock.HEATED, hot), 3);
        }
        pot.heated = hot;

        FoodRecipe recipe = FoodRecipes.find(FoodRecipes.cookingPot(), pot.items, 0, BOWL_SLOT);
        if (hot && recipe != null && pot.canCook(recipe)) {
            pot.progress++;
            if (pot.progress >= COOK_TIME) {
                pot.cook(recipe);
                pot.progress = 0;
            }
            pot.setChanged();
        } else if (pot.progress > 0) {
            pot.progress = recipe == null ? 0 : Math.max(0, pot.progress - 2); // cools down slowly without heat
            pot.setChanged();
        }
    }

    private boolean canCook(FoodRecipe recipe) {
        if (recipe.needsBowl() && !items.getItem(BOWL_SLOT).is(Items.BOWL)) return false;
        ItemStack out = items.getItem(RESULT_SLOT);
        ItemStack result = recipe.result();
        if (out.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize();
    }

    private void cook(FoodRecipe recipe) {
        int[] used = recipe.match(items, 0, BOWL_SLOT);
        if (used == null) return;
        for (int slot : used) items.removeItem(slot, 1);
        if (recipe.needsBowl()) items.removeItem(BOWL_SLOT, 1);
        ItemStack out = items.getItem(RESULT_SLOT);
        if (out.isEmpty()) items.setItem(RESULT_SLOT, recipe.result());
        else out.grow(recipe.result().getCount());
    }

    // ------------------------------------------------------------------ menu

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.heartyharvest.cooking_pot");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CookingPotMenu(id, inventory, items, data, ContainerLevelAccess.create(level, worldPosition));
    }

    // ------------------------------------------------------------------ saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = items.getItem(i);
            if (!stack.isEmpty()) output.store("slot" + i, ItemStack.CODEC, stack);
        }
        output.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < SLOTS; i++) {
            items.setItem(i, input.read("slot" + i, ItemStack.CODEC).orElse(ItemStack.EMPTY));
        }
        progress = input.getIntOr("progress", 0);
    }
}
