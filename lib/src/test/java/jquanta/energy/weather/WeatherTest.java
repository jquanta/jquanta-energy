package jquanta.energy.weather;

import jquanta.common.maps.GeoPlace;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Length;
import org.djunits.quantity.Power;
import org.djunits.quantity.Speed;
import org.djunits.quantity.Temperature;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WeatherTest {

    @Test
    public void testCities() {
        List<CityWeather> cities = CityWeather.fromResource("/cities.csv");
        assertEquals(List.of("Amsterdam", "Oslo"), cities.stream().map(CityWeather::name).toList());
        CityWeather oslo = cities.getLast();
        assertEquals(new GeoPlace(59.91, 10.75), oslo.place());
        assertEquals(LocalDate.of(2025, 1, 2), oslo.days().getLast().date());
        assertEquals(-10.5, oslo.days().getLast().average().getInUnit(Temperature.Unit.degC), 1e-9);
    }

    @Test
    public void testClimate() {
        List<ClimateSquare> squares = ClimateSquare.fromResource("/climate.csv");
        ClimateSquare north = ClimateSquare.closest(squares, new GeoPlace(53, 6));
        assertEquals(new GeoPlace(52.5, 5.5), north.center());
        assertEquals(1100, north.sunshine().getInUnit(Energy.Unit.kWh), 1e-9);
        // 1 day of -2 °C, no day of -1 °C, and 364 days of 0 °C
        assertEquals(List.of(1, 364), List.copyOf(north.days().values()));
        assertEquals(-2, north.days().keySet().iterator().next().getInUnit(Temperature.Unit.degC), 1e-9);
        assertTrue(north.outline().contains(new GeoPlace(52.9, 5.9)));
        assertFalse(north.outline().contains(new GeoPlace(53.1, 5.9)));
    }

    @Test
    public void testWind() {
        List<WindSquare> squares = WindSquare.fromResource("/wind.csv");
        WindSquare square = WindSquare.closest(squares, new GeoPlace(52, 4));
        assertEquals(30, square.depth().getInUnit(Length.Unit.m), 1e-9);
        assertEquals(8660, square.wind().get(new Speed(2, Speed.Unit.m_s)).getInUnit(Duration.Unit.h), 1e-6);
        assertTrue(square.outline().contains(new GeoPlace(52.4, 3.9)));
        assertFalse(square.outline().contains(new GeoPlace(52.6, 3.9)));
    }

    @Test
    public void testWeek() {
        List<HourWeather> hours = HourWeather.fromResource("/week.csv");
        assertEquals(2, hours.size());
        HourWeather last = hours.getLast();
        assertEquals(1, last.hour());
        assertEquals(LocalDate.of(2024, 11, 4), last.day());
        assertEquals(4, last.wind().get("Land").si, 1e-9);
        assertEquals(120, last.sunshine().getInUnit(Power.Unit.W), 1e-9);
    }
}
