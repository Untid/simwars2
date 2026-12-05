package io.github.untid.simwars2.domain.stats;

public record StatSheet(int power, int precision, int ferocity) {
    public StatSheet {
        if (power < 0) throw new IllegalArgumentException("power must not be negative");
        if (precision < 0) throw new IllegalArgumentException("precision must not be negative");
        if (ferocity < 0) throw new IllegalArgumentException("ferocity must not be negative");
    }

    public StatSheet withPowerBonus(int bonus) {
        return new StatSheet(power + bonus, precision, ferocity);
    }
}