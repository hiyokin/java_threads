package model.weapon;

import model.enums.WeaponType;

import java.io.Serializable;

public class Weapon implements Serializable {
    private final String name;
    private final WeaponType type;
    private final double weight;
    private final double hitChance;

    public Weapon(String name, WeaponType type, double weight, double hitChance) {
        this.name = name;
        this.type = type;
        this.weight = weight;
        this.hitChance = Math.max(0.05, Math.min(0.95, hitChance));
    }

    public String getName() { return name; }
    public WeaponType getType() { return type; }
    public double getWeight() { return weight; }
    public double getHitChance() { return hitChance; }

    @Override
    public String toString() {
        return name + " (" + type + ", вес=" + weight + ")";
    }
}
