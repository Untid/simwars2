package io.github.untid.simwars2.domain.damage;

import io.github.untid.simwars2.domain.condition.Vulnerability;
import io.github.untid.simwars2.domain.environment.Scenario;
import io.github.untid.simwars2.domain.environment.Target;
import io.github.untid.simwars2.domain.player.Player;
import io.github.untid.simwars2.domain.skill.Hit;
import io.github.untid.simwars2.domain.skill.Skill;
import io.github.untid.simwars2.domain.stats.CritModel;
import io.github.untid.simwars2.domain.stats.StatSheet;

public final class SkillDamage {
    private SkillDamage() {
    }

    public static double expected(Skill s, double weaponStrength, Player player, Scenario scenario, CritResolver critResolver) {

        Vulnerability vulnerability = scenario.vulnerability();
        Target t = scenario.target();
        StatSheet statSheet = player.effectiveStats();

        double total = 0;
        double p = CritModel.critChance(statSheet, player.boons().critChanceBonus());
        double m = CritModel.critMultiplier(statSheet);
        double v = vulnerability.multiplier();

        for (Hit h : s.hits()) {
            double normal = DamageCalculator.normalHit(weaponStrength, statSheet, h.coefficient(), t);

            total += critResolver.resolve(normal, p, m) * v;
        }

        return total;
    }
}
