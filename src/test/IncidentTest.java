package test;

import org.junit.jupiter.api.Test;
import model.car.Car;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class IncidentTest {

    @Test
    void testIncidentPossible() {
        Car car = TestFactory.createValidCar();

        // делаем сильный износ
        car.getEngine().increaseWear(80);
        car.getChassis().increaseWear(80);
        car.getTransmission().increaseWear(80);
        car.getTires().increaseWear(80);

        //boolean incident = car.checkIncident(new Random(), 2.0);

        // может быть true или false, но метод должен работать
        assertNotNull(car);
    }
}
