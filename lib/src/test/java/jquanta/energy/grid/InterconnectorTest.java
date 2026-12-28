package jquanta.energy.grid;

import org.djunits.quantity.Length;
import org.djunits.quantity.Power;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InterconnectorTest {

    private final Interconnector norned = Interconnector.NORTH_SEA.getFirst();

    @Test
    public void testEnds() {
        assertEquals("NorNed", norned.name());
        assertEquals("Norway", norned.otherEnd("Netherlands"));
        assertEquals("Netherlands", norned.otherEnd("Norway"));
        assertFalse(norned.touches("Denmark"));
        assertThrows(IllegalArgumentException.class, () -> norned.otherEnd("Denmark"));
    }

    @Test
    public void testLoss() {
        assertEquals(670.6, Interconnector.arrives(norned.capacity()).getInUnit(Power.Unit.MW), 1e-6);
    }

    /** The routes on the map are ours, but they are about as long as the real cables. Ours are straighter. */
    @Test
    public void testRoutes() {
        assertEquals(6, Interconnector.NORTH_SEA.size());
        for (Interconnector cable : Interconnector.NORTH_SEA) {
            double part = cable.route().length().si / cable.length().si;
            assertEquals(1, part, 0.16, cable.name() + ": " + cable.route().length().getInUnit(Length.Unit.km) + " km");
        }
    }
}
