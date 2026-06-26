package model.person;

import java.io.Serializable;

public abstract class Person implements Serializable {
    private final String name;
    private final long salary;
    private final int experience;

    protected Person(String name, long salary, int experience) {
        this.name = (name == null || name.isBlank()) ? "Безымянный сотрудник" : name.trim();
        this.salary = Math.max(0, salary);
        this.experience = Math.max(0, Math.min(100, experience));
    }

    public String getName() {
        return name;
    }

    public long getSalary() {
        return salary;
    }

    public int getExperience() {
        return experience;
    }

    public abstract double getEfficiency();

    @Override
    public String toString() {
        return getName();
    }
}
