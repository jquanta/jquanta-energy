package jquanta.energy.exercises.level2;

import jquanta.common.maps.GeoBounds;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.SimpleMap;
import jquanta.common.maps.WorldMap;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.List;

/**
 * Exercise: how big is 1 GWh, in water, in batteries and in hydrogen?
 *
 * The assignment is in exercises/docs/level-2/1_store_the_wind. Every method below
 * that says TODO is yours to finish.
 */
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
        System.out.println("A dark week: " + DARK_WEEK.getInUnit(Energy.Unit.GWh) + " GWh");

        // Your program starts here
    }

    /** Step 1: how many homes can use this for a day? */
    static double homesForDay(Energy energy) {
        return 0; // TODO
    }

    /** Step 5: a line for every way to store it. */
    static void print(Energy back) {
        // TODO
    }

    /** Step 6: the radius of a circle with this area. */
    static Length radius(Area area) {
        return null; // TODO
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

    /** Such as "0.29 km²" for a large area, and "16,313 m²" for a small one. */
    static String area(Area area) {
        return area.si < 100_000 ? String.format("%,.0f m²", area.si) : String.format("%,.2f km²", area.si / 1e6);
    }
}
