package com.upandaway.createupandaway;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public final class FlightProtocolChargingFieldGeneratorBlockEntity extends KineticBlockEntity {
    private static final String REMAINDER_KEY = "UpAndAwayFlightProtocolChargingFieldGeneratorChargeRemainder";

    public FlightProtocolChargingFieldGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.FLIGHT_PROTOCOL_CHARGING_FIELD_GENERATOR_BE.get(), pos, state);
    }

    private boolean optimized() {
        return getBlockState().is(ModRegistry.OPTIMIZED_FLIGHT_PROTOCOL_CHARGING_FIELD_GENERATOR.get());
    }

    public int getChunkRadius() {
        float speed = Math.abs(getSpeed());
        if (overStressed || isRemoved() || !Float.isFinite(speed) || speed < 256f) return -1;
        return optimized() ? 1 : 0;
    }

    @Override public float calculateStressApplied() {
        // The field draws power even when no player is inside it.
        lastStressApplied = optimized() ? 32f : 8f;
        return lastStressApplied;
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        int radius = getChunkRadius();
        tooltip.add(radius < 0
                ? Component.translatable("goggles.create_up_and_away.flight_protocol_charging_field_generator_inactive")
                : Component.translatable("goggles.create_up_and_away.flight_protocol_charging_field_generator_range", radius * 2 + 1, radius * 2 + 1));
        tooltip.add(Component.translatable(optimized()
                ? "goggles.create_up_and_away.optimized_flight_protocol_charging_field_generator_input"
                : "goggles.create_up_and_away.flight_protocol_charging_field_generator_input"));
        return true;
    }

    /** Called once per server player tick. Overlapping fields use the fastest source. */
    public static void chargeWornSuit(ServerPlayer player) {
        ItemStack suit = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!suit.is(ModRegistry.FLIGHT_SUIT.get()) || EnergyData.get(suit) >= EnergyData.FULL) return;

        var level = player.serverLevel();
        var target = player.chunkPosition();
        float bestSpeed = 0f;
        // Only the nine neighboring chunks can contain a covering generator.
        // getChunkNow never loads chunks or keeps generators running remotely.
        for (int x = target.x - 1; x <= target.x + 1; x++) {
            for (int z = target.z - 1; z <= target.z + 1; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (var blockEntity : chunk.getBlockEntities().values()) {
                    if (!(blockEntity instanceof FlightProtocolChargingFieldGeneratorBlockEntity field)
                            || field.getChunkRadius() < 0) continue;
                    int radius = field.getChunkRadius();
                    float speed = Math.abs(field.getSpeed()) * (field.optimized() ? 2f : 1f);
                    if (speed > bestSpeed && Math.abs(x - target.x) <= radius && Math.abs(z - target.z) <= radius)
                        bestSpeed = speed;
                }
            }
        }
        if (bestSpeed == 0f) return;
        int[] remainder = {Math.clamp(suit.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().getInt(REMAINDER_KEY), 0, EnergyData.CHARGE_DENOMINATOR - 1)};
        int increment = EnergyData.chargingUnits(bestSpeed, EnergyData.SUIT_UNITS_AT_256_RPM, remainder);
        EnergyData.set(suit, EnergyData.get(suit) + increment);
        CustomData.update(DataComponents.CUSTOM_DATA, suit, tag -> tag.putInt(REMAINDER_KEY, remainder[0]));
    }
}
