package com.heartyharvest;

import com.heartyharvest.block.CookingPotBlock;
import com.heartyharvest.block.CookingPotBlockEntity;
import com.heartyharvest.block.FoodPotBlock;
import com.heartyharvest.block.FoodPotBlockEntity;
import com.heartyharvest.block.ModCropBlock;
import com.heartyharvest.block.PrepTableBlock;
import com.heartyharvest.menu.CookingPotMenu;
import com.heartyharvest.menu.PrepTableMenu;
import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.Set;
import java.util.function.Supplier;

@Mod(HeartyHarvest.MODID)
public final class HeartyHarvest {
    public static final String MODID = "heartyharvest";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // ------------------------------------------------------------------ crops (blocks)
    public static final RegistryObject<Block> TOMATOES = crop("tomatoes", () -> HeartyHarvest.TOMATO_SEEDS.get());
    public static final RegistryObject<Block> LETTUCES = crop("lettuces", () -> HeartyHarvest.LETTUCE_SEEDS.get());
    public static final RegistryObject<Block> ONIONS = crop("onions", () -> HeartyHarvest.ONION.get());
    public static final RegistryObject<Block> CORN_CROP = crop("corn_crop", () -> HeartyHarvest.CORN_SEEDS.get());

    // ------------------------------------------------------------------ crops (items)
    public static final RegistryObject<Item> TOMATO = food("tomato", 3, 0.3F, false);
    public static final RegistryObject<Item> LETTUCE = food("lettuce", 2, 0.3F, false);
    public static final RegistryObject<Item> CORN = food("corn", 3, 0.3F, false);
    /** Onions are planted directly, like carrots and potatoes. */
    public static final RegistryObject<Item> ONION = ITEMS.register("onion", () -> new BlockItem(ONIONS.get(),
            props("onion").food(food(2, 0.3F))));
    public static final RegistryObject<Item> TOMATO_SEEDS = seeds("tomato_seeds", TOMATOES);
    public static final RegistryObject<Item> LETTUCE_SEEDS = seeds("lettuce_seeds", LETTUCES);
    public static final RegistryObject<Item> CORN_SEEDS = seeds("corn_seeds", CORN_CROP);

    // ------------------------------------------------------------------ Prep Table foods
    public static final RegistryObject<Item> SALAD = food("salad", 7, 0.6F, true);
    public static final RegistryObject<Item> FRUIT_SALAD = food("fruit_salad", 7, 0.6F, true);
    public static final RegistryObject<Item> SANDWICH = food("sandwich", 10, 0.8F, false);
    public static final RegistryObject<Item> BURGER = food("burger", 14, 0.9F, false);
    public static final RegistryObject<Item> STUFFED_POTATO = food("stuffed_potato", 10, 0.8F, false);
    public static final RegistryObject<Item> BERRY_TOAST = food("berry_toast", 6, 0.6F, false);
    public static final RegistryObject<Item> TACO = food("taco", 9, 0.8F, false);

    // ------------------------------------------------------------------ Cooking Pot foods
    public static final RegistryObject<Item> TOMATO_SOUP = food("tomato_soup", 8, 0.6F, true);
    public static final RegistryObject<Item> CORN_CHOWDER = food("corn_chowder", 10, 0.7F, true);
    public static final RegistryObject<Item> VEGETABLE_STEW = food("vegetable_stew", 12, 0.8F, true);
    public static final RegistryObject<Item> BEEF_STEW = food("beef_stew", 14, 0.9F, true);
    public static final RegistryObject<Item> CHICKEN_SOUP = food("chicken_soup", 12, 0.8F, true);
    public static final RegistryObject<Item> FISH_STEW = food("fish_stew", 12, 0.8F, true);
    public static final RegistryObject<Item> PASTA = food("pasta", 12, 0.8F, true);
    public static final RegistryObject<Item> POPCORN = food("popcorn", 2, 0.2F, false);
    public static final RegistryObject<Item> TOMATO_SAUCE = food("tomato_sauce", 2, 0.2F, false);
    /** Furnace / smoker / campfire. */
    public static final RegistryObject<Item> ROASTED_CORN = food("roasted_corn", 6, 0.6F, false);

    // ------------------------------------------------------------------ kitchen blocks
    public static final RegistryObject<Block> PREP_TABLE = BLOCKS.register("prep_table", () -> new PrepTableBlock(
            BlockBehaviour.Properties.of().setId(BLOCKS.key("prep_table")).mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> COOKING_POT = BLOCKS.register("cooking_pot", () -> new CookingPotBlock(
            BlockBehaviour.Properties.of().setId(BLOCKS.key("cooking_pot")).mapColor(MapColor.METAL).strength(2.0F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> FOOD_POT = BLOCKS.register("food_pot", () -> new FoodPotBlock(
            BlockBehaviour.Properties.of().setId(BLOCKS.key("food_pot")).mapColor(MapColor.TERRACOTTA_ORANGE).strength(1.0F).sound(SoundType.DECORATED_POT).noOcclusion()));

    public static final RegistryObject<Item> PREP_TABLE_ITEM = blockItem("prep_table", PREP_TABLE);
    public static final RegistryObject<Item> COOKING_POT_ITEM = blockItem("cooking_pot", COOKING_POT);
    public static final RegistryObject<Item> FOOD_POT_ITEM = blockItem("food_pot", FOOD_POT);

    public static final RegistryObject<BlockEntityType<CookingPotBlockEntity>> COOKING_POT_BE = BLOCK_ENTITIES.register("cooking_pot",
            () -> new BlockEntityType<>(CookingPotBlockEntity::new, Set.of(COOKING_POT.get())));
    public static final RegistryObject<BlockEntityType<FoodPotBlockEntity>> FOOD_POT_BE = BLOCK_ENTITIES.register("food_pot",
            () -> new BlockEntityType<>(FoodPotBlockEntity::new, Set.of(FOOD_POT.get())));

    public static final RegistryObject<MenuType<PrepTableMenu>> PREP_TABLE_MENU = MENUS.register("prep_table",
            () -> new MenuType<>(PrepTableMenu::new, FeatureFlags.VANILLA_SET));
    public static final RegistryObject<MenuType<CookingPotMenu>> COOKING_POT_MENU = MENUS.register("cooking_pot",
            () -> new MenuType<>(CookingPotMenu::new, FeatureFlags.VANILLA_SET));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("hearty_harvest", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.heartyharvest"))
            .withTabsBefore(CreativeModeTabs.FOOD_AND_DRINKS)
            .icon(() -> new ItemStack(BURGER.get()))
            .displayItems((params, out) -> {
                for (RegistryObject<Item> item : ITEMS.getEntries()) out.accept(item.get());
            })
            .build());

    // ------------------------------------------------------------------ helpers

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ITEMS.key(name));
    }

    private static FoodProperties food(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
    }

    private static RegistryObject<Item> food(String name, int nutrition, float saturation, boolean bowl) {
        return ITEMS.register(name, () -> {
            Item.Properties p = props(name).food(food(nutrition, saturation));
            if (bowl) p = p.stacksTo(16).usingConvertsTo(Items.BOWL); // you get the bowl back
            return new Item(p);
        });
    }

    private static RegistryObject<Item> seeds(String name, RegistryObject<Block> crop) {
        return ITEMS.register(name, () -> new BlockItem(crop.get(), props(name)));
    }

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), props(name)));
    }

    private static RegistryObject<Block> crop(String name, Supplier<Item> seed) {
        return BLOCKS.register(name, () -> new ModCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).setId(BLOCKS.key(name)), seed));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public HeartyHarvest(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        BLOCKS.register(modBusGroup);
        ITEMS.register(modBusGroup);
        BLOCK_ENTITIES.register(modBusGroup);
        MENUS.register(modBusGroup);
        TABS.register(modBusGroup);
        ModEvents.register();
        net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent.getBus(modBusGroup).addListener(event -> com.heartyharvest.network.Network.init());
    }
}
