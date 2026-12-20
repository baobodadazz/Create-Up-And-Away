package com.upandaway.createupandaway;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/** Suits hang visibly from a powered shaft, with fractional progress saved across restarts. */
public final class FlightDockBlockEntity extends KineticBlockEntity {
    private ItemStack suit = ItemStack.EMPTY;
    private int chargeRemainder;
    private int lastSyncPercent = -1;

    public FlightDockBlockEntity(BlockPos pos, BlockState state) { super(ModRegistry.DOCK_BE.get(), pos, state); }
    public ItemStack getSuit() { return suit; }
    public int getChargePercent() { return EnergyData.percent(EnergyData.get(suit)); }

    public void insert(ItemStack incoming) {
        suit = incoming.copyWithCount(1);
        chargeRemainder = 0;
        setChanged();
        updateInputStress();
        sendData();
    }
    public ItemStack extract() {
        ItemStack outgoing = suit;
        suit = ItemStack.EMPTY;
        chargeRemainder = 0;
        setChanged();
        updateInputStress();
        sendData();
        return outgoing;
    }
    private void updateInputStress() {
        if (level != null && !level.isClientSide() && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }
    private boolean canCharge() { return !suit.isEmpty() && EnergyData.get(suit) < EnergyData.FULL; }

    @Override public float calculateStressApplied() {
        lastStressApplied = canCharge() ? 8f : 0f;
        return lastStressApplied;
    }

    @Override public void tick() {
        super.tick();
        if (level == null || level.isClientSide() || !canCharge() || overStressed || Math.abs(getSpeed()) < 0.01f) return;
        int[] remainder = {chargeRemainder};
        int increment = EnergyData.chargingUnits(getSpeed(), EnergyData.SUIT_UNITS_AT_256_RPM, remainder);
        chargeRemainder = remainder[0];
        int current = EnergyData.get(suit);
        int next = EnergyData.clamp(current + increment);
        if (next == current) { setChanged(); return; }
        EnergyData.set(suit, next);
        setChanged();
        if (next == EnergyData.FULL) {
            updateInputStress();
            level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.85f, 1.25f);
        }
        int newPercent = getChargePercent();
        if (newPercent != lastSyncPercent || level.getGameTime() % 40 == 0 || next == EnergyData.FULL) {
            lastSyncPercent = newPercent;
            sendData();
        }
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}
    @Override public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        super.addToGoggleTooltip(tooltip, sneaking);
        tooltip.add(Component.translatable("goggles.create_up_and_away.dock", getChargePercent()));
        tooltip.add(Component.translatable("goggles.create_up_and_away.dock_input"));
        return true;
    }

    @Override protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        chargeRemainder = Math.clamp(tag.getInt("ChargeRemainder"), 0, EnergyData.CHARGE_DENOMINATOR - 1);
        suit = ItemStack.parseOptional(registries, tag.getCompound("Suit"));
        // Legacy progress was intermittent: do not silently reset the actual charged item's energy.
        if (!tag.contains("ChargeRemainder") && tag.contains("Progress") && !suit.isEmpty()) {
            int legacy = Math.clamp(tag.getInt("Progress"), 0, 400);
            int units = Math.max(EnergyData.get(suit), (int) ((long) legacy * EnergyData.FULL / 400));
            EnergyData.set(suit, units);
        }
    }

    @Override public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("ChargeRemainder", chargeRemainder);
        if (!suit.isEmpty()) tag.put("Suit", suit.save(registries));
    }
}
