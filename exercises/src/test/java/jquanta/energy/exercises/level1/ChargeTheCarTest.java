package jquanta.energy.exercises.level1;

import jquanta.energy.market.EnergyPrice;
import jquanta.energy.market.Euro;
import jquanta.energy.market.HourPrice;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in ChargeTheCar. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ChargeTheCarTest {

    /** With these prices, one hour costs 1.10, 3.30, 0, -2.20, 2.20 and 5.50 euros. */
    private static final List<HourPrice> SIX_HOURS = hours(0, 100, 300, 0, -200, 200, 500);

    @Disabled("Step 1: remove this line")
    @Test
    public void testCheapestHour() {
        HourPrice cheapest = ChargeTheCar.cheapestHour(SIX_HOURS);

        assertNotNull(cheapest, "cheapestHour still returns null");
        assertEquals(3, cheapest.hour());
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testCostOfOneHour() {
        Euro cost = ChargeTheCar.costOfOneHour(SIX_HOURS.getFirst());

        assertNotNull(cost, "costOfOneHour still returns null");
        assertEquals(1.10, cost.amount(), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testEnergyFor() {
        Energy energy = ChargeTheCar.energyFor(new Length(200, Length.Unit.km));

        assertNotNull(energy, "energyFor still returns null");
        assertEquals(38, energy.getInUnit(Energy.Unit.kWh), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testCost() {
        Euro cost = ChargeTheCar.cost(SIX_HOURS, 1, 3);

        assertNotNull(cost, "cost still returns null");
        assertEquals(3.30 + 0 - 2.20, cost.amount(), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testBestStart() {
        assertEquals(3, ChargeTheCar.bestStart(SIX_HOURS, 1));
        assertEquals(2, ChargeTheCar.bestStart(SIX_HOURS, 2));
        assertEquals(5, ChargeTheCar.bestStart(hours(0, 9, 8, 7, 6, 5, 4), 1), "Did you try the last hour too?");
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testYear() {
        // Two days, so one night. At 18:00 the price is 200, and at 3:00 it is 50
        List<HourPrice> twoDays = new ArrayList<>();
        for (int hour = 0; hour < 48; hour++) {
            double price = hour == 27 ? 50 : 200;
            twoDays.add(new HourPrice(LocalDate.of(2025, 1, 1 + hour / 24), hour % 24, new EnergyPrice(price)));
        }
        Euro atOnce = ChargeTheCar.yearAtOnce(twoDays);
        Euro smart = ChargeTheCar.yearSmart(twoDays);

        assertNotNull(atOnce, "yearAtOnce still returns null");
        assertNotNull(smart, "yearSmart still returns null");
        // 7.03 kWh
        assertEquals(1.406, atOnce.amount(), 1e-9);
        assertEquals(0.3515, smart.amount(), 1e-9);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testNegativeHours() {
        assertEquals(2, ChargeTheCar.negativeHours(hours(0, 5, -1, 0, -300)));
    }

    private static List<HourPrice> hours(int first, double... prices) {
        List<HourPrice> hours = new ArrayList<>();
        for (int i = 0; i < prices.length; i++) {
            hours.add(new HourPrice(LocalDate.of(2025, 1, 1), first + i, new EnergyPrice(prices[i])));
        }
        return hours;
    }
}
