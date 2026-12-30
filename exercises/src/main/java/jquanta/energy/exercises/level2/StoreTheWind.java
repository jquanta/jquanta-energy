package jquanta.energy.exercises.level2;

import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.SimpleMap;
import jquanta.common.maps.WorldMap;
import jquanta.energy.grid.WindTurbine;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.List;

/** Solution of the exercise in exercises/docs/level-2/1_store_the_wind/store_the_wind.md. */
public class StoreTheWind {

    static final Energy GIGAWATT_HOUR = new Energy(1, Energy.Unit.GWh);
    /** What an average home in the Netherlands uses in a year. */
    static final Energy HOME_IN_YEAR = new Energy(2500, Energy.Unit.kWh);
    /** What the whole country used on an average day in November 2024. */
    static final Energy COUNTRY_IN_DAY = new Energy(342, Energy.Unit.GWh);
    static final Energy DARK_WEEK = COUNTRY_IN_DAY.scaleBy(7);

    /** Between the mountains, as in Wales. */
    static final Lake MOUNTAINS = new Lake("A lake in the mountains", new Length(500, Length.Unit.m), new Length(30, Length.Unit.m));
    /** With a high dike around it, in a country without mountains. */
    static final Lake FLAT_LAND = new Lake("A lake with a dike", new Length(15, Length.Unit.m), new Length(15, Length.Unit.m));
    static final Batteries BATTERIES = new Batteries("Batteries");
    static final Hydrogen HYDROGEN = new Hydrogen("Hydrogen in tanks");

    static final List<Storage> ALL = List.of(MOUNTAINS, FLAT_LAND, BATTERIES, HYDROGEN);

    /** The middle of the circles. Change it to your own town. */
    static final GeoPlace HERE = new GeoPlace(52.156, 5.387);

    public static void main(String[] args) {
        // Step 1
        System.out.printf("1 GWh is a day for %,.0f homes%n", homesForDay(GIGAWATT_HOUR));
        Duration turbine = GIGAWATT_HOUR.divide(WindTurbine.IEA_15_MW.largest());
        System.out.printf("A turbine of 15 MW makes it in %.0f hours%n", turbine.getInUnit(Duration.Unit.h));

        // Step 2
        for (Lake lake : List.of(MOUNTAINS, FLAT_LAND)) {
            System.out.printf("%s: %.4f kWh from a cubic meter, %,.0f cubic meters, %s%n", lake.name(),
                    lake.fromCubicMeter().getInUnit(Energy.Unit.kWh), lake.water(GIGAWATT_HOUR).si, area(lake.area(GIGAWATT_HOUR)));
        }

        // Step 3
        int boxes = BATTERIES.boxes(GIGAWATT_HOUR);
        System.out.printf("%d boxes, %,.0f t, %s%n", boxes, Batteries.MASS_OF_BOX.scaleBy(boxes).getInUnit(Mass.Unit.t),
                area(BATTERIES.area(GIGAWATT_HOUR)));

        // Step 4
        System.out.printf("%,.0f t of hydrogen, %s, %.1f%% comes back%n", HYDROGEN.mass(GIGAWATT_HOUR).getInUnit(Mass.Unit.t),
                area(HYDROGEN.area(GIGAWATT_HOUR)), 100 * HYDROGEN.comesBack());

        // Step 5
        print(GIGAWATT_HOUR);

        // Step 6
        cityMap(GIGAWATT_HOUR).show();
        System.out.printf("A dark week is %,.0f GWh%n", DARK_WEEK.getInUnit(Energy.Unit.GWh));
        print(DARK_WEEK);
        countryMap(DARK_WEEK).show();
        System.out.printf("%,d boxes%n", BATTERIES.boxes(DARK_WEEK));

        // Extra challenges
        System.out.printf("%.1f caves%n", caves(DARK_WEEK));
        Energy lievense = new Energy(120, Energy.Unit.TJ);
        System.out.printf("Lievense: %.0f GWh, our lake would be %s%n", lievense.getInUnit(Energy.Unit.GWh), area(FLAT_LAND.area(lievense)));
        System.out.printf("%,.0f cars%n", Math.ceil(GIGAWATT_HOUR.divide(new Energy(30, Energy.Unit.kWh)).si));
        System.out.printf("A block of 35 t, 100 m up: %.1f kWh%n", 35_000 * 9.81 * 100 / 3.6e6);
        System.out.printf("Norway: %.0f dark weeks%n", new Energy(87, Energy.Unit.TWh).divide(DARK_WEEK).si);
        System.out.printf("Batteries: %.0f million dollars for 1 GWh, %.0f billion for the dark week%n",
                dollarsForBatteries(GIGAWATT_HOUR) / 1e6, dollarsForBatteries(DARK_WEEK) / 1e9);
    }

    /** Step 1: how many homes can use this for a day? */
    static double homesForDay(Energy energy) {
        Energy homeInDay = HOME_IN_YEAR.divideBy(365);
        return energy.divide(homeInDay).si;
    }

    /** Step 5: a line for every way to store it. */
    static void print(Energy back) {
        for (Storage storage : ALL) {
            Energy in = storage.putIn(back);
            System.out.printf("%s: %s, put in %.2f GWh, %.0f%% lost%n", storage.name(), area(storage.area(back)),
                    in.getInUnit(Energy.Unit.GWh), 100 * (1 - storage.comesBack()));
        }
    }

    /** Step 6: the radius of a circle with this area. */
    static Length radius(Area area) {
        return new Length(Math.sqrt(area.si / Math.PI), Length.Unit.m);
    }

    /** Step 6: circles around your own town. */
    static SimpleMap cityMap(Energy back) {
        SimpleMap map = new SimpleMap("How big is " + back.getInUnit(Energy.Unit.GWh) + " GWh?");
        for (Storage storage : ALL) {
            map.addArea(storage.name(), GeoPolygon.circle(HERE, radius(storage.area(back))));
        }
        return map;
    }

    /** Step 6: the same circles for a whole country, next to each other. */
    static WorldMap countryMap(Energy back) {
        WorldMap map = new WorldMap("A dark week for the Netherlands");
        map.setLand(GeoPolygon.fromResource("/data/world/natural-earth/europe.csv"));
        map.setView(new GeoBounds(50.6, 2.5, 53.8, 8));
        map.addArea("The Netherlands", GeoPolygon.fromResource("/data/world/natural-earth/countries/netherlands.csv"),
                new Color(0xE9D49A));
        List<GeoPlace> places = List.of(new GeoPlace(51.55, 5.6), new GeoPlace(52.35, 5.35), new GeoPlace(51.85, 5.0),
                new GeoPlace(51.9, 5.9));
        for (int i = 0; i < ALL.size(); i++) {
            Storage storage = ALL.get(i);
            map.addArea(storage.name(), GeoPolygon.circle(places.get(i), radius(storage.area(back))));
        }
        map.addSource("Made with Natural Earth", "https://www.naturalearthdata.com");
        return map;
    }

    /** Extra: caves in salt, deep under the ground, with 216 GWh of hydrogen each. 60% of that comes back. */
    static double caves(Energy back) {
        Energy oneCave = new Energy(216, Energy.Unit.GWh).scaleBy(0.6);
        return back.divide(oneCave).si;
    }

    /** Extra: in 2026, a complete battery for the power grid costs 109 dollars for every kWh, on average in the world. */
    static double dollarsForBatteries(Energy back) {
        return 109 * back.getInUnit(Energy.Unit.kWh);
    }

    /** Such as "0.29 km²" for a large area, and "16,313 m²" for a small one. */
    static String area(Area area) {
        return area.si < 100_000 ? String.format("%,.0f m²", area.si) : String.format("%,.2f km²", area.si / 1e6);
    }
}
