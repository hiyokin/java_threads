package service;

import model.Team;
import model.Track;
import model.car.Car;
import model.person.Pilot;
import model.weapon.Weapon;
import model.enums.WeaponType;

import java.util.*;

public class SurvivalRaceService {
    private final Random random;

    public SurvivalRaceService() {
        this(new Random());
    }

    public SurvivalRaceService(Random random) {
        this.random = random;
    }

    public String runRace(Team playerTeam, List<Team> bots, Track track, Scanner scanner) {
        List<Team> alive = new ArrayList<>();
        alive.add(playerTeam);
        alive.addAll(bots);
        Map<Team, Double> progress = new HashMap<>();
        for (Team team : alive) progress.put(team, 0.0);

        while (alive.contains(playerTeam) && alive.size() > 1) {
            alive.sort((a, b) -> Double.compare(progress.get(b), progress.get(a)));
            printStandings(alive, progress);
            Team playerEnemyFront = findNeighbor(alive, playerTeam, -1);
            Team playerEnemyBack = findNeighbor(alive, playerTeam, 1);
            System.out.println("Ваш ход: 1 - обгон, 2 - атака");
            int action = readInt(scanner, 1, 2);
            if (action == 1) {
                attemptOvertake(playerTeam, progress, track);
            } else {
                performPlayerAttack(playerTeam, alive, progress, playerEnemyFront, playerEnemyBack, scanner);
            }
            performBotTurns(alive, progress, playerTeam, track);
            alive.removeIf(team -> team.getCars().isEmpty() || !team.getCars().get(0).isRaceReady());
            if (progress.getOrDefault(playerTeam, 0.0) >= 100.0) return "Победа: вы финишировали первым.";
        }
        return alive.contains(playerTeam) ? "Победа: вы остались единственным на треке." : "Поражение в режиме выживания.";
    }

    private void printStandings(List<Team> alive, Map<Team, Double> progress) {
        System.out.println("Порядок на трассе:");
        for (int i = 0; i < alive.size(); i++) {
            System.out.printf("%d. %s (%.1f%%)%n", i + 1, alive.get(i).getName(), progress.get(alive.get(i)));
        }
    }

    private void performPlayerAttack(Team playerTeam, List<Team> alive, Map<Team, Double> progress, Team front, Team back, Scanner scanner) {
        Car car = playerTeam.getCars().get(0);
        List<Weapon> weapons = car.getWeapons();
        if (weapons.isEmpty()) {
            System.out.println("Оружие не установлено.");
            return;
        }
        Pilot pilot = playerTeam.getPilots().isEmpty() ? null : playerTeam.getPilots().get(0);
        for (Weapon weapon : weapons) {
            Team target = chooseTargetForWeapon(weapon, alive, playerTeam, front, back, scanner, pilot);
            if (target != null) {
                attackTarget(playerTeam, pilot, weapon, target, alive, progress);
            }
        }
    }

    private Team chooseTargetForWeapon(Weapon weapon, List<Team> alive, Team playerTeam, Team front, Team back, Scanner scanner, Pilot pilot) {
        if (weapon.getType() == WeaponType.MAGIC) {
            if (!canUseMagicAttack(pilot)) {
                System.out.println("Оружие " + weapon.getName() + " магическое, но пилот не является магом. Атака \"Отказ двигателя\" недоступна.");
                return null;
            }
            List<Team> options = alive.stream().filter(t -> !t.equals(playerTeam)).toList();
            for (int i = 0; i < options.size(); i++) System.out.println((i + 1) + ". Магическая атака \"Отказ двигателя\" по " + options.get(i).getName() + " оружием " + weapon.getName());
            return options.isEmpty() ? null : options.get(readInt(scanner, 1, options.size()) - 1);
        }
        if (weapon.getType() == WeaponType.MELEE) {
            List<Team> options = new ArrayList<>();
            if (front != null) options.add(front);
            if (back != null) options.add(back);
            if (options.isEmpty()) return null;
            for (int i = 0; i < options.size(); i++) System.out.println((i + 1) + ". Атаковать " + options.get(i).getName() + " оружием " + weapon.getName());
            return options.get(readInt(scanner, 1, options.size()) - 1);
        }
        List<Team> options = alive.stream().filter(t -> !t.equals(playerTeam)).toList();
        for (int i = 0; i < options.size(); i++) System.out.println((i + 1) + ". Дальняя атака по " + options.get(i).getName() + " оружием " + weapon.getName());
        return options.isEmpty() ? null : options.get(readInt(scanner, 1, options.size()) - 1);
    }

    private void performBotTurns(List<Team> alive, Map<Team, Double> progress, Team playerTeam, Track track) {
        for (Team bot : new ArrayList<>(alive)) {
            if (bot.equals(playerTeam)) continue;
            Car botCar = bot.getCars().get(0);
            Pilot botPilot = bot.getPilots().isEmpty() ? null : bot.getPilots().get(0);
            if (!botCar.getWeapons().isEmpty() && alive.contains(playerTeam)) {
                Weapon magicWeapon = botCar.getWeapons().stream().filter(w -> w.getType() == WeaponType.MAGIC).findFirst().orElse(null);
                if (magicWeapon != null && canUseMagicAttack(botPilot)) {
                    attackTarget(bot, botPilot, magicWeapon, playerTeam, alive, progress);
                    continue;
                }
                if (random.nextBoolean()) {
                    Weapon weapon = botCar.getWeapons().get(0);
                    attackTarget(bot, botPilot, weapon, playerTeam, alive, progress);
                    continue;
                }
            }
            attemptOvertake(bot, progress, track);
        }
    }

    private void attemptOvertake(Team team, Map<Team, Double> progress, Track track) {
        Pilot pilot = team.getPilots().get(0);
        Car car = team.getCars().get(0);
        double chance = Math.min(0.9, 0.35 + car.getOverallPerformance() * 0.18 + pilot.getEfficiency() * 0.15 + track.getStraightRatio() * 0.1);
        double delta = random.nextDouble() < chance ? 12.0 + random.nextDouble() * 10.0 : 4.0 + random.nextDouble() * 4.0;
        progress.put(team, progress.get(team) + delta);
    }

    private void attackTarget(Team attacker, Pilot pilot, Weapon weapon, Team target, List<Team> alive, Map<Team, Double> progress) {
        if (weapon.getType() == WeaponType.MAGIC && canUseMagicAttack(pilot)) {
            System.out.println("Команда " + attacker.getName() + " применяет магическую атаку \"Отказ двигателя\" по команде " + target.getName() + ".");
            System.out.println("Противник немедленно сходит с дистанции независимо от состояния болида.");
            alive.remove(target);
            progress.remove(target);
            return;
        }

        if (random.nextDouble() <= weapon.getHitChance()) {
            System.out.println("Попадание по команде " + target.getName() + " из " + weapon.getName());
            alive.remove(target);
            progress.remove(target);
        } else {
            System.out.println("Атака из " + weapon.getName() + " не достигла цели.");
        }
    }

    private boolean canUseMagicAttack(Pilot pilot) {
        return pilot != null && pilot.isMage();
    }

    private Team findNeighbor(List<Team> alive, Team team, int offset) {
        int idx = alive.indexOf(team);
        int target = idx + offset;
        return target >= 0 && target < alive.size() ? alive.get(target) : null;
    }

    private int readInt(Scanner scanner, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Введите число от " + min + " до " + max);
        }
    }
}
