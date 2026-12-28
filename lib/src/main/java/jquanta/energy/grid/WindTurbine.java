package jquanta.energy.grid;

import org.djunits.quantity.Area;
import org.djunits.quantity.Density;
import org.djunits.quantity.Length;
import org.djunits.quantity.Power;
import org.djunits.quantity.Speed;

/// A wind turbine. The formula: the wind brings ½ · density · area · speed³ through the circle of the blades, and the turbine
/// catches a part of that. It never gives more than its largest power.
///
/// ```
/// Power power = WindTurbine.IEA_15_MW.power(new Speed(8, Speed.Unit.m_s));    // 6.47 MW
/// ```
///
/// It leaves out how the turbines in a wind farm take away each other's wind, and the hours in which one is broken.
///
/// @param diameter of the circle that the blades make
/// @param largest  the power in a strong wind
/// @param caught   the part of the energy of the wind that it catches. Never more than 16/27, or 0.593: Albert Betz found that
///                 in 1919
/// @param start    with less wind than this, it stands still
/// @param stop     with more wind than this, it stops, to be safe
public record WindTurbine(Length diameter, Power largest, double caught, Speed start, Speed stop) {

    /// The density of air at sea, at 15 °C.
    public static final Density AIR = new Density(1.225, Density.Unit.kg_m3);

    /// A large turbine for at sea, that researchers of many countries designed together, so that everybody can calculate with it.
    public static final WindTurbine IEA_15_MW = new WindTurbine(new Length(240, Length.Unit.m), new Power(15, Power.Unit.MW),
            0.456, new Speed(3, Speed.Unit.m_s), new Speed(25, Speed.Unit.m_s));

    /// @throws IllegalArgumentException if it catches more than physics allows
    public WindTurbine {
        if (!(caught > 0 && caught <= 16.0 / 27)) {
            throw new IllegalArgumentException("A turbine catches between 0 and 0.593 of the wind, not " + caught);
        }
    }

    /// The circle of the blades.
    public Area area() {
        return new Area(Math.PI / 4 * diameter.si * diameter.si, Area.Unit.m2);
    }

    /// The power in this wind.
    public Power power(Speed wind) {
        if (wind.lt(start) || wind.gt(stop)) {
            return Power.ZERO;
        }
        Power power = new Power(caught * 0.5 * AIR.si * area().si * Math.pow(wind.si, 3), Power.Unit.W);
        return power.gt(largest) ? largest : power;
    }

    /// Which part of its largest power it gives in this wind, from 0 to 1.
    public double part(Speed wind) {
        return power(wind).divide(largest).si;
    }
}
