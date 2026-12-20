package com.heartyharvest.food;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A shapeless food recipe: every ingredient must be in the grid exactly once, and nothing else.
 * Each ingredient can accept several items (for example "any cooked meat").
 * Items are looked up lazily (suppliers) so nothing touches the registries too early.
 */
public final class FoodRecipe {
    private final List<Supplier<List<Item>>> ingredients;
    private final Supplier<Item> result;
    private final int count;
    private final boolean needsBowl;

    public FoodRecipe(Supplier<Item> result, int count, boolean needsBowl, List<Supplier<List<Item>>> ingredients) {
        this.result = result;
        this.count = count;
        this.needsBowl = needsBowl;
        this.ingredients = ingredients;
    }

    public int size() { return ingredients.size(); }
    public boolean needsBowl() { return needsBowl; }
    public List<Item> options(int i) { return ingredients.get(i).get(); }
    public Item resultItem() { return result.get(); }
    public ItemStack result() { return new ItemStack(result.get(), count); }

    /** The first option of each ingredient, used for showing the recipe in the recipe book. */
    public List<ItemStack> displayIngredients(int tick) {
        List<ItemStack> out = new ArrayList<>();
        for (Supplier<List<Item>> ing : ingredients) {
            List<Item> opts = ing.get();
            out.add(new ItemStack(opts.get((tick / 20) % opts.size()))); // cycles through the options
        }
        return out;
    }

    /**
     * Checks slots [from, to) of the container. Returns, for each ingredient, which slot it uses,
     * or null if the recipe doesn't match (missing or extra items).
     */
    public int[] match(Container container, int from, int to) {
        List<Integer> filled = new ArrayList<>();
        for (int s = from; s < to; s++) if (!container.getItem(s).isEmpty()) filled.add(s);
        if (filled.size() != ingredients.size()) return null;
        int[] assign = new int[ingredients.size()];
        boolean[] used = new boolean[filled.size()];
        return solve(container, filled, used, assign, 0) ? assign : null;
    }

    private boolean solve(Container c, List<Integer> filled, boolean[] used, int[] assign, int i) {
        if (i == ingredients.size()) return true;
        List<Item> opts = ingredients.get(i).get();
        for (int k = 0; k < filled.size(); k++) {
            if (used[k]) continue;
            if (opts.contains(c.getItem(filled.get(k)).getItem())) {
                used[k] = true;
                assign[i] = filled.get(k);
                if (solve(c, filled, used, assign, i + 1)) return true;
                used[k] = false;
            }
        }
        return false;
    }

    /** True if the given list of stacks (e.g. a player's inventory) has every ingredient. */
    public boolean canMakeFrom(List<ItemStack> stacks) {
        List<ItemStack> pool = new ArrayList<>();
        for (ItemStack s : stacks) if (!s.isEmpty()) pool.add(s.copy());
        List<Item> needed = new ArrayList<>();
        for (Supplier<List<Item>> ing : ingredients) {
            boolean found = false;
            for (ItemStack s : pool) {
                if (!s.isEmpty() && ing.get().contains(s.getItem())) { s.shrink(1); found = true; break; }
            }
            if (!found) return false;
        }
        if (needsBowl) {
            for (ItemStack s : pool) if (!s.isEmpty() && s.is(net.minecraft.world.item.Items.BOWL)) return true;
            return false;
        }
        return true;
    }
}
