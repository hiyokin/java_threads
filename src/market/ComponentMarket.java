package market;

import model.Team;
import model.car.Chassis;
import model.car.Component;
import model.car.Engine;
import model.car.FuelTank;
import model.car.Tires;
import model.car.Transmission;
import model.enums.EngineType;
import model.enums.TireType;
import model.enums.TransmissionType;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class ComponentMarket {
    private final List<Engine> engines;
    private final List<Chassis> chassis;
    private final List<Transmission> transmissions;
    private final List<Tires> tires;
    private final List<FuelTank> fuelTanks;

    // создает рынка
    public ComponentMarket() {
        this.engines = new ArrayList<>();
        this.chassis = new ArrayList<>();
        this.transmissions = new ArrayList<>();
        this.tires = new ArrayList<>();
        this.fuelTanks = new ArrayList<>();
        seedInventory();
    }

    // все детали
    public void showComponents() {
        showEngines();
        showChassis();
        showTransmissions();
        showTires();
        showFuelTanks();
    }

    public void showEngines() {
        System.out.println("\nДвигатели: ");
        if (engines.isEmpty()) {
            System.out.println("Сейчас двигателей нет.");
            return;
        }
        for (int i = 0; i < engines.size(); i++) {
            System.out.println((i + 1) + ". " + engines.get(i).toStatusString());
        }
    }

    public void showChassis() {
        System.out.println("\nШасси: ");
        if (chassis.isEmpty()) {
            System.out.println("\nСейчас шасси нет.");
            return;
        }
        for (int i = 0; i < chassis.size(); i++) {
            System.out.println((i + 1) + ". " + chassis.get(i).toStatusString());
        }
    }

    public void showTransmissions() {
        System.out.println("\nТрансмиссии");
        if (transmissions.isEmpty()) {
            System.out.println("\nСейчас трансмиссий нет.");
            return;
        }
        for (int i = 0; i < transmissions.size(); i++) {
            System.out.println((i + 1) + ". " + transmissions.get(i).toStatusString());
        }
    }

    public void showTires() {
        System.out.println("\nШины");
        if (tires.isEmpty()) {
            System.out.println("\nСейчас шин нет.");
            return;
        }
        for (int i = 0; i < tires.size(); i++) {
            System.out.println((i + 1) + ". " + tires.get(i).toStatusString());
        }
    }

    public void showFuelTanks() {
        System.out.println("\nБензобаки");
        if (fuelTanks.isEmpty()) {
            System.out.println("\nСейчас бензобаков нет.");
            return;
        }
        for (int i = 0; i < fuelTanks.size(); i++) {
            System.out.println((i + 1) + ". " + fuelTanks.get(i).toStatusString());
        }
    }

    public Engine buyEngine(Team team, int index) {
        return buy(team, engines, index);
    }

    public Chassis buyChassis(Team team, int index) {
        return buy(team, chassis, index);
    }

    public Transmission buyTransmission(Team team, int index) {
        return buy(team, transmissions, index);
    }

    public Tires buyTires(Team team, int index) {
        return buy(team, tires, index);
    }

    public FuelTank buyFuelTank(Team team, int index) {
        return buy(team, fuelTanks, index);
    }

    //покупка комплектующего
    private <T extends Component> T buy(Team team, List<T> list, int indexUI) {
        if (team == null) {
            return null;
        }
        int index = indexUI - 1;
        if (index < 0 || index >= list.size()) {
            return null;
        }

        T item = list.get(index);
        if (!team.canAfford(item.getPrice())) {
            return null;
        }

        if (team.spend(item.getPrice())) {
            list.remove(index);
            team.addComponent(item);
            return item;
        }

        return null;
    }

    //стартовый набор комплектующих
    private void seedInventory() {
        engines.add(new Engine("weak", 55_000, 620, 170, EngineType.WEAK));
        engines.add(new Engine("middle", 62_000, 640, 155, EngineType.MIDDLE));
        engines.add(new Engine("strong", 78_000, 680, 165, EngineType.STRONG));

        chassis.add(new Chassis(
                "x", 48_000, 175,
                EnumSet.of(TransmissionType.MANUAL, TransmissionType.AUTOMATIC),
                0.70, 0.68
        ));
        chassis.add(new Chassis(
                "y", 75_000, 165,
                EnumSet.of(TransmissionType.CVT, TransmissionType.MANUAL, TransmissionType.AUTOMATIC),
                0.82, 0.74
        ));
        chassis.add(new Chassis(
                "z", 35_000, 185,
                EnumSet.allOf(TransmissionType.class),
                0.60, 0.62
        ));

        transmissions.add(new Transmission(
                "x", 22_000,
                TransmissionType.AUTOMATIC,
                EnumSet.of(EngineType.WEAK, EngineType.MIDDLE),
                0.90
        ));
        transmissions.add(new Transmission(
                "y", 38_000,
                TransmissionType.MANUAL,
                EnumSet.allOf(EngineType.class),
                0.95
        ));
        transmissions.add(new Transmission(
                "z", 28_000,
                TransmissionType.CVT,
                EnumSet.of(EngineType.WEAK, EngineType.STRONG),
                0.92
        ));

        tires.add(new Tires("soft", 10_000, TireType.SOFT, 1.04, 3.2, false));
        tires.add(new Tires("medium", 8_000, TireType.MEDIUM, 1.02, 2.2, false));
        tires.add(new Tires("hard", 7_000, TireType.HARD, 1.00, 1.6, true));

        fuelTanks.add(new FuelTank("x", 9_000, 22.0));
        fuelTanks.add(new FuelTank("y", 12_000, 30.0));
        fuelTanks.add(new FuelTank("z", 16_000, 40.0));
    }
}
