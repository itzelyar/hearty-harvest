package com.heartyharvest.menu;

import com.heartyharvest.HeartyHarvest;
import com.heartyharvest.block.CookingPotBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Cooking Pot: 6 ingredient slots (2 rows of 3), a bowl slot and a result slot. */
public class CookingPotMenu extends AbstractContainerMenu {
    private static final int POT_SLOTS = CookingPotBlockEntity.SLOTS;
    public static final int INV_START = POT_SLOTS, INV_END = POT_SLOTS + 36;
    public static final int INGREDIENTS = CookingPotBlockEntity.BOWL_SLOT; // menu slots 0-5
    public static final int BOWL = CookingPotBlockEntity.BOWL_SLOT;

    private final Container pot;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final Player player;

    /** Client side. */
    public CookingPotMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(POT_SLOTS), new SimpleContainerData(3), ContainerLevelAccess.NULL);
    }

    public CookingPotMenu(int id, Inventory inventory, Container pot, ContainerData data, ContainerLevelAccess access) {
        super(HeartyHarvest.COOKING_POT_MENU.get(), id);
        this.pot = pot;
        this.data = data;
        this.access = access;
        this.player = inventory.player;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                this.addSlot(new Slot(pot, col + row * 3, 30 + col * 18, 17 + row * 18));
            }
        }
        this.addSlot(new Slot(pot, CookingPotBlockEntity.BOWL_SLOT, 93, 55) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(Items.BOWL); }
        });
        this.addSlot(new Slot(pot, CookingPotBlockEntity.RESULT_SLOT, 124, 26) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        MenuSlots.addPlayerInventory(this::addSlot, inventory, 8, 84);
        this.addDataSlots(data);
    }

    public int progress() { return data.get(0); }
    public int cookTime() { return Math.max(1, data.get(1)); }
    public boolean heated() { return data.get(2) != 0; }

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < POT_SLOTS) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) return ItemStack.EMPTY;
        } else if (stack.is(Items.BOWL)) {
            if (!this.moveItemStackTo(stack, CookingPotBlockEntity.BOWL_SLOT, CookingPotBlockEntity.BOWL_SLOT + 1, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, 0, CookingPotBlockEntity.BOWL_SLOT, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player p) {
        return stillValid(access, p, HeartyHarvest.COOKING_POT.get());
    }

    public java.util.List<ItemStack> availableItems() {
        java.util.List<ItemStack> list = new java.util.ArrayList<>();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) list.add(player.getInventory().getItem(i));
        for (int i = 0; i < CookingPotBlockEntity.RESULT_SLOT; i++) list.add(pot.getItem(i));
        return list;
    }
}
