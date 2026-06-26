package model;

import model.car.Car;
import model.car.Component;
import model.person.Engineer;
import model.person.Pilot;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Team implements Serializable {
    private String name;
    private long budget;
    private final List<Component> components = new ArrayList<>();
    private final List<Car> cars = new ArrayList<>();
    private final List<Pilot> pilots = new ArrayList<>();
    private final List<Engineer> engineers = new ArrayList<>();
    private int races;
    private int podiums;
    private int wins;
    private long totalPrizeMoney;

    public Team(String name, long budget) {
        this.name = (name == null || name.isBlank()) ? "Безымянная команда" : name.trim();
        this.budget = Math.max(0, budget);
    }

    public String getName() { return name; }
    public long getBudget() { return budget; }
    public List<Component> getComponents() { return Collections.unmodifiableList(components); }
    public List<Car> getCars() { return Collections.unmodifiableList(cars); }
    public List<Pilot> getPilots() { return Collections.unmodifiableList(pilots); }
    public List<Engineer> getEngineers() { return Collections.unmodifiableList(engineers); }
    public int getRacesStarted() { return races; }
    public int getPodiums() { return podiums; }
    public int getWins() { return wins; }
    public long getTotalPrizeMoney() { return totalPrizeMoney; }

    public void setName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name.trim();
        }
    }

    public void earn(long amount) {
        budget += Math.max(0, amount);
    }

    public boolean canAfford(long amount) {
        return budget >= Math.max(0, amount);
    }

    public boolean spend(long amount) {
        long safeAmount = Math.max(0, amount);
        if (!canAfford(safeAmount)) {
            return false;
        }
        budget -= safeAmount;
        return true;
    }

    public long paySalaries() {
        long total = pilots.stream().mapToLong(Pilot::getSalary).sum() + engineers.stream().mapToLong(Engineer::getSalary).sum();
        long paid = Math.min(budget, total);
        budget -= paid;
        return paid;
    }

    public boolean buyComponent(Component component) {
        return component != null && spend(component.getPrice()) && components.add(component);
    }

    public void addComponent(Component component) {
        if (component != null) {
            components.add(component);
        }
    }

    public boolean removeComponent(Component component) {
        return components.remove(component);
    }

    public void addCar(Car car) {
        if (car != null) {
            cars.add(car);
        }
    }

    public void addPilot(Pilot pilot) {
        if (pilot != null) {
            pilots.add(pilot);
        }
    }

    public void addEngineer(Engineer engineer) {
        if (engineer != null) {
            engineers.add(engineer);
        }
    }

    public void recordRace(int position, long prizeMoney) {
        races++;
        if (position == 1) wins++;
        if (position >= 1 && position <= 3) podiums++;
        if (prizeMoney > 0) {
            totalPrizeMoney += prizeMoney;
            earn(prizeMoney);
        }
    }

    public Engineer getAnyEngineer() {
        return engineers.isEmpty() ? null : engineers.get(0);
    }

    public Pilot getAnyPilot() {
        return pilots.isEmpty() ? null : pilots.get(0);
    }

    public String information() {
        return String.format("%s | бюджет: %d | болиды: %d | пилоты: %d | инженеры: %d | победы: %d | подиумы: %d", name, budget, cars.size(), pilots.size(), engineers.size(), wins, podiums);
    }

    @Override
    public String toString() {
        return information();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team team)) return false;
        return Objects.equals(name, team.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
