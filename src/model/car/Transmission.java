package model.car;

import model.enums.EngineType;
import model.enums.TransmissionType;

import java.util.EnumSet;

public class Transmission extends Component {
    private final TransmissionType type;
    private final EnumSet<EngineType> compatibleEngineTypes;
    private final double gearEfficiency;

    public Transmission(String name, long price, TransmissionType type, EnumSet<EngineType> compatibleEngineTypes, double gearEfficiency) {
        super(name, price);
        this.type = type == null ? TransmissionType.MANUAL : type;
        this.compatibleEngineTypes = compatibleEngineTypes == null || compatibleEngineTypes.isEmpty()
                ? EnumSet.allOf(EngineType.class)
                : EnumSet.copyOf(compatibleEngineTypes);
        this.gearEfficiency = Math.max(0.1, gearEfficiency);
    }

    public TransmissionType getType() {
        return type;
    }

    //список совместимых типов двигателей
    public EnumSet<EngineType> getCompatibleEngineTypes() {
        return EnumSet.copyOf(compatibleEngineTypes);
    }

    //совместимость
    public boolean isCompatibleWithEngine(Engine engine) {
        if (engine == null) {
            return false;
        }
        return compatibleEngineTypes.contains(engine.getType());
    }

    @Override
    public double getPerformance() {
        return gearEfficiency * type.getPerformanceMultiplier();
    }

    @Override
    public String toStatusString() {
        return getName();
    }
}
