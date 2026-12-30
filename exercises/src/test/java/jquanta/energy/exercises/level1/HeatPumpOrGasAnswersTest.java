package jquanta.energy.exercises.level1;

import jquanta.common.maps.GeoPlace;
import jquanta.energy.weather.CityWeather;
import jquanta.energy.weather.ClimateSquare;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import static jquanta.energy.exercises.level1.HeatPumpOrGas.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class HeatPumpOrGasAnswersTest {

    private static final CityWeather AMSTERDAM = city("Amsterdam");

    @Test
    public void testStep1() {
        assertEquals(2.7, heatLoss(degrees(0)).getInUnit(Power.Unit.kW), 1e-9);
        assertEquals(4.2, heatLoss(degrees(-10)).getInUnit(Power.Unit.kW), 1e-9);
        assertEquals("65 kWh", kwh(heatLoss(degrees(0)).multiply(ONE_DAY)));
    }

    @Test
    public void testStep2And3() {
        assertEquals(365, AMSTERDAM.days().size());
        Energy heat = heat(AMSTERDAM);
        assertEquals("9,181 kWh", kwh(heat));
        assertEquals("10,676 kWh", kwh(gas(heat)));
        assertEquals(1093, cubicMeters(gas(heat)), 0.5);
        assertEquals(1730, country("Netherlands").gas().cost(gas(heat)).amount(), 0.5);
        assertEquals("1.95 t of CO2", tons(co2OfGas(gas(heat))));
    }

    @Test
    public void testStep4() {
        assertEquals(1.79, timesTheHeat(degrees(-10)), 0.005);
        assertEquals(2.60, timesTheHeat(degrees(0)), 0.005);
        assertEquals(3.36, timesTheHeat(degrees(7)), 0.005);
        assertEquals(4.06, timesTheHeat(degrees(15)), 0.005);
    }

    @Test
    public void testStep5() {
        Country netherlands = country("Netherlands");
        Energy electricity = electricity(AMSTERDAM);
        assertEquals("2,855 kWh", kwh(electricity));
        assertEquals(3.22, heat(AMSTERDAM).divide(electricity).si, 0.005);
        assertEquals(697, netherlands.electricity().cost(electricity).amount(), 0.5);
        assertEquals("0.72 t of CO2", tons(netherlands.co2(electricity)));
        assertEquals(1.5, netherlands.electricity().perMegawattHour() / netherlands.gas().perMegawattHour(), 0.05);
        assertEquals(3.7, gas(heat(AMSTERDAM)).divide(electricity).si, 0.05);
        double most = AMSTERDAM.days().stream().mapToDouble(day -> electricityOn(day).getInUnit(Energy.Unit.kWh)).max().orElseThrow();
        assertEquals(32, most, 0.6);
    }

    @Test
    public void testStep6() {
        checkCountry("Netherlands", 9181, 1730, 697, 1.95, 0.72);
        checkCountry("Austria", 10246, 1477, 1124, 2.17, 0.40);
        checkCountry("Denmark", 10987, 1547, 840, 2.33, 0.40);
        checkCountry("France", 8208, 1289, 628, 1.74, 0.10);
        checkCountry("Germany", 10560, 1419, 1284, 2.24, 1.19);
        checkCountry("Hungary", 9809, 376, 375, 2.08, 0.53);
        checkCountry("Ireland", 9763, 1343, 1103, 2.07, 0.74);
        checkCountry("Italy", 4338, 575, 365, 0.92, 0.33);
        checkCountry("Spain", 6531, 600, 479, 1.38, 0.29);
        checkCountry("Sweden", 12997, 3326, 1380, 2.75, 0.16);
        assertEquals(10, Country.ALL.size());
    }

    private static void checkCountry(String name, double heat, double gas, double pump, double co2OfGas, double co2OfPump) {
        Country country = country(name);
        CityWeather city = city(country.city());
        assertEquals(heat, heat(city).getInUnit(Energy.Unit.kWh), 0.5, name);
        assertEquals(gas, country.gas().cost(gas(heat(city))).amount(), 0.5, name);
        assertEquals(pump, country.electricity().cost(electricity(city)).amount(), 0.5, name);
        assertEquals(co2OfGas, co2OfGas(gas(heat(city))).getInUnit(Mass.Unit.t), 0.005, name);
        assertEquals(co2OfPump, country.co2(electricity(city)).getInUnit(Mass.Unit.t), 0.005, name);
    }

    @Test
    public void testExtraChallenges() {
        assertEquals("2,538 kWh", kwh(electricityWithFloorHeating(AMSTERDAM)));
        assertEquals(0.11, 1 - electricityWithFloorHeating(AMSTERDAM).divide(electricity(AMSTERDAM)).si, 0.005);
        CityWeather warsaw = city("Warsaw");
        assertEquals(203, 590.8 / heat(warsaw).divide(electricity(warsaw)).si, 0.5);
        assertEquals(212, gramsOfGas(), 0.5);
        assertEquals(681, gramsOfGas() * heat(AMSTERDAM).divide(electricity(AMSTERDAM)).si, 0.5);
        CityWeather.Day coldest = coldest(AMSTERDAM);
        assertEquals("2025-12-25", coldest.date().toString());
        assertEquals(-2.6, coldest.average().getInUnit(Temperature.Unit.degC), 0.05);
        assertEquals(1.31, electricityOn(coldest).divide(ONE_DAY).getInUnit(Power.Unit.kW), 0.005);
        ClimateSquare tromso = ClimateSquare.closest(ClimateSquare.fromResource("/data/europe/era5/climate_2025.csv"),
                new GeoPlace(69.65, 18.96));
        assertEquals("20,887 kWh", kwh(heat(tromso)));
    }

    private static Temperature degrees(double degrees) {
        return new Temperature(degrees, Temperature.Unit.degC);
    }

    @Test
    public void testBetterWalls() {
        Country netherlands = country("Netherlands");
        double gas = netherlands.gas().cost(gas(heat(AMSTERDAM))).amount();
        double pump = netherlands.electricity().cost(electricity(AMSTERDAM)).amount();
        assertEquals(0.5, 75 / LOSS_PER_DEGREE.getInUnit(Power.Unit.W), 1e-9);
        assertEquals(865, gas / 2, 0.5);
        assertEquals(1033, gas - pump, 0.5);
        assertEquals(348, pump / 2, 0.5);
        assertEquals(1381, gas - pump / 2, 0.5);
        assertEquals(516, (gas - pump) / 2, 0.5);
    }
}
