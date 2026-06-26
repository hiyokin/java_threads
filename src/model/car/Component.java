package model.car;

import java.io.Serializable;

public abstract class Component implements Serializable {
    private final String name;
    private final long price;
    private double wearPercent;
    private boolean destroyed;

    protected Component(String name, long price) {
        this.name = name;
        this.price = price;
        this.wearPercent = 0.0;
        this.destroyed = false;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }

    public double getWearPercent() {
        return wearPercent;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    //износ
    public void increaseWear(double deltaPercent) {
        if (destroyed) {
            return;
        }
        wearPercent = Math.min(wearPercent + Math.max(0.0, deltaPercent), 100.0);
    }

    //ремонт
    public void repair(double amountPercent) {
        if (destroyed) {
            return;
        }
        wearPercent = Math.max(wearPercent - Math.max(0.0, amountPercent), 0.0);
    }

    //уничтожение
    public void destroy() {
        destroyed = true;
        wearPercent = 100.0;
    }

    public boolean needsService() {
        return !destroyed && wearPercent >= 50.0;
    }

    public abstract double getPerformance();

    public double getEffectivePerformance() {
        if (destroyed) {
            return 0.0;
        }
        return getPerformance() * getWearMultiplier();
    }

    // зависимость производительности от износа
    public double getWearMultiplier() {
        if (destroyed) {
            return 0.0;
        }
        return 1.0 - (wearPercent / 100.0);
    }

    public String toStatusString() {
        return name;
    }

    @Override
    public String toString() {
        return toStatusString();
    }
}
