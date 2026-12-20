import com.upandaway.createupandaway.EnergyData;

public class EnergyCheck {
    static int simulate(float rpm, int rate, int ticks) {
        int[] remainder = {0};
        int stored = 0;
        for (int t=0; t<ticks; t++)
            stored = EnergyData.clamp(stored + EnergyData.chargingUnits(rpm, rate, remainder));
        return stored;
    }
    public static void main(String[] args) {
        int rate = EnergyData.MOTOR_UNITS_AT_256_RPM;
        assert simulate(256, rate, 18000) == EnergyData.FULL;
        assert simulate(-64, rate, 72000) == EnergyData.FULL;
        assert simulate(0, rate, 400) == 0;
        assert simulate(0.125f, rate, 1024) == 200;
        int part = simulate(256, rate, 300);
        assert part > 0 && part < EnergyData.FULL;
        assert part / EnergyData.UNIT_PER_RUNNING_TICK == 1200;
        assert simulate(256, EnergyData.SUIT_UNITS_AT_256_RPM, 399) < EnergyData.FULL;
        assert simulate(256, EnergyData.SUIT_UNITS_AT_256_RPM, 400) == EnergyData.FULL;
        assert simulate(-64, EnergyData.SUIT_UNITS_AT_256_RPM, 1600) == EnergyData.FULL;
        System.out.println("Energy checks passed");
    }
}
