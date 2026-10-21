package com.upandaway.createupandaway.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.RenderType;
import com.upandaway.createupandaway.FlightDockBlock;
import com.upandaway.createupandaway.FlightDockBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

/** The actual suit item floats just beside the shaft; shaft rotation stays with Create. */
public final class FlightSuitShaftRenderer extends ShaftRenderer<FlightDockBlockEntity> {
    public FlightSuitShaftRenderer(BlockEntityRendererProvider.Context context) { super(context); }

    @Override protected void renderSafe(FlightDockBlockEntity be, float partialTicks, PoseStack ms,
                                        MultiBufferSource buffer, int light, int overlay) {
        // Flywheel may be available but no GPU instance is registered for this mount.
        // In that case draw Create's real rotating shaft ourselves; always draw the suit.
        if (VisualizationManager.supportsVisualization(be.getLevel())) {
            KineticBlockEntityRenderer.renderRotatingKineticBlock(be,
                    shaft(getRotationAxisOf(be)), ms, buffer.getBuffer(RenderType.solid()), light);
        } else {
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
        }
        if (be.getSuit().isEmpty() || be.getLevel() == null) return;
        ms.pushPose();
        // Render the armor outside the shaft's metal silhouette, not inside a machine.
        boolean mounted = be.getBlockState().getValue(FlightDockBlock.MOUNTED);
        if (mounted && be.getBlockState().getValue(FlightDockBlock.AXIS) == net.minecraft.core.Direction.Axis.Y)
            ms.translate(0.77, 0.56, 0.5);
        else
            ms.translate(0.5, mounted ? 0.76 : 1.02, 0.5);
        ms.scale(0.65f, 0.65f, 0.65f);
        Minecraft.getInstance().getItemRenderer().renderStatic(be.getSuit(), ItemDisplayContext.FIXED,
                light, OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
        ms.popPose();
    }
}
