package model.car;

import model.enums.FuelType;

public class FuelTank extends Component {
    private final double capacityLiters;
    private double currentLiters;
    private FuelType fuelType;

    public FuelTank(String name, long price, double capacityLiters) {
        super(name, price);
        this.capacityLiters = Math.max(10.0, capacityLiters);
        this.currentLiters = 0.0;
        this.fuelType = null;
    }

    public double getCapacityLiters() {
        return capacityLiters;
    }

    public double getCurrentLiters() {
        return currentLiters;
    }

    public FuelType getFuelType() {
        return fuelType;
    }

    public boolean isEmpty() {
        return currentLiters <= 0.0001;
    }

    public void clear() {
        currentLiters = 0.0;
        fuelType = null;
    }

    public double refuel(FuelType newFuelType, double liters) {
        if (newFuelType == null || liters <= 0) {
            return 0.0;
        }
        if (!isEmpty() && fuelType != newFuelType) {
            clear();
        }
        fuelType = newFuelType;
        double added = Math.min(capacityLiters - currentLiters, liters);
        currentLiters += Math.max(0.0, added);
        return Math.max(0.0, added);
    }

    public double consume(double liters) {
        double spent = Math.min(currentLiters, Math.max(0.0, liters));
        currentLiters -= spent;
        if (isEmpty()) {
            clear();
        }
        return spent;
    }

    @Override
    public double getPerformance() {
        return 1.0;
    }

    @Override
    public String toStatusString() {
        return getName();
    }
}
