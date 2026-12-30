package jquanta.energy.exercises.level1;

import jquanta.common.Rounded;
import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoPlace;
import jquanta.energy.market.Euro;
import jquanta.energy.weather.CityWeather;
import jquanta.energy.weather.ClimateSquare;
import org.djunits.quantity.*;

import java.util.List;

/** Solution of the exercise in exercises/docs/level-1/1_heat_pump_or_gas/heat_pump_or_gas.md. */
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
        Country netherlands = country("Netherlands");

        // Step 1
        Temperature freezing = new Temperature(0, Temperature.Unit.degC);
        System.out.println("At 0 °C: " + Rounded.text(heatLoss(freezing), Power.Unit.kW));
        System.out.println("At -10 °C: " + Rounded.text(heatLoss(new Temperature(-10, Temperature.Unit.degC)), Power.Unit.kW));
        System.out.println("In a day: " + kwh(heatLoss(freezing).multiply(ONE_DAY)));

        // Step 2
        Energy heat = heat(amsterdam);
        System.out.println("Heat in a year: " + kwh(heat));

        // Step 3
        Energy gas = gas(heat);
        System.out.println("Gas: " + kwh(gas) + ", or " + Math.round(cubicMeters(gas)) + " cubic meters");
        System.out.println("It costs " + netherlands.gas().cost(gas) + ", and gives " + tons(co2OfGas(gas)));

        // Step 4
        for (int degrees : new int[] {-10, 0, 7, 15}) {
            System.out.printf("At %d °C, 1 kWh of electricity gives %.2f kWh of heat%n", degrees,
                    timesTheHeat(new Temperature(degrees, Temperature.Unit.degC)));
        }

        // Step 5
        Energy electricity = electricity(amsterdam);
        System.out.println("Electricity: " + kwh(electricity) + ", " + times(heat.divide(electricity).si) + " as much heat");
        System.out.println("It costs " + netherlands.electricity().cost(electricity) + ", and gives "
                + tons(netherlands.co2(electricity)));
        chart(amsterdam).show();

        // Step 6
        for (Country country : Country.ALL) {
            CityWeather city = city(country.city());
            Energy cityGas = gas(heat(city));
            Energy cityElectricity = electricity(city);
            System.out.printf("| %s, %s | %s | %s | %s | %s | %s |%n", city.name(), country.name(), kwh(heat(city)),
                    whole(country.gas().cost(cityGas)), whole(country.electricity().cost(cityElectricity)),
                    tons(co2OfGas(cityGas)), tons(country.co2(cityElectricity)));
        }

        // Extra challenges
        System.out.println("With floor heating: " + kwh(electricityWithFloorHeating(amsterdam)));
        double warsawTimes = heat(city("Warsaw")).divide(electricity(city("Warsaw"))).si;
        System.out.printf("Warsaw: %.0f g of CO2 for 1 kWh of heat, with gas %.0f g%n", 590.8 / warsawTimes, gramsOfGas());
        System.out.printf("As clean as gas at %.0f g in Amsterdam%n", gramsOfGas() * heat.divide(electricity).si);
        CityWeather.Day coldest = coldest(amsterdam);
        Power onColdest = electricityOn(coldest).divide(ONE_DAY);
        System.out.println("The coldest day: " + coldest.date() + ", " + Rounded.text(coldest.average(), Temperature.Unit.degC)
                + ", " + Rounded.text(onColdest, Power.Unit.kW) + " of electricity");
        List<ClimateSquare> squares = ClimateSquare.fromResource("/data/europe/era5/climate_2025.csv");
        ClimateSquare tromso = ClimateSquare.closest(squares, new GeoPlace(69.65, 18.96));
        System.out.println("Tromsø: " + kwh(heat(tromso)));
        Euro gasNow = netherlands.gas().cost(gas);
        Euro pumpNow = netherlands.electricity().cost(electricity);
        // Better walls let half as much heat through. So everything is half as much, on every day
        System.out.println("With better walls: gas " + gasNow.times(0.5) + ", heat pump " + pumpNow.times(0.5));
    }

    /** Step 1: how much heat goes out through the walls, the windows and the roof when it is this cold? */
    static Power heatLoss(Temperature outside) {
        if (outside.ge(HEATING_OFF)) {
            return Power.ZERO;
        }
        double degrees = HEATING_OFF.subtract(outside).getInUnit(Temperature.Unit.K);
        return LOSS_PER_DEGREE.scaleBy(degrees);
    }

    /** Step 2: the heat that the house needs in the whole year. */
    static Energy heat(CityWeather city) {
        Energy total = Energy.ZERO;
        for (CityWeather.Day day : city.days()) {
            total = total.add(heatLoss(day.average()).multiply(ONE_DAY));
        }
        return total;
    }

    /** Step 3: the energy in the gas that you need for this much heat. */
    static Energy gas(Energy heat) {
        return heat.divideBy(BOILER);
    }

    /** Step 3: the gas in cubic meters, as on the meter. */
    static double cubicMeters(Energy gas) {
        return gas.divide(CUBIC_METER_OF_GAS).si;
    }

    /** Step 3: the CO2 from burning it. */
    static Mass co2OfGas(Energy gas) {
        return CO2_OF_CUBIC_METER.scaleBy(cubicMeters(gas));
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
        Energy heat = heatLoss(day.average()).multiply(ONE_DAY);
        return heat.divideBy(timesTheHeat(day.average()));
    }

    /** Step 5: the electricity of the heat pump in the whole year. */
    static Energy electricity(CityWeather city) {
        Energy total = Energy.ZERO;
        for (CityWeather.Day day : city.days()) {
            total = total.add(electricityOn(day));
        }
        return total;
    }

    /** Step 5: what the boiler and the heat pump use on every day of the year. */
    static SimpleChart chart(CityWeather city) {
        SimpleChart chart = new SimpleChart("What does the house in " + city.name() + " use every day?");
        chart.setXAxis("2025", Duration.Unit.day);
        chart.setYAxis("Energy in a day", Energy.Unit.kWh);
        for (CityWeather.Day day : city.days()) {
            Energy heat = heatLoss(day.average()).multiply(ONE_DAY);
            Duration dayOfYear = ONE_DAY.scaleBy(day.date().getDayOfYear());
            chart.addPoint("Gas for the boiler", dayOfYear, gas(heat));
            chart.addPoint("Electricity for the heat pump", dayOfYear, electricityOn(day));
        }
        return chart;
    }

    /** Extra: the water in a warm floor is less hot than in radiators. */
    static Energy electricityWithFloorHeating(CityWeather city) {
        Energy total = Energy.ZERO;
        for (CityWeather.Day day : city.days()) {
            double degrees = day.average().getInUnit(Temperature.Unit.degC);
            double waterInFloor = 30 - 0.5 * degrees;
            Energy heat = heatLoss(day.average()).multiply(ONE_DAY);
            total = total.add(heat.divideBy(timesTheHeat(waterInFloor - degrees)));
        }
        return total;
    }

    /** Extra: the CO2 of one kWh of heat from gas, in grams. */
    static double gramsOfGas() {
        return co2OfGas(gas(new Energy(1, Energy.Unit.kWh))).getInUnit(Mass.Unit.g);
    }

    static CityWeather.Day coldest(CityWeather city) {
        CityWeather.Day coldest = city.days().getFirst();
        for (CityWeather.Day day : city.days()) {
            if (day.average().lt(coldest.average())) {
                coldest = day;
            }
        }
        return coldest;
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

    private static String times(double number) {
        return String.format("%.2f times", number);
    }

    private static String whole(Euro euro) {
        return String.format("€%,.0f", euro.amount());
    }
}
