package jquanta.energy.exercises.level3;

import jquanta.energy.grid.House;
import org.djunits.quantity.Energy;

/**
 * An electric car that comes home in the evening.
 *
 * @param home    where it lives
 * @param arrives the quarter of an hour in which it is plugged in. 0 is from 12:00 to 12:15, and 24 is 18:00
 * @param needs   how much it has to charge
 */
record Car(House home, int arrives, Energy needs) {
}
