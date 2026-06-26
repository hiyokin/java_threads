package game.concurrent;

import model.Track;
import model.enums.Weather;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentRaceContext {
    private final Track track;
    private final int laps;
    private final RaceCommentator commentator;
    private final PitBoxManager pitBoxManager;
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicInteger completedLapEvents = new AtomicInteger();
    private final List<ConcurrentRaceParticipant> participants = new CopyOnWriteArrayList<>();
    private volatile Weather currentWeather;

    public ConcurrentRaceContext(Track track, int laps, Weather currentWeather, RaceCommentator commentator, PitBoxManager pitBoxManager) {
        this.track = track;
        this.laps = laps;
        this.currentWeather = currentWeather;
        this.commentator = commentator;
        this.pitBoxManager = pitBoxManager;
    }

    public Track getTrack() {
        return track;
    }

    public int getLaps() {
        return laps;
    }

    public Weather getCurrentWeather() {
        return currentWeather;
    }

    public void setCurrentWeather(Weather currentWeather) {
        this.currentWeather = currentWeather;
    }

    public RaceCommentator getCommentator() {
        return commentator;
    }

    public PitBoxManager getPitBoxManager() {
        return pitBoxManager;
    }

    public boolean isRunning() {
        return running.get();
    }

    public void stopRace() {
        running.set(false);
    }

    public int incrementLapEvents() {
        return completedLapEvents.incrementAndGet();
    }

    public int getCompletedLapEvents() {
        return completedLapEvents.get();
    }

    public void registerParticipant(ConcurrentRaceParticipant participant) {
        participants.add(participant);
    }

    public List<ConcurrentRaceParticipant> getParticipants() {
        return participants;
    }
}
