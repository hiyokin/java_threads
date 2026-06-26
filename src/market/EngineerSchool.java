package market;

import model.Team;
import model.enums.Specialty;
import model.person.Engineer;

import java.util.ArrayList;
import java.util.List;

public class EngineerSchool {
    private final List<Engineer> availableEngineers;

    public EngineerSchool() {
        this.availableEngineers = new ArrayList<>();
        seedEngineers();
    }

    public void showEngineers() {
        System.out.println("\nШкола персонала");
        if (availableEngineers.isEmpty()) {
            System.out.println("\nДоступных инженеров сейчас нет.");
            return;
        }
        for (int i = 0; i < availableEngineers.size(); i++) {
            System.out.println((i + 1) + ". " + availableEngineers.get(i));
        }
    }

    public Engineer hireEngineer(Team team, int index) {
        if (team == null) {
            return null;
        }

        int realIndex = index - 1;
        if (realIndex < 0 || realIndex >= availableEngineers.size()) {
            return null;
        }

        Engineer engineer = availableEngineers.get(realIndex);
        long signOnFee = engineer.getSalary() * 4;

        if (!team.canAfford(signOnFee)) {
            return null;
        }

        if (team.spend(signOnFee)) {
            availableEngineers.remove(realIndex);
            team.addEngineer(engineer);
            return engineer;
        }

        return null;
    }

    // стартовый набор
    private void seedEngineers() {
        availableEngineers.add(new Engineer("x", 4_500, 40, Specialty.MECHANIC));
        availableEngineers.add(new Engineer("y", 6_000, 55, Specialty.MECHANIC));
        availableEngineers.add(new Engineer("z", 5_500, 50, Specialty.ELECTRONICS));
        availableEngineers.add(new Engineer("w", 7_500, 70, Specialty.MECHANIC));
        availableEngineers.add(new Engineer("u", 9_000, 82, Specialty.ELECTRONICS));
    }
}
