package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElectricBikeTest {
    @Test
    void batteryBelowThresholdPreventsRental() {
        Bike bike = new ElectricBike("EB-202", 5);
        assertTrue(bike.isAvailable());
        assertFalse(bike.canBeRented());
    }

    @Test
    void batteryAtThresholdAllowsRental() {
        Bike bike = new ElectricBike("EB-201", 10);
        assertTrue(bike.canBeRented());
    }

    @Test
    void batteryAtFiftyAllowsRental() {
        ElectricBike bike = new ElectricBike("EB-203", 50);
        assertEquals(50, bike.getBatteryLevel());
        assertTrue(bike.canBeRented());
    }

    @Test
    void negativeBatteryIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricBike("EB-NEG", -1));
    }

    @Test
    void batteryAboveHundredIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricBike("EB-HIGH", 101));
    }
}