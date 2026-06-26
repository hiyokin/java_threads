package model.car;

import model.enums.FuelType;
import model.person.Engineer;
import model.weapon.Weapon;
import model.enums.WeaponType;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Car implements Serializable {
    private String name;
    private Engine engine;
    private Chassis chassis;
    private Transmission transmission;
    private Tires tires;
    private FuelTank fuelTank;
    private boolean assembled;
    private double buildQuality;
    private String lastIncidentMessage;
    private final List<Weapon> weapons = new ArrayList<>();

    public Car(String name) {
        this.name = (name == null || name.isBlank()) ? "Безымянный болид" : name.trim();
        this.buildQuality = 1.0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        }
    }

    public Engine getEngine() { return engine; }
    public Chassis getChassis() { return chassis; }
    public Transmission getTransmission() { return transmission; }
    public Tires getTires() { return tires; }
    public FuelTank getFuelTank() { return fuelTank; }
    public boolean isAssembled() { return assembled; }
    public String getLastIncidentMessage() { return lastIncidentMessage; }
    public List<Weapon> getWeapons() { return new ArrayList<>(weapons); }

    public void setEngine(Engine engine) { this.engine = engine; this.assembled = false; }
    public void setChassis(Chassis chassis) { this.chassis = chassis; this.assembled = false; }
    public void setTransmission(Transmission transmission) { this.transmission = transmission; this.assembled = false; }
    public void setTires(Tires tires) { this.tires = tires; this.assembled = false; }
    public void setFuelTank(FuelTank fuelTank) { this.fuelTank = fuelTank; this.assembled = false; }

    public boolean isRaceReady() {
        return assembled
                && engine != null && chassis != null && transmission != null && tires != null && fuelTank != null
                && !engine.isDestroyed() && !chassis.isDestroyed() && !transmission.isDestroyed() && !tires.isDestroyed() && !fuelTank.isDestroyed();
    }

    public boolean canAssemble() {
        return getAssemblyIssues().isEmpty();
    }

    public List<String> getAssemblyIssues() {
        List<String> issues = new ArrayList<>();
        if (engine == null) issues.add("Не выбран двигатель.");
        if (chassis == null) issues.add("Не выбрано шасси.");
        if (transmission == null) issues.add("Не выбрана трансмиссия.");
        if (tires == null) issues.add("Не выбраны шины.");
        if (fuelTank == null) issues.add("Не выбран бензобак.");

        if (engine != null && engine.isDestroyed()) issues.add("Двигатель уничтожен.");
        if (chassis != null && chassis.isDestroyed()) issues.add("Шасси уничтожено.");
        if (transmission != null && transmission.isDestroyed()) issues.add("Трансмиссия уничтожена.");
        if (tires != null && tires.isDestroyed()) issues.add("Шины уничтожены.");
        if (fuelTank != null && fuelTank.isDestroyed()) issues.add("Бензобак уничтожен.");

        if (engine != null && chassis != null && !chassis.canAcceptEngine(engine)) {
            issues.add("Двигатель слишком тяжелый для выбранного шасси.");
        }
        if (chassis != null && transmission != null && !chassis.isTransmissionCompatible(transmission)) {
            issues.add("Трансмиссия не совместима с выбранным шасси.");
        }
        if (transmission != null && engine != null && !transmission.isCompatibleWithEngine(engine)) {
            issues.add("Трансмиссия не совместима с типом двигателя.");
        }
        return issues;
    }

    public boolean assemble(Engineer engineer) {
        if (engineer == null || !canAssemble()) {
            return false;
        }
        buildQuality = clamp(0.95, 1.05, 0.95 + 0.10 * engineer.getEfficiency());
        assembled = true;
        return true;
    }

    public double refuel(FuelType fuelType, double liters) {
        return fuelTank == null ? 0.0 : fuelTank.refuel(fuelType, liters);
    }

    public double getOverallPerformance() {
        if (!isRaceReady()) {
            return 0.0;
        }
        double base = (engine.getEffectivePerformance() * 0.55)
                + (chassis.getEffectivePerformance() * 0.25)
                + (transmission.getEffectivePerformance() * 0.20);
        double fuelMultiplier = fuelTank.getFuelType() == null ? 1.0 : fuelTank.getFuelType().getSpeedMultiplier();
        return Math.max(0.0, base * tires.getEffectivePerformance() * buildQuality * fuelMultiplier);
    }

    public double getReliability() {
        if (!isRaceReady()) {
            return 0.0;
        }
        double avgWear = (engine.getWearPercent() + chassis.getWearPercent() + transmission.getWearPercent() + tires.getWearPercent() + fuelTank.getWearPercent()) / 5.0;
        return clamp(0.0, 1.0, 1.0 - avgWear / 100.0);
    }

    public double estimateFuelNeeded(double distanceKm) {
        if (!isRaceReady()) {
            return 0.0;
        }
        double baseConsumptionPerKm = 0.18 + engine.getPowerHp() / 6000.0;
        double fuelModifier = fuelTank.getFuelType() == null ? 1.15 : fuelTank.getFuelType().getConsumptionMultiplier();
        return Math.max(1.0, distanceKm * baseConsumptionPerKm * fuelModifier);
    }

    public void applyRaceWear(int laps, double weatherSeverity, double trackTurnDensityApprox, double pilotAggressive01, double engineerWearReduction01) {
        if (!isRaceReady() || laps <= 0) {
            return;
        }
        double weather = Math.max(0.5, weatherSeverity);
        double track = clamp(0.0, 1.0, trackTurnDensityApprox);
        double aggression = clamp(0.0, 1.0, pilotAggressive01);
        double reduction = clamp(0.0, 0.5, engineerWearReduction01 * 0.5);

        engine.increaseWear((1.2 + 1.0 * aggression) * weather * laps * (1.0 - reduction));
        chassis.increaseWear((0.6 + 0.8 * track) * weather * laps * (1.0 - reduction));
        transmission.increaseWear((0.9 + 0.6 * aggression) * weather * laps * (1.0 - reduction));
        tires.increaseWear(tires.getWearRatePerLap() * weather * laps);
        fuelTank.increaseWear((0.3 + 0.2 * track) * weather * laps * (1.0 - reduction));
    }

    public boolean checkIncident(Random random, double riskMultiplier) {
        lastIncidentMessage = null;
        if (!isRaceReady() || random == null) {
            return false;
        }
        double worstWear = Math.max(Math.max(engine.getWearPercent(), chassis.getWearPercent()), Math.max(Math.max(transmission.getWearPercent(), tires.getWearPercent()), fuelTank.getWearPercent()));
        if (worstWear < 50.0) {
            return false;
        }
        double chance = (0.02 + 0.18 * ((worstWear - 50.0) / 50.0)) * clamp(0.5, 2.0, riskMultiplier);
        if (random.nextDouble() < chance) {
            Component destroyedComponent = pickComponentToFail(random);
            destroyedComponent.destroy();
            assembled = false;
            lastIncidentMessage = "Произошел инцидент: \"" + destroyedComponent.getName() + "\" уничтожен.";
            return true;
        }
        return false;
    }

    public List<Component> getComponentsNeedingService() {
        List<Component> list = new ArrayList<>();
        if (engine != null && engine.needsService()) list.add(engine);
        if (chassis != null && chassis.needsService()) list.add(chassis);
        if (transmission != null && transmission.needsService()) list.add(transmission);
        if (tires != null && tires.needsService()) list.add(tires);
        if (fuelTank != null && fuelTank.needsService()) list.add(fuelTank);
        return list;
    }

    private Component pickComponentToFail(Random random) {
        List<Component> parts = List.of(engine, chassis, transmission, tires, fuelTank);
        double total = parts.stream().mapToDouble(Component::getWearPercent).sum();
        if (total <= 0.0) {
            return engine;
        }
        double roll = random.nextDouble() * total;
        for (Component component : parts) {
            roll -= component.getWearPercent();
            if (roll <= 0) {
                return component;
            }
        }
        return fuelTank;
    }

    public boolean installWeapon(Weapon weapon) {
        if (weapon == null || chassis == null || weapon.getWeight() > chassis.getMaxEngineWeightKg() * 0.5) {
            return false;
        }
        long melee = weapons.stream().filter(w -> w.getType() == WeaponType.MELEE).count();
        long ranged = weapons.stream().filter(w -> w.getType() == WeaponType.RANGED).count();
        long magic = weapons.stream().filter(w -> w.getType() == WeaponType.MAGIC).count();
        if (weapon.getType() == WeaponType.MELEE && melee >= 2) return false;
        if (weapon.getType() == WeaponType.RANGED && ranged >= 1) return false;
        if (weapon.getType() == WeaponType.MAGIC && magic >= 1) return false;
        weapons.add(weapon);
        return true;
    }

    public String toStatusString() {
        String fuelText = fuelTank == null ? "бак не установлен" : fuelTank.toStatusString();
        return String.format("%s | собран: %s | производительность: %.3f | надежность: %.2f | оружия: %d | %s", name, assembled ? "да" : "нет", getOverallPerformance(), getReliability(), weapons.size(), fuelText);
    }

    @Override
    public String toString() {
        return toStatusString();
    }

    private static double clamp(double min, double max, double value) {
        return Math.max(min, Math.min(max, value));
    }
}
