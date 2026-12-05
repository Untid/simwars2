package io.github.untid.simwars2.domain.player;

public record Boons(boolean fury, int mightStacks) {

    public static final Boons NONE = new Boons(false, 0);
    public static final Boons FURY = new Boons(true, 0);
    private static final double FURY_CRIT_CHANCE_PVE = 0.25;
    private static final double FURY_CRIT_CHANCE_NONE = 0.0;

    private static final int MIGHT_POWER_PER_STACK = 30;
    private static final int MAX_MIGHT_STACKS = 25;
    private static final int MIN_MIGHT_STACKS = 0;

    public Boons {
        if (mightStacks < MIN_MIGHT_STACKS || mightStacks > MAX_MIGHT_STACKS) {
            throw new IllegalArgumentException("Might stacks must be between " + MIN_MIGHT_STACKS + " and " + MAX_MIGHT_STACKS);
        }
    }

    public double critChanceBonus() {
        return fury ? FURY_CRIT_CHANCE_PVE : FURY_CRIT_CHANCE_NONE;
    }

    public int powerBonus() {
        return mightStacks * MIGHT_POWER_PER_STACK;
    }
}