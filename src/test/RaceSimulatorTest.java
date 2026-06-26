package test;

import org.junit.jupiter.api.Test;
import game.RaceSimulator;
import game.RaceResult;
import model.Track;
import model.Team;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RaceSimulatorTest {

    @Test
    void testRaceSimulationReturnsResults() {
        RaceSimulator simulator = new RaceSimulator(42);

        Team team = TestFactory.createTeam();

        RaceSimulator.Participant participant =
                new RaceSimulator.Participant(
                        team,
                        team.getCars().get(0),
                        team.getAnyPilot(),
                        team.getAnyEngineer()
                );

        Track track = new Track("test", 4.0, 0.5, 1.5);

        List<RaceResult> results = simulator.simulateRace(
                List.of(participant),
                track
        );

        assertNotNull(results);
        assertEquals(1, results.size());
    }

    @Test
    void testRaceFinishedOrDNF() {
        RaceSimulator simulator = new RaceSimulator(1);

        Team team = TestFactory.createTeam();

        RaceSimulator.Participant participant =
                new RaceSimulator.Participant(
                        team,
                        team.getCars().get(0),
                        team.getAnyPilot(),
                        team.getAnyEngineer()
                );

        Track track = new Track("test", 4.0, 0.5, 1.5);

        List<RaceResult> results = simulator.simulateRace(
                List.of(participant),
                track
        );

        RaceResult result = results.get(0);

        assertNotNull(result.getStatus());
    }

    @Test
    void testLapTimePositive() {
        RaceSimulator simulator = new RaceSimulator(42);

        Team team = TestFactory.createTeam();

        double lapTime = simulator.calculateLapTime(
                team.getCars().get(0),
                team.getAnyPilot(),
                team.getAnyEngineer(),
                new Track("test", 4.0, 0.5, 1.5),
                simulator.generateWeather()
        );

        assertTrue(lapTime > 0);
    }
}