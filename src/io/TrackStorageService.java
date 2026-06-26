package io;

import model.Track;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class TrackStorageService {
    private final Path file;

    public TrackStorageService() {
        this(Paths.get("tracks", "custom_tracks.bin"));
    }

    public TrackStorageService(Path file) {
        this.file = file;
    }

    @SuppressWarnings("unchecked")
    public List<Track> loadTracks() throws IOException {
        if (!Files.exists(file)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            Object data = in.readObject();
            if (data instanceof List<?>) {
                List<Track> tracks = new ArrayList<>();
                for (Object item : (List<?>) data) {
                    if (item instanceof Track track) {
                        tracks.add(track);
                    }
                }
                return tracks;
            }
            return new ArrayList<>();
        } catch (ClassNotFoundException e) {
            throw new IOException("Не удалось прочитать бинарный файл трасс.", e);
        }
    }

    public void saveTracks(List<Track> tracks) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(new ArrayList<>(tracks));
        }
    }
}
