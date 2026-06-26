package game;

import model.enums.Status;

import java.util.Locale;

public class RaceResult implements Comparable<RaceResult> {
    private final String teamName;
    private final String pilotName;
    private final String carName;
    private final double totalTimeSeconds;
    private final Status status;
    private final String note;

    // результат для 1 команды
    public RaceResult(String teamName, String pilotName, String carName, double totalTimeSeconds, Status status, String note) {
        this.teamName = teamName;
        this.pilotName = pilotName;
        this.carName = carName;
        this.totalTimeSeconds = totalTimeSeconds;
        this.status = status;
        this.note = note;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getPilotName() {
        return pilotName;
    }

    public String getCarName() {
        return carName;
    }

    public double getTotalTimeSeconds() {
        return totalTimeSeconds;
    }

    public Status getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    //сравнение результатов
    @Override
    public int compareTo(RaceResult other) {
        if (other == null) {
            return -1;
        }
        if (this.status != other.status) {
            return this.status == Status.FINISHED ? -1 : 1;
        }
        if (this.status == Status.DNF) {
            return 0;
        }
        return Double.compare(this.totalTimeSeconds, other.totalTimeSeconds);
    }

    public static String formatTime(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) {
            return "";
        }
        long ms = Math.round(seconds * 1000.0);
        long min = ms / 60000;
        long sec = (ms % 60000) / 1000;
        long milli = ms % 1000;
        return String.format(Locale.US, "%02d:%02d.%03d", min, sec, milli);
    }

    @Override
    public String toString() {
        String time = (status == Status.FINISHED) ? formatTime(totalTimeSeconds) : "сход";
        String base = String.format("%s | %s | %s | %s", teamName, pilotName, carName, time);
        if (note != null && !note.isBlank()) {
            return base + " | " + note;
        }
        return base;
    }
}
