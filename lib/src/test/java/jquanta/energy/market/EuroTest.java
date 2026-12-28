package jquanta.energy.market;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EuroTest {

    @Test
    public void testCalculate() {
        Euro euro = new Euro(12.5);
        assertEquals(new Euro(15.5), euro.plus(new Euro(3)));
        assertEquals(new Euro(-7.5), euro.minus(new Euro(20)));
        assertEquals(new Euro(25), euro.times(2));
        assertEquals(euro, euro.plus(Euro.ZERO));
        assertTrue(euro.compareTo(Euro.ZERO) > 0);
    }

    @Test
    public void testText() {
        assertEquals("€12.50", new Euro(12.5).toString());
        assertEquals("-€3.00", new Euro(-3).toString());
        assertEquals("€1,234.57", new Euro(1234.567).toString());
        assertEquals("€0.00", new Euro(-0.001).toString());
    }

    @Test
    public void testNotANumber() {
        assertThrows(IllegalArgumentException.class, () -> new Euro(Double.NaN));
    }
}
