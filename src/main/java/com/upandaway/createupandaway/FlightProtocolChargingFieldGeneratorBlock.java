package com.upandaway.createupandaway;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Fixed vertical input shaft, like the flight suit dock. */
public final class FlightProtocolChargingFieldGeneratorBlock extends KineticBlock implements IBE<FlightProtocolChargingFieldGeneratorBlockEntity> {
    public FlightProtocolChargingFieldGeneratorBlock(Properties properties) { super(properties); }

    @Override public Direction.Axis getRotationAxis(BlockState state) { return Direction.Axis.Y; }
    @Override public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction side) {
        return side == Direction.UP;
    }
    @Override public Class<FlightProtocolChargingFieldGeneratorBlockEntity> getBlockEntityClass() {
        return FlightProtocolChargingFieldGeneratorBlockEntity.class;
    }
    @SuppressWarnings("unchecked")
    @Override public BlockEntityType<? extends FlightProtocolChargingFieldGeneratorBlockEntity> getBlockEntityType() {
        return (BlockEntityType<? extends FlightProtocolChargingFieldGeneratorBlockEntity>) ModRegistry.FLIGHT_PROTOCOL_CHARGING_FIELD_GENERATOR_BE.get();
    }
}
