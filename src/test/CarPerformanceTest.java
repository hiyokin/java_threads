package test;

import org.junit.jupiter.api.Test;
import model.car.Car;

import static org.junit.jupiter.api.Assertions.*;

public class CarPerformanceTest {

    @Test
    void testPerformancePositive() {
        Car car = TestFactory.createValidCar();

        double performance = car.getOverallPerformance();

        assertTrue(performance > 0);
    }
}
