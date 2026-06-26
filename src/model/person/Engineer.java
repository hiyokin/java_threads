package model.person;

import model.car.Car;
import model.car.Component;
import model.enums.Specialty;

public class Engineer extends Person {
    private final Specialty specialty;

    public Engineer(String name, long salary, int experience, Specialty specialty) {
        super(name, salary, experience);
        this.specialty = specialty == null ? Specialty.MECHANIC : specialty;
    }

    public Specialty getSpecialty() {
        return specialty;
    }

    @Override
    public double getEfficiency() {
        double exp = getExperience() / 100.0;
        double base = 0.40 + 0.70 * exp;
        double specialtyBoost = specialty == Specialty.MECHANIC ? 0.05 : 0.02;
        return clamp(0.0, 1.20, base + specialtyBoost);
    }

    public double getRepairBonus() {
        double base = 0.10 + 0.30 * (getExperience() / 100.0);
        if (specialty == Specialty.MECHANIC) {
            base += 0.10;
        }
        return clamp(0.0, 0.50, base);
    }

    public boolean assembleCar(Car car) {
        if (car == null) {
            return false;
        }
        return car.assemble(this);
    }

    public double repairComponent(Component component) {
        if (component == null || component.isDestroyed()) {
            return 0.0;
        }
        double amount = 10.0 + getRepairBonus() * 20.0;
        component.repair(amount);
        return amount;
    }

    public double getRaceWearReduction() {
        double exp = getExperience() / 100.0;
        double specialtyBonus = specialty == Specialty.MECHANIC ? 0.20 : 0.12;
        return clamp(0.0, 0.30, 0.05 + specialtyBonus * exp);
    }

    @Override
    public String toString() {
        return getName();
    }

    private static double clamp(double min, double max, double value) {
        return Math.max(min, Math.min(max, value));
    }
}
