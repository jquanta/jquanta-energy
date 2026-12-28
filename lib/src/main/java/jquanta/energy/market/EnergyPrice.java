package jquanta.energy.market;

import org.djunits.quantity.Energy;

import java.util.Locale;

/// The price of energy. It is not the same as an amount of money: only a price together with an [Energy] gives you [Euro].
///
/// ```
/// EnergyPrice price = EnergyPrice.perKilowattHour(0.25);
/// Euro cost = price.cost(new Energy(8, Energy.Unit.kWh));    // €2.00
/// ```
///
/// @param perMegawattHour in euros for a megawatt-hour (MWh), as on the market. That is 1000 kWh
public record EnergyPrice(double perMegawattHour) implements Comparable<EnergyPrice> {

    /// @throws IllegalArgumentException if it is not a number
    public EnergyPrice {
        if (!Double.isFinite(perMegawattHour)) {
            throw new IllegalArgumentException("A price is a number, not " + perMegawattHour);
        }
    }

    /// A price as on the bill at home, in euros for a kilowatt-hour (kWh).
    public static EnergyPrice perKilowattHour(double euros) {
        return new EnergyPrice(1000 * euros);
    }

    /// The same price, in euros for a kilowatt-hour (kWh).
    public double perKilowattHour() {
        return perMegawattHour / 1000;
    }

    /// What this much energy costs. If the price is negative, you get money.
    public Euro cost(Energy energy) {
        return new Euro(perMegawattHour * energy.getInUnit(Energy.Unit.MWh));
    }

    /// Whether you get money for using electricity.
    public boolean isNegative() {
        return perMegawattHour < 0;
    }

    @Override
    public int compareTo(EnergyPrice other) {
        return Double.compare(perMegawattHour, other.perMegawattHour);
    }

    /// Such as "€85.20/MWh" or "-€498.44/MWh".
    @Override
    public String toString() {
        return String.format(Locale.US, "%s€%.2f/MWh", perMegawattHour < 0 ? "-" : "", Math.abs(perMegawattHour));
    }
}
