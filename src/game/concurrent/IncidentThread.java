package game.concurrent;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class IncidentThread extends Thread {
    private final ConcurrentRaceContext context;
    private final Random random = new Random();

    public IncidentThread(ConcurrentRaceContext context) {
        super("IncidentThread");
        this.context = context;
    }

    @Override
    public void run() {
        while (context.isRunning()) {
            List<ConcurrentRaceParticipant> active = context.getParticipants().stream()
                    .filter(p -> p.isAlive() && !p.isDnf() && !p.isFinished())
                    .collect(Collectors.toList());
            if (active.isEmpty()) {
                return;
            }
            if (random.nextDouble() < 0.14) {
                ConcurrentRaceParticipant participant = active.get(random.nextInt(active.size()));
                String event = switch (random.nextInt(4)) {
                    case 0 -> "контакт в повороте";
                    case 1 -> "отказ тормозов";
                    case 2 -> "разворот на мокрой траектории";
                    default -> "повреждение после наезда на обломки";
                };
                participant.markDnf("Инцидент: " + event + ".");
            }
            try {
                Thread.sleep(110L + random.nextInt(90));
            } catch (InterruptedException e) {
                interrupt();
                return;
            }
        }
    }
}
