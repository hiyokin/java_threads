package game.concurrent;

import game.RaceResult;
import game.RaceSimulator;
import model.Team;
import model.Track;
import model.car.Car;
import model.enums.Status;
import model.enums.Weather;
import model.person.Engineer;
import model.person.Pilot;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConcurrentRaceParticipant extends Thread {
    private final Team team;
    private final Car car;
    private final Pilot pilot;
    private final Engineer engineer;
    private final RaceStrategy strategy;
    private final int plannedPitStops;
    private final ConcurrentRaceContext context;
    private final RaceSimulator simulator;
    private final Random random = new Random();
    private final List<Integer> pitPlan;
    private final List<Double> lapTimes = new ArrayList<>();
    private volatile boolean finished;
    private volatile boolean dnf;
    private volatile String dnfReason = "";
    private volatile int completedLaps;
    private volatile double totalTimeSeconds;
    private volatile double ongoingPitBoost = 1.0;
    private volatile int successfulPitStops;
    private volatile int failedPitStops;

    public ConcurrentRaceParticipant(Team team,
                                     Car car,
                                     Pilot pilot,
                                     Engineer engineer,
                                     RaceStrategy strategy,
                                     int plannedPitStops,
                                     ConcurrentRaceContext context,
                                     RaceSimulator simulator) {
        super("CarThread-" + pilot.getName());
        this.team = team;
        this.car = car;
        this.pilot = pilot;
        this.engineer = engineer;
        this.strategy = strategy;
        this.plannedPitStops = Math.max(0, plannedPitStops);
        this.context = context;
        this.simulator = simulator;
        this.pitPlan = buildPitPlan(context.getLaps(), this.plannedPitStops);
    }

    @Override
    public void run() {
        if (!car.isRaceReady()) {
            dnf = true;
            dnfReason = "Болид не готов к гонке.";
            context.getCommentator().announce(shortName() + " не стартовал: болид не готов.");
            return;
        }

        context.getCommentator().announce(shortName() + " стартовал. Тактика: " + strategy.getName() + ".");
        try {
            for (int lap = 1; lap <= context.getLaps() && context.isRunning(); lap++) {
                if (dnf) {
                    break;
                }

                Weather weather = context.getCurrentWeather();
                double lapTime = simulator.calculateLapTime(car, pilot, engineer, context.getTrack(), weather);
                lapTime *= strategy.getLapTimeMultiplier(weather);
                lapTime *= ongoingPitBoost;
                lapTime *= randomLapNoise();
                totalTimeSeconds += lapTime;
                lapTimes.add(lapTime);
                completedLaps = lap;

                maybeHandlePitStop(lap);
                applyWear(weather);
                maybeSelfIncident(weather);
                context.incrementLapEvents();
                context.getCommentator().announce(shortName() + " завершил круг " + lap + "/" + context.getLaps()
                        + " за " + RaceResult.formatTime(lapTime)
                        + ". Общий итог: " + RaceResult.formatTime(totalTimeSeconds)
                        + ". Погода: " + weather.getDescription() + ".");
                Thread.sleep(40L + random.nextInt(50));
            }
        } catch (InterruptedException e) {
            interrupt();
            dnf = true;
            dnfReason = "Поток болида был прерван.";
        }

        if (!dnf && completedLaps >= context.getLaps()) {
            finished = true;
            context.getCommentator().announce(shortName() + " пересек финишную черту.");
        }
    }

    private void maybeHandlePitStop(int lap) throws InterruptedException {
        if (!pitPlan.contains(lap) || dnf) {
            return;
        }

        PitBoxManager pitBoxManager = context.getPitBoxManager();
        if (!pitBoxManager.tryEnter()) {
            failedPitStops++;
            context.getCommentator().announce(shortName() + " хотел заехать на пит-стоп, но свободных боксов нет.");
            return;
        }

        try {
            double pitTime = 18.0 + random.nextDouble() * 6.0;
            totalTimeSeconds += pitTime;
            successfulPitStops++;
            ongoingPitBoost = strategy.getPitStopBoostMultiplier();
            if (car.getTires() != null) {
                car.getTires().repair(15.0);
            }
            if (car.getFuelTank() != null && car.getFuelTank().getFuelType() != null) {
                car.refuel(car.getFuelTank().getFuelType(), Math.min(8.0, car.getFuelTank().getCapacityLiters()));
            }
            context.getCommentator().announce(shortName() + " провел пит-стоп: +" + RaceResult.formatTime(pitTime)
                    + ", бонус к темпу активирован. Свободных боксов осталось: " + pitBoxManager.getFreeBoxes() + ".");
            Thread.sleep(25L + random.nextInt(20));
        } finally {
            pitBoxManager.leave();
        }
    }

    private void applyWear(Weather weather) {
        double wearReduction = engineer == null ? 0.0 : engineer.getRaceWearReduction();
        car.applyRaceWear(1, weather.getWearFactor(), context.getTrack().getTurnDensity(), pilot.getAggressive01(), wearReduction);
    }

    private void maybeSelfIncident(Weather weather) {
        double risk = pilot.getIncidentRiskModifier() * strategy.getIncidentRiskModifier() * weather.getWearFactor();
        if (car.checkIncident(random, risk)) {
            markDnf(car.getLastIncidentMessage());
        }
    }

    public void markDnf(String reason) {
        if (finished || dnf) {
            return;
        }
        dnf = true;
        dnfReason = reason == null || reason.isBlank() ? "Болид выбыл из гонки." : reason;
        context.getCommentator().announce(shortName() + " сошел с дистанции: " + dnfReason);
    }

    public boolean isFinished() {
        return finished;
    }

    public boolean isDnf() {
        return dnf;
    }

    public RaceResult toRaceResult() {
        String note = "Тактика: " + strategy.getName() + "; пит-стопов: " + successfulPitStops + "/" + plannedPitStops;
        if (failedPitStops > 0) {
            note += "; пропущено боксов: " + failedPitStops;
        }
        if (dnf) {
            return new RaceResult(team.getName(), pilot.getName(), car.getName(), Double.POSITIVE_INFINITY, Status.DNF, dnfReason + " | " + note);
        }
        return new RaceResult(team.getName(), pilot.getName(), car.getName(), totalTimeSeconds, Status.FINISHED, note);
    }

    private String shortName() {
        return "Болид " + car.getName() + " (" + pilot.getName() + ")";
    }

    private List<Integer> buildPitPlan(int laps, int requestedStops) {
        List<Integer> plan = new ArrayList<>();
        if (requestedStops <= 0 || laps < 3) {
            return plan;
        }
        int segment = Math.max(1, laps / (requestedStops + 1));
        for (int i = 1; i <= requestedStops; i++) {
            int lap = Math.min(laps - 1, Math.max(2, i * segment));
            if (!plan.contains(lap)) {
                plan.add(lap);
            }
        }
        return plan;
    }

    private double randomLapNoise() {
        return 0.985 + random.nextDouble() * 0.03;
    }
}
