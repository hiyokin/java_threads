package model.enums;

public enum EngineType {
    WEAK("Слабый", 1.00),
    MIDDLE("Средний", 1.10),
    STRONG("Сильный", 1.20);

    private final String displayName;
    private final double performanceMultiplier;

    EngineType(String displayName, double performanceMultiplier) {
        this.displayName = displayName;
        this.performanceMultiplier = performanceMultiplier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getPerformanceMultiplier() {
        return performanceMultiplier;
    }
}
