package com.upandaway.createupandaway.compat;

import com.upandaway.createupandaway.FlightDockBlock;
import com.upandaway.createupandaway.FlightDockBlockEntity;
import com.upandaway.createupandaway.SpringMotorBlock;
import com.upandaway.createupandaway.SpringMotorBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Compile-only Jade dependency: Create: Up and Away still runs with no Jade installed. */
@WailaPlugin
public final class UpAndAwayJadePlugin implements IWailaPlugin {
    @Override public void register(IWailaCommonRegistration registration) {}

    @Override public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ChargeOverlay.INSTANCE, SpringMotorBlock.class);
        registration.registerBlockComponent(ChargeOverlay.INSTANCE, FlightDockBlock.class);
    }

    public enum ChargeOverlay implements IBlockComponentProvider {
        INSTANCE;

        @Override public ResourceLocation getUid() {
            return ResourceLocation.fromNamespaceAndPath("create_up_and_away", "charge_progress");
        }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            int percent;
            String key;
            if (accessor.getBlockEntity() instanceof SpringMotorBlockEntity motor) {
                tooltip.add(motor.runtimeText());
                percent = motor.getChargePercent();
                key = "jade.create_up_and_away.motor";
            } else if (accessor.getBlockEntity() instanceof FlightDockBlockEntity dock && !dock.getSuit().isEmpty()) {
                percent = dock.getChargePercent();
                key = "jade.create_up_and_away.suit";
            } else return;
            int bars = Math.clamp(percent / 10, 0, 10);
            tooltip.add(Component.translatable(key, percent));
            tooltip.add(Component.literal("[" + "▰".repeat(bars) + "▱".repeat(10 - bars) + "]"));
        }
    }
}
