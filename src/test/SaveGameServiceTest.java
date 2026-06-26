package test;

import game.GameState;
import io.SaveGameService;
import model.Team;
import model.Track;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SaveGameServiceTest {
    @Test
    void saveAndLoadOnlyForCurrentUser() throws Exception {
        Path dir = Files.createTempDirectory("lr3-saves");
        SaveGameService service = new SaveGameService(dir);
        GameState state = new GameState("ivan", new Team("T1", 1000), List.of(), new Track("Test", 3.2, 0.4, 1.1), List.of());

        service.save("ivan", "slot1", state);

        assertEquals(List.of("slot1"), service.listSaves("ivan"));
        assertTrue(service.listSaves("petr").isEmpty());
        assertEquals("ivan", service.load("ivan", "slot1").getPlayerName());
    }
}
