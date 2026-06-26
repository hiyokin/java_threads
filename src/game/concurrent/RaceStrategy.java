package game.concurrent;

import model.enums.Weather;

import java.util.Random;

public class RaceStrategy {
    private final String name;
    private final double sunnyMultiplier;
    private final double cloudyMultiplier;
    private final double rainMultiplier;
    private final double stormMultiplier;
    private final double incidentRiskModifier;
    private final double pitStopBoostMultiplier;

    public RaceStrategy(String name,
                        double sunnyMultiplier,
                        double cloudyMultiplier,
                        double rainMultiplier,
                        double stormMultiplier,
                        double incidentRiskModifier,
                        double pitStopBoostMultiplier) {
        this.name = name;
        this.sunnyMultiplier = sunnyMultiplier;
        this.cloudyMultiplier = cloudyMultiplier;
        this.rainMultiplier = rainMultiplier;
        this.stormMultiplier = stormMultiplier;
        this.incidentRiskModifier = incidentRiskModifier;
        this.pitStopBoostMultiplier = pitStopBoostMultiplier;
    }

    public String getName() {
        return name;
    }

    public double getLapTimeMultiplier(Weather weather) {
        if (weather == null) {
            return 1.0;
        }
        return switch (weather) {
            case SUNNY -> sunnyMultiplier;
            case CLOUDY -> cloudyMultiplier;
            case RAIN -> rainMultiplier;
            case STORM -> stormMultiplier;
        };
    }

    public double getIncidentRiskModifier() {
        return incidentRiskModifier;
    }

    public double getPitStopBoostMultiplier() {
        return pitStopBoostMultiplier;
    }

    public static RaceStrategy balanced() {
        return new RaceStrategy("Сбалансированная", 1.00, 0.99, 0.98, 0.98, 0.95, 0.970);
    }

    public static RaceStrategy aggressive() {
        return new RaceStrategy("Агрессивная", 0.97, 0.97, 1.01, 1.04, 1.20, 0.955);
    }

    public static RaceStrategy careful() {
        return new RaceStrategy("Осторожная", 1.01, 1.00, 0.96, 0.94, 0.78, 0.975);
    }

    public static RaceStrategy randomStrategy(Random random) {
        int roll = random == null ? 0 : random.nextInt(3);
        return switch (roll) {
            case 0 -> balanced();
            case 1 -> aggressive();
            default -> careful();
        };
    }
}
