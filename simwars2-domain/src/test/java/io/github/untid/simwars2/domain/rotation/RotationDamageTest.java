package io.github.untid.simwars2.domain.rotation;

import io.github.untid.simwars2.domain.condition.Vulnerability;
import io.github.untid.simwars2.domain.damage.CritResolver;
import io.github.untid.simwars2.domain.damage.ExpectedValueCritResolver;
import io.github.untid.simwars2.domain.environment.Scenario;
import io.github.untid.simwars2.domain.environment.Target;
import io.github.untid.simwars2.domain.player.Boons;
import io.github.untid.simwars2.domain.player.Player;
import io.github.untid.simwars2.domain.skill.Hit;
import io.github.untid.simwars2.domain.skill.Skill;
import io.github.untid.simwars2.domain.stats.StatSheet;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class RotationDamageTest {

    private static final StatSheet LOG = new StatSheet(2556, 1961, 1186);
    private static final Target GOLEM = new Target(2597);
    private static final CritResolver EV = new ExpectedValueCritResolver();
    private static final Scenario NORMAL = Scenario.of(GOLEM);

    private static final Rotation CADENA = new Rotation(List.of(
            new Skill(14369, "Cortar", List.of(new Hit(0.7)), 0.64),
            new Skill(14370, "Corte doble", List.of(new Hit(0.45), new Hit(1.05)), 1.04),
            new Skill(14371, "Corte triple",
                    List.of(new Hit(0.75), new Hit(0.75), new Hit(1.6)), 1.92)));

    @Test
    void cycleDamage_coincideConElModelo() {
        double dmg = RotationDamage.cycleDamage(CADENA, 1000, Player.of(LOG), NORMAL, EV);
        assertThat(dmg).isCloseTo(8634, within(1.0));
    }

    @Test
    void dps_esDanoDeCicloEntreDuracion() {
        double dps = RotationDamage.dps(CADENA, 1000, Player.of(LOG), NORMAL, EV);
        assertThat(dps).isCloseTo(2398, within(1.0));
    }

    @Test
    void dps_coincideConElLogDeFrenteConUnaTolerancia() {
        double dps = RotationDamage.dps(CADENA, 1000, Player.of(LOG), NORMAL, EV);
        // log de frente: 2414 DPS. Diferencia esperada ~0,7 %
        assertThat(dps).isCloseTo(2414, withinPercentage(1.0));
    }

    @Test
    void dpsConVeinticincoStacks_coincideConElLog() {
        double dps = RotationDamage.dps(CADENA, 1000, Player.of(LOG),
                new Scenario(GOLEM, new Vulnerability(25)), EV);
        // log con 25 stacks: 3006 DPS
        assertThat(dps).isCloseTo(3006, withinPercentage(1.0));
    }

    @Test
    void dpsConFury_coincideConElLog() {
        Player conFury = new Player(LOG, Boons.FURY);
        double dps = RotationDamage.dps(CADENA, 1000, conFury, Scenario.of(GOLEM), EV);
        // log con Fury constante, de frente: 2884 DPS
        assertThat(dps).isCloseTo(2884, withinPercentage(1.0));
    }

    @Test
    void furyYVulnerabilidad_sonIndependientes() {
        Player conFury = new Player(LOG, Boons.FURY);
        double soloFury = RotationDamage.cycleDamage(CADENA, 1000, conFury,
                Scenario.of(GOLEM), EV);
        double ambos = RotationDamage.cycleDamage(CADENA, 1000, conFury,
                new Scenario(GOLEM, new Vulnerability(25)), EV);
        assertThat(ambos).isCloseTo(soloFury * 1.25, within(1e-6));
    }

    @Test
    void might_escalaElDanoConElPoder() {
        double base = RotationDamage.cycleDamage(CADENA, 1000,
                Player.of(LOG), Scenario.of(GOLEM), EV);
        double might = RotationDamage.cycleDamage(CADENA, 1000,
                new Player(LOG, new Boons(false, 25)), Scenario.of(GOLEM), EV);
        assertThat(might).isCloseTo(base * 3306.0 / 2556.0, within(1e-6));
    }

    @Test
    void mightFuryYVulnerabilidad_sonIndependientes() {
        double soloFury = RotationDamage.cycleDamage(CADENA, 1000,
                new Player(LOG, Boons.FURY), Scenario.of(GOLEM), EV);
        double todos = RotationDamage.cycleDamage(CADENA, 1000,
                new Player(LOG, new Boons(true, 25)),
                new Scenario(GOLEM, new Vulnerability(25)), EV);
        assertThat(todos).isCloseTo(soloFury * (3306.0 / 2556.0) * 1.25, within(1e-6));
    }

    @Test
    void dpsConMight_coincideConElLog() {
        Player conMight = new Player(LOG, new Boons(false, 25));
        double dps = RotationDamage.dps(CADENA, 1000, conMight, Scenario.of(GOLEM), EV);
        // log: 3063 DPS. Observed crit 49.63 % against 50.76 % in the panel (sampling noise)
        assertThat(dps).isCloseTo(3063, withinPercentage(2.0));
    }

    @Test
    void dpsConMight_conElCriticoObservado_coincideConElLog() {
        CritResolver observado = (normal, p, m) -> normal * (1 + 0.4963 * (m - 1));
        Player conMight = new Player(LOG, new Boons(false, 25));
        double dps = RotationDamage.dps(CADENA, 1000, conMight, Scenario.of(GOLEM), observado);
        assertThat(dps).isCloseTo(3063, withinPercentage(1.0));
    }
}