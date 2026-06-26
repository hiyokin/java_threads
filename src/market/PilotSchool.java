package market;

import model.Team;
import model.person.Pilot;

import java.util.ArrayList;
import java.util.List;

public class PilotSchool {
    private final List<Pilot> availablePilots;

    public PilotSchool() {
        this.availablePilots = new ArrayList<>();
        seedPilots();
    }

    // список доступных
    public void showPilots() {
        System.out.println("\nШкола пилотов");
        if (availablePilots.isEmpty()) {
            System.out.println("\nДоступных пилотов сейчас нет.");
            return;
        }
        for (int i = 0; i < availablePilots.size(); i++) {
            System.out.println((i + 1) + ". " + availablePilots.get(i));
        }
    }

    // покупка пилота
    public Pilot hirePilot(Team team, int index) {
        if (team == null) {
            return null;
        }

        int realIndex = index - 1;
        if (realIndex < 0 || realIndex >= availablePilots.size()) {
            return null;
        }

        Pilot pilot = availablePilots.get(realIndex);
        long signOnFee = pilot.getSalary() * 5;

        if (!team.canAfford(signOnFee)) {
            return null;
        }

        if (team.spend(signOnFee)) {
            availablePilots.remove(realIndex);
            team.addPilot(pilot);
            return pilot;
        }

        return null;
    }

    // стартовый набор
    private void seedPilots() {
        availablePilots.add(new Pilot("x", 5_000, 25, 68, 55, 60));
        availablePilots.add(new Pilot("y", 7_500, 45, 75, 62, 70));
        availablePilots.add(new Pilot("z", 9_000, 60, 82, 58, 78, true));
        availablePilots.add(new Pilot("w", 11_000, 72, 86, 65, 80));
        availablePilots.add(new Pilot("a", 12_000, 88, 84, 45, 92, true));
        availablePilots.add(new Pilot("b", 4_000, 15, 63, 75, 52));
    }
}
