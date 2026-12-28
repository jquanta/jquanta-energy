package jquanta.energy.weather;

import jquanta.energy.Resources;
import org.djunits.quantity.Power;
import org.djunits.quantity.Speed;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// The wind and the sun in one hour.
///
/// @param day      the date
/// @param hour     when it starts, from 0 to 23
/// @param wind     how fast the wind is at each place, 100 meters above the ground or the sea
/// @param sunshine the power of the sun on one flat square meter
public record HourWeather(LocalDate day, int hour, Map<String, Speed> wind, Power sunshine) {

    /// Reads all hours from a file in the folder src/main/resources of your project. First, there is a line for each place, with
    /// the word place, its name, its latitude and its longitude. Then a line for each hour: the date, the hour, the wind at each
    /// place in m/s, and the sunshine in watts.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<HourWeather> fromResource(String file) {
        List<String[]> lines = Resources.parts(file);
        List<String> places = lines.stream().filter(line -> line[0].equals("place")).map(line -> line[1]).toList();
        return lines.stream().filter(line -> !line[0].equals("place")).map(line -> {
            double[] numbers = Resources.numbers(line, 1);
            Map<String, Speed> wind = new LinkedHashMap<>();
            for (int i = 0; i < places.size(); i++) {
                wind.put(places.get(i), new Speed(numbers[i + 1], Speed.Unit.m_s));
            }
            return new HourWeather(LocalDate.parse(line[0]), (int) numbers[0], wind,
                    new Power(numbers[numbers.length - 1], Power.Unit.W));
        }).toList();
    }
}
