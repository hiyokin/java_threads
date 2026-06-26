package game.concurrent;

import java.util.concurrent.Semaphore;

public class PitBoxManager {
    private final Semaphore boxes;

    public PitBoxManager(int capacity) {
        this.boxes = new Semaphore(Math.max(1, capacity), true);
    }

    public boolean tryEnter() {
        return boxes.tryAcquire();
    }

    public void leave() {
        boxes.release();
    }

    public int getFreeBoxes() {
        return boxes.availablePermits();
    }
}
