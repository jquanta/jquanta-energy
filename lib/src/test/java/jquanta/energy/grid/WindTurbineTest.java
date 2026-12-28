package jquanta.energy.grid;

import org.djunits.quantity.Power;
import org.djunits.quantity.Speed;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WindTurbineTest {

    private final WindTurbine turbine = WindTurbine.IEA_15_MW;

    @Test
    public void testPower() {
        assertEquals(45_239, turbine.area().si, 1);
        assertEquals(6.47, megawatts(8), 0.01);
        assertEquals(8 * megawatts(4), megawatts(8), 1e-9, "Twice the wind gives eight times the power");
    }

    @Test
    public void testStandsStill() {
        assertEquals(0, megawatts(2.9));
        assertTrue(megawatts(3) > 0);
        assertEquals(15, megawatts(25), 1e-9);
        assertEquals(0, megawatts(25.1));
    }

    /** The designers say that it reaches its largest power at 10.59 m/s. */
    @Test
    public void testLargestPower() {
        assertEquals(15, megawatts(10.59), 0.05);
        assertEquals(1, turbine.part(new Speed(12, Speed.Unit.m_s)), 1e-12);
        assertEquals(0.431, turbine.part(new Speed(8, Speed.Unit.m_s)), 0.001);
    }

    @Test
    public void testMoreThanPhysicsAllows() {
        assertThrows(IllegalArgumentException.class,
                () -> new WindTurbine(turbine.diameter(), turbine.largest(), 0.6, turbine.start(), turbine.stop()));
        assertThrows(IllegalArgumentException.class,
                () -> new WindTurbine(turbine.diameter(), turbine.largest(), 0, turbine.start(), turbine.stop()));
    }

    private double megawatts(double wind) {
        return turbine.power(new Speed(wind, Speed.Unit.m_s)).getInUnit(Power.Unit.MW);
    }
}
