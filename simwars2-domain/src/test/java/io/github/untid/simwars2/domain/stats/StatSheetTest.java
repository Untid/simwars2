package io.github.untid.simwars2.domain.stats;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class StatSheetTest {

    @Test
    void rechazaValoresInvalidos() {
        assertThatThrownBy(() -> new StatSheet(-1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
