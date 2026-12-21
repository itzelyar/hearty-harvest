# Hearty Harvest

A farming update for **Minecraft 26.2** (Forge 65.1.10): 4 new crops, 20 new foods, a Prep Table, a Cooking Pot with a recipe book, Food Pots and the Replanting enchantment.

## New crops
| Crop | How to get it | Plant |
|---|---|---|
| **Tomato** | Tomato Seeds from grass | Tomato Seeds |
| **Lettuce** | Lettuce Seeds from grass | Lettuce Seeds |
| **Onion** | Onions from grass | the Onion itself (like carrots) |
| **Corn** | Corn Seeds from grass | Corn Seeds |

Break grass for a small chance at any of them, just like wheat seeds. Ripe crops drop 1-3 of the crop plus seeds. You can also craft 1 Tomato into 2 Tomato Seeds, and 1 Corn into 2 Corn Seeds. Tomatoes grow on a stake, corn grows tall, lettuce grows into a leafy head and onions show their bulbs when they're ripe.

## Prep Table
A kitchen table with a cutting board. **Right-click it** to open a grid of **5 slots in a row**. Put foods in (any order), and the new food appears on the right. Shift-click the result to make as many as you can. Items left in the grid come back to you when you close it.

| Food | Ingredients |
|---|---|
| Salad | Bowl, Lettuce, Tomato, Onion |
| Fruit Salad | Bowl, Apple, Sweet Berries, Melon Slice |
| Sandwich | Bread, any cooked meat, Lettuce, Tomato |
| Burger | Bread, Cooked Beef, Lettuce, Tomato, Onion |
| Stuffed Potato | Baked Potato, Cooked Porkchop, Onion |
| Berry Toast (x2) | Bread, Sweet Berries, Sugar |
| Taco (x2) | Roasted Corn, any cooked meat, Lettuce, Tomato |

**Recipe:** Bowl + Iron Ingot on top, 4 planks under them.

## Cooking Pot
An iron pot. Put it **on top of heat**: a lit campfire, fire, a magma block, lava, or a lit furnace/smoker/blast furnace. Right-click it to open it: 6 ingredient slots, a **bowl slot** and the result slot. Soups and stews need a bowl in the bowl slot. Each dish takes 10 seconds, and the flame in the window lights up when there's heat. The pot bubbles while it's hot.

| Food | Ingredients |
|---|---|
| Tomato Soup | 2 Tomatoes, Onion + bowl |
| Corn Chowder | 2 Corn, Potato, Onion + bowl |
| Vegetable Stew | Carrot, Potato, Onion, Tomato, Lettuce + bowl |
| Beef Stew | Raw Beef, Potato, Carrot, Onion + bowl |
| Chicken Soup | Raw Chicken, Carrot, Onion, Lettuce + bowl |
| Fish Stew | Raw Cod or Salmon, Tomato, Onion, Potato + bowl |
| Pasta | Wheat, Egg, Tomato Sauce + bowl |
| Popcorn (x4) | 2 Corn |
| Tomato Sauce (x2) | 2 Tomatoes, Sugar |

**Recipe:** iron ingots in a U shape with a bucket in the middle.

### Recipe book
The Cooking Pot and the Prep Table both have a **green book button**. Click it to open a recipe book that works like the vanilla one:
- **Tabs** on the left: All, Soups & bowls, Meals, Snacks.
- **Search box** at the top: type to find a recipe by name.
- **Filter button** (top right): switch between all recipes and only the ones you can make right now.
- **Recipe grid**: **green** means you have everything, **red** means something's missing. Hover to see the name.
- **Click a recipe** and its ingredients move from your inventory into the slots for you (and a bowl into the bowl slot). If you're missing something, a see-through preview of the recipe shows in the slots instead.
- Page arrows at the bottom, or scroll the mouse wheel.

## Food Pot
A clay pot you place as a block and fill with food: up to **256 of one kind** (4 stacks).
- **Right-click with food** to put the whole stack in.
- **Right-click with an empty hand** to take 1 out. **Sneak** to take a full stack.
- You can see the food heap inside rise as it fills. Breaking the pot drops everything.

**Recipe:** bricks around the sides and bottom, a clay ball top-middle.

## Roasted Corn
Cook Corn in a furnace, smoker or on a campfire.

## Replanting enchantment
For **hoes** (enchanting table, villagers, loot). When you break a **fully grown** crop with a Replanting hoe and you have its seed in your inventory, a new crop is planted in the same spot right away, and one seed is used up. It works on wheat, carrots, potatoes, beetroot, nether wart and all the new crops.

## Building
The jar is built by GitHub Actions (`.github/workflows/build.yml`): open the **Actions** tab, then the newest run, and download **heartyharvest-jar**.
