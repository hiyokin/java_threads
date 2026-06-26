package test;

import model.car.Car;
import model.car.Chassis;
import model.car.Engine;
import model.enums.EngineType;
import model.enums.TransmissionType;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class CompatibilityTest {
    @Test
    void testEngineTooHeavy() {
        Car car = new Car("test");
        Engine engine = new Engine("e", 1000, 600, 300, EngineType.STRONG);
        Chassis chassis = new Chassis("c", 1000, 100, EnumSet.allOf(TransmissionType.class), 1.0, 1.0);
        car.setEngine(engine);
        car.setChassis(chassis);
        assertFalse(car.canAssemble());
        assertFalse(car.getAssemblyIssues().isEmpty());
    }
}
