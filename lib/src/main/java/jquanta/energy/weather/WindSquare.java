package jquanta.energy.weather;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.energy.Resources;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.djunits.quantity.Speed;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// A piece of the sea of 0.5 by 0.5 degrees, with its depth and the wind of a year.
///
/// ```
/// Duration time = square.wind().get(new Speed(8, Speed.Unit.m_s));    // how long the wind was about 8 m/s
/// ```
///
/// @param center the middle
/// @param depth  of the sea
/// @param wind   how long the wind had each speed, 100 meters above the water, from no wind to a storm
public record WindSquare(GeoPlace center, Length depth, Map<Speed, Duration> wind) {

    /// Reads all squares from a file in the folder src/main/resources of your project. On every line are the latitude and the
    /// longitude of the middle, the depth in meters, and then the number of hours with a wind of 0 m/s, 1 m/s, and so on.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<WindSquare> fromResource(String file) {
        return Resources.parts(file).stream().map(line -> {
            double[] numbers = Resources.numbers(line, 0);
            Map<Speed, Duration> wind = new LinkedHashMap<>();
            for (int i = 3; i < numbers.length; i++) {
                wind.put(new Speed(i - 3, Speed.Unit.m_s), new Duration(numbers[i], Duration.Unit.h));
            }
            return new WindSquare(new GeoPlace(numbers[0], numbers[1]), new Length(numbers[2], Length.Unit.m), wind);
        }).toList();
    }

    /// The square with its middle closest to this place.
    public static WindSquare closest(List<WindSquare> squares, GeoPlace place) {
        return squares.stream().min(Comparator.comparingDouble(square -> square.center.distanceTo(place).si)).orElseThrow();
    }

    /// Its four corners, to draw it on a map.
    public GeoPolygon outline() {
        return Squares.outline(center, 0.5);
    }
}
