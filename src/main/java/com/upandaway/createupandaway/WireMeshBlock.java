package com.upandaway.createupandaway;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mesh has a real, thin walking surface for everyone.
 * Hook boots only anchor their wearer; they do not change physical collision.
 */
public final class WireMeshBlock extends Block {
    public static final VoxelShape PLATE = Block.box(0, 14, 0, 16, 16, 16);

    public WireMeshBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level,
                                  BlockPos pos, CollisionContext context) {
        return PLATE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level,
                                           BlockPos pos, CollisionContext context) {
        // Crucial: do not return Shapes.empty() for players without boots.
        return PLATE;
    }
}
