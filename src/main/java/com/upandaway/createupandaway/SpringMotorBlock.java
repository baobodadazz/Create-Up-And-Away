package com.upandaway.createupandaway;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Top shaft accepts rotation for charging, or outputs it when redstone powered. */
public final class SpringMotorBlock extends KineticBlock implements IBE<SpringMotorBlockEntity> {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    private static final VoxelShape PORT = Block.box(6, 13, 6, 10, 16, 10);
    private static final VoxelShape COIL = Shapes.or(PORT, Block.box(3, 0, 3, 13, 13, 13));
    private static final VoxelShape FRAME = Shapes.or(COIL, Block.box(1, 0, 1, 15, 4, 15),
            Block.box(2, 4, 2, 14, 12, 14));

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FRAME;
    }

    public SpringMotorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED,
                context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos,
                                          Block block, BlockPos neighbor, boolean moved) {
        if (!level.isClientSide()) {
            boolean powered = level.hasNeighborSignal(pos);
            if (powered != state.getValue(POWERED)) {
                level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_ALL);
                if (level.getBlockEntity(pos) instanceof SpringMotorBlockEntity motor) {
                    motor.updateGeneratedRotation();
                }
            }
        }
    }

    @Override protected net.minecraft.world.InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return net.minecraft.world.InteractionResult.PASS;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SpringMotorBlockEntity motor)
            player.displayClientMessage(motor.runtimeText(), true);
        return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override public boolean hasShaftTowards(LevelReader level, BlockPos pos,
                                              BlockState state, Direction direction) {
        return direction == Direction.UP;
    }

    @Override public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override public Class<SpringMotorBlockEntity> getBlockEntityClass() {
        return SpringMotorBlockEntity.class;
    }

    @Override public BlockEntityType<? extends SpringMotorBlockEntity> getBlockEntityType() {
        return (BlockEntityType<? extends SpringMotorBlockEntity>) ModRegistry.MOTOR_BE.get();
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state,
                                      LivingEntity living, ItemStack stack) {
        super.setPlacedBy(level, pos, state, living, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SpringMotorBlockEntity motor) {
            motor.setCharge(EnergyData.get(stack));
        }
    }

    /** Write the charge into the *normal* loot result so silk touch, explosions and
     * BlockDropsEvent integrations do not produce duplicate or blank motors. */
    @Override
    protected java.util.List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        java.util.List<ItemStack> result = super.getDrops(state, params);
        net.minecraft.world.level.block.entity.BlockEntity be =
                params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY);
        if (be instanceof SpringMotorBlockEntity motor) {
            for (ItemStack stack : result) {
                if (stack.is(asItem())) EnergyData.set(stack, motor.getCharge());
            }
        }
        return result;
    }
}
