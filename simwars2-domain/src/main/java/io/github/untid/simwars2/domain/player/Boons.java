package io.github.untid.simwars2.domain.player;

public record Boons(boolean fury) {
    public static final Boons NONE = new Boons(false);
    public static final Boons FURY = new Boons(true);
    private static final double FURY_CRIT_CHANCE_PVE = 0.25;

    public double critChanceBonus() {
        return fury ? FURY_CRIT_CHANCE_PVE : 0.0;
    }
}