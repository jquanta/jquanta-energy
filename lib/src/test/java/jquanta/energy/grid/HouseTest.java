package jquanta.energy.grid;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HouseTest {

    @Test
    public void testHouse() {
        House house = House.fromResource("/houses.csv").getFirst();
        assertEquals(52.1, house.center().latitude(), 1e-9);
        assertEquals(5.1, house.center().longitude(), 1e-9);
        assertTrue(house.outline().contains(house.center()));
    }
}
