package model.person;

import model.Track;

public class Pilot extends Person {
    private final int skill;
    private final int aggressiveness;
    private final int consistency;
    private final boolean mage;

    public Pilot(String name, long salary, int experience, int skill, int aggressiveness, int consistency) {
        this(name, salary, experience, skill, aggressiveness, consistency, false);
    }

    public Pilot(String name, long salary, int experience, int skill, int aggressiveness, int consistency, boolean mage) {
        super(name, salary, experience);
        this.skill = clamp01to100(skill);
        this.aggressiveness = clamp01to100(aggressiveness);
        this.consistency = clamp01to100(consistency);
        this.mage = mage;
    }

    public int getSkill() {
        return skill;
    }

    public int getAggressiveness() {
        return aggressiveness;
    }

    public int getConsistency() {
        return consistency;
    }

    public boolean isMage() {
        return mage;
    }

    @Override
    public double getEfficiency() {
        double skillPart = skill / 100.0;
        double consistencyPart = consistency / 100.0;
        double magicBonus = mage ? 0.05 : 0.0;
        return clamp(0.0, 1.2, 0.35 + 0.55 * skillPart + 0.30 * consistencyPart + magicBonus);
    }

    public double getPerformanceOnTrack(Track track) {
        if (track == null) {
            return 1.0;
        }

        double turnFactor = track.getTurnDensity();
        double straightFactor = track.getStraightRatio();

        double skillFactor = 0.85 + 0.35 * (skill / 100.0);
        double turnBonus = 1.0 + ((consistency - 50) / 250.0) * turnFactor;
        double straightBonus = 1.0 + ((aggressiveness - 50) / 300.0) * straightFactor;
        double magicBonus = mage ? 1.03 : 1.0;

        return clamp(0.70, 1.30, skillFactor * turnBonus * straightBonus * magicBonus);
    }

    public double getIncidentRiskModifier() {
        double aggressionPart = (aggressiveness - 50) / 100.0;
        double consistencyPart = (consistency - 50) / 120.0;
        double magicSafety = mage ? 0.05 : 0.0;
        return clamp(0.70, 1.60, 1.0 + aggressionPart - consistencyPart - magicSafety);
    }

    public double getAggressive01() {
        return aggressiveness / 100.0;
    }

    @Override
    public String toString() {
        return getName() + (mage ? " [маг]" : "");
    }

    private static int clamp01to100(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private static double clamp(double min, double max, double value) {
        return Math.max(min, Math.min(max, value));
    }
}
