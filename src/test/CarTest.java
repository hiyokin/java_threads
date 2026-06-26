package test;

import model.car.*;
import model.enums.*;
import model.person.Engineer;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

public class CarTest {

    public static Car createValidCar() {
        Car car = new Car("test");
        Engine engine = new Engine("test", 1000, 600, 150, EngineType.MIDDLE);
        Transmission transmission = new Transmission("test", 1000, TransmissionType.MANUAL, EnumSet.allOf(EngineType.class), 1.0);
        Chassis chassis = new Chassis("test", 1000, 200, EnumSet.allOf(TransmissionType.class), 1.0, 1.0);
        Tires tires = new Tires("test", 1000, TireType.MEDIUM, 1.0, 1.0, false);
        FuelTank fuelTank = new FuelTank("test", 1000, 30.0);

        car.setEngine(engine);
        car.setTransmission(transmission);
        car.setChassis(chassis);
        car.setTires(tires);
        car.setFuelTank(fuelTank);
        car.refuel(FuelType.AI_95, 30.0);

        Engineer eng = new Engineer("eng", 1000, 80, Specialty.MECHANIC);
        car.assemble(eng);
        return car;
    }

    @Test
    void testCarAssembled() {
        Car car = createValidCar();

        assertTrue(car.isAssembled());
        assertTrue(car.isRaceReady());
    }

    @Test
    void testCarNotReadyWithoutParts() {
        Car car = new Car("test");

        assertFalse(car.isRaceReady());
        assertFalse(car.canAssemble());
    }

    @Test
    void testCarCanReachDistanceWithEnoughFuel() {
        Car car = createValidCar();

        double distanceKm = 20.0;
        double neededFuel = car.estimateFuelNeeded(distanceKm);

        assertTrue(
                car.getFuelTank().getCurrentLiters() >= neededFuel,
                "У машины должно хватать топлива на заданную дистанцию"
        );
    }

    @Test
    void testCarCannotReachDistanceWithoutEnoughFuel() {
        Car car = createValidCar();

        car.getFuelTank().consume(28.0);

        double distanceKm = 50.0;
        double neededFuel = car.estimateFuelNeeded(distanceKm);

        assertTrue(
                car.getFuelTank().getCurrentLiters() < neededFuel,
                "У машины не должно хватать топлива на длинную дистанцию"
        );
    }

    @Test
    void testCarIsCompleteWhenAllPartsInstalled() {
        Car car = createValidCar();

        assertNotNull(car.getEngine());
        assertNotNull(car.getChassis());
        assertNotNull(car.getTransmission());
        assertNotNull(car.getTires());
        assertNotNull(car.getFuelTank());
        assertTrue(car.canAssemble());
        assertTrue(car.isAssembled());
    }
}