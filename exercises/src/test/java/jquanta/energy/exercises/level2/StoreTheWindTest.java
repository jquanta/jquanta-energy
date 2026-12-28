package jquanta.energy.exercises.level2;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class StoreTheWindTest {

    /** Water falls 100 meters, and the level goes down 10 meters. */
    private static final Lake LAKE = new Lake("Test", new Length(100, Length.Unit.m), new Length(10, Length.Unit.m));
    /** 1000 kg x 9.81 x 100 m x 0.87 is 853,470 joules for each cubic meter. This is what 5000 of them give. */
    private static final Energy FROM_5000 = new Energy(5000 * 853_470.0, Energy.Unit.J);

    @Disabled("Step 1: remove this line")
    @Test
    public void testHomesForDay() {
        assertEquals(1, StoreTheWind.homesForDay(new Energy(2500.0 / 365, Energy.Unit.kWh)), 1e-9);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testFromCubicMeter() {
        Energy energy = LAKE.fromCubicMeter();

        assertNotNull(energy, "fromCubicMeter still returns null");
        assertEquals(853_470, energy.si, 1e-3);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testLake() {
        Volume water = LAKE.water(FROM_5000);
        Area area = LAKE.area(FROM_5000);

        assertNotNull(water, "water still returns null");
        assertNotNull(area, "area still returns null");
        assertEquals(5000, water.si, 1e-6);
        assertEquals(500, area.si, 1e-6);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testBatteries() {
        Batteries batteries = new Batteries("Test");
        Area area = batteries.area(new Energy(613, Energy.Unit.kWh));

        assertEquals(1, batteries.boxes(new Energy(100, Energy.Unit.kWh)), "A part of a box is a whole box");
        assertEquals(3, batteries.boxes(new Energy(8, Energy.Unit.MWh)));
        assertNotNull(area, "area still returns null");
        assertEquals(10, area.si, 1e-6);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testHydrogen() {
        Hydrogen hydrogen = new Hydrogen("Test");
        Mass mass = hydrogen.mass(new Energy(8, Energy.Unit.MWh));
        Area area = hydrogen.area(new Energy(8, Energy.Unit.MWh));

        assertEquals(20 / 52.5, hydrogen.comesBack(), 1e-9);
        assertNotNull(mass, "mass still returns null");
        assertNotNull(area, "area still returns null");
        // 400 kg fits in 10 cubic meters, and the tank is 10 meters high
        assertEquals(400, mass.si, 1e-6);
        assertEquals(1, area.si, 1e-6);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testRadius() {
        Length radius = StoreTheWind.radius(new Area(Math.PI * 25, Area.Unit.m2));

        assertNotNull(radius, "radius still returns null");
        assertEquals(5, radius.si, 1e-9);
    }
}
