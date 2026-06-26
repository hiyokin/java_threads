package test;

import model.Team;
import model.car.Car;
import model.car.Chassis;
import model.car.Engine;
import model.car.FuelTank;
import model.car.Tires;
import model.car.Transmission;
import model.enums.EngineType;
import model.enums.FuelType;
import model.enums.Specialty;
import model.enums.TireType;
import model.enums.TransmissionType;
import model.person.Engineer;
import model.person.Pilot;

import java.util.EnumSet;

public class TestFactory {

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

    public static Team createTeam() {
        Team team = new Team("team", 100000);
        team.addCar(createValidCar());
        team.addPilot(new Pilot("pilot", 1000, 50, 80, 50, 70));
        team.addEngineer(new Engineer("eng", 1000, 80, Specialty.MECHANIC));
        return team;
    }
}
