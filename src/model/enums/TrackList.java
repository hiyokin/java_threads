package model.enums;

import model.Track;

import java.util.Arrays;
import java.util.List;

public enum TrackList {
    TRACK_1(new Track("Спринт Парк", 4.20, 0.62, 1.10)),
    TRACK_2(new Track("Городское кольцо", 3.10, 0.45, 1.40)),
    TRACK_3(new Track("Северный ринг", 5.30, 0.38, 2.30)),
    TRACK_4(new Track("Каньон", 3.80, 0.70, 0.90)),
    TRACK_5(new Track("Технополис", 2.95, 0.82, 0.55)),
    TRACK_6(new Track("Гран При", 6.10, 0.30, 3.00));

    private final Track track;

    TrackList(Track track) {
        this.track = track;
    }

    public Track getTrack() {
        return track;
    }

    public static List<Track> asList() {
        return Arrays.stream(values()).map(TrackList::getTrack).toList();
    }
}
