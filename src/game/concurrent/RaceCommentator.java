package game.concurrent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RaceCommentator {
    private final long startedAtMillis = System.currentTimeMillis();
    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());

    public void announce(String message) {
        String line = "[" + formatOffset(System.currentTimeMillis() - startedAtMillis) + "] " + message;
        messages.add(line);
        System.out.println(line);
    }

    public List<String> getMessages() {
        synchronized (messages) {
            return new ArrayList<>(messages);
        }
    }

    private String formatOffset(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis % 60000) / 1000;
        long ms = millis % 1000;
        return String.format("%02d:%02d.%03d", minutes, seconds, ms);
    }
}
