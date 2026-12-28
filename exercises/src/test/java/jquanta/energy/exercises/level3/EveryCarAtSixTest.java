package jquanta.energy.exercises.level3;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in EveryCarAtSix. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class EveryCarAtSixTest {

    /** A street that uses 100 kW all day. */
    private static final List<Power> FLAT = Collections.nCopies(EveryCarAtSix.QUARTERS, kilowatts(100));

    @Disabled("Step 1: remove this line")
    @Test
    public void testHomes() {
        List<Power> homes = EveryCarAtSix.homes();

        assertNotNull(homes, "homes still returns null");
        assertEquals(96, homes.size());
        // At midnight, that's quarter 48, a home uses 351 watts
        assertEquals(300 * 0.351, homes.get(48).getInUnit(Power.Unit.kW), 1e-6);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testBusiest() {
        List<Power> street = new ArrayList<>(FLAT);
        street.set(95, kilowatts(120));
        street.set(30, kilowatts(110));

        assertEquals(95, EveryCarAtSix.busiest(street));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testAtOnce() {
        List<Power> street = EveryCarAtSix.atOnce(FLAT, List.of(car(24)));

        assertNotNull(street, "atOnce still returns null");
        // Two quarters of 11 kW, that's 5.5 kWh. The other 1.5 kWh in a quarter is 6 kW
        assertEquals(List.of(100L, 111L, 111L, 106L, 100L), rounded(street.subList(23, 28)));
        assertEquals(100, FLAT.get(24).getInUnit(Power.Unit.kW), 1e-9, "Make a copy of the homes first");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testTooMuch() {
        List<Power> street = new ArrayList<>(FLAT);
        street.set(10, kilowatts(400));
        assertFalse(EveryCarAtSix.tooMuch(street), "400 kW is just possible");
        street.set(10, kilowatts(401));
        assertTrue(EveryCarAtSix.tooMuch(street));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testChance() {
        assertEquals(1, EveryCarAtSix.chance(1, (homes, cars) -> Collections.nCopies(96, kilowatts(500))), 1e-9);
        assertEquals(0, EveryCarAtSix.chance(1, (homes, cars) -> FLAT), 1e-9);
        // The power depends on the first car: on some evenings it comes before 18:00, and on others after it
        double chance = EveryCarAtSix.chance(1, (homes, cars) ->
                Collections.nCopies(96, kilowatts(cars.getFirst().arrives() < 24 ? 500 : 100)));
        assertEquals(0.45, chance, 0.1, "Do you get other cars on every evening?");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testSmart() {
        List<Power> homes = new ArrayList<>(FLAT);
        homes.set(20, kilowatts(10));
        homes.set(50, kilowatts(20));
        homes.set(60, kilowatts(40));
        homes.set(70, kilowatts(30));
        homes.set(80, kilowatts(10));
        List<Power> street = EveryCarAtSix.smart(homes, List.of(car(24)));

        assertNotNull(street, "smart still returns null");
        assertEquals(31, Math.round(street.get(50).getInUnit(Power.Unit.kW)));
        assertEquals(41, Math.round(street.get(70).getInUnit(Power.Unit.kW)));
        assertEquals(46, Math.round(street.get(60).getInUnit(Power.Unit.kW)));
        assertEquals(10, Math.round(street.get(20).getInUnit(Power.Unit.kW)), "The car isn't home yet");
        assertEquals(10, Math.round(street.get(80).getInUnit(Power.Unit.kW)), "The car has left already");
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testBattery() {
        List<Power> street = new ArrayList<>(FLAT);
        street.set(24, kilowatts(500));
        street.set(25, kilowatts(440));
        Energy battery = EveryCarAtSix.battery(street);

        assertNotNull(battery, "battery still returns null");
        assertEquals(35, battery.getInUnit(Energy.Unit.kWh), 1e-6);
    }

    private static Car car(int arrives) {
        return new Car(EveryCarAtSix.HOUSES.getFirst(), arrives, new Energy(7, Energy.Unit.kWh));
    }

    private static Power kilowatts(double number) {
        return new Power(number, Power.Unit.kW);
    }

    private static List<Long> rounded(List<Power> street) {
        return street.stream().map(power -> Math.round(power.getInUnit(Power.Unit.kW))).toList();
    }
}
