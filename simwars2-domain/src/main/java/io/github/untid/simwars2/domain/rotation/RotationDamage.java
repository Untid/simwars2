package io.github.untid.simwars2.domain.rotation;

import io.github.untid.simwars2.domain.damage.CritResolver;
import io.github.untid.simwars2.domain.damage.SkillDamage;
import io.github.untid.simwars2.domain.environment.Scenario;
import io.github.untid.simwars2.domain.player.Player;
import io.github.untid.simwars2.domain.skill.Skill;

public final class RotationDamage {
    private RotationDamage() {

    }

    public static double cycleDamage(Rotation rotation, double weaponStrength, Player player, Scenario scenario, CritResolver critResolver) {

        double total = 0;

        for (Skill s : rotation.skills()) {
            total += SkillDamage.expected(s, weaponStrength, player, scenario, critResolver);
        }
        return total;
    }

    public static double dps(Rotation rotation, double weaponStrength, Player player, Scenario scenario, CritResolver critResolver) {

        return cycleDamage(rotation, weaponStrength, player, scenario, critResolver) / rotation.cycleSeconds();
    }
}
