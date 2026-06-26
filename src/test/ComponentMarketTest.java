package test;

import org.junit.jupiter.api.Test;
import market.ComponentMarket;
import model.Team;
import model.car.Engine;

import static org.junit.jupiter.api.Assertions.*;

public class ComponentMarketTest {

    @Test
    void testBuyEngine() {
        ComponentMarket market = new ComponentMarket();
        Team team = new Team("test", 100000);

        Engine engine = market.buyEngine(team, 1);

        assertNotNull(engine);
        assertTrue(team.getComponents().contains(engine));
    }
}