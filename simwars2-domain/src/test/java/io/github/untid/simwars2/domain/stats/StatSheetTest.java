package io.github.untid.simwars2.domain.stats;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class StatSheetTest {

    @Test
    void rechazaValoresInvalidos() {
        assertThatThrownBy(() -> new StatSheet(-1, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void withPowerBonus_sumaSoloPoder() {
        StatSheet s = new StatSheet(2556, 1961, 1186).withPowerBonus(750);
        assertThat(s).isEqualTo(new StatSheet(3306, 1961, 1186));
    }

    @Test
    void withPowerBonus_noModificaElOriginal() {
        StatSheet base = new StatSheet(2556, 1961, 1186);
        base.withPowerBonus(750);
        assertThat(base.power()).isEqualTo(2556);
    }
}
