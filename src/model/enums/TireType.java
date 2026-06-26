package model.enums;

public enum TireType {
    SOFT("Мягкие"),
    MEDIUM("Средние"),
    HARD("Жесткие");

    private final String displayName;

    TireType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
