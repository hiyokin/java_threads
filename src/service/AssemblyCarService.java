package service;

import model.Team;
import model.car.Car;
import model.car.Chassis;
import model.car.Engine;
import model.car.FuelTank;
import model.car.Tires;
import model.car.Transmission;
import model.person.Engineer;

import java.util.ArrayList;
import java.util.List;

public class AssemblyCarService {

    public AssemblyResult assembleCar(Team team, String carName, Engine engine, Chassis chassis, Transmission transmission, Tires tires, FuelTank fuelTank, Engineer engineer) {
        List<String> errors = validateInputs(team, engine, chassis, transmission, tires, fuelTank, engineer);
        if (!errors.isEmpty()) {
            return AssemblyResult.failure(errors);
        }

        Car car = new Car(carName);
        car.setEngine(engine);
        car.setChassis(chassis);
        car.setTransmission(transmission);
        car.setTires(tires);
        car.setFuelTank(fuelTank);

        if (!car.canAssemble()) {
            return AssemblyResult.failure(car.getAssemblyIssues());
        }

        team.removeComponent(engine);
        team.removeComponent(chassis);
        team.removeComponent(transmission);
        team.removeComponent(tires);
        team.removeComponent(fuelTank);

        boolean assembled = engineer.assembleCar(car);
        if (!assembled) {
            rollbackComponents(team, engine, chassis, transmission, tires, fuelTank);
            return AssemblyResult.failure(List.of("Инженер не смог собрать болид."));
        }

        team.addCar(car);
        return AssemblyResult.success(car);
    }

    private List<String> validateInputs(Team team, Engine engine, Chassis chassis, Transmission transmission, Tires tires, FuelTank fuelTank, Engineer engineer) {
        List<String> errors = new ArrayList<>();
        if (team == null) errors.add("Команда не указана.");
        if (engine == null) errors.add("Не выбран двигатель.");
        if (chassis == null) errors.add("Не выбрано шасси.");
        if (transmission == null) errors.add("Не выбрана трансмиссия.");
        if (tires == null) errors.add("Не выбраны шины.");
        if (fuelTank == null) errors.add("Не выбран бензобак.");
        if (engineer == null) errors.add("Не выбран инженер.");
        return errors;
    }

    private void rollbackComponents(Team team, Engine engine, Chassis chassis, Transmission transmission, Tires tires, FuelTank fuelTank) {
        team.addComponent(engine);
        team.addComponent(chassis);
        team.addComponent(transmission);
        team.addComponent(tires);
        team.addComponent(fuelTank);
    }

    public static class AssemblyResult {
        private final boolean success;
        private final Car car;
        private final List<String> errors;

        private AssemblyResult(boolean success, Car car, List<String> errors) {
            this.success = success;
            this.car = car;
            this.errors = errors;
        }

        public static AssemblyResult success(Car car) {
            return new AssemblyResult(true, car, List.of());
        }

        public static AssemblyResult failure(List<String> errors) {
            return new AssemblyResult(false, null, List.copyOf(errors));
        }

        public boolean isSuccess() {
            return success;
        }

        public Car getCar() {
            return car;
        }

        public List<String> getErrors() {
            return errors;
        }
    }
}
