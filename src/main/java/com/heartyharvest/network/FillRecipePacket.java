package com.heartyharvest.network;

import com.heartyharvest.food.FoodRecipe;
import com.heartyharvest.food.FoodRecipes;
import com.heartyharvest.menu.CookingPotMenu;
import com.heartyharvest.menu.PrepTableMenu;
import com.heartyharvest.menu.RecipeFiller;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.List;

/** Sent when you click a recipe in the recipe book: move its ingredients from your inventory into the grid. */
public record FillRecipePacket(int containerId, int recipeIndex) {
    public static final StreamCodec<RegistryFriendlyByteBuf, FillRecipePacket> STREAM_CODEC =
            StreamCodec.ofMember(FillRecipePacket::encode, FillRecipePacket::decode);

    public static void encode(FillRecipePacket message, RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(message.containerId);
        buf.writeVarInt(message.recipeIndex);
    }

    public static FillRecipePacket decode(RegistryFriendlyByteBuf buf) {
        return new FillRecipePacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(FillRecipePacket message, CustomPayloadEvent.Context context) {
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || player.containerMenu.containerId != message.containerId) return;
            if (player.containerMenu instanceof PrepTableMenu menu) {
                FoodRecipe recipe = get(FoodRecipes.prepTable(), message.recipeIndex);
                if (recipe != null) RecipeFiller.fill(menu, player, recipe, 0, PrepTableMenu.INPUTS, -1, PrepTableMenu.INV_START);
            } else if (player.containerMenu instanceof CookingPotMenu menu) {
                FoodRecipe recipe = get(FoodRecipes.cookingPot(), message.recipeIndex);
                if (recipe != null) RecipeFiller.fill(menu, player, recipe, 0, CookingPotMenu.INGREDIENTS, CookingPotMenu.BOWL, CookingPotMenu.INV_START);
            }
        });
        context.setPacketHandled(true);
    }

    private static FoodRecipe get(List<FoodRecipe> list, int i) {
        return i >= 0 && i < list.size() ? list.get(i) : null;
    }
}
