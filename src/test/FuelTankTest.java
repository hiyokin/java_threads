package test;

import org.junit.jupiter.api.Test;
import model.car.FuelTank;
import model.enums.FuelType;

import static org.junit.jupiter.api.Assertions.*;

public class FuelTankTest {

    @Test
    void refuelAddsFuelCorrectly() {
        FuelTank tank = new FuelTank("x", 100, 100);

        double added = tank.refuel(FuelType.AI_95, 50);

        assertEquals(50, added);
        assertEquals(50, tank.getCurrentLiters());
        assertEquals(FuelType.AI_95, tank.getFuelType());
    }

    @Test
    void refuelDoesNotExceedCapacity() {
        FuelTank tank = new FuelTank("x", 100, 100);

        tank.refuel(FuelType.AI_95, 120);

        assertEquals(100, tank.getCurrentLiters());
    }

    @Test
    void consumeFuelCorrectly() {
        FuelTank tank = new FuelTank("x", 100, 100);
        tank.refuel(FuelType.AI_95, 80);

        double spent = tank.consume(30);

        assertEquals(30, spent);
        assertEquals(50, tank.getCurrentLiters());
    }

    @Test
    void consumeMoreThanAvailable() {
        FuelTank tank = new FuelTank("x", 100, 100);
        tank.refuel(FuelType.AI_95, 20);

        double spent = tank.consume(50);

        assertEquals(20, spent);
        assertEquals(0, tank.getCurrentLiters());
        assertNull(tank.getFuelType());
    }

    @Test
    void changeFuelTypeClearsTank() {
        FuelTank tank = new FuelTank("x", 100, 100);
        tank.refuel(FuelType.AI_92, 50);

        tank.refuel(FuelType.AI_95, 30);

        assertEquals(30, tank.getCurrentLiters());
        assertEquals(FuelType.AI_95, tank.getFuelType());
    }

    @Test
    void emptyTankResetsFuelType() {
        FuelTank tank = new FuelTank("x", 100, 100);
        tank.refuel(FuelType.AI_100, 10);

        tank.consume(10);

        assertTrue(tank.isEmpty());
        assertNull(tank.getFuelType());
    }
}