package model.enums;

public enum TransmissionType {
    MANUAL("МКПП", 1.00),
    AUTOMATIC("АКПП", 1.05),
    CVT("Вариатор", 1.02);

    private final String displayName;
    private final double performanceMultiplier;

    TransmissionType(String displayName, double performanceMultiplier) {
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
