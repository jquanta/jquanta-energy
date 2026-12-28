package jquanta.energy.weather;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;

/// Draws the squares of a map.
final class Squares {

    private Squares() {
    }

    /// @param side in degrees
    static GeoPolygon outline(GeoPlace center, double side) {
        double south = center.latitude() - side / 2;
        double north = center.latitude() + side / 2;
        double west = center.longitude() - side / 2;
        double east = center.longitude() + side / 2;
        return GeoPolygon.of(new GeoPlace(south, west), new GeoPlace(south, east), new GeoPlace(north, east), new GeoPlace(north, west));
    }
}
