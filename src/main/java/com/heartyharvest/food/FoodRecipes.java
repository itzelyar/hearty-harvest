package com.heartyharvest.food;

import com.heartyharvest.HeartyHarvest;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** All the recipes for the Prep Table and the Cooking Pot. */
public final class FoodRecipes {
    private FoodRecipes() {}

    private static List<FoodRecipe> prep;
    private static List<FoodRecipe> pot;

    @SafeVarargs
    private static Supplier<List<Item>> any(Supplier<? extends Item>... items) {
        return () -> {
            List<Item> list = new ArrayList<>();
            for (Supplier<? extends Item> s : items) list.add(s.get());
            return list;
        };
    }

    private static Supplier<List<Item>> one(Supplier<? extends Item> item) {
        return () -> List.of(item.get());
    }

    private static Supplier<List<Item>> v(Item item) {
        return () -> List.of(item);
    }

    private static Supplier<List<Item>> cookedMeat() {
        return () -> List.of(Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_CHICKEN, Items.COOKED_MUTTON, Items.COOKED_RABBIT);
    }

    private static Supplier<List<Item>> rawFish() {
        return () -> List.of(Items.COD, Items.SALMON);
    }

    /** Prep Table: no cooking, just put the foods together. Up to 5 ingredients. */
    public static List<FoodRecipe> prepTable() {
        if (prep == null) {
            prep = List.of(
                new FoodRecipe(HeartyHarvest.SALAD::get, 1, false, List.of(v(Items.BOWL), one(HeartyHarvest.LETTUCE::get), one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.ONION::get))),
                new FoodRecipe(HeartyHarvest.FRUIT_SALAD::get, 1, false, List.of(v(Items.BOWL), v(Items.APPLE), v(Items.SWEET_BERRIES), v(Items.MELON_SLICE))),
                new FoodRecipe(HeartyHarvest.SANDWICH::get, 1, false, List.of(v(Items.BREAD), cookedMeat(), one(HeartyHarvest.LETTUCE::get), one(HeartyHarvest.TOMATO::get))),
                new FoodRecipe(HeartyHarvest.BURGER::get, 1, false, List.of(v(Items.BREAD), v(Items.COOKED_BEEF), one(HeartyHarvest.LETTUCE::get), one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.ONION::get))),
                new FoodRecipe(HeartyHarvest.STUFFED_POTATO::get, 1, false, List.of(v(Items.BAKED_POTATO), v(Items.COOKED_PORKCHOP), one(HeartyHarvest.ONION::get))),
                new FoodRecipe(HeartyHarvest.BERRY_TOAST::get, 2, false, List.of(v(Items.BREAD), v(Items.SWEET_BERRIES), v(Items.SUGAR))),
                new FoodRecipe(HeartyHarvest.TACO::get, 2, false, List.of(one(HeartyHarvest.ROASTED_CORN::get), cookedMeat(), one(HeartyHarvest.LETTUCE::get), one(HeartyHarvest.TOMATO::get)))
            );
        }
        return prep;
    }

    /** Cooking Pot: needs heat below. Soups and stews also need a bowl in the bowl slot. */
    public static List<FoodRecipe> cookingPot() {
        if (pot == null) {
            pot = List.of(
                new FoodRecipe(HeartyHarvest.TOMATO_SOUP::get, 1, true, List.of(one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.ONION::get))),
                new FoodRecipe(HeartyHarvest.CORN_CHOWDER::get, 1, true, List.of(one(HeartyHarvest.CORN::get), one(HeartyHarvest.CORN::get), v(Items.POTATO), one(HeartyHarvest.ONION::get))),
                new FoodRecipe(HeartyHarvest.VEGETABLE_STEW::get, 1, true, List.of(v(Items.CARROT), v(Items.POTATO), one(HeartyHarvest.ONION::get), one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.LETTUCE::get))),
                new FoodRecipe(HeartyHarvest.BEEF_STEW::get, 1, true, List.of(v(Items.BEEF), v(Items.POTATO), v(Items.CARROT), one(HeartyHarvest.ONION::get))),
                new FoodRecipe(HeartyHarvest.CHICKEN_SOUP::get, 1, true, List.of(v(Items.CHICKEN), v(Items.CARROT), one(HeartyHarvest.ONION::get), one(HeartyHarvest.LETTUCE::get))),
                new FoodRecipe(HeartyHarvest.FISH_STEW::get, 1, true, List.of(rawFish(), one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.ONION::get), v(Items.POTATO))),
                new FoodRecipe(HeartyHarvest.POPCORN::get, 4, false, List.of(one(HeartyHarvest.CORN::get), one(HeartyHarvest.CORN::get))),
                new FoodRecipe(HeartyHarvest.TOMATO_SAUCE::get, 2, false, List.of(one(HeartyHarvest.TOMATO::get), one(HeartyHarvest.TOMATO::get), v(Items.SUGAR))),
                new FoodRecipe(HeartyHarvest.PASTA::get, 1, true, List.of(v(Items.WHEAT), v(Items.EGG), one(HeartyHarvest.TOMATO_SAUCE::get)))
            );
        }
        return pot;
    }

    public static FoodRecipe find(List<FoodRecipe> recipes, Container c, int from, int to) {
        for (FoodRecipe r : recipes) if (r.match(c, from, to) != null) return r;
        return null;
    }
}
