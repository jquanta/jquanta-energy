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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Exercise: where did the electricity come from in a week without wind, and what would help?
 *
 * The assignment is in exercises/docs/level-3/1_week_without_wind. Every method below
 * that says TODO is yours to finish.
 */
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
        // Your program starts here
    }

    static List<HourWeather> day(LocalDate day) {
        return WEATHER.stream().filter(hour -> hour.day().equals(day)).toList();
    }

    /** Step 1: the power of all wind turbines in this hour. */
    static Power wind(HourWeather hour) {
        return null; // TODO
    }

    /** Step 1: the power of all solar panels in this hour. */
    static Power sun(HourWeather hour) {
        return null; // TODO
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
        return null; // TODO
    }

    /** The price in this country, in the same hour. */
    static EnergyPrice price(String country, HourWeather hour) {
        return PRICES.prices(country).get(WEATHER.indexOf(hour)).price();
    }

    /** Step 3: electricity flows from the cheap country to the expensive one. */
    static String to(Interconnector cable, HourWeather hour) {
        return null; // TODO
    }

    /** Step 3: what comes into the country, minus what goes out. Every cable is full. */
    static Power fromCables(HourWeather hour) {
        return null; // TODO
    }

    /**
     * Step 4: what is still missing in this hour, so what the power stations have to make. Below zero, there is too much.
     *
     * @param times how many times as much wind and sun as in 2024
     */
    static Power gap(HourWeather hour, double times) {
        return null; // TODO
    }

    /** Step 4: the hour with the largest gap. */
    static HourWeather worstHour(double times) {
        return null; // TODO
    }

    /** Step 6: what is still missing in the whole week, with batteries of this size. They start full. */
    static Energy missing(double times, Energy size) {
        return null; // TODO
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
            // TODO: add a point for the use, for only the wind, and for the wind and the sun together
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
