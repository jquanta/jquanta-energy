package jquanta.energy.exercises.level3;

import jquanta.energy.grid.Interconnector;
import jquanta.energy.weather.HourWeather;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static jquanta.energy.exercises.level3.WeekWithoutWind.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WeekWithoutWindAnswersTest {

    private static final List<HourWeather> WEDNESDAY_HOURS = day(WEDNESDAY);
    private static final HourWeather EVENING = WEDNESDAY_HOURS.get(17);

    @Test
    public void testStep1And2() {
        assertEquals(168, WEATHER.size());
        double all = gw(TURBINES.values().stream().reduce(Power.ZERO, Power::add));
        assertEquals(11.7, all, 0.05);
        double[][] week = {{29.1, 35.2, 357, 18}, {16.8, 43.1, 357, 17}, {0.7, 14.2, 357, 4}, {17.3, 19.3, 357, 10},
                {36.9, 29.7, 357, 19}, {14.5, 13.9, 309, 9}, {19.8, 18.4, 309, 12}};
        for (int i = 0; i < 7; i++) {
            List<HourWeather> hours = WEATHER.subList(24 * i, 24 * i + 24);
            double wind = gwh(sum(hours, WeekWithoutWind::wind));
            double sun = gwh(sum(hours, WeekWithoutWind::sun));
            double use = gwh(sum(hours, WeekWithoutWind::use));
            assertEquals(week[i][0], wind, 0.06, "wind on day " + i);
            assertEquals(week[i][1], sun, 0.06, "sun on day " + i);
            assertEquals(week[i][2], use, 0.6, "use on day " + i);
            assertEquals(week[i][3], 100 * (wind + sun) / use, 0.55, "part on day " + i);
        }
        double wednesday = gwh(sum(WEDNESDAY_HOURS, WeekWithoutWind::wind));
        assertEquals(4, 60 * wednesday / all, 0.5, "minutes of strong wind");
        assertEquals(15, wednesday + gwh(sum(WEDNESDAY_HOURS, WeekWithoutWind::sun)), 0.5);
        assertNotNull(chart());
    }

    @Test
    public void testStep3() {
        Map<String, String> prices = Map.of("Netherlands", "€550.00/MWh", "Denmark", "€549.71/MWh", "Germany", "€820.11/MWh",
                "Norway", "€23.33/MWh", "United Kingdom", "€303.18/MWh");
        prices.forEach((country, price) -> assertEquals(price, price(country, EVENING).toString()));
        assertEquals(2.3, gw(fromCables(EVENING)), 0.05);
        assertEquals(1.0 / 8, gw(fromCables(EVENING)) / gw(use(EVENING)), 0.005);
        assertEquals(19, gwh(sum(WEDNESDAY_HOURS, WeekWithoutWind::fromCables)), 0.5);
        assertEquals(39, gwh(sum(WEATHER, WeekWithoutWind::fromCables)), 0.5);
        assertEquals(168, hoursToHome("NorNed"));
        assertEquals(58, hoursToHome("BritNed"));
        assertNotNull(cableMap(EVENING));
        // "Six times as much as in the night before"
        assertEquals(6, price(HOME, EVENING).perMegawattHour() / price(HOME, WEDNESDAY_HOURS.get(3)).perMegawattHour(), 0.5);
    }

    private static long hoursToHome(String name) {
        Interconnector cable = Interconnector.NORTH_SEA.stream().filter(one -> one.name().equals(name)).findFirst().orElseThrow();
        return WEATHER.stream().filter(hour -> to(cable, hour).equals(HOME)).count();
    }

    @Test
    public void testStep4() {
        assertEquals(1976, gwh(sum(WEATHER, hour -> gap(hour, 1))), 0.5);
        assertTrue(gwh(sum(WEATHER, hour -> gap(hour, 1))) > 0.8 * gwh(sum(WEATHER, WeekWithoutWind::use)));
        HourWeather worst = worstHour(1);
        assertEquals("2024-11-04 18", worst.day() + " " + worst.hour());
        assertEquals(1, elsewhere("Denmark"), 0.5);
        assertEquals(0, elsewhere("Germany"), 0.5);
        assertEquals(3, elsewhere("United Kingdom"), 0.5);
        assertEquals(17, elsewhere("Norway"), 0.5);
    }

    private static double elsewhere(String place) {
        return 100 * WEDNESDAY_HOURS.stream().mapToDouble(hour -> TYPE.part(hour.wind().get(place))).average().orElseThrow();
    }

    @Test
    public void testStep5And6() {
        check(1, 16.5, 1976, 1966, 1876, 976);
        check(2, 15.4, 1667, 1657, 1567, 667);
        check(3, 15.3, 1409, 1369, 1258, 358);
        check(5, 15.3, 1060, 997, 663, 0);
        check(10, 15.3, 596, 524, 231, 0);
        assertNotNull(futureChart(5));
        assertEquals(256_000, new Energy(1000, Energy.Unit.GWh).divide(new Energy(3916, Energy.Unit.kWh)).si, 1000);
    }

    private static void check(int times, double largest, double... missing) {
        assertEquals(largest, gw(gap(worstHour(times), times)), 0.05, times + " times");
        double[] sizes = {0, 10, 100, 1000};
        for (int i = 0; i < sizes.length; i++) {
            assertEquals(missing[i], gwh(missing(times, new Energy(sizes[i], Energy.Unit.GWh))), 0.5, times + " times, " + sizes[i]);
        }
    }

    @Test
    public void testOnlyMoreWind() {
        assertEquals(1976, gwh(missing(hour -> gap(hour, 1))), 0.5);
        assertEquals(1060, gwh(missing(hour -> gap(hour, 5))), 0.5);
        assertEquals(1435, gwh(missing(hour -> gap(hour, 5, 1))), 0.5);
        assertEquals(1504, gwh(missing(hour -> gap(hour, 1, 5))), 0.5);
        assertEquals(15.3, gw(largest(hour -> gap(hour, 5, 1))), 0.05);
        assertEquals(16.5, gw(largest(hour -> gap(hour, 1, 5))), 0.05);
    }

    @Test
    public void testBiggerCable() {
        assertEquals(1976, gwh(missing(hour -> gapWithNorNed(hour, 1))), 0.5);
        assertEquals(962, gwh(missing(hour -> gapWithNorNed(hour, 10))), 0.5);
    }

    @Test
    public void testEverybodyABitLess() {
        assertEquals(15.6, gw(largest(WeekWithoutWind::gapWithLess)), 0.05);
    }

    @Test
    public void testCleverBattery() {
        checkLimit(1, 15.5, 14.8);
        checkLimit(10, 13.7, 12.3);
        checkLimit(50, 11.7, 9.4);
    }

    private static void checkLimit(double size, double now, double fiveTimes) {
        Energy batteries = new Energy(size, Energy.Unit.GWh);
        assertEquals(now, gw(lowestLimit(hour -> gap(hour, 1), batteries)), 0.05);
        assertEquals(fiveTimes, gw(lowestLimit(hour -> gap(hour, 5), batteries)), 0.05);
    }
}
