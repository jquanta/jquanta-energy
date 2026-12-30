package jquanta.energy.exercises.level2;

import jquanta.energy.grid.WindTurbine;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.energy.exercises.level2.StoreTheWind.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class StoreTheWindAnswersTest {

    private static final double FOOTBALL_FIELD = 105 * 68;

    @Test
    public void testStep1() {
        assertEquals(146_000, homesForDay(GIGAWATT_HOUR), 1);
        assertEquals(67, GIGAWATT_HOUR.divide(WindTurbine.IEA_15_MW.largest()).getInUnit(Duration.Unit.h), 0.5);
    }

    @Test
    public void testStep2() {
        assertEquals(1.19, MOUNTAINS.fromCubicMeter().getInUnit(Energy.Unit.kWh), 0.005);
        assertEquals(844_000, MOUNTAINS.water(GIGAWATT_HOUR).si, 500);
        assertEquals(28_120, MOUNTAINS.area(GIGAWATT_HOUR).si, 1);
        assertEquals(4, MOUNTAINS.area(GIGAWATT_HOUR).si / FOOTBALL_FIELD, 0.1);
        assertEquals("1.87 km²", area(FLAT_LAND.area(GIGAWATT_HOUR)));
        assertEquals(260, FLAT_LAND.area(GIGAWATT_HOUR).si / FOOTBALL_FIELD, 5);
        assertEquals(33, MOUNTAINS.height().divide(FLAT_LAND.height()).si, 0.5);
    }

    @Test
    public void testStep3And4() {
        assertEquals(256, BATTERIES.boxes(GIGAWATT_HOUR));
        assertEquals(9_754, Batteries.MASS_OF_BOX.scaleBy(256).getInUnit(Mass.Unit.t), 0.5);
        assertEquals("16,313 m²", area(BATTERIES.area(GIGAWATT_HOUR)));
        assertEquals(50, HYDROGEN.mass(GIGAWATT_HOUR).getInUnit(Mass.Unit.t), 1e-6);
        assertEquals("125 m²", area(HYDROGEN.area(GIGAWATT_HOUR)));
        assertEquals(0.38, HYDROGEN.comesBack(), 0.005);
        // What Tesla promises, on an acre
        assertEquals(248, Batteries.ON_SQUARE_METER.scaleBy(4046.86).getInUnit(Energy.Unit.MWh), 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(1.33, putIn(MOUNTAINS), 0.005);
        assertEquals(1.33, putIn(FLAT_LAND), 0.005);
        assertEquals(1.07, putIn(BATTERIES), 0.005);
        assertEquals(2.63, putIn(HYDROGEN), 0.006);
        assertEquals(2.5, putIn(HYDROGEN) / putIn(BATTERIES), 0.05);
    }

    private static double putIn(Storage storage) {
        return storage.putIn(GIGAWATT_HOUR).getInUnit(Energy.Unit.GWh);
    }

    @Test
    public void testStep6() {
        assertEquals(772, radius(FLAT_LAND.area(GIGAWATT_HOUR)).si, 1);
        assertEquals(72, radius(BATTERIES.area(GIGAWATT_HOUR)).si, 0.5);
        assertEquals(6, radius(HYDROGEN.area(GIGAWATT_HOUR)).si, 0.5);
        assertEquals(2394, DARK_WEEK.getInUnit(Energy.Unit.GWh), 1e-6);
        check(MOUNTAINS, "67.32 km²", 3192);
        check(FLAT_LAND, "4,488.03 km²", 3192);
        check(BATTERIES, "39.05 km²", 2555);
        check(HYDROGEN, "0.30 km²", 6284);
        assertEquals(611_000, BATTERIES.boxes(DARK_WEEK), 500);
        assertEquals(76, 2 * radius(FLAT_LAND.area(DARK_WEEK)).getInUnit(Length.Unit.km), 0.5);
        assertNotNull(cityMap(GIGAWATT_HOUR));
        assertNotNull(countryMap(DARK_WEEK));
    }

    private static void check(Storage storage, String area, double putIn) {
        assertEquals(area, area(storage.area(DARK_WEEK)));
        assertEquals(putIn, storage.putIn(DARK_WEEK).getInUnit(Energy.Unit.GWh), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(18.5, caves(DARK_WEEK), 0.05);
        Energy lievense = new Energy(120, Energy.Unit.TJ);
        assertEquals(33, lievense.getInUnit(Energy.Unit.GWh), 0.5);
        assertEquals(62, FLAT_LAND.area(lievense).si / 1e6, 0.5);
        assertEquals(33_334, Math.ceil(GIGAWATT_HOUR.divide(new Energy(30, Energy.Unit.kWh)).si));
        assertEquals(9.5, 35_000 * 9.81 * 100 / 3.6e6, 0.05);
        assertEquals(1.4, 9.54 / (2500.0 / 365), 0.05);
        assertEquals(36, new Energy(87, Energy.Unit.TWh).divide(DARK_WEEK).si, 0.5);
    }

    @Test
    public void testWhatDoesItCost() {
        assertEquals(109e6, dollarsForBatteries(GIGAWATT_HOUR), 1);
        assertEquals(261, dollarsForBatteries(DARK_WEEK) / 1e9, 0.5);
    }
}
