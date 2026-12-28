package jquanta.energy.exercises.level2;

import org.djunits.quantity.Area;
import org.djunits.quantity.Energy;

/** A way to keep electricity for later. */
interface Storage {

    /** Such as "Batteries". */
    String name();

    /** How much land you need, to give back this much electricity. */
    Area area(Energy back);

    /** The part of the electricity that comes back, from 0 to 1. */
    double comesBack();

    /** How much electricity you have to put in, to get this much back. Ready for you. */
    default Energy putIn(Energy back) {
        return back.divideBy(comesBack());
    }
}
