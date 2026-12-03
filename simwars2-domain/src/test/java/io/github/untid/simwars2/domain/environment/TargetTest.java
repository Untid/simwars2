package io.github.untid.simwars2.domain.environment;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class TargetTest {

    @Test
    void guardaLaArmadura() {
        assertThat(new Target(2597).armor()).isEqualTo(2597);
    }

    @Test
    void rechazaArmaduraCero() {
        assertThatThrownBy(() -> new Target(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rechazaArmaduraNegativa() {
        assertThatThrownBy(() -> new Target(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}