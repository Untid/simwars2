package io.github.untid.simwars2.domain.environment;

import io.github.untid.simwars2.domain.condition.Vulnerability;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ScenarioTest {

    private static final Target GOLEM = new Target(2597);

    @Test
    void of_creaUnEscenarioSinVulnerabilidad() {
        Scenario s = Scenario.of(GOLEM);
        assertThat(s.target()).isEqualTo(GOLEM);
        assertThat(s.vulnerability().multiplier()).isEqualTo(1.0);
    }

    @Test
    void rechazaTargetNulo() {
        assertThatThrownBy(() -> new Scenario(null, new Vulnerability(0)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaVulnerabilidadNula() {
        assertThatThrownBy(() -> new Scenario(GOLEM, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}