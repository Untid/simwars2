package io.github.untid.simwars2.domain.player;

import io.github.untid.simwars2.domain.stats.StatSheet;

public record Player(StatSheet stats, Boons boons) {
    public Player {
        if (stats == null) throw new IllegalArgumentException("stats must not be null");
        if (boons == null) throw new IllegalArgumentException("boons must not be null");
    }

    public static Player of(StatSheet stats) {
        return new Player(stats, Boons.NONE);
    }

    public StatSheet effectiveStats() {
        return stats.withPowerBonus(boons.powerBonus());
    }
}
