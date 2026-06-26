package model;

import java.io.Serializable;

public class Track implements Serializable {
    private final String name;
    private final double lengthKm;
    private final double turnDensity;
    private final double straightLengthKm;

    public Track(String name, double lengthKm, double turnDensity, double straightLengthKm) {
        this.name = (name == null || name.isBlank()) ? "Безымянная трасса" : name;
        this.lengthKm = Math.max(0.5, lengthKm);
        this.turnDensity = clamp(0.05, 1.0, turnDensity);
        this.straightLengthKm = Math.max(0.1, Math.min(this.lengthKm, straightLengthKm));
    }

    public String getName() {
        return name;
    }

    public double getLengthKm() {
        return lengthKm;
    }

    //плотность поворотов
    public double getTurnDensity() {
        return turnDensity;
    }

    //длина прямых участков
    public double getStraightLengthKm() {
        return straightLengthKm;
    }

    //доля прямых участков от общей длины трассы
    public double getStraightRatio() {
        return straightLengthKm / lengthKm;
    }

    public String toMenuString() {
        return String.format("%s | длина: %.2f км | повороты: %.2f | прямые: %.2f км", name, lengthKm, turnDensity, straightLengthKm);
    }

    public String serialize() {
        return name + ";" + lengthKm + ";" + turnDensity + ";" + straightLengthKm;
    }

    @Override
    public String toString() {
        return toMenuString();
    }

    private static double clamp(double min, double max, double value) {
        return Math.max(min, Math.min(max, value));
    }
}
