package com.upandaway.createupandaway.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.mojang.math.Axis;
import com.upandaway.createupandaway.ModRegistry;
import net.minecraft.client.renderer.RenderType;
import com.upandaway.createupandaway.FlightDockBlock;
import com.upandaway.createupandaway.FlightDockBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** Only the top spindle rotates. The stationary suit uses its untransformed 3D item mesh. */
public final class FlightSuitShaftRenderer extends ShaftRenderer<FlightDockBlockEntity> {
    public FlightSuitShaftRenderer(BlockEntityRendererProvider.Context context) { super(context); }

    @Override protected void renderSafe(FlightDockBlockEntity be, float partialTicks, PoseStack ms,
                                        MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null) return;
        var state = be.getBlockState();
        boolean legacy = state.getValue(FlightDockBlock.MOUNTED);
        boolean standalone = state.is(ModRegistry.PLACED_SUIT.get());
        ms.pushPose();
        if (!legacy) {
            ms.translate(0, 0.75, 0);
            ms.scale(1, 0.25f, 1);
        }
        // No instanced visual is registered for this BE, even with Flywheel enabled.
        KineticBlockEntityRenderer.renderRotatingKineticBlock(be, shaft(getRotationAxisOf(be)),
                ms, buffer.getBuffer(RenderType.solid()), light);
        ms.popPose();
        if (be.getSuit().isEmpty()) return;
        ms.pushPose();
        if (legacy) {
            if (state.getValue(FlightDockBlock.AXIS) == net.minecraft.core.Direction.Axis.Y)
                ms.translate(0.78, 0.5, 0.5);
            else ms.translate(0.5, 0.79, 0.5);
            ms.scale(0.55f, 0.55f, 0.55f);
        } else {
            ms.translate(0.5, standalone ? 0.405 : 0.435, 0.5);
            ms.mulPose(Axis.YP.rotationDegrees(180 - state.getValue(FlightDockBlock.FACING).toYRot()));
            float size = standalone ? 0.81f : 0.72f;
            ms.scale(size, size, size);
        }
        Minecraft.getInstance().getItemRenderer().renderStatic(be.getSuit(), ItemDisplayContext.NONE,
                light, OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
        ms.popPose();
    }
}
