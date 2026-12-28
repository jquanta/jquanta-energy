package jquanta.energy.exercises.level2;

import org.djunits.quantity.*;

/** A field full of steel boxes with batteries, each as large as a container on a ship. */
record Batteries(String name) implements Storage {

    /** What one box gives back when it's full. */
    static final Energy ONE_BOX = new Energy(3916, Energy.Unit.kWh);
    static final Mass MASS_OF_BOX = new Mass(38.1, Mass.Unit.t);
    /** What fits on a piece of land of 1 square meter, with the roads and the cables in between. */
    static final Energy ON_SQUARE_METER = new Energy(61.3, Energy.Unit.kWh);

    @Override
    public double comesBack() {
        return 0.937;
    }

    /** Step 3: half a box doesn't exist, so it rounds up. */
    int boxes(Energy back) {
        return (int) Math.ceil(back.divide(ONE_BOX).si);
    }

    @Override
    public Area area(Energy back) {
        return new Area(back.divide(ON_SQUARE_METER).si, Area.Unit.m2);
    }
}
