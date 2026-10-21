package com.upandaway.createupandaway.client;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Use Create's stock shaft block model and kinetic rotation renderer.
 *
 * The stationary machine casing is a normal baked block model. Create's
 * ShaftRenderer renders only the rotating Y-axis shaft using its standard
 * angle / RPM handling. Flywheel instancing is separately registered in
 * ClientMachineRenderers, so the shaft is visible with either backend.
 */
public final class MachineShaftRenderer<T extends KineticBlockEntity> extends ShaftRenderer<T> {
    public MachineShaftRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }
}
