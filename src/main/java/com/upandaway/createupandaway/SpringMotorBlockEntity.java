package com.upandaway.createupandaway;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/** Charge at 16 SU/RPM (4096 SU at 256 RPM) for 15 minutes. Output for 72,000 ticks. */
public final class SpringMotorBlockEntity extends GeneratingKineticBlockEntity {
    private int charge = 0;
    private int chargeRemainder = 0;
    private int lastSyncedPercent = -1;

    public SpringMotorBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.MOTOR_BE.get(), pos, state);
    }

    public int getCharge() { return charge; }
    public int getChargePercent() { return EnergyData.percent(charge); }

    public void setCharge(int value) {
        charge = EnergyData.clamp(value);
        chargeRemainder = 0;
        setChanged();
        if (level != null && !level.isClientSide()) {
            updateGeneratedRotation();
            sendData();
        }
    }

    private boolean powered() {
        return getBlockState().hasProperty(SpringMotorBlock.POWERED)
                && getBlockState().getValue(SpringMotorBlock.POWERED);
    }

    @Override public float getGeneratedSpeed() {
        return powered() && charge > 0 ? 64f : 0f;
    }

    @Override public float calculateStressApplied() {
        // At 256 RPM the input shaft requires 4096 SU of capacity.
        lastStressApplied = !powered() && charge < EnergyData.FULL ? 16f : 0f;
        return lastStressApplied;
    }

    @Override public float calculateAddedStressCapacity() {
        lastCapacityProvided = getGeneratedSpeed() != 0 ? 16f : 0f;
        return lastCapacityProvided;
    }

    @Override public void initialize() {
        super.initialize();
        if (getGeneratedSpeed() != 0) updateGeneratedRotation();
    }

    @Override public void tick() {
        super.tick();
        if (level == null || level.isClientSide()) return;
        int before = charge;
        if (powered()) {
            if (charge > 0 && !overStressed) charge = EnergyData.clamp(charge - EnergyData.UNIT_PER_RUNNING_TICK);
        } else if (!overStressed && charge < EnergyData.FULL && Math.abs(getSpeed()) > 0.01f) {
            int[] remainder = {chargeRemainder};
            charge = EnergyData.clamp(charge + EnergyData.chargingUnits(getSpeed(), EnergyData.MOTOR_UNITS_AT_256_RPM, remainder));
            chargeRemainder = remainder[0];
        }
        if (charge == before) return;
        setChanged();
        if (charge == 0) updateGeneratedRotation();
        if (charge == EnergyData.FULL && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
        int percent = getChargePercent();
        if (percent != lastSyncedPercent || level.getGameTime() % 40 == 0) {
            lastSyncedPercent = percent;
            sendData();
        }
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        tooltip.add(Component.translatable("goggles.create_up_and_away.motor", getChargePercent()));
        tooltip.add(Component.translatable(powered()
                ? "goggles.create_up_and_away.motor_output"
                : "goggles.create_up_and_away.motor_input"));
        return true;
    }

    @Override protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("ChargeUnits")) charge = EnergyData.clamp(tag.getInt("ChargeUnits"));
        else charge = EnergyData.clamp((int) ((long) Math.clamp(tag.getInt("Charge"), 0, 400) * EnergyData.FULL / 400));
        chargeRemainder = Math.clamp(tag.getInt("ChargeRemainder"), 0, EnergyData.CHARGE_DENOMINATOR - 1);
    }

    @Override public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("ChargeUnits", charge);
        tag.putInt("ChargeRemainder", chargeRemainder);
    }
}
