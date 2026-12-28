package jquanta.energy.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.energy.weather.ClimateSquare;
import jquanta.energy.weather.WindSquare;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static jquanta.energy.exercises.level2.WhereDoesTheWindFarmGo.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhereDoesTheWindFarmGoAnswersTest {

    private static final WindSquare COAST_SQUARE = at(52.5, 4);
    private static final WindSquare MIDDLE = at(55.5, 4.5);
    private static final WindSquare WINDIEST = SEA.stream().max(Comparator.comparingDouble(s -> averageWind(s).si)).orElseThrow();

    @Test
    public void testStep1And2() {
        assertEquals(314, SEA.size());
        assertEquals(9.1, averageWind(COAST_SQUARE).si, 0.05);
        assertEquals(9.7, averageWind(MIDDLE).si, 0.05);
        assertEquals(63.3, gigawattHours(energyInYear(COAST_SQUARE)), 0.05);
        assertEquals(68.8, gigawattHours(energyInYear(MIDDLE)), 0.05);
        assertEquals(1.06, averageWind(MIDDLE).divide(averageWind(COAST_SQUARE)).si, 0.005);
        assertEquals(1.09, energyInYear(MIDDLE).divide(energyInYear(COAST_SQUARE)).si, 0.005);
        assertEquals(0.5, energyInYear(COAST_SQUARE).divide(TURBINE.largest().multiply(YEAR)).si, 0.03);
    }

    @Test
    public void testStep3And4() {
        assertEquals("52.50, 4.00: 24 m deep, 41 km of cable, €34.10/MWh", describe(COAST_SQUARE));
        assertEquals("55.50, 4.50: 39 m deep, 247 km of cable, €47.55/MWh", describe(MIDDLE));
        assertEquals(21.6, cost(COAST_SQUARE).amount() / 1e6, 0.05);
        assertEquals(32.7, cost(MIDDLE).amount() / 1e6, 0.05);
        assertEquals(1437, cost(COAST_SQUARE).amount() / 15_000, 1.5);
        assertEquals(132, possible().size());
        assertEquals(List.of("57.00, 8.00: 25 m deep, 36 km of cable, €32.15/MWh", "55.00, 8.00: 22 m deep, 59 km of cable, €32.78/MWh",
                "53.00, 4.50: 16 m deep, 59 km of cable, €33.26/MWh", "55.50, 7.50: 28 m deep, 58 km of cable, €33.38/MWh",
                "57.00, 7.50: 32 m deep, 55 km of cable, €33.43/MWh"),
                cheapest(possible()).stream().limit(5).map(WhereDoesTheWindFarmGo::describe).toList());
        assertNotNull(windMap());
        assertNotNull(priceMap());
    }

    @Test
    public void testStep5() {
        assertEquals("61.00, -2.50: 216 m deep, 391 km of cable, €93.84/MWh", describe(WINDIEST));
        assertEquals(10.6, averageWind(WINDIEST).si, 0.05);
        assertEquals(1.17, averageWind(WINDIEST).divide(averageWind(COAST_SQUARE)).si, 0.005);
    }

    @Test
    public void testStep6() {
        Energy one = energyInYear(cheapest(possible()).getFirst());
        assertEquals(4.49, one.scaleBy(67).getInUnit(Energy.Unit.TWh), 0.005);
        assertEquals(1.8e6, one.scaleBy(67).divide(new Energy(2500, Energy.Unit.kWh)).si, 5e4);
        List<ClimateSquare> land = ClimateSquare.fromResource("/data/europe/era5/climate_2025.csv");
        double utrecht = panels(ClimateSquare.closest(land, new GeoPlace(52.1, 5.2)), one).si;
        assertEquals(338_000, utrecht, 500);
        assertEquals(47, utrecht / (105 * 68), 0.5);
        assertEquals(210_000, panels(ClimateSquare.closest(land, new GeoPlace(37.4, -5.9)), one).si, 500);
    }

    @Test
    public void testExtraChallenges() {
        WindSquare best = cheapest(possible()).getFirst();
        assertEquals(420, hours(best, 0), 0.5);
        assertEquals(3234, hours(best, 1), 0.5);
        double eight = TURBINE.power(new Speed(8, Speed.Unit.m_s)).getInUnit(Power.Unit.MW);
        double nine = TURBINE.power(new Speed(9, Speed.Unit.m_s)).getInUnit(Power.Unit.MW);
        assertEquals(6.5, eight, 0.05);
        assertEquals(9.2, nine, 0.05);
        assertEquals(1.42, nine / eight, 0.005);
    }
}
