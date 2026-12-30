package jquanta.energy.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.energy.market.Euro;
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
        assertEquals("52.50, 4.00: 24 m deep, 41 km of cable, €71.76/MWh", describe(COAST_SQUARE));
        assertEquals("55.50, 4.50: 39 m deep, 247 km of cable, €90.43/MWh", describe(MIDDLE));
        assertEquals(45.4, cost(COAST_SQUARE).amount() / 1e6, 0.05);
        assertEquals(62.2, cost(MIDDLE).amount() / 1e6, 0.05);
        // Without the transformer (650 euros for every kilowatt) and the cable, to compare with the Dutch study
        Euro cable = FOR_KILOMETER_OF_CABLE.times(cable(COAST_SQUARE).getInUnit(Length.Unit.km));
        double study = cost(COAST_SQUARE).minus(cable).amount() / 15_000 - 650;
        assertEquals(2170, study, 2);
        assertEquals(1.2, 2603 / study, 0.005);
        assertEquals(132, possible().size());
        assertEquals(List.of("57.00, 7.50: 32 m deep, 55 km of cable, €67.01/MWh", "57.00, 8.00: 25 m deep, 36 km of cable, €67.33/MWh",
                "56.50, 7.50: 34 m deep, 49 km of cable, €67.51/MWh", "55.50, 7.50: 28 m deep, 58 km of cable, €68.36/MWh",
                "55.00, 8.00: 22 m deep, 59 km of cable, €69.46/MWh"),
                cheapest(possible()).stream().limit(5).map(WhereDoesTheWindFarmGo::describe).toList());
        assertNotNull(windMap());
        assertNotNull(priceMap());
    }

    @Test
    public void testStep5() {
        assertEquals("61.00, -2.50: 216 m deep, 391 km of cable, €119.34/MWh", describe(WINDIEST));
        assertEquals(1.78, 119.34 / 67.01, 0.005);
        assertEquals(10.6, averageWind(WINDIEST).si, 0.05);
        assertEquals(1.17, averageWind(WINDIEST).divide(averageWind(COAST_SQUARE)).si, 0.005);
    }

    @Test
    public void testStep6() {
        Energy one = energyInYear(cheapest(possible()).getFirst());
        assertEquals(4.71, one.scaleBy(67).getInUnit(Energy.Unit.TWh), 0.005);
        assertEquals(1.9e6, one.scaleBy(67).divide(new Energy(2500, Energy.Unit.kWh)).si, 5e4);
        List<ClimateSquare> land = ClimateSquare.fromResource("/data/europe/era5/climate_2025.csv");
        double utrecht = panels(ClimateSquare.closest(land, new GeoPlace(52.1, 5.2)), one).si;
        assertEquals(354_000, utrecht, 500);
        assertEquals(50, utrecht / (105 * 68), 0.5);
        assertEquals(220_000, panels(ClimateSquare.closest(land, new GeoPlace(37.4, -5.9)), one).si, 500);
    }

    @Test
    public void testExtraChallenges() {
        WindSquare best = cheapest(possible()).getFirst();
        assertEquals(396, hours(best, 0), 0.5);
        assertEquals(3639, hours(best, 1), 0.5);
        assertEquals(5, 3639 / (365 * 24 / 12.0), 0.05);
        double eight = TURBINE.power(new Speed(8, Speed.Unit.m_s)).getInUnit(Power.Unit.MW);
        double nine = TURBINE.power(new Speed(9, Speed.Unit.m_s)).getInUnit(Power.Unit.MW);
        assertEquals(6.5, eight, 0.05);
        assertEquals(9.2, nine, 0.05);
        assertEquals(1.42, nine / eight, 0.005);
    }

    @Test
    public void testMoreExpensiveCable() {
        List<WindSquare> normal = cheapest(possible());
        List<WindSquare> twice = cheapest(possible(), 2);
        assertEquals(normal, cheapest(possible(), 1));
        // Now the second place wins: there is a bit less wind, but the cable is shorter
        assertEquals(normal.get(1), twice.getFirst());
        assertEquals("€71.41/MWh", price(normal.get(1), 2).toString());
        assertEquals("€72.96/MWh", price(normal.getFirst(), 2).toString());
        assertEquals(2, twice.indexOf(normal.getFirst()));
        assertEquals(normal.get(1), cheapest(possible(), 5).getFirst());
    }

    @Test
    public void testNatureReserve() {
        WindSquare best = cheapest(possible()).getFirst();
        List<WindSquare> outside = cheapest(outside(best.center(), new Length(100, Length.Unit.km)));
        assertEquals(124, outside.size());
        assertEquals("55.50, 7.50: 28 m deep, 58 km of cable, €68.36/MWh", describe(outside.getFirst()));
    }

    @Test
    public void testSmallerTurbine() {
        WindSquare best = cheapest(possible()).getFirst();
        assertEquals(35.0, gigawattHours(energyInYear(best, SMALLER)), 0.05);
        assertEquals(70.3, gigawattHours(energyInYear(best)), 0.05);
        assertEquals(0.44, Math.pow(160.0 / 240, 2), 0.005);
    }
}
