package com.heartyharvest.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.function.Consumer;

final class MenuSlots {
    private MenuSlots() {}

    /** The usual 27 inventory slots + 9 hotbar slots. */
    static void addPlayerInventory(Consumer<Slot> add, Inventory inventory, int x, int y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                add.accept(new Slot(inventory, col + row * 9 + 9, x + col * 18, y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            add.accept(new Slot(inventory, col, x + col * 18, y + 58));
        }
    }
}
