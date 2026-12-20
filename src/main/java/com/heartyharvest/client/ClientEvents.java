package com.heartyharvest.client;

import com.heartyharvest.HeartyHarvest;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Connects the menus to their screens. */
@Mod.EventBusSubscriber(modid = HeartyHarvest.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(HeartyHarvest.PREP_TABLE_MENU.get(), PrepTableScreen::new);
            MenuScreens.register(HeartyHarvest.COOKING_POT_MENU.get(), CookingPotScreen::new);
        });
    }
}
