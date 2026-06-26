package test;

import game.RaceSimulator;
import model.Track;
import model.Team;
import model.enums.Weather;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class WeatherTest {
    @Test
    void testWeatherAffectsLapTime() {
        RaceSimulator simulator = new RaceSimulator(42);
        Team team = TestFactory.createTeam();
        double sunnyTime = simulator.calculateLapTime(team.getCars().get(0), team.getAnyPilot(), team.getAnyEngineer(), new Track("t", 4.0, 0.5, 1.5), Weather.SUNNY);
        double rainTime = simulator.calculateLapTime(team.getCars().get(0), team.getAnyPilot(), team.getAnyEngineer(), new Track("t", 4.0, 0.5, 1.5), Weather.RAIN);
        assertNotEquals(sunnyTime, rainTime);
    }
}
