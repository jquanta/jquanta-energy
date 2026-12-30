package jquanta.energy.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.WorldMap;
import jquanta.energy.Resources;
import jquanta.energy.grid.House;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Solution of the exercise in exercises/docs/level-3/2_every_car_at_six/every_car_at_six.md. */
public class EveryCarAtSix {

    /** 300 real houses in the neighborhood Nieuwland in Amersfoort, in the Netherlands. */
    static final List<House> HOUSES = House.fromResource("/data/netherlands/openstreetmap/houses_amersfoort.csv");
    /** The machine that brings electricity from the big cables to the street. It can carry this much. */
    static final Power TRANSFORMER = new Power(400, Power.Unit.kW);
    static final Power CHARGER = new Power(11, Power.Unit.kW);
    /** What a car needs every evening, for about 37 kilometers. */
    static final Energy EVERY_DAY = new Energy(7, Energy.Unit.kWh);
    static final Duration QUARTER = new Duration(15, Duration.Unit.min);
    /** The day begins at 12:00, so the night is in the middle. There are 96 quarters. */
    static final int QUARTERS = 96;
    /** 18:00, and 7:00 the next morning. */
    static final int SIX_O_CLOCK = 24;
    static final int LEAVE = 76;

    /** How often we try a street, each time with other cars. */
    static final int EVENINGS = 500;

    public static void main(String[] args) {
        // Step 1
        List<Power> homes = homes();
        int busiest = busiest(homes);
        System.out.printf("Homes: %.0f kW at %s, room for %.1f cars%n", kw(homes.get(busiest)), time(busiest),
                TRANSFORMER.subtract(homes.get(busiest)).divide(CHARGER).si);

        // Step 2
        List<Car> cars = cars(100, new Random(1));
        List<Power> atOnce = atOnce(homes, cars);
        System.out.printf("100 cars at once: %.0f kW at %s%n", kw(atOnce.get(busiest(atOnce))), time(busiest(atOnce)));
        streetMap(cars, busiest(atOnce)).show();

        // Step 3
        for (int count : new int[] {25, 50, 60, 75, 100, 150}) {
            System.out.printf("%d cars: too much in %.1f%% of the evenings%n", count, 100 * chance(count, EveryCarAtSix::atOnce));
        }

        // Step 4
        List<Power> smart = smart(homes, cars);
        System.out.printf("100 smart cars: %.0f kW at %s%n", kw(smart.get(busiest(smart))), time(busiest(smart)));
        chart(cars).show();
        for (int count : new int[] {100, 200, 300}) {
            List<Power> street = smart(homes, cars(count, new Random(1)));
            System.out.printf("%d smart cars: %.0f kW, chance %.1f%%%n", count, kw(street.get(busiest(street))),
                    100 * chance(count, EveryCarAtSix::smart));
        }

        // Step 5
        List<Power> all = atOnce(homes, cars(300, new Random(1)));
        System.out.printf("300 cars at once: %.0f kW, battery of %.0f kWh%n", kw(all.get(busiest(all))),
                battery(all).getInUnit(Energy.Unit.kWh));

        // Step 6
        List<Power> sunny = sunnyDay();
        for (int hour = 0; hour < 24; hour++) {
            System.out.printf("%d: %.0f  ", hour, kw(sunny.get(hour)));
        }
        System.out.println();
        System.out.printf("Most: %.0f kW back%n", -kw(Collections.min(sunny, Comparator.comparingDouble(power -> power.si))));

        // Extra challenges
        System.out.printf("With heat pumps on the coldest day: %.0f kW%n", kw(homes.get(busiest).add(new Power(1.31 * 300, Power.Unit.kW))));
        System.out.printf("Most smart cars: %d%n", most(homes));
        List<Power> atTwo = atTwo(homes, cars);
        System.out.printf("All start at 2:00: %.0f kW at %s%n", kw(atTwo.get(busiest(atTwo))), time(busiest(atTwo)));
        for (double charger : new double[] {11, 7.4, 3.7}) {
            Charging plan = (street, some) -> atOnce(street, some, new Power(charger, Power.Unit.kW));
            List<Power> street = plan.street(homes, cars);
            System.out.printf("Chargers of %.1f kW: 100 cars %.0f kW", charger, kw(street.get(busiest(street))));
            for (int count : new int[] {50, 60, 75, 100}) {
                System.out.printf(", %d cars %.1f%%", count, 100 * chance(count, plan));
            }
            System.out.println();
        }
        System.out.printf("Full at 4:00: %d of 100 smart cars, at 7:00: %d%n", full(homes, cars, FOUR_O_CLOCK),
                full(homes, cars, LEAVE));
    }

    /** What an average home uses on a day in December, and on a holiday in May. Ready for you. */
    private static List<Power> profile(int column) {
        return Resources.parts("/data/germany/bdew/household_day.csv").stream()
                .map(line -> new Power(Double.parseDouble(line[column]), Power.Unit.W)).toList();
    }

    /** Step 1: all homes together, in every quarter from 12:00 to 12:00. */
    static List<Power> homes() {
        List<Power> december = profile(1);
        List<Power> homes = new ArrayList<>();
        for (int i = 0; i < QUARTERS; i++) {
            // The file begins at midnight
            homes.add(december.get((i + 48) % QUARTERS).scaleBy(HOUSES.size()));
        }
        return homes;
    }

    /** Step 1: the quarter with the most power. */
    static int busiest(List<Power> street) {
        int busiest = 0;
        for (int i = 0; i < street.size(); i++) {
            if (street.get(i).gt(street.get(busiest))) {
                busiest = i;
            }
        }
        return busiest;
    }

    /** Step 2: so many cars, each at another house. Most of them come home around 18:00. Ready for you. */
    static List<Car> cars(int count, Random random) {
        List<House> houses = new ArrayList<>(HOUSES);
        Collections.shuffle(houses, random);
        List<Car> cars = new ArrayList<>();
        for (House house : houses.subList(0, count)) {
            // Two out of three come within an hour from 18:00
            int arrives = SIX_O_CLOCK + (int) Math.round(random.nextGaussian() * 4);
            cars.add(new Car(house, Math.clamp(arrives, 0, LEAVE - 12), EVERY_DAY));
        }
        return cars;
    }

    /** What the charger gives in one quarter: 2.75 kWh, or less if the car needs less. */
    static Energy inQuarter(Energy stillNeeds) {
        return inQuarter(stillNeeds, CHARGER);
    }

    private static Energy inQuarter(Energy stillNeeds, Power charger) {
        Energy most = charger.multiply(QUARTER);
        return stillNeeds.lt(most) ? stillNeeds : most;
    }

    /** Step 2: every car starts when it comes home. */
    static List<Power> atOnce(List<Power> homes, List<Car> cars) {
        return atOnce(homes, cars, CHARGER);
    }

    /** Extra: the same, with another charger. */
    static List<Power> atOnce(List<Power> homes, List<Car> cars, Power charger) {
        List<Power> street = new ArrayList<>(homes);
        for (Car car : cars) {
            Energy needs = car.needs();
            for (int i = car.arrives(); needs.gt(Energy.ZERO); i++) {
                Energy energy = inQuarter(needs, charger);
                street.set(i, street.get(i).add(energy.divide(QUARTER)));
                needs = needs.subtract(energy);
            }
        }
        return street;
    }

    /** Step 3: whether the transformer has to carry too much, in at least one quarter. */
    static boolean tooMuch(List<Power> street) {
        return street.get(busiest(street)).gt(TRANSFORMER);
    }

    /** Step 3: in which part of the evenings is it too much? */
    static double chance(int count, Charging plan) {
        List<Power> homes = homes();
        Random random = new Random(1);
        int wrong = 0;
        for (int evening = 0; evening < EVENINGS; evening++) {
            if (tooMuch(plan.street(homes, cars(count, random)))) {
                wrong++;
            }
        }
        return (double) wrong / EVENINGS;
    }

    /** Step 4: every car looks for the quietest quarters before 7:00. */
    static List<Power> smart(List<Power> homes, List<Car> cars) {
        List<Power> street = new ArrayList<>(homes);
        for (Car car : cars) {
            List<Integer> quarters = quietest(street, car);
            Energy needs = car.needs();
            for (int i = 0; needs.gt(Energy.ZERO); i++) {
                Energy energy = inQuarter(needs);
                int quarter = quarters.get(i);
                street.set(quarter, street.get(quarter).add(energy.divide(QUARTER)));
                needs = needs.subtract(energy);
            }
        }
        return street;
    }

    /** Step 4: all quarters that this car can use, the quietest one first. */
    private static List<Integer> quietest(List<Power> street, Car car) {
        List<Integer> quarters = new ArrayList<>();
        for (int i = car.arrives(); i < LEAVE; i++) {
            quarters.add(i);
        }
        quarters.sort(Comparator.comparingDouble(i -> street.get(i).si));
        return quarters;
    }

    /** Step 5: a battery next to the transformer gives everything above 400 kW. How large must it be? */
    static Energy battery(List<Power> street) {
        Energy total = Energy.ZERO;
        for (Power power : street) {
            if (power.gt(TRANSFORMER)) {
                total = total.add(power.subtract(TRANSFORMER).multiply(QUARTER));
            }
        }
        return total;
    }

    /** Step 6: 10 solar panels on every roof, that give 4 kW in full sun. A part gets lost. */
    static final Power PANELS = new Power(4 * 0.85, Power.Unit.kW);

    /** Step 6: the street on 1 May 2025, for every hour from midnight. Below zero, electricity goes back into the grid. */
    static List<Power> sunnyDay() {
        List<Power> may = profile(2);
        List<Power> street = new ArrayList<>();
        for (String[] line : Resources.parts("/data/europe/era5/sunny_day.csv")) {
            int hour = Integer.parseInt(line[0]);
            double partOfFullSun = Double.parseDouble(line[1]) / 1000;
            Power home = may.get(4 * hour).subtract(PANELS.scaleBy(partOfFullSun));
            street.add(home.scaleBy(HOUSES.size()));
        }
        return street;
    }

    /** Extra: how many smart cars fit, if every home may have more than one? */
    static int most(List<Power> homes) {
        List<Car> cars = new ArrayList<>();
        Random random = new Random(1);
        while (!tooMuch(smart(homes, cars))) {
            cars.addAll(cars(20, random));
        }
        return cars.size() - 20;
    }

    private static final int TWO_O_CLOCK = 56;
    private static final int FOUR_O_CLOCK = 64;

    /** Extra: every car waits for the cheap hour, and then they all start together. */
    static List<Power> atTwo(List<Power> homes, List<Car> cars) {
        return atOnce(homes, cars.stream()
                .map(car -> new Car(car.home(), Math.max(car.arrives(), TWO_O_CLOCK), car.needs())).toList());
    }

    /** Extra: how many smart cars are full before this quarter begins? */
    static int full(List<Power> homes, List<Car> cars, int before) {
        List<Power> street = homes;
        int full = 0;
        for (Car car : cars) {
            List<Power> withCar = smart(street, List.of(car));
            int last = 0;
            for (int i = 0; i < QUARTERS; i++) {
                if (withCar.get(i).gt(street.get(i))) {
                    last = i;
                }
            }
            if (last < before) {
                full++;
            }
            street = withCar;
        }
        return full;
    }

    /** Step 4: the street with and without a plan. */
    static SimpleChart chart(List<Car> cars) {
        SimpleChart chart = new SimpleChart("A street with " + cars.size() + " electric cars");
        chart.setXAxis("Hours after 12:00", Duration.Unit.h);
        chart.setYAxis("Power of the whole street", Power.Unit.kW);
        List<Power> homes = homes();
        List<Power> atOnce = atOnce(homes, cars);
        List<Power> smart = smart(homes, cars);
        for (int i = 0; i < QUARTERS; i++) {
            Duration time = QUARTER.scaleBy(i);
            chart.addPoint("Only the homes", time, homes.get(i));
            chart.addPoint("Charge at once", time, atOnce.get(i));
            chart.addPoint("Smart charging", time, smart.get(i));
            chart.addPoint("What the transformer can carry", time, TRANSFORMER);
        }
        return chart;
    }

    /** Step 2: which cars are charging in this quarter? */
    static WorldMap streetMap(List<Car> cars, int quarter) {
        WorldMap map = new WorldMap("Nieuwland at " + time(quarter));
        map.setView(GeoBounds.around(HOUSES.stream().map(House::center).toList()));
        List<House> withCar = cars.stream().map(Car::home).toList();
        List<House> charging = cars.stream().filter(car -> car.arrives() <= quarter && quarter < car.arrives() + 3)
                .map(Car::home).toList();
        addHouses(map, "No electric car", HOUSES.stream().filter(house -> !withCar.contains(house)).toList(), new Color(0x8A97A6));
        addHouses(map, "Has a car", withCar.stream().filter(house -> !charging.contains(house)).toList(), new Color(0x1F5FA8));
        addHouses(map, "Is charging now", charging, new Color(0xD93A1E));
        map.addInfo("Charging now", charging.size() + " cars");
        map.addSource("Houses: © OpenStreetMap contributors", "https://www.openstreetmap.org/copyright");
        return map;
    }

    private static void addHouses(WorldMap map, String name, List<House> houses, Color color) {
        houses.forEach(house -> map.addArea(name, house.outline(), color));
    }

    /** Such as "18:15" for quarter 25. */
    static String time(int quarter) {
        int minutes = (12 * 60 + 15 * quarter) % (24 * 60);
        return String.format("%d:%02d", minutes / 60, minutes % 60);
    }

    static double kw(Power power) {
        return power.getInUnit(Power.Unit.kW);
    }
}
