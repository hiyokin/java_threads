package model.car;

import model.enums.EngineType;

public class Engine extends Component {
    private final int powerHp;
    private final int weightKg;
    private final EngineType type;

    public Engine(String name, long price, int powerHp, int weightKg, EngineType type) {
        super(name, price);
        this.powerHp = Math.max(1, powerHp);
        this.weightKg = Math.max(1, weightKg);
        this.type = type == null ? EngineType.MIDDLE : type;
    }

    public int getPowerHp() {
        return powerHp;
    }

    public int getWeightKg() {
        return weightKg;
    }

    public EngineType getType() {
        return type;
    }

    @Override
    public double getPerformance() {
        return (powerHp / (double) weightKg) * type.getPerformanceMultiplier();
    }

    // состояние двигателя
    @Override
    public String toStatusString() {
        return getName();
    }
}
