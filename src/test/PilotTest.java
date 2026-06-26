package test;

import org.junit.jupiter.api.Test;
import model.Track;
import model.person.Pilot;

import static org.junit.jupiter.api.Assertions.*;

public class PilotTest {

    @Test
    void testPilotPerformance() {
        Pilot pilot = new Pilot("test", 1000, 50, 80, 50, 70);
        Track track = new Track("t", 4.0, 0.5, 1.5);

        double perf = pilot.getPerformanceOnTrack(track);

        assertTrue(perf > 0);
    }

    @Test
    void testMagePilotFlag() {
        Pilot mage = new Pilot("mage", 1000, 50, 80, 50, 70, true);
        assertTrue(mage.isMage());
        assertTrue(mage.toString().contains("маг"));
    }
}
