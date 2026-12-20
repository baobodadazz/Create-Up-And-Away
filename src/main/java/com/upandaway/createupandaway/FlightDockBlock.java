package com.upandaway.createupandaway;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;

/** Standalone suit, reusable stand and legacy shaft mount. */
public final class FlightDockBlock extends KineticBlock implements IBE<FlightDockBlockEntity> {
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING =
            BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty MOUNTED = BooleanProperty.create("mounted");

    public FlightDockBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y).setValue(MOUNTED, false).setValue(FACING, Direction.NORTH));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AXIS, MOUNTED, FACING);
    }

    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override public Direction.Axis getRotationAxis(BlockState state) { return state.getValue(AXIS); }
    @Override public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction side) {
        return state.getValue(MOUNTED) ? side.getAxis() == state.getValue(AXIS) : side == Direction.UP;
    }
    @Override public Class<FlightDockBlockEntity> getBlockEntityClass() { return FlightDockBlockEntity.class; }
    @Override public BlockEntityType<? extends FlightDockBlockEntity> getBlockEntityType() {
        return (BlockEntityType<? extends FlightDockBlockEntity>) ModRegistry.DOCK_BE.get();
    }

    @Override protected RenderShape getRenderShape(BlockState state) {
        return state.getValue(MOUNTED) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL;
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(MOUNTED)) {
            boolean eastWest = state.getValue(FACING).getAxis() == Direction.Axis.X;
            return net.minecraft.world.phys.shapes.Shapes.or(Block.box(6, 12, 6, 10, 16, 10),
                    eastWest ? Block.box(3, 0, 1, 13, 12, 15) : Block.box(1, 0, 3, 15, 12, 13));
        }
        return switch (state.getValue(AXIS)) {
            case X -> Block.box(0, 6, 6, 16, 10, 10);
            case Y -> Block.box(6, 0, 6, 10, 16, 10);
            case Z -> Block.box(6, 6, 0, 10, 10, 16);
        };
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
                                                        BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModRegistry.FLIGHT_SUIT.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof FlightDockBlockEntity dock) || !dock.getSuit().isEmpty())
            return ItemInteractionResult.FAIL;
        if (!level.isClientSide()) {
            dock.insert(stack.copyWithCount(1));
            if (!player.isCreative()) stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof FlightDockBlockEntity dock && !dock.getSuit().isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack output = dock.extract();
                if (!player.addItem(output)) player.drop(output, false);
                if (state.is(ModRegistry.PLACED_SUIT.get())) {
                    level.removeBlock(pos, false);
                } else if (state.getValue(MOUNTED)) {
                    level.setBlock(pos, AllBlocks.SHAFT.getDefaultState().setValue(AXIS, state.getValue(AXIS)), Block.UPDATE_ALL);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override protected List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        if (state.is(ModRegistry.PLACED_SUIT.get())) return List.of();
        // The player placed a shaft, not a charging dock. Return that exact shaft on break.
        if (state.getValue(MOUNTED)) return List.of(new ItemStack(AllBlocks.SHAFT.get()));
        return super.getDrops(state, params);
    }

    @Override public void onRemove(BlockState old, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!old.is(replacement.getBlock()) && !level.isClientSide()
                && level.getBlockEntity(pos) instanceof FlightDockBlockEntity dock && !dock.getSuit().isEmpty()) {
            popResource(level, pos, dock.extract());
        }
        super.onRemove(old, level, pos, replacement, moved);
    }
}
