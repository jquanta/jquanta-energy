package jquanta.energy.market;

import java.util.Locale;

/// An amount of money. It can be less than zero: then you get money instead of paying it.
///
/// ```
/// Euro bill = new Euro(12.50).plus(new Euro(3));    // €15.50
/// ```
///
/// @param amount in euros
public record Euro(double amount) implements Comparable<Euro> {

    /// Nothing.
    public static final Euro ZERO = new Euro(0);

    /// @throws IllegalArgumentException if it is not a number
    public Euro {
        if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException("An amount of money is a number, not " + amount);
        }
    }

    /// Both amounts together.
    public Euro plus(Euro other) {
        return new Euro(amount + other.amount);
    }

    /// What is left after you take the other amount away.
    public Euro minus(Euro other) {
        return new Euro(amount - other.amount);
    }

    /// So many times this amount.
    public Euro times(double number) {
        return new Euro(amount * number);
    }

    @Override
    public int compareTo(Euro other) {
        return Double.compare(amount, other.amount);
    }

    /// Such as "€12.50" or "-€3.00".
    @Override
    public String toString() {
        String text = String.format(Locale.US, "€%,.2f", Math.abs(amount));
        return amount < 0 && !text.equals("€0.00") ? "-" + text : text;
    }
}
