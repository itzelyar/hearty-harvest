package com.heartyharvest.block;

import com.heartyharvest.HeartyHarvest;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

/** Stores one kind of food: the item (count 1) and how many there are. */
public class FoodPotBlockEntity extends BlockEntity {
    public static final int CAPACITY = 256; // 4 stacks

    private ItemStack stored = ItemStack.EMPTY; // count is always 1, the real amount is in count
    private int count;

    public FoodPotBlockEntity(BlockPos pos, BlockState state) {
        super(HeartyHarvest.FOOD_POT_BE.get(), pos, state);
    }

    public boolean isEmpty() { return count <= 0 || stored.isEmpty(); }
    public int getCount() { return count; }
    public ItemStack getStored() { return stored; }

    public boolean canAccept(ItemStack stack) {
        return count < CAPACITY && (isEmpty() || ItemStack.isSameItemSameComponents(stored, stack));
    }

    /** Puts up to {@code amount} of the stack in. Returns how many went in. */
    public int insert(ItemStack stack, int amount) {
        if (!canAccept(stack)) return 0;
        if (isEmpty()) { stored = stack.copyWithCount(1); count = 0; }
        int moved = Math.min(amount, CAPACITY - count);
        count += moved;
        changed();
        return moved;
    }

    public ItemStack take(int amount) {
        if (isEmpty()) return ItemStack.EMPTY;
        int n = Math.min(Math.min(amount, count), stored.getMaxStackSize());
        ItemStack out = stored.copyWithCount(n);
        count -= n;
        if (count <= 0) { stored = ItemStack.EMPTY; count = 0; }
        changed();
        return out;
    }

    /** Everything inside, as normal stacks (used when the pot is broken). */
    public List<ItemStack> allStacks() {
        List<ItemStack> out = new ArrayList<>();
        int left = count;
        while (!stored.isEmpty() && left > 0) {
            int n = Math.min(left, stored.getMaxStackSize());
            out.add(stored.copyWithCount(n));
            left -= n;
        }
        return out;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            int fill = isEmpty() ? 0 : count <= CAPACITY / 4 ? 1 : count <= CAPACITY * 3 / 4 ? 2 : 3;
            BlockState state = getBlockState();
            if (state.hasProperty(FoodPotBlock.FILL) && state.getValue(FoodPotBlock.FILL) != fill) {
                level.setBlock(worldPosition, state.setValue(FoodPotBlock.FILL, fill), 3);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!isEmpty()) {
            output.store("food", ItemStack.CODEC, stored);
            output.putInt("count", count);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        stored = input.read("food", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        count = stored.isEmpty() ? 0 : input.getIntOr("count", 0);
    }
}
