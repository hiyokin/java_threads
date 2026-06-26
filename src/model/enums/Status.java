package model.enums;

public enum Status {
    FINISHED("Финиш"),
    DNF("Сход");

    private final String displayName;

    Status(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
