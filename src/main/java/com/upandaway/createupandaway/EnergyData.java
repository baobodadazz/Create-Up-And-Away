package com.upandaway.createupandaway;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Fixed-point percent: 7,200,000 units = 100%. Exactly 100 units per 20 TPS flight/output tick. */
public final class EnergyData {
    public static final String KEY = "UpAndAwayEnergyUnits";
    public static final String LEGACY_KEY = "UpAndAwayCharge";
    public static final int FULL = 7_200_000;
    public static final int RUN_TICKS = 72_000;
    public static final int UNIT_PER_RUNNING_TICK = FULL / RUN_TICKS;
    public static final int MOTOR_CHARGE_RPM = 256;
    public static final int MOTOR_CHARGE_TICKS = 18_000; // 15 minutes
    public static final int MOTOR_UNITS_AT_256_RPM = FULL / MOTOR_CHARGE_TICKS;
    public static final int SUIT_UNITS_AT_256_RPM = FULL / 400; // original 20s nominal recharge

    public static int clamp(int amount) { return Math.clamp(amount, 0, FULL); }
    public static int percent(int value) { return (int) ((long) clamp(value) * 100 / FULL); }
    public static int barWidth(int value) { return (int) ((long) clamp(value) * 13 / FULL); }
    public static int displaySeconds(int units) {
        return Math.ceilDiv(clamp(units), 20 * UNIT_PER_RUNNING_TICK);
    }

    public static String runtime(int units) {
        int seconds = displaySeconds(units);
        return String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
    }

    public static int get(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains(KEY)) return clamp(tag.getInt(KEY));
        if (tag.contains(LEGACY_KEY)) {
            int oldMax = stack.is(ModRegistry.SPRING_MOTOR_ITEM.get()) ? 400 : RUN_TICKS;
            return clamp((int) ((long) Math.clamp(tag.getInt(LEGACY_KEY), 0, oldMax) * FULL / oldMax));
        }
        return 0;
    }

    public static void set(ItemStack stack, int amount) {
        int safe = clamp(amount);
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putInt(KEY, safe);
            tag.remove(LEGACY_KEY);
        });
    }

    /** Fixed-point RPM with 1/1024 granularity: sub-1 RPM charging also progresses. */
    public static final int CHARGE_DENOMINATOR = MOTOR_CHARGE_RPM * 1024;
    public static int chargingUnits(float rpm, int unitsAt256, int[] remainder) {
        int speed1024 = Math.max(0, Math.round(Math.abs(rpm) * 1024f));
        if (speed1024 == 0) return 0;
        long total = (long) remainder[0] + (long) unitsAt256 * speed1024;
        remainder[0] = (int) (total % CHARGE_DENOMINATOR);
        return (int) (total / CHARGE_DENOMINATOR);
    }

    private EnergyData() {}
}
