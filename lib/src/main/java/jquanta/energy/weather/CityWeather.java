package jquanta.energy.weather;

import jquanta.common.maps.GeoPlace;
import jquanta.energy.Resources;
import org.djunits.quantity.Temperature;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/// A city, with the average temperature outside on every day.
///
/// @param name  such as "Copenhagen"
/// @param place where it is
/// @param days  from the first day to the last one
public record CityWeather(String name, GeoPlace place, List<Day> days) {

    /// One day.
    ///
    /// @param date    such as 31 December 2025
    /// @param average the average temperature of that day
    public record Day(LocalDate date, Temperature average) {
    }

    /// Nobody can change the list afterwards.
    public CityWeather {
        days = List.copyOf(days);
    }

    /// Reads all cities from a file in the folder src/main/resources of your project. First, there is a line for each city, with the
    /// word city, its name, its latitude and its longitude. Then a line for each day: the date, and the temperature in each city
    /// in degrees Celsius.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<CityWeather> fromResource(String file) {
        List<String[]> lines = Resources.parts(file);
        List<String[]> cities = lines.stream().filter(line -> line[0].equals("city")).toList();
        List<CityWeather> all = new ArrayList<>();
        for (int i = 0; i < cities.size(); i++) {
            int column = i + 1;
            List<Day> days = lines.stream().filter(line -> !line[0].equals("city")).map(line -> new Day(LocalDate.parse(line[0]),
                    new Temperature(Double.parseDouble(line[column]), Temperature.Unit.degC))).toList();
            String[] city = cities.get(i);
            all.add(new CityWeather(city[1], new GeoPlace(Double.parseDouble(city[2]), Double.parseDouble(city[3])), days));
        }
        return all;
    }
}
