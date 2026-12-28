package jquanta.energy.grid;

import jquanta.common.maps.GeoCorridor;
import org.djunits.quantity.Length;
import org.djunits.quantity.Power;

import java.util.List;

/// A cable between two countries. It carries electricity both ways, but only one way at a time.
///
/// @param name     such as "NorNed"
/// @param from     one country
/// @param to       the other country
/// @param capacity the largest power that it carries
/// @param length   of the cable
/// @param route    where it is on the map, about
public record Interconnector(String name, String from, String to, Power capacity, Length length, GeoCorridor route) {

    /// The part that gets lost on the way: 4.2%, as in NorNed.
    public static final double LOSS = 0.042;

    /// The six cables on the bottom of the North Sea that connect the Netherlands, Denmark, Norway and the United Kingdom.
    public static final List<Interconnector> NORTH_SEA = List.of(
            cable("NorNed", "Norway", "Netherlands", 700, 580, "norned"),
            cable("BritNed", "United Kingdom", "Netherlands", 1000, 260, "britned"),
            cable("COBRAcable", "Denmark", "Netherlands", 700, 325, "cobracable"),
            cable("North Sea Link", "Norway", "United Kingdom", 1400, 720, "north_sea_link"),
            cable("Viking Link", "Denmark", "United Kingdom", 1400, 765, "viking_link"),
            cable("Skagerrak", "Norway", "Denmark", 1632, 240, "skagerrak"));

    private static Interconnector cable(String name, String from, String to, double megawatts, double kilometers, String file) {
        return new Interconnector(name, from, to, new Power(megawatts, Power.Unit.MW), new Length(kilometers, Length.Unit.km),
                GeoCorridor.fromResource("/jquanta/energy/grid/" + file + ".csv"));
    }

    /// Whether this country has one of its ends.
    public boolean touches(String country) {
        return from.equals(country) || to.equals(country);
    }

    /// The country at the other end.
    ///
    /// @throws IllegalArgumentException if the cable doesn't touch this country
    public String otherEnd(String country) {
        if (!touches(country)) {
            throw new IllegalArgumentException(name + " doesn't go to " + country + ", but from " + from + " to " + to);
        }
        return from.equals(country) ? to : from;
    }

    /// What comes out at the other end, if you put this power in.
    public static Power arrives(Power sent) {
        return sent.scaleBy(1 - LOSS);
    }
}
