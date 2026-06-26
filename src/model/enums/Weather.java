package model.enums;

public enum Weather {
    SUNNY("Солнечно", 1.00, false, 1.00),
    CLOUDY("Облачно", 0.99, false, 1.02),
    RAIN("Дождь", 0.93, true, 1.10),
    STORM("Шторм", 0.88, true, 1.18);

    private final String description;
    private final double speedFactor;
    private final boolean raining;
    private final double wearFactor;

    Weather(String description, double speedFactor, boolean raining, double wearFactor) {
        this.description = description;
        this.speedFactor = speedFactor;
        this.raining = raining;
        this.wearFactor = wearFactor;
    }

    public String getDescription() {
        return description;
    }

    public double getSpeedFactor() {
        return speedFactor;
    }

    public boolean isRaining() {
        return raining;
    }

    public double getWearFactor() {
        return wearFactor;
    }
}
