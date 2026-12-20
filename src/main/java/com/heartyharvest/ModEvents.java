package com.heartyharvest;

import com.heartyharvest.block.CookingPotBlockEntity;
import com.heartyharvest.block.FoodPotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.LogicalSide;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * - Replanting enchantment: break a fully grown crop with a Replanting hoe and, if you have the seed,
 *   a new crop is planted right away (one seed is used).
 * - Breaking a Cooking Pot or a Food Pot drops what's inside.
 */
public final class ModEvents {
    public static final ResourceKey<Enchantment> REPLANTING =
            ResourceKey.create(Registries.ENCHANTMENT, HeartyHarvest.id("replanting"));

    private record Replant(ServerLevel level, BlockPos pos, BlockState newState, Item seed) {}
    private static final java.util.Map<UUID, List<Replant>> PENDING = new java.util.concurrent.ConcurrentHashMap<>();

    private ModEvents() {}

    public static void register() {
        BlockEvent.BreakEvent.BUS.addListener(ModEvents::onBreak);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(ModEvents::onPlayerTick);
    }

    private static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        Player player = event.getPlayer();

        // drop the contents of our pots
        if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot) {
            Containers.dropContents(level, pos, pot.getItems());
        } else if (level.getBlockEntity(pos) instanceof FoodPotBlockEntity foodPot) {
            for (ItemStack stack : foodPot.allStacks()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            }
        }

        // Replanting
        if (player == null || player.isCreative()) return;
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) return;
        var enchantment = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(REPLANTING);
        if (enchantment.isEmpty() || EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), tool) <= 0) return;

        BlockState replant = null;
        if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
            replant = crop.getStateForAge(0);
        } else if (state.is(Blocks.NETHER_WART) && state.getValue(NetherWartBlock.AGE) >= 3) {
            replant = Blocks.NETHER_WART.defaultBlockState();
        }
        if (replant == null) return;
        Item seed = state.getBlock().asItem(); // wheat -> wheat seeds, carrots -> carrot, tomatoes -> tomato seeds...
        if (seed == null || seed == net.minecraft.world.item.Items.AIR) return;
        // the crop is still there right now; plant the new one on the player's next tick
        PENDING.computeIfAbsent(player.getUUID(), k -> new ArrayList<>()).add(new Replant(level, pos.immutable(), replant, seed));
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.side() != LogicalSide.SERVER) return;
        Player player = event.player();
        List<Replant> list = PENDING.remove(player.getUUID());
        if (list == null) return;
        for (Replant r : list) {
            if (r.level() != player.level()) continue;
            if (!r.level().getBlockState(r.pos()).isAir()) continue;          // something else is there now
            if (!r.newState().canSurvive(r.level(), r.pos())) continue;       // no farmland / soul sand anymore
            if (!useOne(player.getInventory(), r.seed())) continue;          // no seed: nothing happens
            r.level().setBlock(r.pos(), r.newState(), 3);
            r.level().playSound(null, r.pos(), SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private static boolean useOne(Inventory inventory, Item item) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }
}
