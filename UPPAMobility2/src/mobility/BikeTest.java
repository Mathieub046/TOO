package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BikeTest {
    @Test
    void classicBikeIsInitiallyAvailableAndRentable() {
        Bike bike = new Bike("B-104");
        assertTrue(bike.isAvailable());
        assertTrue(bike.canBeRented());
        assertEquals("B-104", bike.getId());
    }
}