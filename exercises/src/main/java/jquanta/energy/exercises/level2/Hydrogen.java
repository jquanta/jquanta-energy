package jquanta.energy.exercises.level2;

import org.djunits.quantity.*;

/** Tanks full of hydrogen. You make it from water with electricity, and later a power station burns it. */
record Hydrogen(String name) implements Storage {

    /** The electricity that you need to make 1 kilogram. */
    static final Energy TO_MAKE_KILOGRAM = new Energy(52.5, Energy.Unit.kWh);
    /** The electricity that comes back from 1 kilogram: 60% of the 33.3 kWh that is in it. */
    static final Energy FROM_KILOGRAM = new Energy(20, Energy.Unit.kWh);
    /** In a tank with a very high pressure, 700 times that of the air. */
    static final Density IN_TANK = new Density(40, Density.Unit.kg_m3);
    static final Length HEIGHT_OF_TANK = new Length(10, Length.Unit.m);

    @Override
    public double comesBack() {
        return FROM_KILOGRAM.divide(TO_MAKE_KILOGRAM).si;
    }

    /** Step 4: the hydrogen that you have to burn. */
    Mass mass(Energy back) {
        return new Mass(back.divide(FROM_KILOGRAM).si, Mass.Unit.kg);
    }

    @Override
    public Area area(Energy back) {
        Volume volume = mass(back).divide(IN_TANK);
        return volume.divide(HEIGHT_OF_TANK);
    }
}
