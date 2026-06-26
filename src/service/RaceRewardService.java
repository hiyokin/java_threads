package service;

public class RaceRewardService {
    public long getPrizeForPlace(int place) {
        return switch (place) {
            case 1 -> 30_000;
            case 2 -> 20_000;
            case 3 -> 10_000;
            default -> 0;
        };
    }
}
