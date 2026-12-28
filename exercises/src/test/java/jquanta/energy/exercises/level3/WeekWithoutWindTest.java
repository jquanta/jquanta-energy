package jquanta.energy.exercises.level3;

import jquanta.energy.grid.Interconnector;
import jquanta.energy.weather.HourWeather;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in WeekWithoutWind. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WeekWithoutWindTest {

    /** The first hour of the week, at night: in Norway, electricity is the cheapest, and in the United Kingdom the most expensive. */
    private static final HourWeather FIRST = WeekWithoutWind.WEATHER.getFirst();

    @Disabled("Step 1: remove this line")
    @Test
    public void testWind() {
        Power calm = WeekWithoutWind.wind(hour(2, 0));
        Power strong = WeekWithoutWind.wind(hour(15, 0));

        assertNotNull(calm, "wind still returns null");
        assertEquals(0, calm.si, 1e-6);
        assertEquals(11.707 * 0.73, strong.getInUnit(Power.Unit.GW), 1e-6);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testSun() {
        Power sun = WeekWithoutWind.sun(hour(0, 250));

        assertNotNull(sun, "sun still returns null");
        assertEquals(6.2, sun.getInUnit(Power.Unit.GW), 1e-6);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testSum() {
        Energy sum = WeekWithoutWind.sum(List.of(FIRST, FIRST, FIRST), hour -> new Power(2, Power.Unit.GW));

        assertNotNull(sum, "sum still returns null");
        assertEquals(6, sum.getInUnit(Energy.Unit.GWh), 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testTo() {
        for (Interconnector cable : Interconnector.NORTH_SEA) {
            if (cable.touches("Norway")) {
                assertEquals(cable.otherEnd("Norway"), WeekWithoutWind.to(cable, FIRST), cable.name());
            }
            if (cable.touches("United Kingdom")) {
                assertEquals("United Kingdom", WeekWithoutWind.to(cable, FIRST), cable.name());
            }
        }
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testFromCables() {
        Power power = WeekWithoutWind.fromCables(WeekWithoutWind.day(WeekWithoutWind.WEDNESDAY).get(17));

        assertNotNull(power, "fromCables still returns null");
        // All three cables bring electricity: 2400 MW, and 4.2% of it gets lost
        assertEquals(2400 * 0.958, power.getInUnit(Power.Unit.MW), 1e-6);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testMissing() {
        Energy none = WeekWithoutWind.missing(1, Energy.ZERO);
        Energy some = WeekWithoutWind.missing(1, new Energy(10, Energy.Unit.GWh));

        assertNotNull(none, "missing still returns null");
        // In 2024, there was a gap in every hour. So a full battery only gives back what was in it
        assertEquals(10, none.subtract(some).getInUnit(Energy.Unit.GWh), 1e-6);
    }

    /** An hour with the same wind everywhere, and this sunshine in watts on a square meter. */
    private static HourWeather hour(double wind, double sunshine) {
        Map<String, Speed> everywhere = new HashMap<>();
        WeekWithoutWind.TURBINES.keySet().forEach(place -> everywhere.put(place, new Speed(wind, Speed.Unit.m_s)));
        return new HourWeather(LocalDate.of(2024, 11, 4), 0, everywhere, new Power(sunshine, Power.Unit.W));
    }
}
