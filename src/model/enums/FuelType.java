package model.enums;

public enum FuelType {
    AI_92("АИ-92", 0.98, 1.06, 0.18),
    AI_95("АИ-95", 1.00, 1.00, 0.08),
    AI_100("АИ-100", 1.03, 0.96, 0.03);

    private final String displayName;
    private final double speedMultiplier;
    private final double consumptionMultiplier;
    private final double noFuelFinishBonus;

    FuelType(String displayName, double speedMultiplier, double consumptionMultiplier, double noFuelFinishBonus) {
        this.displayName = displayName;
        this.speedMultiplier = speedMultiplier;
        this.consumptionMultiplier = consumptionMultiplier;
        this.noFuelFinishBonus = noFuelFinishBonus;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public double getConsumptionMultiplier() {
        return consumptionMultiplier;
    }

    public double getNoFuelFinishBonus() {
        return noFuelFinishBonus;
    }
}
