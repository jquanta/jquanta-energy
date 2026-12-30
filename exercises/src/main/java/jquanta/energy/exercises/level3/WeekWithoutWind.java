package jquanta.energy.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import jquanta.energy.grid.Interconnector;
import jquanta.energy.grid.WindTurbine;
import jquanta.energy.market.EnergyPrice;
import jquanta.energy.market.PriceTable;
import jquanta.energy.weather.HourWeather;
import org.djunits.quantity.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Solution of the exercise in exercises/docs/level-3/1_week_without_wind/week_without_wind.md. */
public class WeekWithoutWind {

    /** The wind and the sun of every hour from 4 to 10 November 2024. */
    static final List<HourWeather> WEATHER = HourWeather.fromResource("/data/europe/era5/week_2024_11.csv");
    /** The price of every hour in the same week, in five countries. */
    static final PriceTable PRICES = PriceTable.fromResource("/data/europe/ember/week_2024_11.csv");
    static final LocalDate WEDNESDAY = LocalDate.of(2024, 11, 6);

    /** All wind turbines of the Netherlands at the end of 2024: the first four are at sea, the others on land. */
    static final Map<String, Power> TURBINES = turbines();
    /** Most of them are smaller than the newest ones. This one stands in the wind farm Borssele. */
    static final WindTurbine TYPE = new WindTurbine(new Length(167, Length.Unit.m), new Power(8, Power.Unit.MW), 0.43,
            new Speed(3, Speed.Unit.m_s), new Speed(25, Speed.Unit.m_s));
    /** Our model against the real electricity of that month: 73% is left. */
    static final double LEFT = 0.73;
    /** All solar panels of the Netherlands together, in full sun: 1000 watts on a square meter. */
    static final Power PANELS = new Power(24.8, Power.Unit.GW);
    static final Power FULL_SUN = new Power(1000, Power.Unit.W);

    static final Power NUCLEAR = new Power(0.48, Power.Unit.GW);
    static final Power AVERAGE_USE = new Power(14.25, Power.Unit.GW);
    static final Duration ONE_HOUR = new Duration(1, Duration.Unit.h);
    static final String HOME = "Netherlands";

    private static Map<String, Power> turbines() {
        Map<String, Power> turbines = new LinkedHashMap<>();
        turbines.put("Borssele", new Power(1502, Power.Unit.MW));
        turbines.put("Hollandse Kust Zuid", new Power(1658, Power.Unit.MW));
        turbines.put("Hollandse Kust Noord", new Power(987, Power.Unit.MW));
        turbines.put("Gemini", new Power(600, Power.Unit.MW));
        turbines.put("Flevoland", new Power(2320, Power.Unit.MW));
        turbines.put("Groningen", new Power(2320, Power.Unit.MW));
        turbines.put("Zeeland", new Power(2320, Power.Unit.MW));
        return turbines;
    }

    public static void main(String[] args) {
        // Step 1
        List<HourWeather> wednesday = day(WEDNESDAY);
        for (int day = 0; day < 7; day++) {
            List<HourWeather> hours = WEATHER.subList(24 * day, 24 * day + 24);
            System.out.printf("%s: wind %.1f GWh, sun %.1f GWh, use %.0f GWh, so %.0f%%%n", hours.getFirst().day(),
                    gwh(sum(hours, WeekWithoutWind::wind)), gwh(sum(hours, WeekWithoutWind::sun)),
                    gwh(sum(hours, WeekWithoutWind::use)), 100 * (gwh(sum(hours, WeekWithoutWind::wind))
                            + gwh(sum(hours, WeekWithoutWind::sun))) / gwh(sum(hours, WeekWithoutWind::use)));
        }
        Power all = TURBINES.values().stream().reduce(Power.ZERO, Power::add);
        System.out.printf("All turbines %.1f GW, the least wind %.3f GW%n", gw(all),
                WEATHER.stream().mapToDouble(hour -> gw(wind(hour))).min().orElseThrow());

        // Step 2
        System.out.printf("Week: wind %.0f, sun %.0f, use %.0f GWh%n", gwh(sum(WEATHER, WeekWithoutWind::wind)),
                gwh(sum(WEATHER, WeekWithoutWind::sun)), gwh(sum(WEATHER, WeekWithoutWind::use)));
        chart().show();

        // Step 3
        HourWeather evening = wednesday.get(17);
        for (Interconnector cable : Interconnector.NORTH_SEA) {
            System.out.println(describe(cable, evening) + "  " + price(cable.from(), evening) + " " + price(cable.to(), evening));
        }
        cableMap(evening).show();
        System.out.printf("Through the cables: %.2f GW, in the week %.0f GWh, on Wednesday %.0f GWh%n", gw(fromCables(evening)),
                gwh(sum(WEATHER, WeekWithoutWind::fromCables)), gwh(sum(wednesday, WeekWithoutWind::fromCables)));
        for (Interconnector cable : Interconnector.NORTH_SEA) {
            if (cable.touches(HOME)) {
                System.out.println(cable.name() + " to the Netherlands: " + WEATHER.stream()
                        .filter(hour -> to(cable, hour).equals(HOME)).count() + " hours of " + WEATHER.size());
            }
        }

        // Step 4
        System.out.printf("Gap: %.0f GWh in the week, at most %.1f GW, %s%n", gwh(sum(WEATHER, hour -> gap(hour, 1))),
                gw(gap(worstHour(1), 1)), worstHour(1).day() + " at " + worstHour(1).hour() + ":00");
        for (String place : List.of("Denmark", "Norway", "United Kingdom", "Germany")) {
            System.out.printf("%s: %.0f%% of full power%n", place, 100 * wednesday.stream()
                    .mapToDouble(hour -> TYPE.part(hour.wind().get(place))).average().orElseThrow());
        }

        // Step 5 and 6
        for (int times : new int[] {1, 2, 3, 5, 10}) {
            System.out.printf("%d times: largest gap %.1f GW", times, gw(gap(worstHour(times), times)));
            for (double size : new double[] {0, 10, 100, 1000}) {
                System.out.printf(", with %.0f GWh: %.0f", size, gwh(missing(times, new Energy(size, Energy.Unit.GWh))));
            }
            System.out.println();
        }
        futureChart(5).show();

        // Extra challenges
        System.out.printf("Only 5 times the wind: %.0f GWh missing, only 5 times the sun: %.0f GWh%n",
                gwh(missing(hour -> gap(hour, 5, 1))), gwh(missing(hour -> gap(hour, 1, 5))));
        System.out.printf("NorNed ten times as large: %.0f GWh missing%n", gwh(missing(hour -> gapWithNorNed(hour, 10))));
        System.out.printf("Everybody a bit less: at most %.1f GW%n", gw(largest(WeekWithoutWind::gapWithLess)));
        for (int size : new int[] {1, 10, 50}) {
            Energy batteries = new Energy(size, Energy.Unit.GWh);
            System.out.printf("A clever battery of %d GWh: at most %.1f GW, with 5 times as much wind and sun %.1f GW%n", size,
                    gw(lowestLimit(hour -> gap(hour, 1), batteries)), gw(lowestLimit(hour -> gap(hour, 5), batteries)));
        }
    }

    static List<HourWeather> day(LocalDate day) {
        return WEATHER.stream().filter(hour -> hour.day().equals(day)).toList();
    }

    /** Step 1: the power of all wind turbines in this hour. */
    static Power wind(HourWeather hour) {
        Power total = Power.ZERO;
        for (Map.Entry<String, Power> farm : TURBINES.entrySet()) {
            double part = TYPE.part(hour.wind().get(farm.getKey()));
            total = total.add(farm.getValue().scaleBy(part * LEFT));
        }
        return total;
    }

    /** Step 1: the power of all solar panels in this hour. */
    static Power sun(HourWeather hour) {
        return PANELS.scaleBy(hour.sunshine().divide(FULL_SUN).si);
    }

    /** What the country uses in every hour of the day, compared to the average. Our estimate. */
    private static final double[] SHAPE = {0.79, 0.76, 0.75, 0.75, 0.77, 0.83, 0.94, 1.06, 1.11, 1.11, 1.10, 1.10,
            1.10, 1.09, 1.09, 1.10, 1.14, 1.22, 1.22, 1.17, 1.10, 1.03, 0.93, 0.85};

    /** What the whole country uses in this hour. On Saturday and Sunday, that is less. Ready for you. */
    static Power use(HourWeather hour) {
        DayOfWeek day = hour.day().getDayOfWeek();
        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
        return AVERAGE_USE.scaleBy(SHAPE[hour.hour()] * (weekend ? 0.9 : 1.04));
    }

    /** Step 2: a power that changes every hour. Each hour, it gives an amount of energy. */
    static Energy sum(List<HourWeather> hours, Function<HourWeather, Power> power) {
        Energy total = Energy.ZERO;
        for (HourWeather hour : hours) {
            total = total.add(power.apply(hour).multiply(ONE_HOUR));
        }
        return total;
    }

    /** The price in this country, in the same hour. */
    static EnergyPrice price(String country, HourWeather hour) {
        return PRICES.prices(country).get(WEATHER.indexOf(hour)).price();
    }

    /** Step 3: electricity flows from the cheap country to the expensive one. */
    static String to(Interconnector cable, HourWeather hour) {
        boolean cheaper = price(cable.from(), hour).compareTo(price(cable.to(), hour)) < 0;
        return cheaper ? cable.to() : cable.from();
    }

    /** Step 3: what comes into the country, minus what goes out. Every cable is full. */
    static Power fromCables(HourWeather hour) {
        Power total = Power.ZERO;
        for (Interconnector cable : Interconnector.NORTH_SEA) {
            if (cable.touches(HOME)) {
                if (to(cable, hour).equals(HOME)) {
                    total = total.add(Interconnector.arrives(cable.capacity()));
                } else {
                    total = total.subtract(cable.capacity());
                }
            }
        }
        return total;
    }

    /**
     * Step 4: what is still missing in this hour, so what the power stations have to make. Below zero, there is too much.
     *
     * @param times how many times as much wind and sun as in 2024
     */
    static Power gap(HourWeather hour, double times) {
        return gap(hour, times, times);
    }

    /** Extra: with one number for the wind, and another one for the sun. */
    static Power gap(HourWeather hour, double timesWind, double timesSun) {
        Power weather = wind(hour).scaleBy(timesWind).add(sun(hour).scaleBy(timesSun));
        return use(hour).subtract(weather).subtract(NUCLEAR).subtract(fromCables(hour));
    }

    /** Step 4: the hour with the largest gap. */
    static HourWeather worstHour(double times) {
        HourWeather worst = WEATHER.getFirst();
        for (HourWeather hour : WEATHER) {
            if (gap(hour, times).gt(gap(worst, times))) {
                worst = hour;
            }
        }
        return worst;
    }

    /** Step 6: what is still missing in the whole week, with batteries of this size. They start full. */
    static Energy missing(double times, Energy size) {
        Energy inBattery = size;
        Energy missing = Energy.ZERO;
        for (HourWeather hour : WEATHER) {
            Energy after = inBattery.subtract(gap(hour, times).multiply(ONE_HOUR));
            if (after.lt(Energy.ZERO)) {
                missing = missing.subtract(after);
                inBattery = Energy.ZERO;
            } else {
                inBattery = after.gt(size) ? size : after;
            }
        }
        return missing;
    }

    /** Extra: everything that is missing without batteries. Hours with too much don't help the others. */
    static Energy missing(Function<HourWeather, Power> gap) {
        return sum(WEATHER.stream().filter(hour -> gap.apply(hour).gt(Power.ZERO)).toList(), gap);
    }

    /** Extra: the largest gap of all hours. */
    static Power largest(Function<HourWeather, Power> gap) {
        return WEATHER.stream().map(gap).max(Comparator.comparingDouble(power -> power.si)).orElseThrow();
    }

    /** Extra: the gap if the cable NorNed were so many times as large. */
    static Power gapWithNorNed(HourWeather hour, double times) {
        Interconnector norNed = Interconnector.NORTH_SEA.stream().filter(cable -> cable.name().equals("NorNed")).findFirst()
                .orElseThrow();
        Power more = norNed.capacity().scaleBy(times - 1);
        return to(norNed, hour).equals(HOME) ? gap(hour, 1).subtract(Interconnector.arrives(more)) : gap(hour, 1).add(more);
    }

    /** Extra: the gap if everybody uses 5% less from 17:00 to 20:00. */
    static Power gapWithLess(HourWeather hour) {
        boolean evening = hour.hour() >= 17 && hour.hour() < 20;
        return evening ? gap(hour, 1).subtract(use(hour).scaleBy(0.05)) : gap(hour, 1);
    }

    /**
     * Extra: the power stations never give more than this limit, and the batteries do the rest. When the gap is smaller than the
     * limit, the power stations fill the batteries again. Is there enough in the batteries in every hour?
     */
    static boolean enough(Function<HourWeather, Power> gap, Energy size, Power limit) {
        Energy inBattery = size;
        for (HourWeather hour : WEATHER) {
            Energy after = inBattery.subtract(gap.apply(hour).subtract(limit).multiply(ONE_HOUR));
            if (after.lt(Energy.ZERO)) {
                return false;
            }
            inBattery = after.gt(size) ? size : after;
        }
        return true;
    }

    /** Extra: the lowest limit that works. It starts at the largest gap, and goes down by 10 megawatts each time. */
    static Power lowestLimit(Function<HourWeather, Power> gap, Energy size) {
        Power step = new Power(10, Power.Unit.MW);
        Power limit = largest(gap);
        while (enough(gap, size, limit.subtract(step))) {
            limit = limit.subtract(step);
        }
        return limit;
    }

    /** Step 2: the use, the wind and the sun in every hour. */
    static SimpleChart chart() {
        return chart("The Netherlands, 4 to 10 November 2024", 1);
    }

    /** Step 5: the same week, with much more wind and sun. */
    static SimpleChart futureChart(int times) {
        return chart("The same week, with " + times + " times as much wind and sun", times);
    }

    private static SimpleChart chart(String title, int times) {
        SimpleChart chart = new SimpleChart(title);
        chart.setXAxis("Since Monday 0:00", Duration.Unit.day);
        chart.setYAxis("Power", Power.Unit.GW);
        for (int i = 0; i < WEATHER.size(); i++) {
            HourWeather hour = WEATHER.get(i);
            Duration time = ONE_HOUR.scaleBy(i);
            chart.addPoint("What we use", time, use(hour));
            chart.addPoint("Wind and sun", time, wind(hour).add(sun(hour)).scaleBy(times));
            chart.addPoint("Only wind", time, wind(hour).scaleBy(times));
        }
        return chart;
    }

    /** Step 3: the cables in the sea, and which way the electricity goes. */
    static WorldMap cableMap(HourWeather hour) {
        WorldMap map = new WorldMap("Cables on " + hour.day() + ", from " + hour.hour() + ":00");
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/europe.csv"));
        map.setView(new GeoBounds(51, -3, 60.5, 12));
        for (Interconnector cable : Interconnector.NORTH_SEA) {
            map.addCorridor(describe(cable, hour), cable.route());
        }
        for (String country : PRICES.countries()) {
            map.addInfo(country, price(country, hour).toString());
        }
        map.addSource("Prices: Ember, CC BY 4.0", "https://ember-energy.org");
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }

    /** Such as "NorNed, to the Netherlands". */
    static String describe(Interconnector cable, HourWeather hour) {
        return cable.name() + ", to " + to(cable, hour);
    }

    static double gw(Power power) {
        return power.getInUnit(Power.Unit.GW);
    }

    static double gwh(Energy energy) {
        return energy.getInUnit(Energy.Unit.GWh);
    }
}
