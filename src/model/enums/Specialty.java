package model.enums;

public enum Specialty {
    MECHANIC("Механик"),
    ELECTRONICS("Электронщик");

    private final String displayName;

    Specialty(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
