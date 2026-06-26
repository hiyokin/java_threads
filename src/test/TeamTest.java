package test;

import model.Team;
import model.car.Engine;
import model.enums.EngineType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TeamTest {
    @Test
    void testBuyComponent() {
        Team team = new Team("test", 1000);
        Engine engine = new Engine("e", 500, 600, 150, EngineType.MIDDLE);
        boolean result = team.buyComponent(engine);
        assertTrue(result);
        assertEquals(500, team.getBudget());
        assertTrue(team.getComponents().contains(engine));
    }
}
