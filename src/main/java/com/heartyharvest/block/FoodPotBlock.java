package com.heartyharvest.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Food Pot: a clay pot you place down and fill with food (up to 4 stacks of one kind).
 * Right-click with food to put it in, right-click with an empty hand to take one out
 * (sneak to take a whole stack). FILL shows how full it is.
 */
public class FoodPotBlock extends BaseEntityBlock {
    public static final MapCodec<FoodPotBlock> CODEC = simpleCodec(FoodPotBlock::new);
    public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, 3);
    private static final VoxelShape SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 11, 13), Block.box(4, 11, 4, 12, 13, 12));

    public FoodPotBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FILL, 0));
    }

    @Override
    public MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoodPotBlockEntity(pos, state);
    }

    @Override
    public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.has(DataComponents.FOOD)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level.getBlockEntity(pos) instanceof FoodPotBlockEntity pot)) return InteractionResult.PASS;
        if (!pot.canAccept(stack)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!level.isClientSide()) {
            int moved = pot.insert(stack, stack.getCount());
            if (!player.hasInfiniteMaterials()) stack.shrink(moved);
            level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            showContents(player, pot);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FoodPotBlockEntity pot)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            if (!pot.isEmpty()) {
                ItemStack taken = pot.take(player.isShiftKeyDown() ? 64 : 1);
                if (!player.getInventory().add(taken)) player.drop(taken, false);
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 0.8F, 1.3F);
            }
            showContents(player, pot);
        }
        return InteractionResult.SUCCESS;
    }

    private static void showContents(Player player, FoodPotBlockEntity pot) {
        Component text = pot.isEmpty()
                ? Component.translatable("message.heartyharvest.food_pot.empty")
                : Component.translatable("message.heartyharvest.food_pot.contents", pot.getCount(), FoodPotBlockEntity.CAPACITY, pot.getStored().getHoverName());
        player.sendOverlayMessage(text);
    }
}
