package jquanta.energy.exercises.level2;

import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.WorldMap;
import jquanta.energy.grid.WindTurbine;
import jquanta.energy.market.EnergyPrice;
import jquanta.energy.market.Euro;
import jquanta.energy.weather.ClimateSquare;
import jquanta.energy.weather.WindSquare;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

/**
 * Exercise: where do you put a wind farm, so that its electricity is as cheap as possible?
 *
 * The assignment is in exercises/docs/level-2/2_where_does_the_wind_farm_go. Every method below
 * that says TODO is yours to finish.
 */
public class WhereDoesTheWindFarmGo {

    /** The North Sea and the water around it, in squares of 0.5 by 0.5 degrees, with the wind of 2025. */
    static final List<WindSquare> SEA = WindSquare.fromResource("/data/europe/era5/north_sea_2025.csv");
    static final WindTurbine TURBINE = WindTurbine.IEA_15_MW;

    /** Turbines take wind from each other, and sometimes one is broken. So 85% is left. */
    static final double LEFT = 0.85;

    /** One turbine, with everything that costs the same everywhere, such as a part of the transformer at sea. */
    static final Euro FIXED = new Euro(40_500_000);
    /** The pole that carries it gets longer and thicker in deeper water. */
    static final Euro FOR_METER_OF_DEPTH = new Euro(75_000);
    /** Its part of the cable to the coast. */
    static final Euro FOR_KILOMETER_OF_CABLE = new Euro(76_000);
    /** In deeper water, you can't put a pole on the bottom anymore. */
    static final Length TOO_DEEP = new Length(60, Length.Unit.m);
    /** What you pay every year: a tenth of the cost, for the loan and for the repairs. */
    static final double EVERY_YEAR = 0.1;

    /** Places on the coast where a cable can come on land. */
    static final Map<String, GeoPlace> COAST = Map.ofEntries(
            Map.entry("Borssele", new GeoPlace(51.43, 3.72)), Map.entry("Maasvlakte", new GeoPlace(51.95, 4.02)),
            Map.entry("IJmuiden", new GeoPlace(52.47, 4.60)), Map.entry("Eemshaven", new GeoPlace(53.44, 6.86)),
            Map.entry("Büsum", new GeoPlace(54.13, 8.85)), Map.entry("Esbjerg", new GeoPlace(55.47, 8.42)),
            Map.entry("Thyborøn", new GeoPlace(56.70, 8.22)), Map.entry("Kristiansand", new GeoPlace(58.14, 8.00)),
            Map.entry("Stavanger", new GeoPlace(58.95, 5.60)), Map.entry("Zeebrugge", new GeoPlace(51.33, 3.18)),
            Map.entry("Lowestoft", new GeoPlace(52.48, 1.76)), Map.entry("Grimsby", new GeoPlace(53.58, -0.05)),
            Map.entry("Blyth", new GeoPlace(55.13, -1.50)), Map.entry("Peterhead", new GeoPlace(57.50, -1.77)));

    public static void main(String[] args) {
        // Your program starts here
    }

    static final Duration YEAR = new Duration(365, Duration.Unit.day);

    /** The square around this place. */
    static WindSquare at(double latitude, double longitude) {
        return WindSquare.closest(SEA, new GeoPlace(latitude, longitude));
    }

    /** Step 1: a wind that blows for a long time counts more. */
    static Speed averageWind(WindSquare square) {
        return null; // TODO
    }

    /** Step 2: what one turbine makes here in a year. */
    static Energy energyInYear(WindSquare square) {
        return null; // TODO
    }

    /** Step 3: the shortest way to a place on the coast. */
    static Length cable(WindSquare square) {
        return null; // TODO
    }

    /** Step 3: what it costs to build one turbine here. */
    static Euro cost(WindSquare square) {
        return null; // TODO
    }

    /** Step 4: the price that you need for your electricity, to pay for the turbine. */
    static EnergyPrice price(WindSquare square) {
        return null; // TODO
    }

    /** Step 4: all squares where a pole can stand on the bottom. */
    static List<WindSquare> possible() {
        return null; // TODO
    }

    /** Step 4: the same squares, from cheap to expensive. */
    static List<WindSquare> cheapest(List<WindSquare> squares) {
        return null; // TODO
    }

    /** Step 6: how many square meters of solar panels make as much? They turn a fifth of the light into electricity. */
    static Area panels(ClimateSquare square, Energy energy) {
        Energy fromSquareMeter = square.sunshine().scaleBy(0.20 * 0.85);
        return new Area(energy.divide(fromSquareMeter).si, Area.Unit.m2);
    }

    static WorldMap windMap() {
        return map("The wind over the North Sea in 2025", SEA, square -> averageWind(square).si,
                "Average wind", "m/s", 8.5, 9, 9.5, 10);
    }

    static WorldMap priceMap() {
        return map("What does the electricity cost?", possible(), square -> price(square).perMegawattHour(),
                "Price", "€/MWh", 70, 75, 80, 90);
    }

    static final List<Color> COLORS = List.of(new Color(0xF6E27A), new Color(0x9CCB6B), new Color(0x3FA79A),
            new Color(0x2B6CA3), new Color(0x4B2A7B));

    /** A map with a color for every square. Ready for you. The four limits make five groups. */
    static WorldMap map(String title, List<WindSquare> squares, ToDoubleFunction<WindSquare> value, String name, String unit,
                        double... limits) {
        WorldMap map = new WorldMap(title);
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/europe.csv"));
        map.setView(new GeoBounds(50.8, -4, 61.2, 13));
        // First all squares of the first group, and so on, so that the legend is in the right order
        for (int group = limits.length; group >= 0; group--) {
            String text = group == 0 ? "less than " + text(limits[0]) : group == limits.length ? "more than " + text(limits[group - 1])
                    : text(limits[group - 1]) + " to " + text(limits[group]);
            for (WindSquare square : squares) {
                if (group(value.applyAsDouble(square), limits) == group) {
                    map.addArea(name + ": " + text + " " + unit, square.outline(), COLORS.get(group));
                }
            }
        }
        map.addSource("Weather: Copernicus ERA5", "https://cds.climate.copernicus.eu/datasets/reanalysis-era5-single-levels");
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }

    /** Such as "9" or "9.5". */
    private static String text(double number) {
        return String.valueOf(number).replace(".0", "");
    }

    private static int group(double value, double... limits) {
        int group = 0;
        while (group < limits.length && value >= limits[group]) {
            group++;
        }
        return group;
    }

    /** Such as "54.75, 7.25: 21 m deep, 82 km of cable, €35.10/MWh". */
    static String describe(WindSquare square) {
        return String.format("%.2f, %.2f: %.0f m deep, %.0f km of cable, %s", square.center().latitude(),
                square.center().longitude(), square.depth().si, cable(square).getInUnit(Length.Unit.km), price(square));
    }

    static double gigawattHours(Energy energy) {
        return energy.getInUnit(Energy.Unit.GWh);
    }
}
