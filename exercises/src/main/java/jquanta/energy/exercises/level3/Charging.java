package jquanta.energy.exercises.level3;

import org.djunits.quantity.Power;

import java.util.List;

/** A plan for when the cars charge. */
interface Charging {

    /**
     * The power of the whole street, in every quarter of an hour.
     *
     * @param homes the power of all homes together, without the cars
     * @param cars  all cars of the street
     */
    List<Power> street(List<Power> homes, List<Car> cars);
}
