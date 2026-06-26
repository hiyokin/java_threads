package game.concurrent;

import model.enums.Weather;

import java.util.Random;

public class WeatherThread extends Thread {
    private final ConcurrentRaceContext context;
    private final Random random = new Random();
    private int nextThreshold;

    public WeatherThread(ConcurrentRaceContext context) {
        super("WeatherThread");
        this.context = context;
        this.nextThreshold = Math.max(2, context.getParticipants().size());
    }

    @Override
    public void run() {
        while (context.isRunning()) {
            if (context.getCompletedLapEvents() >= nextThreshold) {
                Weather newWeather = nextWeather(context.getCurrentWeather());
                context.setCurrentWeather(newWeather);
                context.getCommentator().announce("Погода изменилась: теперь " + newWeather.getDescription() + ".");
                nextThreshold += Math.max(2, context.getParticipants().size());
            }
            if (allParticipantsStopped()) {
                return;
            }
            try {
                Thread.sleep(35L);
            } catch (InterruptedException e) {
                interrupt();
                return;
            }
        }
    }

    private Weather nextWeather(Weather current) {
        Weather[] values = Weather.values();
        Weather next = values[random.nextInt(values.length)];
        if (next == current) {
            next = values[(next.ordinal() + 1) % values.length];
        }
        return next;
    }

    private boolean allParticipantsStopped() {
        return context.getParticipants().stream().allMatch(p -> !p.isAlive() || p.isFinished() || p.isDnf());
    }
}
