package jquanta.energy.exercises.level2;

import org.djunits.quantity.*;

/**
 * A lake that is higher than the water around it. A pump brings water up, and on the way down it turns a turbine.
 *
 * @param height how far the water falls, on average
 * @param drop   how far the water in the lake goes down, from full to empty
 */
record Lake(String name, Length height, Length drop) implements Storage {

    static final Density WATER = new Density(1000, Density.Unit.kg_m3);
    static final Acceleration GRAVITY = new Acceleration(9.81, Acceleration.Unit.m_s2);
    /** The part that the turbine turns into electricity. The pump also loses a part, on the way up. */
    static final double TURBINE = 0.87;

    @Override
    public double comesBack() {
        return 0.75;
    }

    /** Step 2: the energy of one cubic meter of water: mass x gravity x height. The turbine loses a part. */
    Energy fromCubicMeter() {
        double kilograms = WATER.si;
        double joules = kilograms * GRAVITY.si * height.si;
        return new Energy(joules * TURBINE, Energy.Unit.J);
    }

    /** Step 2: the water that has to fall. */
    Volume water(Energy back) {
        double cubicMeters = back.divide(fromCubicMeter()).si;
        return new Volume(cubicMeters, Volume.Unit.m3);
    }

    @Override
    public Area area(Energy back) {
        return water(back).divide(drop);
    }
}
