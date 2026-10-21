package com.upandaway.createupandaway;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Server owns the flight permission, toggle state and charge consumption. */
public final class FlightSystem {
    public static final String FLAG = "CreateUpAndAwayFlying";

    public static boolean active(ServerPlayer player) {
        return player.getPersistentData().getBoolean(FLAG);
    }

    public static boolean hasSuit(ServerPlayer player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModRegistry.FLIGHT_SUIT.get());
    }

    public static void toggle(ServerPlayer player) {
        ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!suit.is(ModRegistry.FLIGHT_SUIT.get())
                || EnergyData.get(suit) <= 0) {
            disable(player);
            return;
        }
        boolean enable = !active(player);
        player.getPersistentData().putBoolean(FLAG, enable);
        refreshAbilities(player);
    }

    public static void disable(ServerPlayer player) {
        if (active(player)) {
            player.getPersistentData().putBoolean(FLAG, false);
            refreshAbilities(player);
        }
    }

    public static void refreshAbilities(ServerPlayer player) {
        boolean allowed = active(player) && hasSuit(player)
                && EnergyData.get(player.getItemBySlot(EquipmentSlot.CHEST)) > 0;
        boolean vanilla = player.isCreative() || player.isSpectator();
        boolean previous = player.getAbilities().mayfly;
        player.getAbilities().mayfly = allowed || vanilla;
        if (!allowed && !vanilla) player.getAbilities().flying = false;
        if (previous != player.getAbilities().mayfly || !allowed) player.onUpdateAbilities();
    }

    private FlightSystem() {}
}
