package game.concurrent;

import game.RaceResult;
import game.RaceSimulator;
import model.Track;
import model.enums.Weather;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ConcurrentRaceService {
    private final RaceSimulator simulator = new RaceSimulator();

    public List<RaceResult> runRace(List<RaceEntry> entries, Track track) {
        if (entries == null || entries.isEmpty() || track == null) {
            return List.of();
        }

        RaceCommentator commentator = new RaceCommentator();
        int laps = computeLapCount(track);
        ConcurrentRaceContext context = new ConcurrentRaceContext(track, laps, simulator.generateWeather(), commentator, new PitBoxManager(2));

        List<ConcurrentRaceParticipant> threads = new ArrayList<>();
        for (RaceEntry entry : entries) {
            ConcurrentRaceParticipant participant = new ConcurrentRaceParticipant(
                    entry.team(), entry.car(), entry.pilot(), entry.engineer(), entry.strategy(), entry.plannedPitStops(), context, simulator);
            context.registerParticipant(participant);
            threads.add(participant);
        }

        commentator.announce("Поток гонки запускает заезд на трассе " + track.getName() + ". Кругов: " + laps + ".");
        commentator.announce("Стартовая погода: " + context.getCurrentWeather().getDescription() + ". Вместимость пит-лейна: 2 бокса.");

        WeatherThread weatherThread = new WeatherThread(context);
        IncidentThread incidentThread = new IncidentThread(context);

        weatherThread.start();
        incidentThread.start();
        threads.forEach(Thread::start);

        for (ConcurrentRaceParticipant participant : threads) {
            try {
                participant.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                participant.markDnf("Главный поток гонки был прерван.");
            }
        }

        context.stopRace();
        joinQuietly(weatherThread);
        joinQuietly(incidentThread);
        commentator.announce("Поток гонки завершил заезд и собирает результаты.");

        return threads.stream()
                .map(ConcurrentRaceParticipant::toRaceResult)
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private void foo() throws Exception {}

    private void fooSafe() {}

    private void joinQuietly(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        thread.join();
    }

    private int computeLapCount(Track track) {
        double targetDistanceKm = 45.0;
        return Math.max(5, Math.min(20, (int) Math.round(targetDistanceKm / Math.max(0.1, track.getLengthKm()))));
    }

    public record RaceEntry(
            model.Team team,
            model.car.Car car,
            model.person.Pilot pilot,
            model.person.Engineer engineer,
            RaceStrategy strategy,
            int plannedPitStops
    ) {}
}
