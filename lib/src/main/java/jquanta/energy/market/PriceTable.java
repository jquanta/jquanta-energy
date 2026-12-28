package jquanta.energy.market;

import jquanta.energy.Resources;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/// The price of electricity in several countries, for every hour of one or more days.
///
/// ```
/// PriceTable table = PriceTable.fromResource("/data/europe/ember/2026-05-01.csv");
/// EnergyPrice price = table.prices("Netherlands").get(13).price();
/// ```
public final class PriceTable {

    private final Map<String, List<HourPrice>> prices;

    private PriceTable(Map<String, List<HourPrice>> prices) {
        this.prices = prices;
    }

    /// Reads a table from a file in the folder src/main/resources of your project. The first line has the words day and hour, and
    /// the names of the countries. On every other line are a day, an hour, and the price in each country, in euros for a
    /// megawatt-hour.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line misses a price
    public static PriceTable fromResource(String file) {
        List<String[]> lines = Resources.parts(file);
        String[] names = lines.getFirst();
        Map<String, List<HourPrice>> prices = new LinkedHashMap<>();
        for (int column = 2; column < names.length; column++) {
            prices.put(names[column], new ArrayList<>());
        }
        for (String[] line : lines.subList(1, lines.size())) {
            if (line.length != names.length) {
                throw new IllegalArgumentException("Not " + names.length + " parts in " + file + ": " + String.join(", ", line));
            }
            LocalDate day = LocalDate.parse(line[0]);
            int hour = Integer.parseInt(line[1]);
            for (int column = 2; column < names.length; column++) {
                prices.get(names[column]).add(new HourPrice(day, hour, new EnergyPrice(Double.parseDouble(line[column]))));
            }
        }
        return new PriceTable(prices);
    }

    /// The names of all countries in this table, such as "Netherlands".
    public List<String> countries() {
        return List.copyOf(prices.keySet());
    }

    /// The price of every hour in this country, from the first hour to the last one.
    ///
    /// @throws IllegalArgumentException if the country is not in this table
    public List<HourPrice> prices(String country) {
        List<HourPrice> hours = prices.get(country);
        if (hours == null) {
            throw new IllegalArgumentException("There is no " + country + " in this table. There are: "
                    + String.join(", ", prices.keySet()));
        }
        return List.copyOf(hours);
    }
}
