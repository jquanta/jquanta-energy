package jquanta.energy.exercises.level1;

import jquanta.energy.market.EnergyPrice;
import org.djunits.quantity.Energy;
import org.djunits.quantity.Mass;

import java.util.List;

/**
 * What energy costs at home in a country, with all taxes, and how clean its electricity is.
 *
 * The prices are from Eurostat, for the first half of 2026. The CO₂ is from Ember, for 2025: it counts everything, also
 * building the power stations and digging up the coal.
 *
 * @param name        such as "Netherlands"
 * @param city        whose weather we use
 * @param electricity what you pay for electricity
 * @param gas         what you pay for gas
 * @param gramsOfCo2  how much CO₂ it takes to make one kWh of electricity
 */
record Country(String name, String city, EnergyPrice electricity, EnergyPrice gas, double gramsOfCo2) {

    static final List<Country> ALL = List.of(
            country("Netherlands", "Amsterdam", 0.2440, 0.1620, 253.6),
            country("Austria", "Vienna", 0.3260, 0.1240, 116.6),
            country("Denmark", "Copenhagen", 0.2375, 0.1211, 112.0),
            country("France", "Paris", 0.2485, 0.1350, 41.2),
            country("Germany", "Berlin", 0.3618, 0.1156, 334.1),
            country("Hungary", "Budapest", 0.1139, 0.0330, 162.0),
            country("Ireland", "Dublin", 0.3871, 0.1183, 261.4),
            country("Italy", "Rome", 0.3140, 0.1140, 284.9),
            country("Spain", "Madrid", 0.2509, 0.0790, 154.1),
            country("Sweden", "Stockholm", 0.3060, 0.2201, 35.6));

    private static Country country(String name, String city, double electricity, double gas, double gramsOfCo2) {
        return new Country(name, city, EnergyPrice.perKilowattHour(electricity), EnergyPrice.perKilowattHour(gas), gramsOfCo2);
    }

    /** The CO₂ of this much electricity. */
    Mass co2(Energy energy) {
        return new Mass(gramsOfCo2 * energy.getInUnit(Energy.Unit.kWh), Mass.Unit.g);
    }
}
