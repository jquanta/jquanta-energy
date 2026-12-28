package jquanta.energy.exercises.level1;

import jquanta.energy.weather.CityWeather;
import jquanta.energy.weather.ClimateSquare;
import org.djunits.quantity.*;

import java.util.List;

/**
 * Exercise: is a heat pump cheaper and cleaner than a gas boiler, and does that change in another country?
 *
 * The assignment is in exercises/docs/level-1/1_heat_pump_or_gas. Every method below
 * that says TODO is yours to finish.
 */
public class HeatPumpOrGas {

    /** The average temperature of every day of 2025, in 24 cities. */
    static final List<CityWeather> CITIES = CityWeather.fromResource("/data/europe/era5/cities_2025.csv");

    /** The house loses 150 watts for every degree that it is colder outside than 18 °C. */
    static final Power LOSS_PER_DEGREE = new Power(150, Power.Unit.W);
    /** When it is warmer than this outside, the heating stays off. */
    static final Temperature HEATING_OFF = new Temperature(18, Temperature.Unit.degC);
    static final Duration ONE_DAY = new Duration(1, Duration.Unit.day);

    /** The part of the energy in the gas that becomes heat in the house. The rest goes out through the chimney. */
    static final double BOILER = 0.86;
    /** One cubic meter of gas has this much energy, as on the bill in the Netherlands. */
    static final Energy CUBIC_METER_OF_GAS = new Energy(9.77, Energy.Unit.kWh);
    /** Burning one cubic meter of gas gives this much CO2. */
    static final Mass CO2_OF_CUBIC_METER = new Mass(1.78, Mass.Unit.kg);

    public static void main(String[] args) {
        CityWeather amsterdam = city("Amsterdam");
        System.out.println("The first day: " + amsterdam.days().getFirst());

        // Your program starts here
    }

    /** Step 1: how much heat goes out through the walls, the windows and the roof when it is this cold? */
    static Power heatLoss(Temperature outside) {
        return null; // TODO
    }

    /** Step 2: the heat that the house needs in the whole year. */
    static Energy heat(CityWeather city) {
        return null; // TODO
    }

    /** Step 3: the energy in the gas that you need for this much heat. */
    static Energy gas(Energy heat) {
        return null; // TODO
    }

    /** Step 3: the gas in cubic meters, as on the meter. */
    static double cubicMeters(Energy gas) {
        return gas.divide(CUBIC_METER_OF_GAS).si;
    }

    /** Step 3: the CO2 from burning it. */
    static Mass co2OfGas(Energy gas) {
        return null; // TODO
    }

    /** Step 4: how many times as much heat as electricity. Ready for you. */
    static double timesTheHeat(Temperature outside) {
        double degrees = outside.getInUnit(Temperature.Unit.degC);
        double waterInRadiators = 40 - degrees;
        return timesTheHeat(waterInRadiators - degrees);
    }

    /** The heat pump lifts the heat by this many degrees. Measured by researchers on many heat pumps. */
    private static double timesTheHeat(double lift) {
        double degrees = Math.max(15, lift);
        return 0.85 * (6.08 - 0.0941 * degrees + 0.000464 * degrees * degrees);
    }

    /** Step 5: the electricity of the heat pump on one day. */
    static Energy electricityOn(CityWeather.Day day) {
        return null; // TODO
    }

    /** Step 5: the electricity of the heat pump in the whole year. */
    static Energy electricity(CityWeather city) {
        return null; // TODO
    }

    /** Extra: the same as step 2, for any place in Europe. */
    static Energy heat(ClimateSquare square) {
        Energy total = Energy.ZERO;
        for (var entry : square.days().entrySet()) {
            Energy oneDay = heatLoss(entry.getKey()).multiply(ONE_DAY);
            total = total.add(oneDay.scaleBy(entry.getValue()));
        }
        return total;
    }

    static CityWeather city(String name) {
        return CITIES.stream().filter(city -> city.name().equals(name)).findFirst().orElseThrow();
    }

    static Country country(String name) {
        return Country.ALL.stream().filter(country -> country.name().equals(name)).findFirst().orElseThrow();
    }

    /** Such as "9180 kWh", to print an energy. */
    static String kwh(Energy energy) {
        return String.format("%,.0f kWh", energy.getInUnit(Energy.Unit.kWh));
    }

    /** Such as "1.95 t", to print a mass. */
    static String tons(Mass mass) {
        return String.format("%.2f t of CO2", mass.getInUnit(Mass.Unit.t));
    }
}
