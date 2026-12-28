package jquanta.energy.grid;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.energy.Resources;

import java.util.List;
import java.util.stream.IntStream;

/// A house on the map.
///
/// @param outline its walls, seen from above
/// @param center  the middle
public record House(GeoPolygon outline, GeoPlace center) {

    /// Reads houses from a file in the folder src/main/resources of your project. On every line is one house: the latitude and the
    /// longitude of each corner.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<House> fromResource(String file) {
        return Resources.parts(file).stream().map(line -> {
            double[] numbers = Resources.numbers(line, 0);
            List<GeoPlace> corners = IntStream.range(0, numbers.length / 2)
                    .mapToObj(i -> new GeoPlace(numbers[2 * i], numbers[2 * i + 1])).toList();
            GeoPlace center = new GeoPlace(corners.stream().mapToDouble(GeoPlace::latitude).average().orElseThrow(),
                    corners.stream().mapToDouble(GeoPlace::longitude).average().orElseThrow());
            return new House(GeoPolygon.of(corners), center);
        }).toList();
    }
}
