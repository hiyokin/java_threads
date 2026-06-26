package game;

import model.Track;
import model.Team;
import model.car.Car;
import model.car.FuelTank;
import model.enums.FuelType;
import model.enums.Status;
import model.enums.Weather;
import model.person.Engineer;
import model.person.Pilot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RaceSimulator {
    private final Random random;

    public RaceSimulator() {
        this.random = new Random();
    }

    public RaceSimulator(long seed) {
        this.random = new Random(seed);
    }

    public Weather generateWeather() {
        int roll = random.nextInt(100);
        if (roll < 35) return Weather.SUNNY;
        if (roll < 65) return Weather.CLOUDY;
        if (roll < 90) return Weather.RAIN;
        return Weather.STORM;
    }

    public double calculateLapTime(Car car, Pilot pilot, Engineer engineer, Track track, Weather weather) {
        if (car == null || pilot == null || track == null || weather == null || !car.isRaceReady()) {
            return Double.POSITIVE_INFINITY;
        }
        double carPerformance = Math.max(0.01, car.getOverallPerformance());
        double pilotFactor = pilot.getPerformanceOnTrack(track);
        double engineerFactor = engineer == null ? 1.0 : 1.0 + 0.06 * engineer.getEfficiency();
        double weatherFactor = weather.getSpeedFactor();
        double rainPenalty = (weather.isRaining() && !car.getTires().isGoodForRain()) ? 0.92 : 1.00;
        double chassisInfluence = clamp(0.95, 1.25, 1.0 + track.getTurnDensity() * 0.12 * (1.0 - car.getChassis().getEffectivePerformance()));
        double variance = 0.015 + (1.0 - pilot.getConsistency() / 100.0) * 0.035;
        double noise = 1.0 + randomGaussian(0.0, variance);
        double base = track.getLengthKm() * 90.0;
        double pace = carPerformance * pilotFactor * engineerFactor * weatherFactor * rainPenalty;
        return Math.max(20.0, (base / pace) * chassisInfluence * noise);
    }

    public List<RaceResult> simulateRace(List<Participant> participants, Track track) {
        if (participants == null || participants.isEmpty() || track == null) {
            return List.of();
        }

        Weather weather = generateWeather();
        int laps = computeLapCount(track);
        double totalDistanceKm = laps * track.getLengthKm();
        List<RaceResult> results = new ArrayList<>();

        for (Participant participant : participants) {
            results.add(simulateParticipant(participant, track, weather, laps, totalDistanceKm));
        }

        Collections.sort(results);
        return results;
    }

    private RaceResult simulateParticipant(Participant participant, Track track, Weather weather, int laps, double totalDistanceKm) {
        if (participant == null || participant.getTeam() == null || participant.getCar() == null || participant.getPilot() == null) {
            return new RaceResult("Неизвестно", "Неизвестно", "Неизвестно", Double.POSITIVE_INFINITY, Status.DNF, "Некорректный участник.");
        }

        Team team = participant.getTeam();
        Car car = participant.getCar();
        Pilot pilot = participant.getPilot();
        Engineer engineer = participant.getEngineer();

        if (!car.isRaceReady()) {
            return new RaceResult(team.getName(), pilot.getName(), car.getName(), Double.POSITIVE_INFINITY, Status.DNF, "Болид не готов к гонке.");
        }

        boolean incident = car.checkIncident(random, pilot.getIncidentRiskModifier() * weather.getWearFactor());
        if (incident) {
            return new RaceResult(team.getName(), pilot.getName(), car.getName(), Double.POSITIVE_INFINITY, Status.DNF, car.getLastIncidentMessage());
        }

        FuelOutcome fuelOutcome = evaluateFuel(car, totalDistanceKm);
        if (!fuelOutcome.finished()) {
            return new RaceResult(team.getName(), pilot.getName(), car.getName(), Double.POSITIVE_INFINITY, Status.DNF, fuelOutcome.note());
        }

        double totalTime = runLaps(car, pilot, engineer, track, weather, laps);
        applyPostRaceEffects(car, pilot, engineer, track, weather, laps);

        String note = "Погода: " + weather.getDescription() + "; " + fuelOutcome.note();
        return new RaceResult(team.getName(), pilot.getName(), car.getName(), totalTime, Status.FINISHED, note);
    }

    private FuelOutcome evaluateFuel(Car car, double totalDistanceKm) {
        FuelTank tank = car.getFuelTank();
        if (tank == null) {
            return new FuelOutcome(false, "Бензобак отсутствует.");
        }
        FuelType fuelType = tank.getFuelType();
        if (tank.isEmpty() || fuelType == null) {
            boolean luckyFinish = random.nextDouble() < 0.20;
            return luckyFinish
                    ? new FuelOutcome(true, "Машина поехала без заправки и чудом доехала до финиша.")
                    : new FuelOutcome(false, "Машина не была заправлена и не доехала до финиша.");
        }

        double needed = car.estimateFuelNeeded(totalDistanceKm);
        double spent = tank.consume(needed);
        if (spent + 0.0001 < needed) {
            double bonus = fuelType.getNoFuelFinishBonus();
            boolean luckyFinish = random.nextDouble() < bonus;
            return luckyFinish
                    ? new FuelOutcome(true, "Топлива не хватало, но на бензине " + fuelType.getDisplayName() + " удалось дотянуть до финиша.")
                    : new FuelOutcome(false, "Не хватило топлива " + fuelType.getDisplayName() + " до конца трассы.");
        }

        return new FuelOutcome(true, "Использовано топливо: " + fuelType.getDisplayName());
    }

    private double runLaps(Car car, Pilot pilot, Engineer engineer, Track track, Weather weather, int laps) {
        double total = 0.0;
        for (int lap = 0; lap < laps; lap++) {
            total += calculateLapTime(car, pilot, engineer, track, weather);
        }
        return total;
    }

    private void applyPostRaceEffects(Car car, Pilot pilot, Engineer engineer, Track track, Weather weather, int laps) {
        double wearReduction = engineer == null ? 0.0 : engineer.getRaceWearReduction();
        car.applyRaceWear(laps, weather.getWearFactor(), track.getTurnDensity(), pilot.getAggressive01(), wearReduction);
    }

    private int computeLapCount(Track track) {
        double targetDistanceKm = 45.0;
        return clampInt(5, 20, (int) Math.round(targetDistanceKm / Math.max(0.1, track.getLengthKm())));
    }

    private double randomGaussian(double mean, double stdev) {
        return clamp(-0.12, 0.12, mean + random.nextGaussian() * stdev);
    }

    private static double clamp(double min, double max, double value) {
        return Math.max(min, Math.min(max, value));
    }

    private static int clampInt(int min, int max, int value) {
        return Math.max(min, Math.min(max, value));
    }

    private record FuelOutcome(boolean finished, String note) {}

    public static class Participant {
        private final Team team;
        private final Car car;
        private final Pilot pilot;
        private final Engineer engineer;

        public Participant(Team team, Car car, Pilot pilot, Engineer engineer) {
            this.team = team;
            this.car = car;
            this.pilot = pilot;
            this.engineer = engineer;
        }

        public Team getTeam() { return team; }
        public Car getCar() { return car; }
        public Pilot getPilot() { return pilot; }
        public Engineer getEngineer() { return engineer; }
    }
}
