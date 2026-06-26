package model.car;

import model.enums.TransmissionType;

import java.util.EnumSet;

public class Chassis extends Component {
    private final int maxEngineWeightKg;
    private final EnumSet<TransmissionType> compatibleTransmissions;
    private final double aeroEfficiency;
    private final double handling;

    public Chassis(String name, long price, int maxEngineWeightKg, EnumSet<TransmissionType> compatibleTransmissions, double aeroEfficiency, double handling) {
        super(name, price);
        this.maxEngineWeightKg = Math.max(1, maxEngineWeightKg);
        this.compatibleTransmissions = compatibleTransmissions == null || compatibleTransmissions.isEmpty()
                ? EnumSet.allOf(TransmissionType.class)
                : EnumSet.copyOf(compatibleTransmissions);
        this.aeroEfficiency = Math.max(0.1, aeroEfficiency);
        this.handling = Math.max(0.1, handling);
    }

    public int getMaxEngineWeightKg() {
        return maxEngineWeightKg;
    }

    //совместимые типы
    public EnumSet<TransmissionType> getCompatibleTransmissions() {
        return EnumSet.copyOf(compatibleTransmissions);
    }

    //можно ли установить двигатель
    public boolean canAcceptEngine(Engine engine) {
        if (engine == null) {
            return false;
        }
        return engine.getWeightKg() <= maxEngineWeightKg;
    }

    //совместима ли трансмиссия
    public boolean isTransmissionCompatible(Transmission transmission) {
        if (transmission == null) {
            return false;
        }
        return compatibleTransmissions.contains(transmission.getType());
    }

    @Override
    public double getPerformance() {
        return (aeroEfficiency + handling) / 2.0;
    }

    @Override
    public String toStatusString() {
        return getName();
    }
}
