package jquanta.energy.market;

import org.djunits.quantity.Energy;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class EnergyPriceTest {

    @Test
    public void testCost() {
        assertEquals(2.0, EnergyPrice.perKilowattHour(0.25).cost(new Energy(8, Energy.Unit.kWh)).amount(), 1e-9);
        assertEquals(-49.8, new EnergyPrice(-498).cost(new Energy(100, Energy.Unit.kWh)).amount(), 1e-9);
        assertEquals(0.4, new EnergyPrice(400).perKilowattHour(), 1e-12);
    }

    @Test
    public void testCompare() {
        assertTrue(new EnergyPrice(-1).isNegative());
        assertFalse(new EnergyPrice(0).isNegative());
        assertTrue(new EnergyPrice(-1).compareTo(new EnergyPrice(0)) < 0);
    }

    @Test
    public void testText() {
        assertEquals("€85.20/MWh", new EnergyPrice(85.2).toString());
        assertEquals("-€498.44/MWh", new EnergyPrice(-498.44).toString());
    }

    @Test
    public void testImpossible() {
        assertThrows(IllegalArgumentException.class, () -> new EnergyPrice(Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class, () -> new HourPrice(LocalDate.of(2026, 5, 1), 24, new EnergyPrice(1)));
        assertThrows(IllegalArgumentException.class, () -> new HourPrice(LocalDate.of(2026, 5, 1), -1, new EnergyPrice(1)));
    }
}
