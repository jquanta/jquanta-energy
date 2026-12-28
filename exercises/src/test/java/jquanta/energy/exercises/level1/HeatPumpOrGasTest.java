package jquanta.energy.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.energy.weather.CityWeather;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in HeatPumpOrGas. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class HeatPumpOrGasTest {

    /** A year of only three days: 8 °C, 0 °C and a warm day of 25 °C. */
    private static final CityWeather SHORT_YEAR = new CityWeather("Somewhere", new GeoPlace(50, 5),
            List.of(day(1, 8), day(2, 0), day(3, 25)));

    @Disabled("Step 1: remove this line")
    @Test
    public void testHeatLoss() {
        Power loss = HeatPumpOrGas.heatLoss(temperature(8));

        assertNotNull(loss, "heatLoss still returns null");
        assertEquals(1500, loss.getInUnit(Power.Unit.W), 1e-6);
        assertEquals(0, HeatPumpOrGas.heatLoss(temperature(25)).si, "On a warm day, the heating is off");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testHeat() {
        Energy heat = HeatPumpOrGas.heat(SHORT_YEAR);

        assertNotNull(heat, "heat still returns null");
        // 1.5 kW and 2.7 kW, both for 24 hours
        assertEquals(24 * (1.5 + 2.7), heat.getInUnit(Energy.Unit.kWh), 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testGas() {
        Energy gas = HeatPumpOrGas.gas(new Energy(86, Energy.Unit.kWh));

        assertNotNull(gas, "gas still returns null");
        assertEquals(100, gas.getInUnit(Energy.Unit.kWh), 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testCo2OfGas() {
        // 10 cubic meters
        Mass co2 = HeatPumpOrGas.co2OfGas(new Energy(97.7, Energy.Unit.kWh));

        assertNotNull(co2, "co2OfGas still returns null");
        assertEquals(17.8, co2.getInUnit(Mass.Unit.kg), 1e-6);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testElectricityOn() {
        Energy electricity = HeatPumpOrGas.electricityOn(SHORT_YEAR.days().get(1));

        assertNotNull(electricity, "electricityOn still returns null");
        // 64.8 kWh of heat. At 0 °C, every kWh of electricity gives 2.60 kWh of heat
        assertEquals(24.9, electricity.getInUnit(Energy.Unit.kWh), 0.1);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testElectricity() {
        Energy electricity = HeatPumpOrGas.electricity(SHORT_YEAR);

        assertNotNull(electricity, "electricity still returns null");
        assertEquals(35.3, electricity.getInUnit(Energy.Unit.kWh), 0.1);
    }

    private static CityWeather.Day day(int number, double degrees) {
        return new CityWeather.Day(LocalDate.of(2025, 1, number), temperature(degrees));
    }

    private static Temperature temperature(double degrees) {
        return new Temperature(degrees, Temperature.Unit.degC);
    }
}
