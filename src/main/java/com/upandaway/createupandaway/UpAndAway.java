package com.upandaway.createupandaway;

import com.simibubi.create.api.stress.BlockStressValues;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.upandaway.createupandaway.client.ClientMachineRenderers;
import com.upandaway.createupandaway.client.UpAndAwayPonder;

@Mod(UpAndAway.ID)
public final class UpAndAway {
    public static final String ID = "create_up_and_away";

    public UpAndAway(IEventBus modBus) {
        ModRegistry.BLOCKS.register(modBus);
        ModRegistry.ITEMS.register(modBus);
        ModRegistry.BLOCK_ENTITIES.register(modBus);
        ModRegistry.ARMOR_MATERIALS.register(modBus);
        ModRegistry.TABS.register(modBus);

        modBus.addListener(Networking::register);
        modBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(CommonEvents.class);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            // Register Create stock shaft BERs and Flywheel rotating visuals
            // for both machines on the client-only mod event bus.
            ClientMachineRenderers.register(modBus);
            net.createmod.ponder.foundation.PonderIndex.addPlugin(
                    new UpAndAwayPonder());
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Create 6 kinetic stress is (base stress at 1 RPM) * actual RPM.
            BlockStressValues.IMPACTS.register(ModRegistry.SPRING_MOTOR.get(), () -> 16.0D);
            BlockStressValues.CAPACITIES.register(ModRegistry.SPRING_MOTOR.get(), () -> 16.0D);
            BlockStressValues.RPM.register(ModRegistry.SPRING_MOTOR.get(),
                    new BlockStressValues.GeneratedRpm(64, false));
            BlockStressValues.IMPACTS.register(ModRegistry.SPRING.get(), () -> 8.0D);
            BlockStressValues.CAPACITIES.register(ModRegistry.SPRING.get(), () -> 8.0D);
            BlockStressValues.RPM.register(ModRegistry.SPRING.get(),
                    new BlockStressValues.GeneratedRpm(64, false));
            BlockStressValues.IMPACTS.register(ModRegistry.PLACED_SUIT.get(), () -> 8.0D);
            BlockStressValues.IMPACTS.register(ModRegistry.FLIGHT_DOCK.get(), () -> 8.0D);
        });
    }
}
