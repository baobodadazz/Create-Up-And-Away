package com.upandaway.createupandaway.client;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.upandaway.createupandaway.ModRegistry;
import com.upandaway.createupandaway.SpringMotorBlockEntity;
import com.upandaway.createupandaway.FlightDockBlockEntity;
import com.upandaway.createupandaway.FlightProtocolChargingFieldGeneratorBlockEntity;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Register the same shaft rendering paths that Create uses for its own
 * encased shafts: ShaftRenderer for vanilla BER and SingleAxisRotatingVisual
 * for Flywheel GPU instancing. No hand-rolled angle calculation is needed.
 */
public final class ClientMachineRenderers {
    public static void register(IEventBus modBus) {
        modBus.addListener(ClientMachineRenderers::onRegisterRenderers);
        modBus.addListener(ClientMachineRenderers::onClientSetup);
    }

    @SuppressWarnings("unchecked")
    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                (BlockEntityType<SpringMotorBlockEntity>) ModRegistry.MOTOR_BE.get(),
                MachineShaftRenderer::new);
        event.registerBlockEntityRenderer(
                (BlockEntityType<FlightDockBlockEntity>) ModRegistry.DOCK_BE.get(),
                FlightSuitShaftRenderer::new);
        event.registerBlockEntityRenderer(
                (BlockEntityType<FlightProtocolChargingFieldGeneratorBlockEntity>) ModRegistry.FLIGHT_PROTOCOL_CHARGING_FIELD_GENERATOR_BE.get(),
                MachineShaftRenderer::new);
    }

    @SuppressWarnings("unchecked")
    private static void onClientSetup(FMLClientSetupEvent event) {
        // Flywheel: use Create's actual shaft model and RPM-driven rotation.
        // Skip the vanilla BER only when this visual is active, avoiding
        // double-rendering while keeping the normal renderer as a fallback.
        SimpleBlockEntityVisualizer.builder(
                (BlockEntityType<SpringMotorBlockEntity>) ModRegistry.MOTOR_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
        SimpleBlockEntityVisualizer.builder(
                (BlockEntityType<FlightProtocolChargingFieldGeneratorBlockEntity>) ModRegistry.FLIGHT_PROTOCOL_CHARGING_FIELD_GENERATOR_BE.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
        // The mounted suit needs a vanilla BER every frame. Do not hide it
        // behind a Flywheel shaft instance: Create's ShaftRenderer handles rotation.
    }

    private ClientMachineRenderers() {}
}
