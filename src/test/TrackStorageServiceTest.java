package test;

import io.TrackStorageService;
import model.Track;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TrackStorageServiceTest {
    @Test
    void trackEditorDataShouldPersist() throws Exception {
        Path file = Files.createTempDirectory("lr3-tracks").resolve("tracks.bin");
        TrackStorageService service = new TrackStorageService(file);
        List<Track> tracks = List.of(new Track("Custom", 7.5, 0.7, 2.5));

        service.saveTracks(tracks);
        List<Track> loaded = service.loadTracks();

        assertEquals(1, loaded.size());
        assertEquals("Custom", loaded.get(0).getName());
        assertEquals(7.5, loaded.get(0).getLengthKm());
    }
}
