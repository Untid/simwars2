package io.github.untid.simwars2.domain.environment;

import io.github.untid.simwars2.domain.condition.Vulnerability;

public record Scenario(Target target, Vulnerability vulnerability) {
    public Scenario {
        if (target == null) throw new IllegalArgumentException("target must not be null");
        if (vulnerability == null) throw new IllegalArgumentException("vulnerability must not be null");
    }


    public static Scenario of(Target target) {
        return new Scenario(target, new Vulnerability(0));
    }

}
