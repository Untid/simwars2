package io.github.untid.simwars2.domain.player;

public record Boons(boolean fury, int mightStacks) {

    public static final Boons NONE = new Boons(false, 0);
    public static final Boons FURY = new Boons(true, 0);
    private static final double FURY_CRIT_CHANCE_PVE = 0.25;
    private static final int MIGHT_POWER_PER_STACK = 30;

    public Boons {
        if (mightStacks < 0 || mightStacks > 25) {
            throw new IllegalArgumentException("Might stacks must be between 0 and 25");
        }
    }

    public double critChanceBonus() {
        return fury ? FURY_CRIT_CHANCE_PVE : 0.0;
    }

    public int powerBonus() {
        return mightStacks * MIGHT_POWER_PER_STACK;
    }
}