package model.car;

import model.enums.TireType;

public class Tires extends Component {
    private final TireType type;
    private final double speedMultiplier;
    private final double wearRatePerLap;
    private final boolean goodForRain;

    public Tires(String name, long price, TireType type, double speedMultiplier, double wearRatePerLap, boolean goodForRain) {
        super(name, price);
        this.type = type == null ? TireType.MEDIUM : type;
        this.speedMultiplier = Math.max(0.5, speedMultiplier);
        this.wearRatePerLap = Math.max(0.1, wearRatePerLap);
        this.goodForRain = goodForRain;
    }

    public TireType getType() {
        return type;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    //износ
    public double getWearRatePerLap() {
        return wearRatePerLap;
    }

    //проверка на дождь
    public boolean isGoodForRain() {
        return goodForRain;
    }

    @Override
    public double getPerformance() {
        return speedMultiplier;
    }

    @Override
    public String toStatusString() {
        return getName();
    }
}
