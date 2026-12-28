package jquanta.energy.market;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PriceTableTest {

    private final PriceTable table = PriceTable.fromResource("/prices.csv");

    @Test
    public void testPrices() {
        assertEquals(List.of("Here", "There"), table.countries());
        assertEquals(3, table.prices("Here").size());
        assertEquals(new HourPrice(LocalDate.of(2026, 5, 1), 2, new EnergyPrice(-20)), table.prices("Here").getLast());
        assertEquals(new EnergyPrice(40.5), table.prices("There").getFirst().price());
    }

    @Test
    public void testMistakes() {
        assertTrue(assertThrows(IllegalArgumentException.class, () -> table.prices("Nowhere")).getMessage().contains("Here, There"));
        assertThrows(IllegalArgumentException.class, () -> PriceTable.fromResource("/prices_wrong.csv"));
        assertThrows(IllegalArgumentException.class, () -> PriceTable.fromResource("/no_such_file.csv"));
    }
}
