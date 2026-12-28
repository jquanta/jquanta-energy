package jquanta.energy.weather;

import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.energy.Resources;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Temperature;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// The weather of a year in a piece of land of 1 by 1 degree. It doesn't tell which day was cold, but how many days were.
///
/// @param center   the middle
/// @param sunshine that falls on one flat square meter in a year
/// @param days     how many days had this average temperature, from the coldest to the warmest
public record ClimateSquare(GeoPlace center, Energy sunshine, Map<Temperature, Integer> days) {

    /// Reads all squares from a file in the folder src/main/resources of your project. On every line are the latitude and the
    /// longitude of the middle, the sunshine in kWh, the lowest temperature in degrees Celsius, and then the number of days at
    /// that temperature, at 1 degree more, and so on.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<ClimateSquare> fromResource(String file) {
        return Resources.parts(file).stream().map(line -> {
            double[] numbers = Resources.numbers(line, 0);
            Map<Temperature, Integer> days = new LinkedHashMap<>();
            for (int i = 4; i < numbers.length; i++) {
                if (numbers[i] > 0) {
                    days.put(new Temperature(numbers[3] + i - 4, Temperature.Unit.degC), (int) numbers[i]);
                }
            }
            return new ClimateSquare(new GeoPlace(numbers[0], numbers[1]), new Energy(numbers[2], Energy.Unit.kWh), days);
        }).toList();
    }

    /// The square with its middle closest to this place.
    public static ClimateSquare closest(List<ClimateSquare> squares, GeoPlace place) {
        return squares.stream().min(Comparator.comparingDouble(square -> square.center.distanceTo(place).si)).orElseThrow();
    }

    /// Its four corners, to draw it on a map.
    public GeoPolygon outline() {
        return Squares.outline(center, 1);
    }
}
