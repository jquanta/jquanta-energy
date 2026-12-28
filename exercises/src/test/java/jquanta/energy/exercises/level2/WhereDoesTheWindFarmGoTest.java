package jquanta.energy.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.energy.market.EnergyPrice;
import jquanta.energy.market.Euro;
import jquanta.energy.weather.WindSquare;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in WhereDoesTheWindFarmGo. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhereDoesTheWindFarmGoTest {

    /** Exactly at IJmuiden, 10 meters deep: 1000 hours without wind, and 3000 hours with 20 m/s. */
    private static final WindSquare SQUARE = square(10);

    @Disabled("Step 1: remove this line")
    @Test
    public void testAverageWind() {
        Speed wind = WhereDoesTheWindFarmGo.averageWind(SQUARE);

        assertNotNull(wind, "averageWind still returns null");
        assertEquals(15, wind.si, 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testEnergyInYear() {
        Energy energy = WhereDoesTheWindFarmGo.energyInYear(SQUARE);

        assertNotNull(energy, "energyInYear still returns null");
        // 3000 hours of 15 MW, and 85% of that is left
        assertEquals(38.25, energy.getInUnit(Energy.Unit.GWh), 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testCost() {
        Length cable = WhereDoesTheWindFarmGo.cable(SQUARE);
        Euro cost = WhereDoesTheWindFarmGo.cost(SQUARE);

        assertNotNull(cable, "cable still returns null");
        assertEquals(0, cable.si, 1e-6);
        assertNotNull(cost, "cost still returns null");
        assertEquals(15_900_000 + 1_650_000, cost.amount(), 1e-3);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testPrice() {
        EnergyPrice price = WhereDoesTheWindFarmGo.price(SQUARE);

        assertNotNull(price, "price still returns null");
        assertEquals(1_755_000.0 / 38_250, price.perMegawattHour(), 1e-6);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testCheapest() {
        List<WindSquare> sorted = WhereDoesTheWindFarmGo.cheapest(List.of(square(30), square(10), square(20)));

        assertNotNull(sorted, "cheapest still returns null");
        assertEquals(List.of(10.0, 20.0, 30.0), sorted.stream().map(square -> square.depth().si).toList());
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testPossible() {
        List<WindSquare> possible = WhereDoesTheWindFarmGo.possible();

        assertNotNull(possible, "possible still returns null");
        assertEquals(132, possible.size());
    }

    private static WindSquare square(double depth) {
        return new WindSquare(new GeoPlace(52.47, 4.60), new Length(depth, Length.Unit.m), Map.of(
                new Speed(0, Speed.Unit.m_s), new Duration(1000, Duration.Unit.h),
                new Speed(20, Speed.Unit.m_s), new Duration(3000, Duration.Unit.h)));
    }
}
