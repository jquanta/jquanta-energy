package jquanta.energy.exercises.level3;

import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static jquanta.energy.exercises.level3.EveryCarAtSix.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class EveryCarAtSixAnswersTest {

    private static final List<Power> HOMES = homes();
    private static final List<Car> CARS = cars(100, new Random(1));

    @Test
    public void testStep1() {
        assertEquals(300, HOUSES.size());
        assertEquals(225, peak(HOMES), 0.5);
        assertEquals("18:45", time(busiest(HOMES)));
        assertEquals(15.9, (400 - peak(HOMES)) / 11, 0.05);
        assertEquals("18:00", time(SIX_O_CLOCK));
        assertEquals("7:00", time(LEAVE));
        // A charger is as much as fifteen homes, and a car needs less than a home in a day
        assertEquals(15, 11 / (peak(HOMES) / 300), 0.5);
        double homeInDay = HOMES.stream().mapToDouble(power -> kw(power) / 4).sum() / 300;
        assertEquals(11.1, homeInDay, 0.1);
    }

    @Test
    public void testStep2() {
        List<Power> street = atOnce(HOMES, CARS);
        assertEquals(554, peak(street), 0.5);
        int busiest = busiest(street);
        assertEquals("18:15", time(busiest));
        assertEquals(36, CARS.stream().filter(car -> car.arrives() <= busiest && busiest < car.arrives() + 3).count());
        assertEquals(100, CARS.stream().map(Car::home).distinct().count());
        assertNotNull(streetMap(CARS, busiest));
    }

    @Test
    public void testStep3() {
        assertEquals(0, chance(25, EveryCarAtSix::atOnce), 1e-9);
        assertEquals(0.244, chance(50, EveryCarAtSix::atOnce), 1e-9);
        assertEquals(0.648, chance(60, EveryCarAtSix::atOnce), 1e-9);
        assertEquals(0.986, chance(75, EveryCarAtSix::atOnce), 1e-9);
        assertEquals(1, chance(100, EveryCarAtSix::atOnce), 1e-9);
    }

    @Test
    public void testStep4() {
        assertEquals(peak(HOMES), peak(smart(HOMES, CARS)), 1e-6);
        assertEquals(288, peak(smart(HOMES, cars(300, new Random(1)))), 0.5);
        assertEquals(0, chance(300, EveryCarAtSix::smart), 1e-9);
        assertEquals(38, EVERY_DAY.divide(CHARGER).getInUnit(Duration.Unit.min), 0.5);
        assertNotNull(chart(CARS));
    }

    @Test
    public void testStep5() {
        List<Power> street = atOnce(HOMES, cars(300, new Random(1)));
        assertEquals(1155, peak(street), 0.5);
        assertEquals(1227, battery(street).getInUnit(Energy.Unit.kWh), 0.5);
        assertEquals(1.0 / 3, battery(street).divide(new Energy(3916, Energy.Unit.kWh)).si, 0.03);
    }

    @Test
    public void testStep6() {
        List<Power> street = sunnyDay();
        Power lowest = Collections.min(street, Comparator.comparingDouble(power -> power.si));
        assertEquals(-602, kw(lowest), 0.5);
        assertEquals(13, street.indexOf(lowest));
        assertEquals(19, Math.ceil((602 - 400) / 11.0));
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(618, peak(HOMES) + 1.31 * 300, 0.5);
        assertEquals(540, most(HOMES), 20);
    }

    private static double peak(List<Power> street) {
        return kw(street.get(busiest(street)));
    }

    @Test
    public void testEverybodyAtTwo() {
        List<Power> street = atTwo(HOMES, CARS);
        assertEquals("2:00", time(busiest(street)));
        assertEquals(1100 + kw(HOMES.get(56)), peak(street), 1e-6);
        assertEquals(1179, peak(street), 0.5);
    }

    @Test
    public void testSlowChargers() {
        Charging slow = (homes, cars) -> atOnce(homes, cars, new Power(3.7, Power.Unit.kW));
        assertEquals(472, peak(slow.street(HOMES, CARS)), 0.5);
        assertEquals("19:00", time(busiest(slow.street(HOMES, CARS))));
        assertEquals(0, chance(50, slow), 1e-9);
        assertEquals(0.012, chance(60, slow), 1e-9);
        assertEquals(0.794, chance(75, slow), 1e-9);
        assertEquals(1, chance(100, slow), 1e-9);
        assertEquals(1.9, 7 / 3.7, 0.05);
    }

    @Test
    public void testFairPlan() {
        assertEquals("4:00", time(64));
        assertEquals(27, full(HOMES, CARS, 64));
        assertEquals(100, full(HOMES, CARS, LEAVE));
    }
}
