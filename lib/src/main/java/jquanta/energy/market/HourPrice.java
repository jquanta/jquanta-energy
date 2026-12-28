package jquanta.energy.market;

import java.time.LocalDate;

/// The price of electricity in one hour.
///
/// @param day   the date
/// @param hour  when it starts, from 0 to 23. Hour 13 is from 13:00 to 14:00
/// @param price in that hour
public record HourPrice(LocalDate day, int hour, EnergyPrice price) {

    /// @throws IllegalArgumentException if there is no such hour
    public HourPrice {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("A day has the hours 0 to 23, not " + hour);
        }
    }
}
